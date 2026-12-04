///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle.checks.metrics;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.metrics.NPathComplexityCheck.MSG_KEY;

import java.io.File;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Optional;
import java.util.SortedSet;

import org.antlr.v4.runtime.CommonToken;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.Context;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

// -@cs[AbbreviationAsWordInName] Can't change check name
public class NPathComplexityCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/metrics/npathcomplexity";
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "15:1: " + getCheckMessage(MSG_KEY, 400, 200),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputNPathComplexityCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileCustom() throws Exception {
        final String[] expected = {
            "17:1: " + getCheckMessage(MSG_KEY, 6, 4),
            "32:1: " + getCheckMessage(MSG_KEY, 5, 4),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputNPathComplexityCompactSourceFileCustom.java"),
                expected);
    }

    @Test
    public void testCalculation() throws Exception {
        final String[] expected = {
            "12:5: " + getCheckMessage(MSG_KEY, 2, 0),
            "17:17: " + getCheckMessage(MSG_KEY, 2, 0),
            "29:5: " + getCheckMessage(MSG_KEY, 10, 0),
            "42:5: " + getCheckMessage(MSG_KEY, 3, 0),
            "52:5: " + getCheckMessage(MSG_KEY, 7, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityDefault.java"), expected);
    }

    @Test
    public void testCalculationConstructors() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_KEY, 3, 0),
            "26:5: " + getCheckMessage(MSG_KEY, 3, 0),
            "38:5: " + getCheckMessage(MSG_KEY, 3, 0),
            "54:13: " + getCheckMessage(MSG_KEY, 2, 0),
            "64:5: " + getCheckMessage(MSG_KEY, 48, 0),
            "75:5: " + getCheckMessage(MSG_KEY, 1, 0),
            "77:5: " + getCheckMessage(MSG_KEY, 1, 0),
            "83:17: " + getCheckMessage(MSG_KEY, 3, 0),
            "99:21: " + getCheckMessage(MSG_KEY, 3, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityDefaultConstructors.java"), expected);
    }

    @Test
    public void testCalculation2() throws Exception {
        final String[] expected = {
            "12:5: " + getCheckMessage(MSG_KEY, 5, 0),
            "18:5: " + getCheckMessage(MSG_KEY, 5, 0),
            "25:5: " + getCheckMessage(MSG_KEY, 4, 0),
            "40:5: " + getCheckMessage(MSG_KEY, 4, 0),
            "56:5: " + getCheckMessage(MSG_KEY, 6, 0),
            "72:5: " + getCheckMessage(MSG_KEY, 15, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexity.java"), expected);
    }

    @Test
    public void testCalculationConditionsAndLoops() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_KEY, 11, 0),
            "23:5: " + getCheckMessage(MSG_KEY, 8, 0),
            "37:5: " + getCheckMessage(MSG_KEY, 120, 0),
            "50:5: " + getCheckMessage(MSG_KEY, 6, 0),
            "61:5: " + getCheckMessage(MSG_KEY, 21, 0),
            "75:5: " + getCheckMessage(MSG_KEY, 35, 0),
            "84:5: " + getCheckMessage(MSG_KEY, 25, 0),
            "100:5: " + getCheckMessage(MSG_KEY, 2, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityConditionsAndLoops.java"), expected);
    }

    @Test
    public void testCalculation3() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_KEY, 64, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityDefault3.java"), expected);
    }

    @Test
    public void testIntegerOverflow() throws Exception {

        final long largerThanMaxInt = 3_486_784_401L;

        final String[] expected = {
            "21:5: " + getCheckMessage(MSG_KEY, largerThanMaxInt, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityOverflow.java"), expected);
    }

    /**
     * Verifies that the check resets its state in {@code beginTree}. A verify method is not used,
     * as an input file cannot show state left over from a previous tree, so the fields are checked
     * through reflection.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void testStatefulFieldsClearedOnBeginTree1() {
        final DetailAstImpl ast = new DetailAstImpl();
        ast.setType(TokenTypes.LITERAL_ELSE);

        final NPathComplexityCheck check = new NPathComplexityCheck();
        assertWithMessage("Stateful field is not cleared after beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, ast, "rangeValues",
                        rangeValues -> ((Collection<Context>) rangeValues).isEmpty()))
                .isTrue();
        assertWithMessage("Stateful field is not cleared after beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, ast, "expressionValues",
                        expressionValues -> ((Collection<Context>) expressionValues).isEmpty()))
                .isTrue();
        assertWithMessage("Stateful field is not cleared after beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, ast, "branchVisited",
                        branchVisited -> !(boolean) branchVisited))
                .isTrue();
        assertWithMessage("Stateful field is not cleared after beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, ast,
                        "currentRangeValue",
                        currentRangeValue -> currentRangeValue.equals(BigInteger.ZERO)))
                .isTrue();
    }

    /**
     * Verifies that the check resets its state in {@code beginTree}. A verify method is not used,
     * as an input file cannot show state left over from a previous tree, so the fields are checked
     * through reflection.
     */
    @SuppressWarnings("unchecked")
    @Test
    public void testStatefulFieldsClearedOnBeginTree2() {
        final DetailAstImpl ast = new DetailAstImpl();
        ast.setType(TokenTypes.LITERAL_RETURN);
        ast.setLineNo(5);
        final DetailAstImpl child = new DetailAstImpl();
        child.setType(TokenTypes.SEMI);
        ast.addChild(child);

        final NPathComplexityCheck check = new NPathComplexityCheck();
        assertWithMessage("Stateful field is not cleared after beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, ast, "afterValues",
                        isAfterValues -> ((Collection<Context>) isAfterValues).isEmpty()))
                .isTrue();
    }

    /**
     * Verifies that the check resets its state in {@code beginTree}. A verify method is not used,
     * as an input file cannot show state left over from a previous tree, so the fields are checked
     * through reflection.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testStatefulFieldsClearedOnBeginTree3() throws Exception {
        final NPathComplexityCheck check = new NPathComplexityCheck();
        final Optional<DetailAST> question = TestUtil.findTokenInAstByPredicate(
            JavaParser.parseFile(new File(getPath("InputNPathComplexity.java")),
                JavaParser.Options.WITHOUT_COMMENTS),
            ast -> ast.getType() == TokenTypes.QUESTION);

        assertWithMessage("Ast should contain QUESTION")
                .that(question.isPresent())
                .isTrue();

        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, question.orElseThrow(),
                        "processingTokenEnd", processingTokenEnd -> {
                            return TestUtil.<Integer>getInternalState(processingTokenEnd,
                                    "endLineNo", Integer.class) == 0
                                    && TestUtil.<Integer>getInternalState(processingTokenEnd,
                                            "endColumnNo", Integer.class) == 0;
                        }))
                .isTrue();
    }

    @Test
    public void testDefaultConfiguration() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityDefault2.java"), expected);
    }

    @Test
    public void testDefaultConfigurationConstructors() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityDefault2Constructors.java"), expected);
    }

    @Test
    public void testNpathComplexityRecords() throws Exception {
        final int max = 1;

        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_KEY, 3, max),
            "26:9: " + getCheckMessage(MSG_KEY, 2, max),
            "31:21: " + getCheckMessage(MSG_KEY, 2, max),
            "46:9: " + getCheckMessage(MSG_KEY, 3, max),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityRecords.java"), expected);
    }

    @Test
    public void testNpathComplexitySwitchExpression() throws Exception {

        final int max = 1;

        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_KEY, 5, max),
            "31:5: " + getCheckMessage(MSG_KEY, 5, max),
            "47:5: " + getCheckMessage(MSG_KEY, 6, max),
            "64:5: " + getCheckMessage(MSG_KEY, 6, max),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityCheckSwitchExpression.java"),
            expected);
    }

    @Test
    public void testBranchVisited() throws Exception {

        final String[] expected = {
            "13:3: " + getCheckMessage(MSG_KEY, 37, 20),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityCheckBranchVisited.java"),
            expected);
    }

    @Test
    public void testCount() throws Exception {

        final String[] expected = {
            "11:5: " + getCheckMessage(MSG_KEY, 30, 20),
            "22:5: " + getCheckMessage(MSG_KEY, 72, 20),
            "67:5: " + getCheckMessage(MSG_KEY, 23, 20),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityCheckCount.java"),
            expected);
    }

    @Test
    public void testPatternMatchingForSwitch() throws Exception {

        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "23:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "32:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "41:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "50:5: " + getCheckMessage(MSG_KEY, 5, 1),
            "59:5: " + getCheckMessage(MSG_KEY, 5, 1),
            "68:5: " + getCheckMessage(MSG_KEY, 4, 1),
            "76:5: " + getCheckMessage(MSG_KEY, 4, 1),
            "86:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "95:5: " + getCheckMessage(MSG_KEY, 3, 1),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("InputNPathComplexityPatternMatchingForSwitch.java"),
            expected);

    }

    @Test
    public void testWhenExpression() throws Exception {

        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "20:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "28:5: " + getCheckMessage(MSG_KEY, 3, 1),
            "36:5: " + getCheckMessage(MSG_KEY, 4, 1),
            "44:5: " + getCheckMessage(MSG_KEY, 4, 1),
            "52:5: " + getCheckMessage(MSG_KEY, 5, 1),
            "60:5: " + getCheckMessage(MSG_KEY, 7, 1),
            "69:5: " + getCheckMessage(MSG_KEY, 5, 1),
            "77:5: " + getCheckMessage(MSG_KEY, 5, 1),
            "85:5: " + getCheckMessage(MSG_KEY, 6, 1),
        };

        verifyWithInlineConfigParser(
                getPath("InputNPathComplexityWhenExpression.java"),
            expected);

    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final NPathComplexityCheck npathComplexityCheckObj = new NPathComplexityCheck();
        final int[] actual = npathComplexityCheckObj.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.CTOR_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.STATIC_INIT,
            TokenTypes.INSTANCE_INIT,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_IF,
            TokenTypes.LITERAL_ELSE,
            TokenTypes.LITERAL_SWITCH,
            TokenTypes.CASE_GROUP,
            TokenTypes.LITERAL_TRY,
            TokenTypes.LITERAL_CATCH,
            TokenTypes.QUESTION,
            TokenTypes.LITERAL_RETURN,
            TokenTypes.LITERAL_DEFAULT,
            TokenTypes.COMPACT_CTOR_DEF,
            TokenTypes.SWITCH_RULE,
            TokenTypes.LITERAL_WHEN,
        };
        assertWithMessage("Acceptable tokens should not be null")
            .that(actual)
            .isNotNull();
        assertWithMessage("Invalid acceptable tokens")
            .that(actual)
            .isEqualTo(expected);
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final NPathComplexityCheck npathComplexityCheckObj = new NPathComplexityCheck();
        final int[] actual = npathComplexityCheckObj.getRequiredTokens();
        final int[] expected = {
            TokenTypes.CTOR_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.STATIC_INIT,
            TokenTypes.INSTANCE_INIT,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_IF,
            TokenTypes.LITERAL_ELSE,
            TokenTypes.LITERAL_SWITCH,
            TokenTypes.CASE_GROUP,
            TokenTypes.LITERAL_TRY,
            TokenTypes.LITERAL_CATCH,
            TokenTypes.QUESTION,
            TokenTypes.LITERAL_RETURN,
            TokenTypes.LITERAL_DEFAULT,
            TokenTypes.COMPACT_CTOR_DEF,
            TokenTypes.SWITCH_RULE,
            TokenTypes.LITERAL_WHEN,
        };
        assertWithMessage("Required tokens should not be null")
            .that(actual)
            .isNotNull();
        assertWithMessage("Invalid required tokens")
            .that(actual)
            .isEqualTo(expected);
    }

    /**
     * Verifies that visiting and leaving an unrelated token logs nothing. A verify method is not
     * used, as the token is passed to the check directly.
     */
    @Test
    public void testDefaultHooks() {
        final NPathComplexityCheck npathComplexityCheckObj = new NPathComplexityCheck();
        final DetailAstImpl ast = new DetailAstImpl();
        ast.initialize(new CommonToken(TokenTypes.INTERFACE_DEF, "interface"));

        npathComplexityCheckObj.visitToken(ast);
        final SortedSet<Violation> violations1 = npathComplexityCheckObj.getViolations();

        assertWithMessage("No exception violations expected")
            .that(violations1)
            .isEmpty();

        npathComplexityCheckObj.leaveToken(ast);
        final SortedSet<Violation> violations2 = npathComplexityCheckObj.getViolations();

        assertWithMessage("No exception violations expected")
            .that(violations2)
            .isEmpty();
    }

    /**
     * This must be a reflection test as it is too difficult to hit normally and
     * the responsible code can't be removed without failing tests.
     * TokenEnd is only used for processingTokenEnd and it is only set during visitConditional
     * and visitUnitaryOperator. For it to be the same line/column, it must be the exact same
     * token or a token who has the same line/column as it's child and we visit. We never
     * visit the same token twice and we are only visiting on very specific tokens.
     * The line can't be removed or reworked as other tests fail, and regression shows us no
     * use cases to create a UT for.
     *
     * @throws Exception if there is an error.
     */
    @Test
    public void testTokenEndIsAfterSameLineColumn() throws Exception {
        final NPathComplexityCheck check = new NPathComplexityCheck();
        final Object tokenEnd = TestUtil.getInternalState(check,
                "processingTokenEnd", Object.class);
        final DetailAstImpl token = new DetailAstImpl();
        token.setLineNo(0);
        token.setColumnNo(0);

        assertWithMessage("isAfter must be true for same line/column")
                .that(TestUtil.invokeMethod(tokenEnd, "isAfter", Boolean.class, token))
                .isTrue();
    }

    /**
     * Verifies the expression range handling on a hand-built tree. A verify method is not used, as
     * the token order in this tree cannot come from a parsed file.
     */
    @Test
    public void testVisitTokenBeforeExpressionRange() {
        // Create first ast
        final DetailAstImpl astIf = mockAST(TokenTypes.LITERAL_IF, "if", 2, 2);
        final DetailAstImpl astIfLeftParen = mockAST(TokenTypes.LPAREN, "(", 3, 3);
        astIf.addChild(astIfLeftParen);
        final DetailAstImpl astIfTrue =
                mockAST(TokenTypes.LITERAL_TRUE, "true", 3, 3);
        astIf.addChild(astIfTrue);
        final DetailAstImpl astIfRightParen = mockAST(TokenTypes.RPAREN, ")", 4, 4);
        astIf.addChild(astIfRightParen);
        // Create ternary ast
        final DetailAstImpl astTernary = mockAST(TokenTypes.QUESTION, "?", 1, 1);
        final DetailAstImpl astTernaryTrue =
                mockAST(TokenTypes.LITERAL_TRUE, "true", 1, 2);
        astTernary.addChild(astTernaryTrue);

        final NPathComplexityCheck npathComplexityCheckObj = new NPathComplexityCheck();
        npathComplexityCheckObj.beginTree(null);

        // visiting first ast, set expressionSpatialRange to [2,2 - 4,4]
        npathComplexityCheckObj.visitToken(astIf);
        final SortedSet<Violation> violations1 = npathComplexityCheckObj.getViolations();

        assertWithMessage("No exception violations expected")
            .that(violations1)
            .isEmpty();

        // visiting ternary, it lies before expressionSpatialRange
        npathComplexityCheckObj.visitToken(astTernary);
        final SortedSet<Violation> violations2 = npathComplexityCheckObj.getViolations();

        assertWithMessage("No exception violations expected")
            .that(violations2)
            .isEmpty();
    }

    /**
     * Creates MOCK lexical token and returns AST node for this token.
     *
     * @param tokenType type of token
     * @param tokenText text of token
     * @param tokenRow token position in a file (row)
     * @param tokenColumn token position in a file (column)
     * @return AST node for the token
     */
    private static DetailAstImpl mockAST(final int tokenType, final String tokenText,
            final int tokenRow, final int tokenColumn) {
        final CommonToken tokenImportSemi = new CommonToken(tokenType, tokenText);
        tokenImportSemi.setLine(tokenRow);
        tokenImportSemi.setCharPositionInLine(tokenColumn);
        final DetailAstImpl astSemi = new DetailAstImpl();
        astSemi.initialize(tokenImportSemi);
        return astSemi;
    }

}
