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

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.coding.IllegalTokenTextCheck.MSG_KEY;

import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

public class IllegalTokenTextCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/illegaltokentext";
    }

    @Test
    public void testIllegalTokenTextCheckDefaultCaseSensitive()
            throws Exception {
        final String[] expected = {
            "34:28: " + getCheckMessage(MSG_KEY, "a href"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextCheckDefaultCaseSensitive.java"), expected);
    }

    @Test
    public void testIllegalTokenTextCheckCaseInSensitive()
            throws Exception {
        final String[] expected = {
            "35:28: " + getCheckMessage(MSG_KEY, "a href"),
            "37:32: " + getCheckMessage(MSG_KEY, "a href"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextCheckCaseInSensitive.java"), expected);
    }

    @Test
    public void testIllegalTokenTextCheckCustomMessageInStringLiteral()
            throws Exception {

        final String[] expected = {
            "34:28: " + "My custom message",
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextCheckCustomMessageInStringLiteral.java"), expected);
    }

    @Test
    public void testIllegalTokenTextCheckNullMessageInStringLiteral()
            throws Exception {

        final String[] expected = {
            "34:28: " + getCheckMessage(MSG_KEY, "a href"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextCheckNullMessageInStringLiteral.java"), expected);
    }

    @Test
    public void testIllegalTokenTextTextBlocks() throws Exception {

        final String[] expected = {
            "16:28: " + getCheckMessage(MSG_KEY, "a href"),
            "19:32: " + getCheckMessage(MSG_KEY, "a href"),
            "31:37: " + getCheckMessage(MSG_KEY, "a href"),
            "36:37: " + getCheckMessage(MSG_KEY, "a href"),
            "43:54: " + getCheckMessage(MSG_KEY, "a href"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextTextBlocks.java"), expected);
    }

    @Test
    public void testIllegalTokenTextTextBlocksQuotes() throws Exception {

        final String[] expected = {
            "16:28: " + getCheckMessage(MSG_KEY, "\""),
            "18:33: " + getCheckMessage(MSG_KEY, "\""),
            "20:32: " + getCheckMessage(MSG_KEY, "\""),
            "22:36: " + getCheckMessage(MSG_KEY, "\""),
            "32:37: " + getCheckMessage(MSG_KEY, "\""),
            "37:37: " + getCheckMessage(MSG_KEY, "\""),
            "44:42: " + getCheckMessage(MSG_KEY, "\""),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextTextBlocksQuotes.java"), expected);
    }

    @Test
    public void testTokensNotNull() {
        final IllegalTokenTextCheck check = new IllegalTokenTextCheck();
        assertWithMessage("Acceptable tokens should not be null")
            .that(check.getAcceptableTokens())
            .isNotNull();
        assertWithMessage("Default tokens should not be null")
            .that(check.getDefaultTokens())
            .isNotNull();
        assertWithMessage("Required tokens should not be null")
            .that(check.getRequiredTokens())
            .isNotNull();
        assertWithMessage("Comments are also TokenType token")
                .that(check.isCommentNodesRequired())
                .isTrue();
    }

    @Test
    public void testIllegalTokenTextCheckCommentToken()
            throws Exception {

        final String[] expected = {
            "1:3: " + getCheckMessage(MSG_KEY, "a href"),
            "45:28: " + getCheckMessage(MSG_KEY, "a href"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextCheckCommentToken.java"), expected);
    }

    /**
     * Verifies that the format keeps the ignore case flag whatever the setter order. A verify
     * method is not used, as the compiled pattern is read through reflection.
     */
    @Test
    public void testOrderOfProperties() {
        // pure class must be used as configuration doesn't guarantee order of
        // attributes
        final IllegalTokenTextCheck check = new IllegalTokenTextCheck();
        check.setFormat("test");
        check.setIgnoreCase(true);
        final Pattern actual = TestUtil.getInternalState(check, "format", Pattern.class);
        assertWithMessage("should match")
            .that(actual.flags())
            .isEqualTo(Pattern.CASE_INSENSITIVE);
        assertWithMessage("should match")
            .that(actual.pattern())
            .isEqualTo("test");
    }

    /**
     * Verifies that the acceptable tokens are exactly the tokens with variable text. A verify
     * method is not used, as this compares the token lists of the check and of {@code TokenTypes}
     * directly.
     */
    @Test
    public void testAcceptableTokensMakeSense() {
        final int expectedTokenTypesTotalNumber = 203;
        assertWithMessage("Total number of TokenTypes has changed, acceptable tokens in"
                + " IllegalTokenTextCheck need to be reconsidered.")
            .that(TokenUtil.getTokenTypesTotalNumber())
            .isEqualTo(expectedTokenTypesTotalNumber);

        final IllegalTokenTextCheck check = new IllegalTokenTextCheck();
        final int[] allowedTokens = check.getAcceptableTokens();
        final List<Integer> tokenTypesWithMutableText = List.of(
            TokenTypes.NUM_DOUBLE,
            TokenTypes.NUM_FLOAT,
            TokenTypes.NUM_INT,
            TokenTypes.NUM_LONG,
            TokenTypes.IDENT,
            TokenTypes.COMMENT_CONTENT,
            TokenTypes.STRING_LITERAL,
            TokenTypes.CHAR_LITERAL,
            TokenTypes.TEXT_BLOCK_CONTENT
        );
        for (int tokenType : allowedTokens) {
            assertWithMessage("%s should not be allowed in this check as its text is a constant"
                    + " (IllegalTokenCheck should be used for such cases).",
                    TokenUtil.getTokenName(tokenType))
                            .that(tokenTypesWithMutableText)
                            .contains(tokenType);
        }
    }

    @Test
    public void testDefaultFormat() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputIllegalTokenTextDefaultFormat.java"), expected);
    }

    @Test
    public void testIllegalTokenTextCompactSourceFileDefault() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputIllegalTokenTextCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testIllegalTokenTextCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "13:16: " + "Do not use forbidden text",
            "21:12: " + "Do not use forbidden text",
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputIllegalTokenTextCompactSourceFileProperties.java"),
                expected);
    }

}
