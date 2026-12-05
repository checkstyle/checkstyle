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

package com.puppycrawl.tools.checkstyle.checks.naming;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.naming.LambdaParameterNameCheck.MSG_INVALID_PATTERN;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class LambdaParameterNameCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/naming/lambdaparametername";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final int[] expected = {
            TokenTypes.LAMBDA,
        };

        final LambdaParameterNameCheck check = new LambdaParameterNameCheck();
        final int[] requiredTokens = check.getRequiredTokens();
        assertWithMessage("Invalid required tokens")
            .that(requiredTokens)
            .isEqualTo(expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testAcceptableTokens() {
        final int[] expected = {
            TokenTypes.LAMBDA,
        };

        final LambdaParameterNameCheck check = new LambdaParameterNameCheck();
        final int[] acceptableTokens = check.getAcceptableTokens();
        assertWithMessage("Invalid acceptable tokens")
            .that(acceptableTokens)
            .isEqualTo(expected);
    }

    @Test
    public void testParametersInLambda() throws Exception {

        final String pattern = "^(id)|([a-z][a-z0-9][a-zA-Z0-9]+)$";

        final String[] expected = {
            "15:68: " + getCheckMessage(MSG_INVALID_PATTERN, "s", pattern),
            "18:66: " + getCheckMessage(MSG_INVALID_PATTERN, "st", pattern),
            "21:65: " + getCheckMessage(MSG_INVALID_PATTERN, "s1", pattern),
            "22:65: " + getCheckMessage(MSG_INVALID_PATTERN, "s2", pattern),
            "26:21: " + getCheckMessage(MSG_INVALID_PATTERN, "s", pattern),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputLambdaParameterName.java"), expected);
    }

    @Test
    public void testLambdaParameterNameSwitchExpression() throws Exception {

        final String pattern = "^([a-z][a-zA-Z0-9]*|_)$";

        final String[] expected = {
            "19:35: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "31:35: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "36:31: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "46:35: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "57:35: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
        };

        verifyWithInlineConfigParser(
                getPath("InputLambdaParameterNameSwitchExpression.java"),
            expected);
    }

    @Test
    public void testLambdaParameterNameUnnamed() throws Exception {

        final String pattern = "^([a-z][a-zA-Z0-9]*|_)$";

        final String[] expected = {
            "30:36: " + getCheckMessage(MSG_INVALID_PATTERN, "__", pattern),
            "34:36: " + getCheckMessage(MSG_INVALID_PATTERN, "_BAD", pattern),
            "37:36: " + getCheckMessage(MSG_INVALID_PATTERN, "BAD_", pattern),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("InputLambdaParameterNameUnnamed.java"),
            expected);
    }

    @Test
    public void testLambdaParameterNameSwitchRule() throws Exception {
        final String pattern = "^([a-z][a-zA-Z0-9]*|_)$";
        final String[] expected = {
            "17:23: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "18:24: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "19:31: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "21:23: " + getCheckMessage(MSG_INVALID_PATTERN, "Word", pattern),
            "32:24: " + getCheckMessage(MSG_INVALID_PATTERN, "First", pattern),
            "46:23: " + getCheckMessage(MSG_INVALID_PATTERN, "Outer", pattern),
            "47:33: " + getCheckMessage(MSG_INVALID_PATTERN, "Inner", pattern),
        };

        verifyWithInlineConfigParser(
                getPath("InputLambdaParameterNameSwitchRule.java"), expected);
    }

    @Test
    public void testLambdaParameterNameCompactSourceFileDefault() throws Exception {

        final String pattern = "^([a-z][a-zA-Z0-9]*|_)$";

        final String[] expected = {
            "13:10: " + getCheckMessage(MSG_INVALID_PATTERN, "Bad", pattern),
            "16:17: " + getCheckMessage(MSG_INVALID_PATTERN, "BAD_NAME", pattern),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                        + "InputLambdaParameterNameCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testLambdaParameterNameCompactSourceFileProperties() throws Exception {

        final String pattern = "^[A-Z][a-zA-Z0-9]*$";

        final String[] expected = {
            "13:10: " + getCheckMessage(MSG_INVALID_PATTERN, "lower", pattern),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                        + "InputLambdaParameterNameCompactSourceFileProperties.java"),
                expected);
    }

}
