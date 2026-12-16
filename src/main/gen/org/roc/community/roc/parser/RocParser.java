// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.parser;

import com.intellij.lang.PsiBuilder;
import com.intellij.lang.PsiBuilder.Marker;
import static org.roc.community.roc.psi.RocTypes.*;
import static org.roc.community.roc.parser.RocParserUtil.*;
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
    create_token_set_(ARROW_CALL_EXPR, BINARY_EXPR, BLOCK_EXPR, BREAK_EXPR,
      CALL_EXPR, CHAR_LITERAL, CRASH_EXPR, DBG_EXPR,
      ELLIPSIS_EXPR, EXPR, FIELD_ACCESS_EXPR, FLOAT_LITERAL,
      FOR_EXPR, IDENT_EXPR, IF_EXPR, INT_LITERAL,
      INVALID_DOT_TUPLE_EXPR, LAMBDA_EXPR, LIST_EXPR, MATCH_EXPR,
      METHOD_CALL_EXPR, MULTILINE_STRING_EXPR, OPTIONAL_FIELD_ACCESS_EXPR, PIPE_EXPR,
      QUALIFIED_NAME_EXPR, QUESTION_SUFFIX_EXPR, RECORD_BUILDER_EXPR, RECORD_CONSTRUCTION_EXPR,
      RECORD_EXPR, RETURN_EXPR, STRING, TAG_EXPR,
      TUPLE_ACCESS_EXPR, TUPLE_CONSTRUCTION_EXPR, TUPLE_EXPR, UNARY_EXPR),
  };

  /* ********************************************************** */
  // OP_COLON annotationType parseWhereClause? rejectedAssociatedBlock?
  static boolean aliasTypeTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "aliasTypeTail")) return false;
    if (!nextTokenIs(builder_, OP_COLON)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, annotationType(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, aliasTypeTail_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && aliasTypeTail_3(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // parseWhereClause?
  private static boolean aliasTypeTail_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "aliasTypeTail_2")) return false;
    parseWhereClause(builder_, level_ + 1);
    return true;
  }

  // rejectedAssociatedBlock?
  private static boolean aliasTypeTail_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "aliasTypeTail_3")) return false;
    rejectedAssociatedBlock(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // (OP_BAR patternPrimary)+
  public static boolean alternativesSuffix(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "alternativesSuffix")) return false;
    if (!nextTokenIs(builder_, OP_BAR)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _LEFT_, ALTERNATIVES_PATTERN, null);
    result_ = alternativesSuffix_0(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!alternativesSuffix_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "alternativesSuffix", pos_)) break;
    }
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // OP_BAR patternPrimary
  private static boolean alternativesSuffix_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "alternativesSuffix_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OP_BAR);
    result_ = result_ && patternPrimary(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // (LOWER_IDENT | NAMED_UNDERSCORE) OP_COLON
  static boolean annotationStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "annotationStart")) return false;
    if (!nextTokenIs(builder_, "", LOWER_IDENT, NAMED_UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = annotationStart_0(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_COLON);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE
  private static boolean annotationStart_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "annotationStart_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // <<missingAnnotationType typeOperandAllowed>> | typeAnno
  static boolean annotationType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "annotationType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingAnnotationType(builder_, level_ + 1, RocParser::typeOperandAllowed);
    if (!result_) result_ = typeAnno(builder_, level_ + 1);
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
  // !<<dotDeclAhead>> (arrowFieldTarget | targetName | targetGroup) callArgs*
  static boolean arrowCallTarget(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallTarget")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = arrowCallTarget_0(builder_, level_ + 1);
    result_ = result_ && arrowCallTarget_1(builder_, level_ + 1);
    result_ = result_ && arrowCallTarget_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !<<dotDeclAhead>>
  private static boolean arrowCallTarget_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallTarget_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !dotDeclAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // arrowFieldTarget | targetName | targetGroup
  private static boolean arrowCallTarget_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallTarget_1")) return false;
    boolean result_;
    result_ = arrowFieldTarget(builder_, level_ + 1);
    if (!result_) result_ = targetName(builder_, level_ + 1);
    if (!result_) result_ = targetGroup(builder_, level_ + 1);
    return result_;
  }

  // callArgs*
  private static boolean arrowCallTarget_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallTarget_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!callArgs(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "arrowCallTarget_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // <<arrowFieldAhead>> identExpr NO_SPACE_DOT_LOWER_IDENT
  public static boolean arrowFieldTarget(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowFieldTarget")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, FIELD_ACCESS_EXPR, "<arrow field target>");
    result_ = arrowFieldAhead(builder_, level_ + 1);
    result_ = result_ && identExpr(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // KW_AS LOWER_IDENT
  public static boolean asSuffix(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "asSuffix")) return false;
    if (!nextTokenIs(builder_, KW_AS)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _LEFT_, AS_PATTERN, null);
    result_ = consumeTokens(builder_, 0, KW_AS, LOWER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // DOT LBRACE scopedAssociatedItems operandRBrace
  public static boolean associatedBlock(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedBlock")) return false;
    if (!nextTokenIs(builder_, DOT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, ASSOCIATED_BLOCK, null);
    result_ = consumeTokens(builder_, 2, DOT, LBRACE);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, scopedAssociatedItems(builder_, level_ + 1));
    result_ = pinned_ && operandRBrace(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // expectStmt | valueAnnotation | whereAliasDecl | rootTypeDecl | valueDecl
  static boolean associatedItem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItem")) return false;
    boolean result_;
    result_ = expectStmt(builder_, level_ + 1);
    if (!result_) result_ = valueAnnotation(builder_, level_ + 1);
    if (!result_) result_ = whereAliasDecl(builder_, level_ + 1);
    if (!result_) result_ = rootTypeDecl(builder_, level_ + 1);
    if (!result_) result_ = valueDecl(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | <<operandGroupEnd>>) associatedItem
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

  // !(RBRACE | <<operandGroupEnd>>)
  private static boolean associatedItemElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !associatedItemElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | <<operandGroupEnd>>
  private static boolean associatedItemElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemElem_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | <<operandGroupEnd>> | KW_VAR | KW_EXPECT | patternFirst)
  static boolean associatedItemRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !associatedItemRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | <<operandGroupEnd>> | KW_VAR | KW_EXPECT | patternFirst
  private static boolean associatedItemRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItemRecover_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, KW_VAR);
    if (!result_) result_ = consumeToken(builder_, KW_EXPECT);
    if (!result_) result_ = patternFirst(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // associatedItemElem*
  static boolean associatedItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "associatedItems")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!associatedItemElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "associatedItems", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // DOUBLE_DOT <<countPatternPrimary>>
  public static boolean bareRecordRest(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "bareRecordRest")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && countPatternPrimary(builder_, level_ + 1);
    exit_section_(builder_, marker_, REST_PATTERN, result_);
    return result_;
  }

  /* ********************************************************** */
  // mulOp | OP_PLUS
  //                    | OP_BINARY_MINUS | OP_DOUBLE_QUESTION | OP_QUESTION | OP_EQUALS
  //                    | OP_NOT_EQUALS | OP_LESS_THAN | OP_GREATER_THAN | OP_LESS_THAN_OR_EQ
  //                    | OP_GREATER_THAN_OR_EQ | KW_AND | KW_OR | rangeOp
  static boolean binaryOp(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "binaryOp")) return false;
    boolean result_;
    result_ = mulOp(builder_, level_ + 1);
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
    if (!result_) result_ = rangeOp(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // blockStmtElem+
  static boolean blockItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockItems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = blockStmtElem(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!blockStmtElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "blockItems", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // keywordStmt | valueAnnotation | whereAliasDecl | blockTypeDecl | varDecl | valueDecl | <<braceEntry expr>>
  static boolean blockStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmt")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = keywordStmt(builder_, level_ + 1);
    if (!result_) result_ = valueAnnotation(builder_, level_ + 1);
    if (!result_) result_ = whereAliasDecl(builder_, level_ + 1);
    if (!result_) result_ = blockTypeDecl(builder_, level_ + 1);
    if (!result_) result_ = varDecl(builder_, level_ + 1);
    if (!result_) result_ = valueDecl(builder_, level_ + 1);
    if (!result_) result_ = braceEntry(builder_, level_ + 1, expr_parser_);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | <<operandGroupEnd>>) blockStmt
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

  // !(RBRACE | <<operandGroupEnd>>)
  private static boolean blockStmtElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !blockStmtElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | <<operandGroupEnd>>
  private static boolean blockStmtElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtElem_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_VAR | KW_EXPECT | KW_WHILE | UNDERSCORE | exprFirst
  static boolean blockStmtFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtFirst")) return false;
    boolean result_;
    result_ = consumeToken(builder_, KW_VAR);
    if (!result_) result_ = consumeToken(builder_, KW_EXPECT);
    if (!result_) result_ = consumeToken(builder_, KW_WHILE);
    if (!result_) result_ = consumeToken(builder_, UNDERSCORE);
    if (!result_) result_ = exprFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | <<operandGroupEnd>> | blockStmtFirst)
  static boolean blockStmtRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !blockStmtRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | <<operandGroupEnd>> | blockStmtFirst
  private static boolean blockStmtRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockStmtRecover_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = blockStmtFirst(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<blockTypeAhead>> typeDecl
  static boolean blockTypeDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockTypeDecl")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = blockTypeAhead(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && typeDecl(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !(headerBraceEnd | LOWER_IDENT)
  static boolean braceLowerIdentRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "braceLowerIdentRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !braceLowerIdentRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // headerBraceEnd | LOWER_IDENT
  private static boolean braceLowerIdentRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "braceLowerIdentRecover_0")) return false;
    boolean result_;
    result_ = headerBraceEnd(builder_, level_ + 1);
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
  // !(RPAREN | <<operandGroupEnd>>) expr (COMMA | &RPAREN | <<operandGroupEnd>>)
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

  // !(RPAREN | <<operandGroupEnd>>)
  private static boolean callArg_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArg_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !callArg_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | <<operandGroupEnd>>
  private static boolean callArg_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArg_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA | &RPAREN | <<operandGroupEnd>>
  private static boolean callArg_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArg_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = callArg_2_1(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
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
  // callArg*
  static boolean callArgList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArgList")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!callArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "callArgList", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // NO_SPACE_LPAREN scopedCallArgs operandRParen
  static boolean callArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "callArgs")) return false;
    if (!nextTokenIs(builder_, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, scopedCallArgs(builder_, level_ + 1));
    result_ = pinned_ && operandRParen(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !constructionArgEnd expr (COMMA | &RPAREN | <<operandGroupEnd>>)
  static boolean constructionArg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArg")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = constructionArg_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, expr(builder_, level_ + 1, -1));
    result_ = pinned_ && constructionArg_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::constructionArgRecover);
    return result_ || pinned_;
  }

  // !constructionArgEnd
  private static boolean constructionArg_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArg_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !constructionArgEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN | <<operandGroupEnd>>
  private static boolean constructionArg_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArg_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = constructionArg_2_1(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RPAREN
  private static boolean constructionArg_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArg_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // RPAREN | RBRACE | RBRACK | <<operandGroupEnd>> | <<dotDeclAhead>>
  static boolean constructionArgEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArgEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = dotDeclAhead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // constructionArg*
  static boolean constructionArgList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArgList")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!constructionArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "constructionArgList", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !(constructionArgEnd | exprFirst)
  static boolean constructionArgRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArgRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !constructionArgRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // constructionArgEnd | exprFirst
  private static boolean constructionArgRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArgRecover_0")) return false;
    boolean result_;
    result_ = constructionArgEnd(builder_, level_ + 1);
    if (!result_) result_ = exprFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // (NO_SPACE_LPAREN | LPAREN) scopedConstructionArgs operandRParen
  static boolean constructionArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArgs")) return false;
    if (!nextTokenIs(builder_, "", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = constructionArgs_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, scopedConstructionArgs(builder_, level_ + 1));
    result_ = pinned_ && operandRParen(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_LPAREN | LPAREN
  private static boolean constructionArgs_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constructionArgs_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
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
  // KW_DBG expr
  public static boolean dbgStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "dbgStmt")) return false;
    if (!nextTokenIs(builder_, KW_DBG)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, DBG_STMT, null);
    result_ = consumeToken(builder_, KW_DBG);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // typeArrow functionResult
  public static boolean directFunctionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "directFunctionType")) return false;
    if (!nextTokenIs(builder_, "<function type>", OP_ARROW, OP_FAT_ARROW)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _LEFT_, FUNCTION_TYPE, "<function type>");
    result_ = typeArrow(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && functionResult(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // &OPEN_STRING_INTERPOLATION noStringInterpolation
  static boolean disallowedInterpolation(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "disallowedInterpolation")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = disallowedInterpolation_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && noStringInterpolation(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::plainStringRecover);
    return result_ || pinned_;
  }

  // &OPEN_STRING_INTERPOLATION
  private static boolean disallowedInterpolation_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "disallowedInterpolation_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeTokenFast(builder_, OPEN_STRING_INTERPOLATION);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT
  static boolean dottedUpper(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "dottedUpper")) return false;
    if (!nextTokenIs(builder_, "", DOT_UPPER_IDENT, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // ()
  static boolean emptyTagPatternTail(PsiBuilder builder_, int level_) {
    return true;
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
  // LOWER_IDENT exposedLowerAlias?
  //               | UPPER_IDENT (NO_SPACE_DOT_UPPER_IDENT | NO_SPACE_DOT_LOWER_IDENT)* (exposedUpperAlias | DOT_STAR)?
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

  // LOWER_IDENT exposedLowerAlias?
  private static boolean exposedItem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && exposedItem_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // exposedLowerAlias?
  private static boolean exposedItem_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_0_1")) return false;
    exposedLowerAlias(builder_, level_ + 1);
    return true;
  }

  // UPPER_IDENT (NO_SPACE_DOT_UPPER_IDENT | NO_SPACE_DOT_LOWER_IDENT)* (exposedUpperAlias | DOT_STAR)?
  private static boolean exposedItem_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && exposedItem_1_1(builder_, level_ + 1);
    result_ = result_ && exposedItem_1_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (NO_SPACE_DOT_UPPER_IDENT | NO_SPACE_DOT_LOWER_IDENT)*
  private static boolean exposedItem_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!exposedItem_1_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "exposedItem_1_1", pos_)) break;
    }
    return true;
  }

  // NO_SPACE_DOT_UPPER_IDENT | NO_SPACE_DOT_LOWER_IDENT
  private static boolean exposedItem_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    return result_;
  }

  // (exposedUpperAlias | DOT_STAR)?
  private static boolean exposedItem_1_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1_2")) return false;
    exposedItem_1_2_0(builder_, level_ + 1);
    return true;
  }

  // exposedUpperAlias | DOT_STAR
  private static boolean exposedItem_1_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItem_1_2_0")) return false;
    boolean result_;
    result_ = exposedUpperAlias(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, DOT_STAR);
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
  // !(exposedListEnd | exposedItemFirst)
  static boolean exposedItemRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItemRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !exposedItemRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // exposedListEnd | exposedItemFirst
  private static boolean exposedItemRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedItemRecover_0")) return false;
    boolean result_;
    result_ = exposedListEnd(builder_, level_ + 1);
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
  // !exposedListEnd exposedItem (COMMA | &RBRACK)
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

  // !exposedListEnd
  private static boolean exposedListElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedListElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !exposedListEnd(builder_, level_ + 1);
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
  // RBRACK | LBRACE | headerListEnd | headerDeclarationStart
  static boolean exposedListEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedListEnd")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, LBRACE);
    if (!result_) result_ = headerListEnd(builder_, level_ + 1);
    if (!result_) result_ = headerDeclarationStart(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // KW_AS LOWER_IDENT
  static boolean exposedLowerAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedLowerAlias")) return false;
    if (!nextTokenIs(builder_, KW_AS)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeTokens(builder_, 1, KW_AS, LOWER_IDENT);
    pinned_ = result_; // pin = 1
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // KW_AS UPPER_IDENT
  static boolean exposedUpperAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exposedUpperAlias")) return false;
    if (!nextTokenIs(builder_, KW_AS)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeTokens(builder_, 1, KW_AS, UPPER_IDENT);
    pinned_ = result_; // pin = 1
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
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
  // !(RBRACK | <<operandGroupEnd>> | exprFirst)
  static boolean exprBracketRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprBracketRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !exprBracketRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | <<operandGroupEnd>> | exprFirst
  private static boolean exprBracketRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprBracketRecover_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = exprFirst(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // INT | FLOAT | SINGLE_QUOTE | STRING_START | MULTILINE_STRING_START
  //                     | LOWER_IDENT | UPPER_IDENT | NAMED_UNDERSCORE | TRIPLE_DOT
  //                     | KW_IF | KW_MATCH | forKeyword | KW_DBG | KW_RETURN | KW_CRASH | KW_BREAK | OP_BAR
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
    if (!result_) result_ = forKeyword(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, KW_DBG);
    if (!result_) result_ = consumeToken(builder_, KW_RETURN);
    if (!result_) result_ = consumeToken(builder_, KW_CRASH);
    if (!result_) result_ = consumeToken(builder_, KW_BREAK);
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
  // NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT
  static boolean exprLowerSegment(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprLowerSegment")) return false;
    if (!nextTokenIs(builder_, "", DOT_LOWER_IDENT, NO_SPACE_DOT_LOWER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // !(RPAREN | <<operandGroupEnd>> | exprFirst)
  static boolean exprParenRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprParenRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !exprParenRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | <<operandGroupEnd>> | exprFirst
  private static boolean exprParenRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprParenRecover_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = exprFirst(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT
  static boolean exprUpperSegment(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "exprUpperSegment")) return false;
    if (!nextTokenIs(builder_, "", DOT_UPPER_IDENT, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // OP_QUESTION | NO_SPACE_OP_QUESTION
  static boolean fieldQuestion(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fieldQuestion")) return false;
    if (!nextTokenIs(builder_, "", NO_SPACE_OP_QUESTION, OP_QUESTION)) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_QUESTION);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_OP_QUESTION);
    return result_;
  }

  /* ********************************************************** */
  // plainString KW_AS LOWER_IDENT OP_COLON fileImportType
  public static boolean fileImport(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImport")) return false;
    if (!nextTokenIs(builder_, STRING_START)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, FILE_IMPORT, null);
    result_ = plainString(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, consumeTokens(builder_, -1, KW_AS, LOWER_IDENT, OP_COLON));
    result_ = pinned_ && fileImportType(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !fileImportByteEnd 'U8' &RPAREN
  static boolean fileImportByteArg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportByteArg")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = fileImportByteArg_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, consumeToken(builder_, "U8"));
    result_ = pinned_ && fileImportByteArg_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::fileImportByteRecover);
    return result_ || pinned_;
  }

  // !fileImportByteEnd
  private static boolean fileImportByteArg_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportByteArg_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !fileImportByteEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // &RPAREN
  private static boolean fileImportByteArg_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportByteArg_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // RPAREN | RBRACE | rootStmtFirst
  static boolean fileImportByteEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportByteEnd")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = rootStmtFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !fileImportByteEnd
  static boolean fileImportByteRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportByteRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !fileImportByteEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // 'List' (NO_SPACE_LPAREN | LPAREN) fileImportByteArg RPAREN
  static boolean fileImportBytesType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportBytesType")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, "List");
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, fileImportBytesType_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, fileImportByteArg(builder_, level_ + 1)) && result_;
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_LPAREN | LPAREN
  private static boolean fileImportBytesType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportBytesType_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // 'Str' | fileImportBytesType
  public static boolean fileImportType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fileImportType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, FILE_IMPORT_TYPE, "<file import type>");
    result_ = consumeToken(builder_, "Str");
    if (!result_) result_ = fileImportBytesType(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // <<missingOperandPart '"a for body"'>> | requiredExpr
  static boolean forBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "forBody")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingOperandPart(builder_, level_ + 1, "a for body");
    if (!result_) result_ = requiredExpr(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_FOR | KW_FOR_BANG
  static boolean forKeyword(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "forKeyword")) return false;
    if (!nextTokenIs(builder_, "", KW_FOR, KW_FOR_BANG)) return false;
    boolean result_;
    result_ = consumeToken(builder_, KW_FOR);
    if (!result_) result_ = consumeToken(builder_, KW_FOR_BANG);
    return result_;
  }

  /* ********************************************************** */
  // patternNoAlts KW_IN requiredExpr forBody
  static boolean forOperands(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "forOperands")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = patternNoAlts(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, consumeToken(builder_, KW_IN));
    result_ = pinned_ && report_error_(builder_, requiredExpr(builder_, level_ + 1)) && result_;
    result_ = pinned_ && forBody(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // forKeyword forOperands
  public static boolean forStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "forStmt")) return false;
    if (!nextTokenIs(builder_, "<for stmt>", KW_FOR, KW_FOR_BANG)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, FOR_STMT, "<for stmt>");
    result_ = forKeyword(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && forOperands(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !<<matchDeclarationAhead>> expr
  static boolean fullMatchSubject(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fullMatchSubject")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = fullMatchSubject_0(builder_, level_ + 1);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !<<matchDeclarationAhead>>
  private static boolean fullMatchSubject_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "fullMatchSubject_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !matchDeclarationAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // <<missingFunctionResult typeOperandAllowed>> | primaryType
  static boolean functionResult(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "functionResult")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingFunctionResult(builder_, level_ + 1, RocParser::typeOperandAllowed);
    if (!result_) result_ = primaryType(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // (typeFnArgs | typeArrow) functionResult
  public static boolean functionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "functionType")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _LEFT_, FUNCTION_TYPE, "<function type>");
    result_ = functionType_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && functionResult(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // typeFnArgs | typeArrow
  private static boolean functionType_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "functionType_0")) return false;
    boolean result_;
    result_ = typeFnArgs(builder_, level_ + 1);
    if (!result_) result_ = typeArrow(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // appHeader | moduleHeader | packageHeader | hostedHeader | parsePlatformHeader
  public static boolean header(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "header")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, HEADER, "<header>");
    result_ = appHeader(builder_, level_ + 1);
    if (!result_) result_ = moduleHeader(builder_, level_ + 1);
    if (!result_) result_ = packageHeader(builder_, level_ + 1);
    if (!result_) result_ = hostedHeader(builder_, level_ + 1);
    if (!result_) result_ = parsePlatformHeader(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // RBRACE | headerListEnd
  static boolean headerBraceEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "headerBraceEnd")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = headerListEnd(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // statementKeyword | annotationStart | typeHeaderStart | upperValueDeclStart | whereAliasStart
  static boolean headerDeclarationStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "headerDeclarationStart")) return false;
    boolean result_;
    result_ = statementKeyword(builder_, level_ + 1);
    if (!result_) result_ = annotationStart(builder_, level_ + 1);
    if (!result_) result_ = typeHeaderStart(builder_, level_ + 1);
    if (!result_) result_ = upperValueDeclStart(builder_, level_ + 1);
    if (!result_) result_ = whereAliasStart(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // KW_REQUIRES | KW_EXPOSES | KW_PACKAGES | KW_PROVIDES | KW_HOSTED | KW_TARGETS
  //                                  | statementKeyword | simpleDeclStart | upperValueDeclStart | whereAliasStart
  static boolean headerListEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "headerListEnd")) return false;
    boolean result_;
    result_ = consumeToken(builder_, KW_REQUIRES);
    if (!result_) result_ = consumeToken(builder_, KW_EXPOSES);
    if (!result_) result_ = consumeToken(builder_, KW_PACKAGES);
    if (!result_) result_ = consumeToken(builder_, KW_PROVIDES);
    if (!result_) result_ = consumeToken(builder_, KW_HOSTED);
    if (!result_) result_ = consumeToken(builder_, KW_TARGETS);
    if (!result_) result_ = statementKeyword(builder_, level_ + 1);
    if (!result_) result_ = simpleDeclStart(builder_, level_ + 1);
    if (!result_) result_ = upperValueDeclStart(builder_, level_ + 1);
    if (!result_) result_ = whereAliasStart(builder_, level_ + 1);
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
  // (LOWER_IDENT | NAMED_UNDERSCORE) <<countPatternPrimary>>
  public static boolean identPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "identPattern")) return false;
    if (!nextTokenIs(builder_, "<ident pattern>", LOWER_IDENT, NAMED_UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IDENT_PATTERN, "<ident pattern>");
    result_ = identPattern_0(builder_, level_ + 1);
    result_ = result_ && countPatternPrimary(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE
  private static boolean identPattern_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "identPattern_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // <<missingOperandPart '"an if body"'>> | requiredExpr
  static boolean ifBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifBody")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingOperandPart(builder_, level_ + 1, "an if body");
    if (!result_) result_ = requiredExpr(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<countIfCondition>> expr <<countIfBody>> ifBody (KW_ELSE expr)?
  static boolean ifOperands(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifOperands")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = countIfCondition(builder_, level_ + 1);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, countIfBody(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, ifBody(builder_, level_ + 1)) && result_;
    result_ = pinned_ && ifOperands_4(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (KW_ELSE expr)?
  private static boolean ifOperands_4(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifOperands_4")) return false;
    ifOperands_4_0(builder_, level_ + 1);
    return true;
  }

  // KW_ELSE expr
  private static boolean ifOperands_4_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifOperands_4_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, KW_ELSE);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_AS UPPER_IDENT
  public static boolean importAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importAlias")) return false;
    if (!nextTokenIs(builder_, KW_AS)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IMPORT_ALIAS, null);
    result_ = consumeTokens(builder_, 1, KW_AS, UPPER_IDENT);
    pinned_ = result_; // pin = 1
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // (LOWER_IDENT | UPPER_IDENT) OP_SLASH
  public static boolean importDirectory(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importDirectory")) return false;
    if (!nextTokenIs(builder_, "<import directory>", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IMPORT_DIRECTORY, "<import directory>");
    result_ = importDirectory_0(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_SLASH);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // LOWER_IDENT | UPPER_IDENT
  private static boolean importDirectory_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importDirectory_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // KW_EXPOSING exposedList
  public static boolean importExposing(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importExposing")) return false;
    if (!nextTokenIs(builder_, KW_EXPOSING)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IMPORT_EXPOSING, null);
    result_ = consumeToken(builder_, KW_EXPOSING);
    pinned_ = result_; // pin = 1
    result_ = result_ && exposedList(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // importDirectory+ UPPER_IDENT
  static boolean importPath(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importPath")) return false;
    if (!nextTokenIs(builder_, "", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = importPath_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && consumeToken(builder_, UPPER_IDENT);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // importDirectory+
  private static boolean importPath_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importPath_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = importDirectory(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!importDirectory(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "importPath_0", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // OP_SLASH | DOT OP_SLASH | (DOUBLE_DOT OP_SLASH)+
  public static boolean importRoot(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importRoot")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IMPORT_ROOT, "<import root>");
    result_ = consumeToken(builder_, OP_SLASH);
    if (!result_) result_ = parseTokens(builder_, 0, DOT, OP_SLASH);
    if (!result_) result_ = importRoot_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // (DOUBLE_DOT OP_SLASH)+
  private static boolean importRoot_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importRoot_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = importRoot_2_0(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!importRoot_2_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "importRoot_2", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // DOUBLE_DOT OP_SLASH
  private static boolean importRoot_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importRoot_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, DOUBLE_DOT, OP_SLASH);
    exit_section_(builder_, marker_, null, result_);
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
  // NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT
  static boolean importUpperSegment(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "importUpperSegment")) return false;
    if (!nextTokenIs(builder_, "", DOT_UPPER_IDENT, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_UPPER_IDENT);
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
  // OPEN_STRING_INTERPOLATION expr
  static boolean interpolationBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "interpolationBody")) return false;
    if (!nextTokenIs(builder_, OPEN_STRING_INTERPOLATION)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, OPEN_STRING_INTERPOLATION);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // CLOSE_STRING_INTERPOLATION | <<missingOperandPart '"a closing brace for the string interpolation"'>>
  static boolean interpolationEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "interpolationEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, CLOSE_STRING_INTERPOLATION);
    if (!result_) result_ = missingOperandPart(builder_, level_ + 1, "a closing brace for the string interpolation");
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<rejectDotTuple>> DOT constructionArgs
  static boolean invalidDotTupleTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "invalidDotTupleTail")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = rejectDotTuple(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, DOT);
    result_ = result_ && constructionArgs(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<rejectInvalidRecordUnset>>
  static boolean invalidRecordUnset(PsiBuilder builder_, int level_) {
    return rejectInvalidRecordUnset(builder_, level_ + 1);
  }

  /* ********************************************************** */
  // expectStmt | crashStmt | returnStmt | whileStmt | breakStmt | dbgStmt | forStmt
  static boolean keywordStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "keywordStmt")) return false;
    boolean result_;
    result_ = expectStmt(builder_, level_ + 1);
    if (!result_) result_ = crashStmt(builder_, level_ + 1);
    if (!result_) result_ = returnStmt(builder_, level_ + 1);
    if (!result_) result_ = whileStmt(builder_, level_ + 1);
    if (!result_) result_ = breakStmt(builder_, level_ + 1);
    if (!result_) result_ = dbgStmt(builder_, level_ + 1);
    if (!result_) result_ = forStmt(builder_, level_ + 1);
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
  // !(OP_BAR | patternElementFirst)
  static boolean lambdaParamRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !lambdaParamRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // OP_BAR | patternElementFirst
  private static boolean lambdaParamRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaParamRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_BAR);
    if (!result_) result_ = patternElementFirst(builder_, level_ + 1);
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
  // !(RBRACK | <<operandGroupEnd>>) expr (COMMA | &RBRACK | <<operandGroupEnd>>)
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

  // !(RBRACK | <<operandGroupEnd>>)
  private static boolean listExprElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExprElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !listExprElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | <<operandGroupEnd>>
  private static boolean listExprElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExprElem_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA | &RBRACK | <<operandGroupEnd>>
  private static boolean listExprElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExprElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = listExprElem_2_1(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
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
  // listExprElem*
  static boolean listItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listItems")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!listExprElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "listItems", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // LBRACK <<countPatternPrimary>> listPatternElem* RBRACK
  public static boolean listPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPattern")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LIST_PATTERN, null);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countPatternPrimary(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, listPattern_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // listPatternElem*
  private static boolean listPattern_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPattern_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!listPatternElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "listPattern_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACK (listRestPattern | <<withPatternAlternatives pattern>> | patternPsiOnly) (COMMA | &RBRACK)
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

  // listRestPattern | <<withPatternAlternatives pattern>> | patternPsiOnly
  private static boolean listPatternElem_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listPatternElem_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = listRestPattern(builder_, level_ + 1);
    if (!result_) result_ = withPatternAlternatives(builder_, level_ + 1, RocParser::pattern);
    if (!result_) result_ = patternPsiOnly(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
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
  // DOUBLE_DOT (KW_AS (LOWER_IDENT | NAMED_UNDERSCORE | <<rejectRestWildcard>>)?
  //                                 | <<rejectRestName>>)?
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

  // (KW_AS (LOWER_IDENT | NAMED_UNDERSCORE | <<rejectRestWildcard>>)?
  //                                 | <<rejectRestName>>)?
  private static boolean listRestPattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern_1")) return false;
    listRestPattern_1_0(builder_, level_ + 1);
    return true;
  }

  // KW_AS (LOWER_IDENT | NAMED_UNDERSCORE | <<rejectRestWildcard>>)?
  //                                 | <<rejectRestName>>
  private static boolean listRestPattern_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = listRestPattern_1_0_0(builder_, level_ + 1);
    if (!result_) result_ = rejectRestName(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // KW_AS (LOWER_IDENT | NAMED_UNDERSCORE | <<rejectRestWildcard>>)?
  private static boolean listRestPattern_1_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern_1_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, KW_AS);
    result_ = result_ && listRestPattern_1_0_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (LOWER_IDENT | NAMED_UNDERSCORE | <<rejectRestWildcard>>)?
  private static boolean listRestPattern_1_0_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern_1_0_0_1")) return false;
    listRestPattern_1_0_0_1_0(builder_, level_ + 1);
    return true;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE | <<rejectRestWildcard>>
  private static boolean listRestPattern_1_0_0_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listRestPattern_1_0_0_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    if (!result_) result_ = rejectRestWildcard(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // (INT | FLOAT | SINGLE_QUOTE) <<countPatternPrimary>> literalTypeSuffix?
  public static boolean literalPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "literalPattern")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LITERAL_PATTERN, "<literal pattern>");
    result_ = literalPattern_0(builder_, level_ + 1);
    result_ = result_ && countPatternPrimary(builder_, level_ + 1);
    result_ = result_ && literalPattern_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // INT | FLOAT | SINGLE_QUOTE
  private static boolean literalPattern_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "literalPattern_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, INT);
    if (!result_) result_ = consumeToken(builder_, FLOAT);
    if (!result_) result_ = consumeToken(builder_, SINGLE_QUOTE);
    return result_;
  }

  // literalTypeSuffix?
  private static boolean literalPattern_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "literalPattern_2")) return false;
    literalTypeSuffix(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // NO_SPACE_DOT_UPPER_IDENT+
  public static boolean literalTypeSuffix(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "literalTypeSuffix")) return false;
    if (!nextTokenIs(builder_, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT)) break;
      if (!empty_element_parsed_guard_(builder_, "literalTypeSuffix", pos_)) break;
    }
    exit_section_(builder_, marker_, LITERAL_TYPE_SUFFIX, result_);
    return result_;
  }

  /* ********************************************************** */
  // importPath | UPPER_IDENT
  static boolean localModule(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "localModule")) return false;
    if (!nextTokenIs(builder_, "", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    result_ = importPath(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // <<missingOperandPart '"match branches"'>> | matchBranches
  static boolean matchBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBody")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingOperandPart(builder_, level_ + 1, "match branches");
    if (!result_) result_ = matchBranches(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // scopedPattern matchGuard? matchSeparator matchBranchBody
  public static boolean matchBranch(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranch")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MATCH_BRANCH, "<match branch>");
    result_ = scopedPattern(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, matchBranch_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, matchSeparator(builder_, level_ + 1)) && result_;
    result_ = pinned_ && matchBranchBody(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // matchGuard?
  private static boolean matchBranch_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranch_1")) return false;
    matchGuard(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // <<missingOperandPart '"a match branch body"'>> | expr
  static boolean matchBranchBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchBody")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingOperandPart(builder_, level_ + 1, "a match branch body");
    if (!result_) result_ = expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | <<operandGroupEnd>>) matchBranch COMMA?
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

  // !(RBRACE | <<operandGroupEnd>>)
  private static boolean matchBranchElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !matchBranchElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | <<operandGroupEnd>>
  private static boolean matchBranchElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchElem_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean matchBranchElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchElem_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // matchBranchElem+
  static boolean matchBranchList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchList")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = matchBranchElem(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!matchBranchElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "matchBranchList", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | <<operandGroupEnd>> | patternElementFirst)
  static boolean matchBranchRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !matchBranchRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | <<operandGroupEnd>> | patternElementFirst
  private static boolean matchBranchRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranchRecover_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = patternElementFirst(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // &LBRACE !<<matchDeclarationAhead>> LBRACE scopedMatchBranches operandRBrace
  static boolean matchBranches(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranches")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = matchBranches_0(builder_, level_ + 1);
    result_ = result_ && matchBranches_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 3
    result_ = result_ && report_error_(builder_, scopedMatchBranches(builder_, level_ + 1));
    result_ = pinned_ && operandRBrace(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // &LBRACE
  private static boolean matchBranches_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranches_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, LBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // !<<matchDeclarationAhead>>
  private static boolean matchBranches_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchBranches_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !matchDeclarationAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // KW_IF <<guardExpression expr>>
  static boolean matchGuard(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchGuard")) return false;
    if (!nextTokenIs(builder_, KW_IF)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, KW_IF);
    pinned_ = result_; // pin = 1
    result_ = result_ && guardExpression(builder_, level_ + 1, expr_parser_);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // <<missingOperandPart '"a match branch separator (=>)"'>> | OP_FAT_ARROW | <<wrongMatchSeparator>>
  static boolean matchSeparator(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchSeparator")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingOperandPart(builder_, level_ + 1, "a match branch separator (=>)");
    if (!result_) result_ = consumeToken(builder_, OP_FAT_ARROW);
    if (!result_) result_ = wrongMatchSeparator(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // &patternElementFirst <<matchBranchAhead>>
  static boolean matchSubjectBranchStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchSubjectBranchStart")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = matchSubjectBranchStart_0(builder_, level_ + 1);
    result_ = result_ && matchBranchAhead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &patternElementFirst
  private static boolean matchSubjectBranchStart_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchSubjectBranchStart_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = patternElementFirst(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // &(LBRACE | <<matchDeclarationAhead>> | matchSubjectBranchStart
  //                            | statementKeyword | RBRACE | RBRACK | RPAREN | CLOSE_STRING_INTERPOLATION | STRING_END
  //                            | KW_ELSE | COMMA | OP_ARROW | OP_FAT_ARROW)
  static boolean matchSubjectEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchSubjectEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = matchSubjectEnd_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // LBRACE | <<matchDeclarationAhead>> | matchSubjectBranchStart
  //                            | statementKeyword | RBRACE | RBRACK | RPAREN | CLOSE_STRING_INTERPOLATION | STRING_END
  //                            | KW_ELSE | COMMA | OP_ARROW | OP_FAT_ARROW
  private static boolean matchSubjectEnd_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchSubjectEnd_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LBRACE);
    if (!result_) result_ = matchDeclarationAhead(builder_, level_ + 1);
    if (!result_) result_ = matchSubjectBranchStart(builder_, level_ + 1);
    if (!result_) result_ = statementKeyword(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = consumeToken(builder_, CLOSE_STRING_INTERPOLATION);
    if (!result_) result_ = consumeToken(builder_, STRING_END);
    if (!result_) result_ = consumeToken(builder_, KW_ELSE);
    if (!result_) result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = consumeToken(builder_, OP_ARROW);
    if (!result_) result_ = consumeToken(builder_, OP_FAT_ARROW);
    exit_section_(builder_, marker_, null, result_);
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
  // (packageModule | rootedModule | localModule) importUpperSegment*
  public static boolean moduleName(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MODULE_NAME, "<module name>");
    result_ = moduleName_0(builder_, level_ + 1);
    result_ = result_ && moduleName_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // packageModule | rootedModule | localModule
  private static boolean moduleName_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_0")) return false;
    boolean result_;
    result_ = packageModule(builder_, level_ + 1);
    if (!result_) result_ = rootedModule(builder_, level_ + 1);
    if (!result_) result_ = localModule(builder_, level_ + 1);
    return result_;
  }

  // importUpperSegment*
  private static boolean moduleName_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "moduleName_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!importUpperSegment(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "moduleName_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // OP_STAR | OP_SLASH | OP_DOUBLE_SLASH | OP_PERCENT
  static boolean mulOp(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "mulOp")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_STAR);
    if (!result_) result_ = consumeToken(builder_, OP_SLASH);
    if (!result_) result_ = consumeToken(builder_, OP_DOUBLE_SLASH);
    if (!result_) result_ = consumeToken(builder_, OP_PERCENT);
    return result_;
  }

  /* ********************************************************** */
  // (NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT) NO_SPACE_DOT_UPPER_IDENT*
  public static boolean multilineLiteralTypeSuffix(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineLiteralTypeSuffix")) return false;
    if (!nextTokenIs(builder_, "<multiline literal type suffix>", DOT_UPPER_IDENT, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LITERAL_TYPE_SUFFIX, "<multiline literal type suffix>");
    result_ = multilineLiteralTypeSuffix_0(builder_, level_ + 1);
    result_ = result_ && multilineLiteralTypeSuffix_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT | DOT_UPPER_IDENT
  private static boolean multilineLiteralTypeSuffix_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineLiteralTypeSuffix_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_UPPER_IDENT);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT*
  private static boolean multilineLiteralTypeSuffix_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineLiteralTypeSuffix_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT)) break;
      if (!empty_element_parsed_guard_(builder_, "multilineLiteralTypeSuffix_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // STRING_PART | recoveredStringInterpolation | MULTILINE_STRING_START
  static boolean multilineStringPart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineStringPart")) return false;
    boolean result_;
    result_ = consumeToken(builder_, STRING_PART);
    if (!result_) result_ = recoveredStringInterpolation(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, MULTILINE_STRING_START);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT qualifiedTypeTail? | NAMED_UNDERSCORE
  static boolean namedTypeExtension(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "namedTypeExtension")) return false;
    if (!nextTokenIs(builder_, "", LOWER_IDENT, NAMED_UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = namedTypeExtension_0(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // LOWER_IDENT qualifiedTypeTail?
  private static boolean namedTypeExtension_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "namedTypeExtension_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && namedTypeExtension_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // qualifiedTypeTail?
  private static boolean namedTypeExtension_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "namedTypeExtension_0_1")) return false;
    qualifiedTypeTail(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // STRING_PART
  static boolean noStringInterpolation(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "noStringInterpolation")) return false;
    if (!nextTokenIs(builder_, "<a plain string (interpolation is not allowed)>", STRING_PART)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, null, "<a plain string (interpolation is not allowed)>");
    result_ = consumeToken(builder_, STRING_PART);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // <<dotPatternAhead>> DOT (tagPatternArgs | nominalRecordPattern)
  public static boolean nominalPatternBacking(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalPatternBacking")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, NOMINAL_PATTERN_BACKING, "<nominal pattern backing>");
    result_ = dotPatternAhead(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, DOT);
    pinned_ = result_; // pin = 2
    result_ = result_ && nominalPatternBacking_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // tagPatternArgs | nominalRecordPattern
  private static boolean nominalPatternBacking_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalPatternBacking_2")) return false;
    boolean result_;
    result_ = tagPatternArgs(builder_, level_ + 1);
    if (!result_) result_ = nominalRecordPattern(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // LBRACE recordPatternElem* RBRACE
  public static boolean nominalRecordPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalRecordPattern")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_PATTERN, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, nominalRecordPattern_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // recordPatternElem*
  private static boolean nominalRecordPattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalRecordPattern_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordPatternElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "nominalRecordPattern_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // (OP_COLON_EQUAL | OP_DOUBLE_COLON) annotationType parseWhereClause? associatedBlock?
  static boolean nominalTypeTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalTypeTail")) return false;
    if (!nextTokenIs(builder_, "", OP_COLON_EQUAL, OP_DOUBLE_COLON)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = nominalTypeTail_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, annotationType(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, nominalTypeTail_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && nominalTypeTail_3(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // OP_COLON_EQUAL | OP_DOUBLE_COLON
  private static boolean nominalTypeTail_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalTypeTail_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_COLON_EQUAL);
    if (!result_) result_ = consumeToken(builder_, OP_DOUBLE_COLON);
    return result_;
  }

  // parseWhereClause?
  private static boolean nominalTypeTail_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalTypeTail_2")) return false;
    parseWhereClause(builder_, level_ + 1);
    return true;
  }

  // associatedBlock?
  private static boolean nominalTypeTail_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "nominalTypeTail_3")) return false;
    associatedBlock(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // RBRACE | <<missingOperandPart '"a closing brace"'>>
  static boolean operandRBrace(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "operandRBrace")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = missingOperandPart(builder_, level_ + 1, "a closing brace");
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // RBRACK | <<missingOperandPart '"a closing bracket"'>>
  static boolean operandRBrack(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "operandRBrack")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = missingOperandPart(builder_, level_ + 1, "a closing bracket");
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // RPAREN | <<missingOperandPart '"a closing parenthesis"'>>
  static boolean operandRParen(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "operandRParen")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = missingOperandPart(builder_, level_ + 1, "a closing parenthesis");
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !NO_SPACE_LPAREN
  static boolean optionalCallAllowed(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "optionalCallAllowed")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_, null, "<optional field access cannot be called directly>");
    result_ = !consumeToken(builder_, NO_SPACE_LPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT OP_COLON (platformDependency | plainString)
  public static boolean packageEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageEntry")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PACKAGE_ENTRY, null);
    result_ = consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && packageEntry_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // platformDependency | plainString
  private static boolean packageEntry_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageEntry_2")) return false;
    boolean result_;
    result_ = platformDependency(builder_, level_ + 1);
    if (!result_) result_ = plainString(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // KW_PACKAGE exposes packages?
  public static boolean packageHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageHeader")) return false;
    if (!nextTokenIs(builder_, KW_PACKAGE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PACKAGE_HEADER, null);
    result_ = consumeToken(builder_, KW_PACKAGE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, exposes(builder_, level_ + 1));
    result_ = pinned_ && packageHeader_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // packages?
  private static boolean packageHeader_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageHeader_2")) return false;
    packages(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // relativeImportRoot? LOWER_IDENT importUpperSegment
  static boolean packageModule(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageModule")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = packageModule_0(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && importUpperSegment(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // relativeImportRoot?
  private static boolean packageModule_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packageModule_0")) return false;
    relativeImportRoot(builder_, level_ + 1);
    return true;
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
  // !headerBraceEnd packageEntry (COMMA | &RBRACE)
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

  // !headerBraceEnd
  private static boolean packagesElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "packagesElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !headerBraceEnd(builder_, level_ + 1);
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
  // KW_PLATFORM plainString
  //                    KW_REQUIRES platformRequires
  //                    <<platformFirstPart KW_EXPOSES>> <<platformPart exposes>>
  //                    <<platformPart KW_PACKAGES>> <<platformPart platformPackages>>
  //                    <<platformPart KW_PROVIDES>> <<platformPart platformProvides>>
  //                    <<platformPart (platformHosted?)>> <<platformPart (platformTargets?)>>
  public static boolean parsePlatformHeader(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parsePlatformHeader")) return false;
    if (!nextTokenIs(builder_, KW_PLATFORM)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_HEADER, null);
    result_ = consumeToken(builder_, KW_PLATFORM);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, plainString(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_REQUIRES)) && result_;
    result_ = pinned_ && report_error_(builder_, platformRequires(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, platformFirstPart(builder_, level_ + 1, KW_EXPOSES_parser_)) && result_;
    result_ = pinned_ && report_error_(builder_, platformPart(builder_, level_ + 1, RocParser::exposes)) && result_;
    result_ = pinned_ && report_error_(builder_, platformPart(builder_, level_ + 1, KW_PACKAGES_parser_)) && result_;
    result_ = pinned_ && report_error_(builder_, platformPart(builder_, level_ + 1, RocParser::platformPackages)) && result_;
    result_ = pinned_ && report_error_(builder_, platformPart(builder_, level_ + 1, KW_PROVIDES_parser_)) && result_;
    result_ = pinned_ && report_error_(builder_, platformPart(builder_, level_ + 1, RocParser::platformProvides)) && result_;
    result_ = pinned_ && report_error_(builder_, platformPart(builder_, level_ + 1, RocParser::parsePlatformHeader_10_0)) && result_;
    result_ = pinned_ && platformPart(builder_, level_ + 1, RocParser::parsePlatformHeader_11_0) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // platformHosted?
  private static boolean parsePlatformHeader_10_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parsePlatformHeader_10_0")) return false;
    platformHosted(builder_, level_ + 1);
    return true;
  }

  // platformTargets?
  private static boolean parsePlatformHeader_11_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parsePlatformHeader_11_0")) return false;
    platformTargets(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // KW_WHERE LBRACK <<whereConstraints whereClauseElems>> operandRBrack
  public static boolean parseWhereClause(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parseWhereClause")) return false;
    if (!nextTokenIs(builder_, KW_WHERE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHERE_CLAUSE, null);
    result_ = consumeTokens(builder_, 2, KW_WHERE, LBRACK);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, whereConstraints(builder_, level_ + 1, RocParser::whereClauseElems));
    result_ = pinned_ && operandRBrack(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // patternPrimary patternSuffix?
  static boolean pattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "pattern")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = patternPrimary(builder_, level_ + 1);
    result_ = result_ && pattern_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // patternSuffix?
  private static boolean pattern_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "pattern_1")) return false;
    patternSuffix(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // !(RBRACK | patternElementFirst)
  static boolean patternBracketRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternBracketRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !patternBracketRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACK | patternElementFirst
  private static boolean patternBracketRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternBracketRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = patternElementFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // patternFirst | DOUBLE_DOT
  static boolean patternElementFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternElementFirst")) return false;
    boolean result_;
    result_ = patternFirst(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    return result_;
  }

  /* ********************************************************** */
  // UNDERSCORE | LOWER_IDENT | NAMED_UNDERSCORE | UPPER_IDENT
  //                        | INT | FLOAT | SINGLE_QUOTE | STRING_START
  //                        | LBRACK | LBRACE | NO_SPACE_LPAREN | LPAREN | KW_VAR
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
    if (!result_) result_ = consumeToken(builder_, KW_VAR);
    return result_;
  }

  /* ********************************************************** */
  // <<patternCapture>> CLOSE_STRING_INTERPOLATION
  public static boolean patternInterpolation(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternInterpolation")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, STRING_INTERPOLATION, "<pattern interpolation>");
    result_ = patternCapture(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && consumeToken(builder_, CLOSE_STRING_INTERPOLATION);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // patternPrimary asSuffix?
  static boolean patternNoAlts(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternNoAlts")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = patternPrimary(builder_, level_ + 1);
    result_ = result_ && patternNoAlts_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // asSuffix?
  private static boolean patternNoAlts_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternNoAlts_1")) return false;
    asSuffix(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // !(RPAREN | patternElementFirst)
  static boolean patternParenRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternParenRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !patternParenRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | patternElementFirst
  private static boolean patternParenRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternParenRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = patternElementFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // underscorePattern | identPattern | tagPattern | literalPattern | patternString
  //                          | listPattern | recordPattern | tuplePattern | restPattern | varPattern
  static boolean patternPrimary(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternPrimary")) return false;
    boolean result_;
    result_ = underscorePattern(builder_, level_ + 1);
    if (!result_) result_ = identPattern(builder_, level_ + 1);
    if (!result_) result_ = tagPattern(builder_, level_ + 1);
    if (!result_) result_ = literalPattern(builder_, level_ + 1);
    if (!result_) result_ = patternString(builder_, level_ + 1);
    if (!result_) result_ = listPattern(builder_, level_ + 1);
    if (!result_) result_ = recordPattern(builder_, level_ + 1);
    if (!result_) result_ = tuplePattern(builder_, level_ + 1);
    if (!result_) result_ = restPattern(builder_, level_ + 1);
    if (!result_) result_ = varPattern(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !() pattern
  static boolean patternPsiOnly(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternPsiOnly")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = patternPsiOnly_0(builder_, level_ + 1);
    result_ = result_ && pattern(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean patternPsiOnly_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternPsiOnly_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !patternPsiOnly_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean patternPsiOnly_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // STRING_START <<countPatternPrimary>> <<countStringEntry>> patternStringElement* STRING_END
  public static boolean patternString(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternString")) return false;
    if (!nextTokenIs(builder_, STRING_START)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, STRING, null);
    result_ = consumeToken(builder_, STRING_START);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countPatternPrimary(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, countStringEntry(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, patternString_3(builder_, level_ + 1)) && result_;
    result_ = pinned_ && consumeToken(builder_, STRING_END) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // patternStringElement*
  private static boolean patternString_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternString_3")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!patternStringElement(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "patternString_3", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // STRING_PART | patternInterpolation
  static boolean patternStringElement(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternStringElement")) return false;
    boolean result_;
    result_ = consumeToken(builder_, STRING_PART);
    if (!result_) result_ = patternInterpolation(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // (<<patternAlternativesAllowed>> alternativesSuffix) | asSuffix
  static boolean patternSuffix(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternSuffix")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = patternSuffix_0(builder_, level_ + 1);
    if (!result_) result_ = asSuffix(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // <<patternAlternativesAllowed>> alternativesSuffix
  private static boolean patternSuffix_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "patternSuffix_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = patternAlternativesAllowed(builder_, level_ + 1);
    result_ = result_ && alternativesSuffix(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !<<dotDeclAhead>> (targetName | targetGroup | listExpr | plainRecordExpr | blockExpr
  //                        | intLiteral | floatLiteral | charLiteral | string | multilineStringExpr)
  static boolean pipePrimary(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "pipePrimary")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = pipePrimary_0(builder_, level_ + 1);
    result_ = result_ && pipePrimary_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !<<dotDeclAhead>>
  private static boolean pipePrimary_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "pipePrimary_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !dotDeclAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // targetName | targetGroup | listExpr | plainRecordExpr | blockExpr
  //                        | intLiteral | floatLiteral | charLiteral | string | multilineStringExpr
  private static boolean pipePrimary_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "pipePrimary_1")) return false;
    boolean result_;
    result_ = targetName(builder_, level_ + 1);
    if (!result_) result_ = targetGroup(builder_, level_ + 1);
    if (!result_) result_ = listExpr(builder_, level_ + 1);
    if (!result_) result_ = plainRecordExpr(builder_, level_ + 1);
    if (!result_) result_ = blockExpr(builder_, level_ + 1);
    if (!result_) result_ = intLiteral(builder_, level_ + 1);
    if (!result_) result_ = floatLiteral(builder_, level_ + 1);
    if (!result_) result_ = charLiteral(builder_, level_ + 1);
    if (!result_) result_ = string(builder_, level_ + 1);
    if (!result_) result_ = multilineStringExpr(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // STRING_START (plainStringPart | disallowedInterpolation)* STRING_END
  public static boolean plainString(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "plainString")) return false;
    if (!nextTokenIs(builder_, STRING_START)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLAIN_STRING, null);
    result_ = consumeToken(builder_, STRING_START);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, plainString_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, STRING_END) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (plainStringPart | disallowedInterpolation)*
  private static boolean plainString_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "plainString_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!plainString_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "plainString_1", pos_)) break;
    }
    return true;
  }

  // plainStringPart | disallowedInterpolation
  private static boolean plainString_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "plainString_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = plainStringPart(builder_, level_ + 1);
    if (!result_) result_ = disallowedInterpolation(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // STRING_PART
  static boolean plainStringPart(PsiBuilder builder_, int level_) {
    return consumeTokenFast(builder_, STRING_PART);
  }

  /* ********************************************************** */
  // !(STRING_PART | STRING_END | KW_AS | OP_COLON | RBRACE | headerListEnd)
  static boolean plainStringRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "plainStringRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !plainStringRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // STRING_PART | STRING_END | KW_AS | OP_COLON | RBRACE | headerListEnd
  private static boolean plainStringRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "plainStringRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, STRING_PART);
    if (!result_) result_ = consumeToken(builder_, STRING_END);
    if (!result_) result_ = consumeToken(builder_, KW_AS);
    if (!result_) result_ = consumeToken(builder_, OP_COLON);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = headerListEnd(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // KW_PLATFORM (plainString | 'glue')
  public static boolean platformDependency(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformDependency")) return false;
    if (!nextTokenIs(builder_, KW_PLATFORM)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_DEPENDENCY, null);
    result_ = consumeToken(builder_, KW_PLATFORM);
    pinned_ = result_; // pin = 1
    result_ = result_ && platformDependency_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // plainString | 'glue'
  private static boolean platformDependency_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformDependency_1")) return false;
    boolean result_;
    result_ = plainString(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, "glue");
    return result_;
  }

  /* ********************************************************** */
  // KW_HOSTED symbolMap
  public static boolean platformHosted(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformHosted")) return false;
    if (!nextTokenIs(builder_, KW_HOSTED)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_HOSTED, null);
    result_ = consumeToken(builder_, KW_HOSTED);
    pinned_ = result_; // pin = 1
    result_ = result_ && symbolMap(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // LOWER_IDENT OP_COLON plainString
  public static boolean platformPackageEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformPackageEntry")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_PACKAGE_ENTRY, null);
    result_ = consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && plainString(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // LBRACE platformPackagesElem* RBRACE
  public static boolean platformPackages(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformPackages")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PLATFORM_PACKAGES, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, platformPackages_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // platformPackagesElem*
  private static boolean platformPackages_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformPackages_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!platformPackagesElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "platformPackages_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !headerBraceEnd platformPackageEntry (COMMA | &RBRACE)
  static boolean platformPackagesElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformPackagesElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = platformPackagesElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, platformPackageEntry(builder_, level_ + 1));
    result_ = pinned_ && platformPackagesElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::braceLowerIdentRecover);
    return result_ || pinned_;
  }

  // !headerBraceEnd
  private static boolean platformPackagesElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformPackagesElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !headerBraceEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean platformPackagesElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformPackagesElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = platformPackagesElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean platformPackagesElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformPackagesElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // symbolMap
  public static boolean platformProvides(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "platformProvides")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = symbolMap(builder_, level_ + 1);
    exit_section_(builder_, marker_, PLATFORM_PROVIDES, result_);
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
    result_ = consumeTokens(builder_, 1, KW_TARGETS, OP_COLON, LBRACE);
    pinned_ = result_; // pin = 1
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
  // <<zeroArgArrowAhead>> zeroArgFunctionType
  //                       | typeReference
  //                       | tupleType
  //                       | recordType
  //                       | tagUnionType
  //                       | inferredType
  //                       | inferredTypeVar
  static boolean primaryType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "primaryType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = primaryType_0(builder_, level_ + 1);
    if (!result_) result_ = typeReference(builder_, level_ + 1);
    if (!result_) result_ = tupleType(builder_, level_ + 1);
    if (!result_) result_ = recordType(builder_, level_ + 1);
    if (!result_) result_ = tagUnionType(builder_, level_ + 1);
    if (!result_) result_ = inferredType(builder_, level_ + 1);
    if (!result_) result_ = inferredTypeVar(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // <<zeroArgArrowAhead>> zeroArgFunctionType
  private static boolean primaryType_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "primaryType_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = zeroArgArrowAhead(builder_, level_ + 1);
    result_ = result_ && zeroArgFunctionType(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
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
  // UPPER_IDENT <<countPatternTagHead>> (NO_SPACE_DOT_LOWER_IDENT* NO_SPACE_DOT_UPPER_IDENT)*
  static boolean qualifiedTagHead(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedTagHead")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && countPatternTagHead(builder_, level_ + 1);
    result_ = result_ && qualifiedTagHead_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (NO_SPACE_DOT_LOWER_IDENT* NO_SPACE_DOT_UPPER_IDENT)*
  private static boolean qualifiedTagHead_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedTagHead_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!qualifiedTagHead_2_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "qualifiedTagHead_2", pos_)) break;
    }
    return true;
  }

  // NO_SPACE_DOT_LOWER_IDENT* NO_SPACE_DOT_UPPER_IDENT
  private static boolean qualifiedTagHead_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedTagHead_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualifiedTagHead_2_0_0(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_LOWER_IDENT*
  private static boolean qualifiedTagHead_2_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedTagHead_2_0_0")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT)) break;
      if (!empty_element_parsed_guard_(builder_, "qualifiedTagHead_2_0_0", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // qualifierSegment+ typeArguments?
  static boolean qualifiedTypeTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedTypeTail")) return false;
    if (!nextTokenIs(builder_, "", NO_SPACE_DOT_LOWER_IDENT, NO_SPACE_DOT_UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualifiedTypeTail_0(builder_, level_ + 1);
    result_ = result_ && qualifiedTypeTail_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // qualifierSegment+
  private static boolean qualifiedTypeTail_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedTypeTail_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualifierSegment(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!qualifierSegment(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "qualifiedTypeTail_0", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // typeArguments?
  private static boolean qualifiedTypeTail_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedTypeTail_1")) return false;
    typeArguments(builder_, level_ + 1);
    return true;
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
  // OP_DOUBLE_DOT_LESS_THAN | OP_DOUBLE_DOT_EQUALS
  static boolean rangeOp(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rangeOp")) return false;
    if (!nextTokenIs(builder_, "", OP_DOUBLE_DOT_EQUALS, OP_DOUBLE_DOT_LESS_THAN)) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_DOUBLE_DOT_LESS_THAN);
    if (!result_) result_ = consumeToken(builder_, OP_DOUBLE_DOT_EQUALS);
    return result_;
  }

  /* ********************************************************** */
  // <<explicitRecordBody>> <<constructionRecord recordFields>>
  public static boolean recordBacking(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordBacking")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_EXPR, "<record backing>");
    result_ = explicitRecordBody(builder_, level_ + 1);
    result_ = result_ && constructionRecord(builder_, level_ + 1, RocParser::recordFields);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // <<restBeforeRecordField>> bareRecordRest <<missingRecordComma>>
  static boolean recordBareRestWithoutComma(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordBareRestWithoutComma")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = restBeforeRecordField(builder_, level_ + 1);
    result_ = result_ && bareRecordRest(builder_, level_ + 1);
    result_ = result_ && missingRecordComma(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<dotRecordAhead>> DOT recordBacking
  static boolean recordConstructionTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordConstructionTail")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = dotRecordAhead(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, DOT);
    result_ = result_ && recordBacking(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !DOUBLE_DOT | <<missingRecordComma>>
  static boolean recordDefaultSeparator(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultSeparator")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordDefaultSeparator_0(builder_, level_ + 1);
    if (!result_) result_ = missingRecordComma(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !DOUBLE_DOT
  private static boolean recordDefaultSeparator_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultSeparator_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, DOUBLE_DOT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(recordTypeDeclarationStart | <<recordTypeFieldAhead>>)
  //                               (<<recordDefaultExpr expr>> | (!() expr))
  static boolean recordDefaultValue(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultValue")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordDefaultValue_0(builder_, level_ + 1);
    result_ = result_ && recordDefaultValue_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !(recordTypeDeclarationStart | <<recordTypeFieldAhead>>)
  private static boolean recordDefaultValue_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultValue_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordDefaultValue_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // recordTypeDeclarationStart | <<recordTypeFieldAhead>>
  private static boolean recordDefaultValue_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultValue_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordTypeDeclarationStart(builder_, level_ + 1);
    if (!result_) result_ = recordTypeFieldAhead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // <<recordDefaultExpr expr>> | (!() expr)
  private static boolean recordDefaultValue_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultValue_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordDefaultExpr(builder_, level_ + 1, expr_parser_);
    if (!result_) result_ = recordDefaultValue_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() expr
  private static boolean recordDefaultValue_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultValue_1_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordDefaultValue_1_1_0(builder_, level_ + 1);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean recordDefaultValue_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordDefaultValue_1_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordDefaultValue_1_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean recordDefaultValue_1_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // !(<<operandGroupEnd>> | <<recordDeclEnd>>) recordExprField COMMA?
  static boolean recordExprElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprElem")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordExprElem_0(builder_, level_ + 1);
    result_ = result_ && recordExprField(builder_, level_ + 1);
    result_ = result_ && recordExprElem_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !(<<operandGroupEnd>> | <<recordDeclEnd>>)
  private static boolean recordExprElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordExprElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // <<operandGroupEnd>> | <<recordDeclEnd>>
  private static boolean recordExprElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprElem_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = recordDeclEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean recordExprElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprElem_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // DOUBLE_DOT (<<missingRecordExtensionValue>> | <<rejectRecordUnderscore>> | expr)
  public static boolean recordExprExt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprExt")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_EXPR_EXT, null);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    pinned_ = result_; // pin = 1
    result_ = result_ && recordExprExt_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // <<missingRecordExtensionValue>> | <<rejectRecordUnderscore>> | expr
  private static boolean recordExprExt_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprExt_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingRecordExtensionValue(builder_, level_ + 1);
    if (!result_) result_ = rejectRecordUnderscore(builder_, level_ + 1);
    if (!result_) result_ = expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT <<countRecordField>> (recordFieldValue | recordValueSeparator)
  public static boolean recordExprField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprField")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && countRecordField(builder_, level_ + 1);
    result_ = result_ && recordExprField_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, RECORD_EXPR_FIELD, result_);
    return result_;
  }

  // recordFieldValue | recordValueSeparator
  private static boolean recordExprField_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExprField_2")) return false;
    boolean result_;
    result_ = recordFieldValue(builder_, level_ + 1);
    if (!result_) result_ = recordValueSeparator(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // recordExprExt (COMMA | <<operandGroupEnd>> | <<missingRecordComma>>)
  static boolean recordExtensionElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExtensionElem")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordExprExt(builder_, level_ + 1);
    result_ = result_ && recordExtensionElem_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA | <<operandGroupEnd>> | <<missingRecordComma>>
  private static boolean recordExtensionElem_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordExtensionElem_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = missingRecordComma(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<withRecordFieldType annotationType>> | (!() annotationType)
  static boolean recordFieldType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = withRecordFieldType(builder_, level_ + 1, RocParser::annotationType);
    if (!result_) result_ = recordFieldType_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() annotationType
  private static boolean recordFieldType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldType_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordFieldType_1_0(builder_, level_ + 1);
    result_ = result_ && annotationType(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean recordFieldType_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldType_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordFieldType_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean recordFieldType_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // (OP_COLON | <<wrongFieldSeparator>>)
  //                             (<<missingRecordFieldValue>> | recordUnset | &UNDERSCORE invalidRecordUnset | <<braceEntry expr>>)
  static boolean recordFieldValue(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldValue")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = recordFieldValue_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && recordFieldValue_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // OP_COLON | <<wrongFieldSeparator>>
  private static boolean recordFieldValue_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldValue_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OP_COLON);
    if (!result_) result_ = wrongFieldSeparator(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // <<missingRecordFieldValue>> | recordUnset | &UNDERSCORE invalidRecordUnset | <<braceEntry expr>>
  private static boolean recordFieldValue_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldValue_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingRecordFieldValue(builder_, level_ + 1);
    if (!result_) result_ = recordUnset(builder_, level_ + 1);
    if (!result_) result_ = recordFieldValue_1_2(builder_, level_ + 1);
    if (!result_) result_ = braceEntry(builder_, level_ + 1, expr_parser_);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &UNDERSCORE invalidRecordUnset
  private static boolean recordFieldValue_1_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldValue_1_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordFieldValue_1_2_0(builder_, level_ + 1);
    result_ = result_ && invalidRecordUnset(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &UNDERSCORE
  private static boolean recordFieldValue_1_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFieldValue_1_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, UNDERSCORE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LBRACE recordExtensionElem? recordExprElem* operandRBrace
  static boolean recordFields(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFields")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, recordFields_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, recordFields_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && operandRBrace(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // recordExtensionElem?
  private static boolean recordFields_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFields_1")) return false;
    recordExtensionElem(builder_, level_ + 1);
    return true;
  }

  // recordExprElem*
  private static boolean recordFields_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordFields_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordExprElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "recordFields_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // LBRACE <<countPatternPrimary>> recordPatternElem* RBRACE
  public static boolean recordPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPattern")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_PATTERN, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countPatternPrimary(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, recordPattern_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // recordPatternElem*
  private static boolean recordPattern_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPattern_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordPatternElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "recordPattern_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RBRACE recordPatternField COMMA?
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

  // COMMA?
  private static boolean recordPatternElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternElem_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // &recordPatternFirst <<countRecordField>> (recordPatternSpread | recordPatternNamed)
  public static boolean recordPatternField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField")) return false;
    if (!nextTokenIs(builder_, "<record pattern field>", DOUBLE_DOT, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_PATTERN_FIELD, "<record pattern field>");
    result_ = recordPatternField_0(builder_, level_ + 1);
    result_ = result_ && countRecordField(builder_, level_ + 1);
    result_ = result_ && recordPatternField_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // &recordPatternFirst
  private static boolean recordPatternField_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = recordPatternFirst(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // recordPatternSpread | recordPatternNamed
  private static boolean recordPatternField_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternField_2")) return false;
    boolean result_;
    result_ = recordPatternSpread(builder_, level_ + 1);
    if (!result_) result_ = recordPatternNamed(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT | LOWER_IDENT
  static boolean recordPatternFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternFirst")) return false;
    if (!nextTokenIs(builder_, "", DOUBLE_DOT, LOWER_IDENT)) return false;
    boolean result_;
    result_ = consumeToken(builder_, DOUBLE_DOT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT (recordPatternValue | recordPatternSeparator)
  static boolean recordPatternNamed(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternNamed")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && recordPatternNamed_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // recordPatternValue | recordPatternSeparator
  private static boolean recordPatternNamed_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternNamed_1")) return false;
    boolean result_;
    result_ = recordPatternValue(builder_, level_ + 1);
    if (!result_) result_ = recordPatternSeparator(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(RBRACE | recordPatternFirst)
  static boolean recordPatternRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordPatternRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RBRACE | recordPatternFirst
  private static boolean recordPatternRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternRecover_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = recordPatternFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // &(COMMA | RBRACE) | <<missingRecordComma>>
  static boolean recordPatternSeparator(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternSeparator")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordPatternSeparator_0(builder_, level_ + 1);
    if (!result_) result_ = missingRecordComma(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &(COMMA | RBRACE)
  private static boolean recordPatternSeparator_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternSeparator_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = recordPatternSeparator_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | RBRACE
  private static boolean recordPatternSeparator_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternSeparator_0_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT (!<<recordNamedFieldAhead>> LOWER_IDENT)? recordPatternSeparator
  static boolean recordPatternSpread(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternSpread")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && recordPatternSpread_1(builder_, level_ + 1);
    result_ = result_ && recordPatternSeparator(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (!<<recordNamedFieldAhead>> LOWER_IDENT)?
  private static boolean recordPatternSpread_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternSpread_1")) return false;
    recordPatternSpread_1_0(builder_, level_ + 1);
    return true;
  }

  // !<<recordNamedFieldAhead>> LOWER_IDENT
  private static boolean recordPatternSpread_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternSpread_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordPatternSpread_1_0_0(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, LOWER_IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !<<recordNamedFieldAhead>>
  private static boolean recordPatternSpread_1_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternSpread_1_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordNamedFieldAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // OP_COLON (recordBareRestWithoutComma | pattern)
  static boolean recordPatternValue(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternValue")) return false;
    if (!nextTokenIs(builder_, OP_COLON)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 1
    result_ = result_ && recordPatternValue_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // recordBareRestWithoutComma | pattern
  private static boolean recordPatternValue_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordPatternValue_1")) return false;
    boolean result_;
    result_ = recordBareRestWithoutComma(builder_, level_ + 1);
    if (!result_) result_ = pattern(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // LBRACE <<countTypeGroup>> scopedRecordTypeFields operandRBrace
  public static boolean recordType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordType")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_TYPE, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countTypeGroup(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, scopedRecordTypeFields(builder_, level_ + 1)) && result_;
    result_ = pinned_ && operandRBrace(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // <<blockValueAhead>> | <<rootTypeAhead>> | whereAliasStart
  static boolean recordTypeDeclarationStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeDeclarationStart")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = blockValueAhead(builder_, level_ + 1);
    if (!result_) result_ = rootTypeAhead(builder_, level_ + 1);
    if (!result_) result_ = whereAliasStart(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // OP_DOUBLE_QUESTION recordDefaultValue recordDefaultSeparator
  public static boolean recordTypeDefault(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeDefault")) return false;
    if (!nextTokenIs(builder_, OP_DOUBLE_QUESTION)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_TYPE_DEFAULT, null);
    result_ = consumeToken(builder_, OP_DOUBLE_QUESTION);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, recordDefaultValue(builder_, level_ + 1));
    result_ = pinned_ && recordDefaultSeparator(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !recordTypeEnd recordTypeField COMMA?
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

  // !recordTypeEnd
  private static boolean recordTypeElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordTypeEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA?
  private static boolean recordTypeElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeElem_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // <<operandGroupEnd>> | RBRACE | RBRACK | RPAREN | DOUBLE_DOT | statementKeyword | recordTypeDeclarationStart
  static boolean recordTypeEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = consumeToken(builder_, DOUBLE_DOT);
    if (!result_) result_ = statementKeyword(builder_, level_ + 1);
    if (!result_) result_ = recordTypeDeclarationStart(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT recordTypeExtTail
  public static boolean recordTypeExt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExt")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_TYPE_EXT, null);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    pinned_ = result_; // pin = 1
    result_ = result_ && recordTypeExtTail(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !recordTypeDeclarationStart (namedTypeExtension | &(COMMA | RBRACE))
  static boolean recordTypeExtTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExtTail")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordTypeExtTail_0(builder_, level_ + 1);
    result_ = result_ && recordTypeExtTail_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !recordTypeDeclarationStart
  private static boolean recordTypeExtTail_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExtTail_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordTypeDeclarationStart(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // namedTypeExtension | &(COMMA | RBRACE)
  private static boolean recordTypeExtTail_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExtTail_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = namedTypeExtension(builder_, level_ + 1);
    if (!result_) result_ = recordTypeExtTail_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &(COMMA | RBRACE)
  private static boolean recordTypeExtTail_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExtTail_1_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = recordTypeExtTail_1_1_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | RBRACE
  private static boolean recordTypeExtTail_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeExtTail_1_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    return result_;
  }

  /* ********************************************************** */
  // recordTypeFieldHead <<countRecordField>> OP_COLON recordFieldType recordTypeDefault?
  public static boolean recordTypeField(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeField")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_TYPE_FIELD, "<record type field>");
    result_ = recordTypeFieldHead(builder_, level_ + 1);
    result_ = result_ && countRecordField(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 3
    result_ = result_ && report_error_(builder_, recordFieldType(builder_, level_ + 1));
    result_ = pinned_ && recordTypeField_4(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // recordTypeDefault?
  private static boolean recordTypeField_4(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeField_4")) return false;
    recordTypeDefault(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // LOWER_IDENT | UNDERSCORE | NAMED_UNDERSCORE
  static boolean recordTypeFieldFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldFirst")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT fieldQuestion? | (UNDERSCORE | NAMED_UNDERSCORE) <<rejectPaddingQuestion>>?
  static boolean recordTypeFieldHead(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldHead")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordTypeFieldHead_0(builder_, level_ + 1);
    if (!result_) result_ = recordTypeFieldHead_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // LOWER_IDENT fieldQuestion?
  private static boolean recordTypeFieldHead_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldHead_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && recordTypeFieldHead_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // fieldQuestion?
  private static boolean recordTypeFieldHead_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldHead_0_1")) return false;
    fieldQuestion(builder_, level_ + 1);
    return true;
  }

  // (UNDERSCORE | NAMED_UNDERSCORE) <<rejectPaddingQuestion>>?
  private static boolean recordTypeFieldHead_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldHead_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordTypeFieldHead_1_0(builder_, level_ + 1);
    result_ = result_ && recordTypeFieldHead_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // UNDERSCORE | NAMED_UNDERSCORE
  private static boolean recordTypeFieldHead_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldHead_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  // <<rejectPaddingQuestion>>?
  private static boolean recordTypeFieldHead_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldHead_1_1")) return false;
    rejectPaddingQuestion(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // !(recordTypeEnd | recordTypeFieldFirst)
  static boolean recordTypeFieldRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordTypeFieldRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // recordTypeEnd | recordTypeFieldFirst
  private static boolean recordTypeFieldRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFieldRecover_0")) return false;
    boolean result_;
    result_ = recordTypeEnd(builder_, level_ + 1);
    if (!result_) result_ = recordTypeFieldFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // recordTypeElem* (recordTypeExt COMMA?)?
  static boolean recordTypeFields(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFields")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordTypeFields_0(builder_, level_ + 1);
    result_ = result_ && recordTypeFields_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // recordTypeElem*
  private static boolean recordTypeFields_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFields_0")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!recordTypeElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "recordTypeFields_0", pos_)) break;
    }
    return true;
  }

  // (recordTypeExt COMMA?)?
  private static boolean recordTypeFields_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFields_1")) return false;
    recordTypeFields_1_0(builder_, level_ + 1);
    return true;
  }

  // recordTypeExt COMMA?
  private static boolean recordTypeFields_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFields_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordTypeExt(builder_, level_ + 1);
    result_ = result_ && recordTypeFields_1_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean recordTypeFields_1_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordTypeFields_1_0_1")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // <<recordUnsetAhead>> UNDERSCORE
  public static boolean recordUnset(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordUnset")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_UNSET, "<record unset>");
    result_ = recordUnsetAhead(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, UNDERSCORE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !LOWER_IDENT | &<<recordDeclEnd>> | <<missingRecordComma>>
  static boolean recordValueSeparator(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordValueSeparator")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordValueSeparator_0(builder_, level_ + 1);
    if (!result_) result_ = recordValueSeparator_1(builder_, level_ + 1);
    if (!result_) result_ = missingRecordComma(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !LOWER_IDENT
  private static boolean recordValueSeparator_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordValueSeparator_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !consumeToken(builder_, LOWER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // &<<recordDeclEnd>>
  private static boolean recordValueSeparator_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordValueSeparator_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = recordDeclEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // <<recoverInterpolation interpolationBody>> interpolationEnd
  public static boolean recoveredStringInterpolation(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recoveredStringInterpolation")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, STRING_INTERPOLATION, "<recovered string interpolation>");
    result_ = recoverInterpolation(builder_, level_ + 1, RocParser::interpolationBody);
    pinned_ = result_; // pin = 1
    result_ = result_ && interpolationEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // <<rejectAliasBlock>> associatedBlock
  static boolean rejectedAssociatedBlock(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rejectedAssociatedBlock")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = rejectAliasBlock(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && associatedBlock(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // &NO_SPACE_LPAREN optionalCallAllowed callArgs
  static boolean rejectedOptionalCall(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rejectedOptionalCall")) return false;
    if (!nextTokenIs(builder_, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = rejectedOptionalCall_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, optionalCallAllowed(builder_, level_ + 1));
    result_ = pinned_ && callArgs(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // &NO_SPACE_LPAREN
  private static boolean rejectedOptionalCall_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rejectedOptionalCall_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // &(DOT OP_SLASH) importRoot
  static boolean relativeImportRoot(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "relativeImportRoot")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = relativeImportRoot_0(builder_, level_ + 1);
    result_ = result_ && importRoot(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &(DOT OP_SLASH)
  private static boolean relativeImportRoot_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "relativeImportRoot_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = relativeImportRoot_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // DOT OP_SLASH
  private static boolean relativeImportRoot_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "relativeImportRoot_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, DOT, OP_SLASH);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<operandContinuation expr>> | (!() expr)
  static boolean requiredExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiredExpr")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, null, "<expr>");
    result_ = operandContinuation(builder_, level_ + 1, expr_parser_);
    if (!result_) result_ = requiredExpr_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // !() expr
  private static boolean requiredExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiredExpr_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = requiredExpr_1_0(builder_, level_ + 1);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean requiredExpr_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiredExpr_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiredExpr_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean requiredExpr_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // LBRACE scopedRequiresElems operandRBrace
  static boolean requiresBrace(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresBrace")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, scopedRequiresElems(builder_, level_ + 1));
    result_ = pinned_ && operandRBrace(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // <<operandGroupEnd>> | headerBraceEnd
  static boolean requiresBraceEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresBraceEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = headerBraceEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !requiresBraceEnd requiresEntry (COMMA | &RBRACE | <<operandGroupEnd>>)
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

  // !requiresBraceEnd
  private static boolean requiresElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiresBraceEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE | <<operandGroupEnd>>
  private static boolean requiresElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = requiresElem_2_1(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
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
  // requiresElem*
  static boolean requiresElems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresElems")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!requiresElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "requiresElems", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // requiresForClause? LOWER_IDENT OP_COLON requiresEntryType
  public static boolean requiresEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresEntry")) return false;
    if (!nextTokenIs(builder_, "<requires entry>", LBRACK, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, REQUIRES_ENTRY, "<requires entry>");
    result_ = requiresEntry_0(builder_, level_ + 1);
    result_ = result_ && consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 3
    result_ = result_ && requiresEntryType(builder_, level_ + 1);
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
  // <<missingAnnotationType requiresTypeAllowed>> | typeAnno
  static boolean requiresEntryType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresEntryType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingAnnotationType(builder_, level_ + 1, RocParser::requiresTypeAllowed);
    if (!result_) result_ = typeAnno(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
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
  // LBRACK requiresForElem* RBRACK KW_FOR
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

  // requiresForElem*
  private static boolean requiresForClause_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForClause_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!requiresForElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "requiresForClause_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !requiresForEnd requiresForAlias (COMMA | &RBRACK)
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

  // !requiresForEnd
  private static boolean requiresForElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiresForEnd(builder_, level_ + 1);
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
  // RBRACK | RBRACE | KW_FOR | headerListEnd
  static boolean requiresForEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForEnd")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = consumeToken(builder_, KW_FOR);
    if (!result_) result_ = headerListEnd(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !(requiresForEnd | UPPER_IDENT)
  static boolean requiresForRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiresForRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // requiresForEnd | UPPER_IDENT
  private static boolean requiresForRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresForRecover_0")) return false;
    boolean result_;
    result_ = requiresForEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // !(requiresBraceEnd | LBRACK | LOWER_IDENT)
  static boolean requiresRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiresRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // requiresBraceEnd | LBRACK | LOWER_IDENT
  private static boolean requiresRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresRecover_0")) return false;
    boolean result_;
    result_ = requiresBraceEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, LBRACK);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // typeOperandAllowed !<<requiresEntryAhead>>
  static boolean requiresTypeAllowed(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresTypeAllowed")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeOperandAllowed(builder_, level_ + 1);
    result_ = result_ && requiresTypeAllowed_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !<<requiresEntryAhead>>
  private static boolean requiresTypeAllowed_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "requiresTypeAllowed_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !requiresEntryAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // KW_AS (LOWER_IDENT | NAMED_UNDERSCORE)
  static boolean restAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "restAlias")) return false;
    if (!nextTokenIs(builder_, KW_AS)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, KW_AS);
    pinned_ = result_; // pin = 1
    result_ = result_ && restAlias_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE
  private static boolean restAlias_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "restAlias_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT <<countPatternPrimary>> (restAlias | <<rejectRestName>>)?
  public static boolean restPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "restPattern")) return false;
    if (!nextTokenIs(builder_, DOUBLE_DOT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, DOUBLE_DOT);
    result_ = result_ && countPatternPrimary(builder_, level_ + 1);
    result_ = result_ && restPattern_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, REST_PATTERN, result_);
    return result_;
  }

  // (restAlias | <<rejectRestName>>)?
  private static boolean restPattern_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "restPattern_2")) return false;
    restPattern_2_0(builder_, level_ + 1);
    return true;
  }

  // restAlias | <<rejectRestName>>
  private static boolean restPattern_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "restPattern_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = restAlias(builder_, level_ + 1);
    if (!result_) result_ = rejectRestName(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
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
  // simpleDeclStart | annotationStart | typeHeaderStart | whereAliasStart
  //                                | upperValueDeclStart | LBRACE | LPAREN
  static boolean rootDeclarationFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootDeclarationFirst")) return false;
    boolean result_;
    result_ = simpleDeclStart(builder_, level_ + 1);
    if (!result_) result_ = annotationStart(builder_, level_ + 1);
    if (!result_) result_ = typeHeaderStart(builder_, level_ + 1);
    if (!result_) result_ = whereAliasStart(builder_, level_ + 1);
    if (!result_) result_ = upperValueDeclStart(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, LBRACE);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // importStatement | keywordStmt | valueAnnotation | whereAliasDecl | rootTypeDecl | rootVarDecl | rootValueDecl
  static boolean rootStatement(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStatement")) return false;
    boolean result_;
    result_ = importStatement(builder_, level_ + 1);
    if (!result_) result_ = keywordStmt(builder_, level_ + 1);
    if (!result_) result_ = valueAnnotation(builder_, level_ + 1);
    if (!result_) result_ = whereAliasDecl(builder_, level_ + 1);
    if (!result_) result_ = rootTypeDecl(builder_, level_ + 1);
    if (!result_) result_ = rootVarDecl(builder_, level_ + 1);
    if (!result_) result_ = rootValueDecl(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !<<eof>> (rootStatement | <<wrongRootHead>>)
  static boolean rootStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStmt")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = rootStmt_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && rootStmt_1(builder_, level_ + 1);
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

  // rootStatement | <<wrongRootHead>>
  private static boolean rootStmt_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStmt_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = rootStatement(builder_, level_ + 1);
    if (!result_) result_ = wrongRootHead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // statementKeyword | rootDeclarationFirst
  static boolean rootStmtFirst(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStmtFirst")) return false;
    boolean result_;
    result_ = statementKeyword(builder_, level_ + 1);
    if (!result_) result_ = rootDeclarationFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !rootStmtFirst
  static boolean rootStmtRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootStmtRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !rootStmtFirst(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // <<rootTypeAhead>> typeDecl
  static boolean rootTypeDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootTypeDecl")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = rootTypeAhead(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && typeDecl(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // <<rootValueAhead>> patternPrimary valueBody
  public static boolean rootValueDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootValueDecl")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, VALUE_DECL, "<root value decl>");
    result_ = rootValueAhead(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, patternPrimary(builder_, level_ + 1));
    result_ = pinned_ && valueBody(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // KW_VAR LOWER_IDENT varInitializer
  public static boolean rootVarDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootVarDecl")) return false;
    if (!nextTokenIs(builder_, KW_VAR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VAR_DECL, null);
    result_ = consumeTokens(builder_, 1, KW_VAR, LOWER_IDENT);
    pinned_ = result_; // pin = 1
    result_ = result_ && varInitializer(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // importRoot localModule
  static boolean rootedModule(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "rootedModule")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = importRoot(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && localModule(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // <<operandAssociated associatedItems>> | (!() associatedItems)
  static boolean scopedAssociatedItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedAssociatedItems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandAssociated(builder_, level_ + 1, RocParser::associatedItems);
    if (!result_) result_ = scopedAssociatedItems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() associatedItems
  private static boolean scopedAssociatedItems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedAssociatedItems_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedAssociatedItems_1_0(builder_, level_ + 1);
    result_ = result_ && associatedItems(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedAssociatedItems_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedAssociatedItems_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedAssociatedItems_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedAssociatedItems_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<operandBlock blockItems>> | (!() blockItems)
  static boolean scopedBlockItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedBlockItems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandBlock(builder_, level_ + 1, RocParser::blockItems);
    if (!result_) result_ = scopedBlockItems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() blockItems
  private static boolean scopedBlockItems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedBlockItems_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedBlockItems_1_0(builder_, level_ + 1);
    result_ = result_ && blockItems(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedBlockItems_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedBlockItems_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedBlockItems_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedBlockItems_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<operandGroup callArgList>> | (!() callArgList)
  static boolean scopedCallArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedCallArgs")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroup(builder_, level_ + 1, RocParser::callArgList);
    if (!result_) result_ = scopedCallArgs_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() callArgList
  private static boolean scopedCallArgs_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedCallArgs_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedCallArgs_1_0(builder_, level_ + 1);
    result_ = result_ && callArgList(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedCallArgs_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedCallArgs_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedCallArgs_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedCallArgs_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<operandGroup constructionArgList>> | (!() constructionArgList)
  static boolean scopedConstructionArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedConstructionArgs")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroup(builder_, level_ + 1, RocParser::constructionArgList);
    if (!result_) result_ = scopedConstructionArgs_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() constructionArgList
  private static boolean scopedConstructionArgs_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedConstructionArgs_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedConstructionArgs_1_0(builder_, level_ + 1);
    result_ = result_ && constructionArgList(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedConstructionArgs_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedConstructionArgs_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedConstructionArgs_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedConstructionArgs_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<operandGroup listItems>> | (!() listItems)
  static boolean scopedListItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedListItems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroup(builder_, level_ + 1, RocParser::listItems);
    if (!result_) result_ = scopedListItems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() listItems
  private static boolean scopedListItems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedListItems_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedListItems_1_0(builder_, level_ + 1);
    result_ = result_ && listItems(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedListItems_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedListItems_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedListItems_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedListItems_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<operandGroup matchBranchList>> | (!() matchBranchList)
  static boolean scopedMatchBranches(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedMatchBranches")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroup(builder_, level_ + 1, RocParser::matchBranchList);
    if (!result_) result_ = scopedMatchBranches_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() matchBranchList
  private static boolean scopedMatchBranches_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedMatchBranches_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedMatchBranches_1_0(builder_, level_ + 1);
    result_ = result_ && matchBranchList(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedMatchBranches_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedMatchBranches_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedMatchBranches_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedMatchBranches_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<withPatternAlternatives pattern>> | patternPsiOnly
  static boolean scopedPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedPattern")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = withPatternAlternatives(builder_, level_ + 1, RocParser::pattern);
    if (!result_) result_ = patternPsiOnly(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<operandRecordType recordTypeFields>> | (!() recordTypeFields)
  static boolean scopedRecordTypeFields(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedRecordTypeFields")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandRecordType(builder_, level_ + 1, RocParser::recordTypeFields);
    if (!result_) result_ = scopedRecordTypeFields_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() recordTypeFields
  private static boolean scopedRecordTypeFields_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedRecordTypeFields_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedRecordTypeFields_1_0(builder_, level_ + 1);
    result_ = result_ && recordTypeFields(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedRecordTypeFields_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedRecordTypeFields_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedRecordTypeFields_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedRecordTypeFields_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<operandRequires requiresElems>> | (!() requiresElems)
  static boolean scopedRequiresElems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedRequiresElems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandRequires(builder_, level_ + 1, RocParser::requiresElems);
    if (!result_) result_ = scopedRequiresElems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() requiresElems
  private static boolean scopedRequiresElems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedRequiresElems_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedRequiresElems_1_0(builder_, level_ + 1);
    result_ = result_ && requiresElems(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedRequiresElems_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedRequiresElems_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedRequiresElems_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedRequiresElems_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<typeElements tagUnionElems>> | (!() tagUnionElems)
  static boolean scopedTagUnionElems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTagUnionElems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeElements(builder_, level_ + 1, RocParser::tagUnionElems);
    if (!result_) result_ = scopedTagUnionElems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() tagUnionElems
  private static boolean scopedTagUnionElems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTagUnionElems_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedTagUnionElems_1_0(builder_, level_ + 1);
    result_ = result_ && tagUnionElems(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedTagUnionElems_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTagUnionElems_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedTagUnionElems_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedTagUnionElems_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<operandGroup tupleItems>> | (!() tupleItems)
  static boolean scopedTupleItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTupleItems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroup(builder_, level_ + 1, RocParser::tupleItems);
    if (!result_) result_ = scopedTupleItems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() tupleItems
  private static boolean scopedTupleItems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTupleItems_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedTupleItems_1_0(builder_, level_ + 1);
    result_ = result_ && tupleItems(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedTupleItems_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTupleItems_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedTupleItems_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedTupleItems_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<typeElements tupleTypeElems>> | (!() tupleTypeElems)
  static boolean scopedTupleTypeElems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTupleTypeElems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeElements(builder_, level_ + 1, RocParser::tupleTypeElems);
    if (!result_) result_ = scopedTupleTypeElems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() tupleTypeElems
  private static boolean scopedTupleTypeElems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTupleTypeElems_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedTupleTypeElems_1_0(builder_, level_ + 1);
    result_ = result_ && tupleTypeElems(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedTupleTypeElems_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTupleTypeElems_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedTupleTypeElems_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedTupleTypeElems_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // <<typeElements typeArgumentList>> | (!() typeArgumentList)
  static boolean scopedTypeArgumentList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTypeArgumentList")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeElements(builder_, level_ + 1, RocParser::typeArgumentList);
    if (!result_) result_ = scopedTypeArgumentList_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !() typeArgumentList
  private static boolean scopedTypeArgumentList_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTypeArgumentList_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = scopedTypeArgumentList_1_0(builder_, level_ + 1);
    result_ = result_ && typeArgumentList(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !()
  private static boolean scopedTypeArgumentList_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "scopedTypeArgumentList_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !scopedTypeArgumentList_1_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // ()
  private static boolean scopedTypeArgumentList_1_0_0(PsiBuilder builder_, int level_) {
    return true;
  }

  /* ********************************************************** */
  // (LOWER_IDENT | NAMED_UNDERSCORE | UNDERSCORE) OP_ASSIGN
  static boolean simpleDeclStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "simpleDeclStart")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = simpleDeclStart_0(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_ASSIGN);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // LOWER_IDENT | NAMED_UNDERSCORE | UNDERSCORE
  private static boolean simpleDeclStart_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "simpleDeclStart_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, NAMED_UNDERSCORE);
    if (!result_) result_ = consumeToken(builder_, UNDERSCORE);
    return result_;
  }

  /* ********************************************************** */
  // primaryType directFunctionType?
  static boolean singleType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "singleType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = primaryType(builder_, level_ + 1);
    result_ = result_ && singleType_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // directFunctionType?
  private static boolean singleType_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "singleType_1")) return false;
    directFunctionType(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // KW_IMPORT | KW_VAR | KW_DBG | KW_EXPECT | forKeyword
  //                            | KW_WHILE | KW_RETURN | KW_BREAK | KW_CRASH
  static boolean statementKeyword(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "statementKeyword")) return false;
    boolean result_;
    result_ = consumeToken(builder_, KW_IMPORT);
    if (!result_) result_ = consumeToken(builder_, KW_VAR);
    if (!result_) result_ = consumeToken(builder_, KW_DBG);
    if (!result_) result_ = consumeToken(builder_, KW_EXPECT);
    if (!result_) result_ = forKeyword(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, KW_WHILE);
    if (!result_) result_ = consumeToken(builder_, KW_RETURN);
    if (!result_) result_ = consumeToken(builder_, KW_BREAK);
    if (!result_) result_ = consumeToken(builder_, KW_CRASH);
    return result_;
  }

  /* ********************************************************** */
  // STRING_PART | recoveredStringInterpolation
  static boolean stringElement(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "stringElement")) return false;
    boolean result_;
    result_ = consumeToken(builder_, STRING_PART);
    if (!result_) result_ = recoveredStringInterpolation(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // STRING_END | <<missingOperandPart '"a closing quote"'>>
  static boolean stringEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "stringEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, STRING_END);
    if (!result_) result_ = missingOperandPart(builder_, level_ + 1, "a closing quote");
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // STRING_START <<countStringEntry>> stringElement* stringEnd
  static boolean stringText(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "stringText")) return false;
    if (!nextTokenIs(builder_, STRING_START)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, STRING_START);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countStringEntry(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, stringText_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && stringEnd(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // stringElement*
  private static boolean stringText_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "stringText_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!stringElement(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "stringText_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // LOWER_IDENT | UPPER_IDENT NO_SPACE_DOT_UPPER_IDENT* NO_SPACE_DOT_LOWER_IDENT
  public static boolean symbolFunction(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolFunction")) return false;
    if (!nextTokenIs(builder_, "<symbol function>", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, SYMBOL_FUNCTION, "<symbol function>");
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = symbolFunction_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // UPPER_IDENT NO_SPACE_DOT_UPPER_IDENT* NO_SPACE_DOT_LOWER_IDENT
  private static boolean symbolFunction_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolFunction_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && symbolFunction_1_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT*
  private static boolean symbolFunction_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolFunction_1_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT)) break;
      if (!empty_element_parsed_guard_(builder_, "symbolFunction_1_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // LBRACE symbolMapElem* RBRACE
  static boolean symbolMap(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMap")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, symbolMap_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // symbolMapElem*
  private static boolean symbolMap_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMap_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!symbolMapElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "symbolMap_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !headerBraceEnd symbolMapEntry (COMMA | &RBRACE)
  static boolean symbolMapElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMapElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = symbolMapElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, symbolMapEntry(builder_, level_ + 1));
    result_ = pinned_ && symbolMapElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::symbolMapRecover);
    return result_ || pinned_;
  }

  // !headerBraceEnd
  private static boolean symbolMapElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMapElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !headerBraceEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean symbolMapElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMapElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = symbolMapElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean symbolMapElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMapElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // plainString OP_COLON symbolFunction
  public static boolean symbolMapEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMapEntry")) return false;
    if (!nextTokenIs(builder_, STRING_START)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, SYMBOL_MAP_ENTRY, null);
    result_ = plainString(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && symbolFunction(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !(headerBraceEnd | STRING_START)
  static boolean symbolMapRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMapRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !symbolMapRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // headerBraceEnd | STRING_START
  private static boolean symbolMapRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "symbolMapRecover_0")) return false;
    boolean result_;
    result_ = headerBraceEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, STRING_START);
    return result_;
  }

  /* ********************************************************** */
  // qualifiedTagHead <<countPatternPrimary>> tagPatternTail
  public static boolean tagPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPattern")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualifiedTagHead(builder_, level_ + 1);
    result_ = result_ && countPatternPrimary(builder_, level_ + 1);
    result_ = result_ && tagPatternTail(builder_, level_ + 1);
    exit_section_(builder_, marker_, TAG_PATTERN, result_);
    return result_;
  }

  /* ********************************************************** */
  // !RPAREN scopedPattern (COMMA | &RPAREN)
  static boolean tagPatternArg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArg")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tagPatternArg_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, scopedPattern(builder_, level_ + 1));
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
  // <<tagArguments>> NO_SPACE_LPAREN tagPatternArg* RPAREN
  public static boolean tagPatternArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArgs")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TAG_PATTERN_ARGS, "<tag pattern args>");
    result_ = tagArguments(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, NO_SPACE_LPAREN);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, tagPatternArgs_2(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RPAREN) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // tagPatternArg*
  private static boolean tagPatternArgs_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternArgs_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tagPatternArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tagPatternArgs_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // tagPatternArgs | nominalPatternBacking | emptyTagPatternTail
  static boolean tagPatternTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagPatternTail")) return false;
    boolean result_;
    result_ = tagPatternArgs(builder_, level_ + 1);
    if (!result_) result_ = nominalPatternBacking(builder_, level_ + 1);
    if (!result_) result_ = emptyTagPatternTail(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // !tagUnionEnd tagUnionMember COMMA?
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

  // !tagUnionEnd
  private static boolean tagUnionElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !tagUnionEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA?
  private static boolean tagUnionElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElem_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // tagUnionElem*
  static boolean tagUnionElems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionElems")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tagUnionElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tagUnionElems", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // DOUBLE_DOT | typeGroupEnd
  static boolean tagUnionEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionEnd")) return false;
    boolean result_;
    result_ = consumeToken(builder_, DOUBLE_DOT);
    if (!result_) result_ = typeGroupEnd(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // DOUBLE_DOT namedTypeExtension?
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

  // namedTypeExtension?
  private static boolean tagUnionExt_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionExt_1")) return false;
    namedTypeExtension(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // &typeAnnoFirst <<countTagUnionMember>> singleType
  public static boolean tagUnionMember(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMember")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TAG_UNION_MEMBER, "<tag union member>");
    result_ = tagUnionMember_0(builder_, level_ + 1);
    result_ = result_ && countTagUnionMember(builder_, level_ + 1);
    result_ = result_ && singleType(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // &typeAnnoFirst
  private static boolean tagUnionMember_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMember_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = typeAnnoFirst(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(tagUnionEnd | typeAnnoFirst)
  static boolean tagUnionMemberRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMemberRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !tagUnionMemberRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // tagUnionEnd | typeAnnoFirst
  private static boolean tagUnionMemberRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionMemberRecover_0")) return false;
    boolean result_;
    result_ = tagUnionEnd(builder_, level_ + 1);
    if (!result_) result_ = typeAnnoFirst(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // LBRACK <<countTypeGroup>> scopedTagUnionElems (tagUnionExt COMMA?)? operandRBrack
  public static boolean tagUnionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TAG_UNION_TYPE, null);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countTypeGroup(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, scopedTagUnionElems(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, tagUnionType_3(builder_, level_ + 1)) && result_;
    result_ = pinned_ && operandRBrack(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (tagUnionExt COMMA?)?
  private static boolean tagUnionType_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType_3")) return false;
    tagUnionType_3_0(builder_, level_ + 1);
    return true;
  }

  // tagUnionExt COMMA?
  private static boolean tagUnionType_3_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType_3_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tagUnionExt(builder_, level_ + 1);
    result_ = result_ && tagUnionType_3_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean tagUnionType_3_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagUnionType_3_0_1")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // LBRACE targetConfigElem* RBRACE
  public static boolean targetConfig(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfig")) return false;
    if (!nextTokenIs(builder_, LBRACE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_CONFIG, null);
    result_ = consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetConfig_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACE) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // targetConfigElem*
  private static boolean targetConfig_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfig_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!targetConfigElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "targetConfig_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !headerBraceEnd targetConfigEntry (COMMA | &RBRACE)
  static boolean targetConfigElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = targetConfigElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetConfigEntry(builder_, level_ + 1));
    result_ = pinned_ && targetConfigElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::braceLowerIdentRecover);
    return result_ || pinned_;
  }

  // !headerBraceEnd
  private static boolean targetConfigElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !headerBraceEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACE
  private static boolean targetConfigElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = targetConfigElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACE
  private static boolean targetConfigElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACE);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // targetInputsEntry | targetSettingEntry
  public static boolean targetConfigEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigEntry")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_CONFIG_ENTRY, "<target config entry>");
    result_ = targetInputsEntry(builder_, level_ + 1);
    if (!result_) result_ = targetSettingEntry(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LBRACK targetConfigValueElem* RBRACK
  public static boolean targetConfigList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigList")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_CONFIG_LIST, null);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetConfigList_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // targetConfigValueElem*
  private static boolean targetConfigList_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigList_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!targetConfigValueElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "targetConfigList_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // INT | targetString | UPPER_IDENT | LOWER_IDENT | targetConfigList
  public static boolean targetConfigValue(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigValue")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_CONFIG_VALUE, "<target config value>");
    result_ = consumeToken(builder_, INT);
    if (!result_) result_ = targetString(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = targetConfigList(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !targetListEnd targetConfigValue (COMMA | &RBRACK)
  static boolean targetConfigValueElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigValueElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = targetConfigValueElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetConfigValue(builder_, level_ + 1));
    result_ = pinned_ && targetConfigValueElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::targetConfigValueRecover);
    return result_ || pinned_;
  }

  // !targetListEnd
  private static boolean targetConfigValueElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigValueElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !targetListEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACK
  private static boolean targetConfigValueElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigValueElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = targetConfigValueElem_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &RBRACK
  private static boolean targetConfigValueElem_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigValueElem_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RBRACK);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(targetListEnd | INT | STRING_START | UPPER_IDENT | LOWER_IDENT | LBRACK)
  static boolean targetConfigValueRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigValueRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !targetConfigValueRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // targetListEnd | INT | STRING_START | UPPER_IDENT | LOWER_IDENT | LBRACK
  private static boolean targetConfigValueRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetConfigValueRecover_0")) return false;
    boolean result_;
    result_ = targetListEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, INT);
    if (!result_) result_ = consumeToken(builder_, STRING_START);
    if (!result_) result_ = consumeToken(builder_, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, LBRACK);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT OP_COLON targetConfig
  public static boolean targetEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetEntry")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_ENTRY, null);
    result_ = consumeTokens(builder_, 2, LOWER_IDENT, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && targetConfig(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // targetString | LOWER_IDENT | KW_APP
  public static boolean targetFile(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFile")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_FILE, "<target file>");
    result_ = targetString(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, KW_APP);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !targetListEnd targetFile (COMMA | &RBRACK)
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

  // !targetListEnd
  private static boolean targetFileElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !targetListEnd(builder_, level_ + 1);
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
  // LBRACK targetFileElem* RBRACK
  public static boolean targetFileList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileList")) return false;
    if (!nextTokenIs(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_FILE_LIST, null);
    result_ = consumeToken(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetFileList_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RBRACK) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // targetFileElem*
  private static boolean targetFileList_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileList_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!targetFileElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "targetFileList_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !(targetListEnd | STRING_START | LOWER_IDENT | KW_APP)
  static boolean targetFileRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !targetFileRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // targetListEnd | STRING_START | LOWER_IDENT | KW_APP
  private static boolean targetFileRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetFileRecover_0")) return false;
    boolean result_;
    result_ = targetListEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, STRING_START);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, KW_APP);
    return result_;
  }

  /* ********************************************************** */
  // (NO_SPACE_LPAREN | LPAREN) <<operandGroup expr>> operandRParen
  static boolean targetGroup(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetGroup")) return false;
    if (!nextTokenIs(builder_, "", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = targetGroup_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, operandGroup(builder_, level_ + 1, expr_parser_));
    result_ = pinned_ && operandRParen(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_LPAREN | LPAREN
  private static boolean targetGroup_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetGroup_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // 'inputs_dir' OP_COLON targetString
  public static boolean targetInputsDir(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetInputsDir")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_INPUTS_DIR, "<target inputs dir>");
    result_ = consumeToken(builder_, "inputs_dir");
    result_ = result_ && consumeToken(builder_, OP_COLON);
    result_ = result_ && targetString(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // 'inputs' OP_COLON targetFileList
  static boolean targetInputsEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetInputsEntry")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, "inputs");
    result_ = result_ && consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 2
    result_ = result_ && targetFileList(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // RBRACK | RBRACE | headerListEnd
  static boolean targetListEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetListEnd")) return false;
    boolean result_;
    result_ = consumeToken(builder_, RBRACK);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    if (!result_) result_ = headerListEnd(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // targetQualifiedName | tagExpr | (&LOWER_IDENT identExpr)
  static boolean targetName(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetName")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = targetQualifiedName(builder_, level_ + 1);
    if (!result_) result_ = tagExpr(builder_, level_ + 1);
    if (!result_) result_ = targetName_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &LOWER_IDENT identExpr
  private static boolean targetName_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetName_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = targetName_2_0(builder_, level_ + 1);
    result_ = result_ && identExpr(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &LOWER_IDENT
  private static boolean targetName_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetName_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // <<qualifiedTargetAhead>> (UPPER_IDENT | LOWER_IDENT)
  //                         (NO_SPACE_DOT_UPPER_IDENT+ NO_SPACE_DOT_LOWER_IDENT? | NO_SPACE_DOT_LOWER_IDENT)
  public static boolean targetQualifiedName(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetQualifiedName")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, QUALIFIED_NAME_EXPR, "<target qualified name>");
    result_ = qualifiedTargetAhead(builder_, level_ + 1);
    result_ = result_ && targetQualifiedName_1(builder_, level_ + 1);
    result_ = result_ && targetQualifiedName_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // UPPER_IDENT | LOWER_IDENT
  private static boolean targetQualifiedName_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetQualifiedName_1")) return false;
    boolean result_;
    result_ = consumeToken(builder_, UPPER_IDENT);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT+ NO_SPACE_DOT_LOWER_IDENT? | NO_SPACE_DOT_LOWER_IDENT
  private static boolean targetQualifiedName_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetQualifiedName_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = targetQualifiedName_2_0(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT+ NO_SPACE_DOT_LOWER_IDENT?
  private static boolean targetQualifiedName_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetQualifiedName_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = targetQualifiedName_2_0_0(builder_, level_ + 1);
    result_ = result_ && targetQualifiedName_2_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT+
  private static boolean targetQualifiedName_2_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetQualifiedName_2_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!consumeToken(builder_, NO_SPACE_DOT_UPPER_IDENT)) break;
      if (!empty_element_parsed_guard_(builder_, "targetQualifiedName_2_0_0", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_LOWER_IDENT?
  private static boolean targetQualifiedName_2_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetQualifiedName_2_0_1")) return false;
    consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    return true;
  }

  /* ********************************************************** */
  // LOWER_IDENT (OP_COLON targetConfigValue | &(COMMA | RBRACE))
  static boolean targetSettingEntry(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetSettingEntry")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    pinned_ = result_; // pin = 1
    result_ = result_ && targetSettingEntry_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // OP_COLON targetConfigValue | &(COMMA | RBRACE)
  private static boolean targetSettingEntry_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetSettingEntry_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = targetSettingEntry_1_0(builder_, level_ + 1);
    if (!result_) result_ = targetSettingEntry_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // OP_COLON targetConfigValue
  private static boolean targetSettingEntry_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetSettingEntry_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OP_COLON);
    result_ = result_ && targetConfigValue(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &(COMMA | RBRACE)
  private static boolean targetSettingEntry_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetSettingEntry_1_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = targetSettingEntry_1_1_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | RBRACE
  private static boolean targetSettingEntry_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetSettingEntry_1_1_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = consumeToken(builder_, RBRACE);
    return result_;
  }

  /* ********************************************************** */
  // STRING_START STRING_PART* (STRING_END | targetStringTail | unclosedTargetString)
  public static boolean targetString(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetString")) return false;
    if (!nextTokenIs(builder_, STRING_START)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TARGET_STRING, null);
    result_ = consumeToken(builder_, STRING_START);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetString_1(builder_, level_ + 1));
    result_ = pinned_ && targetString_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // STRING_PART*
  private static boolean targetString_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetString_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!consumeToken(builder_, STRING_PART)) break;
      if (!empty_element_parsed_guard_(builder_, "targetString_1", pos_)) break;
    }
    return true;
  }

  // STRING_END | targetStringTail | unclosedTargetString
  private static boolean targetString_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetString_2")) return false;
    boolean result_;
    result_ = consumeToken(builder_, STRING_END);
    if (!result_) result_ = targetStringTail(builder_, level_ + 1);
    if (!result_) result_ = unclosedTargetString(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // OPEN_STRING_INTERPOLATION targetStringToken* STRING_END
  static boolean targetStringTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetStringTail")) return false;
    if (!nextTokenIs(builder_, OPEN_STRING_INTERPOLATION)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, OPEN_STRING_INTERPOLATION);
    result_ = result_ && targetStringTail_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, STRING_END);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // targetStringToken*
  private static boolean targetStringTail_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetStringTail_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!targetStringToken(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "targetStringTail_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !(STRING_START | STRING_END | <<eof>>) <<consumeTokens 'builder_.getTokenType()'>>
  static boolean targetStringToken(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetStringToken")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = targetStringToken_0(builder_, level_ + 1);
    result_ = result_ && consumeTokens(builder_, level_ + 1, builder_.getTokenType());
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !(STRING_START | STRING_END | <<eof>>)
  private static boolean targetStringToken_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetStringToken_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !targetStringToken_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // STRING_START | STRING_END | <<eof>>
  private static boolean targetStringToken_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetStringToken_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, STRING_START);
    if (!result_) result_ = consumeToken(builder_, STRING_END);
    if (!result_) result_ = eof(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !headerBraceEnd (targetInputsDir | targetEntry) COMMA?
  static boolean targetsElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = targetsElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, targetsElem_1(builder_, level_ + 1));
    result_ = pinned_ && targetsElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::braceLowerIdentRecover);
    return result_ || pinned_;
  }

  // !headerBraceEnd
  private static boolean targetsElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !headerBraceEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // targetInputsDir | targetEntry
  private static boolean targetsElem_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem_1")) return false;
    boolean result_;
    result_ = targetInputsDir(builder_, level_ + 1);
    if (!result_) result_ = targetEntry(builder_, level_ + 1);
    return result_;
  }

  // COMMA?
  private static boolean targetsElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "targetsElem_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // <<tupleConstructionAhead>> DOT constructionArgs
  static boolean tupleConstructionTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleConstructionTail")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tupleConstructionAhead(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, DOT);
    result_ = result_ && constructionArgs(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // typeArrow functionResult
  public static boolean tupleEmptyFunction(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleEmptyFunction")) return false;
    if (!nextTokenIs(builder_, "<tuple empty function>", OP_ARROW, OP_FAT_ARROW)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, FUNCTION_TYPE, "<tuple empty function>");
    result_ = typeArrow(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && functionResult(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // tupleEmptyFunction &RPAREN
  static boolean tupleEmptyFunctionTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleEmptyFunctionTail")) return false;
    if (!nextTokenIs(builder_, "", OP_ARROW, OP_FAT_ARROW)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tupleEmptyFunction(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && tupleEmptyFunctionTail_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // &RPAREN
  private static boolean tupleEmptyFunctionTail_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleEmptyFunctionTail_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !(RPAREN | <<operandGroupEnd>>) expr (COMMA | &RPAREN | <<operandGroupEnd>>)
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

  // !(RPAREN | <<operandGroupEnd>>)
  private static boolean tupleExprElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExprElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !tupleExprElem_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // RPAREN | <<operandGroupEnd>>
  private static boolean tupleExprElem_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExprElem_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, RPAREN);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA | &RPAREN | <<operandGroupEnd>>
  private static boolean tupleExprElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExprElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = tupleExprElem_2_1(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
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
  // &COMMA <<tupleFnCommasAhead>> (COMMA primaryType)* COMMA? typeArrow
  static boolean tupleFnArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFnArgs")) return false;
    if (!nextTokenIs(builder_, COMMA)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tupleFnArgs_0(builder_, level_ + 1);
    result_ = result_ && tupleFnCommasAhead(builder_, level_ + 1);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, tupleFnArgs_2(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, tupleFnArgs_3(builder_, level_ + 1)) && result_;
    result_ = pinned_ && typeArrow(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // &COMMA
  private static boolean tupleFnArgs_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFnArgs_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, COMMA);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // (COMMA primaryType)*
  private static boolean tupleFnArgs_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFnArgs_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tupleFnArgs_2_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tupleFnArgs_2", pos_)) break;
    }
    return true;
  }

  // COMMA primaryType
  private static boolean tupleFnArgs_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFnArgs_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && primaryType(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean tupleFnArgs_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFnArgs_3")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // tupleFunctionType &RPAREN
  static boolean tupleFunctionTail(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFunctionTail")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tupleFunctionType(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && tupleFunctionTail_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // &RPAREN
  private static boolean tupleFunctionTail_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFunctionTail_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // (tupleFnArgs | typeArrow) functionResult
  public static boolean tupleFunctionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFunctionType")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _LEFT_, FUNCTION_TYPE, "<tuple function type>");
    result_ = tupleFunctionType_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && functionResult(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // tupleFnArgs | typeArrow
  private static boolean tupleFunctionType_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleFunctionType_0")) return false;
    boolean result_;
    result_ = tupleFnArgs(builder_, level_ + 1);
    if (!result_) result_ = typeArrow(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // tupleExprElem*
  static boolean tupleItems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleItems")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tupleExprElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tupleItems", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // (NO_SPACE_LPAREN | LPAREN) <<countPatternPrimary>> tuplePatternElem* RPAREN
  public static boolean tuplePattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePattern")) return false;
    if (!nextTokenIs(builder_, "<tuple pattern>", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, TUPLE_PATTERN, "<tuple pattern>");
    result_ = tuplePattern_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countPatternPrimary(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, tuplePattern_2(builder_, level_ + 1)) && result_;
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
  private static boolean tuplePattern_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePattern_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tuplePatternElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tuplePattern_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !RPAREN scopedPattern (COMMA | &RPAREN)
  static boolean tuplePatternElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tuplePatternElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tuplePatternElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, scopedPattern(builder_, level_ + 1));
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
  // typeRound <<countTypeGroup>> scopedTupleTypeElems operandRParen
  public static boolean tupleType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleType")) return false;
    if (!nextTokenIs(builder_, "<tuple type>", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, TUPLE_TYPE, "<tuple type>");
    result_ = typeRound(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countTypeGroup(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, scopedTupleTypeElems(builder_, level_ + 1)) && result_;
    result_ = pinned_ && operandRParen(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // !typeGroupEnd primaryType (tupleFunctionTail COMMA? | COMMA | &RPAREN | <<operandGroupEnd>>)
  static boolean tupleTypeElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = tupleTypeElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, primaryType(builder_, level_ + 1));
    result_ = pinned_ && tupleTypeElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::typeGroupRecover);
    return result_ || pinned_;
  }

  // !typeGroupEnd
  private static boolean tupleTypeElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !typeGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // tupleFunctionTail COMMA? | COMMA | &RPAREN | <<operandGroupEnd>>
  private static boolean tupleTypeElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tupleTypeElem_2_0(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = tupleTypeElem_2_2(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // tupleFunctionTail COMMA?
  private static boolean tupleTypeElem_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tupleFunctionTail(builder_, level_ + 1);
    result_ = result_ && tupleTypeElem_2_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean tupleTypeElem_2_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_2_0_1")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  // &RPAREN
  private static boolean tupleTypeElem_2_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElem_2_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, RPAREN);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // (tupleEmptyFunctionTail COMMA?)? tupleTypeElem*
  static boolean tupleTypeElems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tupleTypeElems_0(builder_, level_ + 1);
    result_ = result_ && tupleTypeElems_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (tupleEmptyFunctionTail COMMA?)?
  private static boolean tupleTypeElems_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElems_0")) return false;
    tupleTypeElems_0_0(builder_, level_ + 1);
    return true;
  }

  // tupleEmptyFunctionTail COMMA?
  private static boolean tupleTypeElems_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElems_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tupleEmptyFunctionTail(builder_, level_ + 1);
    result_ = result_ && tupleTypeElems_0_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean tupleTypeElems_0_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElems_0_0_1")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  // tupleTypeElem*
  private static boolean tupleTypeElems_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleTypeElems_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!tupleTypeElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "tupleTypeElems_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // primaryType functionType?
  static boolean typeAnno(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeAnno")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = primaryType(builder_, level_ + 1);
    result_ = result_ && typeAnno_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // functionType?
  private static boolean typeAnno_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeAnno_1")) return false;
    functionType(builder_, level_ + 1);
    return true;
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
  // !typeGroupEnd singleType (COMMA | &RPAREN | <<operandGroupEnd>>)
  static boolean typeArgument(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgument")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = typeArgument_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, singleType(builder_, level_ + 1));
    result_ = pinned_ && typeArgument_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::typeGroupRecover);
    return result_ || pinned_;
  }

  // !typeGroupEnd
  private static boolean typeArgument_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgument_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !typeGroupEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RPAREN | <<operandGroupEnd>>
  private static boolean typeArgument_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgument_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = typeArgument_2_1(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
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
  // typeArgument*
  static boolean typeArgumentList(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArgumentList")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!typeArgument(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeArgumentList", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // NO_SPACE_LPAREN <<countTypeGroup>> scopedTypeArgumentList operandRParen
  public static boolean typeArguments(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArguments")) return false;
    if (!nextTokenIs(builder_, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_ARGUMENTS, null);
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countTypeGroup(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, scopedTypeArgumentList(builder_, level_ + 1)) && result_;
    result_ = pinned_ && operandRParen(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // OP_ARROW | OP_FAT_ARROW
  static boolean typeArrow(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeArrow")) return false;
    if (!nextTokenIs(builder_, "", OP_ARROW, OP_FAT_ARROW)) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_ARROW);
    if (!result_) result_ = consumeToken(builder_, OP_FAT_ARROW);
    return result_;
  }

  /* ********************************************************** */
  // typeHeader (aliasTypeTail | nominalTypeTail)
  public static boolean typeDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeDecl")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeHeader(builder_, level_ + 1);
    result_ = result_ && typeDecl_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, TYPE_DECL, result_);
    return result_;
  }

  // aliasTypeTail | nominalTypeTail
  private static boolean typeDecl_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeDecl_1")) return false;
    boolean result_;
    result_ = aliasTypeTail(builder_, level_ + 1);
    if (!result_) result_ = nominalTypeTail(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // OP_COLON | OP_COLON_EQUAL | OP_DOUBLE_COLON
  static boolean typeDeclOperator(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeDeclOperator")) return false;
    boolean result_;
    result_ = consumeToken(builder_, OP_COLON);
    if (!result_) result_ = consumeToken(builder_, OP_COLON_EQUAL);
    if (!result_) result_ = consumeToken(builder_, OP_DOUBLE_COLON);
    return result_;
  }

  /* ********************************************************** */
  // &COMMA <<typeFnCommasAhead>> (COMMA primaryType)+ typeArrow
  static boolean typeFnArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeFnArgs")) return false;
    if (!nextTokenIs(builder_, COMMA)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = typeFnArgs_0(builder_, level_ + 1);
    result_ = result_ && typeFnCommasAhead(builder_, level_ + 1);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, typeFnArgs_2(builder_, level_ + 1));
    result_ = pinned_ && typeArrow(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // &COMMA
  private static boolean typeFnArgs_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeFnArgs_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, COMMA);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // (COMMA primaryType)+
  private static boolean typeFnArgs_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeFnArgs_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeFnArgs_2_0(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!typeFnArgs_2_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeFnArgs_2", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA primaryType
  private static boolean typeFnArgs_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeFnArgs_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && primaryType(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<operandGroupEnd>> | <<outerTypeCloser>> | KW_WHERE | typeStatementStart | <<whereMethodConstraintAhead>>
  static boolean typeGroupEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeGroupEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = outerTypeCloser(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, KW_WHERE);
    if (!result_) result_ = typeStatementStart(builder_, level_ + 1);
    if (!result_) result_ = whereMethodConstraintAhead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(typeGroupEnd | COMMA | typeAnnoFirst)
  static boolean typeGroupRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeGroupRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !typeGroupRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // typeGroupEnd | COMMA | typeAnnoFirst
  private static boolean typeGroupRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeGroupRecover_0")) return false;
    boolean result_;
    result_ = typeGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = typeAnnoFirst(builder_, level_ + 1);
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
  // (NO_SPACE_LPAREN | LPAREN) <<countTypeGroup>> typeHeaderArg* RPAREN
  public static boolean typeHeaderArgs(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArgs")) return false;
    if (!nextTokenIs(builder_, "<type header args>", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_HEADER_ARGS, "<type header args>");
    result_ = typeHeaderArgs_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countTypeGroup(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, typeHeaderArgs_2(builder_, level_ + 1)) && result_;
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
  private static boolean typeHeaderArgs_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderArgs_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!typeHeaderArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeHeaderArgs_2", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // UPPER_IDENT (typeDeclOperator | NO_SPACE_LPAREN | LPAREN)
  static boolean typeHeaderStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderStart")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && typeHeaderStart_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // typeDeclOperator | NO_SPACE_LPAREN | LPAREN
  private static boolean typeHeaderStart_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeHeaderStart_1")) return false;
    boolean result_;
    result_ = typeDeclOperator(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // !(typeStatementStart | <<whereMethodConstraintAhead>> | <<recordFieldTypeBoundary>>)
  static boolean typeOperandAllowed(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeOperandAllowed")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !typeOperandAllowed_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // typeStatementStart | <<whereMethodConstraintAhead>> | <<recordFieldTypeBoundary>>
  private static boolean typeOperandAllowed_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeOperandAllowed_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeStatementStart(builder_, level_ + 1);
    if (!result_) result_ = whereMethodConstraintAhead(builder_, level_ + 1);
    if (!result_) result_ = recordFieldTypeBoundary(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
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
  // UPPER_IDENT qualifierSegment* typeArguments?
  //                 | LOWER_IDENT qualifiedTypeTail?
  public static boolean typeReference(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference")) return false;
    if (!nextTokenIs(builder_, "<type reference>", LOWER_IDENT, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, TYPE_REFERENCE, "<type reference>");
    result_ = typeReference_0(builder_, level_ + 1);
    if (!result_) result_ = typeReference_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // UPPER_IDENT qualifierSegment* typeArguments?
  private static boolean typeReference_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    result_ = result_ && typeReference_0_1(builder_, level_ + 1);
    result_ = result_ && typeReference_0_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // qualifierSegment*
  private static boolean typeReference_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference_0_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!qualifierSegment(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "typeReference_0_1", pos_)) break;
    }
    return true;
  }

  // typeArguments?
  private static boolean typeReference_0_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference_0_2")) return false;
    typeArguments(builder_, level_ + 1);
    return true;
  }

  // LOWER_IDENT qualifiedTypeTail?
  private static boolean typeReference_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && typeReference_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // qualifiedTypeTail?
  private static boolean typeReference_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeReference_1_1")) return false;
    qualifiedTypeTail(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // NO_SPACE_LPAREN | LPAREN
  static boolean typeRound(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeRound")) return false;
    if (!nextTokenIs(builder_, "", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_LPAREN);
    if (!result_) result_ = consumeToken(builder_, LPAREN);
    return result_;
  }

  /* ********************************************************** */
  // statementKeyword | <<typeDeclAhead>>
  static boolean typeStatementStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "typeStatementStart")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = statementKeyword(builder_, level_ + 1);
    if (!result_) result_ = typeDeclAhead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // OPEN_STRING_INTERPOLATION unclosedTargetStringToken* STRING_END
  static boolean unclosedTargetString(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "unclosedTargetString")) return false;
    if (!nextTokenIs(builder_, OPEN_STRING_INTERPOLATION)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, OPEN_STRING_INTERPOLATION);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, unclosedTargetString_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, STRING_END) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // unclosedTargetStringToken*
  private static boolean unclosedTargetString_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "unclosedTargetString_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!unclosedTargetStringToken(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "unclosedTargetString_1", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // !(headerListEnd | headerDeclarationStart) targetStringToken
  static boolean unclosedTargetStringToken(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "unclosedTargetStringToken")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = unclosedTargetStringToken_0(builder_, level_ + 1);
    result_ = result_ && targetStringToken(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // !(headerListEnd | headerDeclarationStart)
  private static boolean unclosedTargetStringToken_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "unclosedTargetStringToken_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !unclosedTargetStringToken_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // headerListEnd | headerDeclarationStart
  private static boolean unclosedTargetStringToken_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "unclosedTargetStringToken_0_0")) return false;
    boolean result_;
    result_ = headerListEnd(builder_, level_ + 1);
    if (!result_) result_ = headerDeclarationStart(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // UNDERSCORE <<countPatternPrimary>>
  public static boolean underscorePattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "underscorePattern")) return false;
    if (!nextTokenIs(builder_, UNDERSCORE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, UNDERSCORE);
    result_ = result_ && countPatternPrimary(builder_, level_ + 1);
    exit_section_(builder_, marker_, UNDERSCORE_PATTERN, result_);
    return result_;
  }

  /* ********************************************************** */
  // &UPPER_IDENT <<rootValueAhead>>
  static boolean upperValueDeclStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "upperValueDeclStart")) return false;
    if (!nextTokenIs(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = upperValueDeclStart_0(builder_, level_ + 1);
    result_ = result_ && rootValueAhead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &UPPER_IDENT
  private static boolean upperValueDeclStart_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "upperValueDeclStart_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, UPPER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // KW_VAR? (LOWER_IDENT | NAMED_UNDERSCORE) OP_COLON annotationType parseWhereClause?
  public static boolean valueAnnotation(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueAnnotation")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VALUE_ANNOTATION, "<value annotation>");
    result_ = valueAnnotation_0(builder_, level_ + 1);
    result_ = result_ && valueAnnotation_1(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 3
    result_ = result_ && report_error_(builder_, annotationType(builder_, level_ + 1));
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

  // parseWhereClause?
  private static boolean valueAnnotation_4(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueAnnotation_4")) return false;
    parseWhereClause(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // OP_ASSIGN expr
  static boolean valueBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueBody")) return false;
    if (!nextTokenIs(builder_, OP_ASSIGN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, OP_ASSIGN);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // <<blockValueAhead>> patternNoAlts valueBody
  public static boolean valueDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "valueDecl")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, VALUE_DECL, "<value decl>");
    result_ = blockValueAhead(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, patternNoAlts(builder_, level_ + 1));
    result_ = pinned_ && valueBody(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // KW_VAR LOWER_IDENT varInitializer?
  public static boolean varDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varDecl")) return false;
    if (!nextTokenIs(builder_, KW_VAR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VAR_DECL, null);
    result_ = consumeTokens(builder_, 1, KW_VAR, LOWER_IDENT);
    pinned_ = result_; // pin = 1
    result_ = result_ && varDecl_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // varInitializer?
  private static boolean varDecl_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varDecl_2")) return false;
    varInitializer(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // OP_ASSIGN varValue
  static boolean varInitializer(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varInitializer")) return false;
    if (!nextTokenIs(builder_, OP_ASSIGN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, OP_ASSIGN);
    pinned_ = result_; // pin = 1
    result_ = result_ && varValue(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // KW_VAR <<countPatternPrimary>> (LOWER_IDENT | <<rejectVarPatternName>>)
  public static boolean varPattern(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varPattern")) return false;
    if (!nextTokenIs(builder_, KW_VAR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VAR_PATTERN, null);
    result_ = consumeToken(builder_, KW_VAR);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countPatternPrimary(builder_, level_ + 1));
    result_ = pinned_ && varPattern_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // LOWER_IDENT | <<rejectVarPatternName>>
  private static boolean varPattern_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varPattern_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    if (!result_) result_ = rejectVarPatternName(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(simpleDeclStart | annotationStart | upperValueDeclStart | whereAliasStart) expr
  static boolean varValue(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varValue")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, null, "<initializer expression>");
    result_ = varValue_0(builder_, level_ + 1);
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // !(simpleDeclStart | annotationStart | upperValueDeclStart | whereAliasStart)
  private static boolean varValue_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varValue_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !varValue_0_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // simpleDeclStart | annotationStart | upperValueDeclStart | whereAliasStart
  private static boolean varValue_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "varValue_0_0")) return false;
    boolean result_;
    result_ = simpleDeclStart(builder_, level_ + 1);
    if (!result_) result_ = annotationStart(builder_, level_ + 1);
    if (!result_) result_ = upperValueDeclStart(builder_, level_ + 1);
    if (!result_) result_ = whereAliasStart(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // LOWER_IDENT dottedUpper+ typeArguments?
  public static boolean whereAlias(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAlias")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHERE_ALIAS, null);
    result_ = consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && whereAlias_1(builder_, level_ + 1);
    pinned_ = result_; // pin = 2
    result_ = result_ && whereAlias_2(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // dottedUpper+
  private static boolean whereAlias_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAlias_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = dottedUpper(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!dottedUpper(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "whereAlias_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // typeArguments?
  private static boolean whereAlias_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAlias_2")) return false;
    typeArguments(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // whereAliasStart LOWER_IDENT dottedUpper typeHeaderArgs? OP_COLON parseWhereClause rejectedAssociatedBlock?
  public static boolean whereAliasDecl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAliasDecl")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHERE_ALIAS_DECL, null);
    result_ = whereAliasStart(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && dottedUpper(builder_, level_ + 1);
    result_ = result_ && whereAliasDecl_3(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, OP_COLON);
    pinned_ = result_; // pin = 5
    result_ = result_ && report_error_(builder_, parseWhereClause(builder_, level_ + 1));
    result_ = pinned_ && whereAliasDecl_6(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // typeHeaderArgs?
  private static boolean whereAliasDecl_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAliasDecl_3")) return false;
    typeHeaderArgs(builder_, level_ + 1);
    return true;
  }

  // rejectedAssociatedBlock?
  private static boolean whereAliasDecl_6(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAliasDecl_6")) return false;
    rejectedAssociatedBlock(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // &LOWER_IDENT <<whereAliasAhead>>
  static boolean whereAliasStart(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAliasStart")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = whereAliasStart_0(builder_, level_ + 1);
    result_ = result_ && whereAliasAhead(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &LOWER_IDENT
  private static boolean whereAliasStart_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereAliasStart_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // !whereClauseEnd whereConstraint (COMMA | &RBRACK | <<operandGroupEnd>>)
  static boolean whereClauseElem(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElem")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = whereClauseElem_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, whereConstraint(builder_, level_ + 1));
    result_ = pinned_ && whereClauseElem_2(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, RocParser::whereClauseRecover);
    return result_ || pinned_;
  }

  // !whereClauseEnd
  private static boolean whereClauseElem_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElem_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !whereClauseEnd(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // COMMA | &RBRACK | <<operandGroupEnd>>
  private static boolean whereClauseElem_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElem_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = whereClauseElem_2_1(builder_, level_ + 1);
    if (!result_) result_ = operandGroupEnd(builder_, level_ + 1);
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
  // whereClauseElem+
  static boolean whereClauseElems(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseElems")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = whereClauseElem(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!whereClauseElem(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "whereClauseElems", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<operandGroupEnd>> | <<outerWhereCloser>> | typeStatementStart
  static boolean whereClauseEnd(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseEnd")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = operandGroupEnd(builder_, level_ + 1);
    if (!result_) result_ = outerWhereCloser(builder_, level_ + 1);
    if (!result_) result_ = typeStatementStart(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // !(whereClauseEnd | COMMA | LOWER_IDENT)
  static boolean whereClauseRecover(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseRecover")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !whereClauseRecover_0(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // whereClauseEnd | COMMA | LOWER_IDENT
  private static boolean whereClauseRecover_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereClauseRecover_0")) return false;
    boolean result_;
    result_ = whereClauseEnd(builder_, level_ + 1);
    if (!result_) result_ = consumeToken(builder_, COMMA);
    if (!result_) result_ = consumeToken(builder_, LOWER_IDENT);
    return result_;
  }

  /* ********************************************************** */
  // &LOWER_IDENT <<countWhereConstraint>> (whereMethod | whereAlias)
  static boolean whereConstraint(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereConstraint")) return false;
    if (!nextTokenIs(builder_, LOWER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = whereConstraint_0(builder_, level_ + 1);
    result_ = result_ && countWhereConstraint(builder_, level_ + 1);
    result_ = result_ && whereConstraint_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // &LOWER_IDENT
  private static boolean whereConstraint_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereConstraint_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, LOWER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // whereMethod | whereAlias
  private static boolean whereConstraint_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereConstraint_2")) return false;
    boolean result_;
    result_ = whereMethod(builder_, level_ + 1);
    if (!result_) result_ = whereAlias(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // &COMMA <<whereFnComma>> COMMA primaryType
  static boolean whereFnArg(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFnArg")) return false;
    if (!nextTokenIs(builder_, COMMA)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = whereFnArg_0(builder_, level_ + 1);
    result_ = result_ && whereFnComma(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, COMMA);
    pinned_ = result_; // pin = 3
    result_ = result_ && primaryType(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // &COMMA
  private static boolean whereFnArg_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFnArg_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeToken(builder_, COMMA);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // whereFnArg+ (typeArrow | <<missingOperandPart '"a function type arrow"'>>)
  static boolean whereFnHead(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFnHead")) return false;
    if (!nextTokenIs(builder_, COMMA)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = whereFnHead_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && whereFnHead_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // whereFnArg+
  private static boolean whereFnHead_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFnHead_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = whereFnArg(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!whereFnArg(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "whereFnHead_0", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // typeArrow | <<missingOperandPart '"a function type arrow"'>>
  private static boolean whereFnHead_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFnHead_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = typeArrow(builder_, level_ + 1);
    if (!result_) result_ = missingOperandPart(builder_, level_ + 1, "a function type arrow");
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<missingOperandPart '"a function result type"'>> | functionResult
  static boolean whereFunctionResult(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFunctionResult")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingOperandPart(builder_, level_ + 1, "a function result type");
    if (!result_) result_ = functionResult(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // (whereFnHead | typeArrow) whereFunctionResult
  public static boolean whereFunctionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFunctionType")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _LEFT_, FUNCTION_TYPE, "<where function type>");
    result_ = whereFunctionType_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && whereFunctionResult(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // whereFnHead | typeArrow
  private static boolean whereFunctionType_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereFunctionType_0")) return false;
    boolean result_;
    result_ = whereFnHead(builder_, level_ + 1);
    if (!result_) result_ = typeArrow(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // <<whereMethodAhead>> LOWER_IDENT (NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT) OP_COLON whereMethodType whereFunctionType?
  public static boolean whereMethod(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereMethod")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHERE_METHOD, "<where method>");
    result_ = whereMethodAhead(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, LOWER_IDENT);
    result_ = result_ && whereMethod_2(builder_, level_ + 1);
    pinned_ = result_; // pin = 3
    result_ = result_ && report_error_(builder_, consumeToken(builder_, OP_COLON));
    result_ = pinned_ && report_error_(builder_, whereMethodType(builder_, level_ + 1)) && result_;
    result_ = pinned_ && whereMethod_5(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // NO_SPACE_DOT_LOWER_IDENT | DOT_LOWER_IDENT
  private static boolean whereMethod_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereMethod_2")) return false;
    boolean result_;
    result_ = consumeToken(builder_, NO_SPACE_DOT_LOWER_IDENT);
    if (!result_) result_ = consumeToken(builder_, DOT_LOWER_IDENT);
    return result_;
  }

  // whereFunctionType?
  private static boolean whereMethod_5(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereMethod_5")) return false;
    whereFunctionType(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // <<missingAnnotationType typeOperandAllowed>> | primaryType
  static boolean whereMethodType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whereMethodType")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingAnnotationType(builder_, level_ + 1, RocParser::typeOperandAllowed);
    if (!result_) result_ = primaryType(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // <<missingOperandPart '"a while body"'>> | requiredExpr
  static boolean whileBody(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whileBody")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = missingOperandPart(builder_, level_ + 1, "a while body");
    if (!result_) result_ = requiredExpr(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // KW_WHILE  expr whileBody
  public static boolean whileStmt(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "whileStmt")) return false;
    if (!nextTokenIs(builder_, KW_WHILE)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, WHILE_STMT, null);
    result_ = consumeToken(builder_, KW_WHILE);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, expr(builder_, level_ + 1, -1));
    result_ = pinned_ && whileBody(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // typeRound <<countTypeGroup>> RPAREN typeArrow functionResult
  public static boolean zeroArgFunctionType(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "zeroArgFunctionType")) return false;
    if (!nextTokenIs(builder_, "<zero arg function type>", LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, FUNCTION_TYPE, "<zero arg function type>");
    result_ = typeRound(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countTypeGroup(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, RPAREN)) && result_;
    result_ = pinned_ && report_error_(builder_, typeArrow(builder_, level_ + 1)) && result_;
    result_ = pinned_ && functionResult(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // Expression root: expr
  // Operator priority table:
  // 0: POSTFIX(rangeStopExpr) BINARY(rangeExpr)
  // 1: POSTFIX(orStopExpr) BINARY(orExpr)
  // 2: POSTFIX(andStopExpr) BINARY(andExpr)
  // 3: POSTFIX(comparisonStopExpr) BINARY(comparisonExpr)
  // 4: POSTFIX(binQuestionStopExpr) BINARY(binQuestionExpr)
  // 5: POSTFIX(coalesceStopExpr) BINARY(coalesceExpr)
  // 6: POSTFIX(addStopExpr) BINARY(addExpr)
  // 7: POSTFIX(mulStopExpr) BINARY(mulExpr)
  // 8: PREFIX(unaryExpr)
  // 9: POSTFIX(guardedCallExpr)
  // 10: POSTFIX(methodCallExpr)
  // 11: POSTFIX(optionalFieldAccessExpr)
  // 12: POSTFIX(fieldAccessExpr)
  // 13: POSTFIX(tupleAccessExpr)
  // 14: POSTFIX(recordConstructionExpr)
  // 15: POSTFIX(tupleConstructionExpr)
  // 16: POSTFIX(recordBuilderExpr)
  // 17: POSTFIX(invalidDotTupleExpr)
  // 18: POSTFIX(arrowCallExpr)
  // 19: POSTFIX(pipeSuffixExpr)
  // 20: POSTFIX(questionSuffixExpr)
  // 21: ATOM(intLiteral)
  // 22: ATOM(floatLiteral)
  // 23: ATOM(charLiteral)
  // 24: ATOM(string)
  // 25: ATOM(multilineStringExpr)
  // 26: ATOM(qualifiedNameExpr)
  // 27: ATOM(tagExpr)
  // 28: ATOM(identExpr)
  // 29: ATOM(ellipsisExpr)
  // 30: ATOM(ifExpr)
  // 31: ATOM(matchExpr)
  // 32: ATOM(forExpr)
  // 33: ATOM(lambdaExpr)
  // 34: ATOM(dbgExpr)
  // 35: ATOM(returnExpr)
  // 36: ATOM(crashExpr)
  // 37: ATOM(breakExpr)
  // 38: ATOM(listExpr)
  // 39: ATOM(tupleExpr)
  // 40: ATOM(plainRecordExpr)
  // 41: ATOM(blockExpr)
  public static boolean expr(PsiBuilder builder_, int level_, int priority_) {
    if (!recursion_guard_(builder_, level_, "expr")) return false;
    addVariant(builder_, "<expr>");
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, "<expr>");
    result_ = unaryExpr(builder_, level_ + 1);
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
    if (!result_) result_ = returnExpr(builder_, level_ + 1);
    if (!result_) result_ = crashExpr(builder_, level_ + 1);
    if (!result_) result_ = breakExpr(builder_, level_ + 1);
    if (!result_) result_ = listExpr(builder_, level_ + 1);
    if (!result_) result_ = tupleExpr(builder_, level_ + 1);
    if (!result_) result_ = plainRecordExpr(builder_, level_ + 1);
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
      if (priority_ < 0 && binaryOperandStopped(builder_, level_ + 1, rangeStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 0 && exprLoopPart(builder_, level_ + 1, RocParser::rangeOp)) {
        result_ = expr(builder_, level_, 0);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 1 && binaryOperandStopped(builder_, level_ + 1, orStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 1 && consumeTokenSmart(builder_, KW_OR)) {
        result_ = expr(builder_, level_, 0);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 2 && binaryOperandStopped(builder_, level_ + 1, andStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 2 && consumeTokenSmart(builder_, KW_AND)) {
        result_ = expr(builder_, level_, 1);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 3 && binaryOperandStopped(builder_, level_ + 1, comparisonStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 3 && comparisonExpr_0(builder_, level_ + 1)) {
        result_ = expr(builder_, level_, 3);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 4 && binaryOperandStopped(builder_, level_ + 1, binQuestionStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 4 && consumeTokenSmart(builder_, OP_QUESTION)) {
        result_ = expr(builder_, level_, 4);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 5 && binaryOperandStopped(builder_, level_ + 1, coalesceStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 5 && consumeTokenSmart(builder_, OP_DOUBLE_QUESTION)) {
        result_ = expr(builder_, level_, 5);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 6 && binaryOperandStopped(builder_, level_ + 1, addStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 6 && addExpr_0(builder_, level_ + 1)) {
        result_ = expr(builder_, level_, 6);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 7 && binaryOperandStopped(builder_, level_ + 1, mulStopOperators)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 7 && exprLoopPart(builder_, level_ + 1, RocParser::mulOp)) {
        result_ = expr(builder_, level_, 7);
        exit_section_(builder_, level_, marker_, BINARY_EXPR, result_, true, null);
      }
      else if (priority_ < 9 && exprLoopPart(builder_, level_ + 1, RocParser::callArgs)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, CALL_EXPR, result_, true, null);
      }
      else if (priority_ < 10 && methodCallExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, METHOD_CALL_EXPR, result_, true, null);
      }
      else if (priority_ < 11 && optionalFieldAccessExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, OPTIONAL_FIELD_ACCESS_EXPR, result_, true, null);
      }
      else if (priority_ < 12 && fieldAccessExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, FIELD_ACCESS_EXPR, result_, true, null);
      }
      else if (priority_ < 13 && tupleAccessExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, TUPLE_ACCESS_EXPR, result_, true, null);
      }
      else if (priority_ < 14 && recordConstructionTail(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, RECORD_CONSTRUCTION_EXPR, result_, true, null);
      }
      else if (priority_ < 15 && tupleConstructionTail(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, TUPLE_CONSTRUCTION_EXPR, result_, true, null);
      }
      else if (priority_ < 16 && recordBuilderExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, RECORD_BUILDER_EXPR, result_, true, null);
      }
      else if (priority_ < 17 && invalidDotTupleTail(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, INVALID_DOT_TUPLE_EXPR, result_, true, null);
      }
      else if (priority_ < 18 && arrowCallExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, ARROW_CALL_EXPR, result_, true, null);
      }
      else if (priority_ < 19 && pipeSuffixExpr_0(builder_, level_ + 1)) {
        result_ = true;
        exit_section_(builder_, level_, marker_, PIPE_EXPR, result_, true, null);
      }
      else if (priority_ < 20 && consumeTokenSmart(builder_, NO_SPACE_OP_QUESTION)) {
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
    result_ = pinned_ && expr(builder_, level_, 8);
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

  // (NO_SPACE_DOT_QUESTION_LOWER_IDENT | DOT_QUESTION_LOWER_IDENT) rejectedOptionalCall?
  private static boolean optionalFieldAccessExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "optionalFieldAccessExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = optionalFieldAccessExpr_0_0(builder_, level_ + 1);
    result_ = result_ && optionalFieldAccessExpr_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_QUESTION_LOWER_IDENT | DOT_QUESTION_LOWER_IDENT
  private static boolean optionalFieldAccessExpr_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "optionalFieldAccessExpr_0_0")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, NO_SPACE_DOT_QUESTION_LOWER_IDENT);
    if (!result_) result_ = consumeTokenSmart(builder_, DOT_QUESTION_LOWER_IDENT);
    return result_;
  }

  // rejectedOptionalCall?
  private static boolean optionalFieldAccessExpr_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "optionalFieldAccessExpr_0_1")) return false;
    rejectedOptionalCall(builder_, level_ + 1);
    return true;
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

  // <<recordBuilderAhead>> NO_SPACE_DOT_UPPER_IDENT+
  private static boolean recordBuilderExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordBuilderExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = recordBuilderAhead(builder_, level_ + 1);
    result_ = result_ && recordBuilderExpr_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // NO_SPACE_DOT_UPPER_IDENT+
  private static boolean recordBuilderExpr_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "recordBuilderExpr_0_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, NO_SPACE_DOT_UPPER_IDENT);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!consumeTokenSmart(builder_, NO_SPACE_DOT_UPPER_IDENT)) break;
      if (!empty_element_parsed_guard_(builder_, "recordBuilderExpr_0_1", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // <<arrowAllowed>> (OP_ARROW | OP_FAT_ARROW) (arrowCallTarget | <<missingArrowTarget>>)
  private static boolean arrowCallExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = arrowAllowed(builder_, level_ + 1);
    result_ = result_ && arrowCallExpr_0_1(builder_, level_ + 1);
    result_ = result_ && arrowCallExpr_0_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // OP_ARROW | OP_FAT_ARROW
  private static boolean arrowCallExpr_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallExpr_0_1")) return false;
    boolean result_;
    result_ = consumeTokenSmart(builder_, OP_ARROW);
    if (!result_) result_ = consumeTokenSmart(builder_, OP_FAT_ARROW);
    return result_;
  }

  // arrowCallTarget | <<missingArrowTarget>>
  private static boolean arrowCallExpr_0_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arrowCallExpr_0_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = arrowCallTarget(builder_, level_ + 1);
    if (!result_) result_ = missingArrowTarget(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // OP_PIZZA <<pipeTarget pipePrimary callArgs recordBacking constructionArgs>>
  private static boolean pipeSuffixExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "pipeSuffixExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, OP_PIZZA);
    result_ = result_ && pipeTarget(builder_, level_ + 1, RocParser::pipePrimary, RocParser::callArgs, RocParser::recordBacking, RocParser::constructionArgs);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // INT literalTypeSuffix?
  public static boolean intLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "intLiteral")) return false;
    if (!nextTokenIsSmart(builder_, INT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, INT);
    result_ = result_ && intLiteral_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, INT_LITERAL, result_);
    return result_;
  }

  // literalTypeSuffix?
  private static boolean intLiteral_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "intLiteral_1")) return false;
    literalTypeSuffix(builder_, level_ + 1);
    return true;
  }

  // FLOAT literalTypeSuffix?
  public static boolean floatLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "floatLiteral")) return false;
    if (!nextTokenIsSmart(builder_, FLOAT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, FLOAT);
    result_ = result_ && floatLiteral_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, FLOAT_LITERAL, result_);
    return result_;
  }

  // literalTypeSuffix?
  private static boolean floatLiteral_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "floatLiteral_1")) return false;
    literalTypeSuffix(builder_, level_ + 1);
    return true;
  }

  // SINGLE_QUOTE literalTypeSuffix?
  public static boolean charLiteral(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "charLiteral")) return false;
    if (!nextTokenIsSmart(builder_, SINGLE_QUOTE)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, SINGLE_QUOTE);
    result_ = result_ && charLiteral_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, CHAR_LITERAL, result_);
    return result_;
  }

  // literalTypeSuffix?
  private static boolean charLiteral_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "charLiteral_1")) return false;
    literalTypeSuffix(builder_, level_ + 1);
    return true;
  }

  // stringText literalTypeSuffix?
  public static boolean string(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "string")) return false;
    if (!nextTokenIsSmart(builder_, STRING_START)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = stringText(builder_, level_ + 1);
    result_ = result_ && string_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, STRING, result_);
    return result_;
  }

  // literalTypeSuffix?
  private static boolean string_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "string_1")) return false;
    literalTypeSuffix(builder_, level_ + 1);
    return true;
  }

  // MULTILINE_STRING_START <<countStringEntry>> multilineStringPart* multilineLiteralTypeSuffix?
  public static boolean multilineStringExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineStringExpr")) return false;
    if (!nextTokenIsSmart(builder_, MULTILINE_STRING_START)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MULTILINE_STRING_EXPR, null);
    result_ = consumeTokenSmart(builder_, MULTILINE_STRING_START);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, countStringEntry(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, multilineStringExpr_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && multilineStringExpr_3(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // multilineStringPart*
  private static boolean multilineStringExpr_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineStringExpr_2")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!multilineStringPart(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "multilineStringExpr_2", pos_)) break;
    }
    return true;
  }

  // multilineLiteralTypeSuffix?
  private static boolean multilineStringExpr_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "multilineStringExpr_3")) return false;
    multilineLiteralTypeSuffix(builder_, level_ + 1);
    return true;
  }

  // &UPPER_IDENT !<<recordDefaultTypeDeclAhead>> UPPER_IDENT
  //                       (exprUpperSegment+ exprLowerSegment? | exprLowerSegment)
  public static boolean qualifiedNameExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr")) return false;
    if (!nextTokenIsSmart(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualifiedNameExpr_0(builder_, level_ + 1);
    result_ = result_ && qualifiedNameExpr_1(builder_, level_ + 1);
    result_ = result_ && consumeTokenSmart(builder_, UPPER_IDENT);
    result_ = result_ && qualifiedNameExpr_3(builder_, level_ + 1);
    exit_section_(builder_, marker_, QUALIFIED_NAME_EXPR, result_);
    return result_;
  }

  // &UPPER_IDENT
  private static boolean qualifiedNameExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeTokenSmart(builder_, UPPER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // !<<recordDefaultTypeDeclAhead>>
  private static boolean qualifiedNameExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordDefaultTypeDeclAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // exprUpperSegment+ exprLowerSegment? | exprLowerSegment
  private static boolean qualifiedNameExpr_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr_3")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualifiedNameExpr_3_0(builder_, level_ + 1);
    if (!result_) result_ = exprLowerSegment(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // exprUpperSegment+ exprLowerSegment?
  private static boolean qualifiedNameExpr_3_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr_3_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = qualifiedNameExpr_3_0_0(builder_, level_ + 1);
    result_ = result_ && qualifiedNameExpr_3_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // exprUpperSegment+
  private static boolean qualifiedNameExpr_3_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr_3_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = exprUpperSegment(builder_, level_ + 1);
    while (result_) {
      int pos_ = current_position_(builder_);
      if (!exprUpperSegment(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "qualifiedNameExpr_3_0_0", pos_)) break;
    }
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // exprLowerSegment?
  private static boolean qualifiedNameExpr_3_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "qualifiedNameExpr_3_0_1")) return false;
    exprLowerSegment(builder_, level_ + 1);
    return true;
  }

  // &UPPER_IDENT !<<recordDefaultTypeDeclAhead>> UPPER_IDENT
  public static boolean tagExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagExpr")) return false;
    if (!nextTokenIsSmart(builder_, UPPER_IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = tagExpr_0(builder_, level_ + 1);
    result_ = result_ && tagExpr_1(builder_, level_ + 1);
    result_ = result_ && consumeTokenSmart(builder_, UPPER_IDENT);
    exit_section_(builder_, marker_, TAG_EXPR, result_);
    return result_;
  }

  // &UPPER_IDENT
  private static boolean tagExpr_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagExpr_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _AND_);
    result_ = consumeTokenSmart(builder_, UPPER_IDENT);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // !<<recordDefaultTypeDeclAhead>>
  private static boolean tagExpr_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tagExpr_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NOT_);
    result_ = !recordDefaultTypeDeclAhead(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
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

  // KW_IF ifOperands
  public static boolean ifExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "ifExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_IF)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IF_EXPR, null);
    result_ = consumeTokenSmart(builder_, KW_IF);
    pinned_ = result_; // pin = 1
    result_ = result_ && ifOperands(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // KW_MATCH fullMatchSubject <<skipMatchSubjectJunk matchSubjectEnd>> matchBody
  public static boolean matchExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "matchExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_MATCH)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MATCH_EXPR, null);
    result_ = consumeTokenSmart(builder_, KW_MATCH);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, fullMatchSubject(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, skipMatchSubjectJunk(builder_, level_ + 1, RocParser::matchSubjectEnd)) && result_;
    result_ = pinned_ && matchBody(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // forKeyword forOperands
  public static boolean forExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "forExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_FOR, KW_FOR_BANG)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, FOR_EXPR, "<for expr>");
    result_ = forKeyword(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && forOperands(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // OP_BAR lambdaParamElem* OP_BAR requiredExpr
  public static boolean lambdaExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "lambdaExpr")) return false;
    if (!nextTokenIsSmart(builder_, OP_BAR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LAMBDA_EXPR, null);
    result_ = consumeTokenSmart(builder_, OP_BAR);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, lambdaExpr_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, OP_BAR)) && result_;
    result_ = pinned_ && requiredExpr(builder_, level_ + 1) && result_;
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

  // KW_RETURN expr
  public static boolean returnExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "returnExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_RETURN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RETURN_EXPR, null);
    result_ = consumeTokenSmart(builder_, KW_RETURN);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // KW_CRASH expr
  public static boolean crashExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "crashExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_CRASH)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, CRASH_EXPR, null);
    result_ = consumeTokenSmart(builder_, KW_CRASH);
    pinned_ = result_; // pin = 1
    result_ = result_ && expr(builder_, level_ + 1, -1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // KW_BREAK
  public static boolean breakExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "breakExpr")) return false;
    if (!nextTokenIsSmart(builder_, KW_BREAK)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokenSmart(builder_, KW_BREAK);
    exit_section_(builder_, marker_, BREAK_EXPR, result_);
    return result_;
  }

  // LBRACK scopedListItems operandRBrack
  public static boolean listExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "listExpr")) return false;
    if (!nextTokenIsSmart(builder_, LBRACK)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LIST_EXPR, null);
    result_ = consumeTokenSmart(builder_, LBRACK);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, scopedListItems(builder_, level_ + 1));
    result_ = pinned_ && operandRBrack(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (NO_SPACE_LPAREN | LPAREN) scopedTupleItems operandRParen
  public static boolean tupleExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "tupleExpr")) return false;
    if (!nextTokenIsSmart(builder_, LPAREN, NO_SPACE_LPAREN)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _COLLAPSE_, TUPLE_EXPR, "<tuple expr>");
    result_ = tupleExpr_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, scopedTupleItems(builder_, level_ + 1));
    result_ = pinned_ && operandRParen(builder_, level_ + 1) && result_;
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

  // <<recordBody>> <<plainRecord recordFields>>
  public static boolean plainRecordExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "plainRecordExpr")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, RECORD_EXPR, "<plain record expr>");
    result_ = recordBody(builder_, level_ + 1);
    result_ = result_ && plainRecord(builder_, level_ + 1, RocParser::recordFields);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // <<blockBody>> LBRACE scopedBlockItems operandRBrace
  public static boolean blockExpr(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "blockExpr")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, BLOCK_EXPR, "<block expr>");
    result_ = blockBody(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, LBRACE);
    pinned_ = result_; // pin = 2
    result_ = result_ && report_error_(builder_, scopedBlockItems(builder_, level_ + 1));
    result_ = pinned_ && operandRBrace(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  static final Parser KW_EXPOSES_parser_ = (builder_, level_) -> consumeToken(builder_, KW_EXPOSES);
  static final Parser KW_PACKAGES_parser_ = (builder_, level_) -> consumeToken(builder_, KW_PACKAGES);
  static final Parser KW_PROVIDES_parser_ = (builder_, level_) -> consumeToken(builder_, KW_PROVIDES);
  static final Parser expr_parser_ = (builder_, level_) -> expr(builder_, level_ + 1, -1);
}
