package org.roc.community.roc.parser

import com.intellij.lang.PsiBuilder
import com.intellij.lang.SyntaxTreeBuilder
import com.intellij.lang.parser.GeneratedParserUtilBase
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.util.Key
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import org.roc.community.roc.psi.RocTypes.*

class RocParserUtil : GeneratedParserUtilBase() {
    internal class Work {
        var indexReads = 0
        var scanSteps = 0
        var predicates = 0
        var lookaheadSteps = 0
        var bodies = 0
        var tagArguments = 0
        lateinit var scans: IntArray
    }

    private class RecordRecovery(var stop: Int = -1)

    private class State(val beforeBrace: ((PsiBuilder) -> Unit)?) {
        val work = Work()
        val tokens = ArrayList<IElementType>()
        lateinit var next: IntArray
        lateinit var closer: IntArray
        lateinit var decisions: Array<Boolean?>
        var specialEntry = -1
        var recordRecovery: RecordRecovery? = null

        fun index(builder: PsiBuilder) {
            val start = builder.rawTokenIndex()
            while (true) {
                if (work.indexReads++ % 128 == 0) ProgressManager.checkCanceled()
                tokens.add(builder.rawLookup(tokens.size - start) ?: break)
            }
            next = IntArray(tokens.size)
            closer = IntArray(tokens.size)
            decisions = arrayOfNulls(tokens.size)
            work.scans = IntArray(tokens.size)
            val stack = IntArray(tokens.size)
            var depth = 0
            var previous = -1
            for ((i, token) in tokens.withIndex()) {
                if (i % 128 == 0) ProgressManager.checkCanceled()
                next[i] = tokens.size
                closer[i] = -1
                if (token == TokenType.WHITE_SPACE || token == COMMENT) continue
                if (previous >= 0) next[previous] = i
                previous = i
                if (closingToken(token) != null) stack[depth++] = i
                else if (isCloser(token)) {
                    if (depth > 0 && closingToken(tokens[stack[depth - 1]]) == token) closer[stack[--depth]] = i
                    else depth = 0
                }
            }
        }

        fun afterGroup(i: Int): Int = if (closer[i] < 0) tokens.size else next[closer[i]]
        fun token(i: Int): IElementType? = tokens.getOrNull(i)

        fun lookaheadToken(i: Int): IElementType? {
            work.lookaheadSteps++
            return token(i)
        }

        fun scan(open: Int, colon: Boolean, start: Int): Boolean {
            work.scans[open]++
            var pending = false
            var lambda = false
            var i = start
            while (i < tokens.size) {
                if (work.scanSteps++ % 128 == 0) ProgressManager.checkCanceled()
                val t = tokens[i]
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
                    t == LOWER_IDENT && token(next[i]) == OP_ASSIGN && (colon || pending) -> return pending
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
                    when (s.token(separator)) {
                        COMMA -> true
                        RBRACE -> s.specialEntry == i
                        OP_COLON, OP_ASSIGN -> s.decisions[i] ?: s.scan(i, s.token(separator) == OP_COLON,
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
            s.recordRecovery = when {
                s.closer[b.rawTokenIndex()] >= 0 -> null
                previous != null -> previous
                construction -> RecordRecovery()
                else -> null
            }
            return try { body.parse(b, level) } finally { s.recordRecovery = previous }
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

        @JvmStatic fun recordValue(b: PsiBuilder, level: Int, expr: Parser): Boolean =
            recordOperandMissing(b, "Expected a record field value") || braceEntry(b, level, expr)

        @JvmStatic fun missingRecordExtensionValue(b: PsiBuilder, level: Int): Boolean =
            recordOperandMissing(b, "Expected a record extension value")

        private fun recordOperandMissing(b: PsiBuilder, message: String): Boolean {
            val s = state(b)
            s.work.predicates++
            val recovery = s.recordRecovery ?: return false
            val token = b.tokenType
            val name = b.rawTokenIndex()
            if (!s.dotDeclAhead(token, name, annotations = true)) return false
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
                when (lookaheadToken(operator)) {
                    OP_ASSIGN -> true
                    OP_COLON -> annotations && token != UNDERSCORE && typeStartAfter(operator)
                    else -> false
                }
            }
            UPPER_IDENT -> typeHeaderAhead(name, requireTypeStart = true)
            else -> false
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
            if (b.tokenType != DOT || b.rawLookup(1) != NO_SPACE_LPAREN) return false
            return when (b.latestDoneMarker?.tokenType) {
                TAG_EXPR -> true
                QUALIFIED_NAME_EXPR -> {
                    // Each checked dot owns a distinct run of trivia before it.
                    var i = b.rawTokenIndex() - 1
                    var token = s.lookaheadToken(i)
                    while (token == TokenType.WHITE_SPACE || token == COMMENT) {
                        if (i % 128 == 0) ProgressManager.checkCanceled()
                        token = s.lookaheadToken(--i)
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

        @JvmStatic fun tagArguments(b: PsiBuilder, level: Int): Boolean {
            val work = state(b).work
            work.predicates++
            if (b.tokenType != NO_SPACE_LPAREN) return false
            work.tagArguments++
            return true
        }

        @JvmStatic fun recoverInterpolation(b: PsiBuilder, level: Int, body: Parser): Boolean {
            val s = state(b)
            s.work.predicates++
            if (b.tokenType != OPEN_STRING_INTERPOLATION) return false
            val end = s.closer[b.rawTokenIndex()]
            if (!body.parse(b, level)) return false
            // Keep the parsed expression. Only skip the tail up to the indexed closer.
            if (!b.eof() && b.rawTokenIndex() < end) {
                val tail = b.mark()
                var steps = 0
                while (!b.eof() && b.rawTokenIndex() < end) {
                    if (steps++ % 128 == 0) ProgressManager.checkCanceled()
                    b.advanceLexer()
                }
                tail.error("Expected '}' to close the string interpolation")
            }
            return true
        }

        @JvmStatic fun rootValueAhead(b: PsiBuilder, level: Int) = valueAhead(b, true)
        @JvmStatic fun blockValueAhead(b: PsiBuilder, level: Int) = valueAhead(b, false)

        private fun valueAhead(b: PsiBuilder, root: Boolean): Boolean {
            val s = state(b)
            s.work.predicates++
            val t = b.tokenType ?: return false
            var i = b.rawTokenIndex()
            i = when (t) {
                LOWER_IDENT, NAMED_UNDERSCORE, UNDERSCORE -> s.next[i]
                LPAREN, LBRACE -> s.afterGroup(i)
                NO_SPACE_LPAREN, LBRACK, STRING_START -> if (root) return false else s.afterGroup(i)
                INT, FLOAT, SINGLE_QUOTE -> if (root) return false else s.next[i]
                UPPER_IDENT -> {
                    var p = s.next[i]
                    var steps = 0
                    while (s.token(p) == NO_SPACE_DOT_UPPER_IDENT) {
                        if (steps++ % 128 == 0) ProgressManager.checkCanceled()
                        p = s.next[p]
                    }
                    if (s.token(p) != NO_SPACE_LPAREN) return false
                    s.afterGroup(p)
                }
                else -> return false
            }
            if ((t == LBRACK || t == STRING_START) && s.token(i) == KW_AS &&
                s.token(s.next[i]) == LOWER_IDENT) i = s.next[s.next[i]]
            return s.token(i) == OP_ASSIGN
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
            var operator = lookaheadToken(i)
            if (round(operator)) {
                i = afterGroup(i)
                operator = lookaheadToken(i)
            }
            if (operator != OP_COLON && operator != OP_COLON_EQUAL && operator != OP_DOUBLE_COLON) return false
            return !requireTypeStart || typeStartAfter(i)
        }

        private fun State.typeStartAfter(operator: Int): Boolean {
            val start = lookaheadToken(next[operator])
            return round(start) || when (start) {
                LOWER_IDENT, UPPER_IDENT, LBRACK, LBRACE, UNDERSCORE, NAMED_UNDERSCORE -> true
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
