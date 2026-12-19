package io.github.kotlinmania.httparse

/**
 * An empty header, useful for constructing a `Header` array to pass in for
 * parsing.
 *
 * # Example
 *
 * ```kotlin
 * import httparse.EMPTY_HEADER
 *
 * val headers = List(64) { EMPTY_HEADER }
 * ```
 */
public val EMPTY_HEADER: Header
    get() = Header(name = "", value = "".encodeToByteArray().map { it.toUByte() })

// char codes to accept URI string.
// i.e. b'!' <= char and char != 127
// Note: Make a stricter checking for URI string?
public val URI_MAP: BooleanArray =
    run {
        // A single byte which is part of a method is not invalid
        // A subset of a method is a partial method, not invalid
        // A method, without the delimiting space, is a partial request
        // Regression test: assert that a partial read with just the method and
        // space results in a partial, rather than a token error from uri parsing.
        fun makeMap(): BooleanArray {
            val ret = BooleanArray(256) { false }
            var i = 0
            while (i < 256) {
                ret[i] =
                    when (i.toUByte()) {
                        in 33u.toUByte()..0x7eu.toUByte(), in 0x80u.toUByte()..0xFFu.toUByte() -> true
                        else -> false
                    }
                i += 1
            }
            return ret
        }
        makeMap()
    }

public val TOKEN_MAP: BooleanArray =
    run {
        fun makeMap(): BooleanArray {
            val ret = BooleanArray(256) { false }
            var i = 0
            while (i < 256) {
                ret[i] =
                    when (i.toUByte()) {
                        in 65u.toUByte()..90u.toUByte(), in 97u.toUByte()..122u.toUByte(), in 48u.toUByte()..57u.toUByte(), 33u.toUByte(), 35u.toUByte(), 36u.toUByte(), 37u.toUByte(), 38u.toUByte(), 39u.toUByte(), 42u.toUByte(), 43u.toUByte(), 45u.toUByte(), 46u.toUByte(), 94u.toUByte(), 95u.toUByte(), 96u.toUByte(), 124u.toUByte(), 126u.toUByte() -> true
                        else -> false
                    }
                i += 1
            }
            return ret
        }
        makeMap()
    }

public val HEADER_VALUE_MAP: BooleanArray =
    run {
        fun makeMap(): BooleanArray {
            val ret = BooleanArray(256) { false }
            var i = 0
            while (i < 256) {
                ret[i] =
                    when (i.toUByte()) {
                        9u.toUByte(), in 32u.toUByte()..0x7eu.toUByte(), in 0x80u.toUByte()..0xFFu.toUByte() -> true
                        else -> false
                    }
                i += 1
            }
            return ret
        }
        makeMap()
    }
