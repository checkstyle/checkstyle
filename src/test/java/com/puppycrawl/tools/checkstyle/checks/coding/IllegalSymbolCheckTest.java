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
import static com.puppycrawl.tools.checkstyle.checks.coding.IllegalSymbolCheck.MSG_KEY;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class IllegalSymbolCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/illegalsymbol";
    }

    @Test
    public void testDefault() throws Exception {
        final String[] expected = {
            "12:7: " + getCheckMessage(MSG_KEY, "✅"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolDefault.java"), expected);
    }

    @Test
    public void testEmojiInComment() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✅"),
            "13:18: " + getCheckMessage(MSG_KEY, "❌"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolEmoji.java"), expected);
    }

    @Test
    public void testAsciiOnly() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "é"),
            "13:18: " + getCheckMessage(MSG_KEY, "•"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolAsciiOnly.java"),
                expected);
    }

    @Test
    public void testMultipleRanges() throws Exception {
        final String[] expected = {
            "12:19: " + getCheckMessage(MSG_KEY, "✅"),
            "13:19: " + getCheckMessage(MSG_KEY, "😀"),
            "14:19: " + getCheckMessage(MSG_KEY, "©"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolMultipleRanges.java"), expected);
    }

    @Test
    public void testMultipleViolationsInSameToken() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "😀"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolMultiple.java"), expected);
    }

    @Test
    public void testNoViolationWhenNotConfigured() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolNoConfig.java"), expected);
    }

    @Test
    public void testSymbolStringLiteral() throws Exception {
        final String[] expected = {
            "12:16: " + getCheckMessage(MSG_KEY, "😀"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolStringLiteral.java"), expected);
    }

    @Test
    public void testCharLiteral() throws Exception {
        final String[] expected = {
            "12:14: " + getCheckMessage(MSG_KEY, "é"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolChar.java"), expected);
    }

    @Test
    public void testTextBlock() throws Exception {
        final String[] expected = {
            "13:19: " + getCheckMessage(MSG_KEY, "😀"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolTextBlock.java"), expected);
    }

    @Test
    public void testLowercasePlusU() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✅"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolLowercaseU.java"), expected);
    }

    @Test
    public void testUppercase0X() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✅"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolUppercase0X.java"), expected);
    }

    @Test
    public void testHexWithoutPrefix() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✅"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolHexNoPrefix.java"), expected);
    }

    @Test
    public void testBackslashFormatU() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✅"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolBackslashU.java"), expected);
    }

    @Test
    public void testUnicodePlusFormat() throws Exception {
        final String[] expected = {
            "14:7: " + getCheckMessage(MSG_KEY, "✅"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolUnicodePlus.java"), expected);
    }

    @Test
    public void testInvalidRangeMultipleDashes() throws Exception {
        try {
            verifyWithInlineConfigParser(
                    getPath("InputIllegalSymbolMultipleDashes.java"),
                    CommonUtil.EMPTY_STRING_ARRAY);
            fail("CheckstyleException expected");
        }
        catch (CheckstyleException exception) {
            assertTrue("Exception should indicate initialization failure",
                    exception.getMessage().contains("cannot initialize module"));
        }
    }

    @Test
    public void testSetSymbolCodesNull() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolNullConfig.java"),
                expected);
    }

    @Test
    public void testSetSymbolCodesEmptyViaConfig() throws Exception {
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolEmptyConfig.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testInitParseSymbolCodesIsCalledAndPopulatesSets() throws Exception {
        final String[] expected = {
            "12:7: " + getCheckMessage(MSG_KEY, "😀"),
            "13:7: " + getCheckMessage(MSG_KEY, "🚀"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolDefaultStrong.java"), expected);
    }

    @Test
    public void testRangeStartEqualsEnd() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✅"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolRangeStartEqualsEnd.java"), expected);
    }

    @Test
    public void testRangePartsAreTrimmed() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✈"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolRangeTrimmed.java"), expected);
    }

    @Test
    public void testSymbolCodesWithSpacesAreTrimmed() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "✅"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolSpacedEntries.java"), expected);
    }

    @Test
    public void testInvalidSingleSymbolCode() throws Exception {
        try {
            verifyWithInlineConfigParser(
                    getPath("InputIllegalSymbolInvalidCode.java"),
                    CommonUtil.EMPTY_STRING_ARRAY);
            fail("CheckstyleException expected");
        }
        catch (CheckstyleException exception) {
            final String message = exception.getMessage();
            assertTrue("Exception should indicate initialization failure, but got: " + message,
                    message.contains("cannot initialize module")
                            || message.contains("Invalid symbol code format")
                            || message.contains("NumberFormatException")
                            || message.contains("Cannot set property"));
        }
    }

    @Test
    public void testInvalidRangeFormat() throws Exception {
        try {
            verifyWithInlineConfigParser(
                    getPath("InputIllegalSymbolInvalidRange.java"),
                    CommonUtil.EMPTY_STRING_ARRAY);
            fail("CheckstyleException expected");
        }
        catch (CheckstyleException exception) {
            final String message = exception.getMessage();
            assertTrue("Exception should indicate initialization failure, but got: " + message,
                    message.contains("cannot initialize module")
                            || message.contains("Invalid range format")
                            || message.contains("Cannot set property"));
        }
    }

    @Test
    public void testRangeStartGreaterThanEnd() throws Exception {
        try {
            verifyWithInlineConfigParser(
                    getPath("InputIllegalSymbolRangeReversed.java"),
                    CommonUtil.EMPTY_STRING_ARRAY);
            fail("CheckstyleException expected");
        }
        catch (CheckstyleException exception) {
            final String message = exception.getMessage();
            assertTrue("Exception should indicate initialization failure, but got: " + message,
                    message.contains("cannot initialize module")
                            || message.contains("Range start must be <= end")
                            || message.contains("Cannot set property"));
        }
    }

    @Test
    public void testInvalidShortCodePoint() throws Exception {
        try {
            verifyWithInlineConfigParser(
                    getPath("InputIllegalSymbolShortCode.java"),
                    CommonUtil.EMPTY_STRING_ARRAY);
            fail("CheckstyleException expected");
        }
        catch (CheckstyleException exception) {
            final String message = exception.getMessage();
            assertTrue("Exception should indicate initialization failure, but got: " + message,
                    message.contains("cannot initialize module")
                            || message.contains("Invalid code point format")
                            || message.contains("NumberFormatException")
                            || message.contains("Cannot set property"));
        }
    }

    @Test
    public void testSetSymbolCodesIgnoresEmptyEntries() throws Exception {
        final String[] expected = {
            "12:7: " + getCheckMessage(MSG_KEY, "✅"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolIgnoreEmpty.java"),
                expected);
    }

    @Test
    public void testSetSymbolCodesEmptyList() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolEmptyList.java"),
                expected);

        assertEquals("Expected should have 0 violations", 0, expected.length);
    }

    @Test
    public void testSetSymbolCodesBlankRangeStart() throws Exception {
        try {
            verifyWithInlineConfigParser(
                    getPath("InputIllegalSymbolBlankStart.java"),
                    CommonUtil.EMPTY_STRING_ARRAY);
            fail("CheckstyleException expected");
        }
        catch (CheckstyleException exception) {
            final String message = exception.getMessage();
            assertTrue("Exception should indicate initialization failure, but got: " + message,
                    message.contains("cannot initialize module")
                            || message.contains("Invalid range format")
                            || message.contains("Cannot set property"));
        }
    }

    @Test
    public void testContainsReturnsFalse() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolOutsideRange.java"),
                expected);
    }

    @Test
    public void testSetSymbolCodesEmptyString() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolEmptyConfig.java"),
                expected);

        assertEquals("Expected should have 0 violations", 0, expected.length);
    }

    @Test
    public void testRangeStartBoundary() throws Exception {
        final String[] expected = {
            "13:18: " + getCheckMessage(MSG_KEY, "😀"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolRangeStart.java"), expected);
    }

    @Test
    public void testRangeEndBoundary() throws Exception {
        final String[] expected = {
            "13:18: " + getCheckMessage(MSG_KEY, "🙏"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolRangeEnd.java"), expected);
    }

    @Test
    public void testSetSymbolCodesTwice() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "😀"),
        };
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolSetTwice.java"), expected);
    }

    @Test
    public void testSymbolNotInRange() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolNotInRange.java"), expected);
    }

    @Test
    public void testEmptyConfigDoesNothing() throws Exception {
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolEmpty.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testJustOutsideRange() throws Exception {
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolJustOutsideRange.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testSetThenClearConfig() throws Exception {
        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolSetThenClear.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testRangeBoundaries() throws Exception {
        final String[] expected = {
            "13:18: " + getCheckMessage(MSG_KEY, "😀"),
            "14:18: " + getCheckMessage(MSG_KEY, "😁"),
            "15:18: " + getCheckMessage(MSG_KEY, "🙏"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolRangeBoundaries.java"),
                expected);
    }

    @Test
    public void testMultipleIllegalSymbolsOnlyOneViolation() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "😀"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolMultipleInComment.java"),
                expected);
    }

    @Test
    public void testTrimmedCommaSeparatedValues() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "😀"),
        };

        verifyWithInlineConfigParser(
                getPath("InputIllegalSymbolTrimComma.java"),
                expected);
    }

    /**
     * Calls the setter directly to assert its exact exception message. A verify method is not used,
     * as a configuration wraps the setter exception into an initialization error.
     */
    @Test
    public void testInvalidShortPrefix() {
        final IllegalSymbolCheck check = new IllegalSymbolCheck();

        final IllegalArgumentException ex0x = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> check.setSymbolCodes("0x"));
        assertWithMessage("Wrong exception message for '0x' prefix")
                .that(ex0x.getMessage())
                .contains("Invalid");

        final IllegalArgumentException ex = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> check.setSymbolCodes("U+"));
        assertWithMessage("Wrong exception message for 'U+' prefix")
                .that(ex.getMessage())
                .contains("Invalid");
    }

    /**
     * Calls the setter directly to assert its exact exception message. A verify method is not used,
     * as a configuration wraps the setter exception into an initialization error.
     */
    @Test
    public void testInvalidRangeFormats() {
        final IllegalSymbolCheck check = new IllegalSymbolCheck();

        final IllegalArgumentException exMissingStart = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> check.setSymbolCodes("-0x1234"));
        assertWithMessage("Exception message mismatch for missing range start")
                .that(exMissingStart.getMessage())
                .contains("Invalid range");

        final IllegalArgumentException exMissingEnd = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> check.setSymbolCodes("0x1234-"));
        assertWithMessage("Exception message mismatch for missing range end")
                .that(exMissingEnd.getMessage())
                .contains("Invalid range");
    }

    @Test
    public void testSingleAndRangeOverlap() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "😀"),
        };

        verifyWithInlineConfigParser(
            getPath("InputIllegalSymbolSingleAndRange.java"),
            expected);
    }

    /**
     * Calls the setter directly to assert its exact exception message. A verify method is not used,
     * as a configuration wraps the setter exception into an initialization error.
     */
    @Test
    public void testInvalidRangeOrder() {
        final IllegalSymbolCheck check = new IllegalSymbolCheck();

        final IllegalArgumentException exception = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> check.setSymbolCodes("0x1F601-0x1F600"));
        assertWithMessage("Wrong message")
                .that(exception.getMessage())
                .contains("Range start must be <=");
    }

    @Test
    public void testSingleAndRangeOverlapBehaviour() throws Exception {
        final String[] expected = {
            "12:18: " + getCheckMessage(MSG_KEY, "😀"),
        };

        verifyWithInlineConfigParser(
            getPath("InputIllegalSymbolOverlap.java"),
            expected);
    }

    @Test
    public void testCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "11:3: " + getCheckMessage(MSG_KEY, "✅"),
            "17:3: " + getCheckMessage(MSG_KEY, "→"),
            "24:7: " + getCheckMessage(MSG_KEY, "🚀"),
        };
        verifyWithInlineConfigParser(
            getNonCompilablePath("compact/InputIllegalSymbolCompactDefault.java"),
            expected);
    }

    @Test
    public void testCompactSourceFileSymbolCodes() throws Exception {
        final String[] expected = {
            "11:3: " + getCheckMessage(MSG_KEY, "é"),
            "15:15: " + getCheckMessage(MSG_KEY, "ï"),
            "18:13: " + getCheckMessage(MSG_KEY, "€"),
            "21:5: " + getCheckMessage(MSG_KEY, "ö"),
            "24:19: " + getCheckMessage(MSG_KEY, "→"),
            "31:46: " + getCheckMessage(MSG_KEY, "ö"),
        };
        verifyWithInlineConfigParser(
            getNonCompilablePath("compact/InputIllegalSymbolCompactSymbolCodes.java"),
            expected);
    }

}
