// port-lint: source simd/sse42.rs
package io.github.kotlinmania.httparse.simd.sse42

import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.arch.x8664.*
import io.github.kotlinmania.rustlang.core.num.trailingZeros
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public fun matchUriVectored(bytes: Bytes) {
    while (bytes.asRef().len() >= 16) {
        val advance = matchUrlChar16Sse(bytes.asRef())
        bytes.advance(advance)
        if (advance != 16) {
            return
        }
    }
    io.github.kotlinmania.httparse.simd.matchUriVectored(bytes)
}

internal fun matchUrlChar16Sse(buf: List<UByte>): Int {
    check(buf.size >= 16)
    val ptr = buf.asPtr()
    // %x21-%x7e %x80-%xff
    val del: M128i = mmSet1Epi8(0x7f)
    val low: M128i = mmSet1Epi8(0x21)
    val dat = mmLddquSi128(ptr)
    // unsigned comparison dat >= LOW
    val low1 = mmCmpeqEpi8(mmMaxEpu8(dat, low), dat)
    val del1 = mmCmpeqEpi8(dat, del)
    val bit = mmAndnotSi128(del1, low1)
    val res = mmMovemaskEpi8(bit).toUShort()
    // Note: use .trailingOnes() once MSRV >= 1.46
    return (res.inv()).trailingZeros().toInt()
}

public fun matchHeaderValueVectored(bytes: Bytes) {
    while (bytes.asRef().len() >= 16) {
        val advance = matchHeaderValueChar16Sse(bytes.asRef())
        bytes.advance(advance)
        if (advance != 16) {
            return
        }
    }
    io.github.kotlinmania.httparse.simd.matchHeaderValueVectored(bytes)
}

internal fun matchHeaderValueChar16Sse(buf: List<UByte>): Int {
    check(buf.size >= 16)
    val ptr = buf.asPtr()
    // %x09 %x20-%x7e %x80-%xff
    val tab: M128i = mmSet1Epi8(0x09)
    val del: M128i = mmSet1Epi8(0x7f)
    val low: M128i = mmSet1Epi8(0x20)
    val dat = mmLddquSi128(ptr)
    // unsigned comparison dat >= LOW
    val low1 = mmCmpeqEpi8(mmMaxEpu8(dat, low), dat)
    val tab1 = mmCmpeqEpi8(dat, tab)
    val del1 = mmCmpeqEpi8(dat, del)
    val bit = mmAndnotSi128(del1, mmOrSi128(low1, tab1))
    val res = mmMovemaskEpi8(bit).toUShort()
    // Note: use .trailingOnes() once MSRV >= 1.46
    return (res.inv()).trailingZeros().toInt()
}
