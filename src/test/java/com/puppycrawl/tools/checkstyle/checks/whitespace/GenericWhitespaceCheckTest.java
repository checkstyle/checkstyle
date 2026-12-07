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

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.GenericWhitespaceCheck.MSG_WS_FOLLOWED;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.GenericWhitespaceCheck.MSG_WS_ILLEGAL_FOLLOW;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.GenericWhitespaceCheck.MSG_WS_NOT_PRECEDED;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.GenericWhitespaceCheck.MSG_WS_PRECEDED;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.antlr.v4.runtime.CommonToken;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class GenericWhitespaceCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/whitespace/genericwhitespace";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final GenericWhitespaceCheck checkObj = new GenericWhitespaceCheck();
        final int[] expected = {
            TokenTypes.GENERIC_START,
            TokenTypes.GENERIC_END,
        };
        assertWithMessage("Default required tokens are invalid")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testMultipleViolations() throws Exception {
        final String[] expected = {
            "18:14: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "18:14: " + getCheckMessage(MSG_WS_FOLLOWED, "<"),
            "18:24: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "18:44: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "18:44: " + getCheckMessage(MSG_WS_FOLLOWED, "<"),
            "18:54: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "18:54: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "19:14: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "19:14: " + getCheckMessage(MSG_WS_FOLLOWED, "<"),
            "19:21: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "19:21: " + getCheckMessage(MSG_WS_FOLLOWED, "<"),
            "19:31: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "19:31: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "19:33: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "19:53: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "19:53: " + getCheckMessage(MSG_WS_FOLLOWED, "<"),
            "19:60: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "19:60: " + getCheckMessage(MSG_WS_FOLLOWED, "<"),
            "19:70: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "19:70: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "19:72: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "19:72: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceMultipleViolations.java"), expected);
    }

    @Test
    public void testDefault() throws Exception {
        final String[] expected = {
            "29:18: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "<"),
            "29:20: " + getCheckMessage(MSG_WS_ILLEGAL_FOLLOW, ">"),
            "44:22: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "44:29: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "65:35: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "&"),
            "68:35: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "86:28: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "<"),
            "87:34: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "88:34: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "<"),
            "88:41: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "94:26: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "<"),
            "95:35: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "96:35: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "<"),
            "96:42: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceDefault.java"), expected);
    }

    @Test
    public void testAtTheStartOfTheLine() throws Exception {
        final String[] expected = {
            "16:2: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "18:2: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceAtStartOfTheLine.java"), expected);
    }

    @Test
    public void testNestedGeneric() throws Exception {
        final String[] expected = {
            "17:1: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "&"),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceNested.java"), expected);
    }

    @Test
    public void testList() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceList.java"), expected);
    }

    @Test
    public void testInnerClass() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceInnerClass.java"), expected);
    }

    @Test
    public void testMethodReferences() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceMethodRef1.java"), expected);
    }

    @Test
    public void testMethodReferences2() throws Exception {
        final String[] expected = {
            "16:37: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceMethodRef2.java"), expected);
    }

    @Test
    public void testGenericEndsTheLine() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceEndsTheLine.java"), expected);
    }

    @Test
    public void testGenericWhitespaceWithEmoji() throws Exception {
        final String[] expected = {
            "35:2: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "40:35: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "40:42: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "47:28: " + getCheckMessage(MSG_WS_NOT_PRECEDED, '<'),
            "48:53: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceWithEmoji.java"), expected);
    }

    @Test
    public void testBeforeCtorInvocation() throws Exception {
        final String[] expected = {
            "17:31: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "19:56: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "19:56: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "24:25: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "27:36: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "31:35: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "31:35: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "31:47: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "31:47: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "38:34: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "39:47: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "40:28: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "40:48: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "47:41: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "50:47: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "52:44: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceBeforeCtorInvocation.java"), expected);
    }

    @Test
    public void testAfterNew() throws Exception {
        final String[] expected = {
            "17:30: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "21:12: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "21:12: " + getCheckMessage(MSG_WS_NOT_PRECEDED, '<'),
            "21:23: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "21:23: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "28:22: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "33:31: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "33:31: " + getCheckMessage(MSG_WS_NOT_PRECEDED, '<'),
            "33:40: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "33:40: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "41:28: " + getCheckMessage(MSG_WS_NOT_PRECEDED, '<'),
            "41:36: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "41:56: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "41:61: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "41:63: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "41:65: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "41:66: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "41:85: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "41:92: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceAfterNew.java"), expected);
    }

    @Test
    public void testBeforeRecordHeader() throws Exception {
        final String[] expected = {
            "17:20: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "18:20: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "18:20: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "18:24: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "18:24: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "30:27: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "30:38: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "30:80: " + getCheckMessage(MSG_WS_ILLEGAL_FOLLOW, '>'),
            "36:38: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "43:44: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "43:69: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "49:21: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "49:64: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "49:66: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "56:63: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "56:80: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "62:36: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "62:61: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "67:49: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "73:26: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "73:51: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "73:64: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "80:26: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "80:34: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "80:55: " + getCheckMessage(MSG_WS_ILLEGAL_FOLLOW, '>'),
            "91:25: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "91:44: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "91:47: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "91:61: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "91:71: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "91:73: " + getCheckMessage(MSG_WS_PRECEDED, '>'),
            "101:25: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "101:58: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "108:25: " + getCheckMessage(MSG_WS_PRECEDED, '<'),
            "108:32: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
            "108:46: " + getCheckMessage(MSG_WS_FOLLOWED, '<'),
            "108:63: " + getCheckMessage(MSG_WS_FOLLOWED, '>'),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceBeforeRecordHeader.java"),
                expected);
    }

    /**
     * Checks if the private field {@code depth} is properly cleared during the
     * start of processing the next file in the check.
     *
     * @throws Exception if there is an error.
     */
    @Test
    public void testClearState() throws Exception {
        final GenericWhitespaceCheck check = new GenericWhitespaceCheck();
        final FileText fileText = new FileText(
                new File(getPath("InputGenericWhitespaceDefault.java")),
                StandardCharsets.UTF_8.name());
        check.setFileContents(new FileContents(fileText));
        final DetailAST root = JavaParser.parseFileText(fileText,
                JavaParser.Options.WITHOUT_COMMENTS);
        final Optional<DetailAST> genericStart = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.GENERIC_START);

        assertWithMessage("Ast should contain GENERIC_START")
                .that(genericStart.isPresent())
                .isTrue();
        assertWithMessage("State is not cleared on beginTree")
                .that(
                    TestUtil.isStatefulFieldClearedDuringBeginTree(check,
                            genericStart.orElseThrow(), "depth",
                            depth -> ((Number) depth).intValue() == 0))
                .isTrue();
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final GenericWhitespaceCheck genericWhitespaceCheckObj = new GenericWhitespaceCheck();
        final int[] actual = genericWhitespaceCheckObj.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.GENERIC_START,
            TokenTypes.GENERIC_END,
        };
        assertWithMessage("Default acceptable tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testWrongTokenType() {
        final GenericWhitespaceCheck genericWhitespaceCheckObj = new GenericWhitespaceCheck();
        final DetailAstImpl ast = new DetailAstImpl();
        ast.initialize(new CommonToken(TokenTypes.INTERFACE_DEF, "interface"));
        final IllegalArgumentException exc =
            getExpectedThrowable(IllegalArgumentException.class, () -> {
                genericWhitespaceCheckObj.visitToken(ast);
            });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Unknown type interface[0x-1]");
    }

    @Test
    public void testTabAndMissingSpace() throws Exception {
        final String[] expected = {
            "14:16: " + getCheckMessage(MSG_WS_ILLEGAL_FOLLOW, '>'),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespace.java"),
                expected);
    }

    @Test
    public void testGenericWhitespaceCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "17:27: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "&"),
            "24:7: " + getCheckMessage(MSG_WS_NOT_PRECEDED, "<"),
            "24:9: " + getCheckMessage(MSG_WS_ILLEGAL_FOLLOW, ">"),
            "35:10: " + getCheckMessage(MSG_WS_PRECEDED, "<"),
            "36:9: " + getCheckMessage(MSG_WS_FOLLOWED, "<"),
            "37:17: " + getCheckMessage(MSG_WS_PRECEDED, ">"),
            "38:16: " + getCheckMessage(MSG_WS_ILLEGAL_FOLLOW, ">"),
            "39:49: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputGenericWhitespaceCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testParameterizedRecordPattern() throws Exception {
        final String[] expected = {
            "22:36: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
            "33:42: " + getCheckMessage(MSG_WS_FOLLOWED, ">"),
        };
        verifyWithInlineConfigParser(
                getPath("InputGenericWhitespaceParameterizedRecordPattern.java"),
                expected);
    }

}
