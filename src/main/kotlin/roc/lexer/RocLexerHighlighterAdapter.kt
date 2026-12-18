package org.roc.community.roc.lexer

import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.psi.RocTypes.*

internal object RocHighlightTokens {
    val DOC_COMMENT = IElementType("DOC_COMMENT", RocLanguage)
    val VALID_ESCAPE = IElementType("VALID_ESCAPE", RocLanguage)
    val INVALID_ESCAPE = IElementType("INVALID_ESCAPE", RocLanguage)
    val CHAR_OPEN = IElementType("CHAR_OPEN", RocLanguage)
    val CHAR_BODY = IElementType("CHAR_BODY", RocLanguage)
    val CHAR_CLOSE = IElementType("CHAR_CLOSE", RocLanguage)
    val RECOVERED_CHAR_CLOSE = IElementType("RECOVERED_CHAR_CLOSE", RocLanguage)

    fun isComment(type: IElementType?) = type == COMMENT || type == DOC_COMMENT
}

class RocLexerHighlighterAdapter : LexerBase() {
    private data class Span(val type: IElementType, val start: Int, val end: Int, val state: Int = 1)

    private val base = RocLexerAdapter()
    private lateinit var text: CharSequence
    private var limit = 0
    private var current: Span? = null
    private var pending = emptyList<Span>().iterator()

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        text = buffer
        limit = endOffset
        pending = emptyList<Span>().iterator()
        // Restarting at a token with state zero gives the same token suffix as a full scan.
        // A nonzero LexerPosition needs replay to recover the interpolation stack.
        base.start(buffer, if (initialState == 0) startOffset else 0, endOffset, 0)
        advance()
        while (current != null && tokenStart < startOffset) advance()
    }

    override fun getState(): Int = current?.state ?: 0
    override fun getTokenType(): IElementType? = current?.type
    override fun getTokenStart(): Int = current?.start ?: limit
    override fun getTokenEnd(): Int = current?.end ?: limit
    override fun getBufferSequence(): CharSequence = text
    override fun getBufferEnd(): Int = limit

    override fun advance() {
        current = if (pending.hasNext()) pending.next() else project()
    }

    private fun project(): Span? {
        val type = base.tokenType ?: return null
        val token = Span(type, base.tokenStart, base.tokenEnd, if (base.state == 0) 0 else 1)
        base.advance()
        when (type) {
            NO_SPACE_LPAREN -> return token.copy(type = LPAREN)
            COMMENT -> if (isDocComment(token.start, token.end)) return token.copy(type = RocHighlightTokens.DOC_COMMENT)
            STRING_PART -> {
                var end = token.end
                // Unicode escapes can cross adjacent body tokens, but not a literal delimiter.
                while (base.tokenType == STRING_PART) {
                    end = base.tokenEnd
                    base.advance()
                }
                pending = stringBody(token.start, end).iterator()
                return pending.next()
            }
            SINGLE_QUOTE, TokenType.BAD_CHARACTER -> {
                val part = RocLiteralBoundaries.part(type, text, token.start, token.end, limit)
                if (part != null && part.bodyStart < part.bodyEnd && text[part.bodyStart] == '\\') {
                    val end = part.bodyEnd
                    if (type == TokenType.BAD_CHARACTER) resumeAfterRecoveredChar(part)
                    val escape = RocLiteralBoundaries.escapeAt(text, part.bodyStart, end)
                    val pieces = mutableListOf(Span(escapeType(escape), part.bodyStart, escape.end))
                    if (escape.end < end) pieces.add(Span(RocHighlightTokens.CHAR_BODY, escape.end, end))
                    part.close?.let { close ->
                        val closeType = if (type == SINGLE_QUOTE) RocHighlightTokens.CHAR_CLOSE
                        else RocHighlightTokens.RECOVERED_CHAR_CLOSE
                        pieces.add(Span(closeType, close, close + 1))
                    }
                    pending = pieces.iterator()
                    return if (type == SINGLE_QUOTE) token.copy(type = RocHighlightTokens.CHAR_OPEN, end = part.bodyStart)
                    else token
                }
            }
        }
        return token
    }

    private fun resumeAfterRecoveredChar(part: RocLiteralBoundaries.Part) {
        // Skip the recovered source span without lexing its contents as code.
        // Reset the same scanner to keep its interpolation stack.
        var state = base.flex.yystate()
        if (part.close != null) {
            state = if (state == RocLexer.INTERP_TOKEN) RocLexer.INTERP_EXPR else RocLexer.AFTER_EXPR
        }
        base.start(text, part.close?.plus(1) ?: part.bodyEnd, limit, state)
    }

    private fun stringBody(start: Int, end: Int) = sequence {
        var offset = start
        while (offset < end) {
            if (text[offset] == '\\') {
                val escape = RocLiteralBoundaries.escapeAt(text, offset, end)
                yield(Span(escapeType(escape), offset, escape.end))
                offset = escape.end
            } else {
                val plain = offset++
                while (offset < end && text[offset] != '\\') offset++
                yield(Span(STRING_PART, plain, offset))
            }
        }
    }

    private fun escapeType(escape: RocLiteralBoundaries.Escape) =
        if (escape.valid) RocHighlightTokens.VALID_ESCAPE else RocHighlightTokens.INVALID_ESCAPE

    private fun isDocComment(start: Int, end: Int): Boolean {
        if (start + 1 >= end || text[start + 1] != '#' || (start + 2 < end && text[start + 2] == '#')) return false
        var before = start - 1
        while (before >= 0 && text[before] in " \t") before--
        return before < 0 || text[before] in "\r\n"
    }
}
