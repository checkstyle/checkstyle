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

package com.puppycrawl.tools.checkstyle.checks.blocks;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.blocks.RightCurlyCheck.MSG_KEY_LINE_ALONE;
import static com.puppycrawl.tools.checkstyle.checks.blocks.RightCurlyCheck.MSG_KEY_LINE_BREAK_BEFORE;
import static com.puppycrawl.tools.checkstyle.checks.blocks.RightCurlyCheck.MSG_KEY_LINE_SAME;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class RightCurlyCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/blocks/rightcurly";
    }

    /**
     * Verifies {@code valueOf} of the {@code RightCurlyOption} enum directly. This covers the
     * method javac generates for the enum, which jacoco reports as uncovered otherwise. A verify
     * method is not used, as no check runs over a file in this test.
     */
    @Test
    public void testRightCurlyOptionValueOf() {
        final RightCurlyOption option = RightCurlyOption.valueOf("ALONE");
        assertWithMessage("Invalid valueOf result")
            .that(option)
            .isEqualTo(RightCurlyOption.ALONE);
    }

    @Test
    public void testDefault() throws Exception {
        final String[] expected = {
            "25:17: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 17),
            "28:17: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 17),
            "40:13: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 13),
            "44:13: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 13),
            "93:27: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 27),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestDefault.java"), expected);
    }

    @Test
    public void testSame() throws Exception {
        final String[] expected = {
            "26:17: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 17),
            "29:17: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 17),
            "41:13: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 13),
            "45:13: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 13),
            "87:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "94:27: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 27),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestSame.java"), expected);
    }

    @Test
    public void testSameOther() throws Exception {
        final String[] expected = {
            "44:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "45:41: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 41),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestSameOther.java"), expected);
    }

    @Test
    public void testSameOmitOneLiners() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSameOmitOneLiners.java"), expected);
    }

    @Test
    public void testSameDoesNotComplainForNonMultilineConstructs() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSame.java"), expected);
    }

    @Test
    public void testAlone() throws Exception {
        final String[] expected = {
            "57:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "94:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "98:41: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 41),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestAlone.java"), expected);
    }

    @Test
    public void testAloneOther() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "31:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "33:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "34:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "39:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "44:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "45:53: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 53),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestAloneOther.java"), expected);
    }

    @Test
    public void testNewLine() throws Exception {
        final String[] expected = {
            "86:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestNewLine.java"), expected);
    }

    @Test
    public void testNewLineClasses() throws Exception {
        final String[] expected = {
            "21:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "21:6: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 6),
            "35:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "35:6: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 6),
            "52:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "52:6: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 6),
            "63:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "68:41: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 41),
            "71:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "73:39: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 39),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestNewLineClasses.java"), expected);
    }

    @Test
    public void testNewLineOther() throws Exception {
        final String[] expected = {
            "52:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "57:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "60:39: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 39),
            "66:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "66:10: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 10),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestNewLineOther.java"), expected);
    }

    @Test
    public void testShouldStartLine2() throws Exception {
        final String[] expected = {
            "86:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestShouldStartLine2.java"), expected);
    }

    @Test
    public void testShouldStartLine2Classes() throws Exception {
        final String[] expected = {
            "21:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "21:6: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 6),
            "35:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "35:6: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 6),
            "52:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "52:6: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 6),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestShouldStartLine2Classes.java"), expected);
    }

    @Test
    public void testShouldStartLine2Other() throws Exception {
        final String[] expected = {
            "52:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "57:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "66:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "66:10: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 10),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyLeftTestShouldStartLine2Other.java"), expected);
    }

    @Test
    public void testForceLineBreakBefore() throws Exception {
        final String[] expected = {
            "38:43: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 43),
            "41:17: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 17),
            "44:71: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 71),
            "46:38: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 38),
            "50:25: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 25),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestForceLineBreakBefore.java"), expected);
    }

    @Test
    public void testForceLineBreakBefore2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestForceLineBreakBefore2.java"), expected);
    }

    @Test
    public void testNullPointerException() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestNullPointerException.java"), expected);
    }

    @Test
    public void testWithAnnotations() throws Exception {
        final String[] expected = {
            "18:77: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 77),
            "21:65: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 65),
            "32:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "36:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "39:35: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 35),
            "42:36: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 36),
            "48:73: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 73),
            "50:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "55:66: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 66),
            "58:96: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 96),
            "61:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "64:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "67:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "71:38: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 38),
            "72:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "78:62: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 62),
            "87:28: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 28),
            "89:21: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 21),
            "91:20: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 20),
            "93:14: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 14),
            "104:26: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 26),
            "105:20: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 20),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestWithAnnotations.java"), expected);
    }

    @Test
    public void testWithAnnotationsMethods() throws Exception {
        final String[] expected = {
            "21:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "21:38: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 38),
            "28:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "28:38: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 38),
            "35:40: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 40),
            "35:88: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 88),
            "40:18: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 18),
            "44:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "47:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "49:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "53:77: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 77),
            "62:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "64:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "64:33: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 33),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestWithAnnotationsMethods.java"), expected);
    }

    @Test
    public void testWithAnnotationsDoubleBrace() throws Exception {
        final String[] expected = {
            "24:75: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 75),
            "25:58: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 58),
            "25:74: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 74),
            "29:58: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 58),
            "31:58: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 58),
            "31:73: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 73),
            "39:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "45:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "59:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "66:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "66:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestWithAnnotationsDoubleBrace.java"), expected);
    }

    @Test
    public void testWithAnnotationsOther() throws Exception {
        final String[] expected = {
            "18:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "18:10: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 10),
            "25:54: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 54),
            "25:55: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 55),
            "31:75: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 75),
            "31:76: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 76),
            "31:77: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 77),
            "39:76: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 76),
            "47:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "51:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "54:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "56:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "59:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "62:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "65:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "68:39: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 39),
            "70:56: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 56),
            "73:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "83:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "85:40: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 40),
            "89:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "92:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "94:61: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 61),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestWithAnnotationsOther.java"), expected);
    }

    @Test
    public void testAloneOrSingleLine() throws Exception {
        final String[] expected = {
            "70:26: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 26),
            "84:42: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 42),
            "87:18: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 18),
            "95:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestAloneOrSingleline.java"), expected);
    }

    @Test
    public void testAloneOrSingleLineDoubleBrace() throws Exception {
        final String[] expected = {
            "16:77: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 77),
            "24:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "26:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "37:75: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 75),
            "41:77: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 77),
            "41:93: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 93),
            "43:77: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 77),
            "47:64: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 64),
            "47:80: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 80),
            "53:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "59:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "72:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "78:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "78:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestAloneOrSinglelineDoubleBrace.java"), expected);
    }

    @Test
    public void testAloneOrSingleLineOther() throws Exception {
        final String[] expected = {
            "18:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "18:10: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 10),
            "25:54: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 54),
            "25:55: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 55),
            "31:75: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 75),
            "31:76: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 76),
            "31:77: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 77),
            "47:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "53:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "56:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "59:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "65:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "67:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "69:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "70:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "75:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "80:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "81:39: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 39),
            "89:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "101:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "107:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "107:38: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 38),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestAloneOrSinglelineOther.java"), expected);
    }

    @Test
    public void testAloneOrSingleLineTryCatchBlock() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestAloneOrSinglelineTryCatchBlock.java"), expected);
    }

    @Test
    public void testCatchWithoutFinally() throws Exception {
        final String[] expected = {
            "19:9: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 9),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestWithoutFinally.java"), expected);
    }

    @Test
    public void testSingleLineClass() throws Exception {
        final String[] expected = {
            "29:56: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 56),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSingleLineClass.java"), expected);
    }

    @Test
    public void testInvalidOption() {

        final CheckstyleException exc = getExpectedThrowable(CheckstyleException.class,
                () -> {
                    final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
                    verifyWithInlineConfigParser(
                            getPath("InputRightCurlyTestInvalidOption.java"), expected);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("cannot initialize module com.puppycrawl.tools.checkstyle.TreeWalker");
        assertWithMessage("Invalid exception message")
            .that(exc.getCause().getMessage())
            .isEqualTo("cannot initialize module com.puppycrawl.tools.checkstyle.checks."
                + "blocks.RightCurlyCheck");
    }

    @Test
    public void testRightCurlySameAndLiteralDo() throws Exception {
        final String[] expected = {
            "70:9: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 9),
            "75:13: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 13),
            "91:9: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 9),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSameAndLiteralDo.java"), expected);
    }

    @Test
    public void testTryWithResourceSame() throws Exception {
        final String[] expected = {
            "19:9: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 9),
            "33:67: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 67),
            "44:15: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 15),
            "46:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestTryWithResourceSame.java"), expected);
    }

    @Test
    public void testTryWithResourceAlone() throws Exception {
        final String[] expected = {
            "27:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "33:67: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 67),
            "34:35: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 35),
            "37:64: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 64),
            "37:92: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 92),
            "47:67: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 67),
            "49:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "51:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestTryWithResourceAlone.java"), expected);
    }

    @Test
    public void testTryWithResourceAloneSingle() throws Exception {
        final String[] expected = {
            "27:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "43:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "45:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTryWithResourceAloneSingle.java"), expected);
    }

    @Test
    public void testBracePolicyAloneAndSinglelineIfBlocks() throws Exception {
        final String[] expected = {
            "13:32: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 32),
            "15:45: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 45),
            "15:47: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 47),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSinglelineIfBlocks.java"), expected);
    }

    @Test
    public void testRightCurlyIsAloneLambda() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestIsAloneLambda.java"), expected);
    }

    @Test
    public void testRightCurlyIsAloneOrSinglelineLambda() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestIsAloneOrSinglelineLambda.java"), expected);
    }

    @Test
    public void testRightCurlyIsSameLambda() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestIsSameLambda.java"), expected);
    }

    @Test
    public void testOptionAlone() throws Exception {
        final String[] expected = {
            "16:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "17:21: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 21),
            "21:26: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 26),
            "30:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "47:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "51:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "54:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "56:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "58:17: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 17),
            "60:53: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 53),
            "62:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "62:52: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 52),
            "78:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "78:11: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 11),
            "85:39: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 39),
            "87:56: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 56),
            "90:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "102:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "105:39: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 39),
            "111:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "111:10: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 10),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestOptionAlone.java"),
                expected);
    }

    @Test
    public void testOptionAloneOrSingleLine() throws Exception {
        final String[] expected = {
            "21:26: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 26),
            "30:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "38:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "47:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "51:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "72:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "77:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "86:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "86:10: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 10),
        };
        verifyWithInlineConfigParser(
                getPath(
                "InputRightCurlyTestOptionAloneOrSingleLine.java"), expected);
    }

    @Test
    public void testBlocksEndingWithSemiOptionSame() throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "21:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "27:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "35:29: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 29),
            "41:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "44:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "51:20: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 20),
            "57:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "60:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "65:30: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 30),
            "74:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "74:11: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 11),
            "81:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestOptSameBlocksWithSemi.java"), expected);
    }

    @Test
    public void testBlocksEndingWithSemiOptionAlone() throws Exception {
        final String[] expected = {
            "13:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "16:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "18:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "21:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "24:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "27:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "35:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "37:40: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 40),
            "41:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "44:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "46:61: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 61),
            "48:19: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 19),
            "51:20: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 20),
            "53:34: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 34),
            "57:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "60:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "65:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "71:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "71:11: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 11),
            "78:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestOptAloneBlocksWithSemi.java"), expected);
    }

    @Test
    public void testBlocksEndingWithSemiOptionAloneOrSingleLine() throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "21:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "27:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "35:29: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 29),
            "41:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "44:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "51:20: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 20),
            "57:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "60:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "65:30: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 30),
            "74:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "74:11: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 11),
            "81:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestOptAloneOrSingleLineBlocksWithSemi.java"), expected);
    }

    @Test
    public void testNewTokensAlone() throws Exception {
        final String[] expected = {
            "13:19: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 19),
            "16:20: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 20),
            "18:34: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 34),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestNewTokensAlone.java"), expected);
    }

    @Test
    public void testNewTokensAloneOrSingleLine() throws Exception {
        final String[] expected = {
            "16:20: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 20),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyNewTokensAloneOrSingleLine.java"), expected);
    }

    @Test
    public void testNewTokensSame() throws Exception {
        final String[] expected = {
            "16:20: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 20),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSameNewTokens.java"), expected);
    }

    @Test
    public void testRightCurlyDoubleBrace() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 1),
            "14:2: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 2),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestDoubleBrace.java"), expected);
    }

    @Test
    public void testRightCurlyEmptyOnSingleLine() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestEmptyOnSingleLine.java"), expected);
    }

    @Test
    public void testRightCurlyEndOfFile() throws Exception {
        final String[] expected = {
            "16:2: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 2),
            "16:3: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 3),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestEndOfFile.java"), expected);
    }

    @Test
    public void testRightCurlyRecordsAndCompactCtors() throws Exception {
        final String[] expected = {
            "23:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "23:11: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 11),
            "30:21: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 21),
            "35:23: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 23),
            "37:37: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 37),
            "44:68: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 68),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestRecordsAndCompactCtors.java"), expected);
    }

    @Test
    public void testRightCurlyWithEmoji() throws Exception {
        final String[] expected = {
            "24:13: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 13),
            "28:13: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 13),
            "49:9: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 9),
            "69:50: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 50),
            "78:44: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 44),
            "84:41: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 41),

        };
        verifyWithInlineConfigParser(getPath("InputRightCurlyWithEmoji.java"), expected);
    }

    @Test
    public void testRightCurlyWithEmojiAloneOrSingleLine() throws Exception {
        final String[] expected = {
            "24:38: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 38),
            "30:43: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 43),
            "40:45: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 45),
            "51:41: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 41),
            "54:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyWithEmojiAloneOrSingleLine.java"), expected);
    }

    @Test
    public void testUppercaseOptionProperty() throws Exception {
        final String[] expected = {
            "16:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "21:35: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 35),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyWithUppercaseOptionProperty.java"), expected);
    }

    @Test
    public void testRightCurlyWithIfElseAlone() throws Exception {
        final String[] expected = {
            "19:12: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 12),
            "27:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestIfElseAlone.java"), expected);
    }

    @Test
    public void testSwitchCase() throws Exception {
        final String[] expected = {
            "20:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "27:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "51:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "69:68: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 68),
            "75:74: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 74),
            "112:17: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 17),
            "116:21: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 21),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchCase.java"), expected);
    }

    @Test
    public void testSwitchCase2() throws Exception {
        final String[] expected = {
            "20:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "27:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "114:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchCase2.java"), expected);
    }

    @Test
    public void testSwitchCase3() throws Exception {
        final String[] expected = {
            "15:22: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 22),
            "17:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "19:36: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 36),
            "25:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "26:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "28:22: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 22),
            "29:22: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 22),
            "37:26: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 26),
            "37:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "46:40: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 40),
            "46:41: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 41),
            "54:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "56:32: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 32),
            "56:33: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 33),
            "61:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "61:14: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 14),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchCase3.java"), expected);
    }

    @Test
    public void testSwitchCase4() throws Exception {
        final String[] expected = {
            "17:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "19:36: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 36),
            "25:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "26:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "28:22: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 22),
            "35:41: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 41),
            "35:42: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 42),
            "43:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "45:32: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 32),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchCase4.java"), expected);
    }

    @Test
    public void testSwitchCase5() throws Exception {
        final String[] expected = {
            "17:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "19:36: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 36),
            "25:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "26:37: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 37),
            "28:22: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 22),
            "35:41: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 41),
            "35:42: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 42),
            "43:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "45:32: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 32),
            "68:49: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 49),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchCase5.java"), expected);
    }

    @Test
    public void testSwitchExpression() throws Exception {
        final String[] expected = {
            "48:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "56:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "92:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchExpression.java"), expected);
    }

    @Test
    public void testSwitchExpression2() throws Exception {
        final String[] expected = {
            "46:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "54:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "77:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
            "90:9: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 9),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchExpression2.java"), expected);
    }

    @Test
    public void testSwitchExpression3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchExpression3.java"), expected);
    }

    @Test
    public void testSwitchExpression4() throws Exception {
        final String[] expected = {
            "117:28: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 28),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchExpression4.java"), expected);
    }

    @Test
    public void testSwitchExpression5() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchExpression5.java"), expected);
    }

    @Test
    public void testSwitchWithComment() throws Exception {
        final String[] expected = {
            "16:66: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 66),
            "23:61: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 61),
            "24:57: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 57),
            "31:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "32:19: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 19),
            "37:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "38:33: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 33),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestWithComment.java"), expected);
    }

    @Test
    public void testSwitchExpression6() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchExpression6.java"), expected);
    }

    @Test
    public void testSwitchExpression7() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestSwitchExpression7.java"), expected);
    }

    @Test
    public void testCaseBlocksInSwitchStatementAlone() throws Exception {
        final String[] expected = {
            "33:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "44:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "73:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "78:44: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 44),
            "90:39: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 39),
            "97:42: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 42),
            "107:35: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 35),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyCaseBlocksInSwitchStatementAlone.java"), expected);
    }

    @Test
    public void testCaseBlocksInSwitchStatementAlone2() throws Exception {
        final String[] expected = {
            "17:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "25:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "37:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "40:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "48:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "48:45: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 45),
            "59:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "70:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "70:26: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 26),
            "79:34: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 34),
            "79:47: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 47),
            "88:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "105:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyCaseBlocksInSwitchStatementAlone2.java"), expected);
    }

    @Test
    public void testCaseBlocksInSwitchStatementAloneOrSingleLine() throws Exception {
        final String[] expected = {
            "33:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "44:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "73:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "78:51: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 51),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyCaseBlocksInSwitchStatementAloneOrSingleline.java"),
                expected);
    }

    @Test
    public void testCaseBlocksInSwitchStatementAloneOrSingle2() throws Exception {
        final String[] expected = {
            "18:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "27:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "39:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "42:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "50:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "71:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "80:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "100:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyCaseBlocksInSwitchStatementAloneOrSingleline2.java"),
                expected);
    }

    @Test
    public void testCaseBlocksInSwitchStatementSame() throws Exception {
        final String[] expected = {
            "33:16: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 16),
            "44:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "73:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "78:51: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 51),
            "106:23: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 23),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyCaseBlocksInSwitchStatementSame.java"), expected);
    }

    @Test
    public void testCaseBlocksInSwitchStatementSame2() throws Exception {
        final String[] expected = {
            "17:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "26:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "38:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "41:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "49:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "69:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "75:34: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 34),
            "75:47: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 47),
            "86:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "104:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyCaseBlocksInSwitchStatementSame2.java"), expected);
    }

    @Test
    public void testCaseBlocksWithSwitchRuleAlone() throws Exception {
        final String[] expected = {
            "32:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "44:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "45:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "56:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "69:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "74:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "83:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "83:36: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 36),
            "96:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "97:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyCaseBlocksWithSwitchRuleAlone.java"),
                expected);
    }

    @Test
    public void testCaseBlocksWithSwitchRuleAloneOrSingleLine() throws Exception {

        final String[] expected = {
            "27:19: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 19),
            "41:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "53:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "54:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "64:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "77:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "82:46: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 46),
            "91:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "102:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
        };
        final String fileName = "InputRightCurlyCaseBlocksWithSwitchRuleAloneOrSingleline.java";
        verifyWithInlineConfigParser(getPath(fileName), expected);
    }

    @Test
    public void testCaseBlocksWithSwitchExpressionAlone() throws Exception {
        final String[] expected = {
            "63:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "86:42: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 42),
        };
        final String fileName = "InputRightCurlyCaseBlocksWithSwitchExpressionAlone.java";
        verifyWithInlineConfigParser(getPath(fileName), expected);
    }

    @Test
    public void testCaseBlocksWithSwitchExpressionAloneOrSingleLine() throws Exception {
        final String[] expected = {
            "63:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
        };
        final String fileName =
                "InputRightCurlyCaseBlocksWithSwitchExpressionAloneOrSingleline.java";
        verifyWithInlineConfigParser(getPath(fileName), expected);
    }

    @Test
    public void testSwitchWhenGuards() throws Exception {
        final String[] expected = {
            "25:23: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 23),
            "36:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "51:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "64:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "73:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        final String fileName = "InputRightCurlySwitchWhen.java";
        verifyWithInlineConfigParser(getNonCompilablePath(fileName), expected);
    }

    @Test
    public void testDefaultBlocksInSwitchStatementAlone() throws Exception {
        final String[] expected = {
            "33:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "44:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "73:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "78:68: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 68),
            "90:40: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 40),
            "97:43: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 43),
            "107:36: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 36),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyDefaultBlocksInSwitchStatementAlone.java"), expected);
    }

    @Test
    public void testDefaultBlocksInSwitchStatementAlone2() throws Exception {
        final String[] expected = {
            "17:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "29:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "41:24: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 24),
            "53:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "64:25: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 25),
            "71:35: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 35),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyDefaultBlocksInSwitchStatementAlone2.java"), expected);
    }

    @Test
    public void testDefaultBlocksInSwitchStatementAloneOrSingleline() throws Exception {
        final String[] expected = {
            "33:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "44:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "73:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "78:74: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 74),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyDefaultBlocksInSwitchStatementAloneOrSingleline.java"),
                expected);
    }

    @Test
    public void testDefaultBlocksInSwitchStatementAloneOrSingleline2() throws Exception {
        final String[] expected = {
            "18:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "30:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "43:15: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 15),
            "117:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyDefaultBlocksInSwitchStatementAloneOrSingleline2.java"),
                expected);
    }

    @Test
    public void testDefaultBlocksInSwitchStatementSame() throws Exception {
        final String[] expected = {
            "35:16: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 16),
            "46:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "75:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "80:74: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 74),
            "110:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyDefaultBlocksInSwitchStatementSame.java"), expected);
    }

    @Test
    public void testDefaultBlocksInSwitchStatementSame2() throws Exception {
        final String[] expected = {
            "18:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "30:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "42:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "54:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "84:35: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 35),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyDefaultBlocksInSwitchStatementSame2.java"), expected);
    }

    @Test
    public void testDefaultBlocksWithSwitchRuleAlone() throws Exception {
        final String[] expected = {
            "63:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "68:82: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 82),
            "78:35: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 35),
            "88:32: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 32),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyDefaultBlocksWithSwitchRuleAlone.java"),
                expected);
    }

    @Test
    public void testDefaultBlocksWithSwitchRuleAloneOrSingleline() throws Exception {
        final String[] expected = {
            "55:27: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 27),
            "68:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "79:13: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 13),
            "84:70: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 70),
        };
        final String fileName =
                "InputRightCurlyDefaultBlocksWithSwitchRuleAloneOrSingleline.java";
        verifyWithInlineConfigParser(getPath(fileName), expected);
    }

    @Test
    public void testDefaultBlocksWithSwitchExpressionAlone() throws Exception {
        final String[] expected = {
            "62:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "86:42: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 42),
            "112:34: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 34),
        };
        final String fileName =
                "InputRightCurlyDefaultBlocksWithSwitchExpressionAlone.java";
        verifyWithInlineConfigParser(getPath(fileName), expected);
    }

    @Test
    public void testDefaultBlocksWithSwitchExpressionAloneOrSingleline() throws Exception {
        final String[] expected = {
            "62:31: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 31),
            "113:34: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 34),
        };
        final String fileName =
                "InputRightCurlyDefaultBlocksWithSwitchExpressionAloneOrSingleline.java";
        verifyWithInlineConfigParser(getPath(fileName), expected);
    }

    @Test
    public void testRightCurlyDoubleBrace2() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 1),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestDoubleBrace2.java"), expected);
    }

    @Test
    public void testRightCurlyDoubleBrace3() throws Exception {
        final String[] expected = {
            "13:1: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 1),
            "13:2: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 2),
            "19:1: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 1),
            "19:2: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 2),
        };
        verifyWithInlineConfigParser(
                getPath("InputRightCurlyTestDoubleBrace3.java"), expected);
    }

    @Test
    public void testRightCurlyCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 5),
            "22:5: " + getCheckMessage(MSG_KEY_LINE_SAME, "}", 5),
            "31:45: " + getCheckMessage(MSG_KEY_LINE_BREAK_BEFORE, "}", 45),
            "35:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputRightCurlyCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testRightCurlyCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "18:5: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 5),
            "24:52: " + getCheckMessage(MSG_KEY_LINE_ALONE, "}", 52),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputRightCurlyCompactSourceFileProperties.java"),
                expected);
    }

}
