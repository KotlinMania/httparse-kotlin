// port-lint: tests simd/avx2.rs
package io.github.kotlinmania.httparse.simd.avx2

import io.github.kotlinmania.httparse.HEADER_VALUE_MAP
import io.github.kotlinmania.httparse.URI_MAP
import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.arch.x8664.*

public fun interface FnCallback {
    public operator fun invoke(bytes: Bytes)
}

internal fun byteIsAllowed(byte: UByte, f: FnCallback): Boolean {
    val slice =
        listOf(
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            byte,
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
            95u.toUByte(),
        )
    val bytes = Bytes.new(slice.asList())
    f(bytes)
    return when (bytes.pos()) {
        32 -> true
        26 -> false
        else -> error("unreachable")
    }
}

public class Avx2AndroidNativeX64InlineTests {
    @kotlin.test.Test
    public fun avx2CodeMatchesUriCharsTable() {
        if (!isX86FeatureDetected("avx2")) {
            return
        }
        run {
            check(byteIsAllowed(95u.toUByte(), ::matchUriVectored))
            for ((b, allowed) in URI_MAP.iter().cloned().mapIndexed { index, item -> Pair(index, item) }) {
                check(byteIsAllowed(b.toUByte(), ::matchUriVectored) == allowed)
            }
        }
    }

    @kotlin.test.Test
    public fun avx2CodeMatchesHeaderValueCharsTable() {
        if (!isX86FeatureDetected("avx2")) {
            return
        }
        run {
            check(byteIsAllowed(95u.toUByte(), ::matchHeaderValueVectored))
            for ((b, allowed) in HEADER_VALUE_MAP.iter().cloned().mapIndexed { index, item -> Pair(index, item) }) {
                check(byteIsAllowed(b.toUByte(), ::matchHeaderValueVectored) == allowed)
            }
        }
    }
}
