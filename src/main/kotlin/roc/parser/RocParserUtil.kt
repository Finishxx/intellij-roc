package org.roc.community.roc.parser

import com.intellij.lang.PsiBuilder
import com.intellij.lang.SyntaxTreeBuilder
import com.intellij.lang.parser.GeneratedParserUtilBase
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.util.Key
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.TokenSet
import org.roc.community.roc.psi.RocTypes.*

class RocParserUtil : GeneratedParserUtilBase() {
    internal class Work {
        var indexReads = 0
        var scanSteps = 0
        var predicates = 0
        var lookaheadSteps = 0
        var bodies = 0
        var tagArguments = 0
        var patternPrimaries = 0
        var patternTagHeads = 0
        var typeGroups = 0
        var recordFields = 0
        var invalidUnsetSkipSteps = 0
        var tagUnionMembers = 0
        var arrowLookaheadSteps = 0
        var whereConstraints = 0
        var pipeSuffixSteps = 0
        var ifConditions = 0
        var ifBodies = 0
        var stringEntries = 0
        var interpolationSkipSteps = 0
        var interpolationBoundaryChecks = 0
        var matchSubjectSkipSteps = 0
        var operandChecks = 0
        var operandHeadReads = 0
        var lineCharacters = 0
        var lineReads = 0
        var operandStopWrites = 0
        var operandOwners = 0
        var operandOwnerReads = 0
        var operandGroupEntries = 0
        var operandGroupLinks = 0
        lateinit var scans: IntArray
    }

    private class OperandStop(val marker: SyntaxTreeBuilder.Production, val loopLevel: Int)

    private class RecordRecovery(var stop: Int = -1)

    private enum class Owner { GROUP, BLOCK, ASSOCIATED, RECORD, RECORD_TYPE, REQUIRES }

    private class OperandGroup(val closed: Boolean, val owner: Owner, private val parent: OperandGroup?) {
        fun enclosing(work: Work): OperandGroup? {
            work.operandGroupLinks++
            return parent
        }
    }

    // Present the indexed closer as EOF to the payload, including Grammar-Kit's recovery loops.
    // Use the original delegate so nested interpolations do not stack boundary checks.
    private class InterpolationBuilder(b: Builder, private val end: Int, private val work: Work) :
        Builder(b.delegate, b.state, b.parser) {
        private fun beforeEnd(steps: Int = 0): Boolean {
            work.interpolationBoundaryChecks++
            return rawTokenIndex() + steps < end
        }

        override fun getTokenType(): IElementType? {
            val token = super.getTokenType()
            return if (beforeEnd()) token else null
        }

        override fun eof() = tokenType == null
        override fun getTokenText(): String? = if (eof()) null else super.getTokenText()
        override fun rawLookup(steps: Int): IElementType? =
            if (beforeEnd(steps)) super.rawLookup(steps) else null
    }

    private class State(val beforeBrace: ((PsiBuilder) -> Unit)?) {
        val work = Work()
        private val tokens = ArrayList<IElementType>()
        private lateinit var nextIndex: IntArray
        private lateinit var closerIndex: IntArray
        var readingOperandHead = false
        var readingOperandOwner = false
        val next get() = nextIndex.also { countOperandRead() }
        val closer get() = closerIndex.also { countOperandRead() }

        private fun countOperandRead() {
            if (readingOperandHead) work.operandHeadReads++
            if (readingOperandOwner) work.operandOwnerReads++
        }
        lateinit var previousSignificant: IntArray
        lateinit var opener: IntArray
        lateinit var decisions: Array<Boolean?>
        var specialEntry = -1
        var recordRecovery: RecordRecovery? = null
        var recordHasCloser = false
        var inRecordDefault = false
        val operandStops = HashMap<Int, OperandStop>()
        var operandGroup: OperandGroup? = null
        lateinit var lines: IntArray
        var inMatchGuard = false
        var patternAlternativeScopes = 0
        var whereConstraintsStart = -1
        var typeElementsStart = -1
        var inRecordFieldType = false
        val appliedDeclarations = HashMap<Int, Boolean>()
        val whereAliasDeclarations = HashMap<Int, Boolean>()
        val typeCommaArrows = HashMap<Int, Boolean>()
        val matchBranchHeads = HashMap<Int, Boolean>()

        fun index(builder: PsiBuilder) {
            val source = builder.originalText
            lines = IntArray(source.length + 1)
            for (i in source.indices) {
                if (work.lineCharacters++ % 128 == 0) ProgressManager.checkCanceled()
                val c = source[i]
                lines[i + 1] = lines[i] + if (c == '\n' || c == '\r') 1 else 0
            }
            val start = builder.rawTokenIndex()
            while (true) {
                if (work.indexReads++ % 128 == 0) ProgressManager.checkCanceled()
                tokens.add(builder.rawLookup(tokens.size - start) ?: break)
            }
            nextIndex = IntArray(tokens.size)
            previousSignificant = IntArray(tokens.size) { -1 }
            closerIndex = IntArray(tokens.size)
            opener = IntArray(tokens.size) { -1 }
            decisions = arrayOfNulls(tokens.size)
            work.scans = IntArray(tokens.size)
            val stack = IntArray(tokens.size)
            val interpolations = ArrayDeque<Int>()
            var depth = 0
            var previous = -1
            for ((i, token) in tokens.withIndex()) {
                if (i % 128 == 0) ProgressManager.checkCanceled()
                next[i] = tokens.size
                closer[i] = -1
                if (token == TokenType.WHITE_SPACE || token == COMMENT) continue
                if (previous >= 0) next[previous] = i
                previousSignificant[i] = previous
                previous = i
                // The lexer matches interpolation braces even if brackets in the payload are malformed.
                if (token == CLOSE_STRING_INTERPOLATION && interpolations.isNotEmpty()) {
                    depth = interpolations.removeLast()
                    val open = stack[depth]
                    closer[open] = i
                    opener[i] = open
                } else if (closingToken(token) != null) {
                    if (token == OPEN_STRING_INTERPOLATION) interpolations.addLast(depth)
                    stack[depth++] = i
                } else if (isCloser(token)) {
                    if (depth > 0 && closingToken(tokens[stack[depth - 1]]) == token) {
                        val open = stack[--depth]
                        closer[open] = i
                        opener[i] = open
                    } else depth = interpolations.lastOrNull()?.plus(1) ?: 0
                }
            }
        }

        fun afterGroup(i: Int): Int = if (closer[i] < 0) tokens.size else next[closer[i]]
        fun token(i: Int): IElementType? {
            work.lookaheadSteps++
            countOperandRead()
            return tokens.getOrNull(i)
        }

        fun arrowToken(i: Int): IElementType? {
            if (work.arrowLookaheadSteps++ % 128 == 0) ProgressManager.checkCanceled()
            return token(i)
        }

        fun scan(open: Int, colon: Boolean, start: Int): Boolean {
            work.scans[open]++
            var pending = false
            var lambda = false
            var i = start
            while (i < tokens.size) {
                if (work.scanSteps++ % 128 == 0) ProgressManager.checkCanceled()
                val t = token(i)!!
                val visibleDelimiter = colon && (t == STRING_START || t == STRING_END ||
                    t == OPEN_STRING_INTERPOLATION || t == CLOSE_STRING_INTERPOLATION)
                if (!visibleDelimiter && closingToken(t) != null) {
                    i = afterGroup(i)
                    continue
                }
                if (!visibleDelimiter && isCloser(t)) break
                when {
                    t == OP_BAR && !colon -> lambda = !lambda
                    t == COMMA && !lambda -> pending = true
                    t == OP_ARROW || t == OP_FAT_ARROW -> pending = false
                    (colon || pending) && when (t) {
                        LOWER_IDENT -> token(next[i]) == OP_ASSIGN
                        UPPER_IDENT -> appliedDeclarationAhead(i)
                        else -> false
                    } -> return pending
                }
                i = next[i]
            }
            return colon || pending
        }
    }

    companion object {
        private val key = Key.create<State>("roc.parser.state")

        private fun state(builder: PsiBuilder) = checkNotNull(builder.getUserData(key))
        internal fun work(builder: PsiBuilder): Work? = builder.getUserData(key)?.work
        internal fun withState(builder: PsiBuilder, beforeBrace: ((PsiBuilder) -> Unit)?, parse: () -> Unit) {
            val previous = builder.getUserData(key)
            val current = State(beforeBrace)
            builder.putUserData(key, current)
            try {
                current.index(builder)
                parse()
            } finally {
                builder.putUserData(key, previous)
            }
        }

        @JvmField val rangeStopOperators = TokenSet.create(OP_DOUBLE_DOT_LESS_THAN, OP_DOUBLE_DOT_EQUALS)
        @JvmField val orStopOperators = TokenSet.create(KW_OR)
        @JvmField val andStopOperators = TokenSet.create(KW_AND)
        @JvmField val comparisonStopOperators = TokenSet.create(OP_EQUALS, OP_NOT_EQUALS, OP_LESS_THAN, OP_GREATER_THAN, OP_LESS_THAN_OR_EQ, OP_GREATER_THAN_OR_EQ)
        @JvmField val binQuestionStopOperators = TokenSet.create(OP_QUESTION)
        @JvmField val coalesceStopOperators = TokenSet.create(OP_DOUBLE_QUESTION)
        @JvmField val addStopOperators = TokenSet.create(OP_PLUS, OP_BINARY_MINUS)
        @JvmField val mulStopOperators = TokenSet.create(OP_STAR, OP_SLASH, OP_DOUBLE_SLASH, OP_PERCENT)

        @JvmStatic fun binaryOperandStopped(b: PsiBuilder, level: Int, operators: TokenSet): Boolean {
            // Inspect the raw token at the loop marker without checking an interpolation boundary.
            // Check the visible token before consuming a matching operator.
            val token = (if (b is InterpolationBuilder) b.delegate else b).rawLookup(0)
            if (!operators.contains(token) || b.tokenType != token) return false
            val operator = b.mark()
            b.advanceLexer()
            if (binaryOperandAllowed(b, level)) {
                operator.rollbackTo()
                return false
            }
            operator.drop()
            return true
        }

        @JvmStatic fun exprLoopPart(b: PsiBuilder, level: Int, part: Parser): Boolean {
            // These operators add expected tokens. Skip their probes only in the loop that stopped.
            val stop = state(b).operandStops[b.rawTokenIndex()]
            return (stop?.loopLevel != level || !atOperandStop(b, level)) && part.parse(b, level)
        }

        private fun binaryOperandAllowed(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.operandChecks++
            val head = b.tokenType ?: return true
            val start = b.rawTokenIndex()
            val operator = s.previousSignificant[start]
            fun line(offset: Int): Int {
                s.work.lineReads++
                return s.lines[offset]
            }
            if (line(b.currentOffset) == line(b.rawTokenTypeStart(operator - start))) return true
            s.readingOperandHead = true
            val declaration = try {
                when (head) {
                    LOWER_IDENT, NAMED_UNDERSCORE ->
                        s.token(s.next[start]) == OP_COLON || s.valueAhead(head, start, root = false) ||
                            head == LOWER_IDENT && s.whereAliasDeclarationAhead(start)
                    UPPER_IDENT -> s.typeHeaderAhead(start, requireTypeStart = false) || s.appliedDeclarationAhead(start)
                    else -> s.valueAhead(head, start, root = false)
                } || s.inRecordDefault && s.recordTypeFieldAhead(head, start, paddingQuestion = false)
            } finally {
                s.readingOperandHead = false
            }
            if (!declaration) return true
            s.work.operandStopWrites++
            val mark = b.mark()
            mark.error(OPERAND_ERROR)
            s.operandStops[start] = OperandStop(mark as SyntaxTreeBuilder.Production, level)
            return false
        }

        private const val OPERAND_ERROR = "Expected a right operand"

        // A rollback clears the marker. A reused marker only counts if it has this error at the head.
        @JvmStatic fun atOperandStop(b: PsiBuilder, level: Int): Boolean {
            val index = b.rawTokenIndex()
            val stop = state(b).operandStops[index] ?: return false
            return stop.marker.startIndex == index && stop.marker.errorMessage == OPERAND_ERROR
        }

        @JvmStatic fun operandContinuation(b: PsiBuilder, level: Int, expr: Parser): Boolean =
            !atOperandStop(b, level) && expr.parse(b, level)

        @JvmStatic fun operandGroup(b: PsiBuilder, level: Int, contents: Parser) =
            operandGroup(b, level, contents, Owner.GROUP)

        @JvmStatic fun operandBlock(b: PsiBuilder, level: Int, contents: Parser) =
            operandGroup(b, level, contents, Owner.BLOCK)

        @JvmStatic fun operandAssociated(b: PsiBuilder, level: Int, contents: Parser) =
            operandGroup(b, level, contents, Owner.ASSOCIATED)

        @JvmStatic fun operandRecordType(b: PsiBuilder, level: Int, contents: Parser) =
            operandGroup(b, level, contents, Owner.RECORD_TYPE)

        @JvmStatic fun operandRequires(b: PsiBuilder, level: Int, contents: Parser) =
            operandGroup(b, level, contents, Owner.REQUIRES)

        @JvmStatic fun platformFirstPart(b: PsiBuilder, level: Int, part: Parser): Boolean =
            missingOperandPart(b, level, "exposes, packages, and provides sections") || part.parse(b, level)

        @JvmStatic fun platformPart(b: PsiBuilder, level: Int, part: Parser): Boolean =
            atOperandStop(b, level) || part.parse(b, level)

        @JvmStatic fun missingOperandPart(b: PsiBuilder, level: Int, part: String): Boolean {
            if (!atOperandStop(b, level)) return false
            // Give each unfinished construct its own diagnostic at the shared boundary.
            b.mark().error("Expected $part")
            return true
        }

        private fun operandGroup(
            b: PsiBuilder, level: Int, contents: Parser, owner: Owner, start: Int = state(b).run {
                b.tokenType
                previousSignificant.getOrElse(b.rawTokenIndex()) { -1 }
            },
        ): Boolean {
            val s = state(b)
            val closed = start >= 0 && s.closer[start] >= 0
            s.work.operandGroupEntries++
            val group = OperandGroup(closed, owner, s.operandGroup)
            s.operandGroup = group
            return try {
                contents.parse(b, level).also {
                    if (it && closed && atOperandStop(b, level)) s.operandStops.remove(b.rawTokenIndex())
                }
            } finally {
                s.operandGroup = group.enclosing(s.work)
            }
        }

        @JvmStatic fun operandGroupEnd(b: PsiBuilder, level: Int): Boolean {
            if (!atOperandStop(b, level)) return false
            val s = state(b)
            val group = s.operandGroup ?: return false
            s.work.operandOwners++
            if (group.closed || group.owner == Owner.GROUP) return !group.closed
            s.readingOperandOwner = true
            return try {
                !s.acceptsOperandHead(group.owner, b.tokenType, b.rawTokenIndex())
            } finally {
                s.readingOperandOwner = false
            }
        }

        private fun State.acceptsOperandHead(owner: Owner, head: IElementType?, start: Int): Boolean = when (owner) {
            Owner.RECORD, Owner.REQUIRES -> namedFieldAhead(head, start)
            Owner.RECORD_TYPE -> recordTypeFieldAhead(head, start, paddingQuestion = false)
            Owner.BLOCK, Owner.ASSOCIATED -> when (head) {
                LOWER_IDENT, NAMED_UNDERSCORE ->
                    token(next[start]) == OP_COLON || dotDeclAhead(head, start, annotations = false)
                UPPER_IDENT -> typeHeaderAhead(start, requireTypeStart = owner == Owner.BLOCK) || appliedDeclarationAhead(start)
                else -> valueAhead(head, start, root = false)
            }
            Owner.GROUP -> false
        }

        private fun round(t: IElementType?) = t == LPAREN || t == NO_SPACE_LPAREN

        private fun closingToken(t: IElementType) = when (t) {
            LPAREN, NO_SPACE_LPAREN -> RPAREN
            LBRACK -> RBRACK
            LBRACE -> RBRACE
            STRING_START -> STRING_END
            OPEN_STRING_INTERPOLATION -> CLOSE_STRING_INTERPOLATION
            else -> null
        }

        private fun isCloser(t: IElementType) =
            t == RBRACE || t == RPAREN || t == RBRACK || t == STRING_END || t == CLOSE_STRING_INTERPOLATION

        @JvmStatic fun braceEntry(b: PsiBuilder, level: Int, expr: Parser): Boolean {
            if (b.tokenType != LBRACE) return expr.parse(b, level)
            val s = state(b)
            val previous = s.specialEntry
            s.specialEntry = b.rawTokenIndex()
            return try { expr.parse(b, level) } finally { s.specialEntry = previous }
        }

        @JvmStatic fun recordBody(b: PsiBuilder, level: Int) = braceBody(b, true)
        @JvmStatic fun blockBody(b: PsiBuilder, level: Int) = braceBody(b, false)

        private fun braceBody(b: PsiBuilder, record: Boolean): Boolean {
            val s = state(b)
            s.work.predicates++
            if (b.tokenType != LBRACE) return false
            s.beforeBrace?.invoke(b)
            val i = b.rawTokenIndex()
            val name = s.next[i]
            val isRecord = when (s.token(name)) {
                RBRACE, DOUBLE_DOT -> true
                LOWER_IDENT -> {
                    val separator = s.next[name]
                    when (val mark = s.token(separator)) {
                        COMMA -> true
                        RBRACE -> s.specialEntry == i
                        OP_COLON, OP_ASSIGN -> s.decisions[i] ?: s.scan(i, mark == OP_COLON,
                            s.next[separator]).also { s.decisions[i] = it }
                        else -> false
                    }
                }
                else -> false
            }
            if (record != isRecord) return false
            s.work.bodies++
            return true
        }

        private fun dotTail(b: PsiBuilder): IElementType? {
            val s = state(b)
            s.work.predicates++
            return if (b.tokenType == DOT) s.token(s.next[b.rawTokenIndex()]) else null
        }

        @JvmStatic fun dotRecordAhead(b: PsiBuilder, level: Int) = dotTail(b) == LBRACE

        @JvmStatic fun dotPatternAhead(b: PsiBuilder, level: Int): Boolean {
            if (b.tokenType != DOT) return false
            val s = state(b)
            return s.nominalBacking(b.rawTokenIndex()) != null
        }

        private fun State.nominalBacking(dot: Int): Int? {
            val open = next[dot]
            return when (token(open)) {
                LBRACE, NO_SPACE_LPAREN -> open
                else -> null
            }
        }

        @JvmStatic fun rejectAliasBlock(b: PsiBuilder, level: Int): Boolean {
            if (dotTail(b) != LBRACE) return false
            b.error("Type aliases cannot have associated declarations")
            return true
        }

        @JvmStatic fun rejectDotTuple(b: PsiBuilder, level: Int): Boolean {
            if (!round(dotTail(b))) return false
            b.error("Tuple construction needs a tag and no space after the dot")
            return true
        }

        @JvmStatic fun plainRecord(b: PsiBuilder, level: Int, body: Parser): Boolean =
            recordFields(b, level, body, construction = false)

        @JvmStatic fun constructionRecord(b: PsiBuilder, level: Int, body: Parser): Boolean =
            recordFields(b, level, body, construction = true)

        private fun recordFields(b: PsiBuilder, level: Int, body: Parser, construction: Boolean): Boolean {
            val s = state(b)
            val previous = s.recordRecovery
            val previousHasCloser = s.recordHasCloser
            s.recordHasCloser = s.closer[b.rawTokenIndex()] >= 0
            s.recordRecovery = when {
                s.recordHasCloser -> null
                previous != null -> previous
                construction -> RecordRecovery()
                else -> null
            }
            return try {
                operandGroup(b, level, body, Owner.RECORD, b.rawTokenIndex())
            } finally {
                s.recordRecovery = previous
                s.recordHasCloser = previousHasCloser
            }
        }

        @JvmStatic fun recordDeclEnd(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            val recovery = s.recordRecovery ?: return false
            val token = b.tokenType
            val name = b.rawTokenIndex()
            // A name and colon can start a field. Stop only if an operand identified the annotation.
            return name == recovery.stop || s.dotDeclAhead(token, name, annotations = false)
        }

        @JvmStatic fun missingRecordFieldValue(b: PsiBuilder, level: Int): Boolean =
            recordOperandMissing(b, "Expected a record field value")

        @JvmStatic fun missingRecordExtensionValue(b: PsiBuilder, level: Int): Boolean =
            recordOperandMissing(b, "Expected a record extension value")

        private fun recordOperandMissing(b: PsiBuilder, message: String): Boolean {
            val s = state(b)
            s.work.predicates++
            val recovery = s.recordRecovery ?: return false
            val token = b.tokenType
            val name = b.rawTokenIndex()
            if (!s.typeDeclAhead(token, name)) return false
            recovery.stop = name
            b.error(message)
            return true
        }

        @JvmStatic fun dotDeclAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            return s.dotDeclAhead(b.tokenType, b.rawTokenIndex(), annotations = true)
        }

        private fun State.dotDeclAhead(token: IElementType?, name: Int, annotations: Boolean): Boolean = when (token) {
            LOWER_IDENT, NAMED_UNDERSCORE, UNDERSCORE -> {
                val operator = next[name]
                when (token(operator)) {
                    OP_ASSIGN -> true
                    OP_COLON -> annotations && token != UNDERSCORE && typeStartAfter(operator)
                    NO_SPACE_DOT_UPPER_IDENT, DOT_UPPER_IDENT ->
                        token == LOWER_IDENT && whereAliasDeclarationAhead(name)
                    else -> false
                }
            }
            UPPER_IDENT -> appliedDeclarationAhead(name) || typeHeaderAhead(name, requireTypeStart = true)
            else -> false
        }

        @JvmStatic fun typeDeclAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            return s.typeDeclAhead(b.tokenType, b.rawTokenIndex())
        }

        private fun State.typeDeclAhead(token: IElementType?, start: Int): Boolean = when (token) {
            LPAREN, NO_SPACE_LPAREN, LBRACE, LBRACK -> valueAhead(token, start, root = false)
            UPPER_IDENT -> typeHeaderAhead(start, requireTypeStart = false) || appliedDeclarationAhead(start)
            else -> dotDeclAhead(token, start, annotations = true)
        }

        @JvmStatic fun explicitRecordBody(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            if (b.tokenType != LBRACE) return false
            s.beforeBrace?.invoke(b)
            s.work.bodies++
            return true
        }

        @JvmStatic fun tupleConstructionAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            if (b.tokenType != DOT || s.token(b.rawTokenIndex() + 1) != NO_SPACE_LPAREN) return false
            return when (b.latestDoneMarker?.tokenType) {
                TAG_EXPR -> true
                QUALIFIED_NAME_EXPR -> {
                    // Each checked dot owns a distinct run of trivia before it.
                    var i = b.rawTokenIndex() - 1
                    var token = s.token(i)
                    while (token == TokenType.WHITE_SPACE || token == COMMENT) {
                        if (i % 128 == 0) ProgressManager.checkCanceled()
                        token = s.token(--i)
                    }
                    token == NO_SPACE_DOT_UPPER_IDENT || token == DOT_UPPER_IDENT
                }
                else -> false
            }
        }

        @JvmStatic fun recordBuilderAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            if (b.tokenType != NO_SPACE_DOT_UPPER_IDENT) return false
            val left = b.latestDoneMarker as? SyntaxTreeBuilder.Production ?: return false
            if (left.tokenType != RECORD_EXPR) return false
            val open = left.startIndex
            return s.afterGroup(open) == b.rawTokenIndex() && s.token(s.next[open]) != DOUBLE_DOT
        }

        @JvmStatic fun guardExpression(b: PsiBuilder, level: Int, expr: Parser): Boolean {
            val s = state(b)
            s.work.predicates++
            val previous = s.inMatchGuard
            s.inMatchGuard = true
            return try { expr.parse(b, level) } finally { s.inMatchGuard = previous }
        }

        @JvmStatic fun arrowAllowed(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            return !s.inMatchGuard && (b.tokenType == OP_ARROW || b.tokenType == OP_FAT_ARROW)
        }

        @JvmStatic fun missingArrowTarget(b: PsiBuilder, level: Int): Boolean {
            state(b).work.predicates++
            b.error("Expected an arrow target")
            return true
        }

        @JvmStatic fun wrongMatchSeparator(b: PsiBuilder, level: Int) =
            rejectToken(b, OP_ARROW, "Match branches require =>")

        @JvmStatic fun arrowFieldAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            return b.tokenType == LOWER_IDENT && s.token(s.next[b.rawTokenIndex()]) == NO_SPACE_DOT_LOWER_IDENT
        }

        @JvmStatic fun qualifiedTargetAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            val token = b.tokenType
            if (token != LOWER_IDENT && token != UPPER_IDENT) return false
            val segment = s.token(s.next[b.rawTokenIndex()])
            return segment == NO_SPACE_DOT_UPPER_IDENT || (token == UPPER_IDENT && segment == NO_SPACE_DOT_LOWER_IDENT)
        }

        private fun State.pipeCalleeHasOptionalField(b: PsiBuilder): Boolean {
            val callee = b.latestDoneMarker ?: return false
            if (callee.tokenType != FIELD_ACCESS_EXPR) return callee.tokenType == OPTIONAL_FIELD_ACCESS_EXPR

            // A field suffix adds only a token after its receiver. The receiver's
            // closing production is immediately before the field's closing production.
            val productions = b.productions
            var i = productions.lastIndex
            if (productions.getOrNull(i) !== callee) return false
            var field = productions[i]
            while (i > 0) {
                if (work.pipeSuffixSteps++ % 128 == 0) ProgressManager.checkCanceled()
                val receiver = productions[--i]
                if (receiver.startIndex != field.startIndex || receiver.endIndex >= field.endIndex) return false
                when (receiver.tokenType) {
                    OPTIONAL_FIELD_ACCESS_EXPR -> return true
                    FIELD_ACCESS_EXPR -> field = receiver
                    else -> return false
                }
            }
            return false
        }

        @JvmStatic fun pipeTarget(
            b: PsiBuilder, level: Int, primary: Parser, args: Parser, record: Parser, tuple: Parser,
        ): Boolean {
            val s = state(b)
            s.work.predicates++
            val start = b.tokenType
            var grouped = round(start)
            var needsMethod = when (start) {
                INT, FLOAT, SINGLE_QUOTE, STRING_START, MULTILINE_STRING_START, LBRACK, LBRACE -> true
                else -> false
            }

            var left = b.mark()
            if (!primary.parse(b, level)) {
                left.drop()
                b.error("Expected a pipe target")
                return true
            }

            // Keep one marker for the full receiver, including any grouping parentheses.
            while (true) {
                if (s.work.pipeSuffixSteps++ % 128 == 0) ProgressManager.checkCanceled()
                var directCall = false
                val suffix = when (b.tokenType) {
                    NO_SPACE_LPAREN -> {
                        if (s.pipeCalleeHasOptionalField(b)) {
                            b.error("Optional field access cannot be called directly")
                        }
                        args.parse(b, level)
                        directCall = true
                        CALL_EXPR
                    }
                    NO_SPACE_DOT_LOWER_IDENT -> {
                        b.advanceLexer()
                        if (b.tokenType == NO_SPACE_LPAREN) {
                            args.parse(b, level)
                            needsMethod = false
                            METHOD_CALL_EXPR
                        } else FIELD_ACCESS_EXPR
                    }
                    NO_SPACE_DOT_INT -> {
                        b.advanceLexer()
                        TUPLE_ACCESS_EXPR
                    }
                    NO_SPACE_DOT_QUESTION_LOWER_IDENT -> {
                        b.advanceLexer()
                        OPTIONAL_FIELD_ACCESS_EXPR
                    }
                    NO_SPACE_OP_QUESTION -> {
                        b.advanceLexer()
                        QUESTION_SUFFIX_EXPR
                    }
                    DOT -> {
                        val dot = b.rawTokenIndex()
                        val next = s.token(s.next[dot])
                        if (next == LBRACE) {
                            b.advanceLexer()
                            record.parse(b, level)
                            RECORD_CONSTRUCTION_EXPR
                        } else if (round(next)) {
                            // The final token of a grouped target is before its closing parenthesis.
                            val last = s.previousSignificant[dot]
                            val end = if (grouped && last >= 0) s.previousSignificant[last] else last
                            val isTag = when (b.latestDoneMarker?.tokenType) {
                                TAG_EXPR -> true
                                QUALIFIED_NAME_EXPR -> s.token(end).let {
                                    it == NO_SPACE_DOT_UPPER_IDENT || it == DOT_UPPER_IDENT
                                }
                                else -> false
                            }
                            val valid = next == NO_SPACE_LPAREN && isTag
                            if (!valid) rejectDotTuple(b, level)
                            b.advanceLexer()
                            tuple.parse(b, level)
                            if (valid) TUPLE_CONSTRUCTION_EXPR else INVALID_DOT_TUPLE_EXPR
                        } else break
                    }
                    NO_SPACE_DOT_UPPER_IDENT -> {
                        if (!recordBuilderAhead(b, level)) break
                        do {
                            if (s.work.pipeSuffixSteps++ % 128 == 0) ProgressManager.checkCanceled()
                            b.advanceLexer()
                        } while (b.tokenType == NO_SPACE_DOT_UPPER_IDENT)
                        RECORD_BUILDER_EXPR
                    }
                    else -> break
                }
                val nextLeft = left.precede()
                left.done(suffix)
                left = nextLeft
                grouped = false
                if (directCall && b.tokenType == NO_SPACE_OP_QUESTION) break
            }
            left.drop()
            if (needsMethod) b.error("A literal or collection pipe target needs a method call")
            return true
        }

        @JvmStatic fun countPatternPrimary(b: PsiBuilder, level: Int): Boolean {
            state(b).work.patternPrimaries++
            return true
        }

        @JvmStatic fun countPatternTagHead(b: PsiBuilder, level: Int): Boolean {
            state(b).work.patternTagHeads++
            return true
        }

        @JvmStatic fun withPatternAlternatives(b: PsiBuilder, level: Int, pattern: Parser): Boolean {
            val s = state(b)
            s.patternAlternativeScopes++
            return try { pattern.parse(b, level) } finally { s.patternAlternativeScopes-- }
        }

        @JvmStatic fun patternAlternativesAllowed(b: PsiBuilder, level: Int) = state(b).patternAlternativeScopes > 0

        @JvmStatic fun tagArguments(b: PsiBuilder, level: Int): Boolean {
            val work = state(b).work
            work.predicates++
            if (b.tokenType != NO_SPACE_LPAREN) return false
            work.tagArguments++
            return true
        }

        @JvmStatic fun countIfCondition(b: PsiBuilder, level: Int): Boolean {
            state(b).work.ifConditions++
            return true
        }

        @JvmStatic fun countIfBody(b: PsiBuilder, level: Int): Boolean {
            state(b).work.ifBodies++
            return true
        }

        @JvmStatic fun matchDeclarationAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            val token = b.tokenType ?: return false
            val start = b.rawTokenIndex()
            // Statement dispatch owns the head even if its value is missing.
            return s.dotDeclAhead(token, start, annotations = true) ||
                (token != LOWER_IDENT && token != NAMED_UNDERSCORE && token != UNDERSCORE && token != UPPER_IDENT &&
                    s.valueAhead(token, start, root = false))
        }

        @JvmStatic fun matchBranchAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            val token = b.tokenType ?: return false
            val start = b.rawTokenIndex()
            return s.matchBranchHeads.getOrPut(start) {
                val end = when {
                    token == UPPER_IDENT -> {
                        val tail = s.tagHeadEnd(start, allowLower = true)
                        s.appliedPatternEnd(tail) ?: tail
                    }
                    token == KW_VAR && s.token(s.next[start]) == LOWER_IDENT -> s.next[s.next[start]]
                    token == INT || token == FLOAT || token == SINGLE_QUOTE -> s.tagHeadEnd(start)
                    closingToken(token) != null -> s.afterGroup(start)
                    else -> s.next[start]
                }
                // An expression starter alone is not a boundary. A separator, guard, or
                // pattern suffix after the head indicates a following branch.
                when (s.token(end)) {
                    OP_FAT_ARROW, OP_ARROW, KW_IF, OP_BAR, KW_AS -> true
                    else -> false
                }
            }
        }

        @JvmStatic fun skipMatchSubjectJunk(b: PsiBuilder, level: Int, stop: Parser): Boolean {
            if (b.eof() || atOperandStop(b, level) || stop.parse(b, level)) return true
            val junk = b.mark()
            val s = state(b)
            do {
                // A closer inside a balanced junk group does not end this match.
                val start = b.rawTokenIndex()
                val end = if (s.closer[start] >= 0) s.afterGroup(start) else s.next[start]
                do {
                    if (s.work.matchSubjectSkipSteps++ % 128 == 0) ProgressManager.checkCanceled()
                    b.advanceLexer()
                } while (!b.eof() && b.rawTokenIndex() < end)
            } while (!b.eof() && !stop.parse(b, level))
            junk.error("Unexpected token in match subject")
            return true
        }

        @JvmStatic fun countStringEntry(b: PsiBuilder, level: Int): Boolean {
            state(b).work.stringEntries++
            return true
        }

        @JvmStatic fun recoverInterpolation(b: PsiBuilder, level: Int, body: Parser): Boolean {
            val s = state(b)
            s.work.predicates++
            if (b.tokenType != OPEN_STRING_INTERPOLATION) return false
            val end = s.closer[b.rawTokenIndex()]
            val payload = if (end < 0) b else InterpolationBuilder(b as Builder, end, s.work)
            if (!body.parse(payload, level)) return false
            // Keep the parsed expression. Only skip the tail up to the indexed closer.
            if (!b.eof() && b.rawTokenIndex() < end) {
                skipInterpolationTail(b, s, end, "Expected '}' to close the string interpolation")
            }
            return true
        }

        @JvmStatic fun patternCapture(b: PsiBuilder, level: Int): Boolean {
            if (b.tokenType != OPEN_STRING_INTERPOLATION) return false
            val s = state(b)
            val start = b.rawTokenIndex()
            val end = s.closer[start]
            b.advanceLexer()
            val name = s.next[start]
            when (s.token(name)) {
                LOWER_IDENT, NAMED_UNDERSCORE, UNDERSCORE -> if (s.next[name] == end) {
                    b.advanceLexer()
                    return true
                }
            }
            skipInterpolationTail(b, s, end, "Expected one capture name or '_'")
            return true
        }

        private fun skipInterpolationTail(b: PsiBuilder, s: State, end: Int, message: String) {
            val tail = b.mark()
            while (!b.eof() && b.rawTokenIndex() < end) {
                if (s.work.interpolationSkipSteps++ % 128 == 0) ProgressManager.checkCanceled()
                b.advanceLexer()
            }
            tail.error(message)
        }

        @JvmStatic fun rootValueAhead(b: PsiBuilder, level: Int) = valueAhead(b, true)
        @JvmStatic fun blockValueAhead(b: PsiBuilder, level: Int) = valueAhead(b, false)

        private fun valueAhead(b: PsiBuilder, root: Boolean): Boolean {
            val s = state(b)
            s.work.predicates++
            return s.valueAhead(b.tokenType, b.rawTokenIndex(), root)
        }

        private fun State.valueAhead(t: IElementType?, start: Int, root: Boolean): Boolean {
            val end = when (t) {
                LOWER_IDENT, NAMED_UNDERSCORE, UNDERSCORE -> next[start]
                LPAREN, LBRACE -> afterGroup(start)
                NO_SPACE_LPAREN, LBRACK, STRING_START -> if (root) return false else afterGroup(start)
                INT, FLOAT, SINGLE_QUOTE -> if (root) return false else next[start]
                UPPER_IDENT -> return appliedDeclarationAhead(start)
                else -> return false
            }
            val operator = token(end)
            if ((t == LBRACK || t == STRING_START) && operator == KW_AS &&
                token(next[end]) == LOWER_IDENT) return token(next[next[end]]) == OP_ASSIGN
            return operator == OP_ASSIGN
        }

        // The same head can be checked while recovering out of several open groups.
        private fun State.appliedDeclarationAhead(start: Int): Boolean = appliedDeclarations.getOrPut(start) {
            val end = appliedPatternEnd(tagHeadEnd(start))
            end != null && token(end) == OP_ASSIGN
        }

        private fun State.tagHeadEnd(start: Int, allowLower: Boolean = false): Int {
            var end = next[start]
            var steps = 0
            while (true) {
                val token = token(end)
                if (token != NO_SPACE_DOT_UPPER_IDENT && !(allowLower && token == NO_SPACE_DOT_LOWER_IDENT)) return end
                if (steps++ % 128 == 0) ProgressManager.checkCanceled()
                end = next[end]
            }
        }

        private fun State.appliedPatternEnd(tail: Int): Int? =
            when (token(tail)) {
                NO_SPACE_LPAREN -> afterGroup(tail)
                DOT -> nominalBacking(tail)?.let(::afterGroup)
                else -> null
            }

        @JvmStatic fun whereAliasAhead(b: PsiBuilder, level: Int): Boolean =
            state(b).whereAliasDeclarationAhead(b.rawTokenIndex())

        private fun State.whereAliasDeclarationAhead(start: Int): Boolean = whereAliasDeclarations.getOrPut(start) {
            val name = next[start]
            val segment = token(name)
            if (segment != NO_SPACE_DOT_UPPER_IDENT && segment != DOT_UPPER_IDENT) return@getOrPut false
            val tail = next[name]
            val token = token(tail)
            if (round(token)) token(afterGroup(tail)) == OP_COLON else token == OP_COLON
        }

        @JvmStatic fun countTypeGroup(b: PsiBuilder, level: Int): Boolean {
            state(b).work.typeGroups++
            return true
        }

        @JvmStatic fun countTagUnionMember(b: PsiBuilder, level: Int): Boolean {
            state(b).work.tagUnionMembers++
            return true
        }

        @JvmStatic fun typeElements(b: PsiBuilder, level: Int, elements: Parser): Boolean {
            val s = state(b)
            val previous = s.typeElementsStart
            s.typeElementsStart = b.rawTokenIndex()
            return try { operandGroup(b, level, elements) } finally { s.typeElementsStart = previous }
        }

        @JvmStatic fun outerTypeCloser(b: PsiBuilder, level: Int): Boolean {
            val token = b.tokenType
            if (token != RBRACK && token != RBRACE && token != RPAREN) return false
            val s = state(b)
            s.work.lookaheadSteps++
            return s.opener[b.rawTokenIndex()] < s.typeElementsStart
        }

        @JvmStatic fun countWhereConstraint(b: PsiBuilder, level: Int): Boolean {
            state(b).work.whereConstraints++
            return true
        }

        @JvmStatic fun whereConstraints(b: PsiBuilder, level: Int, elements: Parser): Boolean {
            val s = state(b)
            s.work.predicates++
            val previous = s.whereConstraintsStart
            s.whereConstraintsStart = b.rawTokenIndex()
            return try { operandGroup(b, level, elements) } finally { s.whereConstraintsStart = previous }
        }

        @JvmStatic fun outerWhereCloser(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            s.work.predicates++
            val token = b.tokenType
            if (token != RBRACK && token != RBRACE && token != RPAREN) return false
            // Leave an enclosing delimiter to its caller, but recover past a closer inside the list.
            s.work.lookaheadSteps++
            return s.opener[b.rawTokenIndex()] < s.whereConstraintsStart
        }

        @JvmStatic fun whereMethodAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            return dottedLower(s.token(s.next[b.rawTokenIndex()]))
        }

        @JvmStatic fun whereMethodConstraintAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            if (s.whereConstraintsStart < 0 || b.tokenType != LOWER_IDENT) return false
            val segment = s.next[b.rawTokenIndex()]
            return dottedLower(s.token(segment)) && s.token(s.next[segment]) == OP_COLON
        }

        private fun dottedLower(token: IElementType?) = token == NO_SPACE_DOT_LOWER_IDENT || token == DOT_LOWER_IDENT

        @JvmStatic fun whereFnComma(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            val before = s.work.lookaheadSteps
            try {
                val name = s.next[b.rawTokenIndex()]
                val token = s.token(name)
                if (!typeStart(token) || s.typeDeclAhead(token, name)) return false
                if (token != LOWER_IDENT) return true
                val segment = s.next[name]
                return when (s.token(segment)) {
                    OP_COLON, OP_ASSIGN -> false
                    NO_SPACE_DOT_LOWER_IDENT, DOT_LOWER_IDENT, NO_SPACE_DOT_UPPER_IDENT, DOT_UPPER_IDENT ->
                        s.token(s.next[segment]) != OP_COLON
                    else -> true
                }
            } finally {
                s.work.arrowLookaheadSteps += s.work.lookaheadSteps - before
            }
        }

        @JvmStatic fun missingAnnotationType(b: PsiBuilder, level: Int, allowed: Parser): Boolean =
            missingTypeBeforeBoundary(b, level, allowed, "Expected a type")

        @JvmStatic fun missingFunctionResult(b: PsiBuilder, level: Int, allowed: Parser): Boolean =
            missingTypeBeforeBoundary(b, level, allowed, "Expected a function result type")

        private fun missingTypeBeforeBoundary(b: PsiBuilder, level: Int, allowed: Parser, message: String): Boolean {
            if (allowed.parse(b, level)) return false
            b.error(message)
            return true
        }

        @JvmStatic fun zeroArgArrowAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            val index = b.rawTokenIndex()
            return round(s.arrowToken(index)) && s.zeroArgArrow(index) != null
        }

        private fun State.zeroArgArrow(open: Int): Int? {
            val close = next[open]
            if (arrowToken(close) != RPAREN) return null
            val arrow = next[close]
            return arrow.takeIf { isTypeArrow(arrowToken(it)) }
        }

        private fun isTypeArrow(token: IElementType?) = token == OP_ARROW || token == OP_FAT_ARROW

        @JvmStatic fun typeFnCommasAhead(b: PsiBuilder, level: Int) = fnCommasAhead(b, tuple = false)
        @JvmStatic fun tupleFnCommasAhead(b: PsiBuilder, level: Int) = fnCommasAhead(b, tuple = true)

        // Cache each comma in a visited suffix. Nested groups are single index jumps.
        private fun fnCommasAhead(b: PsiBuilder, tuple: Boolean): Boolean {
            val s = state(b)
            var comma = b.rawTokenIndex()
            val visited = ArrayList<Int>()
            var arrow: Boolean
            while (true) {
                // A round group can take an arrow immediately after a trailing comma.
                val key = if (tuple) comma.inv() else comma
                val cached = s.typeCommaArrows[key]
                if (cached != null) {
                    arrow = cached
                    break
                }
                visited.add(key)
                val start = s.next[comma]
                val token = s.arrowToken(start)
                if (tuple && isTypeArrow(token)) {
                    arrow = true
                    break
                }
                val tail = s.typePrimaryEnd(start, token)
                val following = tail?.let(s::arrowToken)
                if (tail == null || following != COMMA) {
                    arrow = isTypeArrow(following)
                    break
                }
                comma = tail
            }
            visited.forEach { s.typeCommaArrows[it] = arrow }
            return arrow
        }

        private fun State.typePrimaryEnd(start: Int, first: IElementType?): Int? {
            var i = start
            var token = first
            while (round(token)) {
                val arrow = zeroArgArrow(i) ?: return afterGroup(i)
                i = next[arrow]
                token = arrowToken(i)
            }
            return when (token) {
                LBRACE, LBRACK -> afterGroup(i)
                UNDERSCORE, NAMED_UNDERSCORE -> next[i]
                LOWER_IDENT, UPPER_IDENT -> {
                    var tail = next[i]
                    var segment = arrowToken(tail)
                    while (segment == NO_SPACE_DOT_LOWER_IDENT || segment == NO_SPACE_DOT_UPPER_IDENT) {
                        tail = next[tail]
                        segment = arrowToken(tail)
                    }
                    if ((token == UPPER_IDENT || tail != next[i]) && segment == NO_SPACE_LPAREN) afterGroup(tail)
                    else tail
                }
                else -> null
            }
        }

        @JvmStatic fun rootTypeAhead(b: PsiBuilder, level: Int) = typeAhead(b, false)
        @JvmStatic fun blockTypeAhead(b: PsiBuilder, level: Int) = typeAhead(b, true)

        private fun typeAhead(b: PsiBuilder, block: Boolean): Boolean {
            val s = state(b)
            s.work.predicates++
            return b.tokenType == UPPER_IDENT && s.typeHeaderAhead(b.rawTokenIndex(), requireTypeStart = block)
        }

        private fun State.typeHeaderAhead(name: Int, requireTypeStart: Boolean): Boolean {
            var i = next[name]
            var operator = token(i)
            if (round(operator)) {
                i = afterGroup(i)
                operator = token(i)
            }
            if (operator != OP_COLON && operator != OP_COLON_EQUAL && operator != OP_DOUBLE_COLON) return false
            return !requireTypeStart || typeStartAfter(i)
        }

        private fun State.typeStartAfter(operator: Int): Boolean = typeStart(token(next[operator]))

        private fun typeStart(token: IElementType?): Boolean = round(token) || when (token) {
            LOWER_IDENT, UPPER_IDENT, LBRACK, LBRACE, UNDERSCORE, NAMED_UNDERSCORE -> true
            else -> false
        }

        @JvmStatic fun countRecordField(b: PsiBuilder, level: Int): Boolean {
            state(b).work.recordFields++
            return true
        }

        @JvmStatic fun withRecordFieldType(b: PsiBuilder, level: Int, type: Parser): Boolean {
            val s = state(b)
            val previous = s.inRecordFieldType
            s.inRecordFieldType = true
            return try { type.parse(b, level) } finally { s.inRecordFieldType = previous }
        }

        @JvmStatic fun recordDefaultExpr(b: PsiBuilder, level: Int, expr: Parser): Boolean {
            val s = state(b)
            val previous = s.inRecordDefault
            s.inRecordDefault = true
            return try { expr.parse(b, level) } finally { s.inRecordDefault = previous }
        }

        // Recursive operands of a default can start at the next type declaration.
        @JvmStatic fun recordDefaultTypeDeclAhead(b: PsiBuilder, level: Int): Boolean =
            state(b).inRecordDefault && rootTypeAhead(b, level)

        @JvmStatic fun recordFieldTypeBoundary(b: PsiBuilder, level: Int): Boolean =
            state(b).inRecordFieldType && (recordTypeFieldAhead(b, level) || rootTypeAhead(b, level))

        @JvmStatic fun recordTypeFieldAhead(b: PsiBuilder, level: Int): Boolean {
            val head = b.tokenType
            return state(b).recordTypeFieldAhead(head, b.rawTokenIndex())
        }

        private fun State.recordTypeFieldAhead(head: IElementType?, start: Int, paddingQuestion: Boolean = true): Boolean {
            if (head != LOWER_IDENT && head != UNDERSCORE && head != NAMED_UNDERSCORE) return false
            val mark = next[start]
            val token = token(mark)
            return token == OP_COLON || (isFieldQuestion(token) && (paddingQuestion || head == LOWER_IDENT) &&
                token(next[mark]) == OP_COLON)
        }

        private fun isFieldQuestion(token: IElementType?) = token == OP_QUESTION || token == NO_SPACE_OP_QUESTION

        @JvmStatic fun rejectPaddingQuestion(b: PsiBuilder, level: Int): Boolean {
            val token = b.tokenType ?: return false
            return isFieldQuestion(token) && rejectToken(b, token, "A padding field cannot be optional")
        }

        @JvmStatic fun recordUnsetAhead(b: PsiBuilder, level: Int): Boolean {
            if (b.tokenType != UNDERSCORE) return false
            val s = state(b)
            val next = s.token(s.next[b.rawTokenIndex()])
            return next == COMMA || next == RBRACE
        }

        @JvmStatic fun rejectRecordUnderscore(b: PsiBuilder, level: Int) =
            rejectToken(b, UNDERSCORE, "Expected a record expression")

        @JvmStatic fun rejectInvalidRecordUnset(b: PsiBuilder, level: Int): Boolean {
            val junk = b.mark()
            val s = state(b)
            s.work.invalidUnsetSkipSteps++
            b.advanceLexer()
            var afterOperand = true // The leading underscore is an operand.
            while (!b.eof()) {
                val start = b.rawTokenIndex()
                val token = b.tokenType
                if (s.invalidUnsetEnd(token, start) || afterOperand && token == LOWER_IDENT && s.punAhead(start)) break
                // Ignore commas and field heads inside balanced junk such as a call.
                val grouped = s.closer[start] >= 0
                val end = if (grouped) s.afterGroup(start) else s.next[start]
                afterOperand = grouped || when (token) {
                    LOWER_IDENT, UPPER_IDENT, NAMED_UNDERSCORE, INT, FLOAT, SINGLE_QUOTE,
                    STRING_PART, NO_SPACE_OP_QUESTION, DOT_LOWER_IDENT, NO_SPACE_DOT_LOWER_IDENT,
                    DOT_UPPER_IDENT, NO_SPACE_DOT_UPPER_IDENT, DOT_INT, NO_SPACE_DOT_INT,
                    DOT_QUESTION_LOWER_IDENT, NO_SPACE_DOT_QUESTION_LOWER_IDENT -> true
                    else -> false
                }
                do {
                    ProgressManager.checkCanceled()
                    s.work.invalidUnsetSkipSteps++
                    b.advanceLexer()
                } while (!b.eof() && b.rawTokenIndex() < end)
            }
            junk.error("Expected a record expression")
            return true
        }

        // Matches statementKeyword in Roc.bnf.
        private val statementKeywords = TokenSet.create(
            KW_IMPORT, KW_VAR, KW_DBG, KW_EXPECT, KW_FOR, KW_FOR_BANG, KW_WHILE, KW_RETURN, KW_BREAK, KW_CRASH,
        )

        private fun State.invalidUnsetEnd(token: IElementType?, start: Int): Boolean =
            token == null || token == COMMA || isCloser(token) || namedFieldAhead(token, start) ||
                !recordHasCloser && (token in statementKeywords || typeDeclAhead(token, start))

        // Roc has no call by juxtaposition. A name after an operand can start a punned field.
        private fun State.punAhead(name: Int): Boolean {
            val tail = next[name]
            val token = token(tail)
            return token == LOWER_IDENT || invalidUnsetEnd(token, tail)
        }

        @JvmStatic fun recordNamedFieldAhead(b: PsiBuilder, level: Int): Boolean =
            state(b).namedFieldAhead(b.tokenType, b.rawTokenIndex())

        private fun State.namedFieldAhead(head: IElementType?, start: Int): Boolean =
            head == LOWER_IDENT && token(next[start]) == OP_COLON

        @JvmStatic fun restBeforeRecordField(b: PsiBuilder, level: Int): Boolean {
            if (b.tokenType != DOUBLE_DOT) return false
            val s = state(b)
            val start = s.next[b.rawTokenIndex()]
            val head = s.token(start)
            return head == DOUBLE_DOT || s.namedFieldAhead(head, start)
        }

        @JvmStatic fun requiresEntryAhead(b: PsiBuilder, level: Int): Boolean {
            val s = state(b)
            val index = b.rawTokenIndex()
            return when (b.tokenType) {
                LOWER_IDENT -> s.token(s.next[index]) == OP_COLON
                LBRACK -> s.token(s.afterGroup(index)) == KW_FOR
                else -> false
            }
        }

        @JvmStatic fun missingRecordComma(b: PsiBuilder, level: Int): Boolean {
            state(b).work.predicates++
            b.error("Expected ',' in the record")
            return true
        }

        @JvmStatic fun wrongFieldSeparator(b: PsiBuilder, level: Int) =
            rejectToken(b, OP_ASSIGN, "Expected ':' as the record field separator")

        @JvmStatic fun wrongRootHead(b: PsiBuilder, level: Int) =
            rejectToken(b, UPPER_IDENT, "Expected a type declaration or an applied tag destructure")

        @JvmStatic fun rejectRestName(b: PsiBuilder, level: Int): Boolean = when (val token = b.tokenType) {
            LOWER_IDENT, NAMED_UNDERSCORE -> rejectToken(b, token, "A rest alias needs 'as'")
            else -> false
        }

        @JvmStatic fun rejectRestWildcard(b: PsiBuilder, level: Int) =
            rejectToken(b, UNDERSCORE, "A rest alias needs a name")

        @JvmStatic fun rejectVarPatternName(b: PsiBuilder, level: Int): Boolean = when (val token = b.tokenType) {
            UNDERSCORE, NAMED_UNDERSCORE -> rejectToken(b, token, "A var pattern needs a lowercase name")
            else -> false
        }

        private fun rejectToken(b: PsiBuilder, token: IElementType, message: String): Boolean {
            state(b).work.predicates++
            if (b.tokenType != token) return false
            val wrong = b.mark()
            b.advanceLexer()
            wrong.error(message)
            return true
        }
    }
}
