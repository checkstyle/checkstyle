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

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractExamplesModuleTestSupport;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class WriteTagCheckExamplesTest extends AbstractExamplesModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/writetag";
    }

    @Test
    public void testExample1() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(getPath("Example1.java"), expected);
    }

    @Test
    public void testExample2() throws Exception {
        final String[] expected = {
            "18:1: " + getCheckMessage(WriteTagCheck.MSG_MISSING_TAG, "@since"),
        };

        verifyWithInlineConfigParser(getPath("Example2.java"), expected);
    }

    @Test
    public void testExample3() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(WriteTagCheck.MSG_MISSING_TAG, "@since"),
            "42:3: " + getCheckMessage(WriteTagCheck.MSG_MISSING_TAG, "@since"),
        };

        verifyWithInlineConfigParser(getPath("Example3.java"), expected);
    }

    @Test
    public void testExample4() throws Exception {
        final String pattern = "^[1-9\\.]+$";
        final String[] expected = {
            "22:1: " + getCheckMessage(WriteTagCheck.MSG_MISSING_TAG, "@since"),
            "26:6: " + getCheckMessage(WriteTagCheck.MSG_TAG_FORMAT, "@since", pattern),
            "38:6: " + getCheckMessage(WriteTagCheck.MSG_TAG_FORMAT, "@since", pattern),
            "43:3: " + getCheckMessage(WriteTagCheck.MSG_MISSING_TAG, "@since"),
        };

        verifyWithInlineConfigParser(getPath("Example4.java"), expected);
    }

}
