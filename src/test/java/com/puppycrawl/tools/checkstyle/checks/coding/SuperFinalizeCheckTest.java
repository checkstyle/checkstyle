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

import static com.puppycrawl.tools.checkstyle.checks.coding.SuperFinalizeCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class SuperFinalizeCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/superfinalize";
    }

    @Test
    public void testIt() throws Exception {
        final String[] expected = {
            "34:17: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
            "41:17: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
            "84:20: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
        };
        verifyWithInlineConfigParser(
                getPath("InputSuperFinalizeVariations.java"), expected);
    }

    @Test
    public void testMethodReference() throws Exception {
        final String[] expected = {
            "23:20: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
        };
        verifyWithInlineConfigParser(
                getPath("InputSuperFinalizeMethodReference.java"), expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "13:13: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputSuperFinalizeCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testInnerStatic() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputSuperFinalizeInnerStatic.java"), expected);
    }

    @Test
    public void testLambdaAndCompactCtor() throws Exception {
        final String[] expected = {
            "36:24: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
            "68:24: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
            "85:24: " + getCheckMessage(MSG_KEY, "finalize", "super.finalize"),
        };
        verifyWithInlineConfigParser(
                getPath("InputSuperFinalizeLambdaAndCompactCtor.java"),
                expected);
    }

}
