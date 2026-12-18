package org.roc.community.roc.lsp

import com.intellij.markdown.utils.doc.DocMarkdownToHtmlConverter
import com.intellij.openapi.application.runReadActionBlocking
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.eclipse.lsp4j.CompletionItem
import org.eclipse.lsp4j.Diagnostic
import org.eclipse.lsp4j.MarkupContent
import org.eclipse.lsp4j.MarkupKind
import org.eclipse.lsp4j.Range

class RocLspCustomizationTest : BasePlatformTestCase() {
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
