///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2027 the original author or authors.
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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.AbstractJavadocCheck.MSG_KEY_UNCLOSED_HTML_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMissingWhitespaceAfterAsteriskCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.JavadocCommentsTokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class JavadocMissingWhitespaceAfterAsteriskCheckTest
    extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc"
                + "/javadocmissingwhitespaceafterasterisk";
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final JavadocMissingWhitespaceAfterAsteriskCheck checkObj =
                new JavadocMissingWhitespaceAfterAsteriskCheck();
        final int[] expected = {
            JavadocCommentsTokenTypes.JAVADOC_CONTENT,
            JavadocCommentsTokenTypes.LEADING_ASTERISK,
        };
        assertWithMessage("Default tokens are invalid")
            .that(checkObj.getAcceptableJavadocTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testGetRequiredJavadocTokens() {
        final JavadocMissingWhitespaceAfterAsteriskCheck checkObj =
                new JavadocMissingWhitespaceAfterAsteriskCheck();
        final int[] expected = {
            JavadocCommentsTokenTypes.JAVADOC_CONTENT,
            JavadocCommentsTokenTypes.LEADING_ASTERISK,
        };
        assertWithMessage("Default required tokens are invalid")
            .that(checkObj.getRequiredJavadocTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testValid() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputJavadocMissingWhitespaceAfterAsteriskValid.java"), expected);
    }

    @Test
    public void testValidWithTabCharacter() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputJavadocMissingWhitespaceAfterAsteriskValidWithTab.java"), expected);
    }

    @Test
    public void testInvalid() throws Exception {
        final String[] expected = {
            "11:4: " + getCheckMessage(MSG_KEY),
            "17:7: " + getCheckMessage(MSG_KEY),
            "23:11: " + getCheckMessage(MSG_KEY),
            "30:11: " + getCheckMessage(MSG_KEY),
            "35:13: " + getCheckMessage(MSG_KEY),
            "42:7: " + getCheckMessage(MSG_KEY),
            "48:7: " + getCheckMessage(MSG_KEY),
            "54:7: " + getCheckMessage(MSG_KEY),
            "61:7: " + getCheckMessage(MSG_KEY),
            "63:7: " + getCheckMessage(MSG_KEY),
            "68:8: " + getCheckMessage(MSG_KEY),
            "72:8: " + getCheckMessage(MSG_KEY),
            "76:10: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMissingWhitespaceAfterAsteriskInvalid.java"), expected);
    }

    @Test
    public void testNonTightHtmlViolation() throws Exception {
        final String[] expected = {
            "12:4: " + getCheckMessage(MSG_KEY),
            "13: " + getCheckMessage(MSG_KEY_UNCLOSED_HTML_TAG, "p"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMissingWhitespaceAfterAsteriskNonTightHtml.java"), expected);
    }

    @Test
    public void testNonTightHtmlDefault() throws Exception {
        final String[] expected = {
            "11:4: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMissingWhitespaceAfterAsteriskNonTightHtmlDefault.java"),
                expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "11:4: " + getCheckMessage(MSG_KEY),
            "26:3: " + getCheckMessage(MSG_KEY),
            "32:7: " + getCheckMessage(MSG_KEY),
            "42:7: " + getCheckMessage(MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputJavadocMissingWhitespaceAfterAsteriskCompactSourceFile.java"),
                expected);
    }

}
