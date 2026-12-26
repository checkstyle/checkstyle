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

import static com.puppycrawl.tools.checkstyle.checks.whitespace.WhitespaceAfterCheck.MSG_SINGLE_SPACE;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.WhitespaceAfterCheck.MSG_WS_NOT_FOLLOWED;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractExamplesModuleTestSupport;

public class WhitespaceAfterExamplesTest extends AbstractExamplesModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/whitespace/whitespaceafter";
    }

    @Test
    public void testExample1() throws Exception {
        final String[] expected = {
            "18:12: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, ";"),
            "21:23: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "if"),
            "24:13: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, ","),
            "27:5: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "for"),
            "30:5: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "try"),
            "33:12: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "catch"),
            "39:5: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "return"),
            "44:21: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "yield"),
        };

        verifyWithInlineConfigParser(getPath("Example1.java"), expected);
    }

    @Test
    public void testExample2() throws Exception {
        final String[] expected = {
            "20:12: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, ";"),
            "26:13: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, ","),
        };

        verifyWithInlineConfigParser(getPath("Example2.java"), expected);
    }

    @Test
    public void testExample3() throws Exception {
        final String[] expected = {
            "20:12: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, ";"),
            "23:23: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "if"),
            "25:13: " + getCheckMessage(MSG_SINGLE_SPACE),
            "26:13: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, ","),
            "29:5: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "for"),
            "32:5: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "try"),
            "35:12: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "catch"),
            "41:5: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "return"),
            "46:21: " + getCheckMessage(MSG_WS_NOT_FOLLOWED, "yield"),
        };

        verifyWithInlineConfigParser(getPath("Example3.java"), expected);
    }

}
