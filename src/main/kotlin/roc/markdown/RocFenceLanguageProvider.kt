package org.roc.community.roc.markdown

import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.lookup.LookupElement
import org.intellij.plugins.markdown.injection.CodeFenceLanguageProvider
import org.roc.community.roc.RocLanguage

class RocFenceLanguageProvider : CodeFenceLanguageProvider {
    override fun getLanguageByInfoString(infoString: String): RocLanguage? =
        RocLanguage.takeIf { infoString.trimStart().takeWhile { !it.isWhitespace() }.equals("roc", ignoreCase = true) }

    override fun getCompletionVariantsForInfoString(parameters: CompletionParameters): List<LookupElement> = emptyList()
}
