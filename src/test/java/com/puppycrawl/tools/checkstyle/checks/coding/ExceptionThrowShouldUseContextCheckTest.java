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
import static com.puppycrawl.tools.checkstyle.checks.coding.ExceptionThrowShouldUseContextCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class ExceptionThrowShouldUseContextCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/exceptionthrowshouldusecontext";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final ExceptionThrowShouldUseContextCheck check =
                new ExceptionThrowShouldUseContextCheck();
        final int[] expected = {
            TokenTypes.LITERAL_THROW,
        };
        assertWithMessage("Required tokens are invalid")
                .that(check.getRequiredTokens())
                .isEqualTo(expected);
        assertWithMessage("Acceptable tokens are invalid")
                .that(check.getAcceptableTokens())
                .isEqualTo(expected);
        assertWithMessage("Default tokens are invalid")
                .that(check.getDefaultTokens())
                .isEqualTo(expected);
    }

    @Test
    public void testDefault() throws Exception {
        final String[] expected = {
            "20:13: " + getCheckMessage(MSG_KEY),
            "46:13: " + getCheckMessage(MSG_KEY),
            "64:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContext.java"),
                expected);
    }

    @Test
    public void testEdgeCases1() throws Exception {
        final String[] expected = {
            "22:13: " + getCheckMessage(MSG_KEY),
            "54:13: " + getCheckMessage(MSG_KEY),
            "68:13: " + getCheckMessage(MSG_KEY),
            "105:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextEdgeCases1.java"),
                expected);
    }

    @Test
    public void testEdgeCases2() throws Exception {
        final String[] expected = {
            "19:13: " + getCheckMessage(MSG_KEY),
            "58:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextEdgeCases2.java"),
                expected);
    }

    @Test
    public void testEdgeCases3() throws Exception {
        final String[] expected = {
            "46:17: " + getCheckMessage(MSG_KEY),
            "58:17: " + getCheckMessage(MSG_KEY),
            "89:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextEdgeCases3.java"),
                expected);
    }

    @Test
    public void testEdgeCases4() throws Exception {
        final String[] expected = {
            "20:17: " + getCheckMessage(MSG_KEY),
            "48:13: " + getCheckMessage(MSG_KEY),
            "61:17: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextEdgeCases4.java"),
                expected);
    }

    @Test
    public void testEdgeCases5() throws Exception {
        final String[] expected = {
            "64:17: " + getCheckMessage(MSG_KEY),
            "91:17: " + getCheckMessage(MSG_KEY),
            "114:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextEdgeCases5.java"),
                expected);
    }

    @Test
    public void testEdgeCases6() throws Exception {
        final String[] expected = {
            "32:17: " + getCheckMessage(MSG_KEY),
            "58:17: " + getCheckMessage(MSG_KEY),
            "88:17: " + getCheckMessage(MSG_KEY),
            "109:17: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextEdgeCases6.java"),
                expected);
    }

    @Test
    public void testEdgeCases7() throws Exception {
        final String[] expected = {
            "22:17: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextEdgeCases7.java"),
                expected);
    }

    @Test
    public void testRecord() throws Exception {
        final String[] expected = {
            "19:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextRecord.java"),
                expected);
    }

    @Test
    public void testRecordComponents() throws Exception {
        final String[] expected = {
            "28:13: " + getCheckMessage(MSG_KEY),
            "38:13: " + getCheckMessage(MSG_KEY),
            "86:17: " + getCheckMessage(MSG_KEY),
            "104:25: " + getCheckMessage(MSG_KEY),
            "108:25: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextRecordComponents.java"),
                expected);
    }

    @Test
    public void testRecordComponentsNested() throws Exception {
        final String[] expected = {
            "61:25: " + getCheckMessage(MSG_KEY),
            "65:25: " + getCheckMessage(MSG_KEY),
            "74:21: " + getCheckMessage(MSG_KEY),
            "88:21: " + getCheckMessage(MSG_KEY),
            "92:21: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextRecordComponents2.java"),
                expected);
    }

    @Test
    public void testAnnotation() throws Exception {
        final String[] expected = {
            "19:13: " + getCheckMessage(MSG_KEY),
            "43:17: " + getCheckMessage(MSG_KEY),
            "65:17: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextAnnotation.java"),
                expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "22:9: " + getCheckMessage(MSG_KEY),
            "58:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputExceptionThrowShouldUseContextCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testCompactSourceFieldLambda() throws Exception {
        final String[] expected = {
            "17:9: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputExceptionThrowShouldUseContextCompactSourceFieldLambda.java"),
                expected);
    }

    @Test
    public void testReceiverParameter() throws Exception {
        final String[] expected = {
            "19:13: " + getCheckMessage(MSG_KEY),
            "46:17: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextReceiverParameter.java"),
                expected);
    }

    @Test
    public void testLocalEnums() throws Exception {
        final String[] expected = {
            "24:13: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextLocalEnums.java"), expected);
    }

    @Test
    public void testNonCatch() throws Exception {
        final String[] expected = {
            "24:17: " + getCheckMessage(MSG_KEY),
            "35:24: " + getCheckMessage(MSG_KEY),
            "44:17: " + getCheckMessage(MSG_KEY),
            "53:24: " + getCheckMessage(MSG_KEY),
            "61:24: " + getCheckMessage(MSG_KEY),
            "68:13: " + getCheckMessage(MSG_KEY),
            "78:13: " + getCheckMessage(MSG_KEY),
            "87:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatch.java"),
                expected);
    }

    @Test
    public void testNonCatchMoreBranches() throws Exception {
        final String[] expected = {
            "24:17: " + getCheckMessage(MSG_KEY),
            "35:13: " + getCheckMessage(MSG_KEY),
            "42:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchMoreBranches.java"),
                expected);
    }

    @Test
    public void testNonCatchGuards() throws Exception {
        final String[] expected = {
            "77:13: " + getCheckMessage(MSG_KEY),
            "84:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchGuards.java"),
                expected);
    }

    @Test
    public void testNonCatchMessages() throws Exception {
        final String[] expected = {
            "35:24: " + getCheckMessage(MSG_KEY),
            "63:24: " + getCheckMessage(MSG_KEY),
            "71:24: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchMessages.java"),
                expected);
    }

    @Test
    public void testNonCatchEdgeCases() throws Exception {
        final String[] expected = {
            "30:17: " + getCheckMessage(MSG_KEY),
            "58:17: " + getCheckMessage(MSG_KEY),
            "70:32: " + getCheckMessage(MSG_KEY),
            "81:17: " + getCheckMessage(MSG_KEY),
            "89:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchEdgeCases.java"),
                expected);
    }

    @Test
    public void testNonCatchBranches() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY),
            "21:13: " + getCheckMessage(MSG_KEY),
            "28:13: " + getCheckMessage(MSG_KEY),
            "89:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchBranches.java"),
                expected);
    }

    @Test
    public void testNonCatchScopes() throws Exception {
        final String[] expected = {
            "16:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchScopes.java"),
                expected);
    }

    @Test
    public void testNonCatchScopes2() throws Exception {
        final String[] expected = {
            "17:17: " + getCheckMessage(MSG_KEY),
            "27:17: " + getCheckMessage(MSG_KEY),
            "38:21: " + getCheckMessage(MSG_KEY),
            "67:17: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchScopes2.java"),
                expected);
    }

    @Test
    public void testNonCatchScopes3() throws Exception {
        final String[] expected = {
            "14:13: " + getCheckMessage(MSG_KEY),
            "23:13: " + getCheckMessage(MSG_KEY),
            "35:13: " + getCheckMessage(MSG_KEY),
            "45:17: " + getCheckMessage(MSG_KEY),
            "53:13: " + getCheckMessage(MSG_KEY),
            "63:13: " + getCheckMessage(MSG_KEY),
            "69:40: " + getCheckMessage(MSG_KEY),
            "75:45: " + getCheckMessage(MSG_KEY),
            "85:13: " + getCheckMessage(MSG_KEY),
            "94:13: " + getCheckMessage(MSG_KEY),
            "108:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchScopes3.java"),
                expected);
    }

    @Test
    public void testNonCatchNestedCatch() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchNestedCatch.java"),
                expected);
    }

    @Test
    public void testNonCatchGuards2() throws Exception {
        final String[] expected = {
            "23:13: " + getCheckMessage(MSG_KEY),
            "72:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchGuards2.java"),
                expected);
    }

    @Test
    public void testNonCatchGuards3() throws Exception {
        final String[] expected = {
            "23:13: " + getCheckMessage(MSG_KEY),
            "30:13: " + getCheckMessage(MSG_KEY),
            "37:13: " + getCheckMessage(MSG_KEY),
            "51:13: " + getCheckMessage(MSG_KEY),
            "58:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchGuards3.java"),
                expected);
    }

    @Test
    public void testNonCatchGuards4() throws Exception {
        final String[] expected = {
            "16:13: " + getCheckMessage(MSG_KEY),
            "23:13: " + getCheckMessage(MSG_KEY),
            "30:13: " + getCheckMessage(MSG_KEY),
            "37:13: " + getCheckMessage(MSG_KEY),
            "44:13: " + getCheckMessage(MSG_KEY),
            "51:13: " + getCheckMessage(MSG_KEY),
            "58:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchGuards4.java"),
                expected);
    }

    @Test
    public void testNonCatchGuardsNonCompilable() throws Exception {
        final String[] expected = {
            "18:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputExceptionThrowShouldUseContextNonCatchGuardsNonCompilable.java"),
                expected);
    }

    @Test
    public void testNonCatchMessages2() throws Exception {
        final String[] expected = {
            "51:13: " + getCheckMessage(MSG_KEY),
            "65:13: " + getCheckMessage(MSG_KEY),
            "72:13: " + getCheckMessage(MSG_KEY),
            "80:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchMessages2.java"),
                expected);
    }

    @Test
    public void testNonCatchMessages3() throws Exception {
        final String[] expected = {
            "81:17: " + getCheckMessage(MSG_KEY),
            "91:17: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchMessages3.java"),
                expected);
    }

    @Test
    public void testCompactSourceScopes() throws Exception {
        final String[] expected = {
            "16:16: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputExceptionThrowShouldUseContextCompactSourceScopes.java"),
                expected);
    }

    @Test
    public void testCompactSourceNonCatch() throws Exception {
        final String[] expected = {
            "17:9: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputExceptionThrowShouldUseContextCompactSourceNonCatch.java"),
                expected);
    }

    @Test
    public void testNonCatchBranches2() throws Exception {
        final String[] expected = {
            "15:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchBranches2.java"),
                expected);
    }

    @Test
    public void testNonCatchGuards5() throws Exception {
        final String[] expected = {
            "21:13: " + getCheckMessage(MSG_KEY),
            "28:13: " + getCheckMessage(MSG_KEY),
            "35:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchGuards5.java"),
                expected);
    }

    @Test
    public void testNonCatchMessages4() throws Exception {
        final String[] expected = {
            "21:17: " + getCheckMessage(MSG_KEY),
            "47:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchMessages4.java"),
                expected);
    }

    @Test
    public void testNonCatchScopes4() throws Exception {
        final String[] expected = {
            "19:21: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchScopes4.java"),
                expected);
    }

    @Test
    public void testNonCatchScopes5() throws Exception {
        final String[] expected = {
            "19:21: " + getCheckMessage(MSG_KEY),
            "28:21: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchScopes5.java"),
                expected);
    }

    @Test
    public void testNonCatchScopes6() throws Exception {
        final String[] expected = {
            "13:40: " + getCheckMessage(MSG_KEY),
            "18:62: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchScopes6.java"),
                expected);
    }

    @Test
    public void testNonCatchScopes7() throws Exception {
        final String[] expected = {
            "34:13: " + getCheckMessage(MSG_KEY),
            "47:13: " + getCheckMessage(MSG_KEY),
            "72:13: " + getCheckMessage(MSG_KEY),
            "82:13: " + getCheckMessage(MSG_KEY),
            "95:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
                getPath("InputExceptionThrowShouldUseContextNonCatchScopes7.java"),
                expected);
    }

}
