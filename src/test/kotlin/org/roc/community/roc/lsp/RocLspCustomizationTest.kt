package org.roc.community.roc.lsp

import com.intellij.markdown.utils.doc.DocMarkdownToHtmlConverter
import com.intellij.openapi.application.runReadActionBlocking
import com.intellij.openapi.fileTypes.PlainTextFileType
import com.intellij.platform.lsp.api.customization.LspFormattingDisabled
import com.intellij.psi.PsiFileFactory
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.eclipse.lsp4j.CompletionItem
import org.eclipse.lsp4j.Diagnostic
import org.eclipse.lsp4j.MarkupContent
import org.eclipse.lsp4j.MarkupKind
import org.eclipse.lsp4j.Range
import org.roc.community.roc.RocFileType
import org.roc.community.roc.colors.RocColor
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors as Default

class RocLspCustomizationTest : BasePlatformTestCase() {
    fun testServerFormattingIsDisabled() {
        assertSame(LspFormattingDisabled, RocLspCustomization.formattingCustomizer)
    }

    fun testSemanticTokensOnlyForRocFiles() {
        val files = PsiFileFactory.getInstance(project)
        val support = RocLspCustomization.semanticTokensCustomizer
        assertTrue(support.shouldAskServerForSemanticTokens(files.createFileFromText("test.roc", RocFileType, "")))
        assertFalse(support.shouldAskServerForSemanticTokens(files.createFileFromText("test.txt", PlainTextFileType.INSTANCE, "")))
    }

    fun testServerRenameAndDocumentHighlightsOnlyForRocFiles() {
        val files = PsiFileFactory.getInstance(project)
        val roc = files.createFileFromText("test.roc", RocFileType, "name = 1")
        val text = files.createFileFromText("test.txt", PlainTextFileType.INSTANCE, "name = 1")
        val rename = RocLspCustomization.renameCustomizer
        val highlights = RocLspCustomization.documentHighlightsCustomizer

        assertTrue(rename.shouldRunRename(roc))
        assertFalse(rename.shouldRunRename(text))
        assertTrue(highlights.shouldAskServerForDocumentHighlights(roc))
        assertFalse(highlights.shouldAskServerForDocumentHighlights(text))
    }

    fun testSemanticTokenColors() {
        val support = RocLspCustomization.semanticTokensCustomizer
        val mappings = listOf(
            Triple("function", RocColor.SEMANTIC_FUNCTION, Default.FUNCTION_DECLARATION),
            Triple("parameter", RocColor.SEMANTIC_PARAMETER, Default.PARAMETER),
            Triple("variable", RocColor.SEMANTIC_VARIABLE, Default.LOCAL_VARIABLE),
            Triple("property", RocColor.SEMANTIC_FIELD, Default.INSTANCE_FIELD),
            Triple("enumMember", RocColor.SEMANTIC_TAG, Default.CONSTANT),
            Triple("namespace", RocColor.SEMANTIC_MODULE, Default.IDENTIFIER),
            Triple("type", RocColor.SEMANTIC_TYPE, Default.CLASS_NAME),
            Triple("typeParameter", RocColor.SEMANTIC_TYPE_VARIABLE, Default.IDENTIFIER),
        )
        for (modifiers in listOf(emptyList(), listOf("declaration"))) {
            for ((kind, color, fallback) in mappings) {
                assertSame(kind, color.textAttributesKey, support.getTextAttributesKey(kind, modifiers))
                assertSame(kind, fallback, color.textAttributesKey.fallbackAttributeKey)
            }
            for (kind in listOf("keyword", "string", "number", "operator", "comment", "unknown")) {
                assertNull(kind, support.getTextAttributesKey(kind, modifiers))
            }
        }
    }

    fun testStringDocumentationBecomesMarkdown() {
        val item = CompletionItem("all").apply { setDocumentation("A `Bool` value") }
        useMarkdownDocumentation(item)
        assertEquals(MarkupContent(MarkupKind.MARKDOWN, "A `Bool` value"), item.documentation.right)
    }

    fun testAbsentAndTypedDocumentationStayUnchanged() {
        val item = CompletionItem("all")
        useMarkdownDocumentation(item)
        assertNull(item.documentation)

        item.setDocumentation(MarkupContent(MarkupKind.PLAINTEXT, "A `Bool` value"))
        val documentation = item.documentation
        useMarkdownDocumentation(item)
        assertSame(documentation, item.documentation)
    }

    fun testListAllDocumentationRendersFencedCodeWithBlankLine() {
        val markdown = """
            Run the given predicate on each item of the list, returning `Bool.True` if
            all of the items satisfy it.
            ```roc
            expect [2, 4, 6].all(|n| n % 2 == 0)

            expect ![1, 2, 3].all(|n| n % 2 == 0)
            ```
        """.trimIndent()
        val item = CompletionItem("all").apply { setDocumentation(markdown) }
        useMarkdownDocumentation(item)
        val html = runReadActionBlocking { DocMarkdownToHtmlConverter.convert(project, item.documentation.right.value) }
        val block = Regex("<pre\\b[^>]*>(.*?)</pre>", RegexOption.DOT_MATCHES_ALL).find(html)
        assertNotNull(html, block)
        val code = block!!.groupValues[1]
            .replace(Regex("<br\\s*/?>"), "\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("&#32;", " ")
            .trim()
        assertEquals(html, "expect [2, 4, 6].all(|n| n % 2 == 0)\n\nexpect ![1, 2, 3].all(|n| n % 2 == 0)", code)
    }

    fun testDiagnosticTooltipEscapesTextAndPreservesSnippetWhitespace() {
        val diagnostic = Diagnostic(Range(), "Unexpected < &\r\n\r\n  \titem\r    ^^^")
        assertEquals(
            "<html><pre>Unexpected &lt; &amp;&#10;&#10;  &#9;item&#10;    ^^^</pre></html>",
            RocLspCustomization.diagnosticsCustomizer.getTooltip(diagnostic)
        )
    }
}
