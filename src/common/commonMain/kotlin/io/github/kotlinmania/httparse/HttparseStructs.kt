package io.github.kotlinmania.httparse

import io.github.kotlinmania.httparse.iter.Bytes
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.sliceAsMaybeUninitMut
import io.github.kotlinmania.rustlang.core.ptr.MutRef
import io.github.kotlinmania.rustlang.core.str.fromUtf8
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

// Note: Move this into the error enum once v2.0 is released.

/**
 * An error in parsing a chunk size.
 */
public open class InvalidChunkSize {
    override fun equals(other: Any?): Boolean = other is InvalidChunkSize

    override fun hashCode(): Int = 0

    public open fun fmt(f: StringBuilder): io.github.kotlinmania.rustlang.core.result.Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        run {
            f.append("invalid chunk size")
            RustResult.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<InvalidChunkSize> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "InvalidChunkSize",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    InvalidChunkSize()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<InvalidChunkSize> = TYPE_LAYOUT
    }
}

/**
 * Parser configuration.
 */
public open class ParserConfig(
    internal var allowSpacesAfterHeaderNameInResponses: Boolean,
    internal var allowObsoleteMultilineHeadersInResponses: Boolean,
    internal var allowMultipleSpacesInRequestLineDelimiters: Boolean,
    internal var allowMultipleSpacesInResponseStatusDelimiters: Boolean,
    internal var allowSpaceBeforeFirstHeaderName: Boolean,
    internal var ignoreInvalidHeadersInResponses: Boolean,
    internal var ignoreInvalidHeadersInRequests: Boolean,
) {
    public open fun clone(): ParserConfig = ParserConfig(allowSpacesAfterHeaderNameInResponses, allowObsoleteMultilineHeadersInResponses, allowMultipleSpacesInRequestLineDelimiters, allowMultipleSpacesInResponseStatusDelimiters, allowSpaceBeforeFirstHeaderName, ignoreInvalidHeadersInResponses, ignoreInvalidHeadersInRequests)

    override fun toString(): String = "ParserConfig { allow_spaces_after_header_name_in_responses: $allowSpacesAfterHeaderNameInResponses, allow_obsolete_multiline_headers_in_responses: $allowObsoleteMultilineHeadersInResponses, allow_multiple_spaces_in_request_line_delimiters: $allowMultipleSpacesInRequestLineDelimiters, allow_multiple_spaces_in_response_status_delimiters: $allowMultipleSpacesInResponseStatusDelimiters, allow_space_before_first_header_name: $allowSpaceBeforeFirstHeaderName, ignore_invalid_headers_in_responses: $ignoreInvalidHeadersInResponses, ignore_invalid_headers_in_requests: $ignoreInvalidHeadersInRequests }"

    /**
     * Sets whether spaces and tabs should be allowed after header names in responses.
     */
    public open fun allowSpacesAfterHeaderNameInResponses(value: Boolean): ParserConfig {
        this.allowSpacesAfterHeaderNameInResponses = value
        return this
    }

    /**
     * Sets whether multiple spaces are allowed as delimiters in request lines.
     *
     * # Background
     *
     * The [latest version of the HTTP/1.1 spec][spec] allows implementations to parse multiple
     * whitespace characters in place of the `SP` delimiters in the request line, including:
     *
     * > SP, HTAB, VT (%x0B), FF (%x0C), or bare CR
     *
     * This option relaxes the parser to allow for multiple spaces, but does *not* allow the
     * request line to contain the other mentioned whitespace characters.
     *
     * [spec]: https://httpwg.org/http-core/draft-ietf-httpbis-messaging-latest.html#rfc.section.3.p.3
     */
    public open fun allowMultipleSpacesInRequestLineDelimiters(value: Boolean): ParserConfig {
        this.allowMultipleSpacesInRequestLineDelimiters = value
        return this
    }

    /**
     * Whether multiple spaces are allowed as delimiters in request lines.
     */
    public open fun multipleSpacesInRequestLineDelimitersAreAllowed(): Boolean = this.allowMultipleSpacesInRequestLineDelimiters

    /**
     * Sets whether multiple spaces are allowed as delimiters in response status lines.
     *
     * # Background
     *
     * The [latest version of the HTTP/1.1 spec][spec] allows implementations to parse multiple
     * whitespace characters in place of the `SP` delimiters in the response status line,
     * including:
     *
     * > SP, HTAB, VT (%x0B), FF (%x0C), or bare CR
     *
     * This option relaxes the parser to allow for multiple spaces, but does *not* allow the status
     * line to contain the other mentioned whitespace characters.
     *
     * [spec]: https://httpwg.org/http-core/draft-ietf-httpbis-messaging-latest.html#rfc.section.4.p.3
     */
    public open fun allowMultipleSpacesInResponseStatusDelimiters(value: Boolean): ParserConfig {
        this.allowMultipleSpacesInResponseStatusDelimiters = value
        return this
    }

    /**
     * Whether multiple spaces are allowed as delimiters in response status lines.
     */
    public open fun multipleSpacesInResponseStatusDelimitersAreAllowed(): Boolean = this.allowMultipleSpacesInResponseStatusDelimiters

    /**
     * Sets whether obsolete multiline headers should be allowed.
     *
     * This is an obsolete part of HTTP/1. Use at your own risk. If you are
     * building an HTTP library, the newlines (`\r` and `\n`) should be
     * replaced by spaces before handing the header value to the user.
     *
     * # Example
     *
     * ```kotlin
     * import httparse.EMPTY_HEADER
     * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
     *
     * val buf = "HTTP/1.1 200 OK\r\nFolded-Header: hello\r\n there \r\n\r\n".encodeToByteArray().map { it.toUByte() }
     * val headers = MutableList(16) { EMPTY_HEADER }
     * var response = httparse.Response.new(headers)
     * val res = httparse.ParserConfig.default().allowObsoleteMultilineHeadersInResponses(true).parseResponse(response, buf)
     * check((res).rustEquals(RustResult.Ok<Usize, Error>(httparse.Status.Complete(buf.size.toUsize()))))
     * check(response.headers.size.toUsize() == 1u.toUsize())
     * check(response.headers[0].name == "Folded-Header")
     * check(response.headers[0].value == "hello\r\n there".encodeToByteArray().map { it.toUByte() })
     * ```
     */
    public open fun allowObsoleteMultilineHeadersInResponses(value: Boolean): ParserConfig {
        this.allowObsoleteMultilineHeadersInResponses = value
        return this
    }

    /**
     * Whether obsolete multiline headers should be allowed.
     */
    public open fun obsoleteMultilineHeadersInResponsesAreAllowed(): Boolean = this.allowObsoleteMultilineHeadersInResponses

    /**
     * Sets whether white space before the first header is allowed
     *
     * This is not allowed by spec but some browsers ignore it. So this an option for
     * compatibility.
     * See https://github.com/curl/curl/issues/11605 for reference
     * # Example
     *
     * ```kotlin
     * import httparse.EMPTY_HEADER
     * import io.github.kotlinmania.rustlang.core.result.Result as RustResult
     *
     * val buf = "HTTP/1.1 200 OK\r\n Space-Before-Header: hello there\r\n\r\n".encodeToByteArray().map { it.toUByte() }
     * val headers = MutableList(1) { EMPTY_HEADER }
     * var response = httparse.Response.new(headers)
     * val result = httparse.ParserConfig.default().allowSpaceBeforeFirstHeaderName(true).parseResponse(response, buf)
     * check((result).rustEquals(RustResult.Ok<Usize, Error>(httparse.Status.Complete(buf.size.toUsize()))))
     * check(response.version!! == 1u.toUByte())
     * check(response.code!! == 200u.toUShort())
     * check(response.reason!! == "OK")
     * check(response.headers.size.toUsize() == 1u.toUsize())
     * check(response.headers[0].name == "Space-Before-Header")
     * check(response.headers[0].value == "hello there".encodeToByteArray().toUByteArray().asList())
     * ```
     */
    public open fun allowSpaceBeforeFirstHeaderName(value: Boolean): ParserConfig {
        this.allowSpaceBeforeFirstHeaderName = value
        return this
    }

    /**
     * Whether white space before first header is allowed or not
     */
    public open fun spaceBeforeFirstHeaderNameAreAllowed(): Boolean = this.allowSpaceBeforeFirstHeaderName

    /**
     * Parses a request with the given config.
     */
    public open fun parseRequest(request: Request, buf: List<UByte>): Result<Usize> = request.parseWithConfig(buf, this)

    /**
     * Parses a request with the given config and buffer for headers
     */
    public open fun parseRequestWithUninitHeaders(request: Request, buf: List<UByte>, headers: MutableList<MaybeUninit<Header>>): Result<Usize> = request.parseWithConfigAndUninitHeaders(buf, this, headers)

    /**
     * Sets whether invalid header lines should be silently ignored in responses.
     *
     * This mimicks the behaviour of major browsers. You probably don't want this.
     * You should only want this if you are implementing a proxy whose main
     * purpose is to sit in front of browsers whose users access arbitrary content
     * which may be malformed, and they expect everything that works without
     * the proxy to keep working with the proxy.
     *
     * This option will prevent `ParserConfig.parseResponse` from returning
     * an error encountered when parsing a header, except if the error was caused
     * by the character NUL (ASCII code 0), as Chrome specifically always reject
     * those, or if the error was caused by a lone character `\r`, as Firefox and
     * Chrome behave differently in that case.
     *
     * The ignorable errors are:
     * * empty header names;
     * * characters that are not allowed in header names, except for `\0` and `\r`;
     * * when `allowSpacesAfterHeaderNameInResponses` is not enabled,
     *   spaces and tabs between the header name and the colon;
     * * missing colon between header name and value;
     * * when `allowObsoleteMultilineHeadersInResponses` is not enabled,
     *   headers using obsolete line folding.
     * * characters that are not allowed in header values except for `\0` and `\r`.
     *
     * If an ignorable error is encountered, the parser tries to find the next
     * line in the input to resume parsing the rest of the headers. As lines
     * contributing to a header using obsolete line folding always start
     * with whitespace, those will be ignored too. An error will be emitted
     * nonetheless if it finds `\0` or a lone `\r` while looking for the
     * next line.
     */
    public open fun ignoreInvalidHeadersInResponses(value: Boolean): ParserConfig {
        this.ignoreInvalidHeadersInResponses = value
        return this
    }

    /**
     * Sets whether invalid header lines should be silently ignored in requests.
     */
    public open fun ignoreInvalidHeadersInRequests(value: Boolean): ParserConfig {
        this.ignoreInvalidHeadersInRequests = value
        return this
    }

    /**
     * Parses a response with the given config.
     */
    public open fun parseResponse(response: Response, buf: List<UByte>): Result<Usize> = response.parseWithConfig(buf, this)

    /**
     * Parses a response with the given config and buffer for headers
     */
    public open fun parseResponseWithUninitHeaders(response: Response, buf: List<UByte>, headers: MutableList<MaybeUninit<Header>>): Result<Usize> = response.parseWithConfigAndUninitHeaders(buf, this, headers)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<ParserConfig> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "ParserConfig",
                    fields =
                        listOf(
                            FieldSpec("allowSpacesAfterHeaderNameInResponses", 1L, 1L),
                            FieldSpec("allowObsoleteMultilineHeadersInResponses", 1L, 1L),
                            FieldSpec("allowMultipleSpacesInRequestLineDelimiters", 1L, 1L),
                            FieldSpec("allowMultipleSpacesInResponseStatusDelimiters", 1L, 1L),
                            FieldSpec("allowSpaceBeforeFirstHeaderName", 1L, 1L),
                            FieldSpec("ignoreInvalidHeadersInResponses", 1L, 1L),
                            FieldSpec("ignoreInvalidHeadersInRequests", 1L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    ParserConfig(
                        (PrimitiveLayouts.BOOL).readNative(addr),
                        (PrimitiveLayouts.BOOL).readNative(addr + 1L),
                        (PrimitiveLayouts.BOOL).readNative(addr + 2L),
                        (PrimitiveLayouts.BOOL).readNative(addr + 3L),
                        (PrimitiveLayouts.BOOL).readNative(addr + 4L),
                        (PrimitiveLayouts.BOOL).readNative(addr + 5L),
                        (PrimitiveLayouts.BOOL).readNative(addr + 6L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.BOOL).writeNative(addr, value.allowSpacesAfterHeaderNameInResponses)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 1L, value.allowObsoleteMultilineHeadersInResponses)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 2L, value.allowMultipleSpacesInRequestLineDelimiters)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 3L, value.allowMultipleSpacesInResponseStatusDelimiters)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 4L, value.allowSpaceBeforeFirstHeaderName)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 5L, value.ignoreInvalidHeadersInResponses)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 6L, value.ignoreInvalidHeadersInRequests)
                },
            )

        public fun typeLayout(): StructTypeLayout<ParserConfig> = TYPE_LAYOUT

        public fun default(): ParserConfig = ParserConfig(false, false, false, false, false, false, false)
    }
}

/**
 * A parsed Request.
 *
 * The optional values will be `None` if a parse was not complete, and did not
 * parse the associated property. This allows you to inspect the parts that
 * could be parsed, before reading more, in case you wish to exit early.
 *
 * # Example
 *
 * ```kotlin
 * import httparse.EMPTY_HEADER
 *
 * val buf = "GET /404 HTTP/1.1\r\nHost:".encodeToByteArray().map { it.toUByte() }
 * val headers = MutableList(16) { EMPTY_HEADER }
 * var req = httparse.Request.new(headers)
 * val res = req.parse(buf).unwrap()
 * if (res.isPartial()) {
 *     when (req.path) {
 *         null -> {
 *             // must read more and parse again
 *         }
 *         else -> {
 *             // check router for path.
 *             // /404 doesn't exist? we could stop parsing
 *         }
 *     }
 * }
 * ```
 */
public open class Request(
    /**
     * The request method, such as `GET`.
     */
    public var method: String?,
    /**
     * The request path, such as `/ about - us`.
     */
    public var path: String?,
    /**
     * The request minor version, such as `1` for `HTTP / 1.1`.
     */
    public var version: UByte?,
    /**
     * The request headers.
     */
    public var headers: MutableList<Header>,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Request) return false
        if (this.method != other.method) return false
        if (this.path != other.path) return false
        if (this.version != other.version) return false
        if (this.headers != other.headers) return false
        return true
    }

    override fun hashCode(): Int {
        var result = (this.method?.hashCode() ?: 0)
        result = 31 * result + (this.path?.hashCode() ?: 0)
        result = 31 * result + (this.version?.hashCode() ?: 0)
        result = 31 * result + this.headers.hashCode()
        return result
    }

    override fun toString(): String = "Request { method: ${method?.let { "Some(\"$it\")" } ?: "None"}, path: ${path?.let { "Some(\"$it\")" } ?: "None"}, version: ${version?.let { "Some($it)" } ?: "None"}, headers: $headers }"

    public open fun parseWithConfigAndUninitHeaders(buf: List<UByte>, config: ParserConfig, headers: MutableList<MaybeUninit<Header>>): Result<Usize> {
        var headersSlot = headers
        val headersStorage =
            MutRef(
                0L,
                object : TypeLayout<MutableList<MaybeUninit<Header>>> {
                    override val sizeBytes: Long get() = 8L
                    override val alignBytes: Long get() = 8L
                    override fun readNative(addr: Long): MutableList<MaybeUninit<Header>> = headersSlot
                    override fun writeNative(addr: Long, value: MutableList<MaybeUninit<Header>>) {
                        headersSlot = value
                    }
                },
            )
        val origLen = buf.size.toUsize()
        val bytes = Bytes.new(buf)
        when (
            when (val tryResult = skipEmptyLines(bytes)) {
                is RustResult.Ok<*, *> -> tryResult.okValue()
                is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
            }
        ) {
            is Status.Complete -> {}
            is Status.Partial -> {
                return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
            }
        }
        val method =
            when (
                val matchVal1 =
                    when (val tryResult = parseMethod(bytes)) {
                        is RustResult.Ok<*, *> -> tryResult.okValue()
                        is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                    }
            ) {
                is Status.Complete -> {
                    val (v) = matchVal1
                    v
                }
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        this.method = method
        if (config.allowMultipleSpacesInRequestLineDelimiters) {
            when (
                when (val tryResult = skipSpaces(bytes)) {
                    is RustResult.Ok<*, *> -> tryResult.okValue()
                    is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                }
            ) {
                is Status.Complete -> {}
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        }
        this.path =
            when (
                val matchVal3 =
                    when (val tryResult = parseUri(bytes)) {
                        is RustResult.Ok<*, *> -> tryResult.okValue()
                        is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                    }
            ) {
                is Status.Complete -> {
                    val (v1) = matchVal3
                    v1
                }
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        if (config.allowMultipleSpacesInRequestLineDelimiters) {
            when (
                when (val tryResult = skipSpaces(bytes)) {
                    is RustResult.Ok<*, *> -> tryResult.okValue()
                    is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                }
            ) {
                is Status.Complete -> {}
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        }
        this.version =
            when (
                val matchVal5 =
                    when (val tryResult = parseVersion(bytes)) {
                        is RustResult.Ok<*, *> -> tryResult.okValue()
                        is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                    }
            ) {
                is Status.Complete -> {
                    val (v2) = matchVal5
                    v2
                }
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        when (
            when (val matchVal6 = bytes.next()) {
                null -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
                else -> {
                    val b = matchVal6
                    b
                }
            }
        ) {
            13u.toUByte() -> {
                when (
                    when (val matchVal7 = bytes.next()) {
                        null -> {
                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                        }
                        else -> {
                            val b1 = matchVal7
                            b1
                        }
                    }
                ) {
                    10u.toUByte() -> {}
                    else -> {
                        return RustResult.Err<Status<Usize>, Error>(Error.NewLine)
                    }
                }
                bytes.slice()
            }
            10u.toUByte() -> {
                bytes.slice()
            }
            else -> {
                return RustResult.Err<Status<Usize>, Error>(Error.NewLine)
            }
        }
        val len = origLen - bytes.len()
        val headersLen =
            when (
                val matchVal9 =
                    when (val tryResult = parseHeadersIterUninit(headersStorage, bytes, HeaderParserConfig(allowSpacesAfterHeaderName = false, allowObsoleteMultilineHeaders = false, allowSpaceBeforeFirstHeaderName = config.allowSpaceBeforeFirstHeaderName, ignoreInvalidHeaders = config.ignoreInvalidHeadersInRequests))) {
                        is RustResult.Ok<*, *> -> tryResult.okValue()
                        is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                    }
            ) {
                is Status.Complete -> {
                    val (v3) = matchVal9
                    v3
                }
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        // SAFETY: see `parseHeadersIterUninit` guarantees
        this.headers = assumeInitSlice(headersStorage.read())
        return RustResult.Ok<Status<Usize>, Error>(Status.Complete(len + headersLen))
    }

    /**
     * Try to parse a buffer of bytes into the Request,
     * except use an uninitialized slice of `Header`s.
     *
     * For more information, see `parse`
     */
    public open fun parseWithUninitHeaders(buf: List<UByte>, headers: MutableList<MaybeUninit<Header>>): Result<Usize> = this.parseWithConfigAndUninitHeaders(buf, ParserConfig.default(), headers)

    public open fun parseWithConfig(buf: List<UByte>, config: ParserConfig): Result<Usize> {
        val headers = (this.headers).also { this.headers = mutableListOf() }
        // SAFETY: see `parseHeadersIterUninit` guarantees
        return run {
            run {
                val matchVal = this.parseWithConfigAndUninitHeaders(buf, config, sliceAsMaybeUninitMut(headers))
                when {
                    matchVal is RustResult.Ok && matchVal.okValue() is Status.Complete -> {
                        val okValueVal = matchVal.okValue()
                        check(okValueVal is Status.Complete)
                        val (idx) = okValueVal
                        RustResult.Ok<Status<Usize>, Error>(Status.Complete(idx))
                    }
                    else -> {
                        val other = matchVal
                        // put the original headers back
                        this.headers = headers
                        other
                    }
                }
            }
        }
    }

    /**
     * Try to parse a buffer of bytes into the Request.
     *
     * Returns byte offset in `buf` to start of HTTP body.
     */
    public open fun parse(buf: List<UByte>): Result<Usize> = this.parseWithConfig(buf, ParserConfig.default())

    public companion object {
        /**
         * Creates a new Request, using a slice of headers you allocate.
         */
        public fun new(headers: MutableList<Header>): Request = Request(method = null, path = null, version = null, headers = headers)
    }
}

/**
 * A parsed Response.
 *
 * See `Request` docs for explanation of optional values.
 */
public open class Response(
    /**
     * The response minor version, such as `1` for `HTTP / 1.1`.
     */
    public var version: UByte?,
    /**
     * The response code, such as `200`.
     */
    public var code: UShort?,
    /**
     * The response reason-phrase, such as `OK`.
     *
     * Contains an empty string if the reason-phrase was missing or contained invalid characters.
     */
    public var reason: String?,
    /**
     * The response headers.
     */
    public var headers: MutableList<Header>,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Response) return false
        if (this.version != other.version) return false
        if (this.code != other.code) return false
        if (this.reason != other.reason) return false
        if (this.headers != other.headers) return false
        return true
    }

    override fun hashCode(): Int {
        var result = (this.version?.hashCode() ?: 0)
        result = 31 * result + (this.code?.hashCode() ?: 0)
        result = 31 * result + (this.reason?.hashCode() ?: 0)
        result = 31 * result + this.headers.hashCode()
        return result
    }

    override fun toString(): String = "Response { version: ${version?.let { "Some($it)" } ?: "None"}, code: ${code?.let { "Some($it)" } ?: "None"}, reason: ${reason?.let { "Some(\"$it\")" } ?: "None"}, headers: $headers }"

    /**
     * Try to parse a buffer of bytes into this `Response`.
     */
    public open fun parse(buf: List<UByte>): Result<Usize> = this.parseWithConfig(buf, ParserConfig.default())

    public open fun parseWithConfig(buf: List<UByte>, config: ParserConfig): Result<Usize> {
        val headers = (this.headers).also { this.headers = mutableListOf() }
        // SAFETY: see guarantees of [parseHeadersIterUninit], which leaves no uninitialized
        // headers around. On failure, the original headers are restored.
        return run {
            run {
                val matchVal = this.parseWithConfigAndUninitHeaders(buf, config, sliceAsMaybeUninitMut(headers))
                when {
                    matchVal is RustResult.Ok && matchVal.okValue() is Status.Complete -> {
                        val okValueVal = matchVal.okValue()
                        check(okValueVal is Status.Complete)
                        val (idx) = okValueVal
                        RustResult.Ok<Status<Usize>, Error>(Status.Complete(idx))
                    }
                    else -> {
                        val other = matchVal
                        // put the original headers back
                        this.headers = headers
                        other
                    }
                }
            }
        }
    }

    public open fun parseWithConfigAndUninitHeaders(buf: List<UByte>, config: ParserConfig, headers: MutableList<MaybeUninit<Header>>): Result<Usize> {
        var headersSlot = headers
        val headersStorage =
            MutRef(
                0L,
                object : TypeLayout<MutableList<MaybeUninit<Header>>> {
                    override val sizeBytes: Long get() = 8L
                    override val alignBytes: Long get() = 8L
                    override fun readNative(addr: Long): MutableList<MaybeUninit<Header>> = headersSlot
                    override fun writeNative(addr: Long, value: MutableList<MaybeUninit<Header>>) {
                        headersSlot = value
                    }
                },
            )
        val origLen = buf.size.toUsize()
        val bytes = Bytes.new(buf)
        when (
            when (val tryResult = skipEmptyLines(bytes)) {
                is RustResult.Ok<*, *> -> tryResult.okValue()
                is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
            }
        ) {
            is Status.Complete -> {}
            is Status.Partial -> {
                return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
            }
        }
        this.version =
            when (
                val matchVal1 =
                    when (val tryResult = parseVersion(bytes)) {
                        is RustResult.Ok<*, *> -> tryResult.okValue()
                        is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                    }
            ) {
                is Status.Complete -> {
                    val (v) = matchVal1
                    v
                }
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        run {
            when (
                when (val matchVal2 = bytes.next()) {
                    null -> {
                        return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                    }
                    else -> {
                        val b = matchVal2
                        b
                    }
                }
            ) {
                32u.toUByte() -> {}
                else -> {
                    return RustResult.Err<Status<Usize>, Error>(Error.Version)
                }
            }
            bytes.slice()
        }
        if (config.allowMultipleSpacesInResponseStatusDelimiters) {
            when (
                when (val tryResult = skipSpaces(bytes)) {
                    is RustResult.Ok<*, *> -> tryResult.okValue()
                    is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                }
            ) {
                is Status.Complete -> {}
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        }
        this.code =
            when (
                val matchVal5 =
                    when (val tryResult = parseCode(bytes)) {
                        is RustResult.Ok<*, *> -> tryResult.okValue()
                        is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                    }
            ) {
                is Status.Complete -> {
                    val (v1) = matchVal5
                    v1
                }
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        // RFC7230 says there must be `SP` and then reason-phrase, but admits
        // its only for legacy reasons. With the reason-phrase completely
        // optional (and preferred to be omitted) in HTTP2, we'll just
        // handle any response that doesn't include a reason-phrase, because
        // it's more lenient, and we don't care anyways.
        //
        // So, a SP means parse a reason-phrase.
        // A newline means go to headers.
        // Anything else we'll say is a malformed status.
        when (
            when (val matchVal6 = bytes.next()) {
                null -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
                else -> {
                    val b1 = matchVal6
                    b1
                }
            }
        ) {
            32u.toUByte() -> {
                if (config.allowMultipleSpacesInResponseStatusDelimiters) {
                    when (
                        when (val tryResult = skipSpaces(bytes)) {
                            is RustResult.Ok<*, *> -> tryResult.okValue()
                            is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                        }
                    ) {
                        is Status.Complete -> {}
                        is Status.Partial -> {
                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                        }
                    }
                }
                bytes.slice()
                this.reason =
                    when (
                        val matchVal8 =
                            when (val tryResult = parseReason(bytes)) {
                                is RustResult.Ok<*, *> -> tryResult.okValue()
                                is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                            }
                    ) {
                        is Status.Complete -> {
                            val (v2) = matchVal8
                            v2
                        }
                        is Status.Partial -> {
                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                        }
                    }
            }
            13u.toUByte() -> {
                when (
                    when (val matchVal9 = bytes.next()) {
                        null -> {
                            return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                        }
                        else -> {
                            val b2 = matchVal9
                            b2
                        }
                    }
                ) {
                    10u.toUByte() -> {}
                    else -> {
                        return RustResult.Err<Status<Usize>, Error>(Error.Status)
                    }
                }
                bytes.slice()
                this.reason = ""
            }
            10u.toUByte() -> {
                bytes.slice()
                this.reason = ""
            }
            else -> {
                return RustResult.Err<Status<Usize>, Error>(Error.Status)
            }
        }
        val len = origLen - bytes.len()
        val headersLen =
            when (
                val matchVal11 =
                    when (val tryResult = parseHeadersIterUninit(headersStorage, bytes, HeaderParserConfig(allowSpacesAfterHeaderName = config.allowSpacesAfterHeaderNameInResponses, allowObsoleteMultilineHeaders = config.allowObsoleteMultilineHeadersInResponses, allowSpaceBeforeFirstHeaderName = config.allowSpaceBeforeFirstHeaderName, ignoreInvalidHeaders = config.ignoreInvalidHeadersInResponses))) {
                        is RustResult.Ok<*, *> -> tryResult.okValue()
                        is RustResult.Err<*, *> -> return RustResult.Err<Status<Usize>, Error>(tryResult.errValue())
                    }
            ) {
                is Status.Complete -> {
                    val (v3) = matchVal11
                    v3
                }
                is Status.Partial -> {
                    return RustResult.Ok<Status<Usize>, Error>(Status.Partial())
                }
            }
        // SAFETY: see `parseHeadersIterUninit` guarantees
        this.headers = assumeInitSlice(headersStorage.read())
        return RustResult.Ok<Status<Usize>, Error>(Status.Complete(len + headersLen))
    }

    public companion object {
        /**
         * Creates a new `Response` using a slice of `Header`s you have allocated.
         */
        public fun new(headers: MutableList<Header>): Response = Response(version = null, code = null, reason = null, headers = headers)
    }
}

/**
 * Represents a parsed header.
 */
public open class Header(
    /**
     * The name portion of a header.
     *
     * A header name must be valid ASCII-US, so it's safe to store as a `String`.
     */
    public var name: String,
    /**
     * The value portion of a header.
     *
     * While headers **should** be ASCII-US, the specification allows for
     * values that may not be, and so the value is stored as bytes.
     */
    public var value: List<UByte>,
) {
    public open fun clone(): Header = Header(name, value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Header) return false
        if (this.name != other.name) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int {
        var result = this.name.hashCode()
        result = 31 * result + this.value.hashCode()
        return result
    }

    public open fun fmt(f: StringBuilder): io.github.kotlinmania.rustlang.core.result.Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> {
        val f1 = DebugStruct(f, "Header")
        f1.field("name", this.name)
        when (val matchVal = fromUtf8(this.value)) {
            is RustResult.Ok -> {
                val value = matchVal.okValue()
                f1.field("value", value)
            }
            else -> {
                f1.field("value", this.value)
            }
        }
        return run {
            f1.finish()
            RustResult.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object
}

public open class HeaderParserConfig(
    public var allowSpacesAfterHeaderName: Boolean,
    public var allowObsoleteMultilineHeaders: Boolean,
    public var allowSpaceBeforeFirstHeaderName: Boolean,
    public var ignoreInvalidHeaders: Boolean,
) {
    public open fun clone(): HeaderParserConfig = HeaderParserConfig(allowSpacesAfterHeaderName, allowObsoleteMultilineHeaders, allowSpaceBeforeFirstHeaderName, ignoreInvalidHeaders)

    override fun toString(): String = "HeaderParserConfig { allow_spaces_after_header_name: $allowSpacesAfterHeaderName, allow_obsolete_multiline_headers: $allowObsoleteMultilineHeaders, allow_space_before_first_header_name: $allowSpaceBeforeFirstHeaderName, ignore_invalid_headers: $ignoreInvalidHeaders }"

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<HeaderParserConfig> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "HeaderParserConfig",
                    fields =
                        listOf(
                            FieldSpec("allowSpacesAfterHeaderName", 1L, 1L),
                            FieldSpec("allowObsoleteMultilineHeaders", 1L, 1L),
                            FieldSpec("allowSpaceBeforeFirstHeaderName", 1L, 1L),
                            FieldSpec("ignoreInvalidHeaders", 1L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    HeaderParserConfig(
                        (PrimitiveLayouts.BOOL).readNative(addr),
                        (PrimitiveLayouts.BOOL).readNative(addr + 1L),
                        (PrimitiveLayouts.BOOL).readNative(addr + 2L),
                        (PrimitiveLayouts.BOOL).readNative(addr + 3L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.BOOL).writeNative(addr, value.allowSpacesAfterHeaderName)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 1L, value.allowObsoleteMultilineHeaders)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 2L, value.allowSpaceBeforeFirstHeaderName)
                    (PrimitiveLayouts.BOOL).writeNative(addr + 3L, value.ignoreInvalidHeaders)
                },
            )

        public fun typeLayout(): StructTypeLayout<HeaderParserConfig> = TYPE_LAYOUT

        public fun default(): HeaderParserConfig = HeaderParserConfig(false, false, false, false)
    }
}
