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

package com.puppycrawl.tools.checkstyle.checks.imports;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck.MSG_DUPLICATE;
import static com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck.MSG_LANG;
import static com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck.MSG_SAME;
import static com.puppycrawl.tools.checkstyle.checks.imports.RedundantImportCheck.MSG_WILDCARD_OVERLAP;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class RedundantImportCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/imports/redundantimport";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final RedundantImportCheck checkObj = new RedundantImportCheck();
        final int[] expected = {
            TokenTypes.IMPORT,
            TokenTypes.STATIC_IMPORT,
            TokenTypes.PACKAGE_DEF,
            TokenTypes.MODULE_IMPORT,
        };
        assertWithMessage("Default required tokens are invalid")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testStateIsClearedOnBeginTree1()
            throws Exception {
        final String inputWithWarnings = getPath("InputRedundantImportCheckClearState.java");
        final String inputWithoutWarnings = getPath("InputRedundantImportWithoutWarnings.java");
        final List<String> expectedFirstInput = Arrays.asList(
            "10:1: " + getCheckMessage(MSG_DUPLICATE, 9, "java.util.Arrays.asList"),
            "13:1: " + getCheckMessage(MSG_DUPLICATE, 12, "java.util.List")
        );
        final List<String> expectedSecondInput = Arrays.asList(CommonUtil.EMPTY_STRING_ARRAY);
        verifyWithInlineConfigParser(
                inputWithWarnings, inputWithoutWarnings,
                expectedFirstInput, expectedSecondInput);
    }

    @Test
    public void testWithChecker()
            throws Exception {
        final String[] expected = {
            "9:1: " + getCheckMessage(MSG_SAME,
                "com.puppycrawl.tools.checkstyle.checks.imports.redundantimport.*"),
            "10:1: " + getCheckMessage(MSG_SAME,
                "com.puppycrawl.tools.checkstyle.checks.imports.redundantimport."
                        + "InputRedundantImportBug"),
            "12:1: " + getCheckMessage(MSG_LANG, "java.lang.*"),
            "13:1: " + getCheckMessage(MSG_LANG, "java.lang.String"),
            "16:1: " + getCheckMessage(MSG_DUPLICATE, 15, "java.util.List"),
            "28:1: " + getCheckMessage(MSG_DUPLICATE, 27, "javax.swing.WindowConstants.*"),
        };
        verifyWithInlineConfigParser(
                getPath("InputRedundantImportWithChecker.java"), expected);
    }

    @Test
    public void testUnnamedPackage()
            throws Exception {
        final String[] expected = {
            "10:1: " + getCheckMessage(MSG_DUPLICATE, 9, "java.util.List"),
            "12:1: " + getCheckMessage(MSG_LANG, "java.lang.String"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputRedundantImport_UnnamedPackage.java"),
            expected);
    }

    @Test
    public void testWildcardOverlap() throws Exception {
        final List<String> expected = List.of(
            "9:1: " + getCheckMessage(MSG_WILDCARD_OVERLAP, "java.util.List", "java.util.*"),
            "11:1: " + getCheckMessage(MSG_WILDCARD_OVERLAP, "java.util.ArrayList", "java.util.*"));
        verifyWithInlineConfigParser(getPath("InputRedundantImportWildcardOverlap.java"),
                getPath("InputRedundantImportWildcardOverlapSecondFile.java"), expected, List.of());
    }

    @Test
    public void testRedundantImportCompactSourceFile() throws Exception {
        final String[] expected = {
            "9:1: " + getCheckMessage(MSG_LANG, "java.lang.*"),
            "10:1: " + getCheckMessage(MSG_LANG, "java.lang.String"),
            "12:1: " + getCheckMessage(MSG_DUPLICATE, 11, "java.util.List"),
            "14:1: " + getCheckMessage(MSG_DUPLICATE, 13, "java.util.Arrays.asList"),
            "16:1: " + getCheckMessage(MSG_DUPLICATE, 15, "java.base"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputRedundantImportCompactSourceFile.java"),
                expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final RedundantImportCheck testCheckObject =
                new RedundantImportCheck();
        final int[] actual = testCheckObject.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.IMPORT,
            TokenTypes.STATIC_IMPORT,
            TokenTypes.PACKAGE_DEF,
            TokenTypes.MODULE_IMPORT,
        };

        assertWithMessage("Default acceptable tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testBeginTreePackage() throws Exception {
        final String file1 = getPath("InputRedundantImportCheckClearState.java");
        final String file2 = getPath("InputRedundantImportWithoutPackage.java");
        final List<String> expectedFirstInput = Arrays.asList(
            "10:1: " + getCheckMessage(MSG_DUPLICATE, 9, "java.util.Arrays.asList"),
            "13:1: " + getCheckMessage(MSG_DUPLICATE, 12, "java.util.List")
        );
        final List<String> expectedSecondInput = Arrays.asList(
            "9:1: " + getCheckMessage(MSG_LANG, "java.lang.*"),
            "10:1: " + getCheckMessage(MSG_LANG, "java.lang.String")
        );
        verifyWithInlineConfigParser(file1, file2, expectedFirstInput, expectedSecondInput);
    }

    @Test
    public void testModuleImportBuiltInModules() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(MSG_DUPLICATE, 10, "java.base"),
            "13:1: " + getCheckMessage(MSG_DUPLICATE, 12, "java.logging"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputRedundantImportBuiltInModules.java"), expected);
    }

    @Test
    public void testModuleImportCustomModules() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(MSG_DUPLICATE, 10, "moduleA"),
            "13:1: " + getCheckMessage(MSG_DUPLICATE, 12, "moduleB"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputRedundantImportCustomModules.java"), expected);
    }

}
