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

package com.puppycrawl.tools.checkstyle.checks.whitespace;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.TypecastParenPadCheck.MSG_WS_FOLLOWED;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.TypecastParenPadCheck.MSG_WS_NOT_FOLLOWED;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.TypecastParenPadCheck.MSG_WS_NOT_PRECEDED;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.TypecastParenPadCheck.MSG_WS_PRECEDED;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class TypecastParenPadCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/whitespace/typecastparenpad";
    }

    @Test
    public void testDefault()
            throws Exception {
        final String[] expected = {
            "57:13: " + getCheckMessage(MSG_WS_FOLLOWED, "("),
            "57:22: " + getCheckMessage(MSG_WS_PRECEDED, ")"),
        };
        verifyWithInlineConfigParser(
                getPath("InputTypecastParenPadWhitespace.java"), expected);
    }

    @Test
    public void testSpace()
            throws Exception {
        final String[] expected = {
            "55:20: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "("),
            "55:27: " + getCheckMessage(MSG_WS_NOT_PRECEDED, ")"),
            "59:13: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "("),
            "59:20: " + getCheckMessage(MSG_WS_NOT_PRECEDED, ")"),
            "67:13: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "("),
            "67:20: " + getCheckMessage(MSG_WS_NOT_PRECEDED, ")"),
            "93:17: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "("),
            "93:21: " + getCheckMessage(MSG_WS_NOT_PRECEDED, ")"),
        };
        verifyWithInlineConfigParser(
                getPath("InputTypecastParenPadWhitespaceTestSpace.java"), expected);
    }

    @Test
    public void test1322879() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputTypecastParenPadWhitespaceAround.java"),
               expected);
    }

    @Test
    public void testTypecastParenPadCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "12:23: " + getCheckMessage(MSG_WS_FOLLOWED, "("),
            "13:31: " + getCheckMessage(MSG_WS_PRECEDED, ")"),
            "14:19: " + getCheckMessage(MSG_WS_FOLLOWED, "("),
            "14:28: " + getCheckMessage(MSG_WS_PRECEDED, ")"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputTypecastParenPadCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testTypecastParenPadCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "12:25: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "("),
            "13:33: " + getCheckMessage(MSG_WS_NOT_PRECEDED, ")"),
            "14:22: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "("),
            "14:29: " + getCheckMessage(MSG_WS_NOT_PRECEDED, ")"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputTypecastParenPadCompactSourceFileProperties.java"),
                expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final TypecastParenPadCheck typecastParenPadCheckObj = new TypecastParenPadCheck();
        final int[] actual = typecastParenPadCheckObj.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.RPAREN,
            TokenTypes.TYPECAST,
        };
        assertWithMessage("Invalid acceptable tokens")
            .that(actual)
            .isEqualTo(expected);
    }

}
