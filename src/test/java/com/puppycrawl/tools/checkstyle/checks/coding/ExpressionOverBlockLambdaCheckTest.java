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
import static com.puppycrawl.tools.checkstyle.checks.coding.ExpressionOverBlockLambdaCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class ExpressionOverBlockLambdaCheckTest
    extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/expressionoverblocklambda";
    }

    @Test
    public void testSingleLineBlockLambdas() throws Exception {
        final String[] expected = {
            "23:25: " + getCheckMessage(MSG_KEY),
            "31:42: " + getCheckMessage(MSG_KEY),
            "40:20: " + getCheckMessage(MSG_KEY),
            "48:33: " + getCheckMessage(MSG_KEY),
            "57:23: " + getCheckMessage(MSG_KEY),
            "59:24: " + getCheckMessage(MSG_KEY),
            "69:26: " + getCheckMessage(MSG_KEY),
            "71:27: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputExpressionOverBlockLambdaInvalid.java"), expected);
    }

    @Test
    public void testValidLambdas() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputExpressionOverBlockLambdaValid.java"), expected);
    }

    @Test
    public void testValidLambdas2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputExpressionOverBlockLambdaValid2.java"),
                expected);
    }

    @Test
    public void testTokensNotNull() {
        final ExpressionOverBlockLambdaCheck check =
                new ExpressionOverBlockLambdaCheck();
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
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "11:21: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(getNonCompilablePath(
                "compact/InputExpressionOverBlockLambdaCompactSourceFile.java"),
                expected);
    }

}
