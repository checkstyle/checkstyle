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

package com.puppycrawl.tools.checkstyle.checks.javadoc;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.InvalidJavadocPositionCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class InvalidJavadocPositionCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/invalidjavadocposition";
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final int[] expected = {
            TokenTypes.BLOCK_COMMENT_BEGIN,
        };
        final InvalidJavadocPositionCheck check = new InvalidJavadocPositionCheck();
        final int[] actual = check.getAcceptableTokens();

        assertWithMessage("Acceptable tokens differs from expected")
            .that(actual)
            .isEqualTo(expected);
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final int[] expected = {
            TokenTypes.BLOCK_COMMENT_BEGIN,
        };
        final InvalidJavadocPositionCheck check = new InvalidJavadocPositionCheck();
        final int[] actual = check.getRequiredTokens();

        assertWithMessage("Required tokens differ from expected")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testDefault() throws Exception {
        final String[] expected = {
            "7:9: " + getCheckMessage(MSG_KEY),
            "10:1: " + getCheckMessage(MSG_KEY),
            "13:1: " + getCheckMessage(MSG_KEY),
            "16:5: " + getCheckMessage(MSG_KEY),
            "21:5: " + getCheckMessage(MSG_KEY),
            "24:5: " + getCheckMessage(MSG_KEY),
            "34:9: " + getCheckMessage(MSG_KEY),
            "35:17: " + getCheckMessage(MSG_KEY),
            "36:17: " + getCheckMessage(MSG_KEY),
            "46:10: " + getCheckMessage(MSG_KEY),
            "47:19: " + getCheckMessage(MSG_KEY),
            "48:19: " + getCheckMessage(MSG_KEY),
            "49:21: " + getCheckMessage(MSG_KEY),
            "50:23: " + getCheckMessage(MSG_KEY),
            "51:23: " + getCheckMessage(MSG_KEY),
            "55:1: " + getCheckMessage(MSG_KEY),
            "60:7: " + getCheckMessage(MSG_KEY),
            "61:36: " + getCheckMessage(MSG_KEY),
            "64:9: " + getCheckMessage(MSG_KEY),
            "65:9: " + getCheckMessage(MSG_KEY),
            "66:9: " + getCheckMessage(MSG_KEY),
            "74:6: " + getCheckMessage(MSG_KEY),
            "77:24: " + getCheckMessage(MSG_KEY),
            "80:43: " + getCheckMessage(MSG_KEY),
            "83:69: " + getCheckMessage(MSG_KEY),
            "95:1: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputInvalidJavadocPosition.java"), expected);
    }

    @Test
    public void testPackageInfo() throws Exception {
        final String[] expected = {
            "7:1: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("package-info.java"), expected);
    }

    @Test
    public void testPackageInfoComment() throws Exception {
        final String[] expected = {
            "7:1: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("comment/package-info.java"), expected);
    }

    @Test
    public void testInvalidJavadocPositionOnCompactConstructors() throws Exception {
        final String[] expected = {
            "42:9: " + getCheckMessage(MSG_KEY),
            "54:9: " + getCheckMessage(MSG_KEY),
            "76:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getPath("InputInvalidJavadocPositionOnCompactConstructors.java"), expected);
    }

    @Test
    public void testInvalidJavadocPositionOnCompactConstructorsWithAnnotation() throws Exception {
        final String[] expected = {
            "48:9: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getPath("InputInvalidJavadocPositionOnCompactConstructorsWithAnnotation.java"),
                expected);
    }

    @Test
    public void testInvalidJavadocPositionOnRecordComponents() throws Exception {
        final String[] expected = {
            "83:17: " + getCheckMessage(MSG_KEY),
            "90:19: " + getCheckMessage(MSG_KEY),
            "99:13: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getPath("InputInvalidJavadocPositionOnRecordComponents.java"), expected);
    }

    @Test
    public void testInvalidJavadocPositionOnRecordComponentsWithAnnotation() throws Exception {
        final String[] expected = {
            "50:15: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getPath("InputInvalidJavadocPositionOnRecordComponentsWithAnnotation.java"),
                expected);
    }

    @Test
    public void testInvalidJavadocPositionCompactSourceFile() throws Exception {
        final String[] expected = {
            "42:1: " + getCheckMessage(MSG_KEY),
            "49:5: " + getCheckMessage(MSG_KEY),
            "66:9: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getNonCompilablePath("compact/InputInvalidJavadocPositionCompactSourceFile.java"),
            expected);
    }

    @Test
    public void testInvalidJavadocPositionCompactSourceFileImports() throws Exception {
        final String[] expected = {
            "10:1: " + getCheckMessage(MSG_KEY),
            "20:1: " + getCheckMessage(MSG_KEY),
            "28:1: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getNonCompilablePath("compact/InputInvalidJavadocPositionCompactImports.java"),
            expected);
    }

    @Test
    public void testInvalidJavadocPositionModuleInfo() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_KEY),
            "18:5: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getNonCompilablePath("module-info/module/module-info.java"), expected);
    }

    @Test
    public void testInvalidJavadocPositionOpenModuleInfo() throws Exception {
        final String[] expected = {
            "12:6: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getNonCompilablePath("module-info/open/module-info.java"), expected);
    }

    @Test
    public void testInvalidJavadocPositionAnnotatedModuleInfo() throws Exception {
        final String[] expected = {
            "13:1: " + getCheckMessage(MSG_KEY),
        };

        verifyWithInlineConfigParser(
            getNonCompilablePath("module-info/annotated/module-info.java"), expected);
    }

}
