package org.roc.community.roc.lsp

import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.openapi.util.text.StringUtilRt
import com.intellij.platform.lsp.api.customization.LspCompletionSupport
import com.intellij.platform.lsp.api.customization.LspCustomization
import com.intellij.platform.lsp.api.customization.LspDiagnosticsSupport
import com.intellij.xml.util.XmlStringUtil
import org.eclipse.lsp4j.CompletionItem
import org.eclipse.lsp4j.Diagnostic
import org.eclipse.lsp4j.MarkupContent
import org.eclipse.lsp4j.MarkupKind

internal object RocLspCustomization : LspCustomization() {
    override val completionCustomizer: LspCompletionSupport = object : LspCompletionSupport() {
        override fun createLookupElement(parameters: CompletionParameters, item: CompletionItem): LookupElement? {
            useMarkdownDocumentation(item)
            return super.createLookupElement(parameters, item)
        }
    }

    override val diagnosticsCustomizer: LspDiagnosticsSupport = object : LspDiagnosticsSupport() {
        override fun getTooltip(diagnostic: Diagnostic): String {
            val text = StringUtilRt.convertLineSeparators(diagnostic.message)
            return "<html><pre>${XmlStringUtil.escapeString(text, true)}</pre></html>"
        }
    }
}

internal fun useMarkdownDocumentation(item: CompletionItem) {
    val text = item.documentation?.left ?: return
    item.setDocumentation(MarkupContent(MarkupKind.MARKDOWN, text))
}
