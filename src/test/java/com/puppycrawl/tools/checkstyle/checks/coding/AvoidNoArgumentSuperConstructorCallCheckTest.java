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
import static com.puppycrawl.tools.checkstyle.checks.coding.AvoidNoArgumentSuperConstructorCallCheck.MSG_CTOR;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class AvoidNoArgumentSuperConstructorCallCheckTest
    extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/avoidnoargumentsuperconstructorcall";
    }

    @Test
    public void testFlexibleConstructorBodiesCoverage() throws Exception {
        final String[] expected = {
            "27:13: " + getCheckMessage(MSG_CTOR),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputAvoidNoArgumentSuperConstructorCall"
                                + "FlexibleConstructorBodiesCoverage.java"),
                expected);
    }

    @Test
    public void testDefault() throws Exception {

        final String[] expected = {
            "13:9: " + getCheckMessage(MSG_CTOR),
            "18:9: " + getCheckMessage(MSG_CTOR),
            "23:9: " + getCheckMessage(MSG_CTOR),
        };

        verifyWithInlineConfigParser(
                getPath("InputAvoidNoArgumentSuperConstructorCall.java"),
                expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "18:9: " + getCheckMessage(MSG_CTOR),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputAvoidNoArgumentSuperConstructorCallCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testFlexibleConstructorBodies() throws Exception {
        final String[] expected = {
            "32:9: " + getCheckMessage(MSG_CTOR),
            "40:9: " + getCheckMessage(MSG_CTOR),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputAvoidNoArgumentSuperConstructorCallFlexibleConstructorBodies.java"),
                expected);
    }

    @Test
    public void testTokens() {
        final AvoidNoArgumentSuperConstructorCallCheck check =
            new AvoidNoArgumentSuperConstructorCallCheck();
        final int[] expected = {
            TokenTypes.SUPER_CTOR_CALL,
        };
        assertWithMessage("Acceptable required tokens are invalid")
                .that(check.getAcceptableTokens())
                .isEqualTo(expected);
        assertWithMessage("Default required tokens are invalid")
                .that(check.getDefaultTokens())
                .isEqualTo(expected);
        assertWithMessage("Required required tokens are invalid")
                .that(check.getRequiredTokens())
                .isEqualTo(expected);
    }

}
