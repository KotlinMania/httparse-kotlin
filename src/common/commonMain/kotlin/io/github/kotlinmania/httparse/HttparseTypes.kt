package io.github.kotlinmania.httparse

import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.toIsize
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * An error in parsing.
 */
public sealed class Error : io.github.kotlinmania.rustlang.core.error.Error {
    /**
     * Invalid byte in header name.
     */
    public data object HeaderName : Error()

    /**
     * Invalid byte in header value.
     */
    public data object HeaderValue : Error()

    /**
     * Invalid byte in new line.
     */
    public data object NewLine : Error()

    /**
     * Invalid byte in Response status.
     */
    public data object Status : Error()

    /**
     * Invalid byte where token is required.
     */
    public data object Token : Error()

    /**
     * Parsed more headers than provided buffer can contain.
     */
    public data object TooManyHeaders : Error()

    /**
     * Invalid byte in HTTP version.
     */
    public data object Version : Error()

    public fun rustEquals(other: Error): Boolean = this == other

    private fun kmDiscriminant(): Int =
        when (this) {
            HeaderName -> 0
            HeaderValue -> 1
            NewLine -> 2
            Status -> 3
            Token -> 4
            TooManyHeaders -> 5
            Version -> 6
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()

    public fun toIsize(): Isize = kmDiscriminant().toIsize()

    public fun toUsize(): Usize = kmDiscriminant().toUsize()

    public open fun descriptionStr(): String =
        when (this) {
            Error.HeaderName -> "invalid header name"
            Error.HeaderValue -> "invalid header value"
            Error.NewLine -> "invalid new line"
            Error.Status -> "invalid response status"
            Error.Token -> "invalid token"
            Error.TooManyHeaders -> "too many headers"
            Error.Version -> "invalid HTTP version"
        }

    public open fun fmt(f: StringBuilder): io.github.kotlinmania.rustlang.core.result.Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        run {
            f.append(this.descriptionStr())
            RustResult.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }

    public override fun description(): String = this.descriptionStr()

    final override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()
}

/**
 * A Result of any parsing action.
 *
 * If the input is invalid, an `Error` will be returned. Note that incomplete
 * data is not considered invalid, and so will not return an error, but rather
 * a `Ok(Status.Partial)`.
 */
public typealias Result<T> = io.github.kotlinmania.rustlang.core.result.Result<Status<T>, Error>

/**
 * The result of a successful parse pass.
 *
 * `Complete` is used when the buffer contained the complete value.
 * `Partial` is used when parsing did not reach the end of the expected value,
 * but no invalid data was found.
 */
public sealed class Status<T> {
    /**
     * The completed result.
     */
    public data class Complete<T>(
        public var value: T,
    ) : Status<T>()

    /**
     * A partial result.
     */
    public class Partial<T> : Status<T>() {
        override fun equals(other: Any?): Boolean = other is Partial<*>
        override fun hashCode(): Int = "Status::Partial".hashCode()
    }

    public fun rustEquals(other: Status<T>): Boolean = this == other

    final override fun toString(): String =
        when (this) {
            is Complete -> "Complete($value)"
            is Partial -> "Partial"
        }

    /**
     * Convenience method to check if status is complete.
     */
    public open fun isComplete(): Boolean =
        when (this) {
            is Status.Complete -> true
            is Status.Partial -> false
        }

    /**
     * Convenience method to check if status is partial.
     */
    public open fun isPartial(): Boolean =
        when (this) {
            is Status.Complete -> false
            is Status.Partial -> true
        }

    /**
     * Convenience method to unwrap a Complete value. Panics if the status is
     * `Partial`.
     */
    public open fun unwrap(): T =
        when (this) {
            is Status.Complete -> {
                val (t) = this
                t
            }
            is Status.Partial -> error("Tried to unwrap Status::Partial")
        }
}
