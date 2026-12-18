package org.roc.community.roc.editing

import com.intellij.codeInsight.CodeInsightSettings
import com.intellij.codeInsight.editorActions.enter.EnterAfterUnmatchedBraceHandler
import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegate
import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegate.Result
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorModificationUtil
import com.intellij.openapi.editor.actionSystem.EditorActionHandler
import com.intellij.openapi.editor.highlighter.HighlighterIterator
import com.intellij.openapi.util.Key
import com.intellij.openapi.util.Ref
import com.intellij.openapi.util.UserDataHolder
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import com.intellij.util.text.CharArrayUtil
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.lexer.RocHighlightTokens.isComment
import org.roc.community.roc.psi.RocTypes.*

class RocEnterHandler : EnterHandlerDelegate {
    override fun preprocessEnter(
        file: PsiFile,
        editor: Editor,
        caretOffset: Ref<Int>,
        caretAdvance: Ref<Int>,
        dataContext: DataContext,
        originalHandler: EditorActionHandler?
    ): Result {
        if (file.language != RocLanguage || !editor.isInsertMode) return Result.Continue
        val context = dataContext as? UserDataHolder
        context?.putUserData(unmatchedIndent, null)
        val settings = CodeInsightSettings.getInstance()
        if (!settings.SMART_INDENT_ON_ENTER) return Result.Continue

        val document = editor.document
        val offset = caretOffset.get()
        val start = document.lineStart(offset)
        val first = document.firstText(start)
        if (offset <= first) return Result.Continue

        val text = document.charsSequence
        val end = document.getLineEndOffset(document.getLineNumber(offset))
        val highlighter = editor.highlighter
        val firstToken = highlighter.createIterator(first)
        if (isComment(firstToken.tokenType) && firstToken.start == first &&
            offset >= first + 2 && text[first + 1] == '#' &&
            (first + 2 == end || text[first + 2].isWhitespace())
        ) {
            val prefix = text.subSequence(start, first)
            return split(editor, caretOffset, offset, offset, "\n${prefix}## ")
        }

        val left = CharArrayUtil.shiftBackward(text, offset - 1, " \t")
        val right = CharArrayUtil.shiftForward(text, offset, " \t")
        val previous = highlighter.createIterator(left)
        val closer = closingFor(previous.tokenType)
        val options by lazy { file.rocIndentOptions() }
        val inner by lazy { document.indentAt(offset, options, 1) }

        if (closer != null && previous.end == left + 1 && right < end) {
            val next = highlighter.createIterator(right)
            if (next.start == right && next.tokenType == closer) {
                val outer = document.indentAt(offset, options)
                return split(editor, caretOffset, left + 1, right, "\n$inner", "\n$outer")
            }
        }

        if (right != end || !increasesIndent(previous, first, left, text)) return Result.Continue

        // IDEA inserts and positions the missing brace. Roc only indents the new line in that case.
        if (settings.INSERT_BRACE_ON_ENTER && text[offset - 1] == '{' &&
            EnterAfterUnmatchedBraceHandler.isAfterUnmatchedLBrace(editor, offset, file.fileType)
        ) {
            context?.putUserData(unmatchedIndent, inner)
            return Result.Continue
        }

        return split(editor, caretOffset, offset, offset, "\n$inner")
    }

    override fun postProcessEnter(file: PsiFile, editor: Editor, dataContext: DataContext): Result {
        if (file.language != RocLanguage) return Result.Continue
        val context = dataContext as? UserDataHolder ?: return Result.Continue
        val indent = context.getUserData(unmatchedIndent) ?: return Result.Continue
        context.putUserData(unmatchedIndent, null)
        val document = editor.document
        val start = document.lineStart(editor.caretModel.offset)
        document.replaceString(start, document.firstText(start), indent)
        editor.caretModel.moveToOffset(start + indent.length)
        EditorModificationUtil.scrollToCaret(editor)
        return Result.Continue
    }

    private fun increasesIndent(it: HighlighterIterator, first: Int, left: Int, text: CharSequence): Boolean {
        if (isComment(it.tokenType)) {
            it.retreat()
            if (!it.atEnd() && it.tokenType == TokenType.WHITE_SPACE) it.retreat()
        } else if (it.end != left + 1) {
            return false
        }
        if (it.atEnd() || it.start < first) return false
        return when (it.tokenType) {
            OP_ASSIGN -> it.start == 0 || text[it.start - 1] !in "=!<>"
            OP_COLON_EQUAL, OP_DOUBLE_DOT_EQUALS, OP_ARROW, OP_FAT_ARROW, KW_ELSE -> true
            OP_BAR -> endsWithLambdaHead(it, first)
            else -> closingFor(it.tokenType) != null
        }
    }

    private fun endsWithLambdaHead(it: HighlighterIterator, first: Int): Boolean {
        val lastBar = it.start
        while (it.start > first) it.retreat()

        var depth = 0
        var headDepth: Int? = null
        var canOpenHead = true
        while (!it.atEnd()) {
            val type = it.tokenType
            val closesHead = type == OP_BAR && headDepth == depth
            if (it.start == lastBar) return closesHead

            // Bars inside a parameter group can separate patterns without closing the head.
            when {
                closesHead -> headDepth = null
                type == OP_BAR && headDepth == null && canOpenHead -> headDepth = depth
                closingFor(type) != null -> depth++
                isClosing(type) -> {
                    if (headDepth == depth) headDepth = null
                    depth--
                }
            }
            if (type != TokenType.WHITE_SPACE) canOpenHead = closesHead || expectsOperandAfter(type)
            it.advance()
        }
        return false
    }

    private fun expectsOperandAfter(type: IElementType): Boolean = closingFor(type) != null || when (type) {
        COMMA, OP_COLON, OP_ASSIGN, OP_COLON_EQUAL, OP_ARROW, OP_FAT_ARROW, OP_PIZZA,
        OP_PLUS, OP_BINARY_MINUS, OP_UNARY_MINUS, OP_BANG, OP_STAR, OP_SLASH, OP_DOUBLE_SLASH, OP_PERCENT,
        OP_EQUALS, OP_NOT_EQUALS, OP_GREATER_THAN, OP_LESS_THAN, OP_GREATER_THAN_OR_EQ, OP_LESS_THAN_OR_EQ,
        OP_DOUBLE_QUESTION, OP_QUESTION, OP_DOUBLE_DOT_LESS_THAN, OP_DOUBLE_DOT_EQUALS,
        KW_AND, KW_OR, KW_IF, KW_ELSE, KW_MATCH, KW_IN, KW_RETURN, KW_DBG, KW_CRASH, KW_BREAK -> true
        else -> false
    }

    private fun split(
        editor: Editor, caretOffset: Ref<Int>, start: Int, end: Int, beforeCaret: String, afterCaret: String = ""
    ): Result {
        editor.document.replaceString(start, end, beforeCaret + afterCaret)
        editor.caretModel.moveToOffset(start + beforeCaret.length)
        caretOffset.set(editor.caretModel.offset)
        EditorModificationUtil.scrollToCaret(editor)
        return Result.Stop
    }

    private companion object {
        val unmatchedIndent = Key.create<String>("roc.enter.unmatched.indent")
    }
}
