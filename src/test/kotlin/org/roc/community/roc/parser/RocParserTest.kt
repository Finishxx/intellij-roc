package org.roc.community.roc.parser

import com.intellij.psi.impl.DebugUtil
import com.intellij.testFramework.ParsingTestCase
import java.nio.file.Path
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.roc.community.roc.parserTestDataPath

@RunWith(JUnit4::class)
class RocParsingTest : ParsingTestCase("", "roc", RocParserDefinition()) {
    override fun setUp() {
        super.setUp()
        registerRocBraceMatcher(testRootDisposable)
    }

    override fun getTestDataPath(): String = parserTestDataPath().toString()

    @Test
    fun testOperandContinuation() = doTest(true, true)

    @Test
    fun testRecoverOperandDeclaration() = doTest(true)

    @Test
    fun testRecoverOperandRequires() = doTest(true)

    @Test
    fun testRecoverOperandInterpolation() = doTest(true)

    @Test
    fun testRecoverOperandBlockList() = doTest(true)

    @Test
    fun testPlatformHeadersWithoutOperandStops() {
        val headers = listOf(
            "platform \"p\" requires { [M : m] for } exposes [] packages {} provides {}",
            "platform \"p\" requires { [M : m] } exposes [] packages {} provides {}",
            "platform \"p\" requires { [M : m] main! : T } exposes [] packages {} provides {}",
            "platform \"p\" requires { [M : m] for main! : T } exposes [] packages {} provides {}",
            "platform \"p\" requires { main! : T } exposes [] packages {} provides {}",
            "platform \"p\" requires {} { main! : T } exposes [] packages {} provides {}",
            "platform \"p\" requires {} exposes [] provides {}",
            "platform \"p\" requires {} packages {} provides {}",
            "platform \"p\" requires {} exposes [] packages {}",
            "platform \"p\" requires {} packages {} exposes [] provides {}",
            "platform \"p\" exposes [] packages {} requires {} provides {}",
            "platform \"p\" requires { [M : m",
            "platform \"p\" requires {} exposes [A",
            "platform \"p\" requires {} exposes [] packages { dep:",
            "platform \"p\" requires {} exposes [] packages {} provides { \"main!\":",
        )
        val actual = headers.joinToString("\n") { DebugUtil.psiToString(createPsiFile("probe.roc", it), true) }
        assertSameLinesWithFile(Path.of(testDataPath, "PlatformHeadersWithoutOperandStops.txt").toString(), actual)
    }

    @Test
    fun testRecoverOperandOpenersAtEof() {
        val openers = listOf(
            "x = f(", "x = a.f(", "x = [", "x = (", "x = {", "x = { ..", "x = Box.{",
            "x = Box.(", "x = a -> (", "x = a |> (", "x : Wrap(", "x : (", "x : {",
            "x : [", "x = match n {", "Box := T .{", "x : T where [",
            "x = \"${'$'}{", "platform \"p\" requires {", "platform \"p\" requires {} {",
        )
        val actual = openers.flatMap { opener -> listOf("", " \t\n", " # comment").map { opener + it } }
            .joinToString("") { DebugUtil.psiToString(createPsiFile("probe.roc", it), true) }
        assertSameLinesWithFile(Path.of(testDataPath, "RecoverOperandOpeners.txt").toString(), actual)
    }

    @Test
    fun testRecordTypeFields() = doTest(true, true)

    @Test
    fun testRecoverRecordTypeFields() = doTest(true)

    @Test
    fun testRecoverRecordTypeExtensions() = doTest(true)

    @Test
    fun testTagUnionExtensions() = doTest(true, true)

    @Test
    fun testRecoverTagUnionExtensions() = doTest(true)

    @Test
    fun testRecordValueFields() = doTest(true, true)

    @Test
    fun testRecoverRecordValueFields() = doTest(true)

    @Test
    fun testRecoverRecordUnsetPuns() = doTest(true)

    @Test
    fun testRecoverRecordUnsetStatements() = doTest(true)

    @Test
    fun testRecoverRecordValueBeforeMissingTypes() = doTest(true)

    @Test
    fun testRecordPatternFields() = doTest(true, true)

    @Test
    fun testRecoverRecordPatternSeparators() = doTest(true)

    @Test
    fun testRecoverRecordTypeBoundaries() = doTest(true)

    @Test
    fun testRecoverDeclarationTypes() = doTest(true)

    @Test
    fun testRecoverRequiresTypes() = doTest(true)

    @Test
    fun testAppHeaderMinimal() = doTest(true, true)

    @Test
    fun testModuleHeader() = doTest(true, true)

    @Test
    fun testHostedHeader() = doTest(true, true)

    @Test
    fun testPackageHeader() = doTest(true, true)

    @Test
    fun testPackageHeaderVersionPin() = doTest(true, true)

    @Test
    fun testExposedItemVariants() = doTest(true, true)

    @Test
    fun testHeaderTrailingComma() = doTest(true, true)

    @Test
    fun testAppGlueVersion() = doTest(true, true)

    @Test
    fun testPackageHeaderWithoutDeps() = doTest(true, true)

    @Test
    fun testImportPaths() = doTest(true, true)

    @Test
    fun testRemovedPlatformProvides() = doTest(true)

    @Test
    fun testRemovedPlatformTargets() = doTest(true)

    @Test
    fun testRemovedPlatformNameInterpolation() = doTest(true)

    @Test
    fun testRemovedPlatformDependency() = doTest(true)

    @Test
    fun testRemovedPlatformPackages() = doTest(true)

    @Test
    fun testRecoverSymbolMapsBad() = doTest(true)

    @Test
    fun testRecoverHeaderImports() = doTest(true)

    @Test
    fun testRecoverContextualImportCase() = doTest(true)

    @Test
    fun testRecoverContextualGlueCase() = doTest(true)

    @Test
    fun testRecoverContextualTargetCase() = doTest(true)

    @Test
    fun testRecoverExposureBeforeStatements() = doTest(true)

    @Test
    fun testRecoverExposureBeforeDependencies() = doTest(true)

    @Test
    fun testRecoverExposureBeforeSection() = doTest(true)

    @Test
    fun testRecoverTargetStringUnclosed() = doTest(true)

    @Test
    fun testRecoverTargetInterpolationUnclosed() = doTest(true)

    @Test
    fun testRecoverFileImportByteTypeUnclosed() = doTest(true)

    // -- types (now exercised via value annotations; see Roc.bnf) --

    @Test
    fun testTypeVar() = doTest(true, true)

    @Test
    fun testTypeRecord() = doTest(true, true)

    @Test
    fun testTypeRecordExt() = doTest(true, true)

    @Test
    fun testTypeFunction() = doTest(true, true)

    @Test
    fun testTypeEffectfulFn() = doTest(true, true)

    @Test
    fun testTypeApply() = doTest(true, true)

    @Test
    fun testTypeQualified() = doTest(true, true)

    @Test
    fun testTypeTagUnion() = doTest(true, true)

    @Test
    fun testTypeTuple() = doTest(true, true)

    @Test
    fun testTypeArrowModes() = doTest(true, true)

    @Test
    fun testTypeUnionMemberModes() = doTest(true, true)

    @Test
    fun testRecoverAnnotationArrow() = doTest(true)

    @Test
    fun testRecoverTupleArrow() = doTest(true)

    @Test
    fun testRecoverTagUnionArrow() = doTest(true)

    @Test
    fun testRecoverFunctionResultBeforeStatements() = doTest(true)

    @Test
    fun testRecoverAnnotationMissingType() = doTest(true)

    @Test
    fun testRecoverWhereMethodMissingType() = doTest(true)

    @Test
    fun testTypeAnnotationLineBreak() = doTest(true, true)

    @Test
    fun testRecoverTypeGroupsBeforeDestructures() = doTest(true)

    @Test
    fun testRecoverTagUnionBadBeforeDeclaration() = doTest(true)

    @Test
    fun testRecoverTupleTypeBeforeDeclarations() = doTest(true)

    @Test
    fun testRecoverTagUnionBeforeDeclarations() = doTest(true)

    @Test
    fun testRecoverNestedTypeArgumentClosers() = doTest(true)

    @Test
    fun testRecoverWhereBeforeImport() = doTest(true)

    @Test
    fun testRecoverWhereMethodArrow() = doTest(true)

    @Test
    fun testRecoverRecordFieldArrow() = doTest(true)

    @Test
    fun testTypeInferred() = doTest(true, true)

    // -- type-declaration statements (M3.5; see Roc.bnf) --

    @Test
    fun testTypeAlias() = doTest(true, true)

    @Test
    fun testTypeNominal() = doTest(true, true)

    @Test
    fun testTypeOpaque() = doTest(true, true)

    @Test
    fun testAnnotationWhere() = doTest(true, true)

    @Test
    fun testTypeReferencePositions() = doTest(true, true)

    @Test
    fun testWhereAliasDeclarations() = doTest(true, true)

    @Test
    fun testWhereMethodCommaOwnership() = doTest(true, true)

    @Test
    fun testWhereAliasExpressionHeads() = doTest(true, true)

    @Test
    fun testRecoverTypeVariableApplication() = doTest(true)

    @Test
    fun testRecoverWhereAliasDeclarations() = doTest(true)

    @Test
    fun testRecoverWhereMethodComma() = doTest(true)

    @Test
    fun testRecoverWhereAndTypeClosers() = doTest(true)

    @Test
    fun testRecoverWhereAliasHeads() = doTest(true)

    @Test
    fun testRecoverWhereAliasArgumentBeforeMethod() = doTest(true)

    @Test
    fun testRecoverWhereMethodAfterJunkGroup() = doTest(true)

    @Test
    fun testRecoverWhereMethodAfterVariableGroup() = doTest(true)

    @Test
    fun testRecoverWhereMethodAfterJunkBracketGroup() = doTest(true)

    @Test
    fun testRecoverWhereMethodAfterNestedJunkBracketGroup() = doTest(true)

    @Test
    fun testRecoverWhereBeforeTypeDeclaration() = doTest(true)

    @Test
    fun testRecoverWhereBeforeAliasDeclaration() = doTest(true)

    @Test
    fun testWhereAliasNotBraceBlockMarker() = doTest(true)

    @Test
    fun testRecoverHeaderBeforeWhereAlias() = doTest(true)

    @Test
    fun testRecoverWhereBeforeBlockCloser() = doTest(true)

    // -- imports (M2) --

    @Test
    fun testImportSimple() = doTest(true, true)

    @Test
    fun testImportQualified() = doTest(true, true)

    @Test
    fun testImportAlias() = doTest(true, true)

    @Test
    fun testImportExposing() = doTest(true, true)

    @Test
    fun testImportFile() = doTest(true, true)

    // -- patterns (M3, hosted by a TEMP destructuring decl; see Roc.bnf) --

    @Test
    fun testPatternIdent() = doTest(true, true)

    @Test
    fun testPatternUnderscore() = doTest(true, true)

    @Test
    fun testPatternTag() = doTest(true, true)

    @Test
    fun testPatternTuple() = doTest(true, true)

    @Test
    fun testPatternRecord() = doTest(true, true)

    @Test
    fun testPatternRecordRest() = doTest(true, true)

    @Test
    fun testPatternList() = doTest(true, true)

    @Test
    fun testPatternAs() = doTest(true, true)

    @Test
    fun testPatternAlternatives() = doTest(true, true)

    @Test
    fun testPatternNominal() = doTest(true, true)

    @Test
    fun testRecoverNominalPattern() = doTest(true)

    @Test
    fun testRecoverNominalDeclaration() = doTest(true)

    @Test
    fun testRecoverVarBeforeNominalDecl() = doTest(true)

    @Test
    fun testRecoverHeaderBeforeNominalDecl() = doTest(true)

    @Test
    fun testRecoverAssociatedBeforeNominalDecl() = doTest(true)

    @Test
    fun testRecoverExpressionInterpolationBracket() = doTest(true)

    @Test
    fun testRecoverAppHeaderBeforeNominalDecl() = doTest(true)

    @Test
    fun testRecoverBlockBeforeNominalDecl() = doTest(true)

    @Test
    fun testRecoverInterpolationParen() = doTest(true)

    @Test
    fun testRecoverInterpolationList() = doTest(true)

    @Test
    fun testRecoverInterpolationBrace() = doTest(true)

    @Test
    fun testRecoverInterpolationNestedString() = doTest(true)

    @Test
    fun testRecoverPatternInterpolationOpeners() = doTest(true)

    @Test
    fun testInterpolationBalancedGroups() = doTest(true, true)

    @Test
    fun testBlockNominalDispatch() = doTest(true, true)

    @Test
    fun testRecoverLowerNominalDeclaration() = doTest(true)

    @Test
    fun testPatternLiterals() = doTest(true, true)

    @Test
    fun testRecoverLiteralPatterns() = doTest(true)

    @Test
    fun testPatternCaptures() = doTest(true, true)

    @Test
    fun testRecoverPatternCaptures() = doTest(true)

    @Test
    fun testPatternRestAndVar() = doTest(true, true)

    @Test
    fun testRecoverPatternRestAndVar() = doTest(true)

    @Test
    fun testRecoverPatternBranchStarts() = doTest(true)

    // -- expression atoms (M4a, hosted by the destructuring decl; see Roc.bnf) --

    @Test
    fun testExprInt() = doTest(true, true)

    @Test
    fun testExprFloat() = doTest(true, true)

    @Test
    fun testExprString() = doTest(true, true)

    @Test
    fun testExprChar() = doTest(true, true)

    @Test
    fun testExprIdent() = doTest(true, true)

    @Test
    fun testExprTag() = doTest(true, true)

    // -- collection expressions (M4b, hosted by the destructuring decl; see Roc.bnf) --

    @Test
    fun testExprListEmpty() = doTest(true, true)

    @Test
    fun testExprList() = doTest(true, true)

    @Test
    fun testExprTuple() = doTest(true, true)

    @Test
    fun testExprParenSingle() = doTest(true, true)

    @Test
    fun testExprRecordEmpty() = doTest(true, true)

    @Test
    fun testExprRecord() = doTest(true, true)

    @Test
    fun testExprRecordShorthand() = doTest(true, true)

    @Test
    fun testExprRecordUpdate() = doTest(true, true)

    @Test
    fun testExprNested() = doTest(true, true)

    // -- suffixes & qualification (M4c; hosted by valueDecl; see Roc.bnf) --

    @Test
    fun testExprCall() = doTest(true, true)

    @Test
    fun testExprCallEmpty() = doTest(true, true)

    @Test
    fun testExprFieldAccess() = doTest(true, true)

    @Test
    fun testExprTupleAccess() = doTest(true, true)

    @Test
    fun testMalformedTupleIndex() = doTest(true)

    @Test
    fun testExprMethodCall() = doTest(true, true)

    @Test
    fun testExprTagApplied() = doTest(true, true)

    @Test
    fun testExprQualifiedTag() = doTest(true, true)

    @Test
    fun testExprQualifiedIdent() = doTest(true, true)

    @Test
    fun testExprQualifiedCall() = doTest(true, true)

    @Test
    fun testExprChained() = doTest(true, true)

    @Test
    fun testDotForms() = doTest(true, true)

    @Test
    fun testDotInvalidReceivers() = doTest(true)

    @Test
    fun testDotAliasBlock() = doTest(true)

    @Test
    fun testDotRecovery() = doTest(true)

    @Test
    fun testDotRecoveryMissingField() = doTest(true)

    @Test
    fun testDotRecoveryNestedField() = doTest(true)

    @Test
    fun testDotRecoveryFieldBeforeType() = doTest(true)

    @Test
    fun testDotRecoveryArgBeforeType() = doTest(true)

    @Test
    fun testDotRecoveryExtensionBeforeValue() = doTest(true)

    @Test
    fun testDotRecoveryArgBeforeAnnotation() = doTest(true)

    @Test
    fun testDotRecoveryFieldBeforeAnnotation() = doTest(true)

    @Test
    fun testDotMultilineConstructions() = doTest(true, true)

    // -- operators: precedence, unary, postfix ? (M4d; hosted by valueDecl; see Roc.bnf) --

    @Test
    fun testExprAddMul() = doTest(true, true)

    @Test
    fun testExprMulDiv() = doTest(true, true)

    @Test
    fun testExprAddSub() = doTest(true, true)

    @Test
    fun testExprComparison() = doTest(true, true)

    @Test
    fun testExprAndOr() = doTest(true, true)

    @Test
    fun testExprOrAssoc() = doTest(true, true)

    @Test
    fun testExprCoalesce() = doTest(true, true)

    @Test
    fun testExprBinQuestion() = doTest(true, true)

    @Test
    fun testExprOperatorGrouping() = doTest(true, true)

    @Test
    fun testExprUnaryMinus() = doTest(true, true)

    @Test
    fun testSignedNumbers() = doTest(true, true)

    @Test
    fun testRemovedNumberSuffix() = doTest(true)

    @Test
    fun testMalformedNumberSpelling() = doTest(true)

    @Test
    fun testEscapedMultilineDollar() = doTest(true, true)

    @Test
    fun testExprUnaryBang() = doTest(true, true)

    @Test
    fun testExprUnaryField() = doTest(true, true)

    @Test
    fun testExprQuestionSuffix() = doTest(true, true)

    @Test
    fun testExprEllipsis() = doTest(true, true)

    @Test
    fun testExprLadder() = doTest(true, true)

    // -- control flow: if / match / closure / for (M4e; hosted by valueDecl; see Roc.bnf) --

    @Test
    fun testExprIf() = doTest(true, true)

    @Test
    fun testExprIfNoElse() = doTest(true, true)

    @Test
    fun testExprMatch() = doTest(true, true)

    @Test
    fun testExprMatchCompound() = doTest(true, true)

    @Test
    fun testExprMatchBraceOperand() = doTest(true, true)

    @Test
    fun testRecoverMatchMissingBranches() = doTest(true)

    @Test
    fun testRecoverMatchSubject() = doTest(true)

    @Test
    fun testRecoverMatchNextBranch() = doTest(true)

    @Test
    fun testRecoverMatchNextDeclaration() = doTest(true)

    @Test
    fun testRecoverMatchJunkBeforeBranches() = doTest(true)

    @Test
    fun testExprMatchGroupedSubjects() = doTest(true, true)

    @Test
    fun testAssociatedExpect() = doTest(true, true)

    @Test
    fun testRecoverAssociatedExpect() = doTest(true)

    @Test
    fun testRecoverStringInterpolation() = doTest(true)

    @Test
    fun testExprMatchGuard() = doTest(true, true)

    @Test
    fun testExprMatchAlt() = doTest(true, true)

    @Test
    fun testExprLambda() = doTest(true, true)

    @Test
    fun testExprLambdaNoArgs() = doTest(true, true)

    @Test
    fun testExprFor() = doTest(true, true)

    @Test
    fun testExprIfMatch() = doTest(true, true)

    // -- blocks: { stmts } + record-vs-block disambiguation (M4e-blocks; see Roc.bnf) --

    @Test
    fun testExprBlock() = doTest(true, true)

    @Test
    fun testExprBlockMulti() = doTest(true, true)

    @Test
    fun testExprBlockAnno() = doTest(true, true)

    // A local type decl inside a block (`Fmt : fmt`), the left side of a static-dispatch call.
    // Needs `typeDecl` in blockStmt, not just statement (see Roc.bnf).
    @Test
    fun testExprBlockTypeDecl() = doTest(true, true)

    @Test
    fun testExprBlockBareIdent() = doTest(true, true)

    @Test
    fun testExprRecordAmbiguous() = doTest(true, true)

    @Test
    fun testBraceContexts() = doTest(true, true)

    @Test
    fun testBraceDeclarationDispatch() = doTest(true, true)

    @Test
    fun testBraceDeclarationBoundaries() = doTest(true)

    @Test
    fun testBraceMalformedExtensions() = doTest(true)

    @Test
    fun testBraceMalformedQuotedDecl() = doTest(true)

    @Test
    fun testBraceEqualsScan() = doTest(true)

    @Test
    fun testBraceColonScan() = doTest(true, true)

    @Test
    fun testBraceWrongSeparators() = doTest(true)

    @Test
    fun testBraceColonInterpolation() = doTest(true)

    @Test
    fun testBraceWrongCloser() = doTest(true)

    @Test
    fun testExprNestedBlock() = doTest(true, true)

    @Test
    fun testExprIfBlock() = doTest(true, true)

    // -- keyword statements + dbg expr (M4f-stmts; see Roc.bnf) --

    @Test
    fun testStmtExpect() = doTest(true, true)

    @Test
    fun testStmtCrash() = doTest(true, true)

    @Test
    fun testStmtWhile() = doTest(true, true)

    @Test
    fun testStmtBreak() = doTest(true, true)

    @Test
    fun testExprDbg() = doTest(true, true)

    @Test
    fun testStmtReturnInBlock() = doTest(true, true)

    @Test
    fun testBlockKeywordStmts() = doTest(true, true)

    // -- wiring: var / bare-expr / interpolation (M4f-wiring; see Roc.bnf) --

    @Test
    fun testStmtVar() = doTest(true, true)

    @Test
    fun testStmtVarAnno() = doTest(true, true)

    @Test
    fun testTopLevelDbg() = doTest(true, true)

    @Test
    fun testTopLevelBareExpr() = doTest(true)

    @Test
    fun testTopLevelSignedTail() = doTest(true)

    @Test
    fun testTopLevelListPattern() = doTest(true)

    @Test
    fun testTopLevelAsPattern() = doTest(true)

    @Test
    fun testTopLevelOtherInvalidStarts() = doTest(true)

    @Test
    fun testTopLevelBreakAdjacentParen() = doTest(true)

    @Test
    fun testStmtKeywordRoots() = doTest(true, true)

    @Test
    fun testStmtBlockVar() = doTest(true, true)

    @Test
    fun testStmtVarMissingValue() = doTest(true)

    @Test
    fun testExprKeywordOperands() = doTest(true, true)

    @Test
    fun testRecoverKeywordOperands() = doTest(true)

    @Test
    fun testExprRangeAndMixedMul() = doTest(true, true)

    @Test
    fun testExprOptionalAccess() = doTest(true, true)

    @Test
    fun testExprOptionalDirectCall() = doTest(true)

    @Test
    fun testExprQualifiedBoundary() = doTest(true, true)

    @Test
    fun testExprQualifiedUpperAfterLower() = doTest(true)

    @Test
    fun testExprLiteralTypeSuffixes() = doTest(true, true)

    @Test
    fun testExprSpacedLiteralTypeSuffix() = doTest(true)

    @Test
    fun testRecoverPackageBeforeDbg() = doTest(true)

    @Test
    fun testRecoverFileImportBeforeDestructure() = doTest(true)

    @Test
    fun testStringInterp() = doTest(true, true)

    @Test
    fun testStringInterpExpr() = doTest(true, true)

    // -- comments: trivia-skipped by RocParserDefinition.getCommentTokens (no grammar rule) --

    @Test
    fun testCommentOnly() = doTest(true, true)

    @Test
    fun testCommentBetweenDecls() = doTest(true, true)

    @Test
    fun testCommentInBlock() = doTest(true, true)

    // -- remaining syntax: multiline strings + arrow-call (M5; see Roc.bnf) --

    @Test
    fun testExprMultiline() = doTest(true, true)

    @Test
    fun testExprMultilineStitch() = doTest(true, true)

    @Test
    fun testExprMultilineInterp() = doTest(true, true)

    @Test
    fun testExprMultilineTriple() = doTest(true, true)

    @Test
    fun testExprArrowCall() = doTest(true, true)

    @Test
    fun testExprArrowChain() = doTest(true, true)

    @Test
    fun testExprArrowTag() = doTest(true, true)

    @Test
    fun testExprArrowParen() = doTest(true, true)

    @Test
    fun testArrowTargets() = doTest(true, true)

    @Test
    fun testPipeTargets() = doTest(true, true)

    @Test
    fun testPipeSpacedOptionalAccess() = doTest(true, true)

    @Test
    fun testPipeSpacedRecordConstruction() = doTest(true, true)

    @Test
    fun testRecoverPipeTargetSuffixes() = doTest(true)

    @Test
    fun testMatchArrowGuards() = doTest(true, true)

    @Test
    fun testRecoverArrowPipeTargets() = doTest(true)

    @Test
    fun testRecoverMatchArrowSeparator() = doTest(true)

    // -- platform header (the one previously-deferred header; see Roc.bnf) --

    @Test
    fun testPlatformHeaderSimple() = doTest(true, true)

    @Test
    fun testPlatformHeaderForClause() = doTest(true, true)

    @Test
    fun testPlatformHeaderLegacyRequires() = doTest(true, true)

    @Test
    fun testPlatformHeaderTargets() = doTest(true, true)

    // -- demo-file coverage: highlighterDemoText.roc split into chunks (M6; see Roc.bnf) --

    @Test
    fun testDemoImport() = doTest(true, true)

    @Test
    fun testDemoNumberOperators() = doTest(true, true)

    @Test
    fun testDemoBooleanOperators() = doTest(true, true)

    @Test
    fun testDemoSimpleMatch() = doTest(true, true)

    @Test
    fun testDemoListPatterns() = doTest(true, true)

    @Test
    fun testDemoTagUnionMatch() = doTest(true, true)

    @Test
    fun testDemoMultilineStr() = doTest(true, true)

    @Test
    fun testDemoEffectful() = doTest(true, true)

    @Test
    fun testDemoQuestionSuffix() = doTest(true, true)

    @Test
    fun testDemoQuestionErrMap() = doTest(true, true)

    @Test
    fun testDemoCrash() = doTest(true, true)

    @Test
    fun testDemoForLoop() = doTest(true, true)

    @Test
    fun testDemoBreak() = doTest(true, true)

    @Test
    fun testDemoWhileLoop() = doTest(true, true)

    @Test
    fun testDemoDbg() = doTest(true, true)

    @Test
    fun testDemoIf() = doTest(true, true)

    @Test
    fun testDemoTuple() = doTest(true, true)

    @Test
    fun testDemoTypeVar() = doTest(true, true)

    @Test
    fun testDemoDestructuring() = doTest(true, true)

    @Test
    fun testDemoRecordUpdate() = doTest(true, true)

    @Test
    fun testDemoNumberLiterals() = doTest(true, true)

    @Test
    fun testDemoOpaqueType() = doTest(true, true)

    @Test
    fun testDemoNominalType() = doTest(true, true)

    @Test
    fun testDemoEarlyReturn() = doTest(true, true)

    @Test
    fun testDemoStaticDispatch() = doTest(true, true)

    @Test
    fun testDemoMultiPayloadTag() = doTest(true, true)

    @Test
    fun testDemoOpenTagUnion() = doTest(true, true)

    @Test
    fun testDemoTypeAlias() = doTest(true, true)

    @Test
    fun testDemoWhere() = doTest(true, true)

    @Test
    fun testDemoMain() = doTest(true, true)

    @Test
    fun testDemoTopLevelExpect() = doTest(true, true)

    // -- error recovery: comma/bracket lists (pin + recoverWhile; see Roc.bnf) --
    // Each golden should keep the container node (LIST_EXPR / CALL_EXPR / exposes list) with
    // a contained PsiErrorElement, instead of collapsing the rest of the file into one error.

    @Test
    fun testRecoverUnclosedList() = doTest(true)

    @Test
    fun testRecoverListBadElement() = doTest(true)

    @Test
    fun testRecoverUnclosedCall() = doTest(true)

    @Test
    fun testRecoverExposesBadItem() = doTest(true)

    @Test
    fun testRecoverTuplePatternBad() = doTest(true)

    @Test
    fun testRecoverRecordPatternBad() = doTest(true)

    @Test
    fun testRecoverTypeArgBad() = doTest(true)

    @Test
    fun testRecoverRecordTypeBad() = doTest(true)

    @Test
    fun testRecoverTagUnionBad() = doTest(true)

    // lambda params: a patternNoAlts list whose closer is OP_BAR (same token as the opener).
    @Test
    fun testRecoverLambdaParamBad() = doTest(true)

    // missing closing bar — the lambdaExpr pin should keep a LAMBDA_EXPR node around the error.
    @Test
    fun testRecoverLambdaUnclosed() = doTest(true)

    // -- error recovery: header lists (packages / platform requires/provides/targets) --

    @Test
    fun testRecoverPackagesBad() = doTest(true)

    @Test
    fun testRecoverRequiresBad() = doTest(true)

    @Test
    fun testRecoverRequiresForBad() = doTest(true)

    @Test
    fun testRecoverTargetsBad() = doTest(true)

    // -- error recovery: match branches (separator-less list) --

    @Test
    fun testRecoverMatchBranchBad() = doTest(true)

    // -- error recovery: statement loops (separator-less: root / block / associated block) --

    @Test
    fun testRecoverRootStmtBad() = doTest(true)

    @Test
    fun testRecoverBlockStmtBad() = doTest(true)

    @Test
    fun testRecoverAssociatedItemBad() = doTest(true)

    // -- error recovery: committing-token pins (half-typed single constructs keep a partial
    //    node with the error nested INSIDE, not a sibling) --

    @Test
    fun testRecoverImportBad() = doTest(true)

    @Test
    fun testRecoverExpectStmtBad() = doTest(true)

    @Test
    fun testRecoverValueDeclBad() = doTest(true)

    @Test
    fun testRecoverValueAnnoBad() = doTest(true)

    @Test
    fun testRecoverTypeDeclBad() = doTest(true)

    @Test
    fun testRecoverVarDeclBad() = doTest(true)

    @Test
    fun testRecoverIfExprBad() = doTest(true)

    @Test
    fun testRecoverForExprBad() = doTest(true)

    @Test
    fun testRecoverDbgExprBad() = doTest(true)

    // -- error recovery: headers (pin=1 after the disjoint lead keyword; a half-typed header
    //    keeps a partial header node instead of having its keyword dropped at root) --

    @Test
    fun testRecoverAppHeaderBad() = doTest(true)

    @Test
    fun testRecoverModuleHeaderBad() = doTest(true)

    @Test
    fun testRecoverPlatformHeaderBad() = doTest(true)

    // -- error recovery: colon-committed entries (pin after OP_COLON; a half-typed `name :`
    //    keeps a partial field node instead of recoverWhile eating `name :` as junk) --

    @Test
    fun testRecoverRecordTypeFieldBad() = doTest(true)

    @Test
    fun testRecoverWhereMethodBad() = doTest(true)

    @Test
    fun testRecoverPackageEntryBad() = doTest(true)
}