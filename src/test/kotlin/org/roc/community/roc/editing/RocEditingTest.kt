package org.roc.community.roc.editing

import com.intellij.application.options.CodeStyle
import com.intellij.codeInsight.CodeInsightSettings
import com.intellij.codeInsight.highlighting.BraceMatchingUtil
import com.intellij.lang.LanguageBraceMatching
import com.intellij.openapi.actionSystem.IdeActions
import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.ex.util.LexerEditorHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.codeStyle.LanguageCodeStyleSettingsProvider
import com.intellij.psi.tree.IElementType
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.replaceService
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.lexer.RocLexerAdapter
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.RocSettingsState

class RocEditingTest : BasePlatformTestCase() {
    override fun setUp() {
        super.setUp()
        val settings = RocSettings(project)
        settings.loadState(RocSettingsState().apply { lspEnabled = false })
        project.replaceService(RocSettings::class.java, settings, testRootDisposable)
    }

    override fun tearDown() {
        try {
            super.tearDown()
        } finally {
            // A later ParsingTestCase in the same JVM would read the cached matcher and change parser error recovery.
            LanguageBraceMatching.INSTANCE.clearCache(RocLanguage)
        }
    }

    fun testEnterSplitsEmptyPairs() {
        for ((open, close) in listOf("{" to "}", "[" to "]", "(" to ")", "f(" to ")")) {
            enter("\tx = $open<caret>$close", "\tx = $open\n\t\t<caret>\n\t$close")
        }
        enter("x = [f( <caret> )]", "x = [f(\n\t<caret>\n)]")
        enter("x = {{<caret>}", "x = {{\n\t<caret>\n}")
    }

    fun testEnterSplitsPairsWithInteriorSpacesAtEndOfFile() {
        for ((open, close) in listOf("{" to "}", "[" to "]", "(" to ")", "f(" to ")")) {
            for ((left, right) in listOf(1 to 3, 5 to 0, 8 to 2)) {
                enter("x = $open${" ".repeat(left)}<caret>${" ".repeat(right)}$close", "x = $open\n\t<caret>\n$close")
            }
        }
    }

    fun testEnterInInterpolationAndString() {
        enter("x = \"\${<caret>}\"", "x = \"\${\n\t<caret>\n}\"")
        enter("x = \"\${{<caret>}}\"", "x = \"\${{\n\t<caret>\n}}\"")
        enter("x = \"{<caret>}\"", "x = \"{\n<caret>}\"")
    }

    fun testEnterIndentsAfterSuffix() {
        for (line in listOf("x =", "x! =", "X :=", "a ..=", "A ->", "A =>", "x = [", "x = (", "x = f(", "x = |a|", "else")) {
            enter("\t$line<caret>", "\t$line\n\t\t<caret>")
            enter("\t$line # comment<caret>", "\t$line # comment\n\t\t<caret>")
        }
        enter("x = { # comment<caret>", "x = { # comment\n\t<caret>")
    }

    fun testEnterIndentsAfterLambdaHeadsButNotPatternAlternatives() {
        for (comment in listOf("", " # comment")) {
            val heads = listOf("|x|", "fn = |a|", "fn = ||", "f(|x|", "list.map(|a, b|", "fn = |(Red | Green)|", "fn = |a| |b|")
            for (head in heads) {
                enter("\t$head$comment<caret>", "\t$head$comment\n\t\t<caret>")
            }
            val otherBars = listOf("match color { Red | Green |", "(Red | Green |", "[1 | 2 |", "[Some(1) | None |", "fn = |a| |")
            for (line in otherBars) {
                enter("\t$line$comment<caret>", "\t$line$comment\n\t<caret>")
            }
        }
    }

    fun testEnterDoesNotIndentAfterOtherTokens() {
        for (line in listOf("x = y", "x = y # =", "x!=", "a ==", "a <=", "a >=", "a !=", "x = |x| x", "# x =", "x = \"=") +
            listOf("==", "!=", "<=", ">=").map { "a $it b" }
        ) {
            enter("\t$line<caret>", "\t$line\n\t<caret>")
        }
        enter("x = [<caret>1, 2]", "x = [\n<caret>1, 2]")
    }

    fun testEnterWithPlatformBraceInsertion() = withEditorSettings { settings ->
        settings.INSERT_BRACE_ON_ENTER = true
        enter("\tx = {<caret>", "\tx = {\n\t\t<caret>\n\t}")
        enter("x = {<caret>\n\t1\n}", "x = {\n\t<caret>\n\t1\n}")
        settings.INSERT_BRACE_ON_ENTER = false
        settings.AUTOINSERT_PAIR_BRACKET = false
        enter("x = {<caret>", "x = {\n\t<caret>")
        enter("x = {<caret>}", "x = {\n\t<caret>\n}")
    }

    fun testEnterWithSmartIndentOff() = withEditorSettings { settings ->
        settings.SMART_INDENT_ON_ENTER = false
        for (line in listOf("x = {", "x = [", "x = (", "x =", "## text")) {
            val suffix = mapOf('{' to "}", '[' to "]", '(' to ")")[line.last()].orEmpty()
            enter("\t$line<caret>$suffix", "\t$line\n\t<caret>$suffix")
        }
        settings.INSERT_BRACE_ON_ENTER = true
        enter("x = {<caret>", "x = {\n<caret>\n}")
    }

    fun testEnterContinuesDocCommentsOnly() {
        enter("\t##<caret>", "\t##\n\t## <caret>")
        enter("\t## text<caret>", "\t## text\n\t## <caret>")
        enter("\t## one <caret>two", "\t## one \n\t## <caret>two")
        for (line in listOf("##title", "###", "# plain", "x = 1 ## comment", "x = \"## text")) {
            enter("\t$line<caret>", "\t$line\n\t<caret>")
        }
    }

    fun testTypingClosingBrackets() {
        for ((open, close) in listOf("{" to '}', "[" to ']', "(" to ')', "f(" to ')')) {
            type("\tx = $open\n\t\ty\n\t\t<caret>", "$close", "\tx = $open\n\t\ty\n\t$close<caret>")
        }
        type("x = [\n\t[1], # ]\n\t\t<caret>", "]", "x = [\n\t[1], # ]\n]<caret>")
        type("x = \"\${\n\t<caret>\"", "}", "x = \"\${\n}<caret>\"")
        type("\t<caret>", "}", "\t}<caret>")
        type("x = [\n\ty<caret>", "]", "x = [\n\ty]<caret>")
        type("x = {\n\t\\\\ <caret>", "}", "x = {\n\t\\\\ }<caret>")
    }

    fun testTypingClosingBracketSkipsStrayOpeners() {
        type("x = [\n\t(\n\t<caret>", "]", "x = [\n\t(\n]<caret>")
        type("x = [\n\t(1 { 2),\n\t<caret>", "]", "x = [\n\t(1 { 2),\n]<caret>")
        type("x = (\"[\" # [\n\t<caret>", "]", "x = (\"[\" # [\n\t]<caret>")
    }

    fun testTypingOverExistingCloserOutdentsIt() = withEditorSettings { settings ->
        settings.AUTOINSERT_PAIR_BRACKET = true
        type("x = [\n\t<caret>]", "]", "x = [\n]<caret>")
    }

    fun testTypingElseOutdentsOneLevel() {
        type("\t\t<caret>", "else", "\telse<caret>")
        type("\t<caret>where", "else", "\telse<caret>where")
        type("\tx = <caret>", "else", "\tx = else<caret>")
        type("\tx = \"\${\n\t\t<caret>}\"", "else", "\tx = \"\${\n\telse<caret>}\"")
    }

    fun testMalformedCharacterEscapeKeepsDelimiterEditing() {
        val baseSyntax = object : SyntaxHighlighterBase() {
            override fun getHighlightingLexer() = RocLexerAdapter()
            override fun getTokenHighlights(tokenType: IElementType) = pack(null)
        }
        for (useBase in listOf(true, false)) {
            fun configure(text: String) {
                myFixture.configureByText("typing.roc", text)
                if (useBase) {
                    val editor = myFixture.editor as EditorEx
                    editor.highlighter = LexerEditorHighlighter(baseSyntax, EditorColorsManager.getInstance().globalScheme)
                        .apply { setText(editor.document.text) }
                }
            }

            configure("x = |'\\u(1.0)'|<caret>")
            myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER)
            myFixture.checkResult("x = |'\\u(1.0)'|\n\t<caret>", false)

            configure("call(\n  '\\u(1.0)'\n  <caret>")
            myFixture.type(')')
            myFixture.checkResult("call(\n  '\\u(1.0)'\n)<caret>", false)
        }
    }

    fun testRocCodeStyleSettings() {
        myFixture.configureByText("typing.roc", "<caret>")
        val provider = LanguageCodeStyleSettingsProvider.forLanguage(RocLanguage)!!
        assertNotNull(provider.getIndentOptionsEditor())
        assertTrue(provider in LanguageCodeStyleSettingsProvider.getSettingsPagesProviders())
        val defaults = CodeStyle.getIndentOptions(myFixture.file)
        assertTrue(defaults.USE_TAB_CHARACTER)
        assertEquals(4, defaults.TAB_SIZE)
        assertEquals(4, defaults.INDENT_SIZE)

        CodeStyle.doWithTemporarySettings(project, CodeStyle.getSettings(project)) { custom ->
            custom.getCommonSettings(RocLanguage).indentOptions!!.apply {
                USE_TAB_CHARACTER = false
                TAB_SIZE = 8
                INDENT_SIZE = 2
            }
            enter("  x = [<caret>]", "  x = [\n    <caret>\n  ]")
            type("\tx = [\n            <caret>", "]", "\tx = [\n        ]<caret>")
            type("    <caret>", "else", "  else<caret>")
        }
    }

    fun testCallParenthesisAutoClose() = withEditorSettings { settings ->
        settings.AUTOINSERT_PAIR_BRACKET = true
        type("f<caret>", "(", "f(<caret>)")
        type("(f<caret>)", "(", "(f(<caret>))")
        settings.AUTOINSERT_PAIR_BRACKET = false
        type("f<caret>", "(", "f(<caret>")
        backspace("f(<caret>)", "f<caret>)")
    }

    fun testCallParenthesisOvertype() = withEditorSettings { settings ->
        settings.AUTOINSERT_PAIR_BRACKET = true
        type("(f(<caret>)", ")", "(f()<caret>)")
        type("f(g(<caret>))", "))", "f(g())<caret>")
        type("f(\n\t<caret>)", ")", "f(\n)<caret>")
    }

    fun testCallParenthesisBackspace() = withEditorSettings { settings ->
        settings.AUTOINSERT_PAIR_BRACKET = true
        backspace("f(<caret>)", "f<caret>")
        backspace("(f(<caret>))", "(f<caret>)")
        backspace("(f(<caret>)", "(f<caret>)")
        backspace("f(g(<caret>)", "f(g<caret>)")
    }

    fun testCallParenthesisHighlighting() {
        myFixture.configureByText("typing.roc", "f<caret>(x)")
        val editor = myFixture.editor
        val file = myFixture.file
        val context = BraceMatchingUtil.computeHighlightingAndNavigationContext(editor, file)
        assertNotNull("The call opener is a brace at the caret", context)
        val opening = editor.highlighter.createIterator(context!!.currentBraceOffset)
        assertEquals(1, opening.start)
        assertTrue(BraceMatchingUtil.matchBrace(editor.document.charsSequence, file.fileType, opening, true))
        assertEquals(3, opening.start)
    }

    fun testQuoteAutoCloseInCode() = withQuotePairing { settings ->
        for (quote in listOf('"', '\'')) {
            for (prefix in listOf("x = ", "x")) {
                type("$prefix<caret>", "$quote", "$prefix$quote<caret>$quote")
            }
            for (next in listOf("name", "1", "_name")) {
                type("x = <caret>$next", "$quote", "x = $quote<caret>$next")
            }
        }
        settings.AUTOINSERT_PAIR_QUOTE = false
        type("x = <caret>", "\"", "x = \"<caret>")
        type("x = <caret>", "'", "x = '<caret>")
        backspace("x = \"<caret>\"", "x = <caret>\"")
        backspace("x = '<caret>'", "x = <caret>'")
    }

    fun testQuoteOvertypeUsesLiteralDelimiters() = withQuotePairing {
        type("x = \"a<caret>\"", "\"", "x = \"a\"<caret>")
        type("x = 'a<caret>'", "'", "x = 'a'<caret>")
        type("x = '\\n<caret>'", "'", "x = '\\n'<caret>")
        type("x = \"a<caret>bc\"", "\"", "x = \"a\"<caret>bc\"")
        type("x = \"a<caret>bc\"", "'", "x = \"a'<caret>bc\"")
        type("x = \"\\<caret>\"", "\"", "x = \"\\\"<caret>\"")
    }

    fun testQuotesInInterpolationCode() = withQuotePairing {
        type("x = \"\${ f(<caret> }\"", "\"", "x = \"\${ f(\"<caret>\" }\"")
        type("x = \"\${ f(\"<caret> }\"", "\"", "x = \"\${ f(\"\"<caret> }\"")
        type("x = \\\\ \${f(<caret>)}", "\"", "x = \\\\ \${f(\"<caret>\")}")
    }

    fun testQuotesInCommentsAndMultilineText() = withQuotePairing {
        for (prefix in listOf("# text ", "## text ", "x = \\\\ text ")) {
            for (quote in listOf('"', '\'')) {
                type("$prefix<caret>", "$quote", "$prefix$quote<caret>")
                type("$prefix<caret>$quote", "$quote", "$prefix$quote<caret>$quote")
            }
        }
    }

    fun testQuotesInUnfinishedLiterals() = withQuotePairing {
        type("x = '<caret>", "'", "x = ''<caret>")
        type("x = '<caret>'", "'", "x = ''<caret>")
        type("x = \"text<caret>\ny = 1", "\"", "x = \"text\"<caret>\ny = 1")
        type("x = \"text\ny = <caret>", "\"", "x = \"text\ny = \"<caret>\"")
    }

    fun testQuoteBackspaceChecksOriginalPair() = withQuotePairing {
        backspace("\"<caret>\"", "<caret>")
        backspace("'<caret>'", "<caret>")
        backspace("\"<caret>\"\"", "<caret>\"\"")
        backspace("'<caret>'a'", "<caret>'a'")
        backspace("x = \"\\\"<caret>\"", "x = \"\\<caret>\"")
        backspace("x = \"\\<caret>\"", "x = \"<caret>\"")
    }

    fun testDoubleQuoteInsideCharacterLiteral() = withQuotePairing {
        myFixture.configureByText("typing.roc", "x = 'a<caret>'")
        myFixture.type('"')
        assertEquals("x = 'a\"'", myFixture.editor.document.text)
        myFixture.checkResult("x = 'a\"<caret>'", false)
    }

    fun testDoubleQuoteInsideUnfinishedCharacterLiteral() = withQuotePairing {
        type("x = '<caret>", "\"", "x = '\"<caret>")
    }

    fun testDoubleQuoteInsideEmptyCharacterLiteral() = withQuotePairing {
        type("x = <caret>", "'\"", "x = '\"<caret>'")
    }

    fun testApostropheInsideStringBody() = withQuotePairing {
        type("x = \"text <caret> \"", "'", "x = \"text '<caret> \"")
    }

    fun testVirtualSpaceAfterUnfinishedOpeningQuote() = withQuotePairing {
        typeQuoteInVirtualSpace("x = '", '"', "x = '  \"<caret>")
    }

    fun testDoubleQuoteInVirtualSpaceAfterUnfinishedString() = withQuotePairing {
        typeQuoteInVirtualSpace("x = \"ab", '"', "x = \"ab  \"<caret>")
    }

    fun testApostropheInVirtualSpaceAfterUnfinishedString() = withQuotePairing {
        typeQuoteInVirtualSpace("x = \"ab", '\'', "x = \"ab  '<caret>")
    }

    fun testQuoteInVirtualSpaceInCode() = withQuotePairing {
        typeQuoteInVirtualSpace("x =", '"', "x =  \"<caret>\"")
    }

    fun testDoubleQuoteInOverwriteModeInsideCharacterLiterals() = withQuotePairing {
        for ((before, after) in listOf(
            "x = 'a<caret>'" to "x = 'a\"<caret>",
            "x = '<caret>'" to "x = '\"<caret>",
        )) {
            myFixture.configureByText("typing.roc", before)
            val editor = myFixture.editor as EditorEx
            val insertMode = editor.isInsertMode
            try {
                editor.isInsertMode = false
                myFixture.type('"')
                myFixture.checkResult(after, false)
            } finally {
                editor.isInsertMode = insertMode
            }
        }
    }

    fun testDoubleQuoteAtCaretsInCharacterLiteralAndCode() = withQuotePairing {
        type("x = 'a<caret>'\ny = <caret>", "\"", "x = 'a\"<caret>'\ny = \"<caret>\"")
        type("x = <caret>\ny = 'a<caret>'", "\"", "x = \"<caret>\"\ny = 'a\"<caret>'")
    }

    fun testDoubleQuoteReplacesBlockSelectionInCharacterLiteralAndCode() = withQuotePairing { settings ->
        myFixture.configureByText("typing.roc", "x = 'a?'\ny =   ?")
        val editor = myFixture.editor as EditorEx
        val columnMode = editor.isColumnMode
        val surround = settings.SURROUND_SELECTION_ON_QUOTE_TYPED
        try {
            editor.isColumnMode = true
            settings.SURROUND_SELECTION_ON_QUOTE_TYPED = false
            editor.selectionModel.setBlockSelection(LogicalPosition(0, 6), LogicalPosition(1, 7))
            assertEquals(2, editor.caretModel.allCarets.count { it.hasSelection() })
            myFixture.type('"')
            myFixture.checkResult("x = 'a\"<caret>'\ny =   \"<caret>\"", false)
        } finally {
            settings.SURROUND_SELECTION_ON_QUOTE_TYPED = surround
            editor.isColumnMode = columnMode
        }
    }

    fun testDeleteToWordStartKeepsQuotesOutsideOriginalPair() = withQuotePairing {
        deleteToWordStart("\"<caret>\"\"", "<caret>\"\"")
    }

    fun testDeleteToWordStartRemovesOriginalEmptyPairs() = withQuotePairing { settings ->
        deleteToWordStart("\"<caret>\"", "<caret>")
        deleteToWordStart("'<caret>'", "<caret>")
        settings.AUTOINSERT_PAIR_QUOTE = false
        deleteToWordStart("\"<caret>\"", "<caret>\"")
        deleteToWordStart("'<caret>'", "<caret>'")
    }

    fun testDeleteToWordStartKeepsFollowingCharacterLiteral() = withQuotePairing {
        deleteToWordStart("'<caret>'a'", "<caret>'a'")
    }

    fun testHungryBackspaceChecksOriginalPair() = withQuotePairing {
        for ((before, after) in listOf(
            "\"<caret>\"\"" to "<caret>\"\"",
            "\"<caret>\"" to "<caret>",
            "'<caret>'" to "<caret>",
            "'<caret>'a'" to "<caret>'a'",
        )) {
            myFixture.configureByText("typing.roc", before)
            myFixture.performEditorAction("EditorHungryBackSpace")
            myFixture.checkResult(after, false)
        }
    }

    private fun typeQuoteInVirtualSpace(before: String, quote: Char, after: String) {
        myFixture.configureByText("typing.roc", before)
        val editor = myFixture.editor
        val virtualSpace = editor.settings.isVirtualSpace
        try {
            editor.settings.isVirtualSpace = true
            editor.caretModel.moveToLogicalPosition(LogicalPosition(0, before.length + 2))
            assertEquals(before.length, editor.caretModel.offset)
            assertEquals(before.length + 2, editor.caretModel.logicalPosition.column)
            myFixture.type(quote)
            assertEquals(after.replace("<caret>", ""), editor.document.text)
            myFixture.checkResult(after, false)
        } finally {
            editor.settings.isVirtualSpace = virtualSpace
        }
    }

    private fun deleteToWordStart(before: String, after: String) {
        myFixture.configureByText("typing.roc", before)
        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_DELETE_TO_WORD_START)
        assertEquals(after.replace("<caret>", ""), myFixture.editor.document.text)
        myFixture.checkResult(after, false)
    }

    private fun backspace(before: String, after: String) {
        myFixture.configureByText("typing.roc", before)
        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_BACKSPACE)
        myFixture.checkResult(after, false)
    }

    private fun withQuotePairing(test: (CodeInsightSettings) -> Unit) {
        val settings = CodeInsightSettings.getInstance()
        val pair = settings.AUTOINSERT_PAIR_QUOTE
        try {
            settings.AUTOINSERT_PAIR_QUOTE = true
            test(settings)
        } finally {
            settings.AUTOINSERT_PAIR_QUOTE = pair
        }
    }

    private fun enter(before: String, after: String) {
        myFixture.configureByText("typing.roc", before)
        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_ENTER)
        assertEquals(after.replace("<caret>", ""), myFixture.editor.document.text)
        myFixture.checkResult(after, false)
    }

    private fun type(before: String, keys: String, after: String) {
        myFixture.configureByText("typing.roc", before)
        myFixture.type(keys)
        myFixture.checkResult(after, false)
    }

    private fun withEditorSettings(test: (CodeInsightSettings) -> Unit) {
        val settings = CodeInsightSettings.getInstance()
        val smart = settings.SMART_INDENT_ON_ENTER
        val enterBrace = settings.INSERT_BRACE_ON_ENTER
        val pair = settings.AUTOINSERT_PAIR_BRACKET
        try {
            test(settings)
        } finally {
            settings.SMART_INDENT_ON_ENTER = smart
            settings.INSERT_BRACE_ON_ENTER = enterBrace
            settings.AUTOINSERT_PAIR_BRACKET = pair
        }
    }
}
