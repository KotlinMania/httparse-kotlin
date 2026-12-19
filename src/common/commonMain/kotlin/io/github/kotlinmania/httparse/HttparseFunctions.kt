@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.httparse

import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.httparse.simd.matchHeaderNameVectored
import io.github.kotlinmania.httparse.simd.matchHeaderValueVectored
import io.github.kotlinmania.httparse.simd.matchUriVectored
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.sliceAsMaybeUninitMut
import io.github.kotlinmania.rustlang.core.ptr.MutRef
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.str.fromUtf8
import io.github.kotlinmania.rustlang.core.str.fromUtf8Unchecked
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Determines if byte is a method token char.
 *
 * > `notrust
 * > token          = 1*tchar
 * >
 * > tchar          = "!" / "#" / "$" / "%" / "&" / "'" / "*"
 * >                / "+" / "-" / "." / "^" / "_" / "`" / "|" / "~"
 * >                / DIGIT / ALPHA
 * >                ; any VCHAR, except delimiters
 * > `
 */
internal fun isMethodToken(b: UByte): Boolean =
    when (b) {
        // For the majority case, this can be faster than the table lookup.
        in 65u.toUByte()..90u.toUByte() -> true
        else -> TOKEN_MAP[b.toUsize()]
    }

public fun isUriToken(b: UByte): Boolean = URI_MAP[b.toUsize()]

public fun isHeaderNameToken(b: UByte): Boolean = TOKEN_MAP[b.toUsize()]

public fun isHeaderValueToken(b: UByte): Boolean = HEADER_VALUE_MAP[b.toUsize()]

internal fun skipEmptyLines(bytes: Bytes): Result<Unit> {
    while (true) {
        val b = bytes.peek()
        when {
            b != null && b == 13u.toUByte() -> {
                // SAFETY: peeked and found `\r`, so it's safe to bump 1 pos
                bytes.bump()
                when (
                    when (val matchVal = bytes.next()) {
                        null -> {
                            return RustResult.Ok<Status<Unit>, Error>(Status.Partial())
                        }
                        else -> {
                            val b1 = matchVal
                            b1
                        }
                    }
                ) {
                    10u.toUByte() -> {}
                    else -> {
                        return RustResult.Err<Status<Unit>, Error>(Error.NewLine)
                    }
                }
            }
            b != null && b == 10u.toUByte() -> {
                // SAFETY: peeked and found `\n`, so it's safe to bump 1 pos
                run {
                    bytes.bump()
                }
            }
            b != null -> {
                bytes.slice()
                return RustResult.Ok<Status<Unit>, Error>(Status.Complete(Unit))
            }
            else -> {
                return RustResult.Ok<Status<Unit>, Error>(Status.Partial())
            }
        }
    }
}

internal fun skipSpaces(bytes: Bytes): Result<Unit> {
    while (true) {
        val b = bytes.peek()
        when {
            b != null && b == 32u.toUByte() -> {
                // SAFETY: peeked and found , so it's safe to bump 1 pos
                bytes.bump()
            }
            b != null -> {
                bytes.slice()
                return RustResult.Ok<Status<Unit>, Error>(Status.Complete(Unit))
            }
            else -> {
                return RustResult.Ok<Status<Unit>, Error>(Status.Partial())
            }
        }
    }
}

// WARNING: Exported for internal benchmarks, not fit for public consumption
public fun parseVersion(bytes: Bytes): Result<UByte> {
    when (val matchVal = bytes.peekN<UByteArray>(8u.toUsize(), { wArg0 -> if (wArg0.size.toUsize() == 8u.toUsize()) RustResult.Ok<UByteArray, TryFromSliceError>(wArg0.toUByteArray()) else RustResult.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit)) })) {
        null -> {}
        else -> {
            val eight = matchVal
            // NOTE: should be const once MSRV >= 1.44
            val h10: ULong =
                run {
                    val bytesTmp0 = "HTTP/1.0".encodeToByteArray().toUByteArray()
                    ((bytesTmp0[7].toULong() shl 56) or (bytesTmp0[6].toULong() shl 48) or (bytesTmp0[5].toULong() shl 40) or (bytesTmp0[4].toULong() shl 32) or (bytesTmp0[3].toULong() shl 24) or (bytesTmp0[2].toULong() shl 16) or (bytesTmp0[1].toULong() shl 8) or bytesTmp0[0].toULong())
                }
            val h11: ULong =
                run {
                    val bytesTmp1 = "HTTP/1.1".encodeToByteArray().toUByteArray()
                    ((bytesTmp1[7].toULong() shl 56) or (bytesTmp1[6].toULong() shl 48) or (bytesTmp1[5].toULong() shl 40) or (bytesTmp1[4].toULong() shl 32) or (bytesTmp1[3].toULong() shl 24) or (bytesTmp1[2].toULong() shl 16) or (bytesTmp1[1].toULong() shl 8) or bytesTmp1[0].toULong())
                }
            // SAFETY: peekN(8) before ensure within bounds
            run {
                bytes.advance(8u.toUsize())
            }
            val block =
                run {
                    val bytesTmp2 = eight
                    ((bytesTmp2[7].toULong() shl 56) or (bytesTmp2[6].toULong() shl 48) or (bytesTmp2[5].toULong() shl 40) or (bytesTmp2[4].toULong() shl 32) or (bytesTmp2[3].toULong() shl 24) or (bytesTmp2[2].toULong() shl 16) or (bytesTmp2[1].toULong() shl 8) or bytesTmp2[0].toULong())
                }
            // NOTE: should be match once h10 & h11 are consts
            return if (block == h10) {
                RustResult.Ok<Status<UByte>, Error>(Status.Complete(0u.toUByte()))
            } else if (block == h11) {
                RustResult.Ok<Status<UByte>, Error>(Status.Complete(1u.toUByte()))
            } else {
                RustResult.Err<Status<UByte>, Error>(Error.Version)
            }
        }
    }
    when (
        when (val matchVal1 = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
            }
            else -> {
                val b = matchVal1
                b
            }
        }
    ) {
        72u.toUByte() -> {}
        else -> {
            return RustResult.Err<Status<UByte>, Error>(Error.Version)
        }
    }
    when (
        when (val matchVal3 = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
            }
            else -> {
                val b1 = matchVal3
                b1
            }
        }
    ) {
        84u.toUByte() -> {}
        else -> {
            return RustResult.Err<Status<UByte>, Error>(Error.Version)
        }
    }
    when (
        when (val matchVal5 = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
            }
            else -> {
                val b2 = matchVal5
                b2
            }
        }
    ) {
        84u.toUByte() -> {}
        else -> {
            return RustResult.Err<Status<UByte>, Error>(Error.Version)
        }
    }
    when (
        when (val matchVal7 = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
            }
            else -> {
                val b3 = matchVal7
                b3
            }
        }
    ) {
        80u.toUByte() -> {}
        else -> {
            return RustResult.Err<Status<UByte>, Error>(Error.Version)
        }
    }
    when (
        when (val matchVal9 = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
            }
            else -> {
                val b4 = matchVal9
                b4
            }
        }
    ) {
        47u.toUByte() -> {}
        else -> {
            return RustResult.Err<Status<UByte>, Error>(Error.Version)
        }
    }
    when (
        when (val matchVal11 = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
            }
            else -> {
                val b5 = matchVal11
                b5
            }
        }
    ) {
        49u.toUByte() -> {}
        else -> {
            return RustResult.Err<Status<UByte>, Error>(Error.Version)
        }
    }
    when (
        when (val matchVal13 = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
            }
            else -> {
                val b6 = matchVal13
                b6
            }
        }
    ) {
        46u.toUByte() -> {}
        else -> {
            return RustResult.Err<Status<UByte>, Error>(Error.Version)
        }
    }
    return RustResult.Ok<Status<UByte>, Error>(Status.Partial())
}

// WARNING: Exported for internal benchmarks, not fit for public consumption
public fun parseMethod(bytes: Bytes): Result<String> {
    val GET: UByteArray = "GET ".encodeToByteArray().toUByteArray()
    val POST: UByteArray = "POST".encodeToByteArray().toUByteArray()
    return run {
        val matchVal = bytes.peekN<UByteArray>(4u.toUsize(), { wArg0 -> if (wArg0.size.toUsize() == 4u.toUsize()) RustResult.Ok<UByteArray, TryFromSliceError>(wArg0.toUByteArray()) else RustResult.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit)) })
        when {
            matchVal != null && matchVal.contentEquals(GET) -> {
                // SAFETY: we matched "GET " which has 4 bytes and is ASCII
                val method =
                    run {
                        bytes.advance(4u.toUsize())
                        // advance cursor past "GET "
                        fromUtf8Unchecked(bytes.sliceSkip(1u.toUsize()))
                        // "GET" without space
                    }
                RustResult.Ok<Status<String>, Error>(Status.Complete(method))
            }
            // SAFETY:
            // If `bytes.peekN ...` returns a Some([u8; 4]),
            // then we are assured that `bytes` contains at least 4 bytes.
            // Thus `bytes.len() >= 4`,
            // and it is safe to peek at byte 4 with `bytes.peekAhead(4)`.
            matchVal != null && matchVal.contentEquals(POST) && bytes.peekAhead(4u.toUsize()) == 32u.toUByte() -> {
                // SAFETY: we matched "POST " which has 5 bytes
                val method1 =
                    run {
                        bytes.advance(5u.toUsize())
                        // advance cursor past "POST "
                        fromUtf8Unchecked(bytes.sliceSkip(1u.toUsize()))
                        // "POST" without space
                    }
                RustResult.Ok<Status<String>, Error>(Status.Complete(method1))
            }
            else -> parseToken(bytes)
        }
    }
}

/**
 * From [RFC 7230](https://tools.ietf.org/html/rfc7230):
 *
 * > `notrust
 * > reason-phrase  = *( HTAB / SP / VCHAR / obs-text )
 * > HTAB           = %x09        ; horizontal tab
 * > VCHAR          = %x21-7E     ; visible (printing) characters
 * > obs-text       = %x80-FF
 * > `
 *
 * > A.2.  Changes from RFC 2616
 * >
 * > Non-US-ASCII content in header fields and the reason phrase
 * > has been obsoleted and made opaque (the TEXT rule was removed).
 */
internal fun parseReason(bytes: Bytes): Result<String> {
    var seenObsText = false
    while (true) {
        val b1 =
            when (val matchVal = bytes.next()) {
                null -> {
                    return RustResult.Ok<Status<String>, Error>(Status.Partial())
                }
                else -> {
                    val b = matchVal
                    b
                }
            }
        if (b1 == 13u.toUByte()) {
            when (
                when (val matchVal1 = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Status<String>, Error>(Status.Partial())
                    }
                    else -> {
                        val b2 = matchVal1
                        b2
                    }
                }
            ) {
                10u.toUByte() -> {}
                else -> {
                    return RustResult.Err<Status<String>, Error>(Error.Status)
                }
            }
            return RustResult.Ok<Status<String>, Error>(
                Status.Complete(
                    run {
                        val bytes1 = bytes.sliceSkip(2u.toUsize())
                        if (!seenObsText) {
                            // all bytes up till `i` must have been HTAB / SP / VCHAR
                            fromUtf8Unchecked(bytes1)
                        } else {
                            // obs-text characters were found, so return the fallback empty string
                            ""
                        }
                    },
                ),
            )
        } else if (b1 == 10u.toUByte()) {
            return RustResult.Ok<Status<String>, Error>(
                Status.Complete(
                    run {
                        val bytes2 = bytes.sliceSkip(1u.toUsize())
                        if (!seenObsText) {
                            // all bytes up till `i` must have been HTAB / SP / VCHAR
                            fromUtf8Unchecked(bytes2)
                        } else {
                            // obs-text characters were found, so return the fallback empty string
                            ""
                        }
                    },
                ),
            )
        } else if (!(b1 == 0x09u.toUByte() || b1 == 32u.toUByte() || (0x21u.toUByte()..0x7Eu.toUByte()).contains(b1) || b1 >= 0x80u.toUByte())) {
            return RustResult.Err<Status<String>, Error>(Error.Status)
        } else if (b1 >= 0x80u.toUByte()) {
            seenObsText = true
        }
    }
}

internal fun parseToken(bytes: Bytes): Result<String> {
    val b1 =
        when (val matchVal = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<String>, Error>(Status.Partial())
            }
            else -> {
                val b = matchVal
                b
            }
        }
    if (!isMethodToken(b1)) {
        // First char must be a token char, it can't be a space which would indicate an empty token.
        return RustResult.Err<Status<String>, Error>(Error.Token)
    }
    while (true) {
        val b3 =
            when (val matchVal1 = bytes.next()) {
                null -> {
                    return RustResult.Ok<Status<String>, Error>(Status.Partial())
                }
                else -> {
                    val b2 = matchVal1
                    b2
                }
            }
        if (b3 == 32u.toUByte()) {
            return RustResult.Ok<Status<String>, Error>(Status.Complete(fromUtf8Unchecked(bytes.sliceSkip(1u.toUsize()))))
        } else if (!isMethodToken(b3)) {
            return RustResult.Err<Status<String>, Error>(Error.Token)
        }
    }
}

// WARNING: Exported for internal benchmarks, not fit for public consumption
public fun parseUri(bytes: Bytes): Result<String> {
    val start = bytes.pos()
    matchUriVectored(bytes)
    val end = bytes.pos()
    return if (
        when (val matchVal = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<String>, Error>(Status.Partial())
            }
            else -> {
                val b = matchVal
                b
            }
        } == 32u.toUByte()
    ) {
        // URI must have at least one char
        if (end == start) {
            return RustResult.Err<Status<String>, Error>(Error.Token)
        }
        // SAFETY: all bytes up till `i` must have been `isToken` and therefore also utf-8.
        run {
            val matchVal1 = fromUtf8(bytes.sliceSkip(1u.toUsize()))
            when (matchVal1) {
                is RustResult.Ok<*, *> -> {
                    val uri = matchVal1.okValue()
                    RustResult.Ok<Status<String>, Error>(Status.Complete(uri))
                }
                is RustResult.Err<*, *> -> {
                    RustResult.Err<Status<String>, Error>(Error.Token)
                }
            }
        }
    } else {
        RustResult.Err<Status<String>, Error>(Error.Token)
    }
}

internal fun parseCode(bytes: Bytes): Result<UShort> {
    val hundreds =
        when (
            val matchVal1 =
                when (val matchVal = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Status<UShort>, Error>(Status.Partial())
                    }
                    else -> {
                        val b = matchVal
                        b
                    }
                }
        ) {
            in 48u.toUByte()..57u.toUByte() -> {
                val v = matchVal1
                v
            }
            else -> {
                return RustResult.Err<Status<UShort>, Error>(Error.Status)
            }
        }
    val tens =
        when (
            val matchVal3 =
                when (val matchVal2 = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Status<UShort>, Error>(Status.Partial())
                    }
                    else -> {
                        val b1 = matchVal2
                        b1
                    }
                }
        ) {
            in 48u.toUByte()..57u.toUByte() -> {
                val v1 = matchVal3
                v1
            }
            else -> {
                return RustResult.Err<Status<UShort>, Error>(Error.Status)
            }
        }
    val ones =
        when (
            val matchVal5 =
                when (val matchVal4 = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Status<UShort>, Error>(Status.Partial())
                    }
                    else -> {
                        val b2 = matchVal4
                        b2
                    }
                }
        ) {
            in 48u.toUByte()..57u.toUByte() -> {
                val v2 = matchVal5
                v2
            }
            else -> {
                return RustResult.Err<Status<UShort>, Error>(Error.Status)
            }
        }
    return RustResult.Ok<Status<UShort>, Error>(Status.Complete(((((hundreds - 48u.toUByte()).toUByte().toUShort() * 100u.toUShort()).toUShort() + ((tens - 48u.toUByte()).toUByte().toUShort() * 10u.toUShort()).toUShort()).toUShort() + (ones - 48u.toUByte()).toUByte().toUShort()).toUShort()))
}

/**
 * Parse a buffer of bytes as headers.
 *
 * The return value, if complete and successful, includes the index of the
 * buffer that parsing stopped at, and a sliced reference to the parsed
 * headers. The length of the slice will be equal to the number of properly
 * parsed headers.
 *
 * # Example
 *
 * ```kotlin
 * import httparse.EMPTY_HEADER
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 *
 * val buf = "Host: foo.bar\nAccept: * / *\n\nblah blah".encodeToByteArray().map { it.toUByte() }
 * val headers = MutableList(4) { EMPTY_HEADER }
 * check((httparse.parseHeaders(buf, headers)).rustEquals(RustResult.Ok(httparse.Status.Complete(Pair(27, listOf(httparse.Header(name = "Host", value = "foo.bar".encodeToByteArray().map { it.toUByte() }), httparse.Header(name = "Accept", value = "* / *".encodeToByteArray().map { it.toUByte() })))))))
 * ```
 */
public fun parseHeaders(src: List<UByte>, dst: MutableList<Header>): Result<Pair<Usize, List<Header>>> {
    var dstSlot = dst
    val dstStorage =
        MutRef(
            0L,
            object : TypeLayout<MutableList<Header>> {
                override val sizeBytes: Long get() = 8L
                override val alignBytes: Long get() = 8L
                override fun readNative(addr: Long): MutableList<Header> = dstSlot
                override fun writeNative(addr: Long, value: MutableList<Header>) {
                    dstSlot = value
                }
            },
        )
    val iter = Bytes.new(src)
    val pos =
        when (
            val matchVal =
                when (val tryResult = parseHeadersIter(dstStorage, iter, HeaderParserConfig.default())) {
                    is RustResult.Ok<*, *> -> tryResult.okValue()
                    is RustResult.Err<*, *> -> return RustResult.Err<Status<Pair<Usize, List<Header>>>, Error>(tryResult.errValue())
                }
        ) {
            is Status.Complete -> {
                val (v) = matchVal
                v
            }
            is Status.Partial -> {
                return RustResult.Ok<Status<Pair<Usize, List<Header>>>, Error>(Status.Partial())
            }
        }
    return RustResult.Ok<Status<Pair<Usize, List<Header>>>, Error>(Status.Complete(Pair(pos, dstStorage.read())))
}

internal fun parseHeadersIter(headers: MutRef<MutableList<Header>>, bytes: Bytes, config: HeaderParserConfig): Result<Usize> = parseHeadersIterUninit(deinitSliceMut(headers), bytes, config)

internal fun <T> deinitSliceMut(s: MutRef<MutableList<T>>): MutRef<MutableList<MaybeUninit<T>>> =
    MutRef(
        s.rawAddress,
        object : TypeLayout<MutableList<MaybeUninit<T>>> {
            override val sizeBytes: Long get() = s.layout.sizeBytes
            override val alignBytes: Long get() = s.layout.alignBytes
            override fun readNative(addr: Long): MutableList<MaybeUninit<T>> = sliceAsMaybeUninitMut(s.layout.readNative(addr))
            override fun writeNative(addr: Long, value: MutableList<MaybeUninit<T>>) = s.layout.writeNative(addr, MutableList(value.size) { value[it].assumeInit() })
        },
    )

internal fun <T> assumeInitSlice(s: MutableList<MaybeUninit<T>>): MutableList<T> = MutableList(s.size) { s[it].assumeInit() }

// Function which parsers headers into uninitialized buffer.
//
// Guarantees that it doesn't write garbage, so casting
// [Header] -> [MaybeUninit<Header>]
// is safe here.
//
// Also it promises `headers` get shrunk to number of initialized headers,
// so casting the other way around after calling this function is safe
//
internal fun parseHeadersIterUninit(headers: MutRef<MutableList<MaybeUninit<Header>>>, bytes: Bytes, config: HeaderParserConfig): Result<Usize> {
    // Flow of this function is pretty complex, especially with macros,
    // so this struct makes sure we shrink `headers` to only parsed ones.
    // Comparing to previous code, this only may introduce some additional
    // instructions in case of early return
    open class ShrinkOnDrop(
        public var headers: MutRef<MutableList<MaybeUninit<Header>>>,
        public var numHeaders: Usize,
    ) {
        public open fun drop() {
            val headers1 = ((this.headers).read()).also { (this.headers).write(mutableListOf()) }
            // SAFETY: numHeaders is the number of initialized headers
            val headers2 = headers1.subList(0, this.numHeaders.toIndex())
            (this.headers).write(headers2)
        }
    }
    val autoshrink = ShrinkOnDrop(headers = headers, numHeaders = 0u.toUsize())
    try {
        // Track starting pointer to calculate the number of bytes parsed.
        val start =
            bytes
                .asRef()
                .asPtr()
                .rawAddress
                .toUsize()
        val result = arrayOf<RustResult<Status<Usize>, Error>>(RustResult.Err<Status<Usize>, Error>(Error.TooManyHeaders))
        val iter = autoshrink.headers.read().listIterator()
        headersLoop3@ while (true) {
            // Return the error `$ err` if `ignoreInvalidHeadersInResponses`
            // is false, otherwise find the end of the current line and resume
            // parsing on the next one.
            // a newline here means the head is over!
            val b1 =
                when (val matchVal = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                    }
                    else -> {
                        val b = matchVal
                        b
                    }
                }
            if (b1 == 13u.toUByte()) {
                when (
                    when (val matchVal1 = bytes.next()) {
                        null -> {
                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                        }
                        else -> {
                            val b2 = matchVal1
                            b2
                        }
                    }
                ) {
                    10u.toUByte() -> {}
                    else -> {
                        return RustResult.Err<Status<Usize>, Error>(Error.NewLine)
                    }
                }
                val end =
                    bytes
                        .asRef()
                        .asPtr()
                        .rawAddress
                        .toUsize()
                result[0] = RustResult.Ok<Status<Usize>, Error>(Status.Complete(end - start))
                break
            }
            if (b1 == 10u.toUByte()) {
                val end1 =
                    bytes
                        .asRef()
                        .asPtr()
                        .rawAddress
                        .toUsize()
                result[0] = RustResult.Ok<Status<Usize>, Error>(Status.Complete(end1 - start))
                break
            }
            if (!isHeaderNameToken(b1)) {
                if (config.allowSpaceBeforeFirstHeaderName && autoshrink.numHeaders == 0u.toUsize() && (b1 == 32u.toUByte() || b1 == 9u.toUByte())) {
                    // advance past white space and then try parsing header again
                    while (true) {
                        val matchVal3 = bytes.peek()
                        if (matchVal3 == null) break
                        val peek = matchVal3
                        if (peek == 32u.toUByte() || peek == 9u.toUByte()) {
                            when (bytes.next()) {
                                null -> {
                                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                }
                                else -> {}
                            }
                        } else {
                            break
                        }
                    }
                    bytes.slice()
                    continue@headersLoop3
                } else {
                    if (!config.ignoreInvalidHeaders) {
                        return RustResult.Err<Status<Usize>, Error>(Error.HeaderName)
                    }
                    var b3 = b1
                    while (true) {
                        if (b3 == 13u.toUByte()) {
                            when (
                                when (val matchVal5 = bytes.next()) {
                                    null -> {
                                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                    }
                                    else -> {
                                        val b4 = matchVal5
                                        b4
                                    }
                                }
                            ) {
                                10u.toUByte() -> {}
                                else -> {
                                    return RustResult.Err<Status<Usize>, Error>(Error.HeaderName)
                                }
                            }
                            break
                        }
                        if (b3 == 10u.toUByte()) {
                            break
                        }
                        if (b3 == 0u.toUByte()) {
                            return RustResult.Err<Status<Usize>, Error>(Error.HeaderName)
                        }
                        b3 =
                            when (val matchVal7 = bytes.next()) {
                                null -> {
                                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                }
                                else -> {
                                    val b5 = matchVal7
                                    b5
                                }
                            }
                    }
                    bytes.slice()
                    continue@headersLoop3
                }
            }
            val headerName: String =
                run loopBlock4@{
                    nameLoop5@ while (true) {
                        matchHeaderNameVectored(bytes)
                        var b7 =
                            when (val matchVal8 = bytes.next()) {
                                null -> {
                                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                }
                                else -> {
                                    val b6 = matchVal8
                                    b6
                                }
                            }
                        // SAFETY: previously bumped by 1 with next! -> always safe.
                        val bslice = bytes.sliceSkip(1u.toUsize())
                        // SAFETY: previous call to matchHeaderNameVectored ensured all bytes are valid
                        // header name chars, and as such also valid utf-8.
                        val name = fromUtf8Unchecked(bslice)
                        if (b7 == 58u.toUByte()) {
                            return@loopBlock4 name
                        }
                        if (config.allowSpacesAfterHeaderName) {
                            while (b7 == 32u.toUByte() || b7 == 9u.toUByte()) {
                                b7 =
                                    when (val matchVal9 = bytes.next()) {
                                        null -> {
                                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                        }
                                        else -> {
                                            val b8 = matchVal9
                                            b8
                                        }
                                    }
                                if (b7 == 58u.toUByte()) {
                                    bytes.slice()
                                    return@loopBlock4 name
                                }
                            }
                        }
                        if (!config.ignoreInvalidHeaders) {
                            return RustResult.Err<Status<Usize>, Error>(Error.HeaderName)
                        }
                        var b9 = b7
                        while (true) {
                            if (b9 == 13u.toUByte()) {
                                when (
                                    when (val matchVal10 = bytes.next()) {
                                        null -> {
                                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                        }
                                        else -> {
                                            val b10 = matchVal10
                                            b10
                                        }
                                    }
                                ) {
                                    10u.toUByte() -> {}
                                    else -> {
                                        return RustResult.Err<Status<Usize>, Error>(Error.HeaderName)
                                    }
                                }
                                break
                            }
                            if (b9 == 10u.toUByte()) {
                                break
                            }
                            if (b9 == 0u.toUByte()) {
                                return RustResult.Err<Status<Usize>, Error>(Error.HeaderName)
                            }
                            b9 =
                                when (val matchVal12 = bytes.next()) {
                                    null -> {
                                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                    }
                                    else -> {
                                        val b11 = matchVal12
                                        b11
                                    }
                                }
                        }
                        bytes.slice()
                        continue@headersLoop3
                    }
                    @Suppress("UnreachableCode")
                    error("unreachable")
                }
            var b12: UByte
            val valueSlice =
                run loopBlock6@{
                    valueLoop7@ while (true) {
                        // eat white space between colon and value
                        whitespaceAfterColonLoop8@ while (true) {
                            b12 =
                                when (val matchVal13 = bytes.next()) {
                                    null -> {
                                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                    }
                                    else -> {
                                        val b13 = matchVal13
                                        b13
                                    }
                                }
                            if (b12 == 32u.toUByte() || b12 == 9u.toUByte()) {
                                bytes.slice()
                                continue@whitespaceAfterColonLoop8
                            }
                            if (isHeaderValueToken(b12)) {
                                break@whitespaceAfterColonLoop8
                            }
                            if (b12 == 13u.toUByte()) {
                                when (
                                    when (val matchVal14 = bytes.next()) {
                                        null -> {
                                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                        }
                                        else -> {
                                            val b14 = matchVal14
                                            b14
                                        }
                                    }
                                ) {
                                    10u.toUByte() -> {}
                                    else -> {
                                        return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                    }
                                }
                            } else if (b12 != 10u.toUByte()) {
                                if (!config.ignoreInvalidHeaders) {
                                    return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                }
                                var b15 = b12
                                while (true) {
                                    if (b15 == 13u.toUByte()) {
                                        when (
                                            when (val matchVal16 = bytes.next()) {
                                                null -> {
                                                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                                }
                                                else -> {
                                                    val b16 = matchVal16
                                                    b16
                                                }
                                            }
                                        ) {
                                            10u.toUByte() -> {}
                                            else -> {
                                                return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                            }
                                        }
                                        break
                                    }
                                    if (b15 == 10u.toUByte()) {
                                        break
                                    }
                                    if (b15 == 0u.toUByte()) {
                                        return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                    }
                                    b15 =
                                        when (val matchVal18 = bytes.next()) {
                                            null -> {
                                                return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                            }
                                            else -> {
                                                val b17 = matchVal18
                                                b17
                                            }
                                        }
                                }
                                bytes.slice()
                                continue@headersLoop3
                            }
                            if (config.allowObsoleteMultilineHeaders) {
                                when (bytes.peek()) {
                                    null -> {
                                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                    }
                                    32u.toUByte() -> {
                                        continue@whitespaceAfterColonLoop8
                                    }
                                    9u.toUByte() -> {
                                        continue@whitespaceAfterColonLoop8
                                    }
                                    else -> {}
                                }
                            }
                            val whitespaceSlice = bytes.slice()
                            // This produces an empty slice that points to the beginning
                            // of the whitespace.
                            return@loopBlock6 ((whitespaceSlice).subList(0, 0))
                        }
                        valueLinesLoop9@ while (true) {
                            // parse value till EOL
                            matchHeaderValueVectored(bytes)
                            val b19 =
                                when (val matchVal20 = bytes.next()) {
                                    null -> {
                                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                    }
                                    else -> {
                                        val b18 = matchVal20
                                        b18
                                    }
                                }
                            // foundCtl
                            val skip =
                                if (b19 == 13u.toUByte()) {
                                    when (
                                        when (val matchVal21 = bytes.next()) {
                                            null -> {
                                                return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                            }
                                            else -> {
                                                val b20 = matchVal21
                                                b20
                                            }
                                        }
                                    ) {
                                        10u.toUByte() -> {}
                                        else -> {
                                            return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                        }
                                    }
                                    2u.toUsize()
                                } else if (b19 == 10u.toUByte()) {
                                    1u.toUsize()
                                } else {
                                    if (!config.ignoreInvalidHeaders) {
                                        return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                    }
                                    var b21 = b19
                                    while (true) {
                                        if (b21 == 13u.toUByte()) {
                                            when (
                                                when (val matchVal23 = bytes.next()) {
                                                    null -> {
                                                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                                    }
                                                    else -> {
                                                        val b22 = matchVal23
                                                        b22
                                                    }
                                                }
                                            ) {
                                                10u.toUByte() -> {}
                                                else -> {
                                                    return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                                }
                                            }
                                            break
                                        }
                                        if (b21 == 10u.toUByte()) {
                                            break
                                        }
                                        if (b21 == 0u.toUByte()) {
                                            return RustResult.Err<Status<Usize>, Error>(Error.HeaderValue)
                                        }
                                        b21 =
                                            when (val matchVal25 = bytes.next()) {
                                                null -> {
                                                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                                }
                                                else -> {
                                                    val b23 = matchVal25
                                                    b23
                                                }
                                            }
                                    }
                                    bytes.slice()
                                    continue@headersLoop3
                                }
                            if (config.allowObsoleteMultilineHeaders) {
                                when (bytes.peek()) {
                                    null -> {
                                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                                    }
                                    32u.toUByte() -> {
                                        continue@valueLinesLoop9
                                    }
                                    9u.toUByte() -> {
                                        continue@valueLinesLoop9
                                    }
                                    else -> {}
                                }
                            }
                            // SAFETY: having just checked that a newline exists, it's safe to skip it.
                            run {
                                return@loopBlock6 bytes.sliceSkip(skip)
                            }
                        }
                    }
                    @Suppress("UnreachableCode")
                    error("unreachable")
                }
            var uninitHeader =
                when (val matchVal27 = if (iter.hasNext()) iter.next() else null) {
                    null -> {
                        break@headersLoop3
                    }
                    else -> {
                        val header = matchVal27
                        header
                    }
                }
            // trim trailing whitespace in the header
            val headerValue =
                when (val matchVal28 = ArrayDeque(valueSlice).indexOfLast({ b24 -> b24 != 32u.toUByte() && b24 != 9u.toUByte() && b24 != 13u.toUByte() && b24 != 10u.toUByte() }).takeIf { it >= 0 }?.toUsize()) {
                    null -> {
                        // There is no non-whitespace character. This can only happen when valueSlice is
                        // empty.
                        valueSlice
                    }
                    else -> {
                        val lastVisible = matchVal28
                        // There is at least one non-whitespace character.
                        ((valueSlice).subList(0, (lastVisible + 1u).toIndex()))
                    }
                }
            uninitHeader = MaybeUninit.new(Header(name = headerName, value = headerValue), NativeHandleTypeLayout<Header>())
            iter.set(uninitHeader)
            autoshrink.numHeaders += 1u
        }
        return result[0]
    } finally {
        autoshrink.drop()
    }
}

/**
 * Parse a buffer of bytes as a chunk size.
 *
 * The return value, if complete and successful, includes the index of the
 * buffer that parsing stopped at, and the size of the following chunk.
 *
 * # Example
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
 *
 * val buf = "4\r\nRust\r\n0\r\n\r\n".encodeToByteArray().map { it.toUByte() }
 * check((httparse.parseChunkSize(buf)).rustEquals(RustResult.Ok(httparse.Status.Complete(Pair(3, 4)))))
 * ```
 */
public fun parseChunkSize(buf: List<UByte>): io.github.kotlinmania.rustlang.core.result.Result<Status<Pair<Usize, ULong>>, InvalidChunkSize> {
    val RADIX: ULong = 16uL
    val bytes = Bytes.new(buf)
    var size = 0uL
    var inChunkSize = true
    var inExt = false
    var count = 0
    while (true) {
        val b1 =
            when (val matchVal = bytes.next()) {
                null -> {
                    return RustResult.Ok<Status<Pair<Usize, ULong>>, InvalidChunkSize>(Status.Partial())
                }
                else -> {
                    val b = matchVal
                    b
                }
            }
        when {
            b1 in 48u.toUByte()..57u.toUByte() && inChunkSize -> {
                if (count > 15) {
                    return RustResult.Err<Status<Pair<Usize, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                count += 1
                size *= RADIX
                size += (b1 - 48u.toUByte()).toUByte().toULong()
            }
            b1 in 97u.toUByte()..102u.toUByte() && inChunkSize -> {
                if (count > 15) {
                    return RustResult.Err<Status<Pair<Usize, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                count += 1
                size *= RADIX
                size += ((b1 + 10u.toUByte()).toUByte() - 97u.toUByte()).toUByte().toULong()
            }
            b1 in 65u.toUByte()..70u.toUByte() && inChunkSize -> {
                if (count > 15) {
                    return RustResult.Err<Status<Pair<Usize, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                count += 1
                size *= RADIX
                size += ((b1 + 10u.toUByte()).toUByte() - 65u.toUByte()).toUByte().toULong()
            }
            b1 == 13u.toUByte() -> {
                when (
                    when (val matchVal1 = bytes.next()) {
                        null -> {
                            return RustResult.Ok<Status<Pair<Usize, ULong>>, InvalidChunkSize>(Status.Partial())
                        }
                        else -> {
                            val b2 = matchVal1
                            b2
                        }
                    }
                ) {
                    10u.toUByte() -> {
                        break
                    }
                    else -> {
                        return RustResult.Err<Status<Pair<Usize, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                    }
                }
            }
            // If we weren't in the extension yet, the ";" signals its start
            b1 == 59u.toUByte() && !inExt -> {
                inExt = true
                inChunkSize = false
            }
            // "Linear white space" is ignored between the chunk size and the
            // extension separator token (";") due to the "implied *LWS rule".
            (b1 == 9u.toUByte() || b1 == 32u.toUByte()) && !inExt && !inChunkSize -> {}
            // LWS can follow the chunk size, but no more digits can come
            (b1 == 9u.toUByte() || b1 == 32u.toUByte()) && inChunkSize -> inChunkSize = false
            // We allow any arbitrary octet once we are in the extension, since
            // they all get ignored anyway. According to the HTTP spec, valid
            // extensions would have a more strict syntax:
            // (token ["=" (token | quoted-string)])
            // but we gain nothing by rejecting an otherwise valid chunk size.
            inExt -> {}
            // Finally, if we aren't in the extension and we're reading any
            // other octet, the chunk size line is invalid!
            else -> {
                return RustResult.Err<Status<Pair<Usize, ULong>>, InvalidChunkSize>(InvalidChunkSize())
            }
        }
    }
    return RustResult.Ok<Status<Pair<Usize, ULong>>, InvalidChunkSize>(Status.Complete(Pair(bytes.pos(), size)))
}
