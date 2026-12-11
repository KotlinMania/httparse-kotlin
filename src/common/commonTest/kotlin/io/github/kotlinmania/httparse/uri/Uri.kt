// port-lint: tests tests/uri.rs
package io.github.kotlinmania.httparse.uri

import io.github.kotlinmania.httparse.EMPTY_HEADER
import io.github.kotlinmania.httparse.Status
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.error.Request
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public val NUM_OF_HEADERS: Int = 4

public class UriTests {
    @kotlin.test.Test
    public fun urltest001() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/bar;par?b")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /bar;par?b HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /bar;par?b HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest002() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/x")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "test".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /x HTTP/1.1\r\nHost: test\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /x HTTP/1.1\r\nHost: test\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest003() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/x")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "test".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /x HTTP/1.1\r\nHost: test\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /x HTTP/1.1\r\nHost: test\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest004() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/foo.com")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/foo.com HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/foo.com HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest005() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:foo.com")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:foo.com HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:foo.com HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest006() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/foo.com")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/foo.com HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/foo.com HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest007() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET  foo.com HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Err(Error.Token)))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest008() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%20b%20?%20d%20")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "f".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%20b%20?%20d%20 HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%20b%20?%20d%20 HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest009() {
        fun closure(r: Request) {}
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET x x HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Err(Error.Version)))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest010() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "f".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest011() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "f".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest012() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "f".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest013() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "f".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest014() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "f".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c HTTP/1.1\r\nHost: f\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest015() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest016() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest017() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:foo.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:foo.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:foo.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest018() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:foo.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:foo.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:foo.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest019() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/: HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/: HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest020() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest021() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest022() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest023() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/: HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/: HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest024() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest025() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest026() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest027() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest028() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest029() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:23")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest030() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/:23")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /:23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /:23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest031() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/::")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:: HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:: HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest032() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/::23")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/::23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/::23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest033() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/d")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "c".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /d HTTP/1.1\r\nHost: c\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /d HTTP/1.1\r\nHost: c\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest034() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/:@c:29")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/:@c:29 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/:@c:29 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest035() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "//@")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET //@ HTTP/1.1\r\nHost: foo.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET //@ HTTP/1.1\r\nHost: foo.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest036() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/b:c/d@foo.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "a".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /b:c/d@foo.com/ HTTP/1.1\r\nHost: a\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /b:c/d@foo.com/ HTTP/1.1\r\nHost: a\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest037() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/bar.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /bar.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /bar.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest038() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "///////")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /////// HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /////// HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest039() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "///////bar.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET ///////bar.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET ///////bar.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest040() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "//://///")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET //:///// HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET //:///// HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest041() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest042() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /bar HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /bar HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest043() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/path;a??e")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /path;a??e HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /path;a??e HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest044() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/abcd?efgh?ijkl")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /abcd?efgh?ijkl HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /abcd?efgh?ijkl HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest045() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/abcd")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /abcd HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /abcd HTTP/1.1\r\nHost: foo\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest046() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/[61:24:74]:98")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/[61:24:74]:98 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/[61:24:74]:98 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest047() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/[61:27]/:foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/[61:27]/:foo HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/[61:27]/:foo HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest048() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest049() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest050() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest051() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest052() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest053() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest054() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest055() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/example.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/example.com/ HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest056() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest057() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest058() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest059() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest060() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest061() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/a/b/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /a/b/c HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /a/b/c HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest062() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/a/%20/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /a/%20/c HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /a/%20/c HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest063() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/a%2fc")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /a%2fc HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /a%2fc HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest064() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/a/%2f/c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /a/%2f/c HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /a/%2f/c HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest065() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest066() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "text/html,test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET text/html,test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET text/html,test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest067() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "1234567890")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET 1234567890 HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET 1234567890 HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest068() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c:/foo/bar.html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c:/foo/bar.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c:/foo/bar.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest069() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c:////foo/bar.html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c:////foo/bar.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c:////foo/bar.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest070() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest071() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest072() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest073() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/file")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "server".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /file HTTP/1.1\r\nHost: server\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /file HTTP/1.1\r\nHost: server\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest074() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/file")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "server".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /file HTTP/1.1\r\nHost: server\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /file HTTP/1.1\r\nHost: server\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest075() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/file")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "server".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /file HTTP/1.1\r\nHost: server\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /file HTTP/1.1\r\nHost: server\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest076() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar.txt HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar.txt HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest077() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/home/me")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /home/me HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /home/me HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest078() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest079() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest080() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/tmp/mock/test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /tmp/mock/test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /tmp/mock/test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest081() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/tmp/mock/test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /tmp/mock/test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /tmp/mock/test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest082() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest083() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/.foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /.foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /.foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest084() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest085() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest086() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest087() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest088() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/..bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/..bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/..bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest089() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/ton")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/ton HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/ton HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest090() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /a HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /a HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest091() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/ton")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /ton HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /ton HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest092() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest093() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/%2e%2")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/%2e%2 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/%2e%2 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest094() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%2e.bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%2e.bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%2e.bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest095() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "//")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET // HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET // HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest096() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest097() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar/ HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest098() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest099() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%20foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%20foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%20foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest100() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo% HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo% HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest101() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%2")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo%2 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo%2 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest102() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%2zbar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo%2zbar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo%2zbar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest103() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%2%C3%82%C2%A9zbar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo%2%C3%82%C2%A9zbar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo%2%C3%82%C2%A9zbar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest104() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%41%7a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo%41%7a HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo%41%7a HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest105() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%C2%91%91")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo%C2%91%91 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo%C2%91%91 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest106() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%00%51")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo%00%51 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo%00%51 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest107() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/(%28:%3A%29)")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /(%28:%3A%29) HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /(%28:%3A%29) HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest108() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%3A%3a%3C%3c")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%3A%3a%3C%3c HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%3A%3a%3C%3c HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest109() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foobar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foobar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foobar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest110() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "//foo//bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET //foo//bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET //foo//bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest111() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%7Ffp3%3Eju%3Dduvgw%3Dd")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%7Ffp3%3Eju%3Dduvgw%3Dd HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%7Ffp3%3Eju%3Dduvgw%3Dd HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest112() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/@asdf%40")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /@asdf%40 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /@asdf%40 HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest113() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%E4%BD%A0%E5%A5%BD%E4%BD%A0%E5%A5%BD")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%E4%BD%A0%E5%A5%BD%E4%BD%A0%E5%A5%BD HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%E4%BD%A0%E5%A5%BD%E4%BD%A0%E5%A5%BD HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest114() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%E2%80%A5/foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%E2%80%A5/foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%E2%80%A5/foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest115() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%EF%BB%BF/foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%EF%BB%BF/foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%EF%BB%BF/foo HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest116() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%E2%80%AE/foo/%E2%80%AD/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%E2%80%AE/foo/%E2%80%AD/bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%E2%80%AE/foo/%E2%80%AD/bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest117() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo?bar=baz")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.google.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo?bar=baz HTTP/1.1\r\nHost: www.google.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo?bar=baz HTTP/1.1\r\nHost: www.google.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest118() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo?bar=baz")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.google.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo?bar=baz HTTP/1.1\r\nHost: www.google.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo?bar=baz HTTP/1.1\r\nHost: www.google.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest119() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest120() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo%2Ehtml")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo%2Ehtml HTTP/1.1\r\nHost: www\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo%2Ehtml HTTP/1.1\r\nHost: www\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest121() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/html HTTP/1.1\r\nHost: www\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/html HTTP/1.1\r\nHost: www\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest122() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.google.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo HTTP/1.1\r\nHost: www.google.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo HTTP/1.1\r\nHost: www.google.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest123() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest124() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest125() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest126() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest127() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest128() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest129() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest130() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest131() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest132() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest133() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "example.com/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET example.com/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest134() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest135() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest136() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest137() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest138() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/aaa/test.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /aaa/test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /aaa/test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest139() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest140() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%E4%B8%AD/test.txt")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "www.example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%E4%B8%AD/test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%E4%B8%AD/test.txt HTTP/1.1\r\nHost: www.example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest141() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/...")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /... HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /... HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest142() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /a HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /a HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest143() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%EF%BF%BD?%EF%BF%BD")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "x".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%EF%BF%BD?%EF%BF%BD HTTP/1.1\r\nHost: x\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%EF%BF%BD?%EF%BF%BD HTTP/1.1\r\nHost: x\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest144() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /bar HTTP/1.1\r\nHost: example.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest145() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest146() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "x@x.com")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET x@x.com HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET x@x.com HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest147() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == ",")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET , HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET , HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest148() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "blank")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET blank HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET blank HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest149() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "test?test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest150() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/%60%7B%7D?`{}")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "h".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /%60%7B%7D?`{} HTTP/1.1\r\nHost: h\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /%60%7B%7D?`{} HTTP/1.1\r\nHost: h\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest151() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/?%27")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "host".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /?%27 HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /?%27 HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest152() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/?'")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "host".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /?' HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /?' HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest153() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/some/path")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /some/path HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /some/path HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest154() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/smth")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /smth HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /smth HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest155() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/some/path")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /some/path HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /some/path HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest156() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa/i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa/i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest157() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "ho".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest158() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa/i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa/i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest159() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest160() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "ho".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest161() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest162() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest163() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "ho".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest164() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest165() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa/pa?i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa/pa?i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa/pa?i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest166() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa?i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "ho".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa?i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa?i HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest167() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa/pa?i")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa/pa?i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa/pa?i HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest168() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "sd")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET sd HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET sd HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest169() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "sd/sd")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET sd/sd HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET sd/sd HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest170() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa/pa")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa/pa HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa/pa HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest171() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "ho".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa HTTP/1.1\r\nHost: ho\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest172() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pa/pa")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pa/pa HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pa/pa HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest173() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/x")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "%C3%B1".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /x HTTP/1.1\r\nHost: %C3%B1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /x HTTP/1.1\r\nHost: %C3%B1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest174() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "\\.\\./")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 0)
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET \\.\\./ HTTP/1.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET \\.\\./ HTTP/1.1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest175() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == ":a@example.net")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET :a@example.net HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET :a@example.net HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest176() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "%NBD")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET %NBD HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET %NBD HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest177() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "%1G")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET %1G HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET %1G HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest178() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/relative_import.html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "127.0.0.1".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /relative_import.html HTTP/1.1\r\nHost: 127.0.0.1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /relative_import.html HTTP/1.1\r\nHost: 127.0.0.1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest179() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/?foo=%7B%22abc%22")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "facebook.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /?foo=%7B%22abc%22 HTTP/1.1\r\nHost: facebook.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /?foo=%7B%22abc%22 HTTP/1.1\r\nHost: facebook.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest180() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/jqueryui@1.2.3")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "localhost".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /jqueryui@1.2.3 HTTP/1.1\r\nHost: localhost\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /jqueryui@1.2.3 HTTP/1.1\r\nHost: localhost\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest181() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/path?query")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "host".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /path?query HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /path?query HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest182() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar?a=b&c=d")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar?a=b&c=d HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar?a=b&c=d HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest183() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar??a=b&c=d")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar??a=b&c=d HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar??a=b&c=d HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest184() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest185() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/baz?qux")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.bar".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest186() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/baz?qux")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.bar".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest187() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/baz?qux")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.bar".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest188() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/baz?qux")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.bar".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest189() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/baz?qux")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foo.bar".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /baz?qux HTTP/1.1\r\nHost: foo.bar\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest190() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C%3A/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C%3A/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C%3A/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest191() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C%7C/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C%7C/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C%7C/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest192() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/Users/Domenic/Dropbox/GitHub/tmpvar/jsdom/test/level2/html/files/pix/submit.gif")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/Users/Domenic/Dropbox/GitHub/tmpvar/jsdom/test/level2/html/files/pix/submit.gif HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/Users/Domenic/Dropbox/GitHub/tmpvar/jsdom/test/level2/html/files/pix/submit.gif HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest193() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest194() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest195() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/d:")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /d: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /d: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest196() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/d:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /d:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /d:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest197() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest198() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest199() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?x")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?x HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?x HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest200() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?x")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?x HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?x HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest201() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest202() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?test HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest203() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/?fox")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /?fox HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /?fox HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest204() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/localhost//cat")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /localhost//cat HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /localhost//cat HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest205() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/localhost//cat")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /localhost//cat HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /localhost//cat HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest206() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/mouse")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /mouse HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /mouse HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest207() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pig")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pig HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pig HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest208() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pig")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pig HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pig HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest209() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/pig")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /pig HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /pig HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest210() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/localhost//pig")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "lion".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /localhost//pig HTTP/1.1\r\nHost: lion\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /localhost//pig HTTP/1.1\r\nHost: lion\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest211() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/rooibos")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "tea".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /rooibos HTTP/1.1\r\nHost: tea\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /rooibos HTTP/1.1\r\nHost: tea\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest212() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/?chai")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "tea".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /?chai HTTP/1.1\r\nHost: tea\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /?chai HTTP/1.1\r\nHost: tea\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest213() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest214() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest215() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C: HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest216() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest217() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest218() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest219() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/dir/C")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "host".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /dir/C HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /dir/C HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest220() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/dir/C|a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "host".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /dir/C|a HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /dir/C|a HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest221() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c:/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest222() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c:/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest223() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c:/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest224() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/c:/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /c:/foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest225() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest226() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest227() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest228() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest229() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/C:/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /C:/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest230() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/?q=v")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /?q=v HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /?q=v HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest231() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "?x")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "%C3%B1".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET ?x HTTP/1.1\r\nHost: %C3%B1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET ?x HTTP/1.1\r\nHost: %C3%B1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest232() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "?x")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "%C3%B1".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET ?x HTTP/1.1\r\nHost: %C3%B1\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET ?x HTTP/1.1\r\nHost: %C3%B1\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest233() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "//")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET // HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET // HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest234() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "//x/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET //x/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET //x/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest235() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/someconfig;mode=netascii")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "foobar.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /someconfig;mode=netascii HTTP/1.1\r\nHost: foobar.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /someconfig;mode=netascii HTTP/1.1\r\nHost: foobar.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest236() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/Index.ut2")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "10.10.10.10".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /Index.ut2 HTTP/1.1\r\nHost: 10.10.10.10\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /Index.ut2 HTTP/1.1\r\nHost: 10.10.10.10\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest237() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/0?baz=bam&qux=baz")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "somehost".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /0?baz=bam&qux=baz HTTP/1.1\r\nHost: somehost\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /0?baz=bam&qux=baz HTTP/1.1\r\nHost: somehost\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest238() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/sup")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "host".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /sup HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /sup HTTP/1.1\r\nHost: host\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest239() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar.git")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "github.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar.git HTTP/1.1\r\nHost: github.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar.git HTTP/1.1\r\nHost: github.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest240() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/channel?passwd")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "myserver.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /channel?passwd HTTP/1.1\r\nHost: myserver.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /channel?passwd HTTP/1.1\r\nHost: myserver.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest241() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo.bar.org?type=TXT")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "fw.example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo.bar.org?type=TXT HTTP/1.1\r\nHost: fw.example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo.bar.org?type=TXT HTTP/1.1\r\nHost: fw.example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest242() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/ou=People,o=JNDITutorial")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "localhost".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /ou=People,o=JNDITutorial HTTP/1.1\r\nHost: localhost\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /ou=People,o=JNDITutorial HTTP/1.1\r\nHost: localhost\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest243() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "github.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /foo/bar HTTP/1.1\r\nHost: github.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /foo/bar HTTP/1.1\r\nHost: github.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest244() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "ietf:rfc:2648")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET ietf:rfc:2648 HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET ietf:rfc:2648 HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest245() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "joe@example.org,2001:foo/bar")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET joe@example.org,2001:foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET joe@example.org,2001:foo/bar HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest246() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/path")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "H%4fSt".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /path HTTP/1.1\r\nHost: H%4fSt\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /path HTTP/1.1\r\nHost: H%4fSt\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest247() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "https://example.com:443/")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET https://example.com:443/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET https://example.com:443/ HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest248() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "d3958f5c-0777-0845-9dcf-2cb28783acaf")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET d3958f5c-0777-0845-9dcf-2cb28783acaf HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET d3958f5c-0777-0845-9dcf-2cb28783acaf HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest249() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?%22")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?%22 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?%22 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest250() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest251() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?%3C")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?%3C HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?%3C HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest252() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?%3E")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?%3E HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?%3E HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest253() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?%E2%8C%A3")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?%E2%8C%A3 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?%E2%8C%A3 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest254() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?%23%23")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?%23%23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?%23%23 HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest255() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?%GH")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?%GH HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?%GH HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest256() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest257() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest258() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test-a-colon-slash.html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test-a-colon-slash.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test-a-colon-slash.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest259() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test-a-colon-slash-slash.html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test-a-colon-slash-slash.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test-a-colon-slash-slash.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest260() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test-a-colon-slash-b.html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test-a-colon-slash-b.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test-a-colon-slash-b.html HTTP/1.1\r\nHost: \r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest261() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test-a-colon-slash-slash-b.html")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "b".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test-a-colon-slash-slash-b.html HTTP/1.1\r\nHost: b\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test-a-colon-slash-slash-b.html HTTP/1.1\r\nHost: b\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltest262() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/test?a")
                check(req.version.unwrap() == 1)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "example.org".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /test?a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /test?a HTTP/1.1\r\nHost: example.org\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }

    @kotlin.test.Test
    public fun urltestNvidia() {
        fun closure(req: Request) {
            run {
                check(req.method.unwrap() == "GET")
                check(req.path.unwrap() == "/nvidia_web_services/controller.gfeclientcontent.php/com.nvidia.services.GFEClientContent.getShieldReady/{\"gcV\":\"2.2.2.0\",\"dID\":\"1341\",\"osC\":\"6.20\",\"is6\":\"1\",\"lg\":\"1033\",\"GFPV\":\"389.08\",\"isO\":\"1\",\"sM\":\"16777216\"}")
                check(req.version.unwrap() == 0)
                check(req.headers.len() == 1)
                check(req.headers[0].name == "Host")
                check(req.headers[0].value == "gfwsl.geforce.com".encodeToByteArray())
            }
        }
        val headers = MutableList(NUM_OF_HEADERS) { EMPTY_HEADER }
        val req = Request.new(headers)
        val status = req.parse("GET /nvidia_web_services/controller.gfeclientcontent.php/com.nvidia.services.GFEClientContent.getShieldReady/{\"gcV\":\"2.2.2.0\",\"dID\":\"1341\",\"osC\":\"6.20\",\"is6\":\"1\",\"lg\":\"1033\",\"GFPV\":\"389.08\",\"isO\":\"1\",\"sM\":\"16777216\"} HTTP/1.0\r\nHost: gfwsl.geforce.com\r\n\r\n".encodeToByteArray().asRef())
        check((status).rustEquals(Result.Ok(Status.Complete(("GET /nvidia_web_services/controller.gfeclientcontent.php/com.nvidia.services.GFEClientContent.getShieldReady/{\"gcV\":\"2.2.2.0\",\"dID\":\"1341\",\"osC\":\"6.20\",\"is6\":\"1\",\"lg\":\"1033\",\"GFPV\":\"389.08\",\"isO\":\"1\",\"sM\":\"16777216\"} HTTP/1.0\r\nHost: gfwsl.geforce.com\r\n\r\n".encodeToByteArray()).size))))
        closure(req)
    }
}
