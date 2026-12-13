package org.roc.community.roc.lexer;

import com.intellij.lexer.FlexLexer;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.TokenType;
import static org.roc.community.roc.psi.RocTypes.*;

%%

// Token rules follow Roc's tokenize.zig.
%class RocLexer
%implements FlexLexer
%unicode
%function scanToken
%type IElementType

%{
  private static final int STR_SINGLE = 0;
  private static final int STR_MULTI = 1;
  private static final int BRACE_SINGLE = 2;
  private static final int BRACE_MULTI = 3;
  private final java.util.ArrayDeque<Integer> interpStack = new java.util.ArrayDeque<>();

  // The code states encode all context for whitespace-sensitive tokens.
  // Interpolation states are nonzero because they also need the live brace stack.
  public IElementType advance() throws java.io.IOException {
    int state = yystate();
    if (state == YYINITIAL || state == AFTER_EXPR || state == AFTER_TOKEN) interpStack.clear();
    return scanToken();
  }

  private boolean sawSpace() {
    return yystate() == YYINITIAL || yystate() == INTERP_SPACE;
  }

  private void codeState(boolean space, boolean endsExpr) {
    if (interpStack.isEmpty()) yybegin(space ? YYINITIAL : endsExpr ? AFTER_EXPR : AFTER_TOKEN);
    else yybegin(space ? INTERP_SPACE : endsExpr ? INTERP_EXPR : INTERP_TOKEN);
  }

  // tokenize.zig:327 canEndExpression
  private boolean canEndExpr(IElementType t) {
    return t == LOWER_IDENT || t == UPPER_IDENT || t == NAMED_UNDERSCORE || t == OPAQUE_NAME
        || t == INT || t == FLOAT || t == DEPRECATED_NUMBER_SUFFIX || t == MALFORMED_NUMBER
        || t == RPAREN || t == RBRACK || t == RBRACE || t == CLOSE_STRING_INTERPOLATION
        || t == TRIPLE_DOT || t == STRING_END || t == SINGLE_QUOTE
        || t == DOT_INT || t == DOT_LOWER_IDENT || t == DOT_UPPER_IDENT
        || t == NO_SPACE_DOT_INT || t == NO_SPACE_DOT_LOWER_IDENT || t == NO_SPACE_DOT_UPPER_IDENT
        || t == DOT_QUESTION_LOWER_IDENT || t == NO_SPACE_DOT_QUESTION_LOWER_IDENT
        || t == MALFORMED_DOT_QUESTION_IDENT || t == MALFORMED_NO_SPACE_DOT_QUESTION_IDENT;
  }

  private IElementType tok(IElementType type) {
    codeState(false, canEndExpr(type));
    return type;
  }

  private IElementType trivia(IElementType type) {
    codeState(true, false);
    return type;
  }

  // The scanner extends the current JFlex match from its end, within the active buffer.
  private char peek(int offset) {
    int pos = zzMarkedPos + offset;
    return pos < zzEndRead ? zzBuffer.charAt(pos) : '\0';
  }

  private static boolean isDigit(char c) { return c >= '0' && c <= '9'; }
  private static boolean isExponent(char c) { return c == 'e' || c == 'E'; }
  private static boolean isNameStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == '$' || c >= 0x80;
  }

  // tokenize.zig:1575 minus, with an arrow matched by JFlex before this action.
  private IElementType minus() {
    if (zzMarkedPos == zzEndRead) return tok(OP_UNARY_MINUS);
    if (yystate() == AFTER_EXPR || yystate() == INTERP_EXPR) return tok(OP_BINARY_MINUS);
    char n = peek(0);
    if (isDigit(n)) return number();
    boolean operand = isNameStart(n) || n == '(' || (n == '.' && peek(1) == '.' && peek(2) == '.');
    return tok(operand ? OP_UNARY_MINUS : OP_BINARY_MINUS);
  }

  private boolean digits(int radix) {
    boolean found = false;
    while (true) {
      char c = peek(0);
      if (c != '_') {
        if (c >= 0x80 || Character.digit(c, radix) < 0) return found;
        found = true;
      }
      zzMarkedPos++;
    }
  }

  // tokenize.zig:877-1031. Both the unsigned and signed paths are at the first
  // digit (the unsigned JFlex rule has already matched it).
  private IElementType number() {
    if (zzBuffer.charAt(zzStartRead) != '-') zzMarkedPos--;
    char first = peek(0);
    zzMarkedPos++;
    IElementType type = INT;
    boolean leadingZero = false;
    if (first == '0') {
      char prefix = peek(0);
      int radix = switch (prefix) {
        case 'x', 'X' -> 16;
        case 'o', 'O' -> 8;
        case 'b', 'B' -> 2;
        default -> 0;
      };
      if (radix != 0) {
        zzMarkedPos++;
        boolean hasDigits = digits(radix);
        return numberSuffix(hasDigits && Character.isLowerCase(prefix) ? INT : MALFORMED_NUMBER);
      }
      while (peek(0) == '_') zzMarkedPos++;
      leadingZero = isDigit(peek(0));
      if (!leadingZero && peek(0) != '.') return numberSuffix(INT);
    }
    digits(10);
    if (peek(0) == '.' && (isDigit(peek(1)) || isExponent(peek(1)))) {
      zzMarkedPos++;
      digits(10);
      type = FLOAT;
    }
    if (isExponent(peek(0))) {
      zzMarkedPos++;
      if (peek(0) == '+' || peek(0) == '-') zzMarkedPos++;
      type = digits(10) ? FLOAT : MALFORMED_NUMBER;
    }
    // Keep the whole number, including any fraction, exponent and suffix, as one rejected token.
    return numberSuffix(leadingZero ? MALFORMED_NUMBER : type);
  }

  private IElementType numberSuffix(IElementType type) {
    if (!isNameStart(peek(0)) && !isDigit(peek(0))) return tok(type);
    int start = zzMarkedPos++;
    while (isNameStart(peek(0)) || isDigit(peek(0)) || peek(0) == '!') zzMarkedPos++;
    if (type == MALFORMED_NUMBER || type == DOT_INT || type == NO_SPACE_DOT_INT) return tok(MALFORMED_NUMBER);
    // Keep the entire spelling as one token, as the reference does. A separate
    // kind lets the grammar report the deprecated spelling at that token.
    String suffix = zzBuffer.subSequence(start, zzMarkedPos).toString();
    return tok(switch (suffix) {
      case "i8", "i16", "i32", "i64", "i128", "u8", "u16", "u32", "u64", "u128",
          "f32", "f64", "dec" -> DEPRECATED_NUMBER_SUFFIX;
      default -> MALFORMED_NUMBER;
    });
  }

  private IElementType openString(int state, IElementType type) {
    yybegin(state);
    return type;
  }

  private IElementType openInterpolation(int kind) {
    interpStack.push(kind);
    return tok(OPEN_STRING_INTERPOLATION);
  }

  private IElementType openCurly() {
    if (!interpStack.isEmpty()) {
      int top = interpStack.peek();
      interpStack.push(top == STR_SINGLE || top == BRACE_SINGLE ? BRACE_SINGLE : BRACE_MULTI);
    }
    return tok(LBRACE);
  }

  // A quote followed only by horizontal space and EOL cannot open a single-line string.
  // If it follows this brace and a plain string tail, keep it as the containing quote.
  private boolean orphanStringEndAhead() {
    int i = 0;
    while (true) {
      char c = peek(i);
      if (c == '"') break;
      if (!(isNameStart(c) && c != '$' || isDigit(c) || c == ' ' || c == '\t')) return false;
      i++;
    }
    char c;
    do { c = peek(++i); } while (c == ' ' || c == '\t');
    return zzMarkedPos + i == zzEndRead || c == '\n' || (c == '\r' && peek(i + 1) == '\n');
  }

  private IElementType closeCurly() {
    if (!interpStack.isEmpty()) {
      int top = interpStack.pop();
      if (top == BRACE_SINGLE && orphanStringEndAhead()) {
        do { top = interpStack.pop(); } while (top == BRACE_SINGLE);
      }
      if (top == STR_SINGLE || top == STR_MULTI) {
        yybegin(top == STR_MULTI ? IN_MULTILINE_STRING : IN_STRING);
        return CLOSE_STRING_INTERPOLATION;
      }
    }
    return tok(RBRACE);
  }
%}

// ---- whitespace / comment ----
EOL          = \r\n | \n | \r
WHITE_SPACE  = [ \t\r\n]+
ASCII_CONTROL = [\u0000-\u0008\u000B\u000C\u000E-\u001F]
LINE_COMMENT = "#" [^\r\n]*

// ---- identifiers (Roc idents allow ! and $) ----
LOWER_IDENT_M = [a-z][a-zA-Z0-9_!$]*
UPPER_IDENT_M = [A-Z][a-zA-Z0-9_!$]*
OPTIONAL_FIELD_M = [a-z\u0080-\U10FFFF][a-zA-Z0-9_!$\u0080-\U10FFFF]*

// ---- char literal (tokenize.zig:954) ----
ESCAPE        = "\\" ( "u(" [0-9a-fA-F]+ ")" | [^\n] )
CHAR_LITERAL  = "'" ( {ESCAPE} | [^'\\\n] ) "'"

// String bodies are exclusive states so YYINITIAL operator rules don't leak in.
%xstate IN_STRING, IN_MULTILINE_STRING
%xstate AFTER_EXPR, AFTER_TOKEN, INTERP_SPACE, INTERP_EXPR, INTERP_TOKEN

%%

<YYINITIAL, AFTER_EXPR, AFTER_TOKEN, INTERP_SPACE, INTERP_EXPR, INTERP_TOKEN> {
  {WHITE_SPACE}        { return trivia(TokenType.WHITE_SPACE); }
  {ASCII_CONTROL}      { return trivia(TokenType.BAD_CHARACTER); } // Keep the whitespace context for the next token.
  {LINE_COMMENT}       { return trivia(COMMENT); }

  // string / multiline-string openers (longest match picks """ over ", and \\ over \)
  \"\"\"               { return openString(IN_MULTILINE_STRING, MULTILINE_STRING_START); }
  \\\\                 { return openString(IN_MULTILINE_STRING, MULTILINE_STRING_START); }
  \"                   { return openString(IN_STRING, STRING_START); }

  {CHAR_LITERAL}       { return tok(SINGLE_QUOTE); }

  [0-9]                { return number(); }

  // brackets / punctuation
  "{"                  { return openCurly(); }
  "}"                  { return closeCurly(); }
  "("                  { return tok(sawSpace() ? LPAREN : NO_SPACE_LPAREN); }
  ")"                  { return tok(RPAREN); }
  "["                  { return tok(LBRACK); }
  "]"                  { return tok(RBRACK); }
  ","                  { return tok(COMMA); }

  // dot family — longest first
  "..."                { return tok(TRIPLE_DOT); }
  "..<"                { return tok(OP_DOUBLE_DOT_LESS_THAN); }
  "..="                { return tok(OP_DOUBLE_DOT_EQUALS); }
  ".."                 { return tok(DOUBLE_DOT); }
  ".*"                 { return tok(DOT_STAR); }
  ".?"{LOWER_IDENT_M}  { return tok(sawSpace() ? DOT_QUESTION_LOWER_IDENT : NO_SPACE_DOT_QUESTION_LOWER_IDENT); }
  ".?"{OPTIONAL_FIELD_M} { return tok(sawSpace() ? MALFORMED_DOT_QUESTION_IDENT : MALFORMED_NO_SPACE_DOT_QUESTION_IDENT); }
  "."{LOWER_IDENT_M}   { return tok(sawSpace() ? DOT_LOWER_IDENT : NO_SPACE_DOT_LOWER_IDENT); }
  "."{UPPER_IDENT_M}   { return tok(sawSpace() ? DOT_UPPER_IDENT : NO_SPACE_DOT_UPPER_IDENT); }
  "."[0-9]+            { return numberSuffix(sawSpace() ? DOT_INT : NO_SPACE_DOT_INT); }
  "."                  { return tok(DOT); }

  // multi-char operators must precede their single-char prefixes
  "->"                 { return tok(OP_ARROW); }
  "=>"                 { return tok(OP_FAT_ARROW); }
  "=="                 { return tok(OP_EQUALS); }
  "="                  { return tok(OP_ASSIGN); }
  ":="                 { return tok(OP_COLON_EQUAL); }
  "::"                 { return tok(OP_DOUBLE_COLON); }
  ":"                  { return tok(OP_COLON); }
  "!="                 { return tok(OP_NOT_EQUALS); }
  "!"                  { return tok(OP_BANG); }
  "&"                  { return tok(OP_AMPERSAND); }
  "??"                 { return tok(OP_DOUBLE_QUESTION); }
  "?"                  { return tok(sawSpace() ? OP_QUESTION : NO_SPACE_OP_QUESTION); }
  "|>"                 { return tok(OP_PIZZA); }
  "|"                  { return tok(OP_BAR); }
  "+"                  { return tok(OP_PLUS); }
  "*"                  { return tok(OP_STAR); }
  "//"                 { return tok(OP_DOUBLE_SLASH); }
  "/"                  { return tok(OP_SLASH); }
  "\\"                 { return tok(OP_BACKSLASH); }
  "%"                  { return tok(OP_PERCENT); }
  "^"                  { return tok(OP_CARET); }
  ">="                 { return tok(OP_GREATER_THAN_OR_EQ); }
  ">"                  { return tok(OP_GREATER_THAN); }
  "<="                 { return tok(OP_LESS_THAN_OR_EQ); }
  "<-"                 { return tok(OP_BACK_ARROW); }
  "<"                  { return tok(OP_LESS_THAN); }
  "-"                  { return minus(); }

  // keywords BEFORE the identifier rule (ties resolve to the earlier rule;
  // a longer ident like `apple` still beats `app` by longest match). and/or are operators in Roc.
  "and"                { return tok(KW_AND); }
  "or"                 { return tok(KW_OR); }
  "app"                { return tok(KW_APP); }
  "as"                 { return tok(KW_AS); }
  "crash"              { return tok(KW_CRASH); }
  "dbg"                { return tok(KW_DBG); }
  "else"               { return tok(KW_ELSE); }
  "expect"             { return tok(KW_EXPECT); }
  "exposes"            { return tok(KW_EXPOSES); }
  "exposing"           { return tok(KW_EXPOSING); }
  "for"                { return tok(KW_FOR); }
  "for!"               { return tok(KW_FOR_BANG); }
  "generates"          { return tok(KW_GENERATES); }
  "has"                { return tok(KW_HAS); }
  "hosted"             { return tok(KW_HOSTED); }
  "if"                 { return tok(KW_IF); }
  "implements"         { return tok(KW_IMPLEMENTS); }
  "import"             { return tok(KW_IMPORT); }
  "imports"            { return tok(KW_IMPORTS); }
  "in"                 { return tok(KW_IN); }
  "interface"          { return tok(KW_INTERFACE); }
  "match"              { return tok(KW_MATCH); }
  "module"             { return tok(KW_MODULE); }
  "package"            { return tok(KW_PACKAGE); }
  "packages"           { return tok(KW_PACKAGES); }
  "platform"           { return tok(KW_PLATFORM); }
  "provides"           { return tok(KW_PROVIDES); }
  "requires"           { return tok(KW_REQUIRES); }
  "return"             { return tok(KW_RETURN); }
  "targets"            { return tok(KW_TARGETS); }
  "var"                { return tok(KW_VAR); }
  "where"              { return tok(KW_WHERE); }
  "while"              { return tok(KW_WHILE); }
  "with"               { return tok(KW_WITH); }
  "break"              { return tok(KW_BREAK); }

  // identifiers (+ the `$name` reusable-ident form, tokenize.zig:1509)
  {LOWER_IDENT_M}      { return tok(LOWER_IDENT); }
  {UPPER_IDENT_M}      { return tok(UPPER_IDENT); }
  "$"{LOWER_IDENT_M}   { return tok(LOWER_IDENT); }
  "$"{UPPER_IDENT_M}   { return tok(UPPER_IDENT); }

  // underscore / opaque name
  "_"[a-zA-Z0-9][a-zA-Z0-9_!]*  { return tok(NAMED_UNDERSCORE); }
  "_"                  { return tok(UNDERSCORE); }
  "@"[a-zA-Z0-9_][a-zA-Z0-9_!]* { return tok(OPAQUE_NAME); }

  [^]                  { return tok(TokenType.BAD_CHARACTER); }
}

<IN_STRING> {
  \"                   { return tok(STRING_END); }
  "${"                 { return openInterpolation(STR_SINGLE); }
  {EOL}                { return trivia(TokenType.WHITE_SPACE); }  // unclosed; line ends it
  "\\"[^\n]            { return STRING_PART; }     // escape sequence
  [^\"\\\n$]+          { return STRING_PART; }     // run of plain chars
  [^]                  { return STRING_PART; }     // lone $ or dangling backslash
}

<IN_MULTILINE_STRING> {
  // Roc multiline strings are line-oriented: """ / \\ open a line that runs to EOL,
  // and consecutive lines are stitched by the parser (tokenize.zig:1641 never closes on ").
  "${"                 { return openInterpolation(STR_MULTI); }
  {EOL}                { return trivia(TokenType.WHITE_SPACE); }
  ([^\\\r\n$] | "\\"[^\r\n])+ { return STRING_PART; }
  [^]                  { return STRING_PART; }
}
