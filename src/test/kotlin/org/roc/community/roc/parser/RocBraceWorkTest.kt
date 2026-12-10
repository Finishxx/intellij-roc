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

    private fun measured(
        source: String, bodies: Int, scans: Int, clean: Boolean = true, minLookaheadSteps: Int = 0,
        minPipeSuffixSteps: Int = 0, checkWork: (RocParserUtil.Work) -> Unit = {},
    ): ASTNode {
        val lexer = RocLexerAdapter().apply { start(source) }
        var tokens = 0
        var comments = 0
        while (lexer.tokenType != null) {
            if (lexer.tokenType == COMMENT) comments++
            tokens++
            lexer.advance()
        }
        lateinit var work: RocParserUtil.Work
        var commentSkips = 0
        val builder = builder(source)
        builder.setWhitespaceSkippedCallback { type, _, _ -> if (type == COMMENT) commentSkips++ }
        val tree = RocParserEntry { work = RocParserUtil.work(it)!! }.parse(RocParserDefinition.FILE, builder)
        val counts = "tokens=$tokens, lookahead=${work.lookaheadSteps}, comment skips=$commentSkips"
        assertEquals(source, tokens + 1, work.indexReads)
        assertEquals("Brace body entries in $source", bodies, work.bodies)
        assertTrue(source, work.scanSteps <= tokens)
        assertTrue(counts, work.lookaheadSteps in minLookaheadSteps..(2 * tokens))
        // Statement parsing can revisit comments. Brace depth must not add visits.
        assertTrue(counts, commentSkips <= 4 * comments)
        assertTrue(source, work.predicates in bodies..(4 * tokens))
        assertEquals(source, scans, work.scans.sum())
        assertTrue(source, work.tagArguments in 0..tokens)
        assertTrue(source, work.pipeSuffixSteps in minPipeSuffixSteps..(2 * tokens))
        assertTrue(source, work.scans.all { it <= 1 })
        assertEquals(source, clean, tree.count(TokenType.ERROR_ELEMENT) == 0)
        checkWork(work)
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

    fun testArrowAndPipeWork() {
        for (depth in listOf(2, 6, 12, 24)) {
            val pipes = "a" + " |> f(b).g().0".repeat(depth)
            val pipeTree = measured("x = { $pipes }", 1, 0, minPipeSuffixSteps = 3 * depth)
            assertEquals(depth, pipeTree.count(PIPE_EXPR))
            assertEquals(depth, pipeTree.count(METHOD_CALL_EXPR))
            assertEquals(depth, pipeTree.count(TUPLE_ACCESS_EXPR))

            val arrows = "a => f(".repeat(depth) + "{ k: 1 }" + ")".repeat(depth)
            assertEquals(depth, measured("x = $arrows", 1, 1).count(ARROW_CALL_EXPR))

            val guards = "match a { _ if ".repeat(depth) + "{ k: 1 }" + " => b }".repeat(depth)
            val tree = measured("x = $guards => f()", 1, 1)
            assertEquals(depth, tree.count(MATCH_BRANCH))
            assertEquals(1, tree.count(ARROW_CALL_EXPR))
        }
    }

    private fun checkNestedPipeWork(context: IElementType? = null, wrap: (String) -> String) {
        for (depth in listOf(2, 6, 12, 24)) {
            // Every target contains a counted body, including every target parsed inside it.
            val nested = (1..depth).fold("0") { inner, _ -> wrap("a |> ({ k: $inner })") }
            val tree = measured("x = $nested", depth, depth)
            assertEquals(depth, tree.count(PIPE_EXPR))
            assertEquals(depth, tree.count(RECORD_EXPR))
            if (context != null) assertEquals(depth, tree.count(context))
        }
    }

    fun testNestedGroupedPipeTargetWork() = checkNestedPipeWork { it }

    fun testNestedPipeInArrowTargetWork() = checkNestedPipeWork(ARROW_CALL_EXPR) { "a => f($it)" }

    fun testNestedPipeInMatchGuardWork() = checkNestedPipeWork(MATCH_BRANCH) { "match a { _ if $it => b }" }

    fun testNestedPipeInLambdaWork() = checkNestedPipeWork(LAMBDA_EXPR) { "|n| $it" }

    private fun checkNestedTargetWork(
        call: IElementType, body: IElementType, scansPerLevel: Int, wrap: (String) -> String,
    ) {
        for (depth in listOf(2, 6, 12, 24)) {
            val nested = (1..depth).fold("0") { inner, _ -> wrap(inner) }
            val tree = measured("x = $nested", depth, scansPerLevel * depth)
            assertEquals(depth, tree.count(call))
            assertEquals(depth, tree.count(body))
            if (call == PIPE_EXPR) assertEquals(depth, tree.count(METHOD_CALL_EXPR))
        }
    }

    fun testNestedGroupedArrowTargetWork() =
        checkNestedTargetWork(ARROW_CALL_EXPR, RECORD_EXPR, 1) { "a -> ({ k: $it })" }

    fun testNestedListPipeTargetWork() =
        checkNestedTargetWork(PIPE_EXPR, RECORD_EXPR, 1) { "a |> [$it, { k: 0 }].f()" }

    fun testNestedRecordPipeTargetWork() =
        checkNestedTargetWork(PIPE_EXPR, RECORD_EXPR, 1) { "a |> { k: $it }.f()" }

    fun testNestedBlockPipeTargetWork() =
        checkNestedTargetWork(PIPE_EXPR, BLOCK_EXPR, 0) { "a |> { $it }.f()" }

    fun testPipeTargetTriviaWork() {
        val lookahead = listOf(4, 32, 256).map { comments ->
            val gap = "\n" + "# c\n".repeat(comments)
            val source = "tuple = a |> (Mod.Tag${gap})${gap}.(1)\n" +
                "record = a |> f(b).${gap}{ k: 1 }\n" +
                "builder = a |> {${gap}k: 1 }.Mod.Builder.f()"
            var steps = 0
            val tree = measured(source, 2, 1, minLookaheadSteps = 1) { steps = it.lookaheadSteps }
            assertEquals(3, tree.count(PIPE_EXPR))
            assertEquals(1, tree.count(TUPLE_CONSTRUCTION_EXPR))
            assertEquals(1, tree.count(RECORD_CONSTRUCTION_EXPR))
            assertEquals(1, tree.count(RECORD_BUILDER_EXPR))
            assertEquals(1, tree.count(METHOD_CALL_EXPR))
            steps
        }
        assertEquals("Lookahead steps at 4, 32 and 256 comments per gap: $lookahead", 1, lookahead.distinct().size)
    }

    fun testDotSuffixWork() {
        for (depth in listOf(2, 6, 12, 24)) {
            val constructions = "value.{ k: ".repeat(depth) + "0" + " }".repeat(depth)
            assertEquals(depth, measured("x = $constructions", depth, 0).count(RECORD_CONSTRUCTION_EXPR))

            val builders = "{ k: ".repeat(depth) + "0" + " }.Mod.Builder".repeat(depth)
            assertEquals(depth, measured("x = $builders", depth, depth).count(RECORD_BUILDER_EXPR))

            val tuples = "Mod.Tag .(".repeat(depth) + "{ k: 1 }" + ")".repeat(depth)
            assertEquals(depth, measured("x = $tuples", 1, 1).count(TUPLE_CONSTRUCTION_EXPR))
        }
    }

    fun testOpenConstructionDeclarationWork() {
        for (depth in listOf(2, 6, 12, 24)) {
            for (comments in listOf(4, 32, 256)) {
                val source = "x = " + "v.{ k: ".repeat(depth) + "0\nlater\n" + "# c\n".repeat(comments) + "= 2"
                val tree = measured(source, depth, 0, clean = false)
                assertEquals(depth, tree.count(RECORD_CONSTRUCTION_EXPR))
                assertEquals(2, tree.getChildren(null).count { it.elementType == VALUE_DECL })
            }
        }
    }

    fun testTupleConstructionTriviaWork() {
        for (depth in listOf(2, 6, 12, 24)) {
            for (comments in listOf(4, 16, 64)) {
                val prefix = "Mod.Tag\n" + "# c\n".repeat(comments) + ".("
                val source = "x = " + prefix.repeat(depth) + "{ k: 1 }" + ")".repeat(depth)
                val tree = measured(source, 1, 1, minLookaheadSteps = depth * comments)
                assertEquals(depth, tree.count(TUPLE_CONSTRUCTION_EXPR))
            }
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
