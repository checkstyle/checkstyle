///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2027 the original author or authors.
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

package com.puppycrawl.tools.checkstyle.checks.coding;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck.MSG_KEY;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.findTokenInAstByPredicate;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getInternalState;

import java.io.File;
import java.util.Deque;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class FinalLocalVariableCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/finallocalvariable";
    }

    /**
     * Simulates a traversal stopped before leaveToken so the next tree must discard all state.
     * Reflection observes private containers because completed audits balance their scopes.
     *
     * @throws Exception if parsing fails
     */
    @Test
    public void testClearState() throws Exception {
        final FinalLocalVariableCheck check = new FinalLocalVariableCheck();
        final DetailAST root = JavaParser.parseFile(
                new File(getPath("InputFinalLocalVariableThrow.java")),
                JavaParser.Options.WITHOUT_COMMENTS);
        final DetailAST method = findTokenInAstByPredicate(root,
                ast -> ast.getType() == TokenTypes.METHOD_DEF).orElseThrow();
        final DetailAST body = method.findFirstToken(TokenTypes.SLIST);
        final DetailAST throwingBlock = body.findFirstToken(TokenTypes.LITERAL_IF)
                .findFirstToken(TokenTypes.SLIST);

        check.beginTree(root);
        check.visitToken(method);
        check.visitToken(body);
        check.visitToken(body.findFirstToken(TokenTypes.VARIABLE_DEF));
        check.visitToken(throwingBlock);

        final Deque<?> scopes = getInternalState(check, "scopeStack", Deque.class);
        assertWithMessage("Scope stack must be populated before reset")
                .that(scopes).isNotEmpty();

        check.beginTree(root);

        assertWithMessage("Scope stack must be cleared on beginTree")
                .that(scopes).isEmpty();
    }

    @Test
    public void testInputFinalLocalVariableOne() throws Exception {

        final String[] expected = {
            "17:13: " + getCheckMessage(MSG_KEY, "i"),
            "17:16: " + getCheckMessage(MSG_KEY, "j"),
            "22:18: " + getCheckMessage(MSG_KEY, "runnable"),
            "32:13: " + getCheckMessage(MSG_KEY, "i"),
            "36:13: " + getCheckMessage(MSG_KEY, "z"),
            "38:16: " + getCheckMessage(MSG_KEY, "obj"),
            "42:16: " + getCheckMessage(MSG_KEY, "x"),
            "48:18: " + getCheckMessage(MSG_KEY, "runnable"),
            "52:21: " + getCheckMessage(MSG_KEY, "q"),
            "68:13: " + getCheckMessage(MSG_KEY, "i"),
            "72:13: " + getCheckMessage(MSG_KEY, "z"),
            "74:16: " + getCheckMessage(MSG_KEY, "obj"),
            "78:16: " + getCheckMessage(MSG_KEY, "x"),
            "86:21: " + getCheckMessage(MSG_KEY, "w"),
            "88:26: " + getCheckMessage(MSG_KEY, "runnable"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableOne.java"), expected);
    }

    @Test
    public void testInputFinalLocalVariableTwo() throws Exception {
        final String[] expected = {
            "24:17: " + getCheckMessage(MSG_KEY, "weird"),
            "25:17: " + getCheckMessage(MSG_KEY, "j"),
            "26:17: " + getCheckMessage(MSG_KEY, "k"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTwo.java"), expected);
    }

    @Test
    public void testInputFinalLocalVariableThree() throws Exception {
        final String[] expected = {
            "14:17: " + getCheckMessage(MSG_KEY, "x"),
            "20:21: " + getCheckMessage(MSG_KEY, "x"),
            "41:21: " + getCheckMessage(MSG_KEY, "n"),
            "47:17: " + getCheckMessage(MSG_KEY, "q"),
            "48:17: " + getCheckMessage(MSG_KEY, "w"),
            "57:25: " + getCheckMessage(MSG_KEY, "w"),
            "58:25: " + getCheckMessage(MSG_KEY, "e"),
            "79:21: " + getCheckMessage(MSG_KEY, "n"),
            "92:21: " + getCheckMessage(MSG_KEY, "t"),
            "102:25: " + getCheckMessage(MSG_KEY, "foo"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableThree.java"), expected);
    }

    @Test
    public void testInputFinalLocalVariableFour() throws Exception {
        final String[] expected = {
            "16:17: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "28:17: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "72:17: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "85:17: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "89:25: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFour.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFive() throws Exception {
        final String[] expected = {
            "15:17: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "26:17: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "58:17: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "62:25: " + getCheckMessage(MSG_KEY, "shouldBeFinal"),
            "83:41: " + getCheckMessage(MSG_KEY, "table"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFive.java"), expected);
    }

    @Test
    public void testRecordsInput() throws Exception {
        final String[] expected = {
            "20:17: " + getCheckMessage(MSG_KEY, "b"),
            "25:13: " + getCheckMessage(MSG_KEY, "c"),
            "29:13: " + getCheckMessage(MSG_KEY, "e"),
            "37:17: " + getCheckMessage(MSG_KEY, "f"),
            "39:17: " + getCheckMessage(MSG_KEY, "g"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableCheckRecords.java"), expected);
    }

    @Test
    public void testInputFinalLocalVariable2One() throws Exception {

        final String[] expected = {
            "53:28: " + getCheckMessage(MSG_KEY, "aArg"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariable2One.java"), expected);
    }

    @Test
    public void testInputFinalLocalVariable2Two() throws Exception {

        final String[] excepted = {
            "78:36: " + getCheckMessage(MSG_KEY, "_o"),
            "83:37: " + getCheckMessage(MSG_KEY, "_o1"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariable2Two.java"), excepted);
    }

    @Test
    public void testInputFinalLocalVariable2Three() throws Exception {

        final String[] excepted = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariable2Three.java"), excepted);
    }

    @Test
    public void testInputFinalLocalVariable2Four() throws Exception {

        final String[] excepted = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariable2Four.java"), excepted);
    }

    @Test
    public void testInputFinalLocalVariable2Five() throws Exception {

        final String[] excepted = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariable2Five.java"), excepted);
    }

    @Test
    public void testNativeMethods() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableNativeMethods.java"), expected);
    }

    @Test
    public void testFalsePositive() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositive.java"), expected);
    }

    @Test
    public void testEnhancedForLoopVariableTrue() throws Exception {
        final String[] expected = {
            "16:20: " + getCheckMessage(MSG_KEY, "a"),
            "23:13: " + getCheckMessage(MSG_KEY, "x"),
            "29:66: " + getCheckMessage(MSG_KEY, "snippets"),
            "31:32: " + getCheckMessage(MSG_KEY, "filteredSnippets"),
            "33:21: " + getCheckMessage(MSG_KEY, "snippet"),
            "48:20: " + getCheckMessage(MSG_KEY, "a"),
            "51:16: " + getCheckMessage(MSG_KEY, "a"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableEnhancedForLoopVariable.java"),
            expected);
    }

    @Test
    public void testEnhancedForLoopVariableFalse() throws Exception {
        final String[] expected = {
            "23:13: " + getCheckMessage(MSG_KEY, "x"),
            "29:66: " + getCheckMessage(MSG_KEY, "snippets"),
            "31:32: " + getCheckMessage(MSG_KEY, "filteredSnippets"),
            "50:16: " + getCheckMessage(MSG_KEY, "a"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableEnhancedForLoopVariable2.java"),
            expected);
    }

    @Test
    public void testLambda() throws Exception {
        final String[] expected = {
            "43:16: " + getCheckMessage(MSG_KEY, "result"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableNameLambda.java"),
            expected);
    }

    @Test
    public void testVariableNameShadowing() throws Exception {

        final String[] expected = {
            "12:28: " + getCheckMessage(MSG_KEY, "text"),
            "25:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableNameShadowing.java"), expected);
    }

    @Test
    public void testImproperToken() {
        final FinalLocalVariableCheck check = new FinalLocalVariableCheck();

        final DetailAstImpl lambdaAst = new DetailAstImpl();
        lambdaAst.setType(TokenTypes.LAMBDA);

        final IllegalStateException exc = getExpectedThrowable(IllegalStateException.class,
                () -> check.visitToken(lambdaAst));
        assertWithMessage("Invalid error message")
                .that(exc.getMessage())
                .isEqualTo("Incorrect token type: " + TokenTypes.LAMBDA);
    }

    @Test
    public void testVariableWhichIsAssignedMultipleTimes() throws Exception {

        final String[] expected = {
            "52:13: " + getCheckMessage(MSG_KEY, "i"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableAssignedMultipleTimes.java"), expected);
    }

    @Test
    public void testVariableWhichIsAssignedMultipleTimes2() throws Exception {

        final String[] expected = {
            "26:16: " + getCheckMessage(MSG_KEY, "path"),
            "31:20: " + getCheckMessage(MSG_KEY, "relativePath"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableAssignedMultipleTimes2.java"), expected);
    }

    @Test
    public void testVariableWhichIsAssignedMultipleTimes3() throws Exception {

        final String[] expected = {
            "26:17: " + getCheckMessage(MSG_KEY, "kind"),
            "31:24: " + getCheckMessage(MSG_KEY, "m"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableAssignedMultipleTimes3.java"), expected);
    }

    @Test
    public void testVariableWhichIsAssignedMultipleTimes4() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableAssignedMultipleTimes4.java"), expected);
    }

    @Test
    public void testVariableWhichIsAssignedMultipleTimes5() throws Exception {

        final String[] expected = {
            "35:17: " + getCheckMessage(MSG_KEY, "increment"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableAssignedMultipleTimes5.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryBranches() throws Exception {

        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "15:13: " + getCheckMessage(MSG_KEY, "r"),
            "20:13: " + getCheckMessage(MSG_KEY, "x"),
            "21:13: " + getCheckMessage(MSG_KEY, "r"),
            "26:13: " + getCheckMessage(MSG_KEY, "x"),
            "27:13: " + getCheckMessage(MSG_KEY, "r"),
            "32:13: " + getCheckMessage(MSG_KEY, "x"),
            "33:13: " + getCheckMessage(MSG_KEY, "r"),
            "39:13: " + getCheckMessage(MSG_KEY, "x"),
            "40:13: " + getCheckMessage(MSG_KEY, "r"),
            "48:17: " + getCheckMessage(MSG_KEY, "r"),
            "56:13: " + getCheckMessage(MSG_KEY, "r"),
            "62:13: " + getCheckMessage(MSG_KEY, "r"),
            "68:13: " + getCheckMessage(MSG_KEY, "r"),
            "73:13: " + getCheckMessage(MSG_KEY, "x"),
            "77:17: " + getCheckMessage(MSG_KEY, "r"),
            "84:13: " + getCheckMessage(MSG_KEY, "x"),
            "95:13: " + getCheckMessage(MSG_KEY, "r"),
            "101:13: " + getCheckMessage(MSG_KEY, "r"),
            "107:13: " + getCheckMessage(MSG_KEY, "y"),
            "109:13: " + getCheckMessage(MSG_KEY, "r"),
            "114:13: " + getCheckMessage(MSG_KEY, "x"),
            "115:13: " + getCheckMessage(MSG_KEY, "y"),
            "116:13: " + getCheckMessage(MSG_KEY, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernary.java"), expected);
    }

    @Test
    public void testVariableAssignedInNestedTernaryBranches() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "16:17: " + getCheckMessage(MSG_KEY, "r"),
            "28:13: " + getCheckMessage(MSG_KEY, "r"),
            "34:13: " + getCheckMessage(MSG_KEY, "x"),
            "35:13: " + getCheckMessage(MSG_KEY, "r"),
            "42:13: " + getCheckMessage(MSG_KEY, "r"),
            "48:13: " + getCheckMessage(MSG_KEY, "x"),
            "51:21: " + getCheckMessage(MSG_KEY, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryNested.java"), expected);
    }

    @Test
    public void testVariableAssignedTwiceInTernaryBranch() throws Exception {
        final String[] expected = {
            "15:13: " + getCheckMessage(MSG_KEY, "r"),
            "22:13: " + getCheckMessage(MSG_KEY, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryAssignedTwice.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryParenthesizedCondition() throws Exception {
        final String[] expected = {
            "15:17: " + getCheckMessage(MSG_KEY, "r"),
            "23:17: " + getCheckMessage(MSG_KEY, "r"),
            "32:17: " + getCheckMessage(MSG_KEY, "x"),
            "33:17: " + getCheckMessage(MSG_KEY, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryParenthesizedCondition.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases() throws Exception {
        final String[] expected = {
            "17:13: " + getCheckMessage(MSG_KEY, "r"),
            "28:13: " + getCheckMessage(MSG_KEY, "r"),
            "53:21: " + getCheckMessage(MSG_KEY, "f"),
            "57:13: " + getCheckMessage(MSG_KEY, "x"),
            "58:13: " + getCheckMessage(MSG_KEY, "r"),
            "64:13: " + getCheckMessage(MSG_KEY, "x"),
            "65:13: " + getCheckMessage(MSG_KEY, "r"),
            "71:13: " + getCheckMessage(MSG_KEY, "x"),
            "72:13: " + getCheckMessage(MSG_KEY, "y"),
            "73:13: " + getCheckMessage(MSG_KEY, "r"),
            "78:13: " + getCheckMessage(MSG_KEY, "x"),
            "79:13: " + getCheckMessage(MSG_KEY, "r"),
            "86:13: " + getCheckMessage(MSG_KEY, "r"),
            "104:17: " + getCheckMessage(MSG_KEY, "x"),
            "105:17: " + getCheckMessage(MSG_KEY, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases2() throws Exception {
        final String[] expected = {
            "16:13: " + getCheckMessage(MSG_KEY, "r"),
            "22:13: " + getCheckMessage(MSG_KEY, "r"),
            "28:13: " + getCheckMessage(MSG_KEY, "r"),
            "33:13: " + getCheckMessage(MSG_KEY, "x"),
            "42:13: " + getCheckMessage(MSG_KEY, "r"),
            "48:13: " + getCheckMessage(MSG_KEY, "x"),
            "58:13: " + getCheckMessage(MSG_KEY, "x"),
            "62:21: " + getCheckMessage(MSG_KEY, "r"),
            "70:13: " + getCheckMessage(MSG_KEY, "x"),
            "73:21: " + getCheckMessage(MSG_KEY, "r"),
            "82:13: " + getCheckMessage(MSG_KEY, "x"),
            "84:17: " + getCheckMessage(MSG_KEY, "r"),
            "87:17: " + getCheckMessage(MSG_KEY, "r"),
            "94:13: " + getCheckMessage(MSG_KEY, "x"),
            "95:13: " + getCheckMessage(MSG_KEY, "r"),
            "101:18: " + getCheckMessage(MSG_KEY, "f"),
            "102:17: " + getCheckMessage(MSG_KEY, "x"),
            "103:17: " + getCheckMessage(MSG_KEY, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases2.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases3() throws Exception {
        final String[] expected = {
            "15:17: " + getCheckMessage(MSG_KEY, "r"),
            "18:18: " + getCheckMessage(MSG_KEY, "y"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases3.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases4() throws Exception {
        final String[] expected = {
            "44:13: " + getCheckMessage(MSG_KEY, "x"),
            "47:21: " + getCheckMessage(MSG_KEY, "r"),
            "58:13: " + getCheckMessage(MSG_KEY, "x"),
            "83:13: " + getCheckMessage(MSG_KEY, "x"),
            "89:15: " + getCheckMessage(MSG_KEY, "arr"),
            "90:13: " + getCheckMessage(MSG_KEY, "x"),
            "91:13: " + getCheckMessage(MSG_KEY, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases4.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases5() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "29:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases5.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases6() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "26:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases6.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases7() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "27:13: " + getCheckMessage(MSG_KEY, "x"),
            "41:13: " + getCheckMessage(MSG_KEY, "x"),
            "51:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases7.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases8() throws Exception {
        final String[] expected = {
            "31:13: " + getCheckMessage(MSG_KEY, "x"),
            "60:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases8.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases9() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases9.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases10() throws Exception {
        final String[] expected = {
            "26:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases10.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases11() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "15:13: " + getCheckMessage(MSG_KEY, "r"),
            "29:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases11.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases12() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "28:17: " + getCheckMessage(MSG_KEY, "r"),
            "45:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases12.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases13() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "23:13: " + getCheckMessage(MSG_KEY, "x"),
            "33:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases13.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases14() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "25:13: " + getCheckMessage(MSG_KEY, "x"),
            "40:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases14.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases15() throws Exception {
        final String[] expected = {
            "54:13: " + getCheckMessage(MSG_KEY, "x"),
            "71:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases15.java"), expected);
    }

    @Test
    public void testVariableAssignedInTernaryEdgeCases16() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY, "x"),
            "37:13: " + getCheckMessage(MSG_KEY, "x"),
            "59:13: " + getCheckMessage(MSG_KEY, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableTernaryEdgeCases16.java"), expected);
    }

    @Test
    public void testVariableIsAssignedInsideAndOutsideSwitchBlock() throws Exception {
        final String[] expected = {
            "39:13: " + getCheckMessage(MSG_KEY, "b"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableAssignedInsideAndOutsideSwitch.java"),
            expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives2.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives3.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives4() throws Exception {
        final String[] expected = {
            "54:16: " + getCheckMessage(MSG_KEY, "c2"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives4.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives5() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives5.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives6() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives6.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives7() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives7.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives8() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives8.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives9() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives9.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives10() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives10.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives11() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives11.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives12() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives12.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives13() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives13.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives14() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives14.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives15() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives15.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives16() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives16.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives17() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives17.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives18() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives18.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives19() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives19.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives20() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives20.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives21() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives21.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives22() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives22.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives23() throws Exception {
        final String[] expected = {
            "77:16: " + getCheckMessage(MSG_KEY, "b"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives23.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives24() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives24.java"), expected);
    }

    @Test
    public void testFinalLocalVariableFalsePositives25() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableFalsePositives25.java"), expected);
    }

    @Test
    public void testMultipleAndNestedConditions() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableMultipleAndNestedConditions.java"),
            expected);
    }

    @Test
    public void testMultiTypeCatchAdjacentCatches() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableMultiCatchAdjacentCatches.java"),
                expected);
    }

    @Test
    public void testMultiTypeCatchNested() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableMultiCatchNested.java"),
                expected);
    }

    @Test
    public void testLeavingSlistToken() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableLeavingSlistToken.java"), expected);
    }

    @Test
    public void testThrowScopes() throws Exception {
        final String[] expected = {
            "19:13: " + getCheckMessage(MSG_KEY, "value"),
            "35:13: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(getPath("InputFinalLocalVariableThrowScopes.java"), expected);
    }

    @Test
    public void testThrow() throws Exception {
        final String[] expected = {
            "13:13: " + getCheckMessage(MSG_KEY, "value"),
            "31:13: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(getPath("InputFinalLocalVariableThrow.java"), expected);
    }

    @Test
    public void testThrowBranches() throws Exception {
        final String[] expected = {
            "40:13: " + getCheckMessage(MSG_KEY, "value"),
            "75:13: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableThrowBranches.java"), expected);
    }

    @Test
    public void testReturn() throws Exception {
        final String[] expected = {
            "13:13: " + getCheckMessage(MSG_KEY, "value"),
            "22:13: " + getCheckMessage(MSG_KEY, "value"),
            "33:13: " + getCheckMessage(MSG_KEY, "value"),
            "48:13: " + getCheckMessage(MSG_KEY, "value"),
            "56:13: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(getPath("InputFinalLocalVariableReturn.java"), expected);
    }

    @Test
    public void testReturnBranches() throws Exception {
        final String[] expected = {
            "13:13: " + getCheckMessage(MSG_KEY, "value"),
            "88:16: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableReturnBranches.java"), expected);
    }

    @Test
    public void testReturnInLoop() throws Exception {
        final String[] expected = {
            "13:13: " + getCheckMessage(MSG_KEY, "value"),
            "21:13: " + getCheckMessage(MSG_KEY, "value"),
            "50:13: " + getCheckMessage(MSG_KEY, "value"),
            "68:13: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableReturnInLoop.java"), expected);
        final String[] expected2 = {
            "23:13: " + getCheckMessage(MSG_KEY, "value"),
            "76:17: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableReturnInLoop2.java"), expected2);
    }

    @Test
    public void testReturnInLabeledLoop() throws Exception {
        final String[] expected = {
            "49:13: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableReturnInLabeledLoop.java"), expected);
    }

    @Test
    public void testReturnInLoop3() throws Exception {
        final String[] expected = {
            "13:13: " + getCheckMessage(MSG_KEY, "value"),
            "21:13: " + getCheckMessage(MSG_KEY, "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableReturnInLoop3.java"), expected);
    }

    @Test
    public void testBreakOrReturn() throws Exception {
        final String[] expected = {
            "15:19: " + getCheckMessage(MSG_KEY, "e"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableBreak.java"), expected);
    }

    @Test
    public void testBreakInLoop() throws Exception {
        final String[] expected = {
            "17:13: " + getCheckMessage(MSG_KEY, "a"),
            "28:16: " + getCheckMessage(MSG_KEY, "first"),
            "38:16: " + getCheckMessage(MSG_KEY, "first"),
            "46:13: " + getCheckMessage(MSG_KEY, "a"),
            "56:16: " + getCheckMessage(MSG_KEY, "first"),
            "68:20: " + getCheckMessage(MSG_KEY, "first"),
            "79:16: " + getCheckMessage(MSG_KEY, "first"),
            "91:16: " + getCheckMessage(MSG_KEY, "element"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableBreakInLoop.java"), expected);
    }

    @Test
    public void testBreakInLoopNotFinal() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableBreakInLoopNotFinal.java"), expected);
    }

    @Test
    public void testAnonymousClass() throws Exception {
        final String[] expected = {
            "14:16: " + getCheckMessage(MSG_KEY, "testSupport"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableAnonymousClass.java"), expected);
    }

    @Test
    public void testReceiverParameter() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableReceiverParameter.java"), expected);
    }

    @Test
    public void testFinalLocalVariableSwitchExpressionsA() throws Exception {
        final String[] expected = {
            "15:19: " + getCheckMessage(MSG_KEY, "e"),
            "53:19: " + getCheckMessage(MSG_KEY, "e"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputFinalLocalVariableCheckSwitchExpressionsA.java"),
            expected);
    }

    @Test
    public void testFinalLocalVariableSwitchExpressionsB() throws Exception {
        final String[] expected = {
            "16:19: " + getCheckMessage(MSG_KEY, "e"),
            "50:19: " + getCheckMessage(MSG_KEY, "e"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputFinalLocalVariableCheckSwitchExpressionsB.java"),
            expected);
    }

    @Test
    public void testFinalLocalVariableSwitchExpressionsC() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getNonCompilablePath("InputFinalLocalVariableCheckSwitchExpressionsC.java"),
            expected);
    }

    @Test
    public void testFinalLocalVariableSwitchAssignment() throws Exception {
        final String[] expected = {
            "21:13: " + getCheckMessage(MSG_KEY, "a"),
            "44:13: " + getCheckMessage(MSG_KEY, "b"),
            "46:21: " + getCheckMessage(MSG_KEY, "x"),
            "72:16: " + getCheckMessage(MSG_KEY, "res"),
            "92:16: " + getCheckMessage(MSG_KEY, "res"),
        };
        verifyWithInlineConfigParser(
                getPath("InputFinalLocalVariableCheckSwitchAssignment.java"),
            expected);
    }

    @Test
    public void testFinalLocalVariableSwitchStatement() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
            getPath("InputFinalLocalVariableSwitchStatement.java"),
            expected);
    }

    @Test
    public void testConstructor() throws Exception {
        final String[] expected = {
            "14:44: " + getCheckMessage(MSG_KEY, "a"),
            "18:44: " + getCheckMessage(MSG_KEY, "a"),
            "19:43: " + getCheckMessage(MSG_KEY, "b"),
            "22:47: " + getCheckMessage(MSG_KEY, "str"),
            "35:21: " + getCheckMessage(MSG_KEY, "str"),
        };
        verifyWithInlineConfigParser(
            getPath("InputFinalLocalVariableConstructor.java"),
            expected);
    }

    @Test
    public void test() throws Exception {
        final String[] expected = {
            "22:17: " + getCheckMessage(MSG_KEY, "start"),
            "24:17: " + getCheckMessage(MSG_KEY, "end"),
            "42:38: " + getCheckMessage(MSG_KEY, "list"),
            "45:38: " + getCheckMessage(MSG_KEY, "forEach"),
            "47:38: " + getCheckMessage(MSG_KEY, "body"),
        };
        verifyWithInlineConfigParser(
            getPath("InputFinalLocalVariable3.java"),
            expected);
    }

    @Test
    public void testValidateUnnamedVariablesTrue() throws Exception {
        final String[] expected = {
            "21:22: " + getCheckMessage(MSG_KEY, "i"),
            "22:17: " + getCheckMessage(MSG_KEY, "_"),
            "23:17: " + getCheckMessage(MSG_KEY, "__"),
            "26:13: " + getCheckMessage(MSG_KEY, "_"),
            "27:13: " + getCheckMessage(MSG_KEY, "_result"),
            "32:18: " + getCheckMessage(MSG_KEY, "_"),
            "44:18: " + getCheckMessage(MSG_KEY, "_"),
            "50:18: " + getCheckMessage(MSG_KEY, "__"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputFinalLocalVariableValidateUnnamedVariablesTrue.java"),
            expected);
    }

    @Test
    public void testValidateUnnamedVariablesFalse() throws Exception {
        final String[] expected = {
            "21:22: " + getCheckMessage(MSG_KEY, "i"),
            "23:17: " + getCheckMessage(MSG_KEY, "__"),
            "27:13: " + getCheckMessage(MSG_KEY, "_result"),
            "50:18: " + getCheckMessage(MSG_KEY, "__"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputFinalLocalVariableValidateUnnamedVariablesFalse.java"),
            expected);
    }

    @Test
    public void test1() throws Exception {
        final String[] expected = {
            "13:34: " + getCheckMessage(MSG_KEY, "param"),
            "14:20: " + getCheckMessage(MSG_KEY, "local"),
            "20:32: " + getCheckMessage(MSG_KEY, "aParam"),
            "23:40: " + getCheckMessage(MSG_KEY, "num"),
            "28:42: " + getCheckMessage(MSG_KEY, "e"),
        };
        verifyWithInlineConfigParser(
            getPath("InputFinalLocalVariableInterface.java"),
            expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "18:9: " + getCheckMessage(MSG_KEY, "lambdaLocal"),
            "24:13: " + getCheckMessage(MSG_KEY, "branchLocal"),
            "31:9: " + getCheckMessage(MSG_KEY, "local"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputFinalLocalVariableCompactSourceFile.java"),
            expected);
    }

    @Test
    public void testCompactSourceFileEnhancedForLoopVariable() throws Exception {
        final String[] expected = {
            "14:14: " + getCheckMessage(MSG_KEY, "value"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputFinalLocalVariableCompactEnhancedFor.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileUnnamedVariable() throws Exception {
        final String[] expected = {
            "12:9: " + getCheckMessage(MSG_KEY, "_"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputFinalLocalVariableCompactUnnamed.java"),
                expected);
    }

    @Test
    public void testSwitchExpressions1() throws Exception {
        final String[] expected = {
            "18:19: " + getCheckMessage(MSG_KEY, "e"),
            "35:13: " + getCheckMessage(MSG_KEY, "result"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputFinalLocalVariableCheckSwitchExpressions1.java"),
                expected);
    }

    @Test
    public void testSwitchExpressions2() throws Exception {
        final String[] expected = {
            "18:19: " + getCheckMessage(MSG_KEY, "e"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputFinalLocalVariableCheckSwitchExpressions2.java"),
                expected);
    }

}
