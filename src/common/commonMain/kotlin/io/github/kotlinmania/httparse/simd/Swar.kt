// port-lint: source simd/swar.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.httparse.simd

import io.github.kotlinmania.httparse.isHeaderNameToken
import io.github.kotlinmania.httparse.isHeaderValueToken
import io.github.kotlinmania.httparse.isUriToken
import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.wrappingSub

// Adapt block-size to match native register size, i.e: 32bit => 4, 64bit => 8
public val BLOCK_SIZE: Int = sizeOf<Int>(typeLayoutT = PrimitiveLayouts.USIZE32)

public typealias ByteBlock = UByteArray

public fun matchUriVectored(bytes: Bytes) {
    while (true) {
        when (val matchVal = bytes.peekN<ByteBlock>(BLOCK_SIZE, { wArg0 -> ByteBlock.tryFrom(wArg0) })) {
            null -> {}
            else -> {
                val bytes8 = matchVal
                val n = matchUriChar8Swar(bytes8)
                // SAFETY: using peekN to retrieve the bytes ensures that there are at least n more bytes
                // in `bytes`, so calling `advance(n)` is safe.
                run {
                    bytes.advance(n)
                }
                if (n == BLOCK_SIZE) {
                    continue
                }
            }
        }
        when (val matchVal1 = bytes.peek()) {
            null -> {}
            else -> {
                val b = matchVal1
                if (isUriToken(b)) {
                    // SAFETY: using peek to retrieve the byte ensures that there is at least 1 more byte
                    // in bytes, so calling advance is safe.
                    run {
                        bytes.advance(1)
                    }
                    continue
                }
            }
        }
        break
    }
}

public fun matchHeaderValueVectored(bytes: Bytes) {
    while (true) {
        when (val matchVal = bytes.peekN<ByteBlock>(BLOCK_SIZE, { wArg0 -> ByteBlock.tryFrom(wArg0) })) {
            null -> {}
            else -> {
                val bytes8 = matchVal
                val n = matchHeaderValueChar8Swar(bytes8)
                // SAFETY: using peekN to retrieve the bytes ensures that there are at least n more bytes
                // in `bytes`, so calling `advance(n)` is safe.
                run {
                    bytes.advance(n)
                }
                if (n == BLOCK_SIZE) {
                    continue
                }
            }
        }
        when (val matchVal1 = bytes.peek()) {
            null -> {}
            else -> {
                val b = matchVal1
                if (isHeaderValueToken(b)) {
                    // SAFETY: using peek to retrieve the byte ensures that there is at least 1 more byte
                    // in bytes, so calling advance is safe.
                    run {
                        bytes.advance(1)
                    }
                    continue
                }
            }
        }
        break
    }
}

public fun matchHeaderNameVectored(bytes: Bytes) {
    while (true) {
        val matchVal = bytes.peekN<ByteBlock>(BLOCK_SIZE, { wArg0 -> ByteBlock.tryFrom(wArg0) })
        if (matchVal == null) break
        val block = matchVal
        val n = matchBlock(isHeaderNameToken, block)
        // SAFETY: using peekN to retrieve the bytes ensures that there are at least n more bytes
        // in `bytes`, so calling `advance(n)` is safe.
        run {
            bytes.advance(n)
        }
        if (n != BLOCK_SIZE) {
            return
        }
    }
    // SAFETY: matchTail processes at most the remaining data in `bytes`. advances `bytes` to the
    // end, but no further.
    bytes.advance(matchTail(isHeaderNameToken, bytes.asRef()))
}

// Matches "tail", i.e: when we have <BLOCK_SIZE bytes in the buffer, should be uncommon
internal fun matchTail(f: (UByte) -> Boolean, bytes: List<UByte>): Int {
    for ((i, b) in bytes.mapIndexed { index, item -> Pair(index, item) }) {
        if (!f(b)) {
            return i
        }
    }
    return bytes.size
}

// Naive fallback block matcher
internal fun matchBlock(f: (UByte) -> Boolean, block: ByteBlock): Int {
    for ((i, b) in block.mapIndexed { index, item -> Pair(index, item) }) {
        if (!f(b)) {
            return i
        }
    }
    return BLOCK_SIZE
}

// A const alternative to u64.fromNeBytes to avoid bumping MSRV (1.36 => 1.44)
// creates a u64 whose bytes are each equal to b
internal fun uniformBlock(b: UByte): Int = (b.toULong() * 0x0101010101010101uL).toInt()

// A byte-wise range-check on an entire word/block,
// ensuring all bytes in the word satisfy `33 <= (x != 127) <= 255`
internal fun matchUriChar8Swar(block: ByteBlock): Int {
    // 33 <= (x != 127) <= 255
    val M: UByte = 0x21u.toUByte()

    // uniform block full of exclamation mark (!) (33).
    val BM: Int = uniformBlock(M)

    // uniform block full of 1.
    val ONE: Int = uniformBlock(0x01u.toUByte())

    // uniform block full of DEL (127).
    val DEL: Int = uniformBlock(0x7fu.toUByte())

    // uniform block full of 128.
    val M128: Int = uniformBlock(128u.toUByte())
    val x =
        run {
            val bytesTmp0 = block
            ((bytesTmp0[3].toInt() shl 24) or (bytesTmp0[2].toInt() shl 16) or (bytesTmp0[1].toInt() shl 8) or bytesTmp0[0].toInt())
        }
    // Really just a reinterpret
    val lt = x.wrappingSub(BM) and x.inv()
    // <= m
    val xorDel = x xor DEL
    val eqDel = xorDel.wrappingSub(ONE) and xorDel.inv()
    // == DEL
    return offsetnz((lt or eqDel) and M128)
}

// A byte-wise range-check on an entire word/block,
// ensuring all bytes in the word satisfy `32 <= (x != 127) <= 255`
internal fun matchHeaderValueChar8Swar(block: ByteBlock): Int {
    // 32 <= (x != 127) <= 255
    val M: UByte = 0x20u.toUByte()

    // uniform block full of exclamation mark (!) (33).
    val BM: Int = uniformBlock(M)

    // uniform block full of 1.
    val ONE: Int = uniformBlock(0x01u.toUByte())

    // uniform block full of DEL (127).
    val DEL: Int = uniformBlock(0x7fu.toUByte())

    // uniform block full of 128.
    val M128: Int = uniformBlock(128u.toUByte())
    val x =
        run {
            val bytesTmp1 = block
            ((bytesTmp1[3].toInt() shl 24) or (bytesTmp1[2].toInt() shl 16) or (bytesTmp1[1].toInt() shl 8) or bytesTmp1[0].toInt())
        }
    // Really just a reinterpret
    val lt = x.wrappingSub(BM) and x.inv()
    // <= m
    val xorDel = x xor DEL
    val eqDel = xorDel.wrappingSub(ONE) and xorDel.inv()
    // == DEL
    return offsetnz((lt or eqDel) and M128)
}

// NOTE: Curiously `block.trailingZeros() >> 3` appears to be slower, maybe revisit

/**
 * Check block to find offset of first non-zero byte
 */
internal fun offsetnz(block: Int): Int {
    // fast path optimistic case (common for long valid sequences)
    if (block == 0) {
        return BLOCK_SIZE
    }
    // perf: rust will unroll this loop
    for ((i, b) in (run { val rawBits = block.toUInt(); ubyteArrayOf(rawBits.toUByte(), (rawBits shr 8).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 24).toUByte()) }
        .iter()).mapIndexed { index, item -> Pair(index, item) }) {
        if (b != 0u.toUByte()) {
            return i
        }
    }
    error("unreachable")
}
