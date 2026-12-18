package org.roc.community.roc.editing

import com.intellij.codeInsight.CodeInsightSettings
import com.intellij.codeInsight.editorActions.BackspaceHandlerDelegate
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.editor.Caret
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.actionSystem.EditorActionHandler
import com.intellij.openapi.util.Key
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiUtilBase
import org.roc.community.roc.RocFileType

class RocQuoteBackspace : BackspaceHandlerDelegate() {
    private val quotes = RocQuoteHandler()

    override fun beforeCharDeleted(c: Char, file: PsiFile, editor: Editor) {
        if (!handles(c, file)) return
        val offset = editor.caretModel.offset - 1
        val pair = if (quotes.isEmptyPair(editor, offset)) {
            Mate(offset, editor.document.textLength - 1)
        } else null
        editor.putUserData(mate, pair)
    }

    override fun charDeleted(c: Char, file: PsiFile, editor: Editor): Boolean {
        if (!handles(c, file)) return false
        val pair = editor.getUserData(mate)
        editor.putUserData(mate, null)

        val document = editor.document
        if (pair != null && editor.caretModel.offset == pair.offset && document.textLength == pair.length &&
            document.charsSequence.getOrNull(pair.offset) == c
        ) {
            document.deleteString(pair.offset, pair.offset + 1)
        }
        // Only the tokens before deletion determine whether a mate should be removed.
        return true
    }

    private data class Mate(val offset: Int, val length: Int)

    private companion object {
        val mate = Key.create<Mate>("roc.quote.backspace.mate")
    }
}

class RocQuoteWordBackspace(private val original: EditorActionHandler) : EditorActionHandler.ForEachCaret() {
    private val quotes = RocQuoteHandler()

    override fun isEnabledForCaret(editor: Editor, caret: Caret, dataContext: DataContext?): Boolean =
        original.isEnabled(editor, caret, dataContext)

    override fun doExecute(editor: Editor, caret: Caret, dataContext: DataContext?) {
        val document = editor.document
        val offset = caret.offset - 1
        val c = document.charsSequence.getOrNull(offset)
        val project = dataContext?.let(CommonDataKeys.PROJECT::getData)
        val file = project?.let { PsiUtilBase.getPsiFileInEditor(editor, it) }
        if (caret.hasSelection() || c == null || file == null || !handles(c, file)) {
            original.execute(editor, caret, dataContext)
            return
        }

        // The platform checks the mate at the original offset after deleting to the word start.
        val previous = document.getUserData(deletion)
        document.putUserData(deletion, Deletion(offset, document.textLength - 1, quotes.isEmptyPair(editor, offset)))
        try {
            original.execute(editor, caret, dataContext)
        } finally {
            document.putUserData(deletion, previous)
        }
    }

    private data class Deletion(val offset: Int, val length: Int, val wasEmptyPair: Boolean)

    companion object {
        private val deletion = Key.create<Deletion>("roc.quote.word.backspace")

        internal fun canDeleteMate(document: Document?, offset: Int): Boolean? {
            val original = document?.getUserData(deletion) ?: return null
            return original.wasEmptyPair && original.offset == offset && original.length == document.textLength
        }
    }
}

private fun handles(c: Char, file: PsiFile): Boolean =
    (c == '"' || c == '\'') && file.fileType == RocFileType && CodeInsightSettings.getInstance().AUTOINSERT_PAIR_QUOTE
