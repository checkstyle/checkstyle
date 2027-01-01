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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMissingLeadingAsteriskCheck.MSG_MISSING_ASTERISK;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.JavadocCommentsTokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class JavadocMissingLeadingAsteriskCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/javadocmissingleadingasterisk";
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final JavadocMissingLeadingAsteriskCheck checkObj =
            new JavadocMissingLeadingAsteriskCheck();
        final int[] expected = {
            JavadocCommentsTokenTypes.NEWLINE,
        };
        assertWithMessage("Default acceptable tokens are invalid")
            .that(checkObj.getAcceptableJavadocTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testCorrect() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMissingLeadingAsteriskCorrect.java"), expected);
    }

    @Test
    public void testIncorrect() throws Exception {
        final String[] expected = {
            "13:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "19:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "27:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "34:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "40:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "41:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "47:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "53:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "61:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "73:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "74:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "75:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMissingLeadingAsteriskIncorrect.java"), expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "28:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "34:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
            "46:1: " + getCheckMessage(MSG_MISSING_ASTERISK),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputJavadocMissingLeadingAsteriskCompactSourceFile.java"),
                expected);
    }

}
