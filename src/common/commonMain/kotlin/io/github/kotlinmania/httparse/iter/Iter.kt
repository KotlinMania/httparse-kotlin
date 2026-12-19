// port-lint: source iter.rs
package io.github.kotlinmania.httparse.iter

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.linearSliceView
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.ptr.constptr.offsetFrom
import io.github.kotlinmania.rustlang.core.ptr.constptr.sub
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.toUsize

public open class Bytes internal constructor(
    internal var start: ConstPtr,
    internal var end: ConstPtr,
    cursorCtorArg: ConstPtr,
    phantomCtorArg: PhantomData<Unit>,
) : AsRef<List<UByte>>,
    Iterable<UByte> {
    /**
     * INVARIANT: start <= cursor && cursor <= end
     */
    public var cursor: ConstPtr = cursorCtorArg
        internal set

    public var phantom: PhantomData<Unit> = phantomCtorArg
        internal set

    override fun iterator(): Iterator<UByte> =
        object : AbstractIterator<UByte>() {
            override fun computeNext() {
                when (val v = this@Bytes.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public open fun sizeHint(): Pair<Usize, Usize?> = Pair(Usize.ZERO, null)

    public open fun pos(): Usize = this.cursor.rawAddress.toUsize() - this.start.rawAddress.toUsize()

    public open fun peek(): UByte? =
        if (((this.cursor).rawAddress.toULong() < (this.end).rawAddress.toULong())) {
            // SAFETY:  bounds checked
            (PrimitiveLayouts.U8).readNative((this.cursor).rawAddress)
        } else {
            null
        }

    /**
     * Peek at byte `n` ahead of cursor
     *
     * # Safety
     *
     * Caller must ensure that `n <= self.len()`, otherwise `self.cursor.add(n)` is UB.
     * That means there are at least `n - 1` bytes between `self.cursor` and `self.end`
     * and `self.cursor.add(n)` is either `self.end` or points to a valid byte.
     */
    public open fun peekAhead(n: Usize): UByte? {
        check(n <= this.len())
        // SAFETY: by preconditions
        val p = this.cursor.add(n, PrimitiveLayouts.U8)
        return if (((p).rawAddress.toULong() < (this.end).rawAddress.toULong())) {
            // SAFETY: by preconditions, if this is not `self.end`,
            // then it is safe to dereference
            (PrimitiveLayouts.U8).readNative((p).rawAddress)
        } else {
            null
        }
    }

    public open fun <U> peekN(n: Usize, tryFromUFn: (List<UByte>) -> Result<U, *>): U? {
        // Note: once we bump MSRC, use const generics to allow only [u8; N] reads
        // Note: drop `n` arg in favour of const
        // let n = core.mem.sizeOf::<U>();
        return tryFromUFn(
            (
                run {
                    val rRecv = this.asRef()
                    val rStart = 0u.toUsize()
                    val rEnd = n
                    if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
                } ?: return null
            ),
        ).ok()
    }

    /**
     * Advance by 1, equivalent to calling `advance(1)`.
     *
     * # Safety
     *
     * Caller must ensure that Bytes hasn't been advanced/bumped by more than [Bytes.len].
     */
    public open fun bump() {
        this.advance(1u.toUsize())
    }

    /**
     * Advance cursor by `n`
     *
     * # Safety
     *
     * Caller must ensure that Bytes hasn't been advanced/bumped by more than [Bytes.len].
     */
    public open fun advance(n: Usize) {
        this.cursor = this.cursor.add(n, PrimitiveLayouts.U8)
        check(((this.cursor).rawAddress.toULong() <= (this.end).rawAddress.toULong())) { "overflow" }
    }

    public open fun len(): Usize = this.end.rawAddress.toUsize() - this.cursor.rawAddress.toUsize()

    public open fun isEmpty(): Boolean = this.len() == 0u.toUsize()

    public open fun slice(): List<UByte> {
        // SAFETY: not moving position at all, so it's safe
        val slice = sliceFromPtrRange(this.start, this.cursor)
        this.commit()
        return slice
    }

    // Note: this is an anti-pattern, should be removed

    /**
     * Deprecated. Do not use!
     * # Safety
     *
     * Caller must ensure that `skip` is at most the number of advances (i.e., `bytes.advance(3)`
     * implies a skip of at most 3).
     */
    public open fun sliceSkip(skip: Usize): List<UByte> {
        check(skip <= this.cursor.offsetFrom(this.start, PrimitiveLayouts.U8).toUsize())
        val head = sliceFromPtrRange(this.start, this.cursor.sub(skip, PrimitiveLayouts.U8))
        this.commit()
        return head
    }

    public open fun commit() {
        this.start = this.cursor
    }

    /**
     * # Safety
     *
     * see [Bytes.advance] safety comment.
     */
    public open fun advanceAndCommit(n: Usize) {
        this.advance(n)
        this.commit()
    }

    public open fun asPtr(): ConstPtr = this.cursor

    public open fun start(): ConstPtr = this.start

    public open fun end(): ConstPtr = this.end

    /**
     * # Safety
     *
     * Must ensure invariant `bytes.start() <= ptr && ptr <= bytes.end()`.
     */
    public open fun setCursor(ptr: ConstPtr) {
        check(((ptr).rawAddress.toULong() >= (this.start).rawAddress.toULong()))
        check(((ptr).rawAddress.toULong() <= (this.end).rawAddress.toULong()))
        this.cursor = ptr
    }

    public override fun asRef(): List<UByte> {
        // SAFETY: not moving position at all, so it's safe
        return sliceFromPtrRange(this.cursor, this.end)
    }

    public open fun next(): UByte? =
        if (((this.cursor).rawAddress.toULong() < (this.end).rawAddress.toULong())) {
            // SAFETY: bounds checked dereference
            run {
                val b = (PrimitiveLayouts.U8).readNative((this.cursor).rawAddress)
                this.bump()
                b
            }
        } else {
            null
        }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Bytes> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Bytes",
                    fields =
                        listOf(
                            FieldSpec("start", 8L, 8L),
                            FieldSpec("end", 8L, 8L),
                            FieldSpec("cursor", 8L, 8L),
                            FieldSpec("phantom", 0L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Bytes(
                        (PrimitiveLayouts.constPtrLayout(64)).readNative(addr),
                        (PrimitiveLayouts.constPtrLayout(64)).readNative(addr + 8L),
                        (PrimitiveLayouts.constPtrLayout(64)).readNative(addr + 16L),
                        (PhantomData.typeLayout<Unit>()).readNative(addr + 24L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.constPtrLayout(64)).writeNative(addr, value.start)
                    (PrimitiveLayouts.constPtrLayout(64)).writeNative(addr + 8L, value.end)
                    (PrimitiveLayouts.constPtrLayout(64)).writeNative(addr + 16L, value.cursor)
                    (PhantomData.typeLayout<Unit>()).writeNative(addr + 24L, value.phantom)
                },
            )

        public fun typeLayout(): StructTypeLayout<Bytes> = TYPE_LAYOUT

        public operator fun invoke(
            start: ConstPtr,
            end: ConstPtr,
            cursor: ConstPtr,
            phantom: PhantomData<Unit>,
        ): Bytes =
            Bytes(
                start = start,
                end = end,
                cursorCtorArg = cursor,
                phantomCtorArg = phantom,
            )

        public fun new(slice: List<UByte>): Bytes {
            val start = slice.asPtr()
            // SAFETY: obtain pointer to slice end; start points to slice start.
            val end = start.add(slice.size.toUsize(), PrimitiveLayouts.U8)
            val cursor = start
            return Bytes(start = start, end = end, cursor = cursor, phantom = PhantomData())
        }
    }
}

/**
 * # Safety
 *
 * Must ensure start and end point to the same memory object to uphold memory safety.
 */
internal fun sliceFromPtrRange(start: ConstPtr, end: ConstPtr): List<UByte> {
    check(((start).rawAddress.toULong() <= (end).rawAddress.toULong()))
    return linearSliceView(start, end.rawAddress.toUsize() - start.rawAddress.toUsize(), PrimitiveLayouts.U8)
}
