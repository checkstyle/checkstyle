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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.AtclauseOrderCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class AtclauseOrderCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/atclauseorder";
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final AtclauseOrderCheck checkObj = new AtclauseOrderCheck();
        final int[] expected = {TokenTypes.BLOCK_COMMENT_BEGIN};
        assertWithMessage("Default acceptable tokens are invalid")
                .that(checkObj.getAcceptableTokens())
                .isEqualTo(expected);
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final AtclauseOrderCheck checkObj = new AtclauseOrderCheck();
        final int[] expected = {TokenTypes.BLOCK_COMMENT_BEGIN};
        assertWithMessage("Default acceptable tokens are invalid")
                .that(checkObj.getAcceptableTokens())
                .isEqualTo(expected);
    }

    @Test
    public void testCorrect1() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderCorrect1.java"), expected);
    }

    @Test
    public void testCorrect2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderCorrect2.java"), expected);
    }

    @Test
    public void testCorrect3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderCorrect3.java"), expected);
    }

    @Test
    public void testCorrect4() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderCorrect4.java"), expected);
    }

    @Test
    public void testIncorrect1() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";
        final String[] expected = {
            "21:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "23:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "24:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "51:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "62:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "63:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "64:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "73:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "80:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "97:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "98:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "112:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "113:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "114:8: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrect1.java"), expected);
    }

    @Test
    public void testIncorrect2() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";
        final String[] expected = {
            "23:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "25:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "26:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "37:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "47:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "48:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "60:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "61:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "73:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "74:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "86:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "89:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "101:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "112:12: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrect2.java"), expected);
    }

    @Test
    public void testIncorrect3() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";
        final String[] expected = {
            "23:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "25:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "26:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "37:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "45:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "54:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "68:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "76:12: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrect3.java"), expected);
    }

    @Test
    public void testIncorrect4() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";
        final String[] expected = {
            "21:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "23:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "24:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "34:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "42:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "53:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "55:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "68:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "69:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "81:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "83:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "98:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "100:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "101:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "111:4: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrect4.java"), expected);
    }

    @Test
    public void testIncorrectCustom1() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrectCustom1.java"), expected);
    }

    @Test
    public void testIncorrectCustom2() throws Exception {
        final String tagOrder = "[@since, @version, @param, @return, @throws, @exception,"
                + " @deprecated, @see, @serial, @serialField, @serialData, @author]";
        final String[] expected = {
            "31:8: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrectCustom2.java"), expected);
    }

    @Test
    public void testIncorrectCustom3() throws Exception {
        final String tagOrder = "[@since, @version, @param, @return, @throws, @exception,"
                + " @deprecated, @see, @serial, @serialField, @serialData, @author]";
        final String[] expected = {
            "31:8: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrectCustom3.java"), expected);
    }

    @Test
    public void testIncorrectCustom4() throws Exception {
        final String tagOrder = "[@since, @version, @param, @return, @throws, @exception,"
                + " @deprecated, @see, @serial, @serialField, @serialData, @author]";
        final String[] expected = {
            "31:8: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderIncorrectCustom4.java"), expected);
    }

    @Test
    public void testPackageInfo() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("package-info.java"), expected);
    }

    @Test
    public void testAtclauseOrderRecords() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception,"
            + " @see, @since, @serial, @serialField, @serialData, @deprecated]";

        final String[] expected = {
            "40:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "41:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "42:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "54:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "55:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "64:12: " + getCheckMessage(MSG_KEY, tagOrder),
            "85:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "102:12: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderRecords.java"), expected);
    }

    @Test
    public void testMethodReturningArrayType() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";
        final String[] expected = {
            "21:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "35:9: " + getCheckMessage(MSG_KEY, tagOrder),
            "36:9: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderMethodReturningArrayType.java"), expected);
    }

    @Test
    public void testAtclauseOrderLotsOfRecords1() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderLotsOfRecords1.java"), expected);
    }

    @Test
    public void testAtclauseOrderLotsOfRecords2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderLotsOfRecords2.java"), expected);
    }

    @Test
    public void testAtclauseOrderLotsOfRecords3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderLotsOfRecords3.java"), expected);
    }

    @Test
    public void testAtclauseOrderLotsOfRecords4() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderLotsOfRecords4.java"), expected);
    }

    @Test
    public void testAtclause() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";
        final String[] expected = {
            "22:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "23:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "24:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "37:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "38:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "39:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "52:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "53:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "54:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "68:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "69:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "70:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "82:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "83:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "84:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "99:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "100:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "101:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "114:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "115:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "116:4: " + getCheckMessage(MSG_KEY, tagOrder),
        };

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderWithAnnotationsOutsideJavadoc.java"), expected);
    }

    @Test
    public void testNewArrayDeclaratorStructure() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";

        final String[] expected = {
            "42:9: " + getCheckMessage(MSG_KEY, tagOrder),
            "60:10: " + getCheckMessage(MSG_KEY, tagOrder),
            "83:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "84:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "85:8: " + getCheckMessage(MSG_KEY, tagOrder),
        };

        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrderNewArrayDeclaratorStructure.java"), expected);
    }

    @Test
    public void testTrim() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputAtclauseOrder1.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileDefault() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return, @throws, @exception, @see,"
                + " @since, @serial, @serialField, @serialData, @deprecated]";
        final String[] expected = {
            "19:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "28:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "43:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "64:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "73:8: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputAtclauseOrderCompactDefault.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileCustom() throws Exception {
        final String tagOrder = "[@since, @version, @param, @return, @throws, @exception,"
                + " @deprecated, @see, @serial, @serialField, @serialData, @author]";
        final String[] expected = {
            "26:4: " + getCheckMessage(MSG_KEY, tagOrder),
            "59:8: " + getCheckMessage(MSG_KEY, tagOrder),
            "78:8: " + getCheckMessage(MSG_KEY, tagOrder),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputAtclauseOrderCompactCustom.java"),
                expected);
    }

}
