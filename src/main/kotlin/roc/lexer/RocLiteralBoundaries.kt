package org.roc.community.roc.lexer

import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import org.roc.community.roc.psi.RocTypes.*

internal object RocLiteralBoundaries {
    data class Part(val bodyStart: Int, val bodyEnd: Int, val open: Int? = null, val close: Int? = null)
    data class Escape(val end: Int, val valid: Boolean)

    // Read one token at a time. Interpolation delimiters are not literal text.
    fun part(type: IElementType, text: CharSequence, start: Int, end: Int, limit: Int): Part? = when (type) {
        STRING_START, MULTILINE_STRING_START, RocHighlightTokens.CHAR_OPEN -> Part(end, end, open = start)
        STRING_END, RocHighlightTokens.CHAR_CLOSE,
        RocHighlightTokens.RECOVERED_CHAR_CLOSE -> Part(start, start, close = start)
        STRING_PART, RocHighlightTokens.CHAR_BODY,
        RocHighlightTokens.VALID_ESCAPE, RocHighlightTokens.INVALID_ESCAPE -> Part(start, end)
        SINGLE_QUOTE -> Part(start + 1, end - 1, start, end - 1)
        TokenType.BAD_CHARACTER -> if (text[start] == '\'') {
            if (end < limit && text[end] == '\\') recoveredCharPart(text, start, end, limit)
            else Part(end, end, open = start)
        } else null
        else -> null
    }

    private fun recoveredCharPart(text: CharSequence, open: Int, start: Int, limit: Int): Part {
        var end = escapeAt(text, start, limit, closingQuote = '\'').end
        while (end < limit && text[end] !in "'\r\n") end++
        return Part(start, end, open, end.takeIf { it < limit && text[it] == '\'' })
    }

    fun escapeAt(text: CharSequence, slash: Int, bodyEnd: Int, closingQuote: Char? = null): Escape {
        val next = slash + 1
        if (next == bodyEnd || text[next] in "\r\n") return Escape(next, false)
        val kind = text[next]
        val afterKind = if (kind.isHighSurrogate() && next + 1 < bodyEnd && text[next + 1].isLowSurrogate()) {
            next + 2
        } else next + 1
        if (kind != 'u') return Escape(afterKind, kind in "nrt\\\"'\$")
        if (afterKind == bodyEnd || text[afterKind] != '(') return Escape(afterKind, false)

        var end = afterKind + 1
        var scalar = 0
        var hasDigits = false
        while (end < bodyEnd && text[end] !in ")\r\n" && text[end] != closingQuote) {
            val digit = text[end++].takeIf { it < '\u0080' }?.digitToIntOrNull(16)
            if (digit == null || scalar > 0x10FFFF) scalar = 0x110000
            else scalar = scalar * 16 + digit
            hasDigits = true
        }
        val closed = end < bodyEnd && text[end] == ')'
        return Escape(if (closed) end + 1 else end, closed && hasDigits && scalar <= 0x10FFFF && scalar !in 0xD800..0xDFFF)
    }
}
