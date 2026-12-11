package io.github.kotlinmania.httparse.simd

import io.github.kotlinmania.httparse.iter.Bytes

public fun matchHeaderNameVectored(b: Bytes) {
    io.github.kotlinmania.httparse.matchHeaderNameVectored(b)
}

public fun matchUriVectored(b: Bytes) {
    // SAFETY: calls are guarded by a compile time feature check
    io.github.kotlinmania.httparse.simd.runtime.matchUriVectored(b)
}

public fun matchHeaderValueVectored(b: Bytes) {
    // SAFETY: calls are guarded by a compile time feature check
    io.github.kotlinmania.httparse.simd.runtime.matchHeaderValueVectored(b)
}
