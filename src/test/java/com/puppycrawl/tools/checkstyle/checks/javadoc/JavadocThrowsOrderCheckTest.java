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

import static com.puppycrawl.tools.checkstyle.checks.javadoc.AbstractJavadocCheck.MSG_KEY_UNCLOSED_HTML_TAG;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class JavadocThrowsOrderCheckTest extends AbstractModuleTestSupport {

    private static final String MSG_KEY = JavadocThrowsOrderCheck.MSG_KEY;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/javadocthrowsorder";
    }

    @Test
    public void testCorrect() throws Exception {
        verifyWithInlineConfigParser(
                getPath("InputJavadocThrowsOrderCorrect.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testIncorrect() throws Exception {
        final String[] expected = {
            "19:8: " + getCheckMessage(MSG_KEY, "throws",
                    "IllegalArgumentException", "NullPointerException"),
            "29:8: " + getCheckMessage(MSG_KEY, "exception", "IOException",
                    "SecurityException"),
            "39:8: " + getCheckMessage(MSG_KEY, "throws",
                    "IllegalArgumentException", "NullPointerException"),
            "51:8: " + getCheckMessage(MSG_KEY, "throws", "AlphaException",
                    "ZebraException"),
            "52:8: " + getCheckMessage(MSG_KEY, "throws", "BetaException",
                    "ZebraException"),
        };

        verifyWithInlineConfigParser(
                getPath("InputJavadocThrowsOrderIncorrect.java"), expected);
    }

    @Test
    public void testNonTightHtml() throws Exception {
        final String[] expected = {
            "16: " + getCheckMessage(MSG_KEY_UNCLOSED_HTML_TAG, "p"),
            "19:8: " + getCheckMessage(MSG_KEY, "throws",
                    "IllegalArgumentException", "NullPointerException"),
        };

        verifyWithInlineConfigParser(
                getPath("InputJavadocThrowsOrderNonTightHtml.java"), expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "15:4: " + getCheckMessage(MSG_KEY, "throws", "AlphaException",
                    "ZebraException"),
        };
        verifyWithInlineConfigParser(getNonCompilablePath(
                "compact/InputJavadocThrowsOrderCompactDefault.java"),
                expected);
    }

}
