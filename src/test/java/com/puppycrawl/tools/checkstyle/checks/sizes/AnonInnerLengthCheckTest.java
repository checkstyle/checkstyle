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

package com.puppycrawl.tools.checkstyle.checks.sizes;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.sizes.AnonInnerLengthCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

/**
 * Unit test for AnonInnerLengthCheck.
 */
public class AnonInnerLengthCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/sizes/anoninnerlength";
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "22:22: " + getCheckMessage(MSG_KEY, 21, 20),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputAnonInnerLengthCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileCustom() throws Exception {
        final String[] expected = {
            "15:26: " + getCheckMessage(MSG_KEY, 3, 2),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputAnonInnerLengthCompactSourceFileCustom.java"),
                expected);
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final AnonInnerLengthCheck checkObj = new AnonInnerLengthCheck();
        final int[] expected = {TokenTypes.LITERAL_NEW};
        assertWithMessage("Default required tokens are invalid")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final AnonInnerLengthCheck anonInnerLengthCheckObj =
                new AnonInnerLengthCheck();
        final int[] actual = anonInnerLengthCheckObj.getAcceptableTokens();
        final int[] expected = {TokenTypes.LITERAL_NEW};

        assertWithMessage("Default acceptable tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testDefaultOne() throws Exception {
        final String[] expected = {
            "53:35: " + getCheckMessage(MSG_KEY, 21, 20),
        };
        verifyWithInlineConfigParser(
                getPath("InputAnonInnerLengthPartOne.java"), expected);
    }

    @Test
    public void testDefaultTwo() throws Exception {
        final String[] expected = {
            "22:35: " + getCheckMessage(MSG_KEY, 21, 20),
        };

        verifyWithInlineConfigParser(
                getPath("InputAnonInnerLengthPartTwo.java"), expected);
    }

    @Test
    public void testNonDefaultOne() throws Exception {
        final String[] expected = {
            "53:35: " + getCheckMessage(MSG_KEY, 21, 6),
        };
        verifyWithInlineConfigParser(
                getPath("InputAnonInnerLength2PartOne.java"), expected);
    }

    @Test
    public void testNonDefaultTwo() throws Exception {
        final String[] expected = {
            "23:35: " + getCheckMessage(MSG_KEY, 20, 6),
        };
        verifyWithInlineConfigParser(
                getPath("InputAnonInnerLength2PartTwo.java"), expected);
    }

}
