// port-lint: source simd/neon.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.httparse.simd.neon

import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.arch.aarch64.*
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public fun matchHeaderNameVectored(bytes: Bytes) {
    while (bytes.asRef().len() >= 16) {
        // SAFETY: ensured that there are at least 16 bytes remaining
        run {
            val advance = matchHeaderNameChar16Neon(bytes.asRef().asPtr())
            bytes.advance(advance)
            if (advance != 16) {
                return
            }
        }
    }
    io.github.kotlinmania.httparse.simd.matchHeaderNameVectored(bytes)
}

public fun matchHeaderValueVectored(bytes: Bytes) {
    while (bytes.asRef().len() >= 16) {
        // SAFETY: ensured that there are at least 16 bytes remaining
        run {
            val advance = matchHeaderValueChar16Neon(bytes.asRef().asPtr())
            bytes.advance(advance)
            if (advance != 16) {
                return
            }
        }
    }
    io.github.kotlinmania.httparse.simd.matchHeaderValueVectored(bytes)
}

public fun matchUriVectored(bytes: Bytes) {
    while (bytes.asRef().len() >= 16) {
        // SAFETY: ensured that there are at least 16 bytes remaining
        run {
            val advance = matchUrlChar16Neon(bytes.asRef().asPtr())
            bytes.advance(advance)
            if (advance != 16) {
                return
            }
        }
    }
    io.github.kotlinmania.httparse.simd.matchUriVectored(bytes)
}

internal fun bitSet(x: UByte): Boolean {
    // Validates if a byte is a valid header name character
    // https://tools.ietf.org/html/rfc7230#section-3.2.6
    return when (x) {
        in 48u.toUByte()..57u.toUByte(), in 97u.toUByte()..122u.toUByte(), in 65u.toUByte()..90u.toUByte(), 33u.toUByte(), 35u.toUByte(), 36u.toUByte(), 37u.toUByte(), 38u.toUByte(), 39u.toUByte(), 42u.toUByte(), 43u.toUByte(), 45u.toUByte(), 46u.toUByte(), 94u.toUByte(), 95u.toUByte(), 96u.toUByte(), 124u.toUByte(), 126u.toUByte() -> true
        else -> false
    }
}

// A 256-bit bitmap, split into two halves
// lower half contains bits whose higher nibble is <= 7
// higher half contains bits whose higher nibble is >= 8
internal fun buildBitmap(): Pair<UByteArray, UByteArray> {
    val bitmap07 = UByteArray(16) { 0u.toUByte() }
    // 0x00..0x7F
    val bitmap815 = UByteArray(16) { 0u.toUByte() }
    // 0x80..0xFF
    var i = 0
    while (i < 256) {
        if (bitSet(i.toUByte())) {
            // Nibbles
            val (lo, hi) = Pair(i and 0x0F, i shr 4)
            if (i < 128) {
                bitmap07[lo] = bitmap07[lo] or (((1u.toUByte()).toUInt() shl (hi.toInt())).toUByte())
            } else {
                bitmap815[lo] = bitmap815[lo] or (((1u.toUByte()).toUInt() shl (hi.toInt())).toUByte())
            }
        }
        i += 1
    }
    return Pair(bitmap07, bitmap815)
}

public val BITMAPS: Pair<UByteArray, UByteArray> = buildBitmap()

// NOTE: adapted from 256-bit version, with upper 128-bit ops commented out
internal fun matchHeaderNameChar16Neon(ptr: ConstPtr): Int {
    // let bitmap815 = vld1qU8(bitmap815.asPtr());
    // Initialize the bitmaskLookup.
    val BITMASK_LOOKUP_DATA: UByteArray = ubyteArrayOf(1u.toUByte(), 2u.toUByte(), 4u.toUByte(), 8u.toUByte(), 16u.toUByte(), 32u.toUByte(), 64u.toUByte(), 128u.toUByte(), 1u.toUByte(), 2u.toUByte(), 4u.toUByte(), 8u.toUByte(), 16u.toUByte(), 32u.toUByte(), 64u.toUByte(), 128u.toUByte())
    val bitmaps = BITMAPS
    // NOTE: ideally compile-time constants
    val (bitmap07, bitmap815) = bitmaps
    val bitmap071 = vld1qU8(bitmap07.asPtr())
    val bitmaskLookup = vld1qU8(BITMASK_LOOKUP_DATA.asPtr())
    // Load 16 input bytes.
    val input = vld1qU8(ptr)
    // Extract indices for row07.
    val indices07 = vandqU8(input, vdupqNU8(0x8F))
    // 0b10001111;
    // Extract indices for row815.
    // let msb = vandqU8(input, vdupqNU8(0x80));
    // let indices815 = veorqU8(indices07, msb);
    // Fetch row07 and row815.
    val row07 = vqtbl1qU8(bitmap071, indices07)
    // let row815 = vqtbl1qU8(bitmap815, indices815);
    // Calculate a bitmask, i.e. (1 << hiNibble % 8).
    val bitmask = vqtbl1qU8(bitmaskLookup, vshrqNU8(input, 4))
    // Choose rows halves depending on higher nibbles.
    // let bitsets = vorrqU8(row07, row815);
    val bitsets = row07
    // Finally check which bytes belong to the set.
    val tmp = vandqU8(bitsets, bitmask)
    val result = vceqqU8(tmp, bitmask)
    return offsetz(result).toInt()
}

internal fun matchUrlChar16Neon(ptr: ConstPtr): Int {
    val input = vld1qU8(ptr)
    // Check that b'!' <= and b != 127
    val result = vcleqU8(vdupqNU8(33u.toUByte()), input)
    // Disallow del
    val del = vceqqU8(input, vdupqNU8(0x7F))
    val result1 = vbicqU8(result, del)
    return offsetz(result1).toInt()
}

internal fun matchHeaderValueChar16Neon(ptr: ConstPtr): Int {
    val input = vld1qU8(ptr)
    // Check that b' ' <= and b != 127 or b == 9
    val result = vcleqU8(vdupqNU8(32u.toUByte()), input)
    // Allow tab
    val tab = vceqqU8(input, vdupqNU8(0x09))
    val result1 = vorrqU8(result, tab)
    // Disallow del
    val del = vceqqU8(input, vdupqNU8(0x7F))
    val result2 = vbicqU8(result1, del)
    return offsetz(result2).toInt()
}

internal fun offsetz(x: Uint8x16T): UInt {
    // NOT the vector since it's faster to operate with zeros instead
    return offsetnz(vmvnqU8(x))
}

internal fun offsetnz(x: Uint8x16T): UInt {
    fun clz(x1: ULong): UInt {
        // perf: rust will unroll this loop
        // and it's much faster than rbit + clz so voila
        for ((i, b) in (run { val rawBits = x1; ubyteArrayOf(rawBits.toUByte(), (rawBits shr 8).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 24).toUByte(), (rawBits shr 32).toUByte(), (rawBits shr 40).toUByte(), (rawBits shr 48).toUByte(), (rawBits shr 56).toUByte()) }
            .iter()).mapIndexed { index, item -> Pair(index, item) }) {
            if (b != 0u.toUByte()) {
                return i.toUInt()
            }
        }
        return 8u
        // Technically not reachable since zero-guarded
    }
    // Extract two u64
    val x1 = vreinterpretqU64U8(x)
    // Extract to general purpose registers to perform clz
    val low: ULong = vgetqLaneU64(x1, 0uL)
    val high: ULong = vgetqLaneU64(x1, 1uL)
    return if (low != 0uL) {
        clz(low)
    } else if (high != 0uL) {
        return 8u + clz(high)
    } else {
        return 16u
    }
}
