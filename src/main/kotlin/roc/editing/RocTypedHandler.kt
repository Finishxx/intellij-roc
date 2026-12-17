package org.roc.community.roc.editing

import com.intellij.codeInsight.editorActions.TypedHandler
import com.intellij.codeInsight.editorActions.TypedHandlerDelegate
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiFile
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.psi.RocTypes.KW_ELSE

class RocTypedHandler : TypedHandlerDelegate() {
    override fun beforeCharTyped(c: Char, project: Project, editor: Editor, file: PsiFile, fileType: FileType): Result {
        val offset = editor.caretModel.offset
        val document = editor.document
        // IntelliJ skips charTyped when it moves over an existing closing bracket.
        if (file.language == RocLanguage && c in "}])" && offset < document.textLength &&
            offset == document.firstText(document.lineStart(offset)) && TypedHandler.handleRParen(editor, fileType, c)
        ) {
            outdent(editor, file, offset)
            return Result.STOP
        }
        return Result.CONTINUE
    }

    override fun charTyped(c: Char, project: Project, editor: Editor, file: PsiFile): Result {
        if (file.language == RocLanguage && c in "}])e") {
            val offset = editor.caretModel.offset - 1
            if (offset >= 0) outdent(editor, file, offset)
        }
        return Result.CONTINUE
    }

    private fun outdent(editor: Editor, file: PsiFile, offset: Int) {
        val document = editor.document
        val start = document.lineStart(offset)
        val first = document.firstText(start)
        val token = editor.highlighter.createIterator(offset)
        if (token.atEnd() || token.start != first) return
        val options = file.rocIndentOptions()
        val indent = when {
            token.tokenType == KW_ELSE && token.end == editor.caretModel.offset -> document.indentAt(start, options, -1)
            isClosing(token.tokenType) -> {
                val opener = matchingOpener(editor, offset) ?: return
                document.indentAt(opener, options)
            }
            else -> return
        }
        if (document.charsSequence.subSequence(start, first).toString() != indent) {
            document.replaceString(start, first, indent)
        }
    }

    private fun matchingOpener(editor: Editor, offset: Int): Int? {
        val token = editor.highlighter.createIterator(offset)
        val pending = ArrayDeque(listOf(token.tokenType))
        token.retreat()
        while (!token.atEnd()) {
            val type = token.tokenType
            val closer = closingFor(type)
            if (closer == pending.last()) {
                pending.removeLast()
                if (pending.isEmpty()) return token.start
            } else if (isClosing(type)) {
                pending.addLast(type)
            }
            token.retreat()
        }
        return null
    }
}
