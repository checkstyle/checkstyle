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

import static com.puppycrawl.tools.checkstyle.checks.imports.ImportControlCheck.MSG_DISALLOWED;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;

public class PkgImportRuleTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/imports/pkgimportrule";
    }

    @Test
    public void testPkgImportRule() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.io.File"),
            "13:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.lang.reflect.Method"),
        };

        verifyWithInlineConfigParser(
                getPath("InputPkgImportRule.java"), expected);
    }

    @Test
    public void testPkgImportRuleExactMatch() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.io.File"),
            "13:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.util.zip.CRC32"),
        };

        verifyWithInlineConfigParser(
                getPath("InputPkgImportRuleExactMatch.java"), expected);
    }

    @Test
    public void testPkgImportRuleRegexpSimple() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.io.File"),
            "13:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.lang.reflect.Method"),
        };

        verifyWithInlineConfigParser(
                getPath("InputPkgImportRuleRegexpSimple.java"), expected);
    }

    @Test
    public void testPkgImportRuleExactMatchRegexpSimple() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.io.File"),
            "13:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.util.zip.CRC32"),
        };

        verifyWithInlineConfigParser(
                getPath("InputPkgImportRuleExactMatchRegexpSimple.java"), expected);
    }

    @Test
    public void testPkgImportRuleRegexp() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.io.File"),
            "13:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.lang.reflect.Method"),
        };

        verifyWithInlineConfigParser(
                getPath("InputPkgImportRuleRegexp.java"), expected);
    }

    @Test
    public void testPkgImportRuleNoRegexp() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.nio.Buffer"),
            "12:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.nio.file.Path"),
            "13:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.util.List"),
            "14:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.util.zip.CRC32"),
        };

        verifyWithInlineConfigParser(
                getPath("InputPkgImportRuleNoRegexp.java"), expected);
    }

    @Test
    public void testPkgImportRuleExactMatchRegexp() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.io.File"),
            "13:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.nio.file.Path"),
            "15:1: " + getCheckMessage(ImportControlCheck.class, MSG_DISALLOWED,
                "java.util.zip.CRC32"),
        };

        verifyWithInlineConfigParser(
                getPath("InputPkgImportRuleExactMatchRegexp.java"), expected);
    }

}
