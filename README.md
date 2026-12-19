# httparse-kotlin in Kotlin

[![GitHub link](https://img.shields.io/badge/GitHub-KotlinMania%2Fhttparse--kotlin-blue.svg)](https://github.com/KotlinMania/httparse-kotlin)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.kotlinmania/httparse-kotlin)](https://central.sonatype.com/artifact/io.github.kotlinmania/httparse-kotlin)
[![Build status](https://img.shields.io/github/actions/workflow/status/KotlinMania/httparse-kotlin/ci.yml?branch=main)](https://github.com/KotlinMania/httparse-kotlin/actions)

This is a Kotlin Multiplatform line-by-line transliteration port of [`seanmonstar/httparse`](https://github.com/seanmonstar/httparse).

**Original Project:** This port is based on [`seanmonstar/httparse`](https://github.com/seanmonstar/httparse). All design credit and project intent belong to the upstream authors; this repository is a faithful port to Kotlin Multiplatform with no behavioural changes intended.

### Porting status

This is a verified **0.2.0** Kotlin Multiplatform port of `httparse` `1.10.1` (`tmp/httparse-1.10.1/`) built against `rust-lang-kotlin` `0.5.0` (Maven Local only while Sonatype Central Portal is paused) via `rust-kotlin` with `--cfg '!httparse_simd' --cfg miri` (portable SWAR backend, zero hand-edits in `src/common/commonMain/`). All 18 KMP publications pass `publicationCheck` and `publishToMavenLocal` with 357/359 upstream tests executing and passing across JVM, Android (host + API 34 ARM64 device), Android Native arm64, JS (Browser + Node), WasmJS (Browser + Node), WasmWasi (Node), macOS arm64, iOS/tvOS/watchOS Simulator arm64, and live Swift Export (`swiftExportSmokeTest`). Two upstream tests are omitted with honest comments: `testAllUtf8CharInPaths` (`#[cfg_attr(miri, ignore)]`, 33.5M-iteration exhaustive UTF-8 loop) and `testMethodWithinBuffer` (`AGENTS.md` §6: `Request.method` is a `kotlin.String` UTF-16 copy rather than a borrowed raw-pointer subslice into `REQUEST`). Where a Kotlin file carries a `// port-lint: source <path>` header, it names the upstream Rust file it was translated from, so the AST-distance tool can track provenance.

---

## Upstream README — `seanmonstar/httparse`

> The text below is reproduced and lightly edited from [`https://github.com/seanmonstar/httparse`](https://github.com/seanmonstar/httparse). It is the upstream project's own description and remains under the upstream authors' authorship; links have been rewritten to absolute upstream URLs so they continue to resolve from this repository.

## httparse

[![crates.io](https://img.shields.io/crates/v/httparse.svg)](https://crates.io/crates/httparse)
[![Released API docs](https://docs.rs/httparse/badge.svg)](https://docs.rs/httparse)
[![MIT licensed](https://img.shields.io/badge/license-MIT-blue.svg)](https://github.com/seanmonstar/httparse/blob/HEAD/LICENSE-MIT)
[![CI](https://github.com/seanmonstar/httparse/workflows/CI/badge.svg)](https://github.com/seanmonstar/httparse/actions?query=workflow%3ACI)
[![Discord chat][discord-badge]][discord-url]

A push parser for the HTTP 1.x protocol. Avoids allocations. No copy. **Fast.**

Works with `no_std`, simply disable the `std` Cargo feature.

[Changelog](https://github.com/seanmonstar/httparse/releases)


[discord-badge]: https://img.shields.io/discord/500028886025895936.svg?logo=discord
[discord-url]: https://discord.gg/kkwpueZ

## Usage

```rust
let mut headers = [httparse::EMPTY_HEADER; 64];
let mut req = httparse::Request::new(&mut headers);

let buf = b"GET /index.html HTTP/1.1\r\nHost";
assert!(req.parse(buf)?.is_partial());

// a partial request, so we try again once we have more data

let buf = b"GET /index.html HTTP/1.1\r\nHost: example.domain\r\n\r\n";
assert!(req.parse(buf)?.is_complete());
```

## License

Licensed under either of

- Apache License, Version 2.0 ([LICENSE-APACHE](https://github.com/seanmonstar/httparse/blob/HEAD/LICENSE-APACHE) or https://apache.org/licenses/LICENSE-2.0)
- MIT license ([LICENSE-MIT](https://github.com/seanmonstar/httparse/blob/HEAD/LICENSE-MIT) or https://opensource.org/licenses/MIT)

### Contribution

Unless you explicitly state otherwise, any contribution intentionally submitted for inclusion in the work by you, as defined in the Apache-2.0 license, shall be dual licensed as above, without any additional terms or conditions.

---

## About this Kotlin port

### Installation

Not yet published to Maven Central. Once it is, the coordinates are:

```kotlin
dependencies {
    implementation("io.github.kotlinmania:httparse-kotlin:0.2.0")
}
```

The Kotlin package is `io.github.kotlinmania.httparse`.

### Building

```bash
./gradlew build
./gradlew test
```

The build uses Kotlin `2.4.21` (`versions.kotlin` in `gradle.properties`). This port has not been built yet.

### Targets

The build configures the workspace's 17 targets:

- `jvm`
- `android`
- `js`
- `wasmJs`
- `wasmWasi`
- `macosArm64`
- `linuxX64`
- `linuxArm64`
- `mingwX64`
- `androidNativeArm64`
- `androidNativeX64`
- `iosArm64`
- `iosSimulatorArm64`
- `tvosArm64`
- `tvosSimulatorArm64`
- `watchosDeviceArm64`
- `watchosSimulatorArm64`

### Porting guidelines

See [AGENTS.md](AGENTS.md) for translator discipline, port-lint header convention, and Rust → Kotlin idiom mapping.

### License

This Kotlin port is distributed under the same `MIT OR Apache-2.0` terms as the upstream [`seanmonstar/httparse`](https://github.com/seanmonstar/httparse). See [LICENSE-APACHE](LICENSE-APACHE) and [LICENSE-MIT](LICENSE-MIT) (and [NOTICE](NOTICE)) for the full text.

Original work copyrighted by the httparse authors.  
Kotlin port: Copyright (c) 2026 Sydney Renee and The Solace Project.

### Acknowledgments

Thanks to the [`seanmonstar/httparse`](https://github.com/seanmonstar/httparse) maintainers and contributors for the original Rust implementation. This port reproduces their work in Kotlin Multiplatform; bug reports about upstream design or behavior should go to the upstream repository.
