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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.AbstractJavadocCheck.MSG_JAVADOC_PARSE_RULE_ERROR;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTagContinuationIndentationCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class JavadocTagContinuationIndentationCheckTest
        extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/javadoctagcontinuationindentation";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final JavadocTagContinuationIndentationCheck checkObj =
            new JavadocTagContinuationIndentationCheck();
        final int[] expected = {TokenTypes.BLOCK_COMMENT_BEGIN };
        assertWithMessage("Default required tokens are invalid")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testFp() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationGuavaFalsePositive.java"),
               expected);
    }

    @Test
    public void testCheck() throws Exception {
        final String[] expected = {
            "56: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentation.java"),
                expected);
    }

    @Test
    public void testCheckMethod456() throws Exception {
        final String[] expected = {
            "40: " + getCheckMessage(MSG_KEY, 4),
            "43: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationMethod456.java"),
                expected);
    }

    @Test
    public void testCheckInnerClass() throws Exception {
        final String[] expected = {
            "95: " + getCheckMessage(MSG_KEY, 4),
            "98: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationInnerClass.java"),
                expected);
    }

    @Test
    public void testCheckAnonymousClass() throws Exception {
        final String[] expected = {
            "20: " + getCheckMessage(MSG_KEY, 4),
            "22: " + getCheckMessage(MSG_KEY, 4),
            "87: " + getCheckMessage(MSG_KEY, 4),
            "90: " + getCheckMessage(MSG_KEY, 4),
            "92: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationAnonymousClass.java"),
                expected);
    }

    @Test
    public void testCheckOthers() throws Exception {
        final String[] expected = {
            "21: " + getCheckMessage(MSG_KEY, 4),
            "35: " + getCheckMessage(MSG_KEY, 4),
            "37: " + getCheckMessage(MSG_KEY, 4),
            "57: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationOthers.java"),
                expected);
    }

    @Test
    public void testCheckWithOffset3() throws Exception {
        final String[] expected = {
            "16: " + getCheckMessage(MSG_KEY, 3),
            "29: " + getCheckMessage(MSG_KEY, 3),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationOffset3.java"),
                expected);
    }

    @Test
    public void testCheckWithDescription() throws Exception {
        final String[] expected = {
            "19: " + getCheckMessage(MSG_KEY, 4),
            "20: " + getCheckMessage(MSG_KEY, 4),
            "21: " + getCheckMessage(MSG_KEY, 4),
            "53: " + getCheckMessage(MSG_KEY, 4),
            "55: " + getCheckMessage(MSG_KEY, 4),
            "56: " + getCheckMessage(MSG_KEY, 4),
            "76: " + getCheckMessage(MSG_KEY, 4),
            "77: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationDescription.java"),
                expected);
    }

    @Test
    public void testBlockTag() throws Exception {
        final String[] expected = {
            "21: " + getCheckMessage(MSG_KEY, 4),
            "31: " + getCheckMessage(MSG_KEY, 4),
            "40: " + getCheckMessage(MSG_KEY, 4),
            "57: " + getCheckMessage(MSG_KEY, 4),
            "67: " + getCheckMessage(MSG_KEY, 4),
            "68: " + getCheckMessage(MSG_KEY, 4),
            "95: " + getCheckMessage(MSG_KEY, 4),
            "96: " + getCheckMessage(MSG_KEY, 4),
            "97: " + getCheckMessage(MSG_KEY, 4),
            "98: " + getCheckMessage(MSG_KEY, 4),
            "99: " + getCheckMessage(MSG_KEY, 4),
            "100: " + getCheckMessage(MSG_KEY, 4),
            "101: " + getCheckMessage(MSG_KEY, 4),
            "102: " + getCheckMessage(MSG_KEY, 4),
            "103: " + getCheckMessage(MSG_KEY, 4),
            "104: " + getCheckMessage(MSG_KEY, 4),
            "105: " + getCheckMessage(MSG_KEY, 4),
            "106: " + getCheckMessage(MSG_KEY, 4),
            "107: " + getCheckMessage(MSG_KEY, 4),
            "108: " + getCheckMessage(MSG_KEY, 4),
            "113: " + getCheckMessage(MSG_KEY, 4),
            "114: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationBlockTag.java"),
                expected);
    }

    @Test
    public void testContinuationIndentation() throws Exception {
        final String[] expected = {
            "24: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentation1.java"),
                expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCheck1() throws Exception {
        final String[] expected = {
            "25: " + getCheckMessage(MSG_KEY, 4),
            "28: " + getCheckMessage(MSG_KEY, 4),
            "29: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationCheck1.java"),
                expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCheckHtml() throws Exception {
        final String[] expected = {
            "15: " + getCheckMessage(MSG_KEY, 4),
            "18: " + getCheckMessage(MSG_KEY, 4),
            "28: " + getCheckMessage(MSG_KEY, 4),
            "29: " + getCheckMessage(MSG_KEY, 4),
            "30: " + getCheckMessage(MSG_KEY, 4),
            "50: " + getCheckMessage(MSG_KEY, 4),
            "51: " + getCheckMessage(MSG_KEY, 4),
            "52: " + getCheckMessage(MSG_KEY, 4),
            "63: " + getCheckMessage(MSG_KEY, 4),
            "64: " + getCheckMessage(MSG_KEY, 4),
            "65: " + getCheckMessage(MSG_KEY, 4),
            "75: " + getCheckMessage(MSG_KEY, 4),
            "76: " + getCheckMessage(MSG_KEY, 4),
            "83: " + getCheckMessage(MSG_KEY, 4),
            "90: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationCheckHtml.java"),
                expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCheckPreTag() throws Exception {
        final String[] expected = {
            "91: " + getCheckMessage(MSG_KEY, 4),
            "101: " + getCheckMessage(MSG_KEY, 4),
            "102: " + getCheckMessage(MSG_KEY, 4),
            "103: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocTagContinuationIndentationPreTag.java"), expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCheckPreTag2() throws Exception {
        final String[] expected = {
            "32: " + getCheckMessage(MSG_KEY, 4),
            "33: " + getCheckMessage(MSG_KEY, 4),
            "34: " + getCheckMessage(MSG_KEY, 4),
            "35: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocTagContinuationIndentationPreTag2.java"), expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCheckPreTag2Two() throws Exception {
        final String[] expected = {
            "23: " + getCheckMessage(MSG_KEY, 4),
            "31: " + getCheckMessage(MSG_KEY, 4),
            "32: " + getCheckMessage(MSG_KEY, 4),
            "33: " + getCheckMessage(MSG_KEY, 4),
            "34: " + getCheckMessage(MSG_KEY, 4),
            "35: " + getCheckMessage(MSG_KEY, 4),
            "36: " + getCheckMessage(MSG_KEY, 4),
            "37: " + getCheckMessage(MSG_KEY, 4),
            "38: " + getCheckMessage(MSG_KEY, 4),
            "43: " + getCheckMessage(MSG_KEY, 4),
            "44: " + getCheckMessage(MSG_KEY, 4),
            "45: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocTagContinuationIndentationPreTag2Two.java"), expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCheckPreTag3() throws Exception {
        final String[] expected = {
            "34: " + getCheckMessage(MSG_KEY, 4),
            "35: " + getCheckMessage(MSG_KEY, 4),
            "36: " + getCheckMessage(MSG_KEY, 4),
            "37: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocTagContinuationIndentationPreTag3.java"), expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCompactSourceFileDefault()
            throws Exception {
        final String[] expected = {
            "17: " + getCheckMessage(MSG_KEY, 4),
        };
        verifyWithInlineConfigParser(
            getNonCompilablePath(
                "compact/InputJavadocTagContinuationIndentationCompactSourceFileDefault.java"),
            expected);
    }

    @Test
    public void testJavadocTagContinuationIndentationCompactSourceFileProperties()
            throws Exception {
        final String[] expected = {
            "17: " + getCheckMessage(MSG_KEY, 6),
        };
        verifyWithInlineConfigParser(
            getNonCompilablePath(
                "compact/InputJavadocTagContinuationIndentationCompactSourceFileProperties.java"),
            expected);
    }

    @Test
    public void testTagsWithoutArguments() throws Exception {
        final String[] expected = {
            "19: " + getCheckMessage(MSG_JAVADOC_PARSE_RULE_ERROR, 4,
                    "no viable alternative at input 'see'", "SEE_TAG"),
            "55: " + getCheckMessage(MSG_JAVADOC_PARSE_RULE_ERROR, 13,
                    "no viable alternative at input '}'", "REFERENCE"),
            "64: " + getCheckMessage(MSG_JAVADOC_PARSE_RULE_ERROR, 19,
                    "no viable alternative at input '}'", "REFERENCE"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationTagsWithoutArguments.java"),
                expected);
    }

    @Test
    public void testInvalidMemberReference() throws Exception {
        final String[] expected = {
            "13: " + getCheckMessage(MSG_JAVADOC_PARSE_RULE_ERROR, 52,
                    "no viable alternative at input '}'", "REFERENCE"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationInvalidMemberReference.java"),
                expected);
    }

    @Test
    public void testCustomTag() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationCustomTag.java"), expected);
    }

    @Test
    public void testInvalidInlineMethodReference() throws Exception {
        final String[] expected = {
            "16: " + getCheckMessage(MSG_JAVADOC_PARSE_RULE_ERROR, 10,
                    "no viable alternative at input 'java.util.List.add'", "REFERENCE"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTagContinuationIndentationInvalidInlineMethodReference.java"),
                expected);
    }

}
