@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.httparse

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.str.fromUtf8
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

// # httparse
//
// A push library for parsing HTTP/1.x requests and responses.
//
// The focus is on speed and safety. Unsafe code is used to keep parsing fast,
// but unsafety is contained in a submodule, with invariants enforced. The
// parsing internals use an `Iterator` instead of direct indexing, while
// skipping bounds checks.
//
// With Rust 1.27.0 or later, support for SIMD is enabled automatically.
// If building an executable to be run on multiple platforms, and thus
// not passing `targetFeature` or `targetCpu` flags to the compiler,
// runtime detection can still detect SSE4.2 or AVX2 support to provide
// massive wins.
//
// If compiling for a specific target, remembering to include
// `- C targetCpu = native` allows the detection to become compile time checks,
// making it *even* faster.

public val NUM_OF_HEADERS: Int = 4

public val RESPONSE_REASON_WITH_OBS_TEXT_BYTE: List<UByte> = "HTTP/1.1 200 XÿZ\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_WHITESPACE_BETWEEN_HEADER_NAME_AND_COLON: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentials : true\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val REQUEST_WITH_WHITESPACE_BETWEEN_HEADER_NAME_AND_COLON: List<UByte> = "GET / HTTP/1.1\r\nHost : localhost\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_START: List<UByte> = "HTTP/1.1 200 OK\r\nLine-Folded-Header: \r\n   \r\n hello there\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_END: List<UByte> = "HTTP/1.1 200 OK\r\nLine-Folded-Header: hello there\r\n   \r\n \r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_MIDDLE: List<UByte> = "HTTP/1.1 200 OK\r\nLine-Folded-Header: hello  \r\n \r\n there\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_EMPTY_HEADER: List<UByte> = "HTTP/1.1 200 OK\r\nLine-Folded-Header:   \r\n \r\n \r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_MULTIPLE_SPACE_DELIMITERS: List<UByte> = "HTTP/1.1   200  OK\r\n\r\n".encodeToByteArray().map { it.toUByte() }

/**
 * This is technically allowed by the spec, but we only support multiple spaces as an option,
 * not stray `\r`s.
 */
public val RESPONSE_WITH_WEIRD_WHITESPACE_DELIMITERS: List<UByte> = "HTTP/1.1 200\rOK\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val REQUEST_WITH_MULTIPLE_SPACE_DELIMITERS: List<UByte> = "GET  /    HTTP/1.1\r\n\r\n".encodeToByteArray().map { it.toUByte() }

/**
 * This is technically allowed by the spec, but we only support multiple spaces as an option,
 * not stray `\r`s.
 */
public val REQUEST_WITH_WEIRD_WHITESPACE_DELIMITERS: List<UByte> = "GET\r/\rHTTP/1.1\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val REQUEST_WITH_MULTIPLE_SPACES_AND_BAD_PATH: List<UByte> = "GET   /foo ohno HTTP/1.1\r\n\r\n".encodeToByteArray().map { it.toUByte() }

// This test ensure there is an error when there is a DEL character in the path
// since we allow all char from 0x21 code except DEL, this test ensure that DEL
// is not allowed in the path
public val REQUEST_WITH_DEL_IN_PATH: List<UByte> = "GET   /fooohno HTTP/1.1\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_SPACES_IN_CODE: List<UByte> = "HTTP/1.1 99 200 OK\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public val RESPONSE_WITH_SPACE_BEFORE_FIRST_HEADER: List<UByte> = "HTTP/1.1 200 OK\r\n Space-Before-Header: hello there\r\n\r\n".encodeToByteArray().map { it.toUByte() }

public class HttparseInlineTests {
    // A single byte which is part of a method is not invalid
    // A subset of a method is a partial method, not invalid
    // A method, without the delimiting space, is a partial request
    // Regression test: assert that a partial read with just the method and
    // space results in a partial, rather than a token error from uri parsing.
    @kotlin.test.Test
    public fun testRequestSimple() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 0)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestSimpleWithQueryParams() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/thing?data=a")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 0)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /thing?data=a HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET /thing?data=a HTTP/1.1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestSimpleWithWhatwgQueryParams() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/thing?data=a^")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 0)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /thing?data=a^ HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET /thing?data=a^ HTTP/1.1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestHeaders() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 2)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.com".encodeToByteArray())
                check(req.headers[1].name == "Cookie")
                check(req.headers[1].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nHost: foo.com\r\nCookie: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nHost: foo.com\r\nCookie: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestHeadersOptionalWhitespace() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 2)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.com".encodeToByteArray())
                check(req.headers[1].name == "Cookie")
                check(req.headers[1].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nHost: \tfoo.com\t \r\nCookie: \t \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nHost: \tfoo.com\t \r\nCookie: \t \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    // test the scalar parsing
    @kotlin.test.Test
    public fun testRequestHeaderValueHtabShort() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 1)
                check(req.headers[0].name == "User-Agent")
                check(req.headers[0].value == "some\tagent".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nUser-Agent: some\tagent\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nUser-Agent: some\tagent\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    // test the sse42 parsing
    @kotlin.test.Test
    public fun testRequestHeaderValueHtabMed() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 1)
                check(req.headers[0].name == "User-Agent")
                check(req.headers[0].value == "1234567890some\tagent".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nUser-Agent: 1234567890some\tagent\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nUser-Agent: 1234567890some\tagent\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    // test the avx2 parsing
    @kotlin.test.Test
    public fun testRequestHeaderValueHtabLong() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 1)
                check(req.headers[0].name == "User-Agent")
                check(req.headers[0].value == "1234567890some\t1234567890agent1234567890".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nUser-Agent: 1234567890some\t1234567890agent1234567890\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nUser-Agent: 1234567890some\t1234567890agent1234567890\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    // test the avx2 parsing
    @kotlin.test.Test
    public fun testRequestHeaderNoSpaceAfterColon() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 1)
                check(req.headers[0].name == "User-Agent")
                check(req.headers[0].value == "omg-no-space1234567890some1234567890agent1234567890".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nUser-Agent:omg-no-space1234567890some1234567890agent1234567890\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nUser-Agent:omg-no-space1234567890some1234567890agent1234567890\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestHeadersMax() {
        fun closure(req: Request) {
            run {
                check(req.headers.size == NUM_OF_HEADERS)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nA: A\r\nB: B\r\nC: C\r\nD: D\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nA: A\r\nB: B\r\nC: C\r\nD: D\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestMultibyte() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 2)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.com".encodeToByteArray())
                check(req.headers[1].name == "User-Agent")
                check(req.headers[1].value == "ã²ã/1.0".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nHost: foo.com\r\nUser-Agent: ã²ã/1.0\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\r\nHost: foo.com\r\nUser-Agent: ã²ã/1.0\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestOneByteMethod() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("G".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestPartialMethod() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GE".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestMethodNoDelimiter() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestMethodOnly() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET ".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestPartial() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\n\r".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestPartialVersion() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestMethodPathNoDelimiter() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestMethodPathOnly() {
        fun closure(req: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / ".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestPartialParsesHeadersAsMuchAsItCan() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == NUM_OF_HEADERS)
                // doesn't slice since not Complete
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "yolo".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\r\nHost: yolo\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestNewlines() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1.1\nHost: foo.bar\n\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("GET / HTTP/1.1\nHost: foo.bar\n\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestEmptyLinesPrefix() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 0)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("\r\n\r\nGET / HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("\r\n\r\nGET / HTTP/1.1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestEmptyLinesPrefixLfOnly() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 0)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("\n\nGET / HTTP/1.1\n\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("\n\nGET / HTTP/1.1\n\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestPathBackslash() {
        fun closure(req: Request) {
            run {
                check(req.method!! == "GET")
                check(req.path!! == "/\\?wayne\\=5")
                check(req.version!! == 1u.toUByte())
                check(req.headers.size == 0)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("\n\nGET /\\?wayne\\=5 HTTP/1.1\n\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("\n\nGET /\\?wayne\\=5 HTTP/1.1\n\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestWithInvalidTokenDelimiter() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET\n/ HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Err<Int, Error>(Error.Token)))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestWithInvalidButShortVersion() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET / HTTP/1!".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Err<Int, Error>(Error.Version)))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestWithEmptyMethod() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse(" / HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Err<Int, Error>(Error.Token)))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestWithEmptyPath() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET  HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Err<Int, Error>(Error.Token)))
        closure(req)
    }

    @kotlin.test.Test
    public fun testRequestWithEmptyMethodAndPath() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("  HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Err<Int, Error>(Error.Token)))
        closure(req)
    }

    @kotlin.test.Test
    public fun testResponseSimple() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 1u.toUByte())
                check(res.code!! == 200u.toUShort())
                check(res.reason!! == "OK")
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 200 OK\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("HTTP/1.1 200 OK\r\n\r\n".encodeToByteArray()).size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseNewlines() {
        fun closure(r: Response) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.0 403 Forbidden\nServer: foo.bar\n\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("HTTP/1.0 403 Forbidden\nServer: foo.bar\n\n".encodeToByteArray()).size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseReasonMissing() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 1u.toUByte())
                check(res.code!! == 200u.toUShort())
                check(res.reason!! == "")
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 200 \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("HTTP/1.1 200 \r\n\r\n".encodeToByteArray()).size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseReasonMissingNoSpace() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 1u.toUByte())
                check(res.code!! == 200u.toUShort())
                check(res.reason!! == "")
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 200\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("HTTP/1.1 200\r\n\r\n".encodeToByteArray()).size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseReasonMissingNoSpaceWithHeaders() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 1u.toUByte())
                check(res.code!! == 200u.toUShort())
                check(res.reason!! == "")
                check(res.headers.size == 1)
                check(res.headers[0].name == "Foo")
                check(res.headers[0].value == "bar".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 200\r\nFoo: bar\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("HTTP/1.1 200\r\nFoo: bar\r\n\r\n".encodeToByteArray()).size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseReasonWithSpaceAndTab() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 1u.toUByte())
                check(res.code!! == 101u.toUShort())
                check(res.reason!! == "Switching Protocols\t")
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 101 Switching Protocols\t\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("HTTP/1.1 101 Switching Protocols\t\r\n\r\n".encodeToByteArray()).size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseReasonWithObsoleteTextByte() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 1u.toUByte())
                check(res.code!! == 200u.toUShort())
                // Empty string fallback in case of obs-text
                check(res.reason!! == "")
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse(RESPONSE_REASON_WITH_OBS_TEXT_BYTE)
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(RESPONSE_REASON_WITH_OBS_TEXT_BYTE.size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseReasonWithNulByte() {
        fun closure(res: Response) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 200 \u0000\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Err<Int, Error>(Error.Status)))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseVersionMissingSpace() {
        fun closure(res: Response) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseCodeMissingSpace() {
        fun closure(res: Response) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 200".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponsePartialParsesHeadersAsMuchAsItCan() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 1u.toUByte())
                check(res.code!! == 200u.toUShort())
                check(res.reason!! == "OK")
                check(res.headers.size == NUM_OF_HEADERS)
                // doesn't slice since not Complete
                check(res.headers[0].name == "Server")
                check(res.headers[0].value == "yolo".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.1 200 OK\r\nServer: yolo\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseEmptyLinesPrefixLfOnly() {
        fun closure(res: Response) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("\n\nHTTP/1.1 200 OK\n\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("\n\nHTTP/1.1 200 OK\n\n".encodeToByteArray()).size))))
        closure(res)
    }

    @kotlin.test.Test
    public fun testResponseNoCr() {
        fun closure(res: Response) {
            run {
                check(res.version!! == 0u.toUByte())
                check(res.code!! == 200u.toUShort())
                check(res.reason!! == "")
                check(res.headers.size == 1)
                check(res.headers[0].name == "Content-type")
                check(res.headers[0].value == "text/html".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val res = Response.new(headers)
        val status = res.parse("HTTP/1.0 200\nContent-type: text/html\n\n".encodeToByteArray().asRef())
        check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Complete(("HTTP/1.0 200\nContent-type: text/html\n\n".encodeToByteArray()).size))))
        closure(res)
    }

    /**
     * Check all subset permutations of a partial request line with no headers
     */
    @kotlin.test.Test
    public fun partialPermutations() {
        val reqStr = "GET / HTTP/1.1\r\n\r\n"
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        for (i in 0 until reqStr.length) {
            val status = req.parse(reqStr.substring(0 until i).encodeToByteArray().map { it.toUByte() })
            check((status).rustEquals(RustResult.Ok<Int, Error>(Status.Partial())))
        }
    }

    @kotlin.test.Test
    public fun testForbidResponseWithWhitespaceBetweenHeaderNameAndColon() {
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_WHITESPACE_BETWEEN_HEADER_NAME_AND_COLON)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testAllowResponseWithWhitespaceBetweenHeaderNameAndColon() {
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowSpacesAfterHeaderNameInResponses(true).parseResponse(response, RESPONSE_WITH_WHITESPACE_BETWEEN_HEADER_NAME_AND_COLON)
        check((result).rustEquals(RustResult.Ok(Status.Complete(77))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 2)
        check(response.headers[0].name == "Access-Control-Allow-Credentials")
        check(response.headers[0].value == "true".encodeToByteArray())
        check(response.headers[1].name == "Bread")
        check(response.headers[1].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testIgnoreHeaderLineWithWhitespacesAfterHeaderNameInResponse() {
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE_WITH_WHITESPACE_BETWEEN_HEADER_NAME_AND_COLON)
        check((result).rustEquals(RustResult.Ok(Status.Complete(77))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Bread")
        check(response.headers[0].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testForbidRequestWithWhitespaceBetweenHeaderNameAndColon() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = request.parse(REQUEST_WITH_WHITESPACE_BETWEEN_HEADER_NAME_AND_COLON)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testIgnoreHeaderLineWithWhitespacesAfterHeaderNameInRequest() {
        val headers = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST_WITH_WHITESPACE_BETWEEN_HEADER_NAME_AND_COLON)
        check((result).rustEquals(RustResult.Ok(Status.Complete(36))))
    }

    @kotlin.test.Test
    public fun testForbidResponseWithObsoleteLineFoldingAtStart() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_START)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testAllowResponseWithObsoleteLineFoldingAtStart() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowObsoleteMultilineHeadersInResponses(true).parseResponse(response, RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_START)
        check((result).rustEquals(RustResult.Ok(Status.Complete(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_START.size))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Line-Folded-Header")
        check(response.headers[0].value == "hello there".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testForbidResponseWithObsoleteLineFoldingAtEnd() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_END)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testAllowResponseWithObsoleteLineFoldingAtEnd() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowObsoleteMultilineHeadersInResponses(true).parseResponse(response, RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_END)
        check((result).rustEquals(RustResult.Ok(Status.Complete(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_AT_END.size))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Line-Folded-Header")
        check(response.headers[0].value == "hello there".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testForbidResponseWithObsoleteLineFoldingInMiddle() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_MIDDLE)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testAllowResponseWithObsoleteLineFoldingInMiddle() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowObsoleteMultilineHeadersInResponses(true).parseResponse(response, RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_MIDDLE)
        check((result).rustEquals(RustResult.Ok(Status.Complete(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_MIDDLE.size))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Line-Folded-Header")
        check(response.headers[0].value == "hello  \r\n \r\n there".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testForbidResponseWithObsoleteLineFoldingInEmptyHeader() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_EMPTY_HEADER)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testAllowResponseWithObsoleteLineFoldingInEmptyHeader() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowObsoleteMultilineHeadersInResponses(true).parseResponse(response, RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_EMPTY_HEADER)
        check((result).rustEquals(RustResult.Ok(Status.Complete(RESPONSE_WITH_OBSOLETE_LINE_FOLDING_IN_EMPTY_HEADER.size))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Line-Folded-Header")
        check(response.headers[0].value == "".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testChunkSize() {
        check((parseChunkSize("0\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Complete(Pair(3, 0)))))
        check((parseChunkSize("12\r\nchunk".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Complete(Pair(4, 18)))))
        check((parseChunkSize("3086d\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Complete(Pair(7, 198765)))))
        check((parseChunkSize("3735AB1;foo bar*\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Complete(Pair(18, 57891505)))))
        check((parseChunkSize("3735ab1 ; baz \r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Complete(Pair(16, 57891505)))))
        check((parseChunkSize("77a65\r".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Partial())))
        check((parseChunkSize("ab".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Partial())))
        check((parseChunkSize("567f8a\rfoo".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())))
        check((parseChunkSize("567f8a\rfoo".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())))
        check((parseChunkSize("567xf8a\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())))
        check((parseChunkSize("ffffffffffffffff\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Ok<Status<Pair<Int, ULong>>, InvalidChunkSize>(Status.Complete(Pair(18, ULong.MAX_VALUE)))))
        check((parseChunkSize("1ffffffffffffffff\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())))
        check((parseChunkSize("Affffffffffffffff\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())))
        check((parseChunkSize("fffffffffffffffff\r\n".encodeToByteArray().map { it.toUByte() })).rustEquals(RustResult.Err<Status<Pair<Int, ULong>>, InvalidChunkSize>(InvalidChunkSize())))
    }

    @kotlin.test.Test
    public fun testForbidResponseWithMultipleSpaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_MULTIPLE_SPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.Status)))
    }

    @kotlin.test.Test
    public fun testAllowResponseWithMultipleSpaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowMultipleSpacesInResponseStatusDelimiters(true).parseResponse(response, RESPONSE_WITH_MULTIPLE_SPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Ok(Status.Complete(RESPONSE_WITH_MULTIPLE_SPACE_DELIMITERS.size))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 0)
    }

    @kotlin.test.Test
    public fun testForbidResponseWithWeirdWhitespaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_WEIRD_WHITESPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.Status)))
    }

    @kotlin.test.Test
    public fun testStillForbidResponseWithWeirdWhitespaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowMultipleSpacesInResponseStatusDelimiters(true).parseResponse(response, RESPONSE_WITH_WEIRD_WHITESPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Err(Error.Status)))
    }

    @kotlin.test.Test
    public fun testForbidRequestWithMultipleSpaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = request.parse(REQUEST_WITH_MULTIPLE_SPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.Token)))
    }

    @kotlin.test.Test
    public fun testAllowRequestWithMultipleSpaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request, REQUEST_WITH_MULTIPLE_SPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Ok(Status.Complete(REQUEST_WITH_MULTIPLE_SPACE_DELIMITERS.size))))
        check(request.method!! == "GET")
        check(request.path!! == "/")
        check(request.version!! == 1u.toUByte())
        check(request.headers.size == 0)
    }

    @kotlin.test.Test
    public fun testForbidRequestWithWeirdWhitespaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = request.parse(REQUEST_WITH_WEIRD_WHITESPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.Token)))
    }

    @kotlin.test.Test
    public fun testStillForbidRequestWithWeirdWhitespaceDelimiters() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request, REQUEST_WITH_WEIRD_WHITESPACE_DELIMITERS)
        check((result).rustEquals(RustResult.Err(Error.Token)))
    }

    @kotlin.test.Test
    public fun testRequestWithMultipleSpacesAndBadPath() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request, REQUEST_WITH_MULTIPLE_SPACES_AND_BAD_PATH)
        check((result).rustEquals(RustResult.Err(Error.Version)))
    }

    @kotlin.test.Test
    public fun testRequestWithDelInPath() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request, REQUEST_WITH_DEL_IN_PATH)
        check((result).rustEquals(RustResult.Err(Error.Token)))
    }

    // Miri is too slow for this test
    @kotlin.test.Test
    public fun testAllUtf8CharInPaths() {
        // two code points
        for (i in 128 until 256) {
            for (j in 128 until 256) {
                val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
                val request = Request.new(headers)
                val bytes = ubyteArrayOf(i.toUByte(), j.toUByte())
                run {
                    val matchVal = fromUtf8(bytes.asList())
                    when (matchVal) { is RustResult.Ok<*, *> -> {
                        val s = matchVal.okValue()
                        val firstLine = RustAllocString.from("GET /$s HTTP/1.1\r\n\r\n")
                        val result = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request, firstLine.asBytes())
                        check((result).rustEquals(RustResult.Ok(Status.Complete(20))))
                    }; is RustResult.Err<*, *> -> {
                        var firstLine1 = "GET /".encodeToByteArray().toVec()
                        firstLine1.extend(bytes)
                        firstLine1.extend(" HTTP/1.1\r\n\r\n".encodeToByteArray())
                        val result1 = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request, firstLine1.asSlice())
                        check((result1).rustEquals(RustResult.Err(Error.Token)))
                    } }
                }
                // three code points starting from 0xe0
                if (i < 0xe0) {
                    continue
                }
                for (k in 128 until 256) {
                    val headers1 = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
                    val request1 = Request.new(headers1)
                    val bytes1 = ubyteArrayOf(i.toUByte(), j.toUByte(), k.toUByte())
                    run {
                        val matchVal1 = fromUtf8(bytes1.asList())
                        when (matchVal1) { is RustResult.Ok<*, *> -> {
                            val s1 = matchVal1.okValue()
                            val firstLine2 = RustAllocString.from("GET /$s1 HTTP/1.1\r\n\r\n")
                            val result2 = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request1, firstLine2.asBytes())
                            check((result2).rustEquals(RustResult.Ok(Status.Complete(21))))
                        }; is RustResult.Err<*, *> -> {
                            var firstLine3 = "GET /".encodeToByteArray().toVec()
                            firstLine3.extend(bytes1)
                            firstLine3.extend(" HTTP/1.1\r\n\r\n".encodeToByteArray())
                            val result3 = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request1, firstLine3.asSlice())
                            check((result3).rustEquals(RustResult.Err(Error.Token)))
                        } }
                    }
                    // four code points starting from 0xf0
                    if (i < 0xf0) {
                        continue
                    }
                    for (l in 128 until 256) {
                        val headers2 = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
                        val request2 = Request.new(headers2)
                        val bytes2 = ubyteArrayOf(i.toUByte(), j.toUByte(), k.toUByte(), l.toUByte())
                        run {
                            val matchVal2 = fromUtf8(bytes2.asList())
                            when (matchVal2) { is RustResult.Ok<*, *> -> {
                                val s2 = matchVal2.okValue()
                                val firstLine4 = RustAllocString.from("GET /$s2 HTTP/1.1\r\n\r\n")
                                val result4 = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request2, firstLine4.asBytes())
                                check((result4).rustEquals(RustResult.Ok(Status.Complete(22))))
                            }; is RustResult.Err<*, *> -> {
                                var firstLine5 = "GET /".encodeToByteArray().toVec()
                                firstLine5.extend(bytes2)
                                firstLine5.extend(" HTTP/1.1\r\n\r\n".encodeToByteArray())
                                val result5 = ParserConfig.default().allowMultipleSpacesInRequestLineDelimiters(true).parseRequest(request2, firstLine5.asSlice())
                                check((result5).rustEquals(RustResult.Err(Error.Token)))
                            } }
                        }
                    }
                }
            }
        }
    }

    @kotlin.test.Test
    public fun testResponseWithSpacesInCode() {
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowMultipleSpacesInResponseStatusDelimiters(true).parseResponse(response, RESPONSE_WITH_SPACES_IN_CODE)
        check((result).rustEquals(RustResult.Err(Error.Status)))
    }

    @kotlin.test.Test
    public fun testResponseWithEmptyHeaderName() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\n: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowSpacesAfterHeaderNameInResponses(true).parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(45))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Bread")
        check(response.headers[0].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testRequestWithEmptyHeaderName() {
        val RESPONSE: List<UByte> = "GET / HTTP/1.1\r\n: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, RESPONSE)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(44))))
    }

    @kotlin.test.Test
    public fun testRequestWithWhitespaceBetweenHeaderNameAndColon() {
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentials  : true\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().allowSpacesAfterHeaderNameInResponses(true).parseRequest(request, REQUEST)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseRequest(request, REQUEST)
        check((result1).rustEquals(RustResult.Err(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testResponseWithInvalidCharBetweenHeaderNameAndColon() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentialsÿ  : true\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowSpacesAfterHeaderNameInResponses(true).parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(79))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Bread")
        check(response.headers[0].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testRequestWithInvalidCharBetweenHeaderNameAndColon() {
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentialsÿ  : true\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, REQUEST)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(78))))
    }

    @kotlin.test.Test
    public fun testIgnoreHeaderLineWithMissingColonInResponse() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentials\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(70))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Bread")
        check(response.headers[0].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testIgnoreHeaderLineWithMissingColonInRequest() {
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentials\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, REQUEST)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(69))))
    }

    @kotlin.test.Test
    public fun testResponseHeaderWithMissingColonWithFolding() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentials   \r\n hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result =
            ParserConfig
                .default()
                .allowObsoleteMultilineHeadersInResponses(true)
                .allowSpacesAfterHeaderNameInResponses(true)
                .parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(81))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Bread")
        check(response.headers[0].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testRequestHeaderWithMissingColonWithFolding() {
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentials   \r\n hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, REQUEST)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(80))))
    }

    @kotlin.test.Test
    public fun testResponseHeaderWithNulInHeaderName() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Cred\u0000entials: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Err(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testRequestHeaderWithNulInHeaderName() {
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Cred\u0000entials: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, REQUEST)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result1).rustEquals(RustResult.Err(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testHeaderWithCrInHeaderName() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Cred\rentials: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Cred\rentials: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Err(Error.HeaderName)))
        val headers1 = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers1)
        val result2 = ParserConfig.default().parseRequest(request, REQUEST)
        check((result2).rustEquals(RustResult.Err(Error.HeaderName)))
        val result3 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result3).rustEquals(RustResult.Err(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testHeaderWithNulInWhitespaceBeforeColon() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentials   \u0000: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentials   \u0000: hello\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowSpacesAfterHeaderNameInResponses(true).parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderName)))
        val result1 =
            ParserConfig
                .default()
                .allowSpacesAfterHeaderNameInResponses(true)
                .ignoreInvalidHeadersInResponses(true)
                .parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Err(Error.HeaderName)))
        val headers1 = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers1)
        val result2 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result2).rustEquals(RustResult.Err(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testHeaderWithNulInValue() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentials: hell\u0000o\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentials: hell\u0000o\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderValue)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Err(Error.HeaderValue)))
        val headers1 = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers1)
        val result2 = ParserConfig.default().parseRequest(request, REQUEST)
        check((result2).rustEquals(RustResult.Err(Error.HeaderValue)))
        val result3 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result3).rustEquals(RustResult.Err(Error.HeaderValue)))
    }

    @kotlin.test.Test
    public fun testHeaderWithInvalidCharInValue() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentials: hell\u0001o\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentials: hell\u0001o\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderValue)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(78))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Bread")
        check(response.headers[0].value == "baguette".encodeToByteArray())
        val headers1 = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers1)
        val result2 = ParserConfig.default().parseRequest(request, REQUEST)
        check((result2).rustEquals(RustResult.Err(Error.HeaderValue)))
        val result3 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result3).rustEquals(RustResult.Ok(Status.Complete(77))))
        check(request.version!! == 1u.toUByte())
        check(request.method!! == "GET")
        check(request.path!! == "/")
        check(request.headers.size == 1)
        check(request.headers[0].name == "Bread")
        check(request.headers[0].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testHeaderWithInvalidCharInValueWithFolding() {
        val RESPONSE: List<UByte> = "HTTP/1.1 200 OK\r\nAccess-Control-Allow-Credentials: hell\u0001o  \n world!\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\nAccess-Control-Allow-Credentials: hell\u0001o  \n world!\r\nBread: baguette\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(2) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().parseResponse(response, RESPONSE)
        check((result).rustEquals(RustResult.Err(Error.HeaderValue)))
        val result1 = ParserConfig.default().ignoreInvalidHeadersInResponses(true).parseResponse(response, RESPONSE)
        check((result1).rustEquals(RustResult.Ok(Status.Complete(88))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Bread")
        check(response.headers[0].value == "baguette".encodeToByteArray())
        val headers1 = MutableList(2) { EMPTY_HEADER }
        val request = Request.new(headers1)
        val result2 = ParserConfig.default().parseRequest(request, REQUEST)
        check((result2).rustEquals(RustResult.Err(Error.HeaderValue)))
        val result3 = ParserConfig.default().ignoreInvalidHeadersInRequests(true).parseRequest(request, REQUEST)
        check((result3).rustEquals(RustResult.Ok(Status.Complete(87))))
        check(request.version!! == 1u.toUByte())
        check(request.method!! == "GET")
        check(request.path!! == "/")
        check(request.headers.size == 1)
        check(request.headers[0].name == "Bread")
        check(request.headers[0].value == "baguette".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testMethodWithinBuffer() {
        val REQUEST: List<UByte> = "GET / HTTP/1.1\r\n\r\n".encodeToByteArray().map { it.toUByte() }
        val headers = MutableList(0) { EMPTY_HEADER }
        val request = Request.new(headers)
        ParserConfig.default().parseRequest(request, REQUEST).unwrap()
        // SAFETY: will not wrap
        val bufEnd = REQUEST.asPtr().add(REQUEST.size, PrimitiveLayouts.U8)
        // Check that the method str is within the buffer
        val method = request.method!!
        check(((REQUEST.asPtr()).rawAddress.toULong() <= (method.encodeToByteArray().asPtr()).rawAddress.toULong()))
        check(((method.encodeToByteArray().asPtr()).rawAddress.toULong() <= (bufEnd).rawAddress.toULong()))
    }

    @kotlin.test.Test
    public fun testForbidResponseWithSpaceBeforeFirstHeader() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = response.parse(RESPONSE_WITH_SPACE_BEFORE_FIRST_HEADER)
        check((result).rustEquals(RustResult.Err<Int, Error>(Error.HeaderName)))
    }

    @kotlin.test.Test
    public fun testAllowResponseResponseWithSpaceBeforeFirstHeader() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().allowSpaceBeforeFirstHeaderName(true).parseResponse(response, RESPONSE_WITH_SPACE_BEFORE_FIRST_HEADER)
        check((result).rustEquals(RustResult.Ok(Status.Complete(RESPONSE_WITH_SPACE_BEFORE_FIRST_HEADER.size))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "Space-Before-Header")
        check(response.headers[0].value == "hello there".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testNoSpaceAfterColon() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val response = Response.new(headers)
        val result = ParserConfig.default().parseResponse(response, "HTTP/1.1 200 OK\r\nfoo:bar\r\n\r\n".encodeToByteArray())
        check((result).rustEquals(RustResult.Ok(Status.Complete(28))))
        check(response.version!! == 1u.toUByte())
        check(response.code!! == 200u.toUShort())
        check(response.reason!! == "OK")
        check(response.headers.size == 1)
        check(response.headers[0].name == "foo")
        check(response.headers[0].value == "bar".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testRequestWithLeadingSpace() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, " GET / HTTP/1.1\r\nfoo:bar\r\n\r\n".encodeToByteArray())
        check((result).rustEquals(RustResult.Err(Error.Token)))
    }

    @kotlin.test.Test
    public fun testRequestWithInvalidMethod() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, "P()ST / HTTP/1.1\r\nfoo:bar\r\n\r\n".encodeToByteArray())
        check((result).rustEquals(RustResult.Err(Error.Token)))
    }

    @kotlin.test.Test
    public fun testUtf8InPathOk() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, "GET /test?post=IâmsorryIforkedyou HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray())
        check((result).rustEquals(RustResult.Ok(Status.Complete(67))))
        check(request.version!! == 1u.toUByte())
        check(request.method!! == "GET")
        check(request.path!! == "/test?post=I’msorryIforkedyou")
        check(request.headers.size == 1)
        check(request.headers[0].name == "Host")
        check(request.headers[0].value == "example.org".encodeToByteArray())
    }

    @kotlin.test.Test
    public fun testBadUtf8InPath() {
        val headers = MutableList(1) { EMPTY_HEADER }
        val request = Request.new(headers)
        val result = ParserConfig.default().parseRequest(request, "GET /test?post=IâmsorryIforkedyou HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray())
        check((result).rustEquals(RustResult.Err(Error.Token)))
    }
}
