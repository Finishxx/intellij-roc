package org.roc.community.roc.lexer

import com.intellij.lexer.Lexer
import com.intellij.psi.tree.IElementType
import com.intellij.testFramework.LexerTestCase
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.roc.community.roc.lexerTestDataPath
import org.roc.community.roc.psi.RocTypes.CLOSE_STRING_INTERPOLATION

@RunWith(JUnit4::class)
class RocLexerTest : LexerTestCase() {
    override fun createLexer(): Lexer = RocLexerAdapter()

    // Unused (we fully override getPathToTestDataFile), kept for documentation.
    override fun getDirPath(): String = "src/test/testData/lexer"

    override fun getPathToTestDataFile(extension: String): String =
        lexerTestDataPath().resolve(getTestName(true) + extension).toString()

    override fun doFileTest(fileExt: String) {
        val text = loadTestDataFile(".$fileExt")
        doTest(text)
        checkCorrectRestart(text)
    }

    @Test
    fun testMainTokens() = doFileTest("roc")

    @Test
    fun testMinusContexts() = doFileTest("roc")

    @Test
    fun testTupleIndices() = doFileTest("roc")

    @Test
    fun testAsciiControl() = doFileTest("roc")

    @Test
    fun testNumberSpelling() = doFileTest("roc")

    @Test
    fun testMinusAndOptionalFieldRestart() {
        val text = "a-b; x-1; x=-1; x = -1; if True -10 else 1; x.?field .?field; -x; -"
        val lexer = createLexer()
        val expected = stream(createLexer(), text)
        // Leave the reused lexer inside an interpolation before restarting it.
        stream(lexer, "\"\${ x")
        assertEquals(expected, stream(lexer, text))
        // Check the saved state at every boundary, including the nonzero no-space states.
        expected.forEachIndexed { index, token ->
            assertEquals(expected.drop(index), stream(lexer, text, token.start, token.state))
        }
    }

    @Test
    fun testInterpolationBraceBeforeContainingQuote() {
        val malformed = "\"a \${ { { b: 0 } c\"\ny = 1"
        val balanced = "\"a \${ { b: \"inner }\" } } c\"\ny = 1"
        val malformedTokens = stream(createLexer(), malformed)
        val balancedTokens = stream(createLexer(), balanced)
        assertEquals(malformed.indexOf('}'), malformedTokens.single { it.type == CLOSE_STRING_INTERPOLATION }.start)
        assertEquals(balanced.lastIndexOf('}'), balancedTokens.single { it.type == CLOSE_STRING_INTERPOLATION }.start)
        checkCorrectRestart(malformed)
        checkCorrectRestart(balanced)
    }

    private data class Token(val type: IElementType, val start: Int, val end: Int, val state: Int)

    private fun stream(lexer: Lexer, text: String, start: Int = 0, state: Int = 0): List<Token> = buildList {
        lexer.start(text, start, text.length, state)
        while (true) {
            val type = lexer.tokenType ?: break
            add(Token(type, lexer.tokenStart, lexer.tokenEnd, lexer.state))
            lexer.advance()
        }
    }

    // ---- lifted from all_syntax_test.roc (line range noted; see plan case-split) ----
    @Test
    fun testImportAndComments() = doFileTest("roc")
    @Test
    fun testBinaryOperators() = doFileTest("roc")
    @Test
    fun testBooleanOperators() = doFileTest("roc")
    @Test
    fun testMatchSimple() = doFileTest("roc")
    @Test
    fun testMatchListPatterns() = doFileTest("roc")
    @Test
    fun testStringInterpolation() = doFileTest("roc")
    @Test
    fun testMultilineString() = doFileTest("roc")
    @Test
    fun testEffectfulIdents() = doFileTest("roc")
    @Test
    fun testQuestionPostfix() = doFileTest("roc")
    @Test
    fun testCrashKeyword() = doFileTest("roc")
    @Test
    fun testVarForBreakDollar() = doFileTest("roc")
    @Test
    fun testWhileLoop() = doFileTest("roc")
    @Test
    fun testDbgKeyword() = doFileTest("roc")
    @Test
    fun testIfElse() = doFileTest("roc")
    @Test
    fun testTuplesAccess() = doFileTest("roc")
    @Test
    fun testRecordUpdate() = doFileTest("roc")
    @Test
    fun testNumberLiterals() = doFileTest("roc")
    @Test
    fun testOpaqueNominal() = doFileTest("roc")
    @Test
    fun testStaticDispatchPipeline() = doFileTest("roc")
    @Test
    fun testTagUnionsOpen() = doFileTest("roc")
    @Test
    fun testWhereClause() = doFileTest("roc")
    @Test
    fun testExpectBlocks() = doFileTest("roc")


    // Original test cases
    @Test
    fun testUnaryMinus() = doFileTest("roc")
    @Test
    fun testCoverageMisc() = doFileTest("roc")
    @Test
    fun testExtraKeywords() = doFileTest("roc")
}
