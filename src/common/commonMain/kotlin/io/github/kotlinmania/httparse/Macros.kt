// port-lint: source macros.rs
package io.github.kotlinmania.httparse

// Utility macros

private const val NEXT_TEMPLATE: String = "{ when \$bytes.next() { Some(b) -> b, None -> ret Ok(Status.Partial) } }"

private const val EXPECT_TEMPLATE: String = "expect(next(\$bytes) -> \$pat | ? \$ret)"

private const val EXPECT_TEMPLATE_1: String = "when \$e { v @\$pat -> v, unused -> ret \$ret }"

private const val COMPLETE_TEMPLATE: String = "when \$e ? { Status.Complete(v) -> v, Status.Partial -> ret Ok(Status.Partial) }"

private const val BYTE_MAP_TEMPLATE: String = "{ const fun makeMap() -> [bool; 256] { val var ret = [falseVal; 256]; val var i = 0; whileLoop i<256 { ret[i] = matches(i asTarget u8, \$(\$p) | +); i += 1; } ret } makeMap() }"

private const val SPACE_TEMPLATE: String = "{ expect(\$bytes.next() == b' ' -> Err(\$err)); \$bytes.slice(); }"

private const val NEWLINE_TEMPLATE: String = "{ when next(\$bytes) { b'\\r' -> { expect(\$bytes.next() == b'\\n' -> Err(Error.NewLine)); \$bytes.slice(); }, b'\\n' -> { \$bytes.slice(); }, unused -> ret Err(Error.NewLine) } }"

internal fun next(bytes: String = ""): String =
    NEXT_TEMPLATE.replace("\$bytes", bytes)

internal fun expect(bytes: String = "", pat: String = "", ret: String = "", e: String = "", clause: String = ""): String =
    when {
        clause == ". next = = = >" && bytes.isNotEmpty() && pat.isNotEmpty() && ret.isNotEmpty() -> arrayOf("\$bytes" to bytes, "\$pat" to pat, "\$ret" to ret).fold(EXPECT_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "= > | ?" && e.isNotEmpty() && pat.isNotEmpty() && ret.isNotEmpty() -> arrayOf("\$e" to e, "\$pat" to pat, "\$ret" to ret).fold(EXPECT_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }

internal fun complete(e: String = ""): String =
    COMPLETE_TEMPLATE.replace("\$e", e)

internal fun byteMap(p: String = ""): String =
    BYTE_MAP_TEMPLATE.replace("\$p", p)

internal fun space(bytes: String = "", err: String = ""): String =
    arrayOf("\$bytes" to bytes, "\$err" to err).fold(SPACE_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }

internal fun newline(bytes: String = ""): String =
    NEWLINE_TEMPLATE.replace("\$bytes", bytes)
