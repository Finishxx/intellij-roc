package org.roc.community.roc.editing

import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.TokenType
import com.intellij.psi.SyntaxTraverser
import com.intellij.psi.tree.IElementType
import org.roc.community.roc.psi.RocTypes.*

class RocFoldingBuilder : FoldingBuilderEx(), DumbAware {
    private class Opening(
        val close: IElementType,
        val node: ASTNode,
        val start: Int,
        val placeholder: String,
        val previousOfKind: Opening?,
    )

    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        val text = document.immutableCharSequence
        val openings = ArrayDeque<Opening>()
        val latestByClose = mutableMapOf<IElementType, Opening?>()

        fun open(close: IElementType, node: ASTNode, start: Int, placeholder: String) {
            val opening = Opening(close, node, start, placeholder, latestByClose[close])
            openings.addLast(opening)
            latestByClose[close] = opening
        }

        val folds = mutableListOf<FoldingDescriptor>()
        var firstComment: ASTNode? = null
        var firstCommentStart = -1
        var firstCommentLine = -1
        var lastCommentLine = -1
        var lastCommentEnd = -1

        fun finishCommentRun() {
            val first = firstComment
            if (first != null && firstCommentLine < lastCommentLine) {
                folds += FoldingDescriptor(first, TextRange(firstCommentStart, lastCommentEnd), null, "#...")
            }
            firstComment = null
        }

        val leaves = SyntaxTraverser.astTraverser(root.node).filter { it.firstChildNode == null && it.textLength > 0 }
        var end = root.textRange.startOffset
        for (node in leaves) {
            val start = end
            end += node.textLength
            when (val type = node.elementType) {
                COMMENT -> {
                    val line = document.getLineNumber(start)
                    if (line != lastCommentLine + 1) finishCommentRun()
                    val lineStart = document.getLineStartOffset(line)
                    if ((lineStart until start).all { text[it] in " \t" }) {
                        if (firstComment == null) {
                            firstComment = node
                            firstCommentLine = line
                            firstCommentStart = start
                        }
                        lastCommentLine = line
                        lastCommentEnd = end
                    } else {
                        finishCommentRun()
                    }
                }
                TokenType.WHITE_SPACE -> Unit
                else -> {
                    finishCommentRun()
                    when (type) {
                        LBRACE -> open(RBRACE, node, start, "{...}")
                        LBRACK -> open(RBRACK, node, start, "[...]")
                        LPAREN, NO_SPACE_LPAREN -> open(RPAREN, node, start, "(...)")
                        RBRACE, RBRACK, RPAREN -> {
                            val opening = latestByClose[type] ?: continue
                            // Discard unclosed inner delimiters so fold ranges do not cross.
                            do {
                                val removed = openings.removeLast()
                                latestByClose[removed.close] = removed.previousOfKind
                            } while (removed !== opening)
                            if (document.getLineNumber(opening.start) < document.getLineNumber(start)) {
                                folds += FoldingDescriptor(opening.node, TextRange(opening.start, end), null, opening.placeholder)
                            }
                        }
                    }
                }
            }
        }
        finishCommentRun()
        return folds.toTypedArray()
    }

    override fun getPlaceholderText(node: ASTNode): String = "..."
    override fun isCollapsedByDefault(node: ASTNode): Boolean = false
}
