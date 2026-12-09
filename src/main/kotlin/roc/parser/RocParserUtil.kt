package org.roc.community.roc.parser

import com.intellij.lang.PsiBuilder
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
        var bodies = 0
        var tagArguments = 0
        lateinit var scans: IntArray
    }

    private class State(val beforeBrace: ((PsiBuilder) -> Unit)?) {
        val work = Work()
        val tokens = ArrayList<IElementType>()
        lateinit var next: IntArray
        lateinit var closer: IntArray
        lateinit var decisions: Array<Boolean?>
        var specialEntry = -1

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
            if (b.tokenType != UPPER_IDENT) return false
            var i = s.next[b.rawTokenIndex()]
            if (round(s.token(i))) i = s.afterGroup(i)
            val t = s.token(i)
            if (t != OP_COLON && t != OP_COLON_EQUAL && t != OP_DOUBLE_COLON) return false
            val start = s.token(s.next[i])
            return !block || round(start) || when (start) {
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
