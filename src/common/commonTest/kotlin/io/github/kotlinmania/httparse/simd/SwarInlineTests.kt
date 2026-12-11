// port-lint: tests simd/swar.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.httparse.simd

public class SwarInlineTests {
    @kotlin.test.Test
    public fun testIsHeaderValueBlock() {
        val isHeaderValueBlock = { b: ByteBlock -> matchHeaderValueChar8Swar(b) == BLOCK_SIZE }
        // 0..32 => false
        for (b in 0u until 32u.toUByte()) {
            check(!isHeaderValueBlock(UByteArray(BLOCK_SIZE) { b })) { "b=$b" }
        }
        // 32..=126 => true
        for (b1 in 32u.toUByte()..126u.toUByte()) {
            check(isHeaderValueBlock(UByteArray(BLOCK_SIZE) { b1 })) { "b=$b1" }
        }
        // 127 => false
        check(!isHeaderValueBlock(UByteArray(BLOCK_SIZE) { 127u.toUByte() })) { "b=${127u.toUByte()}" }
        // 128..=255 => true
        for (b2 in 128u.toUByte()..255u.toUByte()) {
            check(isHeaderValueBlock(UByteArray(BLOCK_SIZE) { b2 })) { "b=$b2" }
        }
        run {
            // A few sanity checks on non-uniform bytes for safe-measure
            check(!isHeaderValueBlock("foo.com\n".encodeToByteArray()))
            check(!isHeaderValueBlock("o.com\r\nU".encodeToByteArray()))
        }
    }

    @kotlin.test.Test
    public fun testIsUriBlock() {
        val isUriBlock = { b: ByteBlock -> matchUriChar8Swar(b) == BLOCK_SIZE }
        // 0..33 => false
        for (b in 0u until 33u.toUByte()) {
            check(!isUriBlock(UByteArray(BLOCK_SIZE) { b })) { "b=$b" }
        }
        // 33..=126 => true
        for (b1 in 33u.toUByte()..126u.toUByte()) {
            check(isUriBlock(UByteArray(BLOCK_SIZE) { b1 })) { "b=$b1" }
        }
        // 127 => false
        check(!isUriBlock(UByteArray(BLOCK_SIZE) { 127u.toUByte() })) { "b=${127u.toUByte()}" }
        // 128..=255 => true
        for (b2 in 128u.toUByte()..255u.toUByte()) {
            check(isUriBlock(UByteArray(BLOCK_SIZE) { b2 })) { "b=$b2" }
        }
    }

    @kotlin.test.Test
    public fun testOffsetnz() {
        val seq = MutableList(BLOCK_SIZE) { 0u.toUByte() }
        for (i in 0 until BLOCK_SIZE) {
            val seq1 = seq
            seq1[i] = 1u.toUByte()
            val x =
                run {
                    val bytesTmp0 = seq1
                    ((bytesTmp0[3].toInt() shl 24) or (bytesTmp0[2].toInt() shl 16) or (bytesTmp0[1].toInt() shl 8) or bytesTmp0[0].toInt())
                }
            check(offsetnz(x) == i)
        }
    }
}
