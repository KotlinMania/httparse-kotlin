// port-lint: tests simd/swar.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.httparse.simd

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.num.fromLeBytes
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

public class SwarInlineTests {
    @kotlin.test.Test
    public fun testIsHeaderValueBlock() {
        val isHeaderValueBlock = { b: ByteBlock -> matchHeaderValueChar8Swar(b) == BLOCK_SIZE }
        // 0..32 => false
        for (at in 0u until 32u) {
            val b = at.toUByte()
            check(!isHeaderValueBlock(UByteArray(BLOCK_SIZE.toIndex()) { b })) { "b=$b" }
        }
        // 32..=126 => true
        for (at1 in 32u.toUByte()..126u.toUByte()) {
            val b1 = at1.toUByte()
            check(isHeaderValueBlock(UByteArray(BLOCK_SIZE.toIndex()) { b1 })) { "b=$b1" }
        }
        // 127 => false
        check(!isHeaderValueBlock(UByteArray(BLOCK_SIZE.toIndex()) { 127u.toUByte() })) { "b=${127u.toUByte()}" }
        // 128..=255 => true
        for (at2 in 128u.toUByte()..255u.toUByte()) {
            val b2 = at2.toUByte()
            check(isHeaderValueBlock(UByteArray(BLOCK_SIZE.toIndex()) { b2 })) { "b=$b2" }
        }
        if (Usize.BITS == 64u) {
            run {
                // A few sanity checks on non-uniform bytes for safe-measure
                check(!isHeaderValueBlock("foo.com\n".encodeToByteArray().toUByteArray()))
                check(!isHeaderValueBlock("o.com\r\nU".encodeToByteArray().toUByteArray()))
            }
        }
    }

    @kotlin.test.Test
    public fun testIsUriBlock() {
        val isUriBlock = { b: ByteBlock -> matchUriChar8Swar(b) == BLOCK_SIZE }
        // 0..33 => false
        for (at in 0u until 33u) {
            val b = at.toUByte()
            check(!isUriBlock(UByteArray(BLOCK_SIZE.toIndex()) { b })) { "b=$b" }
        }
        // 33..=126 => true
        for (at1 in 33u.toUByte()..126u.toUByte()) {
            val b1 = at1.toUByte()
            check(isUriBlock(UByteArray(BLOCK_SIZE.toIndex()) { b1 })) { "b=$b1" }
        }
        // 127 => false
        check(!isUriBlock(UByteArray(BLOCK_SIZE.toIndex()) { 127u.toUByte() })) { "b=${127u.toUByte()}" }
        // 128..=255 => true
        for (at2 in 128u.toUByte()..255u.toUByte()) {
            val b2 = at2.toUByte()
            check(isUriBlock(UByteArray(BLOCK_SIZE.toIndex()) { b2 })) { "b=$b2" }
        }
    }

    @kotlin.test.Test
    public fun testOffsetnz() {
        val seq = UByteArray(BLOCK_SIZE.toIndex()) { 0u.toUByte() }
        for (i in 0u.toUsize() until BLOCK_SIZE) {
            val seq1 = seq.copyOf()
            seq1[i] = 1u.toUByte()
            val x = Usize.fromLeBytes(seq1)
            check(offsetnz(x) == i)
        }
    }
}
