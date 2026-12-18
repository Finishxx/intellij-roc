package org.roc.community.roc.editing

import com.intellij.codeInsight.editorActions.TypedHandlerDelegate
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.editor.Caret
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key
import com.intellij.psi.PsiFile
import org.roc.community.roc.RocFileType

class RocQuoteTyping : TypedHandlerDelegate() {
    private val quotes = RocQuoteHandler()

    override fun newTypingStarted(c: Char, editor: Editor, context: DataContext) {
        editor.putUserData(inLiteral, null)
    }

    override fun beforeCharTyped(c: Char, project: Project, editor: Editor, file: PsiFile, fileType: FileType): Result {
        val caret = editor.caretModel.currentCaret
        val offset = caret.offset
        val insertion = if (fileType == RocFileType && (c == '"' || c == '\'') && quotes.isInLiteralBody(editor, offset)) {
            Insertion(c, caret, offset, editor.document.modificationStamp)
        } else null
        editor.putUserData(inLiteral, insertion)
        return Result.CONTINUE
    }

    override fun beforeClosingQuoteInserted(quote: CharSequence, project: Project, editor: Editor, file: PsiFile): Result {
        val insertion = editor.getUserData(inLiteral)
        editor.putUserData(inLiteral, null)
        val caret = editor.caretModel.currentCaret
        val document = editor.document
        // TypedHandler leaves the typed quote just before the caret, even after padding virtual space.
        val typedOffset = caret.offset - 1
        return if (insertion != null && caret === insertion.caret && quote.singleOrNull() == insertion.quote &&
            document.modificationStamp != insertion.stamp && typedOffset >= insertion.startOffset &&
            document.charsSequence.getOrNull(typedOffset) == insertion.quote
        ) Result.STOP else Result.CONTINUE
    }

    private data class Insertion(val quote: Char, val caret: Caret, val startOffset: Int, val stamp: Long)

    private companion object {
        val inLiteral = Key.create<Insertion>("roc.quote.typing.in.literal")
    }
}
