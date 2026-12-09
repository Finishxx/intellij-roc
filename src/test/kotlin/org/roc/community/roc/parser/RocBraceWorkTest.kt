package org.roc.community.roc.parser

import com.intellij.lang.ASTNode
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiBuilderFactory
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import com.intellij.testFramework.ParsingTestCase
import java.util.concurrent.CountDownLatch
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import org.roc.community.roc.lexer.RocLexerAdapter
import org.roc.community.roc.parserTestDataPath
import org.roc.community.roc.psi.RocTypes.*

class RocBraceWorkTest : ParsingTestCase("", "roc", RocParserDefinition()) {
    override fun getTestDataPath() = parserTestDataPath().toString()

    private fun builder(source: String) =
        PsiBuilderFactory.getInstance().createBuilder(RocParserDefinition(), RocLexerAdapter(), source)

    private fun parse(source: String, hook: ((PsiBuilder) -> Unit)? = null): ASTNode =
        RocParserEntry(hook).parse(RocParserDefinition.FILE, builder(source))

    private fun ASTNode.count(type: IElementType): Int =
        (if (elementType == type) 1 else 0) + getChildren(null).sumOf { it.count(type) }

    private fun measured(source: String, bodies: Int, scans: Int, clean: Boolean = true): ASTNode {
        val lexer = RocLexerAdapter().apply { start(source) }
        var tokens = 0
        while (lexer.tokenType != null) {
            tokens++
            lexer.advance()
        }
        lateinit var work: RocParserUtil.Work
        val tree = parse(source) { work = RocParserUtil.work(it)!! }
        assertEquals(source, tokens + 1, work.indexReads)
        assertTrue(source, work.scanSteps <= tokens)
        assertTrue(source, work.predicates in bodies..(4 * tokens))
        assertEquals(source, bodies, work.bodies)
        assertEquals(source, scans, work.scans.sum())
        assertTrue(source, work.scans.all { it <= 1 })
        assertEquals(source, clean, tree.count(TokenType.ERROR_ELEMENT) == 0)
        return tree
    }

    fun testLinearWork() {
        val declarations = parse("x = { [a] as xs = p\n\"key\" = p\nxs }")
        assertEquals(3, declarations.count(VALUE_DECL))
        assertEquals(1, declarations.count(AS_PATTERN))
        for (depth in listOf(2, 6, 12, 24)) {
            val lists = "[".repeat(depth) + "\"value \${ { k: 1 } }\"" + "]".repeat(depth)
            assertEquals(1, measured("x = { $lists }", 2, 1).count(RECORD_EXPR))
            assertEquals(1, measured("Pair($lists) = point", 1, 1).count(RECORD_EXPR))

            val colon = "{ f: ".repeat(depth) + "{ k }" + ", z: 1 }".repeat(depth)
            assertEquals(depth + 1, measured("x = $colon", depth + 1, depth).count(RECORD_EXPR))
            val equals = "{ f = ".repeat(depth) + "0" + ", z = 1 }".repeat(depth)
            assertEquals(depth, measured("x = $equals", depth, depth, clean = false).count(RECORD_EXPR))
            measured("x = { f: [ $colon", depth + 2, depth + 1, clean = false)
        }
    }

    fun testMalformedRecordExtensions() {
        for (depth in listOf(2, 6, 12, 24)) {
            for ((prefix, operand, scans) in listOf(Triple("{ ..", "r", 0), Triple("{ .. dbg ", "{ k: 1 }", 1))) {
                val extensions = prefix.repeat(depth) + operand + " }".repeat(depth)
                val tree = measured("x = { $extensions }\nlater = 2", depth + 1 + scans, scans, clean = false)
                assertEquals(depth, tree.count(RECORD_EXPR_EXT))
                assertEquals(depth, tree.count(TokenType.ERROR_ELEMENT))
                assertEquals(2, tree.count(VALUE_DECL))
            }
        }
    }

    private fun malformedQuotedDeclaration(expr: String) = "{ \"\${ $expr junk }\" = p }"

    fun testMalformedQuotedDeclarations() {
        for (depth in listOf(2, 6, 12, 24)) {
            val nested = (1..depth).fold("{ k: 1 }") { expr, _ -> malformedQuotedDeclaration(expr) }
            val tree = measured("x = $nested\nlater = 2", depth + 1, 1, clean = false)
            assertEquals(depth + 2, tree.count(VALUE_DECL))
            assertEquals(depth, tree.count(STRING_INTERPOLATION))
            assertEquals(depth, tree.count(TokenType.ERROR_ELEMENT))
        }
    }

    fun testRootTagArguments() {
        lateinit var work: RocParserUtil.Work
        val tree = parse("Pair(x, y) = p\nlater = { k: 1 }") { work = RocParserUtil.work(it)!! }
        assertEquals(0, tree.count(TokenType.ERROR_ELEMENT))
        assertEquals(1, tree.count(TAG_PATTERN_ARGS))
        assertEquals(1, work.tagArguments)
    }

    fun testRetryAndEditedFragment() {
        var queries = 0
        lateinit var work: RocParserUtil.Work
        val block = parse("v = { f : T\nf = 1 }") {
            queries++
            work = RocParserUtil.work(it)!!
        }
        assertEquals(1, block.count(BLOCK_EXPR))
        assertEquals(2, queries)
        assertEquals(1, work.scans.sum())
        assertEquals(1, measured("v = { f : T }", 1, 1).count(RECORD_EXPR))
    }

    private fun CountDownLatch.awaitStep() = assertTrue("Timed out waiting for parser", await(10, TimeUnit.SECONDS))

    private fun withWorker(
        parse: () -> ASTNode,
        release: () -> Unit = {},
        check: (FutureTask<ASTNode>) -> Unit,
    ) {
        val task = FutureTask(parse)
        val thread = Thread(task, "overlapping Roc parse").apply { isDaemon = true }
        thread.start()
        try {
            check(task)
        } finally {
            release()
            task.cancel(true)
            thread.join(10_000)
            assertFalse("Overlapping parse worker did not stop", thread.isAlive)
        }
    }

    fun testOverlappingParse() {
        val record = parse("v = { f : T }") { a ->
            val start = a.rawTokenIndex()
            withWorker(parse = {
                parse("v = { f : T\nf = 1 }") { b -> assertEquals(start, b.rawTokenIndex()) }
            }) { task ->
                assertEquals(1, task.get(10, TimeUnit.SECONDS).count(BLOCK_EXPR))
            }
        }
        assertEquals(1, record.count(RECORD_EXPR))
    }

    fun testOverlappingActiveStates() {
        val start = CountDownLatch(1)
        val paused = CountDownLatch(1)
        val resume = CountDownLatch(1)
        withWorker(parse = {
            start.awaitStep()
            parse("v = { f : T\nf = 1 }") {
                paused.countDown()
                resume.awaitStep()
            }
        }, release = {
            start.countDown()
            resume.countDown()
        }) { task ->
            val record = parse("v = { f : T }") { a ->
                val outer = RocParserUtil.work(a)!!
                start.countDown()
                paused.awaitStep()
                assertSame(outer, RocParserUtil.work(a))
            }
            assertEquals(1, record.count(RECORD_EXPR))
            resume.countDown()
            assertEquals(1, task.get(10, TimeUnit.SECONDS).count(BLOCK_EXPR))
        }
    }

    fun testNestedCancellation() {
        val inner = builder("v = { f : T\nf = 1 }")
        val cancellation = ProcessCanceledException()
        val record = parse("v = { f : T }") { outer ->
            val outerWork = RocParserUtil.work(outer)!!
            RocParserUtil.withState(inner, null) {
                val prior = RocParserUtil.work(inner)!!
                assertSame(cancellation, org.junit.Assert.assertThrows(ProcessCanceledException::class.java) {
                    RocParserEntry {
                        assertNotSame(prior, RocParserUtil.work(it))
                        assertSame(outerWork, RocParserUtil.work(outer))
                        throw cancellation
                    }.parseLight(RocParserDefinition.FILE, inner)
                })
                assertSame(prior, RocParserUtil.work(inner))
            }
            assertSame(outerWork, RocParserUtil.work(outer))
        }
        assertEquals(1, record.count(RECORD_EXPR))
    }
}
