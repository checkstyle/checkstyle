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
import static com.puppycrawl.tools.checkstyle.checks.naming.InterfaceTypeParameterNameCheck.MSG_INVALID_PATTERN;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class InterfaceTypeParameterNameCheckTest
    extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/naming/interfacetypeparametername";
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final InterfaceTypeParameterNameCheck interfaceTypeParameterNameCheck =
            new InterfaceTypeParameterNameCheck();
        final int[] expected = {TokenTypes.TYPE_PARAMETER};

        assertWithMessage("Default acceptable tokens are invalid")
            .that(interfaceTypeParameterNameCheck.getAcceptableTokens())
            .isEqualTo(expected);
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final InterfaceTypeParameterNameCheck checkObj =
            new InterfaceTypeParameterNameCheck();
        final int[] expected = {TokenTypes.TYPE_PARAMETER};
        assertWithMessage("Default required tokens are invalid")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testInterfaceDefault()
            throws Exception {

        final String pattern = "^[A-Z]$";

        final String[] expected = {
            "55:15: " + getCheckMessage(MSG_INVALID_PATTERN, "Input", pattern),
        };
        verifyWithInlineConfigParser(
                getPath("InputInterfaceTypeParameterName.java"), expected);
    }

    @Test
    public void testInterfaceFooName()
            throws Exception {

        final String pattern = "^foo$";

        final String[] expected = {
            "55:16: " + getCheckMessage(MSG_INVALID_PATTERN, "Input", pattern),
            "59:25: " + getCheckMessage(MSG_INVALID_PATTERN, "T", pattern),
        };
        verifyWithInlineConfigParser(
                getPath("InputInterfaceTypeParameterName1.java"), expected);
    }

    @Test
    public void testInterfaceTypeParameterNameCompactSourceFileDefault()
            throws Exception {

        final String pattern = "^[A-Z]$";

        final String[] expected = {
            "16:24: " + getCheckMessage(MSG_INVALID_PATTERN, "t", pattern),
            "19:29: " + getCheckMessage(MSG_INVALID_PATTERN, "TT", pattern),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                        + "InputInterfaceTypeParameterNameCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testInterfaceTypeParameterNameCompactSourceFileProperties()
            throws Exception {

        final String pattern = "^[A-Z][a-z]+$";

        final String[] expected = {
            "16:24: " + getCheckMessage(MSG_INVALID_PATTERN, "T", pattern),
            "19:29: " + getCheckMessage(MSG_INVALID_PATTERN, "lower", pattern),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                        + "InputInterfaceTypeParameterNameCompactSourceFileProperties.java"),
                expected);
    }

}
