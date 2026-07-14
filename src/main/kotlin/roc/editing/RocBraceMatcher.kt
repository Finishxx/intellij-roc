package org.roc.community.roc.editing

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import org.roc.community.roc.psi.RocTypes

class RocBraceMatcher : PairedBraceMatcher {
    override fun getPairs(): Array<BracePair> = arrayOf(
        BracePair(RocTypes.LBRACE, RocTypes.RBRACE, true),
        BracePair(RocTypes.LBRACK, RocTypes.RBRACK, false),
        BracePair(RocTypes.LPAREN, RocTypes.RPAREN, false)
    )

    override fun isPairedBracesAllowedBeforeType(
        lbrace: IElementType,
        contextType: IElementType?
    ): Boolean = contextType in ALLOWED_BEFORE_TYPES

    override fun getCodeConstructStart(file: PsiFile?, openingBraceOffset: Int): Int = openingBraceOffset
}

private val ALLOWED_BEFORE_TYPES = setOf(
    TokenType.WHITE_SPACE,
    RocTypes.COMMA,
    RocTypes.RBRACE,
    RocTypes.RBRACK,
    RocTypes.RPAREN,
    RocTypes.LBRACE
)