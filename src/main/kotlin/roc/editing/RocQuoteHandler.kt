package org.roc.community.roc.editing

import com.intellij.codeInsight.editorActions.QuoteHandler
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.highlighter.HighlighterIterator
import com.intellij.psi.TokenType
import org.roc.community.roc.lexer.RocLiteralBoundaries
import org.roc.community.roc.psi.RocTypes.CLOSE_STRING_INTERPOLATION
import org.roc.community.roc.psi.RocTypes.MULTILINE_STRING_START

class RocQuoteHandler : QuoteHandler {
    override fun isOpeningQuote(iterator: HighlighterIterator, offset: Int): Boolean =
        RocQuoteWordBackspace.canDeleteMate(iterator.document, offset) ?: isOpeningDelimiter(iterator, offset)

    private fun isOpeningDelimiter(iterator: HighlighterIterator, offset: Int): Boolean {
        val part = iterator.literalPart() ?: return false
        return part.open == offset && iterator.tokenType != MULTILINE_STRING_START &&
            !iterator.isEmptyCharClose(part)
    }

    override fun isClosingQuote(iterator: HighlighterIterator, offset: Int): Boolean {
        val part = iterator.literalPart() ?: return false
        return part.close == offset || (part.open == offset && iterator.isEmptyCharClose(part))
    }

    override fun isInsideLiteral(iterator: HighlighterIterator): Boolean = iterator.literalPart() != null

    // Only reuse an adjacent closer. An inserted quote can change how a distant quote is tokenized.
    override fun hasNonClosedLiteral(editor: Editor, iterator: HighlighterIterator, offset: Int): Boolean =
        !hasAdjacentCloser(editor, offset)

    internal fun isEmptyPair(editor: Editor, offset: Int): Boolean =
        hasAdjacentCloser(editor, offset) && isOpeningDelimiter(editor.highlighter.createIterator(offset), offset)

    internal fun isInLiteralBody(editor: Editor, offset: Int): Boolean {
        if (offset > 0) {
            val left = editor.highlighter.createIterator(offset - 1)
            if (left.tokenType == CLOSE_STRING_INTERPOLATION) return true
            val part = left.literalPart()
            if (part != null && offset in part.bodyStart..part.bodyEnd && !left.isEmptyCharClose(part)) return true
        }

        if (offset == editor.document.textLength) return false
        val part = editor.highlighter.createIterator(offset).literalPart() ?: return false
        return offset in part.bodyStart..part.bodyEnd
    }

    private fun hasAdjacentCloser(editor: Editor, offset: Int): Boolean {
        val text = editor.document.charsSequence
        val next = offset + 1
        return offset >= 0 && next < text.length && text[offset] == text[next] &&
            isClosingQuote(editor.highlighter.createIterator(next), next)
    }

    private fun HighlighterIterator.literalPart(): RocLiteralBoundaries.Part? {
        if (atEnd()) return null
        val text = document?.charsSequence ?: return null
        return RocLiteralBoundaries.part(tokenType, text, start, end, text.length)
    }

    // Treat consecutive bare apostrophe tokens as pairs from left to right.
    private fun HighlighterIterator.isEmptyCharClose(part: RocLiteralBoundaries.Part): Boolean {
        if (tokenType != TokenType.BAD_CHARACTER || part.bodyEnd != end) return false
        var preceding = 0
        retreat()
        while (!atEnd() && tokenType == TokenType.BAD_CHARACTER && literalPart()?.open == start) {
            preceding++
            retreat()
        }
        repeat(preceding + 1) { advance() }
        return preceding % 2 != 0
    }
}
