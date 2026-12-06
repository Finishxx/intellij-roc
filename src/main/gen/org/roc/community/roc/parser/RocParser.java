// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.parser;

import com.intellij.lang.PsiBuilder;
import com.intellij.lang.PsiBuilder.Marker;
import static org.roc.community.roc.psi.RocTypes.*;
import static com.intellij.lang.parser.GeneratedParserUtilBase.*;
import com.intellij.psi.tree.IElementType;
import com.intellij.lang.ASTNode;
import com.intellij.psi.tree.TokenSet;
import com.intellij.lang.PsiParser;
import com.intellij.lang.LightPsiParser;

@SuppressWarnings({"SimplifiableIfStatement", "UnusedAssignment"})
public class RocParser implements PsiParser, LightPsiParser {

  public ASTNode parse(IElementType root_, PsiBuilder builder_) {
    parseLight(root_, builder_);
    return builder_.getTreeBuilt();
  }

  public void parseLight(IElementType root_, PsiBuilder builder_) {
    boolean result_;
    builder_ = adapt_builder_(root_, builder_, this, EXTENDS_SETS_);
    Marker marker_ = enter_section_(builder_, 0, _COLLAPSE_, null);
    result_ = parse_root_(root_, builder_);
    exit_section_(builder_, 0, marker_, root_, result_, true, TRUE_CONDITION);
  }

  protected boolean parse_root_(IElementType root_, PsiBuilder builder_) {
    return parse_root_(root_, builder_, 0);
  }

  static boolean parse_root_(IElementType root_, PsiBuilder builder_, int level_) {
    return root(builder_, level_ + 1);
  }

  public static final TokenSet[] EXTENDS_SETS_ = new TokenSet[] {
    create_token_set_(ARROW_CALL_EXPR, BINARY_EXPR, BLOCK_EXPR, CALL_EXPR,
      CHAR_LITERAL, DBG_EXPR, ELLIPSIS_EXPR, EXPR,
      FIELD_ACCESS_EXPR, FLOAT_LITERAL, FOR_EXPR, IDENT_EXPR,
      IF_EXPR, INT_LITERAL, LAMBDA_EXPR, LIST_EXPR,
      MATCH_EXPR, METHOD_CALL_EXPR, MULTILINE_STRING_EXPR, QUALIFIED_NAME_EXPR,
      QUESTION_SUFFIX_EXPR, RECORD_EXPR, STRING, TAG_EXPR,
      TUPLE_ACCESS_EXPR, TUPLE_EXPR, TYPED_FLOAT_LITERAL, TYPED_INT_LITERAL,
      UNARY_EXPR),
  };

  /* ********************************************************** */
  // patternPrimary (OP_BAR patternPrimary)+
  public static boolean alternativesPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "alternativesPattern")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, ALTERNATIVES_PATTERN, "<alternatives pattern>");
    result_ = patternPrimary(builder_, level_ + 1);
    result_ = result_ && alternativesPattern_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // (OP_BAR patternPrimary)+
  private static boolean alternativesPattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "alternativesPattern_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = alternativesPattern_1_0(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!alternativesPattern_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "alternativesPattern_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // OP_BAR patternPrimary
  private static boolean alternativesPattern_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "alternativesPattern_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OP_BAR);
    result_ = result_ && patternPrimary(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_APP provides packages
  public static boolean appHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "appHeader")) return false;
    if (!nextTokenIs(builder_, KW_APP)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, APP_HEADER, null);
    result_ = consumeToken(builder_, KW_APP);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, provides(builder_, level_ + 1));
    result_ = pinned_ && packages(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // (qualifiedNameExpr | tagExpr | identExpr | tupleExpr) callArgs*
  static boolean arrowCallTarget(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallTarget")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = arrowCallTarget_0(builder_, level_ + 1);
    result_ = result_ && arrowCallTarget_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // qualifiedNameExpr | tagExpr | identExpr | tupleExpr
  private static boolean arrowCallTarget_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallTarget_0")) return false;
    boolean result_;
    result_ = qualifiedNameExpr(builder_, level_ + 1);
    if (!result_) result_ = tagExpr(builder_, level_ + 1);
    if (!result_) result_ = identExpr(builder_, level_ + 1);
    if (!result_) result_ = tupleExpr(builder_, level_ + 1);
    return result_;
  }

  // callArgs*
  private static boolean arrowCallTarget_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallTarget_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!callArgs(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "arrowCallTarget_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // patternPrimary KW_AS LOWER_IDENT
  public static boolean asPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "asPattern")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, AS_PATTERN, "<as pattern>");
    result_ = patternPrimary(builder_, level_ + 1);
    result_ = result_ && consumeTokens(builder_, 0, KW_AS, LOWER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // DOT LBRACE associatedItemElem* RBRACE
  public static boolean associatedBlock(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedBlock")) return false;
    if (!nextTokenIs(builder_, DOT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, ASSOCIATED_BLOCK, null);
    result_ = consumeTokens(builder_, 2, DOT, LBRACE);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, associatedBlock_2(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // associatedItemElem*
  private static boolean associatedBlock_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedBlock_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!associatedItemElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "associatedBlock_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // valueAnnotation | typeDecl | valueDecl
  static boolean associatedItem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItem")) return false;
    boolean result_;
    result_ = valueAnnotation(builder_, level_ + 1);
    if (!result_) result_ = typeDecl(builder_, level_ + 1);
    if (!result_) result_ = valueDecl(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACE associatedItem
  static boolean associatedItemElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = associatedItemElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && associatedItem(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::associatedItemRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean associatedItemElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | KW_VAR | patternFirst)
  static boolean associatedItemRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !associatedItemRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | KW_VAR | patternFirst
  private static boolean associatedItemRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, KW_VAR);
    if (!result_) result_ = patternFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // OP_STAR | OP_SLASH | OP_DOUBLE_SLASH | OP_PERCENT | OP_PLUS
  //                    | OP_BINARY_MINUS | OP_DOUBLE_QUESTION | OP_QUESTION | OP_EQUALS
  //                    | OP_NOT_EQUALS | OP_LESS_THAN | OP_GREATER_THAN | OP_LESS_THAN_OR_EQ
  //                    | OP_GREATER_THAN_OR_EQ | KW_AND | KW_OR
  static boolean binaryOp(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "binaryOp")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_STAR);
    if (!result_) result_ = consumeToken(builder_, OP_SLASH);
    if (!result_) result_ = consumeToken(builder_, OP_DOUBLE_SLASH);
    if (!result_) result_ = consumeToken(builder_, OP_PERCENT);
    if (!result_) result_ = consumeToken(builder_, OP_PLUS);
    if (!result_) result_ = consumeToken(builder_, OP_BINARY_MINUS);
    if (!result_) result_ = consumeToken(builder_, OP_DOUBLE_QUESTION);
    if (!result_) result_ = consumeToken(builder_, OP_QUESTION);
    if (!result_) result_ = consumeToken(builder_, OP_EQUALS);
    if (!result_) result_ = consumeToken(builder_, OP_NOT_EQUALS);
    if (!result_) result_ = consumeToken(builder_, OP_LESS_THAN);
    if (!result_) result_ = consumeToken(builder_, OP_GREATER_THAN);
    if (!result_) result_ = consumeToken(builder_, OP_LESS_THAN_OR_EQ);
    if (!result_) result_ = consumeToken(builder_, OP_GREATER_THAN_OR_EQ);
    if (!result_) result_ = consumeToken(builder_, KW_AND);
    if (!result_) result_ = consumeToken(builder_, KW_OR);
    return result_;
  }

  /* ********************************************************** */
  // keywordStmt | valueAnnotation | typeDecl | varDecl | valueDecl | expr
  static boolean blockStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmt")) return false;
    boolean result_;
    result_ = keywordStmt(builder_, level_ + 1);
    if (!result_) result_ = valueAnnotation(builder_, level_ + 1);
    if (!result_) result_ = typeDecl(builder_, level_ + 1);
    if (!result_) result_ = varDecl(builder_, level_ + 1);
    if (!result_) result_ = valueDecl(builder_, level_ + 1);
    if (!result_) result_ = expr(builder_, level_ + 1, -1);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACE blockStmt
  static boolean blockStmtElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = blockStmtElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && blockStmt(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::blockStmtRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean blockStmtElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | statementFirst)
  static boolean blockStmtRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !blockStmtRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | statementFirst
  private static boolean blockStmtRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = statementFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | LOWER_IDENT)
  static boolean braceLowerIdentRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "braceLowerIdentRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !braceLowerIdentRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | LOWER_IDENT
  private static boolean braceLowerIdentRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "braceLowerIdentRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // KW_BREAK
  public static boolean breakStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "breakStmt")) return false;
    if (!nextTokenIs(builder_, KW_BREAK)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, KW_BREAK);
    exit_section_(builder_, marker_, BREAK_STMT, result_);
    return result_;
  }

  /* ********************************************************** */
  // !RPAREN expr (COMMA | &RPAREN)
  static boolean callArg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArg")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = callArg_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, expr(builder_, level_ + 1, -1));
    result_ = pinned_ && callArg_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::exprParenRecover);
    return result_ || pinned_;
  }

  // !RPAREN
  private static boolean callArg_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArg_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN
  private static boolean callArg_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArg_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = callArg_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean callArg_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArg_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // NO_SPACE_LPAREN callArg* RPAREN
  static boolean callArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArgs")) return false;
    if (!nextTokenIs(builder_, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, callArgs_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // callArg*
  private static boolean callArgs_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArgs_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!callArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "callArgs_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // KW_CRASH  expr
  public static boolean crashStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "crashStmt")) return false;
    if (!nextTokenIs(builder_, KW_CRASH)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, CRASH_STMT, null);
    result_ = consumeToken(builder_, KW_CRASH);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // KW_EXPECT expr
  public static boolean expectStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "expectStmt")) return false;
    if (!nextTokenIs(builder_, KW_EXPECT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, EXPECT_STMT, null);
    result_ = consumeToken(builder_, KW_EXPECT);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // LOWER_IDENT (KW_AS LOWER_IDENT)?
  //               | UPPER_IDENT (KW_AS UPPER_IDENT | DOT_STAR)?
  public static boolean exposedItem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem")) return false;
    if (!nextTokenIs(builder_, "<exposed item>", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, EXPOSED_ITEM, "<exposed item>");
    result_ = exposedItem_0(builder_, level_ + 1);
    if (!result_) result_ = exposedItem_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // LOWER_IDENT (KW_AS LOWER_IDENT)?
  private static boolean exposedItem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && exposedItem_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (KW_AS LOWER_IDENT)?
  private static boolean exposedItem_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_0_1")) return false;
    exposedItem_0_1_0(builder_, level_ + 1);
    return true;
  }

  // KW_AS LOWER_IDENT
  private static boolean exposedItem_0_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_0_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, KW_AS, LOWER_IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // UPPER_IDENT (KW_AS UPPER_IDENT | DOT_STAR)?
  private static boolean exposedItem_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && exposedItem_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (KW_AS UPPER_IDENT | DOT_STAR)?
  private static boolean exposedItem_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1_1")) return false;
    exposedItem_1_1_0(builder_, level_ + 1);
    return true;
  }

  // KW_AS UPPER_IDENT | DOT_STAR
  private static boolean exposedItem_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = parseTokens(builder_, 0, KW_AS, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_STAR);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT | UPPER_IDENT
  static boolean exposedItemFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItemFirst")) return false;
    if (!nextTokenIs(builder_, "", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACK | exposedItemFirst)
  static boolean exposedItemRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItemRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !exposedItemRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | exposedItemFirst
  private static boolean exposedItemRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItemRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = exposedItemFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // LBRACK exposedListElem* RBRACK
  static boolean exposedList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedList")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, exposedList_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // exposedListElem*
  private static boolean exposedList_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedList_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!exposedListElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "exposedList_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACK exposedItem (COMMA | &RBRACK)
  static boolean exposedListElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedListElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = exposedListElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, exposedItem(builder_, level_ + 1));
    result_ = pinned_ && exposedListElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::exposedItemRecover);
    return result_ || pinned_;
  }

  // !RBRACK
  private static boolean exposedListElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedListElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACK
  private static boolean exposedListElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedListElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = exposedListElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACK
  private static boolean exposedListElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedListElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // exposedList
  public static boolean exposes(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposes")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = exposedList(builder_, level_ + 1);
    exit_section_(builder_, marker_, EXPOSES, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACK | exprFirst)
  static boolean exprBracketRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprBracketRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !exprBracketRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | exprFirst
  private static boolean exprBracketRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprBracketRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = exprFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // INT | FLOAT | SINGLE_QUOTE | STRING_START | MULTILINE_STRING_START
  //                     | LOWER_IDENT | UPPER_IDENT | NAMED_UNDERSCORE | TRIPLE_DOT
  //                     | KW_IF | KW_MATCH | KW_FOR | KW_DBG | OP_BAR
  //                     | OP_UNARY_MINUS | OP_BANG
  //                     | LBRACK | LBRACE | NO_SPACE_LPAREN | LPAREN
  static boolean exprFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprFirst")) return false;
    boolean result_;
    result_ = consumeToken(builder_, INT);
    if (!result_) result_ = consumeToken(builder_, FLOAT);
    if (!result_) result_ = consumeToken(builder_, SINGLE_QUOTE);
    if (!result_) result_ = consumeToken(builder_, STRING_START);
    if (!result_) result_ = consumeToken(builder_, MULTILINE_STRING_START);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, TRIPLE_DOT);
    if (!result_) result_ = consumeToken(builder_, KW_IF);
    if (!result_) result_ = consumeToken(builder_, KW_MATCH);
    if (!result_) result_ = consumeToken(builder_, KW_FOR);
    if (!result_) result_ = consumeToken(builder_, KW_DBG);
    if (!result_) result_ = consumeToken(builder_, OP_BAR);
    if (!result_) result_ = consumeToken(builder_, OP_UNARY_MINUS);
    if (!result_) result_ = consumeToken(builder_, OP_BANG);
    if (!result_) result_ = consumeToken(builder_, LBRACK);
    if (!result_) result_ = consumeToken(builder_, LBRACE);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // !(RPAREN | exprFirst)
  static boolean exprParenRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprParenRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !exprParenRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | exprFirst
  private static boolean exprParenRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprParenRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = exprFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // string KW_AS LOWER_IDENT OP_COLON typeAnno
  static boolean fileImport(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImport")) return false;
    if (!nextTokenIs(builder_, STRING_START)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = string(builder_, level_ + 1);
    result_ = result_ && consumeTokens(builder_, 0, KW_AS, LOWER_IDENT, OP_COLON);
    result_ = result_ && typeAnno(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // typeFnArgs (OP_ARROW | OP_FAT_ARROW) typeAnno
  public static boolean functionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "functionType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, FUNCTION_TYPE, "<function type>");
    result_ = typeFnArgs(builder_, level_ + 1);
    result_ = result_ && functionType_1(builder_, level_ + 1);
    result_ = result_ && typeAnno(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // OP_ARROW | OP_FAT_ARROW
  private static boolean functionType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "functionType_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_ARROW);
    if (!result_) result_ = consumeToken(builder_, OP_FAT_ARROW);
    return result_;
  }

  /* ********************************************************** */
  // appHeader | moduleHeader | packageHeader | hostedHeader | platformHeader
  public static boolean header(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "header")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, HEADER, "<header>");
    result_ = appHeader(builder_, level_ + 1);
    if (!result_) result_ = moduleHeader(builder_, level_ + 1);
    if (!result_) result_ = packageHeader(builder_, level_ + 1);
    if (!result_) result_ = hostedHeader(builder_, level_ + 1);
    if (!result_) result_ = platformHeader(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // KW_HOSTED exposes
  public static boolean hostedHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "hostedHeader")) return false;
    if (!nextTokenIs(builder_, KW_HOSTED)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, HOSTED_HEADER, null);
    result_ = consumeToken(builder_, KW_HOSTED);
    pinned_ = result_; // pin = 1
    result_ = result_ && exposes(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // LOWER_IDENT | NAMED_UNDERSCORE
  public static boolean identPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "identPattern")) return false;
    if (!nextTokenIs(builder_, "<ident pattern>", LOWER_IDENT, NAMED_UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IDENT_PATTERN, "<ident pattern>");
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // KW_AS UPPER_IDENT
  public static boolean importAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importAlias")) return false;
    if (!nextTokenIs(builder_, KW_AS)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, KW_AS, UPPER_IDENT);
    exit_section_(builder_, marker_, IMPORT_ALIAS, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_EXPOSING exposedList
  public static boolean importExposing(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importExposing")) return false;
    if (!nextTokenIs(builder_, KW_EXPOSING)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, KW_EXPOSING);
    result_ = result_ && exposedList(builder_, level_ + 1);
    exit_section_(builder_, marker_, IMPORT_EXPOSING, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_IMPORT (fileImport | moduleImport)
  public static boolean importStatement(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importStatement")) return false;
    if (!nextTokenIs(builder_, KW_IMPORT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IMPORT_STATEMENT, null);
    result_ = consumeToken(builder_, KW_IMPORT);
    pinned_ = result_; // pin = 1
    result_ = result_ && importStatement_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // fileImport | moduleImport
  private static boolean importStatement_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importStatement_1")) return false;
    boolean result_;
    result_ = fileImport(builder_, level_ + 1);
    if (!result_) result_ = moduleImport(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // UNDERSCORE
  public static boolean inferredType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "inferredType")) return false;
    if (!nextTokenIs(builder_, UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UNDERSCORE);
    exit_section_(builder_, marker_, INFERRED_TYPE, result_);
    return result_;
  }

  /* ********************************************************** */
  // NAMED_UNDERSCORE
  public static boolean inferredTypeVar(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "inferredTypeVar")) return false;
    if (!nextTokenIs(builder_, NAMED_UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    exit_section_(builder_, marker_, INFERRED_TYPE_VAR, result_);
    return result_;
  }

  /* ********************************************************** */
  // expectStmt | crashStmt | returnStmt | whileStmt | breakStmt
  static boolean keywordStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "keywordStmt")) return false;
    boolean result_;
    result_ = expectStmt(builder_, level_ + 1);
    if (!result_) result_ = crashStmt(builder_, level_ + 1);
    if (!result_) result_ = returnStmt(builder_, level_ + 1);
    if (!result_) result_ = whileStmt(builder_, level_ + 1);
    if (!result_) result_ = breakStmt(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !OP_BAR patternNoAlts (COMMA | &OP_BAR)
  static boolean lambdaParamElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = lambdaParamElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, patternNoAlts(builder_, level_ + 1));
    result_ = pinned_ && lambdaParamElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::lambdaParamRecover);
    return result_ || pinned_;
  }

  // !OP_BAR
  private static boolean lambdaParamElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, OP_BAR);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &OP_BAR
  private static boolean lambdaParamElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = lambdaParamElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &OP_BAR
  private static boolean lambdaParamElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, OP_BAR);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(OP_BAR | patternFirst)
  static boolean lambdaParamRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !lambdaParamRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // OP_BAR | patternFirst
  private static boolean lambdaParamRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_BAR);
    if (!result_) result_ = patternFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // COMMENT | OPAQUE_NAME | OP_BACKSLASH
  static boolean lexerOnlyTokens(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lexerOnlyTokens")) return false;
    boolean result_;
    result_ = consumeToken(builder_, COMMENT);
    if (!result_) result_ = consumeToken(builder_, OPAQUE_NAME);
    if (!result_) result_ = consumeToken(builder_, OP_BACKSLASH);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACK expr (COMMA | &RBRACK)
  static boolean listExprElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExprElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = listExprElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, expr(builder_, level_ + 1, -1));
    result_ = pinned_ && listExprElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::exprBracketRecover);
    return result_ || pinned_;
  }

  // !RBRACK
  private static boolean listExprElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExprElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACK
  private static boolean listExprElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExprElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = listExprElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACK
  private static boolean listExprElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExprElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LBRACK listPatternElem* RBRACK
  public static boolean listPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPattern")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LIST_PATTERN, null);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, listPattern_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // listPatternElem*
  private static boolean listPattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPattern_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!listPatternElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "listPattern_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACK (listRestPattern | pattern) (COMMA | &RBRACK)
  static boolean listPatternElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPatternElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = listPatternElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, listPatternElem_1(builder_, level_ + 1));
    result_ = pinned_ && listPatternElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::patternBracketRecover);
    return result_ || pinned_;
  }

  // !RBRACK
  private static boolean listPatternElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPatternElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // listRestPattern | pattern
  private static boolean listPatternElem_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPatternElem_1")) return false;
    boolean result_;
    result_ = listRestPattern(builder_, level_ + 1);
    if (!result_) result_ = pattern(builder_, level_ + 1);
    return result_;
  }

  // COMMA | &RBRACK
  private static boolean listPatternElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPatternElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = listPatternElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACK
  private static boolean listPatternElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPatternElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT (KW_AS LOWER_IDENT)?
  public static boolean listRestPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && listRestPattern_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, LIST_REST_PATTERN, result_);
    return result_;
  }

  // (KW_AS LOWER_IDENT)?
  private static boolean listRestPattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern_1")) return false;
    listRestPattern_1_0(builder_, level_ + 1);
    return true;
  }

  // KW_AS LOWER_IDENT
  private static boolean listRestPattern_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, KW_AS, LOWER_IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // INT | FLOAT | SINGLE_QUOTE
  public static boolean literalPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "literalPattern")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LITERAL_PATTERN, "<literal pattern>");
    result_ = consumeToken(builder_, INT);
    if (!result_) result_ = consumeToken(builder_, FLOAT);
    if (!result_) result_ = consumeToken(builder_, SINGLE_QUOTE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // pattern (KW_IF expr)? OP_FAT_ARROW expr
  public static boolean matchBranch(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranch")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MATCH_BRANCH, "<match branch>");
    result_ = pattern(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, matchBranch_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, OP_FAT_ARROW)) && result_;
    result_ = pinned_ && expr(builder_, level_ + 1, -1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (KW_IF expr)?
  private static boolean matchBranch_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranch_1")) return false;
    matchBranch_1_0(builder_, level_ + 1);
    return true;
  }

  // KW_IF expr
  private static boolean matchBranch_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranch_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, KW_IF);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACE matchBranch COMMA?
  static boolean matchBranchElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = matchBranchElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, matchBranch(builder_, level_ + 1));
    result_ = pinned_ && matchBranchElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::matchBranchRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean matchBranchElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA?
  private static boolean matchBranchElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchElem_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // !(RBRACE | patternFirst)
  static boolean matchBranchRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !matchBranchRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | patternFirst
  private static boolean matchBranchRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = patternFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // KW_MODULE exposes
  public static boolean moduleHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleHeader")) return false;
    if (!nextTokenIs(builder_, KW_MODULE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MODULE_HEADER, null);
    result_ = consumeToken(builder_, KW_MODULE);
    pinned_ = result_; // pin = 1
    result_ = result_ && exposes(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // moduleName importAlias? importExposing?
  static boolean moduleImport(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleImport")) return false;
    if (!nextTokenIs(builder_, "", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = moduleName(builder_, level_ + 1);
    result_ = result_ && moduleImport_1(builder_, level_ + 1);
    result_ = result_ && moduleImport_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // importAlias?
  private static boolean moduleImport_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleImport_1")) return false;
    importAlias(builder_, level_ + 1);
    return true;
  }

  // importExposing?
  private static boolean moduleImport_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleImport_2")) return false;
    importExposing(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // UPPER_IDENT  (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT)*
  //              | LOWER_IDENT (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT)+
  public static boolean moduleName(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName")) return false;
    if (!nextTokenIs(builder_, "<module name>", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MODULE_NAME, "<module name>");
    result_ = moduleName_0(builder_, level_ + 1);
    if (!result_) result_ = moduleName_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // UPPER_IDENT  (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT)*
  private static boolean moduleName_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && moduleName_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT)*
  private static boolean moduleName_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_0_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!moduleName_0_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "moduleName_0_1", pos_)) break;
    }
    return true;
  }

  // NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT
  private static boolean moduleName_0_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_0_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_UPPER_IDENT);
    return result_;
  }

  // LOWER_IDENT (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT)+
  private static boolean moduleName_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && moduleName_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT)+
  private static boolean moduleName_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_1_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = moduleName_1_1_0(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!moduleName_1_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "moduleName_1_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT
  private static boolean moduleName_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_1_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // STRING_PART | stringInterpolation | MULTILINE_STRING_START
  static boolean multilineStringPart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineStringPart")) return false;
    boolean result_;
    result_ = consumeToken(builder_, STRING_PART);
    if (!result_) result_ = stringInterpolation(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, MULTILINE_STRING_START);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT OP_COLON KW_PLATFORM? string
  public static boolean packageEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageEntry")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PACKAGE_ENTRY, null);
    result_ = consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, packageEntry_2(builder_, level_ + 1));
    result_ = pinned_ && string(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // KW_PLATFORM?
  private static boolean packageEntry_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageEntry_2")) return false;
    consumeToken(builder_, KW_PLATFORM);
    return true;
  }

  /* ********************************************************** */
  // KW_PACKAGE exposes packages
  public static boolean packageHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageHeader")) return false;
    if (!nextTokenIs(builder_, KW_PACKAGE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PACKAGE_HEADER, null);
    result_ = consumeToken(builder_, KW_PACKAGE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, exposes(builder_, level_ + 1));
    result_ = pinned_ && packages(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // LBRACE packagesElem* RBRACE
  public static boolean packages(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packages")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PACKAGES, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, packages_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // packagesElem*
  private static boolean packages_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packages_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!packagesElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "packages_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACE packageEntry (COMMA | &RBRACE)
  static boolean packagesElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packagesElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = packagesElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, packageEntry(builder_, level_ + 1));
    result_ = pinned_ && packagesElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::braceLowerIdentRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean packagesElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packagesElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean packagesElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packagesElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = packagesElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean packagesElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packagesElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // alternativesPattern | asPattern | patternPrimary
  static boolean pattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "pattern")) return false;
    boolean result_;
    result_ = alternativesPattern(builder_, level_ + 1);
    if (!result_) result_ = asPattern(builder_, level_ + 1);
    if (!result_) result_ = patternPrimary(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACK | DOUBLE_DOT | patternFirst)
  static boolean patternBracketRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternBracketRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !patternBracketRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | DOUBLE_DOT | patternFirst
  private static boolean patternBracketRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternBracketRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    if (!result_) result_ = patternFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // UNDERSCORE | LOWER_IDENT | NAMED_UNDERSCORE | UPPER_IDENT
  //                        | INT | FLOAT | SINGLE_QUOTE | STRING_START
  //                        | LBRACK | LBRACE | NO_SPACE_LPAREN | LPAREN
  static boolean patternFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternFirst")) return false;
    boolean result_;
    result_ = consumeToken(builder_, UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, INT);
    if (!result_) result_ = consumeToken(builder_, FLOAT);
    if (!result_) result_ = consumeToken(builder_, SINGLE_QUOTE);
    if (!result_) result_ = consumeToken(builder_, STRING_START);
    if (!result_) result_ = consumeToken(builder_, LBRACK);
    if (!result_) result_ = consumeToken(builder_, LBRACE);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // asPattern | patternPrimary
  static boolean patternNoAlts(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternNoAlts")) return false;
    boolean result_;
    result_ = asPattern(builder_, level_ + 1);
    if (!result_) result_ = patternPrimary(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(RPAREN | patternFirst)
  static boolean patternParenRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternParenRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !patternParenRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | patternFirst
  private static boolean patternParenRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternParenRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = patternFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // underscorePattern
  //                          | identPattern
  //                          | tagPattern
  //                          | literalPattern
  //                          | string
  //                          | listPattern
  //                          | recordPattern
  //                          | tuplePattern
  static boolean patternPrimary(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternPrimary")) return false;
    boolean result_;
    result_ = underscorePattern(builder_, level_ + 1);
    if (!result_) result_ = identPattern(builder_, level_ + 1);
    if (!result_) result_ = tagPattern(builder_, level_ + 1);
    if (!result_) result_ = literalPattern(builder_, level_ + 1);
    if (!result_) result_ = string(builder_, level_ + 1);
    if (!result_) result_ = listPattern(builder_, level_ + 1);
    if (!result_) result_ = recordPattern(builder_, level_ + 1);
    if (!result_) result_ = tuplePattern(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // KW_PLATFORM string
  //                    KW_REQUIRES platformRequires
  //                    KW_EXPOSES  exposes
  //                    KW_PACKAGES packages
  //                    KW_PROVIDES platformProvides
  //                    platformTargets?
  public static boolean platformHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformHeader")) return false;
    if (!nextTokenIs(builder_, KW_PLATFORM)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_HEADER, null);
    result_ = consumeToken(builder_, KW_PLATFORM);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, string(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_REQUIRES)) && result_;
    result_ = pinned_ && report_error_(builder_, platformRequires(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_EXPOSES)) && result_;
    result_ = pinned_ && report_error_(builder_, exposes(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_PACKAGES)) && result_;
    result_ = pinned_ && report_error_(builder_, packages(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_PROVIDES)) && result_;
    result_ = pinned_ && report_error_(builder_, platformProvides(builder_, level_ + 1)) && result_;
    result_ = pinned_ && platformHeader_10(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // platformTargets?
  private static boolean platformHeader_10(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformHeader_10")) return false;
    platformTargets(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // LBRACE platformProvidesElem* RBRACE
  public static boolean platformProvides(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvides")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_PROVIDES, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, platformProvides_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // platformProvidesElem*
  private static boolean platformProvides_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvides_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!platformProvidesElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "platformProvides_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACE platformProvidesField (COMMA | &RBRACE)
  static boolean platformProvidesElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvidesElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = platformProvidesElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, platformProvidesField(builder_, level_ + 1));
    result_ = pinned_ && platformProvidesElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::braceLowerIdentRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean platformProvidesElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvidesElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean platformProvidesElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvidesElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = platformProvidesElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean platformProvidesElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvidesElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT (OP_COLON expr)?
  public static boolean platformProvidesField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvidesField")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && platformProvidesField_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, PLATFORM_PROVIDES_FIELD, result_);
    return result_;
  }

  // (OP_COLON expr)?
  private static boolean platformProvidesField_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvidesField_1")) return false;
    platformProvidesField_1_0(builder_, level_ + 1);
    return true;
  }

  // OP_COLON expr
  private static boolean platformProvidesField_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvidesField_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OP_COLON);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // LBRACE RBRACE requiresBrace | requiresBrace
  public static boolean platformRequires(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformRequires")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = platformRequires_0(builder_, level_ + 1);
    if (!result_) result_ = requiresBrace(builder_, level_ + 1);
    exit_section_(builder_, marker_, PLATFORM_REQUIRES, result_);
    return result_;
  }

  // LBRACE RBRACE requiresBrace
  private static boolean platformRequires_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformRequires_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, LBRACE, RBRACE);
    result_ = result_ && requiresBrace(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_TARGETS OP_COLON LBRACE targetsElem* RBRACE
  public static boolean platformTargets(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformTargets")) return false;
    if (!nextTokenIs(builder_, KW_TARGETS)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_TARGETS, null);
    result_ = consumeTokens(builder_, 3, KW_TARGETS, OP_COLON, LBRACE);
    pinned_ = result_; // pin = 3
    result_ = result_ && report_error_(builder_, platformTargets_3(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // targetsElem*
  private static boolean platformTargets_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformTargets_3")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!targetsElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "platformTargets_3", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // typeReference
  //                       | tupleType
  //                       | recordType
  //                       | tagUnionType
  //                       | inferredType
  //                       | inferredTypeVar
  static boolean primaryType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "primaryType")) return false;
    boolean result_;
    result_ = typeReference(builder_, level_ + 1);
    if (!result_) result_ = tupleType(builder_, level_ + 1);
    if (!result_) result_ = recordType(builder_, level_ + 1);
    if (!result_) result_ = tagUnionType(builder_, level_ + 1);
    if (!result_) result_ = inferredType(builder_, level_ + 1);
    if (!result_) result_ = inferredTypeVar(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // exposedList
  public static boolean provides(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "provides")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = exposedList(builder_, level_ + 1);
    exit_section_(builder_, marker_, PROVIDES, result_);
    return result_;
  }

  /* ********************************************************** */
  // NO_SPACE_DOT_UPPER_IDENT | NO_SPACE_DOT_LOWER_IDENT
  static boolean qualChainSeg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualChainSeg")) return false;
    if (!nextTokenIs(builder_, "", NO_SPACE_DOT_LOWER_IDENT, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // NO_SPACE_DOT_UPPER_IDENT | NO_SPACE_DOT_LOWER_IDENT
  static boolean qualifierSegment(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifierSegment")) return false;
    if (!nextTokenIs(builder_, "", NO_SPACE_DOT_LOWER_IDENT, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // recordExprExt COMMA (recordExprField (COMMA recordExprField)* COMMA?)?
  //                          | recordExprField (COMMA recordExprField)* COMMA?
  static boolean recordExprBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody")) return false;
    if (!nextTokenIs(builder_, "", DOUBLE_DOT, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordExprBody_0(builder_, level_ + 1);
    if (!result_) result_ = recordExprBody_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // recordExprExt COMMA (recordExprField (COMMA recordExprField)* COMMA?)?
  private static boolean recordExprBody_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordExprExt(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, COMMA);
    result_ = result_ && recordExprBody_0_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (recordExprField (COMMA recordExprField)* COMMA?)?
  private static boolean recordExprBody_0_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_0_2")) return false;
    recordExprBody_0_2_0(builder_, level_ + 1);
    return true;
  }

  // recordExprField (COMMA recordExprField)* COMMA?
  private static boolean recordExprBody_0_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_0_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordExprField(builder_, level_ + 1);
    result_ = result_ && recordExprBody_0_2_0_1(builder_, level_ + 1);
    result_ = result_ && recordExprBody_0_2_0_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (COMMA recordExprField)*
  private static boolean recordExprBody_0_2_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_0_2_0_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordExprBody_0_2_0_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "recordExprBody_0_2_0_1", pos_)) break;
    }
    return true;
  }

  // COMMA recordExprField
  private static boolean recordExprBody_0_2_0_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_0_2_0_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && recordExprField(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean recordExprBody_0_2_0_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_0_2_0_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  // recordExprField (COMMA recordExprField)* COMMA?
  private static boolean recordExprBody_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordExprField(builder_, level_ + 1);
    result_ = result_ && recordExprBody_1_1(builder_, level_ + 1);
    result_ = result_ && recordExprBody_1_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (COMMA recordExprField)*
  private static boolean recordExprBody_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_1_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordExprBody_1_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "recordExprBody_1_1", pos_)) break;
    }
    return true;
  }

  // COMMA recordExprField
  private static boolean recordExprBody_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_1_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && recordExprField(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean recordExprBody_1_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprBody_1_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // DOUBLE_DOT expr
  public static boolean recordExprExt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprExt")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, RECORD_EXPR_EXT, result_);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT (OP_COLON expr)?
  public static boolean recordExprField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprField")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && recordExprField_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, RECORD_EXPR_FIELD, result_);
    return result_;
  }

  // (OP_COLON expr)?
  private static boolean recordExprField_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprField_1")) return false;
    recordExprField_1_0(builder_, level_ + 1);
    return true;
  }

  // OP_COLON expr
  private static boolean recordExprField_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprField_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OP_COLON);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // LBRACE recordPatternElem* RBRACE
  public static boolean recordPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPattern")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_PATTERN, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, recordPattern_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // recordPatternElem*
  private static boolean recordPattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPattern_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordPatternElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "recordPattern_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACE recordPatternField (COMMA | &RBRACE)
  static boolean recordPatternElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = recordPatternElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, recordPatternField(builder_, level_ + 1));
    result_ = pinned_ && recordPatternElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::recordPatternRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean recordPatternElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean recordPatternElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = recordPatternElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean recordPatternElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT LOWER_IDENT?
  //                      | LOWER_IDENT (OP_COLON pattern)?
  public static boolean recordPatternField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField")) return false;
    if (!nextTokenIs(builder_, "<record pattern field>", DOUBLE_DOT, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_PATTERN_FIELD, "<record pattern field>");
    result_ = recordPatternField_0(builder_, level_ + 1);
    if (!result_) result_ = recordPatternField_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // DOUBLE_DOT LOWER_IDENT?
  private static boolean recordPatternField_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && recordPatternField_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // LOWER_IDENT?
  private static boolean recordPatternField_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField_0_1")) return false;
    consumeToken(builder_, LOWER_IDENT);
    return true;
  }

  // LOWER_IDENT (OP_COLON pattern)?
  private static boolean recordPatternField_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && recordPatternField_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (OP_COLON pattern)?
  private static boolean recordPatternField_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField_1_1")) return false;
    recordPatternField_1_1_0(builder_, level_ + 1);
    return true;
  }

  // OP_COLON pattern
  private static boolean recordPatternField_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField_1_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OP_COLON);
    result_ = result_ && pattern(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | DOUBLE_DOT | LOWER_IDENT)
  static boolean recordPatternRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordPatternRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | DOUBLE_DOT | LOWER_IDENT
  private static boolean recordPatternRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // LBRACE recordTypeElem* (recordTypeExt COMMA?)? RBRACE
  public static boolean recordType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordType")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_TYPE, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, recordType_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, recordType_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // recordTypeElem*
  private static boolean recordType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordType_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordTypeElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "recordType_1", pos_)) break;
    }
    return true;
  }

  // (recordTypeExt COMMA?)?
  private static boolean recordType_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordType_2")) return false;
    recordType_2_0(builder_, level_ + 1);
    return true;
  }

  // recordTypeExt COMMA?
  private static boolean recordType_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordType_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordTypeExt(builder_, level_ + 1);
    result_ = result_ && recordType_2_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean recordType_2_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordType_2_0_1")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // !(RBRACE | DOUBLE_DOT) recordTypeField (COMMA | &(RBRACE | DOUBLE_DOT))
  static boolean recordTypeElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = recordTypeElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, recordTypeField(builder_, level_ + 1));
    result_ = pinned_ && recordTypeElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::recordTypeFieldRecover);
    return result_ || pinned_;
  }

  // !(RBRACE | DOUBLE_DOT)
  private static boolean recordTypeElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordTypeElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | DOUBLE_DOT
  private static boolean recordTypeElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem_0_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    return result_;
  }

  // COMMA | &(RBRACE | DOUBLE_DOT)
  private static boolean recordTypeElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = recordTypeElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &(RBRACE | DOUBLE_DOT)
  private static boolean recordTypeElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = recordTypeElem_2_1_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | DOUBLE_DOT
  private static boolean recordTypeElem_2_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem_2_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT (LOWER_IDENT | NAMED_UNDERSCORE)?
  public static boolean recordTypeExt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExt")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && recordTypeExt_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, RECORD_TYPE_EXT, result_);
    return result_;
  }

  // (LOWER_IDENT | NAMED_UNDERSCORE)?
  private static boolean recordTypeExt_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExt_1")) return false;
    recordTypeExt_1_0(builder_, level_ + 1);
    return true;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE
  private static boolean recordTypeExt_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExt_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT OP_COLON typeAnno
  public static boolean recordTypeField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeField")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_TYPE_FIELD, null);
    result_ = consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && typeAnno(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !(RBRACE | DOUBLE_DOT | LOWER_IDENT)
  static boolean recordTypeFieldRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordTypeFieldRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | DOUBLE_DOT | LOWER_IDENT
  private static boolean recordTypeFieldRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // LBRACE requiresElem* RBRACE
  static boolean requiresBrace(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresBrace")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, requiresBrace_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // requiresElem*
  private static boolean requiresBrace_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresBrace_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!requiresElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "requiresBrace_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACE requiresEntry (COMMA | &RBRACE)
  static boolean requiresElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = requiresElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, requiresEntry(builder_, level_ + 1));
    result_ = pinned_ && requiresElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::requiresRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean requiresElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean requiresElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = requiresElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean requiresElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // requiresForClause? LOWER_IDENT OP_COLON typeAnno
  public static boolean requiresEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresEntry")) return false;
    if (!nextTokenIs(builder_, "<requires entry>", LBRACK, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, REQUIRES_ENTRY, "<requires entry>");
    result_ = requiresEntry_0(builder_, level_ + 1);
    result_ = result_ && consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 3
    result_ = result_ && typeAnno(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // requiresForClause?
  private static boolean requiresEntry_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresEntry_0")) return false;
    requiresForClause(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // UPPER_IDENT OP_COLON LOWER_IDENT
  public static boolean requiresForAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForAlias")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, REQUIRES_FOR_ALIAS, null);
    result_ = consumeTokens(builder_, 2, UPPER_IDENT, OP_COLON, LOWER_IDENT);
    pinned_ = result_; // pin = 2
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // LBRACK requiresForElem+ RBRACK KW_FOR
  public static boolean requiresForClause(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForClause")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, REQUIRES_FOR_CLAUSE, null);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, requiresForClause_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeTokens(builder_, -1, RBRACK, KW_FOR)) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // requiresForElem+
  private static boolean requiresForClause_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForClause_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = requiresForElem(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!requiresForElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "requiresForClause_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACK requiresForAlias (COMMA | &RBRACK)
  static boolean requiresForElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = requiresForElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, requiresForAlias(builder_, level_ + 1));
    result_ = pinned_ && requiresForElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::requiresForRecover);
    return result_ || pinned_;
  }

  // !RBRACK
  private static boolean requiresForElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACK
  private static boolean requiresForElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = requiresForElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACK
  private static boolean requiresForElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACK | UPPER_IDENT)
  static boolean requiresForRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiresForRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | UPPER_IDENT
  private static boolean requiresForRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | LBRACK | LOWER_IDENT)
  static boolean requiresRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiresRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | LBRACK | LOWER_IDENT
  private static boolean requiresRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, LBRACK);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // KW_RETURN expr
  public static boolean returnStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "returnStmt")) return false;
    if (!nextTokenIs(builder_, KW_RETURN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RETURN_STMT, null);
    result_ = consumeToken(builder_, KW_RETURN);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // header? rootStmt*
  static boolean root(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "root")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = root_0(builder_, level_ + 1);
    result_ = result_ && root_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // header?
  private static boolean root_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "root_0")) return false;
    header(builder_, level_ + 1);
    return true;
  }

  // rootStmt*
  private static boolean root_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "root_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!rootStmt(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "root_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !<<eof>> statement
  static boolean rootStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStmt")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = rootStmt_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && statement(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::rootStmtRecover);
    return result_ || pinned_;
  }

  // !<<eof>>
  private static boolean rootStmt_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStmt_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !eof(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !statementFirst
  static boolean rootStmtRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStmtRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !statementFirst(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // importStatement | keywordStmt | valueAnnotation | typeDecl | varDecl | valueDecl | expr
  static boolean statement(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "statement")) return false;
    boolean result_;
    result_ = importStatement(builder_, level_ + 1);
    if (!result_) result_ = keywordStmt(builder_, level_ + 1);
    if (!result_) result_ = valueAnnotation(builder_, level_ + 1);
    if (!result_) result_ = typeDecl(builder_, level_ + 1);
    if (!result_) result_ = varDecl(builder_, level_ + 1);
    if (!result_) result_ = valueDecl(builder_, level_ + 1);
    if (!result_) result_ = expr(builder_, level_ + 1, -1);
    return result_;
  }

  /* ********************************************************** */
  // KW_IMPORT | KW_EXPECT | KW_CRASH | KW_RETURN | KW_WHILE | KW_BREAK
  //                          | KW_VAR | UNDERSCORE | exprFirst
  static boolean statementFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "statementFirst")) return false;
    boolean result_;
    result_ = consumeToken(builder_, KW_IMPORT);
    if (!result_) result_ = consumeToken(builder_, KW_EXPECT);
    if (!result_) result_ = consumeToken(builder_, KW_CRASH);
    if (!result_) result_ = consumeToken(builder_, KW_RETURN);
    if (!result_) result_ = consumeToken(builder_, KW_WHILE);
    if (!result_) result_ = consumeToken(builder_, KW_BREAK);
    if (!result_) result_ = consumeToken(builder_, KW_VAR);
    if (!result_) result_ = consumeToken(builder_, UNDERSCORE);
    if (!result_) result_ = exprFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // STRING_PART | stringInterpolation
  static boolean stringElement(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "stringElement")) return false;
    if (!nextTokenIs(builder_, "", OPEN_STRING_INTERPOLATION, STRING_PART)) return false;
    boolean result_;
    result_ = consumeToken(builder_, STRING_PART);
    if (!result_) result_ = stringInterpolation(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // OPEN_STRING_INTERPOLATION expr CLOSE_STRING_INTERPOLATION
  public static boolean stringInterpolation(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "stringInterpolation")) return false;
    if (!nextTokenIs(builder_, OPEN_STRING_INTERPOLATION)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OPEN_STRING_INTERPOLATION);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    result_ = result_ && consumeToken(builder_, CLOSE_STRING_INTERPOLATION);
    exit_section_(builder_, marker_, STRING_INTERPOLATION, result_);
    return result_;
  }

  /* ********************************************************** */
  // UPPER_IDENT NO_SPACE_DOT_UPPER_IDENT* tagPatternArgs?
  public static boolean tagPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPattern")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && tagPattern_1(builder_, level_ + 1);
    result_ = result_ && tagPattern_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, TAG_PATTERN, result_);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT*
  private static boolean tagPattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPattern_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT)) break;
      if (!empty_element_parsed_guard_(builder_, "tagPattern_1", pos_)) break;
    }
    return true;
  }

  // tagPatternArgs?
  private static boolean tagPattern_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPattern_2")) return false;
    tagPatternArgs(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // !RPAREN pattern (COMMA | &RPAREN)
  static boolean tagPatternArg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArg")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tagPatternArg_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, pattern(builder_, level_ + 1));
    result_ = pinned_ && tagPatternArg_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::patternParenRecover);
    return result_ || pinned_;
  }

  // !RPAREN
  private static boolean tagPatternArg_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArg_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN
  private static boolean tagPatternArg_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArg_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = tagPatternArg_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean tagPatternArg_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArg_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // NO_SPACE_LPAREN tagPatternArg* RPAREN
  public static boolean tagPatternArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArgs")) return false;
    if (!nextTokenIs(builder_, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TAG_PATTERN_ARGS, null);
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, tagPatternArgs_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // tagPatternArg*
  private static boolean tagPatternArgs_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArgs_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tagPatternArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tagPatternArgs_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !(RBRACK | DOUBLE_DOT) tagUnionMember (COMMA | &(RBRACK | DOUBLE_DOT))
  static boolean tagUnionElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tagUnionElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, tagUnionMember(builder_, level_ + 1));
    result_ = pinned_ && tagUnionElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::tagUnionMemberRecover);
    return result_ || pinned_;
  }

  // !(RBRACK | DOUBLE_DOT)
  private static boolean tagUnionElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !tagUnionElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | DOUBLE_DOT
  private static boolean tagUnionElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem_0_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    return result_;
  }

  // COMMA | &(RBRACK | DOUBLE_DOT)
  private static boolean tagUnionElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = tagUnionElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &(RBRACK | DOUBLE_DOT)
  private static boolean tagUnionElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = tagUnionElem_2_1_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | DOUBLE_DOT
  private static boolean tagUnionElem_2_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem_2_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT (LOWER_IDENT | NAMED_UNDERSCORE)?
  public static boolean tagUnionExt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionExt")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && tagUnionExt_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, TAG_UNION_EXT, result_);
    return result_;
  }

  // (LOWER_IDENT | NAMED_UNDERSCORE)?
  private static boolean tagUnionExt_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionExt_1")) return false;
    tagUnionExt_1_0(builder_, level_ + 1);
    return true;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE
  private static boolean tagUnionExt_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionExt_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // UPPER_IDENT typeArguments?
  public static boolean tagUnionMember(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMember")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && tagUnionMember_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, TAG_UNION_MEMBER, result_);
    return result_;
  }

  // typeArguments?
  private static boolean tagUnionMember_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMember_1")) return false;
    typeArguments(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // !(RBRACK | DOUBLE_DOT | UPPER_IDENT)
  static boolean tagUnionMemberRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMemberRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !tagUnionMemberRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | DOUBLE_DOT | UPPER_IDENT
  private static boolean tagUnionMemberRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMemberRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // LBRACK tagUnionElem* (tagUnionExt COMMA?)? RBRACK
  public static boolean tagUnionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TAG_UNION_TYPE, null);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, tagUnionType_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, tagUnionType_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // tagUnionElem*
  private static boolean tagUnionType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tagUnionElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tagUnionType_1", pos_)) break;
    }
    return true;
  }

  // (tagUnionExt COMMA?)?
  private static boolean tagUnionType_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType_2")) return false;
    tagUnionType_2_0(builder_, level_ + 1);
    return true;
  }

  // tagUnionExt COMMA?
  private static boolean tagUnionType_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tagUnionExt(builder_, level_ + 1);
    result_ = result_ && tagUnionType_2_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean tagUnionType_2_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType_2_0_1")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // string | LOWER_IDENT | KW_APP
  public static boolean targetFile(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFile")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_FILE, "<target file>");
    result_ = string(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, KW_APP);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACK targetFile (COMMA | &RBRACK)
  static boolean targetFileElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = targetFileElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetFile(builder_, level_ + 1));
    result_ = pinned_ && targetFileElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::targetFileRecover);
    return result_ || pinned_;
  }

  // !RBRACK
  private static boolean targetFileElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACK
  private static boolean targetFileElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = targetFileElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACK
  private static boolean targetFileElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACK | STRING_START | LOWER_IDENT | KW_APP)
  static boolean targetFileRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !targetFileRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | STRING_START | LOWER_IDENT | KW_APP
  private static boolean targetFileRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, STRING_START);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, KW_APP);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACE targetLinkEntry (COMMA | &RBRACE)
  static boolean targetLinkElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = targetLinkElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetLinkEntry(builder_, level_ + 1));
    result_ = pinned_ && targetLinkElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::braceLowerIdentRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean targetLinkElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean targetLinkElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = targetLinkElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean targetLinkElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT OP_COLON LBRACK targetFileElem* RBRACK
  public static boolean targetLinkEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkEntry")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_LINK_ENTRY, null);
    result_ = consumeTokens(builder_, 3, LOWER_IDENT, OP_COLON, LBRACK);
    pinned_ = result_; // pin = 3
    result_ = result_ && report_error_(builder_, targetLinkEntry_3(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // targetFileElem*
  private static boolean targetLinkEntry_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkEntry_3")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!targetFileElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "targetLinkEntry_3", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // LBRACE targetLinkElem* RBRACE
  public static boolean targetLinkType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkType")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_LINK_TYPE, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetLinkType_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // targetLinkElem*
  private static boolean targetLinkType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetLinkType_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!targetLinkElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "targetLinkType_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACE targetsField (COMMA | &RBRACE)
  static boolean targetsElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = targetsElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetsField(builder_, level_ + 1));
    result_ = pinned_ && targetsElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::braceLowerIdentRecover);
    return result_ || pinned_;
  }

  // !RBRACE
  private static boolean targetsElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean targetsElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = targetsElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean targetsElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT OP_COLON (string | targetLinkType)
  public static boolean targetsField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsField")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGETS_FIELD, null);
    result_ = consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && targetsField_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // string | targetLinkType
  private static boolean targetsField_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsField_2")) return false;
    boolean result_;
    result_ = string(builder_, level_ + 1);
    if (!result_) result_ = targetLinkType(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !RPAREN expr (COMMA | &RPAREN)
  static boolean tupleExprElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExprElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tupleExprElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, expr(builder_, level_ + 1, -1));
    result_ = pinned_ && tupleExprElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::exprParenRecover);
    return result_ || pinned_;
  }

  // !RPAREN
  private static boolean tupleExprElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExprElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN
  private static boolean tupleExprElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExprElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = tupleExprElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean tupleExprElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExprElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // (NO_SPACE_LPAREN | LPAREN) tuplePatternElem* RPAREN
  public static boolean tuplePattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePattern")) return false;
    if (!nextTokenIs(builder_, "<tuple pattern>", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, TUPLE_PATTERN, "<tuple pattern>");
    result_ = tuplePattern_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, tuplePattern_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_LPAREN | LPAREN
  private static boolean tuplePattern_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePattern_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  // tuplePatternElem*
  private static boolean tuplePattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePattern_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tuplePatternElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tuplePattern_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RPAREN pattern (COMMA | &RPAREN)
  static boolean tuplePatternElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePatternElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tuplePatternElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, pattern(builder_, level_ + 1));
    result_ = pinned_ && tuplePatternElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::patternParenRecover);
    return result_ || pinned_;
  }

  // !RPAREN
  private static boolean tuplePatternElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePatternElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN
  private static boolean tuplePatternElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePatternElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = tuplePatternElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean tuplePatternElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePatternElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // (NO_SPACE_LPAREN | LPAREN) tupleTypeElem* RPAREN
  public static boolean tupleType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleType")) return false;
    if (!nextTokenIs(builder_, "<tuple type>", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, TUPLE_TYPE, "<tuple type>");
    result_ = tupleType_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, tupleType_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_LPAREN | LPAREN
  private static boolean tupleType_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleType_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  // tupleTypeElem*
  private static boolean tupleType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleType_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tupleTypeElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tupleType_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RPAREN typeAnno (COMMA | &RPAREN)
  static boolean tupleTypeElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tupleTypeElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, typeAnno(builder_, level_ + 1));
    result_ = pinned_ && tupleTypeElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::typeAnnoParenRecover);
    return result_ || pinned_;
  }

  // !RPAREN
  private static boolean tupleTypeElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN
  private static boolean tupleTypeElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = tupleTypeElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean tupleTypeElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // functionType | primaryType
  static boolean typeAnno(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeAnno")) return false;
    boolean result_;
    result_ = functionType(builder_, level_ + 1);
    if (!result_) result_ = primaryType(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // UPPER_IDENT | LOWER_IDENT | UNDERSCORE | NAMED_UNDERSCORE
  //                         | LBRACE | LBRACK | NO_SPACE_LPAREN | LPAREN
  static boolean typeAnnoFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeAnnoFirst")) return false;
    boolean result_;
    result_ = consumeToken(builder_, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, LBRACE);
    if (!result_) result_ = consumeToken(builder_, LBRACK);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // !(RPAREN | typeAnnoFirst)
  static boolean typeAnnoParenRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeAnnoParenRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !typeAnnoParenRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | typeAnnoFirst
  private static boolean typeAnnoParenRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeAnnoParenRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = typeAnnoFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !RPAREN typeAnno (COMMA | &RPAREN)
  static boolean typeArgument(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgument")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = typeArgument_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, typeAnno(builder_, level_ + 1));
    result_ = pinned_ && typeArgument_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::typeAnnoParenRecover);
    return result_ || pinned_;
  }

  // !RPAREN
  private static boolean typeArgument_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgument_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN
  private static boolean typeArgument_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgument_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = typeArgument_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean typeArgument_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgument_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // NO_SPACE_LPAREN typeArgument* RPAREN
  public static boolean typeArguments(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArguments")) return false;
    if (!nextTokenIs(builder_, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_ARGUMENTS, null);
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, typeArguments_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // typeArgument*
  private static boolean typeArguments_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArguments_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!typeArgument(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeArguments_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // typeHeader (OP_COLON | OP_COLON_EQUAL | OP_DOUBLE_COLON) typeAnno whereClause? associatedBlock?
  public static boolean typeDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeDecl")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_DECL, null);
    result_ = typeHeader(builder_, level_ + 1);
    result_ = result_ && typeDecl_1(builder_, level_ + 1);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, typeAnno(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, typeDecl_3(builder_, level_ + 1)) && result_;
    result_ = pinned_ && typeDecl_4(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // OP_COLON | OP_COLON_EQUAL | OP_DOUBLE_COLON
  private static boolean typeDecl_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeDecl_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_COLON);
    if (!result_) result_ = consumeToken(builder_, OP_COLON_EQUAL);
    if (!result_) result_ = consumeToken(builder_, OP_DOUBLE_COLON);
    return result_;
  }

  // whereClause?
  private static boolean typeDecl_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeDecl_3")) return false;
    whereClause(builder_, level_ + 1);
    return true;
  }

  // associatedBlock?
  private static boolean typeDecl_4(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeDecl_4")) return false;
    associatedBlock(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // primaryType (COMMA primaryType)*
  static boolean typeFnArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeFnArgs")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = primaryType(builder_, level_ + 1);
    result_ = result_ && typeFnArgs_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (COMMA primaryType)*
  private static boolean typeFnArgs_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeFnArgs_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!typeFnArgs_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeFnArgs_1", pos_)) break;
    }
    return true;
  }

  // COMMA primaryType
  private static boolean typeFnArgs_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeFnArgs_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && primaryType(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // UPPER_IDENT typeHeaderArgs?
  public static boolean typeHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeader")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && typeHeader_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, TYPE_HEADER, result_);
    return result_;
  }

  // typeHeaderArgs?
  private static boolean typeHeader_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeader_1")) return false;
    typeHeaderArgs(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // !RPAREN typeParam (COMMA | &RPAREN)
  static boolean typeHeaderArg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArg")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = typeHeaderArg_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, typeParam(builder_, level_ + 1));
    result_ = pinned_ && typeHeaderArg_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::typeParamParenRecover);
    return result_ || pinned_;
  }

  // !RPAREN
  private static boolean typeHeaderArg_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArg_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN
  private static boolean typeHeaderArg_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArg_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = typeHeaderArg_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean typeHeaderArg_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArg_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // (NO_SPACE_LPAREN | LPAREN) typeHeaderArg* RPAREN
  public static boolean typeHeaderArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArgs")) return false;
    if (!nextTokenIs(builder_, "<type header args>", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_HEADER_ARGS, "<type header args>");
    result_ = typeHeaderArgs_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, typeHeaderArgs_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_LPAREN | LPAREN
  private static boolean typeHeaderArgs_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArgs_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  // typeHeaderArg*
  private static boolean typeHeaderArgs_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArgs_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!typeHeaderArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeHeaderArgs_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // (UPPER_IDENT | LOWER_IDENT) qualifierSegment*
  static boolean typeName(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeName")) return false;
    if (!nextTokenIs(builder_, "", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeName_0(builder_, level_ + 1);
    result_ = result_ && typeName_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // UPPER_IDENT | LOWER_IDENT
  private static boolean typeName_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeName_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  // qualifierSegment*
  private static boolean typeName_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeName_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!qualifierSegment(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeName_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // LOWER_IDENT | NAMED_UNDERSCORE | UNDERSCORE
  public static boolean typeParam(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeParam")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_PARAM, "<type param>");
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, UNDERSCORE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT | NAMED_UNDERSCORE | UNDERSCORE
  static boolean typeParamFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeParamFirst")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // !(RPAREN | typeParamFirst)
  static boolean typeParamParenRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeParamParenRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !typeParamParenRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | typeParamFirst
  private static boolean typeParamParenRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeParamParenRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = typeParamFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // typeName typeArguments?
  public static boolean typeReference(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference")) return false;
    if (!nextTokenIs(builder_, "<type reference>", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_REFERENCE, "<type reference>");
    result_ = typeName(builder_, level_ + 1);
    result_ = result_ && typeReference_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // typeArguments?
  private static boolean typeReference_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference_1")) return false;
    typeArguments(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // UNDERSCORE
  public static boolean underscorePattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "underscorePattern")) return false;
    if (!nextTokenIs(builder_, UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UNDERSCORE);
    exit_section_(builder_, marker_, UNDERSCORE_PATTERN, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_VAR? (LOWER_IDENT | NAMED_UNDERSCORE) OP_COLON typeAnno whereClause?
  public static boolean valueAnnotation(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueAnnotation")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VALUE_ANNOTATION, "<value annotation>");
    result_ = valueAnnotation_0(builder_, level_ + 1);
    result_ = result_ && valueAnnotation_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 3
    result_ = result_ && report_error_(builder_, typeAnno(builder_, level_ + 1));
    result_ = pinned_ && valueAnnotation_4(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // KW_VAR?
  private static boolean valueAnnotation_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueAnnotation_0")) return false;
    consumeToken(builder_, KW_VAR);
    return true;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE
  private static boolean valueAnnotation_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueAnnotation_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  // whereClause?
  private static boolean valueAnnotation_4(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueAnnotation_4")) return false;
    whereClause(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // patternNoAlts OP_ASSIGN expr
  public static boolean valueDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueDecl")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VALUE_DECL, "<value decl>");
    result_ = patternNoAlts(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_ASSIGN);
    pinned_ = result_; // pin = 2
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // KW_VAR LOWER_IDENT OP_ASSIGN expr
  public static boolean varDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varDecl")) return false;
    if (!nextTokenIs(builder_, KW_VAR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VAR_DECL, null);
    result_ = consumeTokens(builder_, 1, KW_VAR, LOWER_IDENT, OP_ASSIGN);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // LOWER_IDENT (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT)
  public static boolean whereAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAlias")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && whereAlias_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, WHERE_ALIAS, result_);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT
  private static boolean whereAlias_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAlias_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // KW_WHERE LBRACK whereClauseElem+ RBRACK
  public static boolean whereClause(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClause")) return false;
    if (!nextTokenIs(builder_, KW_WHERE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHERE_CLAUSE, null);
    result_ = consumeTokens(builder_, 2, KW_WHERE, LBRACK);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, whereClause_2(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // whereClauseElem+
  private static boolean whereClause_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClause_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = whereClauseElem(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!whereClauseElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "whereClause_2", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !RBRACK whereClauseItem (COMMA | &RBRACK)
  static boolean whereClauseElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = whereClauseElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, whereClauseItem(builder_, level_ + 1));
    result_ = pinned_ && whereClauseElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::whereClauseRecover);
    return result_ || pinned_;
  }

  // !RBRACK
  private static boolean whereClauseElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACK
  private static boolean whereClauseElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = whereClauseElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACK
  private static boolean whereClauseElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // whereMethod | whereAlias
  static boolean whereClauseItem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseItem")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    result_ = whereMethod(builder_, level_ + 1);
    if (!result_) result_ = whereAlias(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACK | LOWER_IDENT)
  static boolean whereClauseRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !whereClauseRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | LOWER_IDENT
  private static boolean whereClauseRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT (NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT) OP_COLON typeAnno
  public static boolean whereMethod(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereMethod")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHERE_METHOD, null);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && whereMethod_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 3
    result_ = result_ && typeAnno(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT
  private static boolean whereMethod_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereMethod_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // KW_WHILE  expr expr
  public static boolean whileStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whileStmt")) return false;
    if (!nextTokenIs(builder_, KW_WHILE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHILE_STMT, null);
    result_ = consumeToken(builder_, KW_WHILE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, expr(builder_, level_ + 1, -1));
    result_ = pinned_ && expr(builder_, level_ + 1, -1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // Expression root: expr
  // Operator priority table:
  // 0: BINARY(orExpr)
  // 1: BINARY(andExpr)
  // 2: BINARY(comparisonExpr)
  // 3: BINARY(binQuestionExpr)
  // 4: BINARY(coalesceExpr)
  // 5: BINARY(addExpr)
  // 6: BINARY(modExpr)
  // 7: BINARY(intDivExpr)
  // 8: BINARY(divExpr)
  // 9: BINARY(mulExpr)
  // 10: PREFIX(unaryExpr)
  // 11: POSTFIX(callExpr)
  // 12: POSTFIX(methodCallExpr)
  // 13: POSTFIX(fieldAccessExpr)
  // 14: POSTFIX(tupleAccessExpr)
  // 15: POSTFIX(arrowCallExpr)
  // 16: POSTFIX(questionSuffixExpr)
  // 17: ATOM(typedIntLiteral)
  // 18: ATOM(typedFloatLiteral)
  // 19: ATOM(intLiteral)
  // 20: ATOM(floatLiteral)
  // 21: ATOM(charLiteral)
  // 22: ATOM(string)
  // 23: ATOM(multilineStringExpr)
  // 24: ATOM(qualifiedNameExpr)
  // 25: ATOM(tagExpr)
  // 26: ATOM(identExpr)
  // 27: ATOM(ellipsisExpr)
  // 28: ATOM(ifExpr)
  // 29: PREFIX(matchExpr)
  // 30: ATOM(forExpr)
  // 31: ATOM(lambdaExpr)
  // 32: ATOM(dbgExpr)
  // 33: ATOM(listExpr)
  // 34: ATOM(tupleExpr)
  // 35: ATOM(recordExpr)
  // 36: ATOM(blockExpr)
  public static boolean expr(PsiBuilder builder_, int level_, int priority_) {
    if (!recursion_guard_(builder_, level_, "expr")) return false;
    addVariant(builder_, "<expr>");
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, "<expr>");
    result_ = unaryExpr(builder_, level_ + 1);
    if (!result_) result_ = typedIntLiteral(builder_, level_ + 1);
    if (!result_) result_ = typedFloatLiteral(builder_, level_ + 1);
    if (!result_) result_ = intLiteral(builder_, level_ + 1);
    if (!result_) result_ = floatLiteral(builder_, level_ + 1);
    if (!result_) result_ = charLiteral(builder_, level_ + 1);
    if (!result_) result_ = string(builder_, level_ + 1);
    if (!result_) result_ = multilineStringExpr(builder_, level_ + 1);
    if (!result_) result_ = qualifiedNameExpr(builder_, level_ + 1);
    if (!result_) result_ = tagExpr(builder_, level_ + 1);
    if (!result_) result_ = identExpr(builder_, level_ + 1);
    if (!result_) result_ = ellipsisExpr(builder_, level_ + 1);
    if (!result_) result_ = ifExpr(builder_, level_ + 1);
    if (!result_) result_ = matchExpr(builder_, level_ + 1);
    if (!result_) result_ = forExpr(builder_, level_ + 1);
    if (!result_) result_ = lambdaExpr(builder_, level_ + 1);
    if (!result_) result_ = dbgExpr(builder_, level_ + 1);
    if (!result_) result_ = listExpr(builder_, level_ + 1);
    if (!result_) result_ = tupleExpr(builder_, level_ + 1);
    if (!result_) result_ = recordExpr(builder_, level_ + 1);
    if (!result_) result_ = blockExpr(builder_, level_ + 1);
    pinned_ = result_;
    result_ = result_ && expr_0(builder_, level_ + 1, priority_);
    exit_section_(builder_, level_, marker_, null, result_, pinned_, null);
    return result_ || pinned_;
  }

  public static boolean expr_0(PsiBuilder builder_, int level_, int priority_) {
    if (!recursion_guard_(builder_, level_, "expr_0")) return false;
    boolean result_ = true;
    while (true) {
      Marker marker_ = enter_section_(builder_, level_, _LEFT_, null);
      if (priority_ < 0 && consumeTokenSmart(builder_, KW_OR)) {
        result_ = expr(builder_, level_, -1);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 1 && consumeTokenSmart(builder_, KW_AND)) {
        result_ = expr(builder_, level_, 0);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 2 && comparisonExpr_0(builder_, level_ + 1)) {
        result_ = expr(builder_, level_, 2);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 3 && consumeTokenSmart(builder_, OP_QUESTION)) {
        result_ = expr(builder_, level_, 3);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 4 && consumeTokenSmart(builder_, OP_DOUBLE_QUESTION)) {
        result_ = expr(builder_, level_, 4);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 5 && addExpr_0(builder_, level_ + 1)) {
        result_ = expr(builder_, level_, 5);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 6 && consumeTokenSmart(builder_, OP_PERCENT)) {
        result_ = expr(builder_, level_, 6);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 7 && consumeTokenSmart(builder_, OP_DOUBLE_SLASH)) {
        result_ = expr(builder_, level_, 7);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 8 && consumeTokenSmart(builder_, OP_SLASH)) {
        result_ = expr(builder_, level_, 8);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 9 && consumeTokenSmart(builder_, OP_STAR)) {
        result_ = expr(builder_, level_, 9);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 11 && callArgs(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, CALL_EXPR, result_, true, null);
      }
      else if (priority_ < 12 && methodCallExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, METHOD_CALL_EXPR, result_, true, null);
      }
      else if (priority_ < 13 && fieldAccessExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, FIELD_ACCESS_EXPR, result_, true, null);
      }
      else if (priority_ < 14 && tupleAccessExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, TUPLE_ACCESS_EXPR, result_, true, null);
      }
      else if (priority_ < 15 && arrowCallExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, ARROW_CALL_EXPR, result_, true, null);
      }
      else if (priority_ < 16 && consumeTokenSmart(builder_, NO_SPACE_OP_QUESTION)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, QUESTION_SUFFIX_EXPR, result_, true, null);
      }
      else {
        exit_section_(builder_, level_, marker_, null, false, false, null);
        break;
      }
    }
    return result_;
  }

  // OP_EQUALS | OP_NOT_EQUALS | OP_LESS_THAN | OP_GREATER_THAN
  //                           | OP_LESS_THAN_OR_EQ | OP_GREATER_THAN_OR_EQ
  private static boolean comparisonExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "comparisonExpr_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, OP_EQUALS);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_NOT_EQUALS);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_LESS_THAN);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_GREATER_THAN);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_LESS_THAN_OR_EQ);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_GREATER_THAN_OR_EQ);
    return result_;
  }

  // OP_PLUS | OP_BINARY_MINUS
  private static boolean addExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "addExpr_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, OP_PLUS);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_BINARY_MINUS);
    return result_;
  }

  public static boolean unaryExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "unaryExpr")) return false;
    if (!nextTokenIsSmart(builder_, OP_BANG, OP_UNARY_MINUS)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, null);
    result_ = unaryExpr_0(builder_, level_ + 1);
    pinned_ = result_;
    result_ = pinned_ && expr(builder_, level_, 10);
    exit_section_(builder_, level_, marker_, UNARY_EXPR, result_, pinned_, null);
    return result_ || pinned_;
  }

  // OP_UNARY_MINUS | OP_BANG
  private static boolean unaryExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "unaryExpr_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, OP_UNARY_MINUS);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_BANG);
    return result_;
  }

  // (NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT) callArgs
  private static boolean methodCallExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "methodCallExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = methodCallExpr_0_0(builder_, level_ + 1);
    result_ = result_ && callArgs(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT
  private static boolean methodCallExpr_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "methodCallExpr_0_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, NO_SPACE_DOT_LOWER_IDENT);
    if (!result_) result_ = consumeTokenSmart(builder_, DOT_LOWER_IDENT);
    return result_;
  }

  // NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT
  private static boolean fieldAccessExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fieldAccessExpr_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, NO_SPACE_DOT_LOWER_IDENT);
    if (!result_) result_ = consumeTokenSmart(builder_, DOT_LOWER_IDENT);
    return result_;
  }

  // NO_SPACE_DOT_INT | DOT_INT
  private static boolean tupleAccessExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleAccessExpr_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, NO_SPACE_DOT_INT);
    if (!result_) result_ = consumeTokenSmart(builder_, DOT_INT);
    return result_;
  }

  // OP_ARROW arrowCallTarget
  private static boolean arrowCallExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, OP_ARROW);
    result_ = result_ && arrowCallTarget(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // INT   NO_SPACE_DOT_UPPER_IDENT
  public static boolean typedIntLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typedIntLiteral")) return false;
    if (!nextTokenIsSmart(builder_, INT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokensSmart(builder_, 0, INT, NO_SPACE_DOT_UPPER_IDENT);
    exit_section_(builder_, marker_, TYPED_INT_LITERAL, result_);
    return result_;
  }

  // FLOAT NO_SPACE_DOT_UPPER_IDENT
  public static boolean typedFloatLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typedFloatLiteral")) return false;
    if (!nextTokenIsSmart(builder_, FLOAT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokensSmart(builder_, 0, FLOAT, NO_SPACE_DOT_UPPER_IDENT);
    exit_section_(builder_, marker_, TYPED_FLOAT_LITERAL, result_);
    return result_;
  }

  // INT
  public static boolean intLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "intLiteral")) return false;
    if (!nextTokenIsSmart(builder_, INT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, INT);
    exit_section_(builder_, marker_, INT_LITERAL, result_);
    return result_;
  }

  // FLOAT
  public static boolean floatLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "floatLiteral")) return false;
    if (!nextTokenIsSmart(builder_, FLOAT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, FLOAT);
    exit_section_(builder_, marker_, FLOAT_LITERAL, result_);
    return result_;
  }

  // SINGLE_QUOTE
  public static boolean charLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "charLiteral")) return false;
    if (!nextTokenIsSmart(builder_, SINGLE_QUOTE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, SINGLE_QUOTE);
    exit_section_(builder_, marker_, CHAR_LITERAL, result_);
    return result_;
  }

  // STRING_START stringElement* STRING_END
  public static boolean string(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "string")) return false;
    if (!nextTokenIsSmart(builder_, STRING_START)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, STRING_START);
    result_ = result_ && string_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, STRING_END);
    exit_section_(builder_, marker_, STRING, result_);
    return result_;
  }

  // stringElement*
  private static boolean string_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "string_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!stringElement(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "string_1", pos_)) break;
    }
    return true;
  }

  // MULTILINE_STRING_START multilineStringPart*
  public static boolean multilineStringExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineStringExpr")) return false;
    if (!nextTokenIsSmart(builder_, MULTILINE_STRING_START)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, MULTILINE_STRING_START);
    result_ = result_ && multilineStringExpr_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, MULTILINE_STRING_EXPR, result_);
    return result_;
  }

  // multilineStringPart*
  private static boolean multilineStringExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineStringExpr_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!multilineStringPart(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "multilineStringExpr_1", pos_)) break;
    }
    return true;
  }

  // UPPER_IDENT qualChainSeg+
  public static boolean qualifiedNameExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr")) return false;
    if (!nextTokenIsSmart(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, UPPER_IDENT);
    result_ = result_ && qualifiedNameExpr_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, QUALIFIED_NAME_EXPR, result_);
    return result_;
  }

  // qualChainSeg+
  private static boolean qualifiedNameExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualChainSeg(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!qualChainSeg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "qualifiedNameExpr_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // UPPER_IDENT
  public static boolean tagExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagExpr")) return false;
    if (!nextTokenIsSmart(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, UPPER_IDENT);
    exit_section_(builder_, marker_, TAG_EXPR, result_);
    return result_;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE
  public static boolean identExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "identExpr")) return false;
    if (!nextTokenIsSmart(builder_, LOWER_IDENT, NAMED_UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IDENT_EXPR, "<ident expr>");
    result_ = consumeTokenSmart(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeTokenSmart(builder_, NAMED_UNDERSCORE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // TRIPLE_DOT
  public static boolean ellipsisExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ellipsisExpr")) return false;
    if (!nextTokenIsSmart(builder_, TRIPLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, TRIPLE_DOT);
    exit_section_(builder_, marker_, ELLIPSIS_EXPR, result_);
    return result_;
  }

  // KW_IF expr expr (KW_ELSE expr)?
  public static boolean ifExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_IF)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IF_EXPR, null);
    result_ = consumeTokenSmart(builder_, KW_IF);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, expr(builder_, level_ + 1, -1));
    result_ = pinned_ && report_error_(builder_, expr(builder_, level_ + 1, -1)) && result_;
    result_ = pinned_ && ifExpr_3(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (KW_ELSE expr)?
  private static boolean ifExpr_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifExpr_3")) return false;
    ifExpr_3_0(builder_, level_ + 1);
    return true;
  }

  // KW_ELSE expr
  private static boolean ifExpr_3_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifExpr_3_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, KW_ELSE);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  public static boolean matchExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_MATCH)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, null);
    result_ = consumeTokenSmart(builder_, KW_MATCH);
    pinned_ = result_;
    result_ = pinned_ && expr(builder_, level_, 29);
    result_ = pinned_ && report_error_(builder_, matchExpr_1(builder_, level_ + 1)) && result_;
    exit_section_(builder_, level_, marker_, MATCH_EXPR, result_, pinned_, null);
    return result_ || pinned_;
  }

  // LBRACE matchBranchElem+ RBRACE
  private static boolean matchExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchExpr_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LBRACE);
    result_ = result_ && matchExpr_1_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, RBRACE);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // matchBranchElem+
  private static boolean matchExpr_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchExpr_1_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = matchBranchElem(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!matchBranchElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "matchExpr_1_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // KW_FOR patternNoAlts KW_IN expr expr
  public static boolean forExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "forExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_FOR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, FOR_EXPR, null);
    result_ = consumeTokenSmart(builder_, KW_FOR);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, patternNoAlts(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_IN)) && result_;
    result_ = pinned_ && report_error_(builder_, expr(builder_, level_ + 1, -1)) && result_;
    result_ = pinned_ && expr(builder_, level_ + 1, -1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // OP_BAR lambdaParamElem* OP_BAR expr
  public static boolean lambdaExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaExpr")) return false;
    if (!nextTokenIsSmart(builder_, OP_BAR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LAMBDA_EXPR, null);
    result_ = consumeTokenSmart(builder_, OP_BAR);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, lambdaExpr_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, OP_BAR)) && result_;
    result_ = pinned_ && expr(builder_, level_ + 1, -1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // lambdaParamElem*
  private static boolean lambdaExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaExpr_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!lambdaParamElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "lambdaExpr_1", pos_)) break;
    }
    return true;
  }

  // KW_DBG expr
  public static boolean dbgExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "dbgExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_DBG)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, DBG_EXPR, null);
    result_ = consumeTokenSmart(builder_, KW_DBG);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // LBRACK listExprElem* RBRACK
  public static boolean listExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExpr")) return false;
    if (!nextTokenIsSmart(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LIST_EXPR, null);
    result_ = consumeTokenSmart(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, listExpr_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // listExprElem*
  private static boolean listExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExpr_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!listExprElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "listExpr_1", pos_)) break;
    }
    return true;
  }

  // (NO_SPACE_LPAREN | LPAREN) tupleExprElem* RPAREN
  public static boolean tupleExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExpr")) return false;
    if (!nextTokenIsSmart(builder_, LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, TUPLE_EXPR, "<tuple expr>");
    result_ = tupleExpr_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, tupleExpr_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_LPAREN | LPAREN
  private static boolean tupleExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExpr_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeTokenSmart(builder_, LPAREN);
    return result_;
  }

  // tupleExprElem*
  private static boolean tupleExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExpr_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tupleExprElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tupleExpr_1", pos_)) break;
    }
    return true;
  }

  // LBRACE recordExprBody? RBRACE
  public static boolean recordExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExpr")) return false;
    if (!nextTokenIsSmart(builder_, LBRACE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, LBRACE);
    result_ = result_ && recordExpr_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, RBRACE);
    exit_section_(builder_, marker_, RECORD_EXPR, result_);
    return result_;
  }

  // recordExprBody?
  private static boolean recordExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExpr_1")) return false;
    recordExprBody(builder_, level_ + 1);
    return true;
  }

  // LBRACE blockStmtElem+ RBRACE
  public static boolean blockExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockExpr")) return false;
    if (!nextTokenIsSmart(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, BLOCK_EXPR, null);
    result_ = consumeTokenSmart(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, blockExpr_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // blockStmtElem+
  private static boolean blockExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockExpr_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = blockStmtElem(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!blockStmtElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "blockExpr_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

}
