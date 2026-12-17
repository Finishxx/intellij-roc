package org.roc.community.roc.editing

import com.intellij.application.options.CodeStyle
import com.intellij.openapi.editor.Document
import com.intellij.psi.PsiFile
import com.intellij.psi.codeStyle.CommonCodeStyleSettings.IndentOptions
import com.intellij.psi.tree.IElementType
import com.intellij.util.text.CharArrayUtil
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.psi.RocTypes.*

internal fun PsiFile.rocIndentOptions(): IndentOptions =
    CodeStyle.getSettings(this).getCommonSettings(RocLanguage).indentOptions!!

internal fun Document.lineStart(offset: Int): Int = getLineStartOffset(getLineNumber(offset))

internal fun Document.firstText(start: Int): Int = CharArrayUtil.shiftForward(charsSequence, start, " \t")

internal fun Document.indentAt(offset: Int, options: IndentOptions, levels: Int = 0): String {
    val start = lineStart(offset)
    val tabSize = options.TAB_SIZE.coerceAtLeast(1)
    val text = charsSequence
    var column = 0
    for (i in start until firstText(start)) {
        column += if (text[i] == '\t') tabSize - column % tabSize else 1
    }
    column = (column + levels * options.INDENT_SIZE).coerceAtLeast(0)
    return if (options.USE_TAB_CHARACTER) {
        "\t".repeat(column / tabSize) + " ".repeat(column % tabSize)
    } else {
        " ".repeat(column)
    }
}

internal fun closingFor(type: IElementType): IElementType? = when (type) {
    LBRACE -> RBRACE
    LBRACK -> RBRACK
    LPAREN, NO_SPACE_LPAREN -> RPAREN
    OPEN_STRING_INTERPOLATION -> CLOSE_STRING_INTERPOLATION
    else -> null
}

internal fun isClosing(type: IElementType): Boolean =
    type == RBRACE || type == RBRACK || type == RPAREN || type == CLOSE_STRING_INTERPOLATION
