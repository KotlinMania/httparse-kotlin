// port-lint: tests simd/neon.rs
package io.github.kotlinmania.httparse.simd.neon

import io.github.kotlinmania.httparse.HEADER_VALUE_MAP
import io.github.kotlinmania.httparse.TOKEN_MAP
import io.github.kotlinmania.httparse.URI_MAP
import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.arch.aarch64.*

public fun interface FnCallback {
    public operator fun invoke(bytes: Bytes)
}

internal fun byteIsAllowed(byte: UByte, f: FnCallback): Boolean {
    val slice = MutableList(16) { 95u.toUByte() }
    slice[10] = byte
    val bytes = Bytes.new(slice.asList())
    f(bytes)
    return when (val matchVal = bytes.pos()) {
        16 -> true
        10 -> false
        else -> {
            val x = matchVal
            error("unexpected pos: $x")
        }
    }
}

public class NeonAndroidNativeArm64InlineTests {
    @kotlin.test.Test
    public fun neonCodeMatchesUriCharsTable() {
        run {
            check(byteIsAllowed(95u.toUByte(), ::matchUriVectored))
            for ((b, allowed) in URI_MAP.iter().cloned().mapIndexed { index, item -> Pair(index, item) }) {
                check(byteIsAllowed(b.toUByte(), ::matchUriVectored) == allowed)
            }
        }
    }

    @kotlin.test.Test
    public fun neonCodeMatchesHeaderValueCharsTable() {
        run {
            check(byteIsAllowed(95u.toUByte(), ::matchHeaderValueVectored))
            for ((b, allowed) in HEADER_VALUE_MAP.iter().cloned().mapIndexed { index, item -> Pair(index, item) }) {
                check(byteIsAllowed(b.toUByte(), ::matchHeaderValueVectored) == allowed)
            }
        }
    }

    @kotlin.test.Test
    public fun neonCodeMatchesHeaderNameCharsTable() {
        run {
            check(byteIsAllowed(95u.toUByte(), ::matchHeaderNameVectored))
            for ((b, allowed) in TOKEN_MAP.iter().cloned().mapIndexed { index, item -> Pair(index, item) }) {
                check(byteIsAllowed(b.toUByte(), ::matchHeaderNameVectored) == allowed)
            }
        }
    }
}
