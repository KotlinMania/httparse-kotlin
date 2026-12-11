// port-lint: source simd/runtime.rs
package io.github.kotlinmania.httparse.simd.runtime

import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicU8
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering
import io.github.kotlinmania.rustlang.core.sync.atomic.load
import io.github.kotlinmania.rustlang.core.sync.atomic.new
import io.github.kotlinmania.rustlang.core.sync.atomic.store

public val AVX2: UByte = 1u.toUByte()

public val SSE42: UByte = 2u.toUByte()

public val NOP: UByte = 3u.toUByte()

internal fun detectRuntimeFeature(): UByte =
    if (isX86FeatureDetected("avx2")) {
        AVX2
    } else if (isX86FeatureDetected("sse4.2")) {
        SSE42
    } else {
        NOP
    }

public val RUNTIME_FEATURE: AtomicU8 = AtomicU8.new(0u.toUByte())

internal fun getRuntimeFeature(): UByte {
    var feature = RUNTIME_FEATURE.load(Ordering.Relaxed)
    if (feature == 0u.toUByte()) {
        feature = detectRuntimeFeature()
        RUNTIME_FEATURE.store(feature, Ordering.Relaxed)
    }
    return feature
}

public fun matchHeaderNameVectored(bytes: Bytes) {
    io.github.kotlinmania.httparse.simd.matchHeaderNameVectored(bytes)
}

public fun matchUriVectored(bytes: Bytes) {
    // SAFETY: calls are guarded by a feature check
    when (getRuntimeFeature()) {
        AVX2 -> matchUriVectored(bytes)
        SSE42 -> matchUriVectored(bytes)
        else -> io.github.kotlinmania.httparse.simd.matchUriVectored(bytes)
    }
}

public fun matchHeaderValueVectored(bytes: Bytes) {
    // SAFETY: calls are guarded by a feature check
    when (getRuntimeFeature()) {
        AVX2 -> matchHeaderValueVectored(bytes)
        SSE42 -> matchHeaderValueVectored(bytes)
        else -> io.github.kotlinmania.httparse.simd.matchHeaderValueVectored(bytes)
    }
}
