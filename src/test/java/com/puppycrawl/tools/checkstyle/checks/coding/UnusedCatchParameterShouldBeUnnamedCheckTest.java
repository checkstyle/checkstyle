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
import static com.puppycrawl.tools.checkstyle.checks.coding.UnusedCatchParameterShouldBeUnnamedCheck.MSG_UNUSED_CATCH_PARAMETER;

import java.io.File;
import java.util.Collection;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class UnusedCatchParameterShouldBeUnnamedCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/unusedcatchparametershouldbeunnamed";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final UnusedCatchParameterShouldBeUnnamedCheck checkObj =
                            new UnusedCatchParameterShouldBeUnnamedCheck();
        final int[] expected = {
            TokenTypes.LITERAL_CATCH,
            TokenTypes.IDENT,
        };
        assertWithMessage("Default required tokens are invalid")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(expected);
        assertWithMessage("Default acceptable tokens are invalid")
            .that(checkObj.getAcceptableTokens())
            .isEqualTo(expected);
        assertWithMessage("Default tokens are invalid")
            .that(checkObj.getDefaultTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testUnusedCatchParameterShouldBeUnnamed() throws Exception {
        final String[] expected = {
            "17:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "24:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "31:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "52:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "65:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "A"),
            "72:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "A"),
            "79:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "103:16: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputUnusedCatchParameterShouldBeUnnamed.java"),
                expected);
    }

    @Test
    public void testUnusedCatchParameterShouldBeUnnamedWithResourceAndFinally() throws Exception {
        final String[] expected = {
            "19:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "38:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "49:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "70:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputUnusedCatchParameterShouldBeUnnamedWithResourceAndFinally.java"),
                expected);
    }

    @Test
    public void testUnusedCatchParameterShouldBeUnnamedNested() throws Exception {
        final String[] expected = {
            "15:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "18:22: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "ex"),
            "31:22: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "ex"),
            "42:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "87:22: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "ex"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputUnusedCatchParameterShouldBeUnnamedNested.java"),
                expected);
    }

    @Test
    public void testUnusedCatchParameterShouldBeUnnamedInsideAnonClass() throws Exception {
        final String[] expected = {
            "14:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "39:28: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "50:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "57:28: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "92:30: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "ex"),
            "104:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
        };
        verifyWithInlineConfigParser(
                getPath(
                        "InputUnusedCatchParameterShouldBeUnnamedInsideAnonClass.java"),
                expected);
    }

    @Test
    public void testUnusedCatchParameterShouldBeUnnamedMethodReference() throws Exception {
        final String[] expected = {
            "22:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "31:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "ex"),
            "59:18: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "80:22: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "89:22: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
        };
        verifyWithInlineConfigParser(
                getPath(
                        "InputUnusedCatchParameterShouldBeUnnamedMethodReference.java"),
                expected);
    }

    @Test
    public void testClearState() throws Exception {
        final UnusedCatchParameterShouldBeUnnamedCheck check =
                new UnusedCatchParameterShouldBeUnnamedCheck();

        final DetailAST root = JavaParser.parseFile(
                new File(getNonCompilablePath(
                        "InputUnusedCatchParameterShouldBeUnnamed.java")),
                JavaParser.Options.WITHOUT_COMMENTS);

        final Optional<DetailAST> literalCatch = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.LITERAL_CATCH);

        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check,
                        literalCatch.orElseThrow(),
                        "catchParameters",
                        catchParameters -> {
                            return ((Collection<?>) catchParameters).isEmpty();
                        }))
                .isTrue();
    }

    @Test
    public void testUnusedCatchParameterShouldBeUnnamedCompactSourceFileDefault()
            throws Exception {
        final String[] expected = {
            "18:12: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "e"),
            "46:12: " + getCheckMessage(MSG_UNUSED_CATCH_PARAMETER, "error"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                    + "InputUnusedCatchParameterShouldBeUnnamedCompactSourceFileDefault.java"),
                expected);
    }

}
