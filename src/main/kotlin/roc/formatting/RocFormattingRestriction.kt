package org.roc.community.roc.formatting

import com.intellij.lang.LanguageFormattingRestriction
import com.intellij.psi.PsiElement
import org.roc.community.roc.util.RocFileUtil

class RocFormattingRestriction : LanguageFormattingRestriction {
    override fun isFormatterAllowed(context: PsiElement): Boolean = true

    override fun isAutoFormatAllowed(context: PsiElement): Boolean =
        !RocFileUtil.isRocFile(context.containingFile?.viewProvider?.virtualFile)
}
