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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.SummaryJavadocCheck.MSG_SUMMARY_FIRST_SENTENCE;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.SummaryJavadocCheck.MSG_SUMMARY_JAVADOC;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.SummaryJavadocCheck.MSG_SUMMARY_JAVADOC_MISSING;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.SummaryJavadocCheck.MSG_SUMMARY_MISSING_PERIOD;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class SummaryJavadocCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/summaryjavadoc";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final SummaryJavadocCheck checkObj = new SummaryJavadocCheck();
        final int[] expected = {TokenTypes.BLOCK_COMMENT_BEGIN };
        assertWithMessage("Default required tokens are invalid")
                .that(checkObj.getRequiredTokens())
                .isEqualTo(expected);
    }

    @Test
    public void testCorrect() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocCorrect.java"), expected);
    }

    @Test
    public void testCorrect2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocCorrect2.java"), expected);
    }

    @Test
    public void testInlineCorrect() throws Exception {
        final String[] expected = {
            "112:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineCorrect.java"), expected);
    }

    @Test
    public void testInlineCorrectTwo() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineCorrect2.java"), expected);
    }

    @Test
    public void testIncorrect() throws Exception {
        final String[] expected = {
            "20:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "25:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "43:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "48:13: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "58:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
            "64:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "69:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "80:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };
        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocIncorrect.java"), expected);
    }

    @Test
    public void testIncorrect2() throws Exception {
        final String[] expected = {
            "20:9: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
            "40:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "53:13: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "58:13: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "63:13: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "69:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "74:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "77:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };
        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocIncorrect4.java"), expected);
    }

    @Test
    public void testInlineForbidden() throws Exception {
        final String[] expected = {
            "27:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "33:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "39:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "45:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
            "50:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "55:12: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "65:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };
        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineForbidden.java"), expected);
    }

    @Test
    public void testInlineForbidden2() throws Exception {
        final String[] expected = {
            "20:20: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "35:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "51:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "57:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };
        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineForbidden2.java"), expected);
    }

    @Test
    public void testPeriod() throws Exception {
        final String[] expected = {
            "14:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "20:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "40:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocPeriod.java"), expected);
    }

    @Test
    public void testNoPeriod() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocNoPeriod.java"), expected);
    }

    @Test
    public void testDefaultConfiguration() throws Exception {
        final String[] expected = {
            "19:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "24:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "42:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "47:13: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "63:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "68:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "79:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocIncorrect2.java"), expected);
    }

    @Test
    public void testDefaultConfiguration2() throws Exception {
        final String[] expected = {
            "38:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "51:13: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "56:13: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "61:13: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "67:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "72:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "75:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocIncorrect5.java"), expected);
    }

    @Test
    public void testIncorrectUsageOfSummaryTag() throws Exception {
        final String[] expected = {
            "35:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "41:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "49:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "58:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "64:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "75:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "81:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "93:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "103:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "109:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
            getPath("InputSummaryJavadocIncorrect3.java"), expected);
    }

    @Test
    public void testInlineDefaultConfiguration() throws Exception {
        final String[] expected = {
            "23:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "28:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "32:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "43:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "48:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "61:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "66:12: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineDefault.java"), expected);
    }

    @Test
    public void testInlineDefaultConfiguration2() throws Exception {
        final String[] expected = {
            "19:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "24:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "30:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "42:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "61:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "66:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "88:8: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineDefault2.java"), expected);
    }

    @Test
    public void testInlineReturn() throws Exception {
        final String[] expected = {
            "74:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "90:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineReturn.java"), expected);
    }

    @Test
    public void testInlineReturn2() throws Exception {
        final String[] expected = {
            "15:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineReturn2.java"), expected);
    }

    @Test
    public void testInlineReturnForbidden() throws Exception {
        final String[] expected = {
            "14:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
            "21:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
            "28:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineReturnForbidden.java"), expected);
    }

    @Test
    public void testPeriodAtEnd() throws Exception {
        final String[] expected = {
            "19:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "26:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "33:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "40:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "60:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "70:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocPeriodAtEnd.java"), expected);
    }

    @Test
    public void testForbiddenFragmentRelativeToPeriod() throws Exception {
        final String[] expected = {
            "23:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocForbiddenFragmentRelativeToPeriod.java"), expected);
    }

    @Test
    public void testJapanesePeriod() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocJapanesePeriod.java"), expected);
    }

    @Test
    public void testHtmlFormatSummary() throws Exception {
        final String[] expected = {
            "23:17: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "37:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "43:11: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocHtmlFormat.java"), expected);
    }

    @Test
    public void testPackageInfo() throws Exception {
        final String[] expected = {
            "10:4: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("package-info.java"), expected);
    }

    @Test
    public void testPackageInfoWithAnnotation() throws Exception {
        final String[] expected = {
            "10:4: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("inputs/package-info.java"), expected);
    }

    @Test
    public void testForbidden() throws Exception {
        final String[] expected = {
            "14:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocTestForbiddenFragments.java"), expected);
    }

    @Test
    public void testEmptyPeriod() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocEmptyPeriod.java"), expected);
    }

    @Test
    public void testForbidden3() throws Exception {
        final String[] expected = {
            "14:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocTestForbiddenFragments3.java"), expected);
    }

    @Test
    public void testForbidden2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocTestForbiddenFragments2.java"), expected);
    }

    @Test
    public void testSummaryJavaDoc() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadoc1.java"), expected);
    }

    @Test
    public void testSummaryJavaDoc2() throws Exception {
        final String[] expected = {
            "15:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadoc2.java"), expected);
    }

    @Test
    public void testInheritDoc() throws Exception {
        final String[] expected = {
            "14:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInheritDoc.java"), expected);
    }

    @Test
    public void testSummaryJavadocLargeJavaDoc() throws Exception {
        final String[] expected = {
            "26:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "40:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "60:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocLargeJavadoc.java"), expected);
    }

    @Test
    public void testForbiddenFragmentsTabFormatted() throws Exception {
        final String[] expected = {
            "15:12: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocForbiddenFragmentsTabFormatted.java"), expected);
    }

    @Test
    public void testNestedHtmlSummary() throws Exception {
        final String[] expected = {
            "38:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "44:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "50:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "56:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "94:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocNestedHtml.java"), expected);
    }

    @Test
    public void testFirstSentenceSpansHtmlTags() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocFirstSentenceSpansHtmlTags.java"), expected);
    }

    @Test
    public void testPeriodOutsideSummary() throws Exception {
        final String[] expected = {
            "18:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "26:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "34:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "40:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "46:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "54:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "62:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "69:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "77:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "84:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocPeriodOutsideSummary.java"), expected);
    }

    @Test
    public void testPeriodInHtml() throws Exception {
        final String[] expected = {
            "52:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "58:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "64:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "70:8: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocPeriodInHtml.java"), expected);
    }

    @Test
    public void testForbiddenFragmentFirstSentence() throws Exception {
        final String[] expected = {
            "18:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
            "24:8: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocForbiddenFragmentFirstSentence.java"), expected);
    }

    @Test
    public void testAsteriskBannerJavadoc() throws Exception {
        final String[] expected = {
            "14:9: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
            "20:9: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "27:9: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
        };

        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocAsteriskBanner.java"), expected);
    }

    @Test
    public void testInlineReturn3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputSummaryJavadocInlineReturn3.java"), expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "19:4: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "24:4: " + getCheckMessage(MSG_SUMMARY_JAVADOC_MISSING),
            "35:4: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputSummaryJavadocCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "19:4: " + getCheckMessage(MSG_SUMMARY_JAVADOC),
            "25:4: " + getCheckMessage(MSG_SUMMARY_MISSING_PERIOD),
            "30:4: " + getCheckMessage(MSG_SUMMARY_FIRST_SENTENCE),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputSummaryJavadocCompactProperties.java"),
                expected);
    }

}
