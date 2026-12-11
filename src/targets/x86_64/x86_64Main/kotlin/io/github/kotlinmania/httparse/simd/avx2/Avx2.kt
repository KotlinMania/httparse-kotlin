// port-lint: source simd/avx2.rs
package io.github.kotlinmania.httparse.simd.avx2

import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.arch.x8664.*
import io.github.kotlinmania.rustlang.core.num.trailingZeros
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public fun matchUriVectored(bytes: Bytes) {
    while (bytes.asRef().len() >= 32) {
        val advance = matchUrlChar32Avx(bytes.asRef())
        bytes.advance(advance)
        if (advance != 32) {
            return
        }
    }
    // NOTE: use SWAR for <32B, more efficient than falling back to SSE4.2
    io.github.kotlinmania.httparse.simd.matchUriVectored(bytes)
}

internal fun matchUrlChar32Avx(buf: List<UByte>): Int {
    // NOTE: This check might be not necessary since this function is only used in
    // `matchUriVectored` where buffer overflow is taken care of.
    check(buf.size >= 32)
    // pointer to buffer
    val ptr = buf.asPtr()
    // %x21-%x7e %x80-%xff
    //
    // Character ranges allowed by this function, can also be interpreted as:
    // 33 =< (x != 127) =< 255
    //
    // Create a vector full of DEL (0x7f) characters.
    val del: M256i = mm256Set1Epi8(0x7f)
    // Create a vector full of exclamation mark (!) (0x21) characters.
    // Used as lower threshold, characters in URLs cannot be smaller than this.
    val low: M256i = mm256Set1Epi8(0x21)
    // Load a chunk of 32 bytes from `ptr` as a vector.
    // We can check 32 bytes in parallel at most with AVX2 since
    // YMM registers can only have 256 bits most.
    val dat = mm256LddquSi256(ptr)
    // unsigned comparison dat >= LOW
    //
    // `_mm256_max_epu8` creates a new vector by comparing vectors `dat` and `LOW`
    // and picks the max. values from each for all indices.
    // So if a byte in `dat` is <= 32, it'll be represented as 33
    // which is the smallest valid character.
    //
    // Then, we compare the new vector with `dat` for equality.
    //
    // `_mm256_cmpeq_epi8` returns a new vector where;
    // * matching bytes are set to 0xFF (all bits set),
    // * nonmatching bytes are set to 0 (no bits set).
    val low1 = mm256CmpeqEpi8(mm256MaxEpu8(dat, low), dat)
    // Similar to what we did before, but now invalid characters are set to 0xFF.
    val del1 = mm256CmpeqEpi8(dat, del)
    // We glue the both comparisons via `_mm256_andnot_si256`.
    //
    // Since the representation of truthiness differ in these comparisons,
    // we are in need of bitwise NOT to convert valid characters of `del`.
    val bit = mm256AndnotSi256(del1, low1)
    // This creates a bitmask from the most significant bit of each byte.
    // Simply, we're converting a vector value to scalar value here.
    val res = mm256MovemaskEpi8(bit).toUInt()
    // Count trailing zeros to find the first encountered invalid character.
    // Bitwise NOT is required once again to flip truthiness.
    // Note: use .trailingOnes() once MSRV >= 1.46
    return (res.inv()).trailingZeros().toInt()
}

public fun matchHeaderValueVectored(bytes: Bytes) {
    while (bytes.asRef().len() >= 32) {
        val advance = matchHeaderValueChar32Avx(bytes.asRef())
        bytes.advance(advance)
        if (advance != 32) {
            return
        }
    }
    // NOTE: use SWAR for <32B, more efficient than falling back to SSE4.2
    io.github.kotlinmania.httparse.simd.matchHeaderValueVectored(bytes)
}

internal fun matchHeaderValueChar32Avx(buf: List<UByte>): Int {
    check(buf.size >= 32)
    val ptr = buf.asPtr()
    // %x09 %x20-%x7e %x80-%xff
    // Create a vector full of horizontal tab (\t) (0x09) characters.
    val tab: M256i = mm256Set1Epi8(0x09)
    // Create a vector full of DEL (0x7f) characters.
    val del: M256i = mm256Set1Epi8(0x7f)
    // Create a vector full of space (0x20) characters.
    val low: M256i = mm256Set1Epi8(0x20)
    // Load a chunk of 32 bytes from `ptr` as a vector.
    val dat = mm256LddquSi256(ptr)
    // unsigned comparison dat >= LOW
    //
    // Same as what we do in `matchUrlChar32Avx`.
    // This time the lower threshold is set to space character though.
    val low1 = mm256CmpeqEpi8(mm256MaxEpu8(dat, low), dat)
    // Check if `dat` includes `TAB` characters.
    val tab1 = mm256CmpeqEpi8(dat, tab)
    // Check if `dat` includes `DEL` characters.
    val del1 = mm256CmpeqEpi8(dat, del)
    // Combine all comparisons together, notice that we're also using OR
    // to connect `low` and `tab` but flip bits of `del`.
    //
    // In the end, this is simply:
    // ~del & (low | tab)
    val bit = mm256AndnotSi256(del1, mm256OrSi256(low1, tab1))
    // This creates a bitmask from the most significant bit of each byte.
    // Creates a scalar value from vector value.
    val res = mm256MovemaskEpi8(bit).toUInt()
    // Count trailing zeros to find the first encountered invalid character.
    // Bitwise NOT is required once again to flip truthiness.
    // Note: use .trailingOnes() once MSRV >= 1.46
    return (res.inv()).trailingZeros().toInt()
}
