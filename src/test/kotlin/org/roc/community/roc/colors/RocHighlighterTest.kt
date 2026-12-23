package org.roc.community.roc.colors

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.ex.util.LexerEditorHighlighter
import com.intellij.psi.tree.IElementType
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.roc.community.roc.colors.RocColor.*
import org.roc.community.roc.lexer.RocHighlightTokens

class RocHighlighterTest : BasePlatformTestCase() {
    private val syntax = RocHighlighter()

    fun testDocumentationComments() {
        colors("##title" to DOC_COMMENT, "\r\n\t" to null, "## spaced" to DOC_COMMENT, "\n" to null,
            "###" to COMMENT, "\n" to null, "x" to VARIABLE, " " to null, "# after code" to COMMENT,
            "\n" to null, "x" to VARIABLE, " " to null, "## inline" to COMMENT, "\n" to null,
            "\"" to STRING, "##" to STRING, "\"" to STRING, "\n" to null, "##" to DOC_COMMENT)
    }

    fun testRocDocumentationFenceColors() {
        colors("##  ```` roc \t" to DOC_COMMENT, "\r\n\t" to null, "##" to DOC_COMMENT, " " to null,
            "expect" to KEYWORD, " " to null, "1" to NUMBER, "\r\n" to null, "##" to DOC_COMMENT,
            "\r\n" to null, "## ```" to DOC_COMMENT, "\n" to null, "## expect 2" to DOC_COMMENT)
    }

    fun testExampleBracesStayCommentTokens() {
        val text = "## ```roc\n## x = {\n## ```"
        val lexer = syntax.highlightingLexer
        lexer.start(text)
        val brace = text.indexOf('{')
        while (lexer.tokenType != null && lexer.tokenEnd <= brace) lexer.advance()
        val type = checkNotNull(lexer.tokenType)
        assertEquals(brace, lexer.tokenStart)
        assertTrue(RocHighlightTokens.isComment(type))
        assertEquals(listOf(BRACES.textAttributesKey), syntax.getTokenHighlights(type).toList())
    }

    fun testOtherFencesStayComments() {
        for (fence in listOf("```Roc", "```ROC", "~~~roc", "``roc", "```roc more")) {
            colors("## $fence" to DOC_COMMENT, "\n" to null, "## expect 1" to DOC_COMMENT,
                "\n" to null, "## ```" to DOC_COMMENT)
        }
        colors("# ```roc" to COMMENT, "\n" to null, "# expect 1" to COMMENT, "\n" to null, "# ```" to COMMENT)
        colors("## ```roc" to DOC_COMMENT, "\n\n" to null, "## expect 1" to DOC_COMMENT)
    }

    fun testPlainFenceDoesNotOpenNestedRocFence() {
        colors("## ```" to DOC_COMMENT, "\n" to null, "## ```roc" to DOC_COMMENT,
            "\n" to null, "## x = 1" to DOC_COMMENT, "\n" to null, "## ```" to DOC_COMMENT)
    }

    fun testOnlySeparateRocFenceGetsRocColors() {
        colors("## ````text" to DOC_COMMENT, "\n" to null, "## ```roc" to DOC_COMMENT,
            "\n" to null, "## expect 1" to DOC_COMMENT, "\n" to null, "## ```" to DOC_COMMENT,
            "\n" to null, "## ```roc" to DOC_COMMENT, "\n" to null, "##" to DOC_COMMENT,
            " " to null, "expect" to KEYWORD, " " to null, "2" to NUMBER,
            "\n" to null, "## ```" to DOC_COMMENT)
    }

    fun testEscapesAndInterpolation() {
        colors("\"" to STRING, "a" to STRING, "\\n" to VALID_ESCAPE, "\${" to STRING_INTERPOLATION,
            "x" to VARIABLE, "}" to STRING_INTERPOLATION, "b" to STRING, "\"" to STRING)
        colors("\"" to STRING, "\${" to STRING_INTERPOLATION, "\"" to STRING, "\${" to STRING_INTERPOLATION,
            "x" to VARIABLE, "}" to STRING_INTERPOLATION, "\"" to STRING, "}" to STRING_INTERPOLATION, "\"" to STRING)
        colors("\"" to STRING, "\\$" to VALID_ESCAPE, "{x}" to STRING, "\"" to STRING)
        for ((body, key) in listOf("\\u(41" to INVALID_ESCAPE, "\\u(41)" to VALID_ESCAPE,
            "\\u()" to INVALID_ESCAPE, "\\u(D800)" to INVALID_ESCAPE, "\\u(110000)" to INVALID_ESCAPE,
            "\\u(G)" to INVALID_ESCAPE, "\\u(00000000041)" to VALID_ESCAPE, "\\q" to INVALID_ESCAPE)) {
            colors("\"" to STRING, body to key, "\"" to STRING)
        }
    }

    fun testMultilineAndCrLf() {
        colors("\"\"\"" to STRING, " a\"" to STRING, "\\r" to VALID_ESCAPE, " " to STRING,
            "\\u()" to INVALID_ESCAPE, "\r\n" to null, "\\\\" to STRING, " line" to STRING,
            "\\t" to VALID_ESCAPE, "\r\n" to null, "##" to DOC_COMMENT)
        colors("\"" to STRING, "\\u(41" to INVALID_ESCAPE, "\r" to STRING, "\n" to null)
    }

    fun testCharacterEscapesAndUnfinishedQuotes() {
        colors("'" to CHAR, "\\'" to VALID_ESCAPE, "'" to CHAR)
        colors("'" to null, "\\'" to VALID_ESCAPE)
        colors("'" to CHAR, "\\q" to INVALID_ESCAPE, "'" to CHAR)
        colors("'" to null, "\\u()" to INVALID_ESCAPE, "'" to null)
        colors("'" to null, "\\u(#)" to INVALID_ESCAPE, "'" to null)
        for (count in 1..3) colors(*Array<Pair<String, RocColor?>>(count) { "'" to null })
    }

    fun testMalformedCharacterEscapeRecovery() {
        colors("c" to VARIABLE, " " to null, "=" to OPERATORS, " " to null, "'" to null,
            "\\u(#)" to INVALID_ESCAPE, "'" to null, " " to null, "+" to OPERATORS, " " to null, "1" to NUMBER)
        colors("'" to null, "\\\\" to VALID_ESCAPE)
        colors("'" to null, "\\u(1.0)" to INVALID_ESCAPE, "'" to null)
        colors("'" to null, "\\u(#" to INVALID_ESCAPE, "'" to null, "+" to OPERATORS, "1" to NUMBER)
        colors("'" to null, "\\u(#" to INVALID_ESCAPE, "\n" to null, "1" to NUMBER)
    }

    fun testMalformedCharacterRecoveryKeepsFollowingLiteral() {
        colors("[" to BRACKETS, "'" to null, "\\u()" to INVALID_ESCAPE, "'" to null, "," to COMMA,
            "'" to CHAR, "\\\\" to VALID_ESCAPE, "'" to CHAR, "," to COMMA, " " to null, "1" to NUMBER, "]" to BRACKETS)
    }

    fun testMalformedCharacterRecoveryKeepsInterpolationStack() {
        val parts = arrayOf("\"" to STRING, "\${" to STRING_INTERPOLATION, "{" to BRACES, "'" to null,
            "\\u(})" to INVALID_ESCAPE, "'" to null, "}" to BRACES, "}" to STRING_INTERPOLATION, "\"" to STRING)
        colors(*parts)

        val lexer = syntax.highlightingLexer
        lexer.start(parts.joinToString("") { it.first })
        while (lexer.tokenType != null) {
            val position = lexer.currentPosition
            val token = Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd)
            if (lexer.tokenStart != 0) assertTrue(lexer.state != 0)
            lexer.advance()
            val next = Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd)
            lexer.restore(position)
            assertEquals(token, Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd))
            lexer.advance()
            assertEquals(next, Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd))
        }
    }

    fun testMalformedUnicodeEscapeHasNoNestedEscape() {
        for (open in listOf("\"", "\"\"\"", "\\\\")) {
            val close = if (open == "\"") arrayOf("\"" to STRING) else emptyArray()
            colors(open to STRING, "\\u(41\\n)" to INVALID_ESCAPE, *close)
        }
    }

    fun testUnknownEscapeIncludesWholeSupplementaryCodePoint() {
        colors("\"" to STRING, "\\😀" to INVALID_ESCAPE, "\"" to STRING)
        colors("\"\"\"" to STRING, "\\😀" to INVALID_ESCAPE)
        colors("'" to CHAR, "\\😀" to INVALID_ESCAPE, "'" to CHAR)
    }

    fun testColorSettingsAndPreview() {
        val page = RocColorsPage()
        val lexical = setOf(DOC_COMMENT, VALID_ESCAPE, INVALID_ESCAPE).map { it.textAttributesKey }.toSet()
        val semantic = RocColor.entries.filter { it.name.startsWith("SEMANTIC_") }.map { it.textAttributesKey }.toSet()
        assertTrue(page.attributeDescriptors.mapNotNull { it?.key }.containsAll(lexical + semantic))
        val tags = page.additionalHighlightingTagToDescriptorMap
        assertEquals(semantic, tags.values.toSet())
        var preview = page.demoText
        for (tag in tags.keys) {
            val marked = Regex("<$tag>[^<]+</$tag>").find(preview)
            assertNotNull(tag, marked)
            preview = preview.replace(marked!!.value, marked.value.substringAfter('>').substringBefore('<'))
        }
        val lexer = page.highlighter.highlightingLexer
        lexer.start(preview)
        val seen = mutableSetOf<TextAttributesKey>()
        while (lexer.tokenType != null) {
            seen += page.highlighter.getTokenHighlights(lexer.tokenType!!)
            lexer.advance()
        }
        assertTrue(seen.containsAll(lexical))
    }

    fun testRestartStatesKeepInterpolationContext() {
        val text = "x = \"a\${ { y: \"\${ z }\" } }\\u(41)\"\n\t## title"
        val lexer = syntax.highlightingLexer
        lexer.start(text)
        while (lexer.tokenType != null) {
            val position = lexer.currentPosition
            val token = Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd)
            if (lexer.tokenStart in text.indexOf('{')..text.lastIndexOf('"')) assertTrue(lexer.state != 0)
            lexer.advance()
            val next = Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd)
            lexer.restore(position)
            assertEquals(token, Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd))
            lexer.advance()
            assertEquals(next, Triple(lexer.tokenType, lexer.tokenStart, lexer.tokenEnd))
        }
    }

    fun testStateZeroRestartsMatchContinuousLexing() {
        data class Token(val start: Int, val end: Int, val type: IElementType, val state: Int)

        fun scan(text: String, start: Int): List<Token> = buildList {
            val lexer = syntax.highlightingLexer
            lexer.start(text, start, text.length, 0)
            while (true) {
                val type = lexer.tokenType ?: break
                add(Token(lexer.tokenStart, lexer.tokenEnd, type, lexer.state))
                lexer.advance()
            }
        }

        val page = RocColorsPage()
        val preview = page.additionalHighlightingTagToDescriptorMap.keys.fold(page.demoText) { text, tag ->
            Regex("<$tag>([^<]+)</$tag>").replace(text) { it.groupValues[1] }
        }
        val samples = listOf(
            // Documentation comments
            "##title\r\n\t## spaced\n###\nx # after code\nx ## inline\n\"##\"\n##",
            "## ```roc\n## expect 1\n## ```\n## 2",
            // Escapes and interpolation
            "\"a\\n\${x}b\"",
            "\"\${\"\${x}\"}\"",
            "\"\\\${x}\"",
            "\"\\u(41\"",
            "\"\\u(41)\"",
            "\"\\u()\"",
            "\"\\u(D800)\"",
            "\"\\u(110000)\"",
            "\"\\u(G)\"",
            "\"\\u(00000000041)\"",
            "\"\\q\"",
            // Multiline strings and CRLF
            "\"\"\" a\"\\r \\u()\r\n\\\\ line\\t\r\n##",
            "\"\\u(41\r\n",
            // Character escapes and unfinished quotes
            "'\\''",
            "'\\'",
            "'\\q'",
            "'\\u()'",
            "'\\u(#)'",
            "'",
            "''",
            "'''",
            // Escape recovery and interpolation context
            "c = '\\u(#)' + 1",
            "x = '\\u(\"\${)' + 1",
            "'\\\\",
            "'\\u(1.0)'",
            "'\\u(#'+1",
            "'\\u(#\n1",
            "['\\u()','\\\\', 1]",
            "\"\${{'\\u(})'}}\"",
            "\"\${'\\u(#)' + 1}\"",
            "\"\\u(41\\n)\"",
            "\"\"\"\\u(41\\n)",
            "\\\\\\u(41\\n)",
            "\"\\😀\"",
            "\"\"\"\\😀",
            "'\\😀'",
            preview,
            // Saved positions and incremental edits
            "x = \"a\${ { y: \"\${ z }\" } }\\u(41)\"\n\t## title",
            "x = \"a\${ { y: \"\${ z }\" } }\\u(41\"\n## title\nlast = 1",
            "x = \"a\${ { y: \"\${ z }\" } }\\u(41)\"\n## title\nlast = 1",
            "x = \"a\${ { y: \"\${ other }\" } }\\u(41\"\n## title\nlast = 1",
            "x = \"a\${ { y: \"\${ other }\" } }\\u(41\"\nx ## title\nlast = 1",
            "c = '\\u(4)' + 1",
            "['\\u(0)','\\\\', 1]",
        )

        for (sample in samples) {
            val full = scan(sample, 0)
            for ((index, token) in full.withIndex()) {
                if (token.state == 0) {
                    assertEquals(
                        "Restart at offset ${token.start} in sample <$sample>",
                        full.subList(index, full.size),
                        scan(sample, token.start),
                    )
                }
            }
        }
    }

    fun testIncrementalMatchesFreshAfterEdits() {
        val initial = "x = \"a\${ { y: \"\${ z }\" } }\\u(41\"\n## title\nlast = 1"
        val factory = EditorFactory.getInstance()
        val document = factory.createDocument(initial)
        val editor = factory.createEditor(document) as EditorEx
        try {
            val live = fresh(initial)
            editor.highlighter = live
            fun checkEdit(offset: Int, removed: Int, inserted: String) {
                WriteCommandAction.runWriteCommandAction(project) {
                    document.replaceString(offset, offset + removed, inserted)
                }
                assertEquals(segments(fresh(document.text)), segments(live))
            }
            val end = initial.indexOf("41") + 2
            checkEdit(end, 0, ")")
            checkEdit(end, 1, "")
            checkEdit(initial.indexOf('z'), 1, "other")
            checkEdit(document.text.indexOf("##"), 0, "x ")
        } finally {
            factory.releaseEditor(editor)
        }
    }

    fun testIncrementalMatchesFreshAfterCharacterRecoveryEdits() {
        for ((initial, before, after) in listOf(
            Triple("c = '\\u(#)' + 1", "#", "4"),
            Triple("['\\u()','\\\\', 1]", ")", "0)")
        )) {
            val factory = EditorFactory.getInstance()
            val document = factory.createDocument(initial)
            val editor = factory.createEditor(document) as EditorEx
            try {
                val live = fresh(initial)
                editor.highlighter = live
                val offset = initial.indexOf(before)
                for ((removed, inserted) in listOf(before to after, after to before)) {
                    WriteCommandAction.runWriteCommandAction(project) {
                        document.replaceString(offset, offset + removed.length, inserted)
                    }
                    assertEquals(document.text, segments(fresh(document.text)), segments(live))
                }
            } finally {
                factory.releaseEditor(editor)
            }
        }
    }

    fun testFenceEditsUpdateColors() {
        val initial = "## ```Roc\n## expect 1\n## ```\n## expect 2"
        val factory = EditorFactory.getInstance()
        val document = factory.createDocument(initial)
        val editor = factory.createEditor(document) as EditorEx
        try {
            val live = fresh(initial)
            editor.highlighter = live
            for ((before, after) in listOf("Roc" to "roc", "1" to "10", "## ```\n" to "##\n", "roc" to "Roc")) {
                val offset = document.text.indexOf(before)
                WriteCommandAction.runWriteCommandAction(project) {
                    document.replaceString(offset, offset + before.length, after)
                }
                assertEquals(document.text, segments(fresh(document.text)), segments(live))
            }
        } finally {
            factory.releaseEditor(editor)
        }
    }

    private fun fresh(text: String) = LexerEditorHighlighter(syntax, EditorColorsManager.getInstance().globalScheme)
        .apply { setText(text) }

    private fun segments(highlighter: LexerEditorHighlighter) = buildList {
        val it = highlighter.createIterator(0)
        while (!it.atEnd()) {
            add(Triple(it.start, it.end, it.tokenType))
            it.advance()
        }
    }

    private fun colors(vararg parts: Pair<String, RocColor?>) {
        val lexer = syntax.highlightingLexer
        lexer.start(parts.joinToString("") { it.first })
        var offset = 0
        for ((text, color) in parts) {
            val expected = listOfNotNull(color?.textAttributesKey)
            assertEquals("$text starts at $offset", offset, lexer.tokenStart)
            offset += text.length
            assertEquals(text, offset, lexer.tokenEnd)
            assertEquals(text, expected, syntax.getTokenHighlights(lexer.tokenType!!).toList())
            lexer.advance()
        }
        assertNull(lexer.tokenType)
    }
}
