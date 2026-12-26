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

package com.puppycrawl.tools.checkstyle.checks.coding;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.coding.OneStatementPerLineCheck.MSG_KEY;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class OneStatementPerLineCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/onestatementperline";
    }

    @Test
    public void testFlexibleConstructorBodies() throws Exception {
        final String[] expected = {
            "17:28: " + getCheckMessage(MSG_KEY),
            "19:28: " + getCheckMessage(MSG_KEY),
            "29:22: " + getCheckMessage(MSG_KEY),
            "40:28: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputOneStatementPerLineFlexibleConstructorBodies.java"),
                expected);
    }

    @Test
    public void testFlexibleConstructorBodiesCustom() throws Exception {
        final String[] expected = {
            "19:51: " + getCheckMessage(MSG_KEY),
            "22:28: " + getCheckMessage(MSG_KEY),
            "36:28: " + getCheckMessage(MSG_KEY),
            "43:28: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputOneStatementPerLineFlexibleConstructorBodiesCustom.java"),
                expected);
    }

    @Test
    public void testMultiCaseSmallTalkStyle() throws Exception {
        final String[] expected = {
            "14:30: " + getCheckMessage(MSG_KEY),
            "88:14: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineSingleLineSmallTalkStyle.java"),
                expected);
    }

    @Test
    public void testMultiCaseLoops() throws Exception {
        final String[] expected = {
            "27:11: " + getCheckMessage(MSG_KEY),
            "53:12: " + getCheckMessage(MSG_KEY),
            "65:16: " + getCheckMessage(MSG_KEY),
            "85:17: " + getCheckMessage(MSG_KEY),
            "89:37: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineSingleLineInLoops.java"),
                expected);
    }

    @Test
    public void testMultiCaseDeclarations() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineSingleLineForDeclarations.java"),
                expected);
    }

    @Test
    public void testTokensNotNull() {
        final OneStatementPerLineCheck check = new OneStatementPerLineCheck();
        assertWithMessage("Acceptable tokens should not be null")
            .that(check.getAcceptableTokens())
            .isNotNull();
        assertWithMessage("Default tokens should not be null")
            .that(check.getDefaultTokens())
            .isNotNull();
        assertWithMessage("Required tokens should not be null")
            .that(check.getRequiredTokens())
            .isNotNull();
    }

    @Test
    public void testDeclarationsWithMultilineStatements() throws Exception {
        final String[] expected = {
            "49:16: " + getCheckMessage(MSG_KEY),
            "65:19: " + getCheckMessage(MSG_KEY),
            "74:19: " + getCheckMessage(MSG_KEY),
            "86:11: " + getCheckMessage(MSG_KEY),
            "98:15: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineMultilineForDeclarations.java"),
            expected);
    }

    @Test
    public void testLoopsAndTryWithResourceWithMultilineStatements() throws Exception {
        final String[] expected = {
            "53:33: " + getCheckMessage(MSG_KEY),
            "87:45: " + getCheckMessage(MSG_KEY),
            "99:46: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineMultilineInLoopsAndTryWithResources.java"),
                expected);
    }

    @Test
    public void oneStatementNonCompilableInputTest() throws Exception {
        final String[] expected = {
            "46:46: " + getCheckMessage(MSG_KEY),
            "48:46: " + getCheckMessage(MSG_KEY),
            "48:61: " + getCheckMessage(MSG_KEY),
            "54:37: " + getCheckMessage(MSG_KEY),
            "60:73: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("InputOneStatementPerLine.java"), expected);
    }

    @Test
    public void testResourceReferenceVariableIgnored() throws Exception {
        final String[] expected = {
            "33:43: " + getCheckMessage(MSG_KEY),
            "38:44: " + getCheckMessage(MSG_KEY),
            "45:47: " + getCheckMessage(MSG_KEY),
            "50:47: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineTryWithResources.java"),
                expected);
    }

    @Test
    public void testResourcesIgnored() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineTryWithResourcesIgnore.java"),
                expected);
    }

    @Test
    public void testAllTheCodeInSingleLine() throws Exception {
        final String[] expected = {
            "6:76: " + getCheckMessage(MSG_KEY),
            "6:104: " + getCheckMessage(MSG_KEY),
            "6:133: " + getCheckMessage(MSG_KEY),
            "6:167: " + getCheckMessage(MSG_KEY),
            "6:207: " + getCheckMessage(MSG_KEY),
            "6:404: " + getCheckMessage(MSG_KEY),
            "6:392: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(getPath("InputOneStatementPerLine.java"),
                expected);
    }

    @Test
    public void testStateIsClearedOnBeginTreeForLastStatementEnd() throws Exception {
        final String inputWithWarnings = getPath("InputOneStatementPerLineBeginTree1.java");
        final String inputWithoutWarnings = getPath("InputOneStatementPerLineBeginTree2.java");
        final List<String> expectedFirstInput = List.of(
            "7:76: " + getCheckMessage(MSG_KEY)
        );
        final List<String> expectedSecondInput = List.of(CommonUtil.EMPTY_STRING_ARRAY);
        verifyWithInlineConfigParser(inputWithWarnings,
            inputWithoutWarnings, expectedFirstInput, expectedSecondInput);
    }

    @Test
    public void testStateIsClearedOnBeginTreeForLastVariableStatement() throws Exception {
        final String file1 = getPath(
                "InputOneStatementPerLineBeginTreeLastVariableResourcesStatementEnd1.java");
        final String file2 = getPath(
                "InputOneStatementPerLineBeginTreeLastVariableResourcesStatementEnd2.java");
        final List<String> expectedFirstInput = List.of(
            "15:61: " + getCheckMessage(MSG_KEY)
        );
        final List<String> expectedSecondInput = List.of(CommonUtil.EMPTY_STRING_ARRAY);
        verifyWithInlineConfigParser(file1, file2, expectedFirstInput, expectedSecondInput);
    }

    @Test
    public void testOneStatementPerLineTypes() throws Exception {
        final String[] expected = {
            "26:23: " + getCheckMessage(MSG_KEY),
            "32:20: " + getCheckMessage(MSG_KEY),
            "37:20: " + getCheckMessage(MSG_KEY),
            "42:18: " + getCheckMessage(MSG_KEY),
            "46:39: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLine2.java"), expected);
    }

    @Test
    public void testTryResourcesAndLoops() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineBeginTree3.java"),
                expected);
    }

    @Test
    public void testLastStatementEnd() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineLastStatementEnd.java"),
                getPath("InputOneStatementPerLineLastStatementEnd2.java"),
                expected);
    }

    @Test
    public void testAnonymousClassAndStatements() throws Exception {
        final String[] expected = {
            "16:20: " + getCheckMessage(MSG_KEY),
            "19:57: " + getCheckMessage(MSG_KEY),
            "23:14: " + getCheckMessage(MSG_KEY),
            "33:20: " + getCheckMessage(MSG_KEY),
            "34:23: " + getCheckMessage(MSG_KEY),
            "40:16: " + getCheckMessage(MSG_KEY),
            "41:9: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineAnonymousClass.java"),
                expected);
    }

    @Test
    public void testNestedLambdaAndStatements() throws Exception {
        final String[] expected = {
            "18:48: " + getCheckMessage(MSG_KEY),
            "20:75: " + getCheckMessage(MSG_KEY),
            "27:46: " + getCheckMessage(MSG_KEY),
            "32:20: " + getCheckMessage(MSG_KEY),
            "38:20: " + getCheckMessage(MSG_KEY),
            "42:36: " + getCheckMessage(MSG_KEY),
            "45:33: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineNestedLambda.java"),
                expected);
    }

    @Test
    public void testAnonymousClassAndLambda() throws Exception {
        final String[] expected = {
            "17:20: " + getCheckMessage(MSG_KEY),
            "30:29: " + getCheckMessage(MSG_KEY),
            "47:32: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineAnonymousClassAndLambda.java"),
                expected);
    }

    @Test
    public void testImportStatements() throws Exception {
        final String[] expected = {
            "11:34: " + getCheckMessage(MSG_KEY),
            "15:24: " + getCheckMessage(MSG_KEY),
            "20:16: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineImportStatements.java"),
                expected);
    }

    @Test
    public void testNonCompilableModuleImportStatements() throws Exception {
        final String[] expected = {
            "12:26: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputOneStatementPerLineImportStatement.java"),
                expected);
    }

    @Test
    public void testMethodCall() throws Exception {
        final String[] expected = {
            "50:22: " + getCheckMessage(MSG_KEY),
            "55:31: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineMethodCalls.java"), expected);
    }

    @Test
    public void testTreatTryResourcesAsStatement() throws Exception {
        final String[] expected = {
            "22:38: " + getCheckMessage(MSG_KEY),
            "26:38: " + getCheckMessage(MSG_KEY),
            "26:62: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineTryResources.java"),
                expected);
    }

    @Test
    public void testSwitchAsExpression() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineSwitchAsExpression.java"),
                expected);
    }

    @Test
    public void testBreakAndContinueStatement() throws Exception {
        final String[] expected = {
            "18:28: " + getCheckMessage(MSG_KEY),
            "27:24: " + getCheckMessage(MSG_KEY),
            "39:27: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineBreakAndContinueStatements.java"),
                expected);
    }

    @Test
    public void testBlockStatements() throws Exception {
        final String[] expected = {
            "11:16: " + getCheckMessage(MSG_KEY),
            "12:7: " + getCheckMessage(MSG_KEY),
            "17:15: " + getCheckMessage(MSG_KEY),
            "18:7: " + getCheckMessage(MSG_KEY),
            "23:16: " + getCheckMessage(MSG_KEY),
            "23:36: " + getCheckMessage(MSG_KEY),
            "29:16: " + getCheckMessage(MSG_KEY),
            "31:7: " + getCheckMessage(MSG_KEY),
            "34:16: " + getCheckMessage(MSG_KEY),
            "36:7: " + getCheckMessage(MSG_KEY),
            "42:7: " + getCheckMessage(MSG_KEY),
            "49:7: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineSemiBlockStatement.java"),
                expected);
    }

    @Test
    public void testExpressions() throws Exception {
        final String[] expected = {
            "14:20: " + getCheckMessage(MSG_KEY),
            "19:20: " + getCheckMessage(MSG_KEY),
            "33:20: " + getCheckMessage(MSG_KEY),
            "37:20: " + getCheckMessage(MSG_KEY),
            "43:20: " + getCheckMessage(MSG_KEY),
            "48:21: " + getCheckMessage(MSG_KEY),
            "55:49: " + getCheckMessage(MSG_KEY),
            "60:20: " + getCheckMessage(MSG_KEY),
            "67:20: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineExpressions.java"),
                expected);
    }

    @Test
    public void testUnnecessarySemi() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineUnnecessarySemi.java"), expected);
    }

    @Test
    public void testAnnotation1() throws Exception {
        final String[] expected = {
            "31:38: " + getCheckMessage(MSG_KEY),
            "35:28: " + getCheckMessage(MSG_KEY),
            "38:28: " + getCheckMessage(MSG_KEY),
            "41:40: " + getCheckMessage(MSG_KEY),
            "54:37: " + getCheckMessage(MSG_KEY),
            "63:38: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineAnnotation1.java"), expected);
    }

    @Test
    public void testAnnotation2() throws Exception {
        final String[] expected = {
            "35:58: " + getCheckMessage(MSG_KEY),
            "39:30: " + getCheckMessage(MSG_KEY),
            "42:30: " + getCheckMessage(MSG_KEY),
            "46:58: " + getCheckMessage(MSG_KEY),
            "56:30: " + getCheckMessage(MSG_KEY),
            "70:62: " + getCheckMessage(MSG_KEY),
            "78:46: " + getCheckMessage(MSG_KEY),
            "95:56: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineAnnotation2.java"), expected);
    }

    @Test
    public void testSwitch() throws Exception {
        final String[] expected = {
            "20:22: " + getCheckMessage(MSG_KEY),
            "23:22: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputOneStatementPerLineSwitch.java"), expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "10:24: " + getCheckMessage(MSG_KEY),
            "12:17: " + getCheckMessage(MSG_KEY),
            "17:19: " + getCheckMessage(MSG_KEY),
            "19:18: " + getCheckMessage(MSG_KEY),
            "21:19: " + getCheckMessage(MSG_KEY),
            "24:16: " + getCheckMessage(MSG_KEY),
            "25:10: " + getCheckMessage(MSG_KEY),
            "30:36: " + getCheckMessage(MSG_KEY),
            "31:73: " + getCheckMessage(MSG_KEY),
            "35:21: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputOneStatementPerLineCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileTryResources() throws Exception {
        final String[] expected = {
            "14:49: " + getCheckMessage(MSG_KEY),
            "15:19: " + getCheckMessage(MSG_KEY),
            "23:39: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputOneStatementPerLineCompactSourceFileTryResources.java"),
                expected);
    }

    @Test
    public void testClearState() {
        final OneStatementPerLineCheck check = new OneStatementPerLineCheck();
        final DetailAstImpl methodCallAst = new DetailAstImpl();
        methodCallAst.setType(TokenTypes.METHOD_CALL);
        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, methodCallAst,
                        "nestingScope",
                        nestingScope -> ((Collection<?>) nestingScope).isEmpty()))
                .isTrue();
        final DetailAstImpl lambdaAst = new DetailAstImpl();
        lambdaAst.setType(TokenTypes.LAMBDA);
        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, lambdaAst,
                        "isFirstStatementOfLambdaOrAnonymous",
                        Boolean.FALSE::equals))
                .isTrue();
    }

}
