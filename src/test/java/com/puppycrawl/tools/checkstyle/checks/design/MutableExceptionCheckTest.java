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

package com.puppycrawl.tools.checkstyle.checks.design;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.design.MutableExceptionCheck.MSG_KEY;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.antlr.v4.runtime.CommonToken;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class MutableExceptionCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/design/mutableexception";
    }

    /**
     * We cannot use verify with an Input file to test this state reset because a complete
     * traversal pairs visitToken with leaveToken, restoring checking and emptying checkingStack.
     * We visit a class without leaving it, then call beginTree to verify that both fields reset.
     *
     * @throws Exception when parsing the input file fails
     */
    @Test
    public void testClearState() throws Exception {
        final MutableExceptionCheck check = new MutableExceptionCheck();
        final DetailAST root = JavaParser.parseFile(new File(getPath("InputMutableException.java")),
                JavaParser.Options.WITHOUT_COMMENTS);
        final Optional<DetailAST> classDef = TestUtil.findTokenInAstByPredicate(root,
            ast -> {
                return ast.getType() == TokenTypes.CLASS_DEF
                    && "FooException".equals(ast.findFirstToken(TokenTypes.IDENT).getText());
            });

        assertWithMessage("Ast should contain FooException")
                .that(classDef.isPresent())
                .isTrue();
        assertWithMessage("Checking stack is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check,
                        classDef.orElseThrow(), "checkingStack",
                        checkingStack -> ((Collection<?>) checkingStack).isEmpty()))
                .isTrue();
        assertWithMessage("Checking flag is not reset on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check,
                        classDef.orElseThrow(), "checking", checking -> !(Boolean) checking))
                .isTrue();
    }

    @Test
    public void testClassExtendsGenericClass() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputMutableExceptionClassExtendsGenericClass.java"),
                expected);
    }

    @Test
    public void testMutableExceptionCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_KEY, "errorCode"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputMutableExceptionCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testMutableExceptionCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_KEY, "errorCode"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputMutableExceptionCompactSourceFileProperties.java"),
                expected);
    }

    @Test
    public void testDefault() throws Exception {

        final String[] expected = {
            "14:9: " + getCheckMessage(MSG_KEY, "errorCode"),
            "31:9: " + getCheckMessage(MSG_KEY, "errorCode"),
            "54:9: " + getCheckMessage(MSG_KEY, "errorCode"),
        };

        verifyWithInlineConfigParser(
                getPath("InputMutableException.java"), expected);
    }

    @Test
    public void testMultipleInputs() throws Exception {
        final String filePath1 = getPath("InputMutableException2.java");
        final String filePath2 = getPath("InputMutableExceptionMultipleInputs.java");

        final List<String> expected1 = Arrays.asList(
            "14:9: " + getCheckMessage(MSG_KEY, "errorCode"),
            "31:9: " + getCheckMessage(MSG_KEY, "errorCode"),
            "54:9: " + getCheckMessage(MSG_KEY, "errorCode"));
        final List<String> expected2 = Arrays.asList(
            "14:9: " + getCheckMessage(MSG_KEY, "errorCode"),
            "18:9: " + getCheckMessage(MSG_KEY, "errorCode"));

        verifyWithInlineConfigParser(filePath1, filePath2, expected1, expected2);
    }

    @Test
    public void testFormat() throws Exception {
        final String[] expected = {
            "42:13: " + getCheckMessage(MSG_KEY, "errorCode"),
        };

        verifyWithInlineConfigParser(
                getPath("InputMutableException3.java"), expected);
    }

    @Test
    public void testNested() throws Exception {

        final String[] expected = {
            "15:9: " + getCheckMessage(MSG_KEY, "code"),
        };

        verifyWithInlineConfigParser(
                getPath("InputMutableExceptionNested.java"), expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final MutableExceptionCheck obj = new MutableExceptionCheck();
        final int[] expected = {TokenTypes.CLASS_DEF, TokenTypes.VARIABLE_DEF};
        assertWithMessage("Default acceptable tokens are invalid")
                .that(obj.getAcceptableTokens())
                .isEqualTo(expected);
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final MutableExceptionCheck obj = new MutableExceptionCheck();
        final int[] expected = {TokenTypes.CLASS_DEF, TokenTypes.VARIABLE_DEF};
        assertWithMessage("Default required tokens are invalid")
                .that(obj.getRequiredTokens())
                .isEqualTo(expected);
    }

    @Test
    public void testWrongTokenType() {
        final MutableExceptionCheck obj = new MutableExceptionCheck();
        final DetailAstImpl ast = new DetailAstImpl();
        ast.initialize(new CommonToken(TokenTypes.INTERFACE_DEF, "interface"));
        final IllegalStateException exc =
            TestUtil.getExpectedThrowable(
                IllegalStateException.class, () -> {
                    obj.visitToken(ast);
                });
        // exception is expected
        assertWithMessage("Invalid exception message")
                .that(exc.getMessage())
                .isEqualTo("interface[0x-1]");
    }

}
