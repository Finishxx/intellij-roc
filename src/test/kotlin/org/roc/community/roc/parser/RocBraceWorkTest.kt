package org.roc.community.roc.parser

import com.intellij.lang.ASTNode
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiBuilderFactory
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.psi.PsiErrorElement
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
        minPipeSuffixSteps: Int = 0, maxCommentPasses: Int = 4, lookaheadFactor: Int = 2, checkWork: (RocParserUtil.Work) -> Unit = {},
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
        lateinit var tree: ASTNode
        RocParserUtil.withState(builder, null) {
            work = RocParserUtil.work(builder)!!
            tree = RocParser().parse(RocParserDefinition.FILE, builder)
        }
        val counts = "tokens=$tokens, lookahead=${work.lookaheadSteps}, comment skips=$commentSkips"
        assertEquals(source, tokens + 1, work.indexReads)
        assertEquals("Brace body entries in $source", bodies, work.bodies)
        assertTrue(source, work.scanSteps <= tokens)
        assertTrue(counts, work.lookaheadSteps in minLookaheadSteps..(lookaheadFactor * tokens))
        // Statement parsing can revisit comments. Brace depth must not add visits.
        assertTrue(counts, commentSkips <= maxCommentPasses * comments)
        assertTrue(source, work.predicates in bodies..(4 * tokens))
        assertEquals(source, scans, work.scans.sum())
        assertTrue(source, work.tagArguments in 0..tokens)
        assertTrue(source, work.pipeSuffixSteps in minPipeSuffixSteps..(2 * tokens))
        assertTrue(source, work.scans.all { it <= 1 })
        assertEquals(source, clean, tree.count(TokenType.ERROR_ELEMENT) == 0)
        checkWork(work)
        return tree
    }

    fun testLinearTypeDepth() {
        for (depth in listOf(4, 8, 16, 32, 64)) {
            for (closed in listOf(true, false)) {
                val suffix = if (closed) ")".repeat(depth) else ""
                val tree = measured("x : " + "Wrap(".repeat(depth) + "T" + suffix + "\nkept = 0",
                    0, 0, clean = closed, minLookaheadSteps = depth, lookaheadFactor = 6) {
                    assertEquals("type groups at depth $depth, closed=$closed", depth, it.typeGroups)
                }
                assertEquals(1, tree.count(VALUE_DECL))
            }
        }
    }

    fun testMixedTypeGroupDepth() {
        for (depth in listOf(4, 8, 16, 32)) {
            for (closed in listOf(true, false)) {
                val suffix = if (closed) "])".repeat(depth) else ""
                val tree = measured("x : " + "Wrap([".repeat(depth) + "T" + suffix + "\nkept = 0",
                    0, 0, clean = closed, lookaheadFactor = 6) {
                    assertEquals(2 * depth, it.typeGroups)
                    assertEquals(depth, it.tagUnionMembers)
                }
                assertEquals(1, tree.count(VALUE_DECL))
            }
            val tree = measured("x : " + "(A, ".repeat(depth) + "T" + " -> R)".repeat(depth), 0, 0, lookaheadFactor = 6) {
                val counts = "depth=$depth groups=${it.typeGroups} arrows=${it.arrowLookaheadSteps}"
                assertEquals(counts, depth, it.typeGroups)
                assertTrue(counts, it.arrowLookaheadSteps in depth..(12 * depth))
            }
            assertEquals(depth, tree.count(FUNCTION_TYPE))
        }
    }

    fun testArrowLookaheadWidth() {
        for (width in listOf(8, 16, 32, 64, 128)) {
            val groups = List(width) { "Arg(T)" }.joinToString(", ")
            val members = List(width) { "Arg(T) -> U" }.joinToString(" ")
            val args = List(width) { "Pkg.Arg(T)" }.joinToString(", ")
            val fields = List(width) { "field$it : T" }.joinToString(", ")
            for ((type, expectedGroups, expectedMembers, functions) in listOf(
                TypeShape("Wrap($groups)", width + 1, 0, 0),
                TypeShape("[$members]", width + 1, width, width),
                TypeShape("($args)", width + 1, 0, 0),
                TypeShape("($args -> R)", width + 1, 0, 1),
                TypeShape("$args => R", width, 0, 1),
                TypeShape("{ $fields }", 1, 0, 0),
            )) {
                val tree = measured("x : $type", 0, 0, lookaheadFactor = 4) {
                    val counts = "groups=${it.typeGroups}, members=${it.tagUnionMembers}, arrow steps=${it.arrowLookaheadSteps}"
                    assertEquals(counts, expectedGroups, it.typeGroups)
                    assertEquals(counts, expectedMembers, it.tagUnionMembers)
                    assertTrue(counts, it.arrowLookaheadSteps in width..(8 * width))
                }
                assertEquals(functions, tree.count(FUNCTION_TYPE))
            }
        }
    }

    private data class TypeShape(val type: String, val groups: Int, val members: Int, val functions: Int)

    fun testUnclosedTupleDepth() {
        for (depth in listOf(4, 8, 16, 32, 64)) {
            val type = "(A, ".repeat(depth) + "T"
            val tree = measured("x : $type\nkept = 0", 0, 0, clean = false, lookaheadFactor = 6) {
                val counts = "depth=$depth, lookahead=${it.lookaheadSteps}, arrows=${it.arrowLookaheadSteps}"
                assertEquals(counts, depth, it.typeGroups)
                assertTrue(counts, it.lookaheadSteps <= 32 * depth)
                assertTrue(counts, it.arrowLookaheadSteps in depth..(12 * depth))
            }
            assertEquals(depth, tree.count(TUPLE_TYPE))
            assertEquals(1, tree.count(VALUE_DECL))
        }
    }

    fun testUnclosedTypeGroupWidth() {
        for (width in listOf(8, 16, 32, 64, 128)) {
            val types = List(width) { "Arg(T)" }.joinToString(", ", postfix = ",")
            for ((open, members) in listOf("(" to 0, "[" to width)) {
                val tree = measured("x : $open$types\nkept = 0", 0, 0, clean = false, lookaheadFactor = 6) {
                    val counts = "open=$open, width=$width, lookahead=${it.lookaheadSteps}, arrows=${it.arrowLookaheadSteps}"
                    assertEquals(counts, width + 1, it.typeGroups)
                    assertEquals(counts, members, it.tagUnionMembers)
                    assertTrue(counts, it.lookaheadSteps <= 48 * width)
                    assertTrue(counts, it.arrowLookaheadSteps in width..(8 * width))
                }
                assertEquals(1, tree.count(VALUE_DECL))
            }
        }
    }

    fun testZeroArgumentFunctionWidth() {
        for (width in listOf(8, 16, 32, 64, 128)) {
            val arguments = List(width) { "() => T" }.joinToString(", ")
            val tree = measured("x : Wrap($arguments)\nkept = 0", 0, 0, lookaheadFactor = 6) {
                val counts = "width=$width, groups=${it.typeGroups}, arrows=${it.arrowLookaheadSteps}"
                assertEquals(counts, width + 1, it.typeGroups)
                assertTrue(counts, it.arrowLookaheadSteps in width..(8 * width))
            }
            assertEquals(width, tree.count(FUNCTION_TYPE))
            assertEquals(0, tree.count(TUPLE_TYPE))
            assertEquals(1, tree.count(VALUE_DECL))
        }
    }

    fun testLinearAnnotationTypeBoundaryWidth() {
        for (width in listOf(8, 16, 32, 64, 128)) {
            for (clean in listOf(true, false)) {
                val source = buildString {
                    repeat(width) {
                        if (clean) {
                            append("note$it :\n    Arg(T)\ncall$it : T where [a.f : Arg(T) -> U]\n")
                        } else {
                            append("note$it :\n(g$it, h$it) = row\ncall$it : T where [a.f :\n(k$it, m$it) = row\n")
                        }
                    }
                    append("kept = 0\n")
                }
                val tree = measured(source, 0, 0, clean = clean, lookaheadFactor = 6) {
                    val counts = "width=$width, clean=$clean, lookahead=${it.lookaheadSteps}"
                    assertEquals(counts, if (clean) 2 * width else 0, it.typeGroups)
                    assertEquals(counts, width, it.whereConstraints)
                    assertTrue(counts, it.lookaheadSteps in width..(64 * width))
                }
                assertEquals(2 * width, tree.count(VALUE_ANNOTATION))
                assertEquals(width, tree.count(WHERE_METHOD))
                assertEquals(if (clean) 1 else 2 * width + 1, tree.count(VALUE_DECL))
            }
        }
    }

    fun testLinearTypeWidth() {
        for (width in listOf(8, 16, 32, 64, 128)) {
            val arguments = List(width) { "Arg(T)" }.joinToString(", ")
            for (closer in listOf(")", "")) {
                val tree = measured("x : Wrap($arguments$closer\nkept = 0", 0, 0, clean = closer.isNotEmpty(),
                    minLookaheadSteps = width, lookaheadFactor = 4) {
                    assertEquals("type groups at width $width", width + 1, it.typeGroups)
                }
                assertEquals(1, tree.count(VALUE_DECL))
            }
            for (result in listOf(" U", "")) {
                val constraints = List(width) { "a.f : Wrap(T) ->$result, a.Json.Alias(T)" }.joinToString(", ")
                measured("x : T where [$constraints]", 0, 0, clean = result.isNotEmpty(),
                    minLookaheadSteps = width * 2, lookaheadFactor = 3) {
                    assertEquals("where constraints at width $width", width * 2, it.whereConstraints)
                    assertEquals("where type groups at width $width", width * 2, it.typeGroups)
                }
            }
        }
    }

    fun testLinearWhereMethodArgumentWidth() {
        for (width in listOf(8, 16, 32, 64, 128)) {
            val arguments = List(width) { "T" }.joinToString(", ")
            val tree = measured("x : T where [a.f : $arguments -> U, a.Alias(T)]", 0, 0,
                minLookaheadSteps = width, lookaheadFactor = 3) {
                assertEquals("where constraints at argument width $width", 2, it.whereConstraints)
                assertEquals("type groups at argument width $width", 1, it.typeGroups)
            }
            assertEquals(1, tree.count(WHERE_METHOD))
            assertEquals(1, tree.count(FUNCTION_TYPE))
        }
    }

    fun testLinearWhereBracketRecovery() {
        for (depth in listOf(8, 16, 32, 64)) {
            val junk = "[".repeat(depth) + "V" + "]".repeat(depth)
            val tree = measured("f : A where [a.f : T $junk, a.g : W]\ng = 1", 0, 0,
                clean = false, minLookaheadSteps = depth, lookaheadFactor = 3) {
                assertEquals("where constraints at bracket depth $depth", 2, it.whereConstraints)
                assertEquals("type groups at bracket depth $depth", 0, it.typeGroups)
            }
            assertEquals(2, tree.count(WHERE_METHOD))
            assertEquals(1, tree.count(VALUE_DECL))
        }
    }

    fun testLinearWork() {
        val declarations = parse("x = { [a] as xs = p\n\"key\" = p\nxs }")
        assertEquals(3, declarations.count(VALUE_DECL))
        assertEquals(1, declarations.count(AS_PATTERN))
        for (depth in listOf(2, 6, 12, 24)) {
            val lists = "[".repeat(depth) + "\"value \${ { k: 1 } }\"" + "]".repeat(depth)
            assertEquals(1, measured("x = { $lists }", 2, 1).count(RECORD_EXPR))
            val captures = "[".repeat(depth) + "\"value \${name}\"" + "]".repeat(depth)
            val pattern = measured("Pair($captures) = point", 0, 0) {
                assertEquals(depth + 2, it.patternPrimaries)
                assertEquals(1, it.patternTagHeads)
                assertEquals(1, it.stringEntries)
            }
            assertEquals(1, pattern.count(STRING_INTERPOLATION))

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

    fun testNestedMatchSubjectWork() {
        for (depth in listOf(2, 6, 12, 24)) {
            val subject = (1..depth).fold("0") { inner, _ -> "match f({ k: $inner }).g() { _ => 0 }" }
            val tree = measured("x = $subject", depth, depth) {
                assertEquals(0, it.matchSubjectSkipSteps)
            }
            assertEquals(depth, tree.count(RECORD_EXPR))
            assertEquals(depth, tree.count(CALL_EXPR))
            assertEquals(depth, tree.count(METHOD_CALL_EXPR))
            assertEquals(depth, tree.count(MATCH_BRANCH))
            assertEquals(depth, tree.count(MATCH_EXPR))
        }
    }

    fun testMalformedMatchSubjectWork() {
        for (depth in listOf(2, 6, 12, 24)) {
            val subject = (1..depth).fold("0") { inner, _ ->
                "match N({ k: $inner }).g() + @bad stray { _ => 0 }"
            }
            val tree = measured("x = $subject\nlater = 9", depth, depth, clean = false) {
                assertEquals(2 * depth, it.matchSubjectSkipSteps)
                assertTrue("Depth $depth: ${it.lookaheadSteps} lookahead steps", it.lookaheadSteps <= 16 * depth)
            }
            assertEquals(depth, tree.count(MATCH_BRANCH))
            assertEquals(depth, tree.count(MATCH_EXPR))
            assertEquals(2, tree.count(VALUE_DECL))
        }
    }

    fun testMatchDeclarationTriviaWork() {
        val declarations: List<Pair<(String) -> String, IElementType>> = listOf(
            { gap: String -> "x = match\nlater${gap}= 2\nafter = 3" } to VALUE_DECL,
            { gap: String -> "x = match\nlater${gap}: U64\nafter = 3" } to VALUE_ANNOTATION,
            { gap: String -> "x = match\nFoo${gap}:= [A]\nafter = 3" } to TYPE_DECL,
            { gap: String -> "x = match\nN(a)${gap}= rhs\nafter = 3" } to TAG_PATTERN,
            { gap: String -> "x = match\nP.N.(a)${gap}= rhs\nafter = 3" } to NOMINAL_PATTERN_BACKING,
            { gap: String -> "x = match a\n{ k }${gap}= rec\nafter = 3" } to RECORD_PATTERN,
        )
        for ((source, type) in declarations) {
            val steps = listOf(4, 32, 256).map { width ->
                var lookahead = 0
                // Recovering into a declaration can revisit its trivia during statement dispatch.
                val gap = "\n" + "# gap\n".repeat(width)
                val tree = measured(source(gap), 0, 0, clean = false, maxCommentPasses = 6) {
                    assertEquals(0, it.matchSubjectSkipSteps)
                    lookahead = it.lookaheadSteps
                }
                assertEquals(if (type == VALUE_DECL) 3 else 1, tree.count(type))
                assertEquals(1, tree.count(TokenType.ERROR_ELEMENT))
                lookahead
            }
            assertEquals("$type lookahead at 4, 32 and 256 comments: $steps", 1, steps.distinct().size)
        }
    }

    fun testMatchBranchTriviaWork() {
        val steps = listOf(4, 32, 256).map { width ->
            var lookahead = 0
            val gap = "\n" + "# gap\n".repeat(width)
            val source = "x = match a { A => match b\n_ ${gap}=> 2 }\nlater = 9"
            val tree = measured(source, 0, 0, clean = false) {
                assertEquals(0, it.matchSubjectSkipSteps)
                lookahead = it.lookaheadSteps
            }
            assertEquals(2, tree.count(MATCH_BRANCH))
            assertEquals(2, tree.count(VALUE_DECL))
            assertEquals(1, tree.count(TokenType.ERROR_ELEMENT))
            lookahead
        }
        assertEquals("Branch lookahead at 4, 32 and 256 comments: $steps", 1, steps.distinct().size)
    }

    fun testFailedIfConditionDoesNotStartBody() {
        val source = "x = \"\${if ,}\"\ny = if ok 1 else 0"
        val tree = measured(source, 0, 0, clean = false) {
            assertEquals(2, it.ifConditions)
            assertEquals(1, it.ifBodies)
        }
        assertEquals(2, tree.count(IF_EXPR))
        assertEquals(2, tree.count(VALUE_DECL))
    }

    fun testDiscardedStringEntryCounts() {
        val file = RocParserDefinition.FILE
        val builder = builder("x = \"leaf\"")
        RocParserUtil.withState(builder, null) {
            val parser = RocParser()
            val trial = builder.mark()
            parser.parseLight(file, builder)
            trial.rollbackTo()
            val tree = parser.parse(file, builder)
            assertEquals(0, tree.count(TokenType.ERROR_ELEMENT))
            assertEquals(1, tree.count(STRING))
            assertEquals(2, RocParserUtil.work(builder)!!.stringEntries)
        }
    }

    private fun checkStringWork(
        source: String, depth: Int, reachesGuard: Boolean = false, clean: Boolean = false,
    ) {
        lateinit var work: RocParserUtil.Work
        val builder = builder(source)
        lateinit var tree: ASTNode
        RocParserUtil.withState(builder, null) {
            work = RocParserUtil.work(builder)!!
            tree = RocParser().parse(RocParserDefinition.FILE, builder)
        }
        assertEquals("Depth $depth", clean, tree.count(TokenType.ERROR_ELEMENT) == 0)
        assertEquals("Every entered string stays in the tree", tree.count(STRING), work.stringEntries)
        if (reachesGuard) {
            assertTrue("The recursion guard must leave some strings unparsed", work.stringEntries in 1 until depth)
        } else {
            assertEquals("One entry per string", depth, work.stringEntries)
        }
        assertTrue(work.interpolationSkipSteps <= work.indexReads)
    }

    fun testBalancedInterpolationWork() {
        for (depth in listOf(8, 32, 64, 96, 128, 192)) {
            val nested = (1 until depth).fold("\"leaf\"") { inner, _ -> "\"\${if $inner 1 else 0}\"" }
            val malformed = (1 until depth).fold("\"\${read(1) noise}\"") { inner, _ -> "\"\${if $inner}\"" }
            val reachesGuard = depth >= 128
            checkStringWork("x = $nested", depth, reachesGuard, clean = !reachesGuard)
            checkStringWork("x = $malformed\nlater = 2", depth, reachesGuard)
        }
    }

    fun testUnclosedInterpolationWork() {
        for (depth in listOf(8, 24, 48, 80)) {
            checkStringWork("x = if " + "\"\${if ".repeat(depth) + "if 1", depth)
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
            val tree = measured("x = $nested\nlater = 2", 1, 0, clean = false) {
                assertEquals(1, it.stringEntries)
                assertEquals(6 + 9 * (depth - 1), it.interpolationSkipSteps)
                assertEquals(3, it.patternPrimaries)
            }
            assertEquals(3, tree.count(VALUE_DECL))
            assertEquals(1, tree.count(STRING_INTERPOLATION))
            assertEquals(0, tree.count(RECORD_EXPR))
            assertEquals(1, tree.count(TokenType.ERROR_ELEMENT))
        }
    }

    fun testNestedPatternWork() {
        for (depth in listOf(2, 6, 12, 24)) {
            val prefix = "A.B.{ f: [".repeat(depth)
            val suffix = "] }".repeat(depth)
            for (capture in listOf("name", "name + 1")) {
                val tree = measured("x = match s { $prefix\"\${$capture}\"$suffix => 0 }\nlater = 2",
                    0, 0, clean = capture == "name") {
                    assertEquals(2 * depth + 3, it.patternPrimaries)
                    assertEquals(depth, it.patternTagHeads)
                    assertEquals(1, it.stringEntries)
                    assertEquals(if (capture == "name") 0 else 3, it.interpolationSkipSteps)
                }
                assertEquals(depth, tree.count(NOMINAL_PATTERN_BACKING))
                assertEquals(depth, tree.count(LIST_PATTERN))
                assertEquals(2, tree.count(VALUE_DECL))
            }
            val head = "P" + ".Q".repeat(depth) + ".(a)"
            val broken = "x = " + "Box.{ key: ".repeat(depth) + "\n$head = rhs"
            assertEquals(2, measured(broken, depth, 0, clean = false) {
                assertTrue(it.lookaheadSteps <= 12 * depth)
            }.count(VALUE_DECL))

            measured("x = |$prefix\"\${name", 0, 0, clean = false) {
                assertTrue(it.patternPrimaries in (2 * depth + 2)..(4 * depth + 4))
                assertEquals(1, it.stringEntries)
            }
        }
    }

    fun testWidePatternWork() {
        for (width in listOf(8, 32, 128)) {
            for (capture in listOf("name", "name + 1")) {
                val items = List(width) { "A.B.{ f: [\"\${$capture}\"] }" }.joinToString(", ")
                val tree = measured("Pack.($items) = source\nlater = 2", 0, 0, clean = capture == "name") {
                    assertEquals(3 * width + 2, it.patternPrimaries)
                    assertEquals(width + 1, it.patternTagHeads)
                    assertEquals(width, it.stringEntries)
                    assertEquals(if (capture == "name") 0 else 3 * width, it.interpolationSkipSteps)
                }
                assertEquals(width + 1, tree.count(NOMINAL_PATTERN_BACKING))
                assertEquals(2, tree.count(VALUE_DECL))
            }
        }
    }

    fun testRootTagArguments() {
        lateinit var work: RocParserUtil.Work
        val tree = parse("Pair(x, y) = p\nlater = { k: 1 }") { work = RocParserUtil.work(it)!! }
        assertEquals(0, tree.count(TokenType.ERROR_ELEMENT))
        assertEquals(1, tree.count(TAG_PATTERN_ARGS))
        assertEquals(1, work.tagArguments)
        assertEquals(1, work.patternTagHeads)
    }

    fun testPatternTagHeadsParsedOnce() {
        val tree = measured("x = match s { A.B => 0, C.D(v) => v, E.F.(w) => w }", 0, 0) {
            assertEquals(3, it.patternTagHeads)
            assertEquals(2, it.tagArguments)
        }
        assertEquals(3, tree.count(TAG_PATTERN))
    }

    fun testNestedMatchBranchHeadWork() {
        for (depth in listOf(8, 16, 24)) {
            for (head in listOf("A" + ".b".repeat(depth), "1" + ".B".repeat(depth))) {
                val tree = measured("x = " + "match ".repeat(depth) + "s $head => 0", 0, 0, clean = false) {
                    assertTrue("depth=$depth, lookahead=${it.lookaheadSteps}", it.lookaheadSteps <= 3 * depth + 12)
                }
                assertEquals(depth, tree.count(MATCH_EXPR))
            }
        }
    }

    fun testInterpolationBoundaryWork() {
        for (depth in listOf(4, 12, 24, 48)) {
            val source = "x = " + "\"\${".repeat(depth) + "[".repeat(depth) + "0" +
                "}\"".repeat(depth) + "\nlater = 2"
            val tree = measured(source, 0, 0, clean = false) {
                val checks = it.interpolationBoundaryChecks
                assertTrue("Depth $depth: $checks boundary checks", checks in depth..(400 * depth))
                assertEquals(depth, it.stringEntries)
                assertEquals(0, it.interpolationSkipSteps)
            }
            assertEquals(depth, tree.count(STRING_INTERPOLATION))
            assertEquals(depth, tree.count(LIST_EXPR))
            val later = tree.getChildren(null).last { it.elementType == VALUE_DECL }
            assertEquals("later = 2", later.text.trim())
            assertEquals(0, later.count(TokenType.ERROR_ELEMENT))
        }
    }

    fun testDeepListPattern() {
        val depth = 160
        val source = "Pair(" + "[".repeat(depth) + "v" + "]".repeat(depth) + ") = rhs"
        val tree = parse(source)
        assertEquals(0, tree.count(TokenType.ERROR_ELEMENT))
        assertEquals(depth, tree.count(LIST_PATTERN))
    }

    fun testPatternAlternativeScopeAfterRecursionLimit() {
        // The tag wrapper places the recursion failure inside the alternatives scope.
        val depth = 165
        val source = "x = match s { Wrap(" + "[".repeat(depth) + "v" + "]".repeat(depth) + ") => 0 }\n" +
            "after = |N.{ k: A | B }, good| good\nlater = 2"
        val tree = parse(source)
        fun ASTNode.hasRecursionError(): Boolean =
            (elementType == TokenType.ERROR_ELEMENT &&
                (psi as PsiErrorElement).errorDescription.contains("recursion", ignoreCase = true)) ||
                getChildren(null).any { it.hasRecursionError() }
        assertTrue(tree.hasRecursionError())
        val declarations = tree.getChildren(null).filter { it.elementType == VALUE_DECL }
        val after = declarations.single { it.text.startsWith("after = ") }
        val lambda = requireNotNull(after.findChildByType(LAMBDA_EXPR))
        assertEquals(0, lambda.count(ALTERNATIVES_PATTERN))
        assertEquals(1, lambda.count(TokenType.ERROR_ELEMENT))
        assertEquals("good", lambda.findChildByType(IDENT_PATTERN)?.text)
        assertEquals("later = 2", declarations.last().text.trim())
        assertEquals(0, declarations.last().count(TokenType.ERROR_ELEMENT))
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
