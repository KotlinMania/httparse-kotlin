@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.httparse

import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.httparse.simd.runtime.matchHeaderNameVectored
import io.github.kotlinmania.httparse.simd.runtime.matchHeaderValueVectored
import io.github.kotlinmania.httparse.simd.runtime.matchUriVectored
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.mem.rustDerefPtr
import io.github.kotlinmania.rustlang.core.mem.take
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.mutptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.nonnull.NonNull
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.str.fromUtf8
import io.github.kotlinmania.rustlang.core.str.fromUtf8Unchecked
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
        else -> TOKEN_MAP[b.toInt()]
    }

public fun isUriToken(b: UByte): Boolean = URI_MAP[b.toInt()]

public fun isHeaderNameToken(b: UByte): Boolean = TOKEN_MAP[b.toInt()]

public fun isHeaderValueToken(b: UByte): Boolean = HEADER_VALUE_MAP[b.toInt()]

internal fun skipEmptyLines(bytes: Bytes): Result<Unit> {
    while (true) {
        val b = bytes.peek()
        when {
            b != null && b == 13u.toUByte() -> {
                // SAFETY: peeked and found `\r`, so it's safe to bump 1 pos
                bytes.bump()
                when (val matchVal1 = when (val matchVal = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Unit, Error>(Status.Partial())
                    }
                    else -> {
                        val b1 = matchVal
                        b1
                    }
                }) {
                    10u.toUByte() -> {
                        val v = matchVal1
                        v
                    }
                    else -> {
                        return RustResult.Err<Unit, Error>(Error.NewLine)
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
                return RustResult.Ok<Unit, Error>(Status.Complete(Unit))
            }
            else -> {
                return RustResult.Ok<Unit, Error>(Status.Partial())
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
                return RustResult.Ok<Unit, Error>(Status.Complete(Unit))
            }
            else -> {
                return RustResult.Ok<Unit, Error>(Status.Partial())
            }
        }
    }
}

// WARNING: Exported for internal benchmarks, not fit for public consumption
public fun parseVersion(bytes: Bytes): Result<UByte> {
    when (val matchVal = bytes.peekN<UByteArray>(8, { wArg0 -> UByteArray.tryFrom(wArg0) })) {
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
                bytes.advance(8)
            }
            val block =
                run {
                    val bytesTmp2 = eight
                    ((bytesTmp2[7].toULong() shl 56) or (bytesTmp2[6].toULong() shl 48) or (bytesTmp2[5].toULong() shl 40) or (bytesTmp2[4].toULong() shl 32) or (bytesTmp2[3].toULong() shl 24) or (bytesTmp2[2].toULong() shl 16) or (bytesTmp2[1].toULong() shl 8) or bytesTmp2[0].toULong())
                }
            // NOTE: should be match once h10 & h11 are consts
            return if (block == h10) {
                RustResult.Ok<Status, Error>(Status.Complete(0))
            } else if (block == h11) {
                RustResult.Ok<Status, Error>(Status.Complete(1))
            } else {
                RustResult.Err<Status, Error>(Error.Version)
            }
        }
    }
    when (val matchVal2 = when (val matchVal1 = bytes.next()) {
        null -> {
            return RustResult.Ok<UByte, Error>(Status.Partial())
        }
        else -> {
            val b = matchVal1
            b
        }
    }) {
        72u.toUByte() -> {
            val v = matchVal2
            v
        }
        else -> {
            return RustResult.Err<UByte, Error>(Error.Version)
        }
    }
    when (val matchVal4 = when (val matchVal3 = bytes.next()) {
        null -> {
            return RustResult.Ok<UByte, Error>(Status.Partial())
        }
        else -> {
            val b1 = matchVal3
            b1
        }
    }) {
        84u.toUByte() -> {
            val v1 = matchVal4
            v1
        }
        else -> {
            return RustResult.Err<UByte, Error>(Error.Version)
        }
    }
    when (val matchVal6 = when (val matchVal5 = bytes.next()) {
        null -> {
            return RustResult.Ok<UByte, Error>(Status.Partial())
        }
        else -> {
            val b2 = matchVal5
            b2
        }
    }) {
        84u.toUByte() -> {
            val v2 = matchVal6
            v2
        }
        else -> {
            return RustResult.Err<UByte, Error>(Error.Version)
        }
    }
    when (val matchVal8 = when (val matchVal7 = bytes.next()) {
        null -> {
            return RustResult.Ok<UByte, Error>(Status.Partial())
        }
        else -> {
            val b3 = matchVal7
            b3
        }
    }) {
        80u.toUByte() -> {
            val v3 = matchVal8
            v3
        }
        else -> {
            return RustResult.Err<UByte, Error>(Error.Version)
        }
    }
    when (val matchVal10 = when (val matchVal9 = bytes.next()) {
        null -> {
            return RustResult.Ok<UByte, Error>(Status.Partial())
        }
        else -> {
            val b4 = matchVal9
            b4
        }
    }) {
        47u.toUByte() -> {
            val v4 = matchVal10
            v4
        }
        else -> {
            return RustResult.Err<UByte, Error>(Error.Version)
        }
    }
    when (val matchVal12 = when (val matchVal11 = bytes.next()) {
        null -> {
            return RustResult.Ok<UByte, Error>(Status.Partial())
        }
        else -> {
            val b5 = matchVal11
            b5
        }
    }) {
        49u.toUByte() -> {
            val v5 = matchVal12
            v5
        }
        else -> {
            return RustResult.Err<UByte, Error>(Error.Version)
        }
    }
    when (val matchVal14 = when (val matchVal13 = bytes.next()) {
        null -> {
            return RustResult.Ok<UByte, Error>(Status.Partial())
        }
        else -> {
            val b6 = matchVal13
            b6
        }
    }) {
        46u.toUByte() -> {
            val v6 = matchVal14
            v6
        }
        else -> {
            return RustResult.Err<UByte, Error>(Error.Version)
        }
    }
    return RustResult.Ok<UByte, Error>(Status.Partial())
}

// WARNING: Exported for internal benchmarks, not fit for public consumption
public fun parseMethod(bytes: Bytes): Result<String> {
    val GET: UByteArray = "GET ".encodeToByteArray().toUByteArray()
    val POST: UByteArray = "POST".encodeToByteArray().toUByteArray()
    return run {
        val matchVal = bytes.peekN<UByteArray>(4, { wArg0 -> UByteArray.tryFrom(wArg0) })
        when {
            matchVal != null && matchVal == GET -> {
                // SAFETY: we matched "GET " which has 4 bytes and is ASCII
                val method =
                    run {
                        bytes.advance(4)
                        // advance cursor past "GET "
                        fromUtf8Unchecked(bytes.sliceSkip(1))
                        // "GET" without space
                    }
                RustResult.Ok<String, Error>(Status.Complete(method))
            }
            // SAFETY:
            // If `bytes.peekN ...` returns a Some([u8; 4]),
            // then we are assured that `bytes` contains at least 4 bytes.
            // Thus `bytes.len() >= 4`,
            // and it is safe to peek at byte 4 with `bytes.peekAhead(4)`.
            matchVal != null && matchVal == POST && bytes.peekAhead(4) == 32u.toUByte() -> {
                // SAFETY: we matched "POST " which has 5 bytes
                val method1 =
                    run {
                        bytes.advance(5)
                        // advance cursor past "POST "
                        fromUtf8Unchecked(bytes.sliceSkip(1))
                        // "POST" without space
                    }
                RustResult.Ok<String, Error>(Status.Complete(method1))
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
        val b1 = when (val matchVal = bytes.next()) {
            null -> {
                return RustResult.Ok<String, Error>(Status.Partial())
            }
            else -> {
                val b = matchVal
                b
            }
        }
        if (b1 == 13u.toUByte()) {
            when (val matchVal2 = when (val matchVal1 = bytes.next()) {
                null -> {
                    return RustResult.Ok<String, Error>(Status.Partial())
                }
                else -> {
                    val b2 = matchVal1
                    b2
                }
            }) {
                10u.toUByte() -> {
                    val v = matchVal2
                    v
                }
                else -> {
                    return RustResult.Err<String, Error>(Error.Status)
                }
            }
            return RustResult.Ok<String, Error>(Status.Complete(run {
                val bytes1 = bytes.sliceSkip(2)
                if (!seenObsText) {
                    // all bytes up till `i` must have been HTAB / SP / VCHAR
                    fromUtf8Unchecked(bytes1)
                } else {
                    // obs-text characters were found, so return the fallback empty string
                    ""
                }
            }))
        } else if (b1 == 10u.toUByte()) {
            return RustResult.Ok<String, Error>(Status.Complete(run {
                val bytes2 = bytes.sliceSkip(1)
                if (!seenObsText) {
                    // all bytes up till `i` must have been HTAB / SP / VCHAR
                    fromUtf8Unchecked(bytes2)
                } else {
                    // obs-text characters were found, so return the fallback empty string
                    ""
                }
            }))
        } else if (!(b1 == 0x09 || b1 == 32u.toUByte() || (0x21..0x7E).contains(b1) || b1 >= 0x80)) {
            return RustResult.Err<String, Error>(Error.Status)
        } else if (b1 >= 0x80) {
            seenObsText = true
        }
    }
}

internal fun parseToken(bytes: Bytes): Result<String> {
    val b1 = when (val matchVal = bytes.next()) {
        null -> {
            return RustResult.Ok<String, Error>(Status.Partial())
        }
        else -> {
            val b = matchVal
            b
        }
    }
    if (!isMethodToken(b1)) {
        // First char must be a token char, it can't be a space which would indicate an empty token.
        return RustResult.Err<String, Error>(Error.Token)
    }
    while (true) {
        val b3 = when (val matchVal1 = bytes.next()) {
            null -> {
                return RustResult.Ok<String, Error>(Status.Partial())
            }
            else -> {
                val b2 = matchVal1
                b2
            }
        }
        if (b3 == 32u.toUByte()) {
            return RustResult.Ok<String, Error>(Status.Complete(fromUtf8Unchecked(bytes.sliceSkip(1))))
        } else if (!isMethodToken(b3)) {
            return RustResult.Err<String, Error>(Error.Token)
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
                return RustResult.Ok<String, Error>(Status.Partial())
            }
            else -> {
                val b = matchVal
                b
            }
        } == 32u.toUByte()
    ) {
        // URI must have at least one char
        if (end == start) {
            return RustResult.Err<String, Error>(Error.Token)
        }
        // SAFETY: all bytes up till `i` must have been `isToken` and therefore also utf-8.
        run {
            val matchVal1 = fromUtf8(bytes.sliceSkip(1))
            when (matchVal1) { is RustResult.Ok<*, *> -> {
                val uri = matchVal1.okValue()
                RustResult.Ok<String, Error>(Status.Complete(uri))
            }; is RustResult.Err<*, *> -> {
                RustResult.Err<String, Error>(Error.Token)
            } }
        }
    } else {
        RustResult.Err<String, Error>(Error.Token)
    }
}

internal fun parseCode(bytes: Bytes): Result<UShort> {
    val hundreds = expect(bytes, next, 48u.toUByte(), 57u.toUByte(), Err, Error, Status)
    val tens = expect(bytes, next, 48u.toUByte(), 57u.toUByte(), Err, Error, Status)
    val ones = expect(bytes, next, 48u.toUByte(), 57u.toUByte(), Err, Error, Status)
    return RustResult.Ok<UShort, Error>(Status.Complete((((hundreds - 48u.toUByte()).toUShort() * 100u.toUShort() + (tens - 48u.toUByte()).toUShort() * 10u.toUShort()).toUShort() + (ones - 48u.toUByte()).toUShort()).toUShort()))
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
 * val buf = "Host: foo.bar\nAccept: * / *\n\nblah blah".encodeToByteArray()
 * val headers = MutableList(4) { EMPTY_HEADER }
 * check((httparse.parseHeaders(buf, headers)).rustEquals(RustResult.Ok(httparse.Status.Complete(Pair(27, listOf(httparse.Header(name = "Host", value = "foo.bar".encodeToByteArray().map { it.toUByte() }), httparse.Header(name = "Accept", value = "* / *".encodeToByteArray().map { it.toUByte() })))))))
 * ```
 */
public fun parseHeaders(src: List<UByte>, dst: MutableList<Header>): Result<Pair<Int, List<Header>>> {
    val iter = Bytes.new(src)
    val pos =
        when (val matchVal = when (val tryResult = parseHeadersIter(dst, iter, HeaderParserConfig.default())) { is RustResult.Ok<*, *> -> tryResult.okValue(); is RustResult.Err<*, *> -> return RustResult.Err<Pair<Int, List<Header>>, Error>(tryResult.errValue()) }) {
            is Status.Complete -> {
                val (v) = matchVal
                v
            }
            is Status.Partial -> {
                return RustResult.Ok<Pair<Int, List<Header>>, Error>(Status.Partial())
            }
        }
    return RustResult.Ok<Pair<Int, List<Header>>, Error>(Status.Complete(Pair(pos, dst)))
}

internal fun parseHeadersIter(headers: MutableList<Header>, bytes: Bytes, config: HeaderParserConfig): Result<Int> = parseHeadersIterUninit(deinitSliceMut(headers), bytes, config)

internal fun <T> deinitSliceMut(s: MutableList<T>): MutableList<MaybeUninit<T>> {
    val s1: MutPtr = NonNull.from(s).asPtr()
    val s2 = MutPtr(s1.rawAddress, s1.rawMeta)
    return rustDerefPtr<MutableList<MaybeUninit<T>>>(s2)
}

internal fun <T> assumeInitSlice(s: MutableList<MaybeUninit<T>>): MutableList<T> {
    val s1: MutPtr = NonNull.from(s).asPtr()
    val s2 = MutPtr(s1.rawAddress, s1.rawMeta)
    return rustDerefPtr<MutableList<T>>(s2)
}

// Function which parsers headers into uninitialized buffer.
//
// Guarantees that it doesn't write garbage, so casting
// [Header] -> [MaybeUninit<Header>]
// is safe here.
//
// Also it promises `headers` get shrunk to number of initialized headers,
// so casting the other way around after calling this function is safe
//
internal fun parseHeadersIterUninit(headers: MutableList<MaybeUninit<Header>>, bytes: Bytes, config: HeaderParserConfig): Result<Int> {
    // Flow of this function is pretty complex, especially with macros,
    // so this struct makes sure we shrink `headers` to only parsed ones.
    // Comparing to previous code, this only may introduce some additional
    // instructions in case of early return
    open class ShrinkOnDrop(
        public var headers: MutableList<MaybeUninit<Header>>,
        public var numHeaders: Int,
    ) {
        public open fun drop() {
            val headers1 = take(this.headers, { mutableListOf() })
            // SAFETY: numHeaders is the number of initialized headers
            val headers2 = headers1.subList(0, this.numHeaders)
            this.headers = headers2
        }
    }
    val autoshrink = ShrinkOnDrop(headers = headers, numHeaders = 0)
    // Track starting pointer to calculate the number of bytes parsed.
    val start = bytes.asRef().asPtr().rawAddress.toInt()
    var result = RustResult.Err<Int, Error>(Error.TooManyHeaders)
    val iter = ArrayDeque(autoshrink.headers)
    while (true) {
        // Return the error `$ err` if `ignoreInvalidHeadersInResponses`
        // is false, otherwise find the end of the current line and resume
        // parsing on the next one.
        // a newline here means the head is over!
        val b1 = when (val matchVal = bytes.next()) {
            null -> {
                return RustResult.Ok<Int, Error>(Status.Partial())
            }
            else -> {
                val b = matchVal
                b
            }
        }
        if (b1 == 13u.toUByte()) {
            when (val matchVal2 = when (val matchVal1 = bytes.next()) {
                null -> {
                    return RustResult.Ok<Int, Error>(Status.Partial())
                }
                else -> {
                    val b2 = matchVal1
                    b2
                }
            }) {
                10u.toUByte() -> {
                    val v = matchVal2
                    v
                }
                else -> {
                    return RustResult.Err<Int, Error>(Error.NewLine)
                }
            }
            val end = bytes.asRef().asPtr().rawAddress.toInt()
            result = RustResult.Ok<Int, Error>(Status.Complete(end - start))
            break
        }
        if (b1 == 10u.toUByte()) {
            val end1 = bytes.asRef().asPtr().rawAddress.toInt()
            result = RustResult.Ok<Int, Error>(Status.Complete(end1 - start))
            break
        }
        if (!isHeaderNameToken(b1)) {
            if (config.allowSpaceBeforeFirstHeaderName && autoshrink.numHeaders == 0 && (b1 == 32u.toUByte() || b1 == 9u.toUByte())) {
                // advance past white space and then try parsing header again
                while (true) {
                    val matchVal3 = bytes.peek()
                    if (matchVal3 == null) break
                    val peek = matchVal3
                    if (peek == 32u.toUByte() || peek == 9u.toUByte()) {
                        when (val matchVal4 = bytes.next()) {
                            null -> {
                                return RustResult.Ok<Int, Error>(Status.Partial())
                            }
                            else -> {
                                val b3 = matchVal4
                                b3
                            }
                        }
                    } else {
                        break
                    }
                }
                bytes.slice()
                continue
            } else {
                if (!config.ignoreInvalidHeaders) {
                    return RustResult.Err<Int, Error>(Error.HeaderName)
                }
                var b4 = b1
                while (true) {
                    if (b4 == 13u.toUByte()) {
                        when (val matchVal6 = when (val matchVal5 = bytes.next()) {
                            null -> {
                                return RustResult.Ok<Int, Error>(Status.Partial())
                            }
                            else -> {
                                val b5 = matchVal5
                                b5
                            }
                        }) {
                            10u.toUByte() -> {
                                val v1 = matchVal6
                                v1
                            }
                            else -> {
                                return RustResult.Err<Int, Error>(Error.HeaderName)
                            }
                        }
                        break
                    }
                    if (b4 == 10u.toUByte()) {
                        break
                    }
                    if (b4 == 0u.toUByte()) {
                        return RustResult.Err<Int, Error>(Error.HeaderName)
                    }
                    b4 = when (val matchVal7 = bytes.next()) {
                        null -> {
                            return RustResult.Ok<Int, Error>(Status.Partial())
                        }
                        else -> {
                            val b6 = matchVal7
                            b6
                        }
                    }
                }
                bytes.slice()
                continue
            }
        }
        val headerName: String =
            run loopBlock3@{
                while (true) {
                    matchHeaderNameVectored(bytes)
                    var b8 = when (val matchVal8 = bytes.next()) {
                        null -> {
                            return RustResult.Ok<Int, Error>(Status.Partial())
                        }
                        else -> {
                            val b7 = matchVal8
                            b7
                        }
                    }
                    // SAFETY: previously bumped by 1 with next! -> always safe.
                    val bslice = bytes.sliceSkip(1)
                    // SAFETY: previous call to matchHeaderNameVectored ensured all bytes are valid
                    // header name chars, and as such also valid utf-8.
                    val name = fromUtf8Unchecked(bslice)
                    if (b8 == 58u.toUByte()) {
                        return@loopBlock3 name
                    }
                    if (config.allowSpacesAfterHeaderName) {
                        while (b8 == 32u.toUByte() || b8 == 9u.toUByte()) {
                            b8 = when (val matchVal9 = bytes.next()) {
                                null -> {
                                    return RustResult.Ok<Int, Error>(Status.Partial())
                                }
                                else -> {
                                    val b9 = matchVal9
                                    b9
                                }
                            }
                            if (b8 == 58u.toUByte()) {
                                bytes.slice()
                                return@loopBlock3 name
                            }
                        }
                    }
                    if (!config.ignoreInvalidHeaders) {
                        return RustResult.Err<Int, Error>(Error.HeaderName)
                    }
                    var b10 = b8
                    while (true) {
                        if (b10 == 13u.toUByte()) {
                            when (val matchVal11 = when (val matchVal10 = bytes.next()) {
                                null -> {
                                    return RustResult.Ok<Int, Error>(Status.Partial())
                                }
                                else -> {
                                    val b11 = matchVal10
                                    b11
                                }
                            }) {
                                10u.toUByte() -> {
                                    val v2 = matchVal11
                                    v2
                                }
                                else -> {
                                    return RustResult.Err<Int, Error>(Error.HeaderName)
                                }
                            }
                            break
                        }
                        if (b10 == 10u.toUByte()) {
                            break
                        }
                        if (b10 == 0u.toUByte()) {
                            return RustResult.Err<Int, Error>(Error.HeaderName)
                        }
                        b10 = when (val matchVal12 = bytes.next()) {
                            null -> {
                                return RustResult.Ok<Int, Error>(Status.Partial())
                            }
                            else -> {
                                val b12 = matchVal12
                                b12
                            }
                        }
                    }
                    bytes.slice()
                    continue
                }
                error("unreachable")
            }
        var b13: Any?
        val valueSlice =
            while (true) {
                // eat white space between colon and value
                run loopBlock4@{
                    while (true) {
                        b13 = when (val matchVal13 = bytes.next()) {
                            null -> {
                                return RustResult.Ok<Int, Error>(Status.Partial())
                            }
                            else -> {
                                val b14 = matchVal13
                                b14
                            }
                        }
                        if (b13 == 32u.toUByte() || b13 == 9u.toUByte()) {
                            bytes.slice()
                            continue
                        }
                        if (isHeaderValueToken(b13)) {
                            break
                        }
                        if (b13 == 13u.toUByte()) {
                            when (val matchVal15 = when (val matchVal14 = bytes.next()) {
                                null -> {
                                    return RustResult.Ok<Int, Error>(Status.Partial())
                                }
                                else -> {
                                    val b15 = matchVal14
                                    b15
                                }
                            }) {
                                10u.toUByte() -> {
                                    val v3 = matchVal15
                                    v3
                                }
                                else -> {
                                    return RustResult.Err<Int, Error>(Error.HeaderValue)
                                }
                            }
                        } else if (b13 != 10u.toUByte()) {
                            if (!config.ignoreInvalidHeaders) {
                                return RustResult.Err<Int, Error>(Error.HeaderValue)
                            }
                            var b16 = b13
                            while (true) {
                                if (b16 == 13u.toUByte()) {
                                    when (val matchVal17 = when (val matchVal16 = bytes.next()) {
                                        null -> {
                                            return RustResult.Ok<Int, Error>(Status.Partial())
                                        }
                                        else -> {
                                            val b17 = matchVal16
                                            b17
                                        }
                                    }) {
                                        10u.toUByte() -> {
                                            val v4 = matchVal17
                                            v4
                                        }
                                        else -> {
                                            return RustResult.Err<Int, Error>(Error.HeaderValue)
                                        }
                                    }
                                    break
                                }
                                if (b16 == 10u.toUByte()) {
                                    break
                                }
                                if (b16 == 0u.toUByte()) {
                                    return RustResult.Err<Int, Error>(Error.HeaderValue)
                                }
                                b16 = when (val matchVal18 = bytes.next()) {
                                    null -> {
                                        return RustResult.Ok<Int, Error>(Status.Partial())
                                    }
                                    else -> {
                                        val b18 = matchVal18
                                        b18
                                    }
                                }
                            }
                            bytes.slice()
                            continue
                        }
                        if (config.allowObsoleteMultilineHeaders) {
                            when (bytes.peek()) {
                                null -> {
                                    return RustResult.Ok<Int, Error>(Status.Partial())
                                }
                                32u.toUByte() -> {
                                    continue
                                }
                                9u.toUByte() -> {
                                    continue
                                }
                                else -> {}
                            }
                        }
                        val whitespaceSlice = bytes.slice()
                        // This produces an empty slice that points to the beginning
                        // of the whitespace.
                        return@loopBlock4 ((whitespaceSlice).subList(0, 0))
                    }
                    error("unreachable")
                }
                run loopBlock5@{
                    while (true) {
                        // parse value till EOL
                        matchHeaderValueVectored(bytes)
                        val b20 = when (val matchVal20 = bytes.next()) {
                            null -> {
                                return RustResult.Ok<Int, Error>(Status.Partial())
                            }
                            else -> {
                                val b19 = matchVal20
                                b19
                            }
                        }
                        // foundCtl
                        val skip =
                            if (b20 == 13u.toUByte()) {
                                when (val matchVal22 = when (val matchVal21 = bytes.next()) {
                                    null -> {
                                        return RustResult.Ok<Int, Error>(Status.Partial())
                                    }
                                    else -> {
                                        val b21 = matchVal21
                                        b21
                                    }
                                }) {
                                    10u.toUByte() -> {
                                        val v5 = matchVal22
                                        v5
                                    }
                                    else -> {
                                        return RustResult.Err<Int, Error>(Error.HeaderValue)
                                    }
                                }
                                2
                            } else if (b20 == 10u.toUByte()) {
                                1
                            } else {
                                if (!config.ignoreInvalidHeaders) {
                                    return RustResult.Err<Int, Error>(Error.HeaderValue)
                                }
                                var b22 = b20
                                while (true) {
                                    if (b22 == 13u.toUByte()) {
                                        when (val matchVal24 = when (val matchVal23 = bytes.next()) {
                                            null -> {
                                                return RustResult.Ok<Int, Error>(Status.Partial())
                                            }
                                            else -> {
                                                val b23 = matchVal23
                                                b23
                                            }
                                        }) {
                                            10u.toUByte() -> {
                                                val v6 = matchVal24
                                                v6
                                            }
                                            else -> {
                                                return RustResult.Err<Int, Error>(Error.HeaderValue)
                                            }
                                        }
                                        break
                                    }
                                    if (b22 == 10u.toUByte()) {
                                        break
                                    }
                                    if (b22 == 0u.toUByte()) {
                                        return RustResult.Err<Int, Error>(Error.HeaderValue)
                                    }
                                    b22 = when (val matchVal25 = bytes.next()) {
                                        null -> {
                                            return RustResult.Ok<Int, Error>(Status.Partial())
                                        }
                                        else -> {
                                            val b24 = matchVal25
                                            b24
                                        }
                                    }
                                }
                                bytes.slice()
                                continue
                            }
                        if (config.allowObsoleteMultilineHeaders) {
                            when (bytes.peek()) {
                                null -> {
                                    return RustResult.Ok<Int, Error>(Status.Partial())
                                }
                                32u.toUByte() -> {
                                    continue
                                }
                                9u.toUByte() -> {
                                    continue
                                }
                                else -> {}
                            }
                        }
                        // SAFETY: having just checked that a newline exists, it's safe to skip it.
                        run {
                            return@loopBlock5 bytes.sliceSkip(skip)
                        }
                    }
                    error("unreachable")
                }
            }
        var uninitHeader =
            when (val matchVal27 = iter.removeFirstOrNull()) {
                null -> {
                    break
                }
                else -> {
                    val header = matchVal27
                    header
                }
            }
        // trim trailing whitespace in the header
        val headerValue =
            when (val matchVal28 = valueSlice.iter().indexOfLast({ b25 -> b25 != 32u.toUByte() && b25 != 9u.toUByte() && b25 != 13u.toUByte() && b25 != 10u.toUByte() }).takeIf { it >= 0 }) {
                null -> {
                    // There is no non-whitespace character. This can only happen when valueSlice is
                    // empty.
                    valueSlice
                }
                else -> {
                    val lastVisible = matchVal28
                    // There is at least one non-whitespace character.
                    valueSlice[0 until lastVisible + 1]
                }
            }
        uninitHeader = MaybeUninit.new(Header(name = headerName, value = headerValue), NativeHandleTypeLayout<Header>())
        autoshrink.numHeaders += 1
    }
    return result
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
 * val buf = "4\r\nRust\r\n0\r\n\r\n".encodeToByteArray()
 * check((httparse.parseChunkSize(buf)).rustEquals(RustResult.Ok(httparse.Status.Complete(Pair(3, 4)))))
 * ```
 */
public fun parseChunkSize(buf: List<UByte>): io.github.kotlinmania.rustlang.core.result.Result<Status<Pair<Int, ULong>>, InvalidChunkSize> {
    val RADIX: ULong = 16uL
    val bytes = Bytes.new(buf)
    var size = 0uL
    var inChunkSize = true
    var inExt = false
    var count = 0
    while (true) {
        val b1 = when (val matchVal = bytes.next()) {
            null -> {
                return RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Partial())
            }
            else -> {
                val b = matchVal
                b
            }
        }
        when {
            b1 in 48u.toUByte()..57u.toUByte() && inChunkSize -> {
                if (count > 15) {
                    return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                count += 1
                if (false && size > (ULong.MAX_VALUE / RADIX)) {
                    // actually unreachable(), because count stops the loop at 15 digits before
                    // we can reach u64.Max / RADIX == 0xfffffffffffffff, which requires 15 hex
                    // digits. This stops mirai reporting a false alarm regarding the `size *=
                    // RADIX` multiplication below.
                    return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                size *= RADIX
                size += (b1 - 48u.toUByte()).toULong()
            }
            b1 in 97u.toUByte()..102u.toUByte() && inChunkSize -> {
                if (count > 15) {
                    return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                count += 1
                if (false && size > (ULong.MAX_VALUE / RADIX)) {
                    return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                size *= RADIX
                size += (b1 + 10u.toUByte() - 97u.toUByte()).toULong()
            }
            b1 in 65u.toUByte()..70u.toUByte() && inChunkSize -> {
                if (count > 15) {
                    return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                count += 1
                if (false && size > (ULong.MAX_VALUE / RADIX)) {
                    return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
                }
                size *= RADIX
                size += (b1 + 10u.toUByte() - 65u.toUByte()).toULong()
            }
            b1 == 13u.toUByte() -> {
                when (when (val matchVal1 = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Partial())
                    }
                    else -> {
                        val b2 = matchVal1
                        b2
                    }
                }) {
                    10u.toUByte() -> {
                        break
                    }
                    else -> {
                        return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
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
                return RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())
            }
        }
    }
    return RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Complete(Pair(bytes.pos(), size)))
}
