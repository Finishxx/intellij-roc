package org.roc.community.roc.lsp

import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.util.text.StringUtilRt
import com.intellij.platform.lsp.api.customization.LspCompletionSupport
import com.intellij.platform.lsp.api.customization.LspCustomization
import com.intellij.platform.lsp.api.customization.LspDiagnosticsSupport
import com.intellij.platform.lsp.api.customization.LspDocumentHighlightsSupport
import com.intellij.platform.lsp.api.customization.LspFoldingRangeDisabled
import com.intellij.platform.lsp.api.customization.LspFormattingDisabled
import com.intellij.platform.lsp.api.customization.LspRenameSupport
import com.intellij.platform.lsp.api.customization.LspSemanticTokensSupport
import com.intellij.psi.PsiFile
import com.intellij.xml.util.XmlStringUtil
import org.eclipse.lsp4j.CompletionItem
import org.eclipse.lsp4j.Diagnostic
import org.eclipse.lsp4j.MarkupContent
import org.eclipse.lsp4j.MarkupKind
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.colors.RocColor

internal object RocLspCustomization : LspCustomization() {
    override val formattingCustomizer = LspFormattingDisabled
    override val foldingRangeCustomizer = LspFoldingRangeDisabled

    override val renameCustomizer: LspRenameSupport = object : LspRenameSupport() {
        override fun shouldRunRename(psiFile: PsiFile): Boolean = psiFile.language == RocLanguage
    }

    override val documentHighlightsCustomizer: LspDocumentHighlightsSupport = object : LspDocumentHighlightsSupport() {
        override fun shouldAskServerForDocumentHighlights(psiFile: PsiFile): Boolean = psiFile.language == RocLanguage
    }

    override val semanticTokensCustomizer: LspSemanticTokensSupport = object : LspSemanticTokensSupport() {
        override fun shouldAskServerForSemanticTokens(psiFile: PsiFile): Boolean = psiFile.language == RocLanguage

        override fun getTextAttributesKey(tokenType: String, modifiers: List<String>): TextAttributesKey? =
            when (tokenType) {
                "function" -> RocColor.SEMANTIC_FUNCTION
                "parameter" -> RocColor.SEMANTIC_PARAMETER
                "variable" -> RocColor.SEMANTIC_VARIABLE
                "property" -> RocColor.SEMANTIC_FIELD
                "enumMember" -> RocColor.SEMANTIC_TAG
                "namespace" -> RocColor.SEMANTIC_MODULE
                "type" -> RocColor.SEMANTIC_TYPE
                "typeParameter" -> RocColor.SEMANTIC_TYPE_VARIABLE
                else -> null
            }?.textAttributesKey
    }

    override val completionCustomizer: LspCompletionSupport = object : LspCompletionSupport() {
        override fun createLookupElement(parameters: CompletionParameters, item: CompletionItem): LookupElement? {
            useMarkdownDocumentation(item)
            return super.createLookupElement(parameters, item)
        }
    }

    override val diagnosticsCustomizer: LspDiagnosticsSupport = object : LspDiagnosticsSupport() {
        override fun getTooltip(diagnostic: Diagnostic): String {
            // lsp4j 1.0 changed Diagnostic.getMessage() to return Either; the platform helper is stable across IDE versions.
            val text = StringUtilRt.convertLineSeparators(getMessage(diagnostic))
            return "<html><pre>${XmlStringUtil.escapeString(text, true)}</pre></html>"
        }
    }
}

internal fun useMarkdownDocumentation(item: CompletionItem) {
    val text = item.documentation?.left ?: return
    item.setDocumentation(MarkupContent(MarkupKind.MARKDOWN, text))
}
