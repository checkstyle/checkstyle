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

package com.puppycrawl.tools.checkstyle.checks;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.HexLiteralCaseCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class HexLiteralCaseCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/hexliteralcase";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final HexLiteralCaseCheck check = new HexLiteralCaseCheck();
        final int[] expectedTokens = {TokenTypes.NUM_LONG, TokenTypes.NUM_INT,
            TokenTypes.NUM_FLOAT, TokenTypes.NUM_DOUBLE,
        };
        assertWithMessage("Default required tokens are valid")
            .that(check.getRequiredTokens())
            .isEqualTo(expectedTokens);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testAcceptableTokens() {
        final int[] expected = {TokenTypes.NUM_LONG, TokenTypes.NUM_INT,
            TokenTypes.NUM_FLOAT, TokenTypes.NUM_DOUBLE,
        };
        final HexLiteralCaseCheck check = new HexLiteralCaseCheck();
        final int[] actual = check.getAcceptableTokens();
        assertWithMessage("Invalid size of tokens")
                .that(actual.length)
                .isEqualTo(4);
        assertWithMessage("Default acceptable tokens are invalid")
                .that(actual)
                .isEqualTo(expected);
    }

    @Test
    public void testCheck()
            throws Exception {
        final String[] expected = {
            "10:13: " + getCheckMessage(MSG_KEY),
            "12:14: " + getCheckMessage(MSG_KEY),
            "14:16: " + getCheckMessage(MSG_KEY),
            "16:16: " + getCheckMessage(MSG_KEY),
            "19:21: " + getCheckMessage(MSG_KEY),
            "21:22: " + getCheckMessage(MSG_KEY),
            "23:14: " + getCheckMessage(MSG_KEY),
            "25:15: " + getCheckMessage(MSG_KEY),
            "27:15: " + getCheckMessage(MSG_KEY),
            "30:14: " + getCheckMessage(MSG_KEY),
            "31:14: " + getCheckMessage(MSG_KEY),

        };
        verifyWithInlineConfigParser(
                getPath("InputHexLiteralCaseCheck.java"), expected
        );
    }

    @Test
    public void testCheck2()
            throws Exception {
        final String[] expected = {
            "10:16: " + getCheckMessage(MSG_KEY),
            "11:16: " + getCheckMessage(MSG_KEY),
            "12:16: " + getCheckMessage(MSG_KEY),
            "13:16: " + getCheckMessage(MSG_KEY),
            "14:15: " + getCheckMessage(MSG_KEY),
            "15:15: " + getCheckMessage(MSG_KEY),
            "17:15: " + getCheckMessage(MSG_KEY),
            "19:15: " + getCheckMessage(MSG_KEY),
            "20:15: " + getCheckMessage(MSG_KEY),
            "21:16: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputHexLiteralCaseCheck2.java"), expected
        );
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "11:13: " + getCheckMessage(MSG_KEY),
            "16:11: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputHexLiteralCaseCompactSourceFile.java"),
                expected);
    }

}
