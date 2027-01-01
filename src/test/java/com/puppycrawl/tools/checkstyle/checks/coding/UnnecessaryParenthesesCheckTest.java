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
import static com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck.MSG_ASSIGN;
import static com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck.MSG_EXPR;
import static com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck.MSG_IDENT;
import static com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck.MSG_LAMBDA;
import static com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck.MSG_LITERAL;
import static com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck.MSG_RETURN;
import static com.puppycrawl.tools.checkstyle.checks.coding.UnnecessaryParenthesesCheck.MSG_STRING;

import java.io.File;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

/**
 * Test fixture for the {@link UnnecessaryParenthesesCheck}.
 *
 */
public class UnnecessaryParenthesesCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/unnecessaryparentheses";
    }

    /**
     * We cannot reproduce situation when visitToken is called and leaveToken is not.
     * So, we have to use reflection to be sure that even in such situation
     * state of the fields will be cleared.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testClearState() throws Exception {
        final UnnecessaryParenthesesCheck check = new UnnecessaryParenthesesCheck();
        check.configure(createModuleConfig(UnnecessaryParenthesesCheck.class));
        final FileText text = new FileText(new File(
                getPath("InputUnnecessaryParenthesesIdentifier.java")),
                StandardCharsets.UTF_8.name());
        final DetailAST root = JavaParser.parseFileText(text, JavaParser.Options.WITHOUT_COMMENTS);
        final DetailAST assignment = TestUtil.findTokenInAstByPredicate(root, ast -> {
            return ast.getType() == TokenTypes.ASSIGN;
        }).orElseThrow();
        final DetailAST identifier = TestUtil.findTokenInAstByPredicate(root, ast -> {
            return ast.getType() == TokenTypes.IDENT && "square".equals(ast.getText())
                    && ast.getParent().getType() == TokenTypes.EXPR;
        }).orElseThrow();

        check.setFileContents(new FileContents(text));
        check.visitToken(assignment);
        check.visitToken(identifier);
        assertWithMessage("Assignment depth should be nonzero before reset")
                .that(TestUtil.getInternalState(check, "assignDepth", Integer.class))
                .isEqualTo(1);
        assertWithMessage("Parent to skip should be set before reset")
                .that(TestUtil.getInternalState(check, "parentToSkip", DetailAST.class))
                .isSameInstanceAs(identifier.getParent());

        check.beginTree(root);
        assertWithMessage("Assignment depth is not cleared on beginTree")
                .that(TestUtil.getInternalState(check, "assignDepth", Integer.class))
                .isEqualTo(0);
        assertWithMessage("Parent to skip is not cleared on beginTree")
                .that(TestUtil.getInternalState(check, "parentToSkip", DetailAST.class))
                .isNull();
    }

    @Test
    public void testOperators() throws Exception {

        final String[] expected = {
            "18:22: " + getCheckMessage(MSG_ASSIGN),
            "18:29: " + getCheckMessage(MSG_EXPR),
            "18:31: " + getCheckMessage(MSG_IDENT, "i"),
            "18:46: " + getCheckMessage(MSG_ASSIGN),
            "24:15: " + getCheckMessage(MSG_ASSIGN),
            "25:14: " + getCheckMessage(MSG_IDENT, "x"),
            "25:17: " + getCheckMessage(MSG_ASSIGN),
            "29:15: " + getCheckMessage(MSG_ASSIGN),
            "30:14: " + getCheckMessage(MSG_IDENT, "x"),
            "30:17: " + getCheckMessage(MSG_ASSIGN),
            "36:22: " + getCheckMessage(MSG_ASSIGN),
            "36:30: " + getCheckMessage(MSG_IDENT, "i"),
            "36:46: " + getCheckMessage(MSG_ASSIGN),
            "44:17: " + getCheckMessage(MSG_LITERAL, "0"),
            "54:11: " + getCheckMessage(MSG_ASSIGN),
            "58:11: " + getCheckMessage(MSG_ASSIGN),
            "60:11: " + getCheckMessage(MSG_ASSIGN),
            "62:11: " + getCheckMessage(MSG_ASSIGN),
            "63:16: " + getCheckMessage(MSG_IDENT, "a"),
            "64:14: " + getCheckMessage(MSG_IDENT, "a"),
            "64:20: " + getCheckMessage(MSG_IDENT, "b"),
            "64:26: " + getCheckMessage(MSG_LITERAL, "600"),
            "64:40: " + getCheckMessage(MSG_LITERAL, "12.5f"),
            "64:56: " + getCheckMessage(MSG_IDENT, "arg2"),
            "71:14: " + getCheckMessage(MSG_STRING, "\"this\""),
            "71:25: " + getCheckMessage(MSG_STRING, "\"that\""),
            "75:11: " + getCheckMessage(MSG_ASSIGN),
            "75:14: " + getCheckMessage(MSG_STRING, "\"this is a really, really...\""),
            "80:16: " + getCheckMessage(MSG_RETURN),
            "84:21: " + getCheckMessage(MSG_LITERAL, "1"),
            "84:26: " + getCheckMessage(MSG_LITERAL, "13.5"),
            "88:22: " + getCheckMessage(MSG_LITERAL, "true"),
            "89:17: " + getCheckMessage(MSG_IDENT, "b"),
            "93:17: " + getCheckMessage(MSG_ASSIGN),
            "95:11: " + getCheckMessage(MSG_ASSIGN),
            "97:16: " + getCheckMessage(MSG_RETURN),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesOperators.java"), expected);
    }

    @Test
    public void testCasts() throws Exception {

        final String[] expected = {
            "23:13: " + getCheckMessage(MSG_EXPR),
            "27:16: " + getCheckMessage(MSG_EXPR),
            "32:19: " + getCheckMessage(MSG_EXPR),
            "33:23: " + getCheckMessage(MSG_LITERAL, "4000"),
            "38:19: " + getCheckMessage(MSG_ASSIGN),
            "40:11: " + getCheckMessage(MSG_ASSIGN),
            "40:16: " + getCheckMessage(MSG_LITERAL, "3"),
            "44:26: " + getCheckMessage(MSG_ASSIGN),
            "55:11: " + getCheckMessage(MSG_ASSIGN),
            "55:14: " + getCheckMessage(MSG_STRING, "\"12345678901234567890123\""),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesCasts.java"), expected);
    }

    @Test
    public void test15Extensions() throws Exception {
        final String[] expected = {
            "31:23: " + getCheckMessage(MSG_EXPR),
            "31:51: " + getCheckMessage(MSG_LITERAL, "1"),
            "62:20: " + getCheckMessage(MSG_ASSIGN),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParentheses15Extensions.java"), expected);
    }

    @Test
    public void testLambdas() throws Exception {
        final String[] expected = {
            "17:35: " + getCheckMessage(MSG_LAMBDA),
            "18:35: " + getCheckMessage(MSG_LAMBDA),
            "25:18: " + getCheckMessage(MSG_LAMBDA),
            "28:25: " + getCheckMessage(MSG_LAMBDA),
            "47:25: " + getCheckMessage(MSG_LAMBDA),
            "47:33: " + getCheckMessage(MSG_LAMBDA),
            "53:25: " + getCheckMessage(MSG_LAMBDA),
            "56:31: " + getCheckMessage(MSG_LAMBDA),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesLambdas.java"), expected);
    }

    @Test
    public void testReturn() throws Exception {
        final String[] expected = {
            "21:33: " + getCheckMessage(MSG_RETURN),
            "22:16: " + getCheckMessage(MSG_RETURN),
            "25:16: " + getCheckMessage(MSG_RETURN),
            "28:16: " + getCheckMessage(MSG_RETURN),
            "31:16: " + getCheckMessage(MSG_RETURN),
            "36:16: " + getCheckMessage(MSG_RETURN),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesReturnValue.java"), expected);
    }

    @Test
    public void testUnnecessaryParenthesesSwitchExpression() throws Exception {
        final String[] expected = {
            "21:31: " + getCheckMessage(MSG_ASSIGN),
            "24:13: " + getCheckMessage(MSG_LITERAL, 2),
            "25:39: " + getCheckMessage(MSG_ASSIGN),
            "30:18: " + getCheckMessage(MSG_RETURN),
            "32:16: " + getCheckMessage(MSG_IDENT, "g"),
            "36:18: " + getCheckMessage(MSG_RETURN),
            "46:31: " + getCheckMessage(MSG_ASSIGN),
            "48:13: " + getCheckMessage(MSG_LITERAL, 2),
            "49:39: " + getCheckMessage(MSG_ASSIGN),
            "53:18: " + getCheckMessage(MSG_RETURN),
            "58:18: " + getCheckMessage(MSG_RETURN),
        };
        verifyWithInlineConfigParser(
                getPath(
                        "InputUnnecessaryParenthesesCheckSwitchExpression.java"),
                expected);
    }

    @Test
    public void testUnnecessaryParenthesesTextBlocks() throws Exception {
        final String[] expected = {
            "19:23: " + getCheckMessage(MSG_STRING, "\"this\""),
            "19:34: " + getCheckMessage(MSG_STRING, "\"that\""),
            "19:45: " + getCheckMessage(MSG_STRING, "\"other\""),
            "24:23: " + getCheckMessage(MSG_STRING, "\"\\n     "
                + "   this\""),
            "26:12: " + getCheckMessage(MSG_STRING, "\"\\n     "
                + "   that\""),
            "28:12: " + getCheckMessage(MSG_STRING, "\"\\n     "
                + "   other\""),
            "31:23: " + getCheckMessage(MSG_STRING, "\"\\n        this is a test...\""),
            "32:32: " + getCheckMessage(MSG_STRING, "\"\\n        and another li...\""),
        };
        verifyWithInlineConfigParser(
                getPath(
                "InputUnnecessaryParenthesesCheckTextBlocks.java"),
            expected);
    }

    @Test
    public void testUnnecessaryParenthesesPatterns() throws Exception {
        final String[] expected = {
            "24:22: " + getCheckMessage(MSG_ASSIGN),
            "27:21: " + getCheckMessage(MSG_ASSIGN),
            "31:13: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                "InputUnnecessaryParenthesesCheckPatterns.java"),
            expected);
    }

    @Test
    public void testTokensNotNull() {
        final UnnecessaryParenthesesCheck check = new UnnecessaryParenthesesCheck();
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
    public void testIfStatement() throws Exception {

        final String[] expected = {
            "20:20: " + getCheckMessage(MSG_EXPR),
            "34:13: " + getCheckMessage(MSG_EXPR),
            "35:20: " + getCheckMessage(MSG_EXPR),
            "39:13: " + getCheckMessage(MSG_EXPR),
            "39:14: " + getCheckMessage(MSG_EXPR),
            "43:20: " + getCheckMessage(MSG_EXPR),
            "48:20: " + getCheckMessage(MSG_EXPR),
            "52:13: " + getCheckMessage(MSG_EXPR),
            "53:20: " + getCheckMessage(MSG_EXPR),
            "57:13: " + getCheckMessage(MSG_EXPR),
            "58:17: " + getCheckMessage(MSG_EXPR),
            "59:28: " + getCheckMessage(MSG_EXPR),
            "64:13: " + getCheckMessage(MSG_EXPR),
            "69:14: " + getCheckMessage(MSG_EXPR),
            "70:24: " + getCheckMessage(MSG_EXPR),
            "73:13: " + getCheckMessage(MSG_EXPR),
            "74:21: " + getCheckMessage(MSG_EXPR),
            "75:21: " + getCheckMessage(MSG_EXPR),
            "81:12: " + getCheckMessage(MSG_EXPR),
            "82:20: " + getCheckMessage(MSG_EXPR),
            "89:20: " + getCheckMessage(MSG_EXPR),
            "106:13: " + getCheckMessage(MSG_EXPR),
            "109:13: " + getCheckMessage(MSG_EXPR),
            "110:21: " + getCheckMessage(MSG_EXPR),
            "113:13: " + getCheckMessage(MSG_EXPR),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesIfStatement.java"), expected);
    }

    @Test
    public void testIfStatement2() throws Exception {
        final String[] expected = {
            "28:17: " + getCheckMessage(MSG_EXPR),
            "39:17: " + getCheckMessage(MSG_EXPR),
            "51:25: " + getCheckMessage(MSG_EXPR),
            "57:13: " + getCheckMessage(MSG_EXPR),
            "59:28: " + getCheckMessage(MSG_EXPR),
            "60:28: " + getCheckMessage(MSG_EXPR),
            "61:20: " + getCheckMessage(MSG_EXPR),
            "63:20: " + getCheckMessage(MSG_EXPR),
            "74:20: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesIfStatement2.java"), expected);
    }

    @Test
    public void testIdentifier() throws Exception {
        final String[] expected = {
            "22:17: " + getCheckMessage(MSG_IDENT, "test"),
            "31:18: " + getCheckMessage(MSG_ASSIGN),
            "32:13: " + getCheckMessage(MSG_IDENT, "square"),
            "46:22: " + getCheckMessage(MSG_IDENT, "clazz"),
            "56:18: " + getCheckMessage(MSG_IDENT, "test"),
            "57:22: " + getCheckMessage(MSG_IDENT, "clazz"),
            "75:18: " + getCheckMessage(MSG_EXPR),
            "76:17: " + getCheckMessage(MSG_EXPR),
            "77:25: " + getCheckMessage(MSG_EXPR),
            "82:48: " + getCheckMessage(MSG_IDENT, "get"),
            "98:33: " + getCheckMessage(MSG_EXPR),
            "101:34: " + getCheckMessage(MSG_IDENT, "isComment"),

        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesIdentifier.java"), expected);
    }

    @Test
    public void testOperator1() throws Exception {
        final String[] expected = {
            "20:17: " + getCheckMessage(MSG_EXPR),
            "22:17: " + getCheckMessage(MSG_EXPR),
            "24:17: " + getCheckMessage(MSG_EXPR),
            "26:17: " + getCheckMessage(MSG_EXPR),
            "28:17: " + getCheckMessage(MSG_EXPR),
            "30:17: " + getCheckMessage(MSG_EXPR),
            "32:17: " + getCheckMessage(MSG_EXPR),
            "34:17: " + getCheckMessage(MSG_EXPR),
            "36:17: " + getCheckMessage(MSG_EXPR),
            "38:17: " + getCheckMessage(MSG_EXPR),
            "40:17: " + getCheckMessage(MSG_EXPR),
            "42:17: " + getCheckMessage(MSG_EXPR),
            "47:19: " + getCheckMessage(MSG_EXPR),
            "49:18: " + getCheckMessage(MSG_EXPR),
            "51:18: " + getCheckMessage(MSG_EXPR),
            "53:17: " + getCheckMessage(MSG_EXPR),
            "55:18: " + getCheckMessage(MSG_EXPR),
            "57:19: " + getCheckMessage(MSG_EXPR),
            "59:18: " + getCheckMessage(MSG_EXPR),
            "61:19: " + getCheckMessage(MSG_EXPR),
            "63:18: " + getCheckMessage(MSG_EXPR),
            "65:18: " + getCheckMessage(MSG_EXPR),
            "67:19: " + getCheckMessage(MSG_EXPR),
            "69:18: " + getCheckMessage(MSG_EXPR),
            "85:20: " + getCheckMessage(MSG_EXPR),
            "102:14: " + getCheckMessage(MSG_EXPR),
            "106:13: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesOperator.java"), expected);
    }

    @Test
    public void testOperator2() throws Exception {
        final String[] expected = {
            "66:18: " + getCheckMessage(MSG_EXPR),
            "67:17: " + getCheckMessage(MSG_EXPR),
            "68:25: " + getCheckMessage(MSG_EXPR),
            "82:14: " + getCheckMessage(MSG_EXPR),
            "83:19: " + getCheckMessage(MSG_EXPR),
            "92:21: " + getCheckMessage(MSG_EXPR),
            "95:19: " + getCheckMessage(MSG_EXPR),
            "98:20: " + getCheckMessage(MSG_EXPR),
            "101:21: " + getCheckMessage(MSG_EXPR),
            "107:20: " + getCheckMessage(MSG_EXPR),
            "110:21: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesOperator2.java"), expected);
    }

    @Test
    public void testOperator3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesOperator3.java"), expected);
    }

    @Test
    public void testWhenExpressions() throws Exception {
        final String[] expected = {
            "22:33: " + getCheckMessage(MSG_EXPR),
            "24:32: " + getCheckMessage(MSG_EXPR),
            "28:26: " + getCheckMessage(MSG_EXPR),
            "31:31: " + getCheckMessage(MSG_EXPR),
            "31:32: " + getCheckMessage(MSG_EXPR),
            "37:44: " + getCheckMessage(MSG_EXPR),
            "40:44: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesWhenExpressions.java"), expected);
    }

    @Test
    public void testUnnecessaryParenthesesConditionalExpression() throws Exception {
        final String[] expected = {
            "19:17: " + getCheckMessage(MSG_EXPR),
            "19:29: " + getCheckMessage(MSG_LITERAL, "3"),
            "19:35: " + getCheckMessage(MSG_LITERAL, "4"),
            "25:18: " + getCheckMessage(MSG_EXPR),
            "28:18: " + getCheckMessage(MSG_EXPR),
            "28:33: " + getCheckMessage(MSG_EXPR),
            "35:26: " + getCheckMessage(MSG_EXPR),
            "36:17: " + getCheckMessage(MSG_EXPR),
            "36:41: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesConditionalExpression.java"), expected);

    }

    @Test
    public void testFieldAndMethodAccess() throws Exception {
        final String[] expected = {
            "33:15: " + getCheckMessage(MSG_EXPR),
            "36:15: " + getCheckMessage(MSG_EXPR),
            "39:15: " + getCheckMessage(MSG_EXPR),
            "42:15: " + getCheckMessage(MSG_EXPR),
            "44:40: " + getCheckMessage(MSG_EXPR),
            "57:13: " + getCheckMessage(MSG_EXPR),
            "60:13: " + getCheckMessage(MSG_EXPR),
            "64:13: " + getCheckMessage(MSG_EXPR),
            "67:13: " + getCheckMessage(MSG_EXPR),
            "76:14: " + getCheckMessage(MSG_EXPR),
            "80:31: " + getCheckMessage(MSG_EXPR),
            "84:27: " + getCheckMessage(MSG_EXPR),
            "88:41: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
            getPath("InputUnnecessaryParenthesesFieldMethodAccess.java"), expected);
    }

    @Test
    public void testWholeExpressionAccess() throws Exception {
        final String[] expected = {
            "26:25: " + getCheckMessage(MSG_ASSIGN),
            "28:13: " + getCheckMessage(MSG_EXPR),
            "30:18: " + getCheckMessage(MSG_ASSIGN),
            "33:14: " + getCheckMessage(MSG_EXPR),
            "35:15: " + getCheckMessage(MSG_ASSIGN),
            "37:14: " + getCheckMessage(MSG_ASSIGN),
            "39:15: " + getCheckMessage(MSG_ASSIGN),
            "43:14: " + getCheckMessage(MSG_ASSIGN),
            "43:17: " + getCheckMessage(MSG_EXPR),
            "45:16: " + getCheckMessage(MSG_EXPR),
            "47:9: " + getCheckMessage(MSG_EXPR),
            "49:9: " + getCheckMessage(MSG_EXPR),
            "53:9: " + getCheckMessage(MSG_EXPR),
            "53:21: " + getCheckMessage(MSG_ASSIGN),
            "55:16: " + getCheckMessage(MSG_RETURN),
            "61:32: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
            getPath("InputUnnecessaryParenthesesWholeExpressionAccess.java"), expected);
    }

    @Test
    public void testWholeExpressionAccessTokens() throws Exception {
        final String[] expected = {
            "20:26: " + getCheckMessage(MSG_EXPR),
            "22:14: " + getCheckMessage(MSG_ASSIGN),
            "24:18: " + getCheckMessage(MSG_EXPR),
            "26:14: " + getCheckMessage(MSG_EXPR),
            "28:16: " + getCheckMessage(MSG_EXPR),
        };
        verifyWithInlineConfigParser(
            getPath("InputUnnecessaryParenthesesWholeExpressionAccessTokens.java"), expected);
    }

    @Test
    public void testConstructor() throws Exception {
        final String[] expected = new String[0];
        verifyWithInlineConfigParser(
            getPath("InputUnnecessaryParenthesesConstructor.java"), expected);
    }

    @Test
    public void testUnnecessaryParenthesesCasts1() throws Exception {
        final String[] expected = {
            "22:17: " + getCheckMessage(MSG_EXPR),
            "22:42: " + getCheckMessage(MSG_EXPR),
            "30:11: " + getCheckMessage(MSG_ASSIGN),
            "35:11: " + getCheckMessage(MSG_ASSIGN),
            "35:21: " + getCheckMessage(MSG_EXPR),
            "48:18: " + getCheckMessage(MSG_EXPR),
            "65:14: " + getCheckMessage(MSG_EXPR),
            "74:30: " + getCheckMessage(MSG_EXPR),
            "83:39: " + getCheckMessage(MSG_EXPR),
            "92:19: " + getCheckMessage(MSG_EXPR),
            "96:21: " + getCheckMessage(MSG_EXPR),
            "100:29: " + getCheckMessage(MSG_EXPR),
            "104:37: " + getCheckMessage(MSG_EXPR),
            "108:51: " + getCheckMessage(MSG_EXPR),
            "113:17: " + getCheckMessage(MSG_EXPR),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesCasts1.java"), expected);
    }

    @Test
    public void testUnnecessaryParenthesesCasts2() throws Exception {
        final String[] expected = {
            "32:27: " + getCheckMessage(MSG_EXPR),
            "44:14: " + getCheckMessage(MSG_EXPR),
            "55:31: " + getCheckMessage(MSG_EXPR),
            "62:30: " + getCheckMessage(MSG_EXPR),
            "72:13: " + getCheckMessage(MSG_EXPR),
            "85:22: " + getCheckMessage(MSG_EXPR),
            "90:29: " + getCheckMessage(MSG_EXPR),
            "90:44: " + getCheckMessage(MSG_EXPR),
            "93:52: " + getCheckMessage(MSG_EXPR),
            "96:22: " + getCheckMessage(MSG_EXPR),
            "99:27: " + getCheckMessage(MSG_EXPR),
            "104:37: " + getCheckMessage(MSG_EXPR),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesCasts2.java"), expected);
    }

    @Test
    public void testUnnecessaryParenthesesCasts3() throws Exception {
        final String[] expected = {
            "31:48: " + getCheckMessage(MSG_EXPR),
            "42:17: " + getCheckMessage(MSG_EXPR),
            "47:33: " + getCheckMessage(MSG_EXPR),
            "51:25: " + getCheckMessage(MSG_EXPR),
            "56:49: " + getCheckMessage(MSG_EXPR),
            "62:28: " + getCheckMessage(MSG_EXPR),
            "67:13: " + getCheckMessage(MSG_ASSIGN),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnnecessaryParenthesesCasts3.java"), expected);
    }

    @Test
    public void testUnnecessaryParenthesesCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "19:15: " + getCheckMessage(MSG_LITERAL, "10"),
            "20:16: " + getCheckMessage(MSG_STRING, "\"text\""),
            "21:16: " + getCheckMessage(MSG_ASSIGN),
            "25:18: " + getCheckMessage(MSG_ASSIGN),
            "26:12: " + getCheckMessage(MSG_ASSIGN),
            "27:13: " + getCheckMessage(MSG_IDENT, "result"),
            "34:17: " + getCheckMessage(MSG_ASSIGN),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputUnnecessaryParenthesesCompactSourceFileDefault.java"),
                expected);
    }

}
