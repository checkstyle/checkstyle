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

package com.puppycrawl.tools.checkstyle.checks.naming;

import static com.puppycrawl.tools.checkstyle.checks.naming.AbbreviationAsWordInNameCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class AbbreviationAsWordInNameCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/naming/abbreviationaswordinname";
    }

    @Test
    public void testDefault() throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "25:16: " + getWarningMessage("FactoryWithHARDName", expectedCapitalCount),
            "29:16: " + getWarningMessage("AbstractCLASSName1", expectedCapitalCount),
            "50:11: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "56:11: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "58:21: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "60:21: " + getWarningMessage("systematicVARIABLEName", expectedCapitalCount),
            "62:21: " + getWarningMessage("SYSTEMATICVariableName", expectedCapitalCount),
            "81:20: " + getWarningMessage("serialNUMBER", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType.java"), expected);
    }

    @Test
    public void testTypeNamesForThreePermittedCapitalLetters() throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "23:16: " + getWarningMessage("FactoryWithHARDName2", expectedCapitalCount),
            "27:16: " + getWarningMessage("AbstractCLASSName2", expectedCapitalCount),
            "48:11: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "54:11: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType2.java"), expected);
    }

    @Test
    public void testTypeNamesForFourPermittedCapitalLetters() throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "46:11: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType3.java"), expected);
    }

    @Test
    public void testTypeNamesForFivePermittedCapitalLetters() throws Exception {
        final int expectedCapitalCount = 6;
        final String[] expected = {
            "46:11: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "52:11: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType4.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNames() throws Exception {
        final int expectedCapitalCount = 6;

        final String[] expected = {
            "47:11: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "53:11: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "55:21: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "57:17: " + getWarningMessage("systematicVARIABLEName", expectedCapitalCount),
            "59:17: " + getWarningMessage("SYSTEMATICVariableName", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType5.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithNoIgnores() throws Exception {
        final int expectedCapitalCount = 6;

        final String[] expected = {
            "49:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "55:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "57:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "86:16: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "93:23: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "100:22: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "107:29: " + getWarningMessage("PARAMETER", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameNoIgnore.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithNoIgnoresPart2() throws Exception {
        final int expectedCapitalCount = 6;

        final String[] expected = {
            "44:17: " + getWarningMessage("InnerClassOneVIOLATION", expectedCapitalCount),
            "49:18: " + getWarningMessage("InnerClassTwoVIOLATION", expectedCapitalCount),
            "54:24: " + getWarningMessage("InnerClassThreeVIOLATION", expectedCapitalCount),
        };
        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameNoIgnorePart2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnores() throws Exception {
        final int expectedCapitalCount = 6;

        final String[] expected = {
            "49:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "55:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "57:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnore.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresPart2() throws Exception {
        final int expectedCapitalCount = 6;

        final String[] expected = {
            "45:17: " + getWarningMessage("InnerClassOneVIOLATION", expectedCapitalCount),
            "50:18: " + getWarningMessage("InnerClassTwoVIOLATION", expectedCapitalCount),
            "55:24: " + getWarningMessage("InnerClassThreeVIOLATION", expectedCapitalCount),
        };
        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnorePart2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresFinal() throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "29:20: " + getWarningMessage("AbstractCLASSName", expectedCapitalCount),
            "50:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "56:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "58:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "79:20: "
                    + getWarningMessage("serialNUMBER", expectedCapitalCount), // not in ignore list
            "82:28: " + getWarningMessage("serial2NUMBER",
                    expectedCapitalCount), // no ignore for static
        };

        verifyWithInlineConfigParser(
                getPath(
                "InputAbbreviationAsWordInNameIgnoreFinal.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresStatic() throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "29:20: " + getWarningMessage("AbstractCLASSName", expectedCapitalCount),
            "50:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "56:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "58:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "79:20: "
                + getWarningMessage("serialNUMBER", expectedCapitalCount), // not in ignore list
            "81:26: "
                + getWarningMessage("serial1NUMBER", expectedCapitalCount), // no ignore for final
        };

        verifyWithInlineConfigParser(
                getPath(
                "InputAbbreviationAsWordInNameIgnoreStatic.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresStaticFinal() throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "29:20: " + getWarningMessage("AbstractCLASSName", expectedCapitalCount),
            "50:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "56:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "58:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "79:20: "
                    + getWarningMessage("serialNUMBER", expectedCapitalCount), // not in ignore list
            "81:26: " + getWarningMessage("serial1NUMBER",
                    expectedCapitalCount), // no ignore for final
            "83:28: " + getWarningMessage("serial2NUMBER",
                    expectedCapitalCount), // no ignore for static
        };

        verifyWithInlineConfigParser(
                getPath(
                "InputAbbreviationAsWordInNameIgnoreStaticFinal.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresNonStaticFinal() throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "26:20: " + getWarningMessage("AbstractCLASSName", expectedCapitalCount),
            "44:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "50:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "52:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "72:20: "
                    + getWarningMessage("serialNUMBER", expectedCapitalCount), // not in ignore list
            "76:34: " // no ignore for static final
                    + getWarningMessage("serial3NUMBER", expectedCapitalCount),
            "81:16: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "86:23: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "91:22: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "96:29: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath(
                "InputAbbreviationAsWordInNameIgnoreNonStaticFinal.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresNonStaticFinalPart2()
            throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "29:16: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "34:23: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "39:22: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "44:29: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "48:17: " + getWarningMessage("InnerClassOneVIOLATION", expectedCapitalCount),
            "53:18: " + getWarningMessage("InnerClassTwoVIOLATION", expectedCapitalCount),
            "58:24: " + getWarningMessage("InnerClassThreeVIOLATION", expectedCapitalCount),
        };
        verifyWithInlineConfigParser(
                getPath(
                "InputAbbreviationAsWordInNameIgnoreNonStaticFinalPart2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresFinalKeepStaticFinal()
            throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "26:20: " + getWarningMessage("AbstractCLASSName", expectedCapitalCount),
            "44:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "50:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "52:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "72:20: "
                    + getWarningMessage("serialNUMBER", expectedCapitalCount), // not in ignore list
            "75:28: " + getWarningMessage("serial2NUMBER",
                    expectedCapitalCount), // no ignore for static
            "77:34: " // no ignore for static final
                    + getWarningMessage("serial3NUMBER", expectedCapitalCount),
            "82:16: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "87:23: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "92:22: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "98:29: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnoreFinalKeepStaticFinal.java"),
                expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresStaticKeepStaticFinal()
            throws Exception {
        final int expectedCapitalCount = 5;

        final String[] expected = {
            "26:20: " + getWarningMessage("AbstractCLASSName", expectedCapitalCount),
            "45:15: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "51:15: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "53:25: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "73:20: "
                    + getWarningMessage("serialNUMBER", expectedCapitalCount), // not in ignore list
            "75:26: " + getWarningMessage("serial1NUMBER",
                    expectedCapitalCount), // no ignore for final
            "78:34: " // no ignore for static final
                    + getWarningMessage("serial3NUMBER", expectedCapitalCount),
            "83:16: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "88:23: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "93:22: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
            "98:29: "
                    + getWarningMessage("PARAMETER", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnoreStaticKeepStaticFinal.java"),
                expected);
    }

    @Test
    public void testTypeNamesForThreePermittedCapitalLettersWithOverriddenMethod()
            throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "36:20: " + getWarningMessage("overRIDDENMethod", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameOverridableMethod.java"), expected);
    }

    @Test
    public void testOverriddenMethod()
            throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "22:16: " + getWarningMessage("serialNUMBER", expectedCapitalCount),
            "31:20: " + getWarningMessage("overRIDDENMethod", expectedCapitalCount),
            "40:20: " + getWarningMessage("overRIDDENMethod", expectedCapitalCount),
            "53:20: " + getWarningMessage("overRIDDENMethod", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameOverridableMethod2.java"), expected);
    }

    @Test
    public void testTypeNamesForZeroPermittedCapitalLetter() throws Exception {
        final int expectedCapitalCount = 1;
        final String[] expected = {
            "21:16: " + getWarningMessage("NonAAAAbstractClassName6", expectedCapitalCount),
            "24:16: " + getWarningMessage("FactoryWithHARDName66", expectedCapitalCount),
            "27:16: " + getWarningMessage("AbstractCLASSName6", expectedCapitalCount),
            "45:11: " + getWarningMessage("AbstractINNERSClass", expectedCapitalCount),
            "51:11: " + getWarningMessage("WellNamedFACTORY", expectedCapitalCount),
            "53:21: " + getWarningMessage("systematicMETHODName", expectedCapitalCount),
            "55:17: " + getWarningMessage("systematicVARIABLEName", expectedCapitalCount),
            "57:17: " + getWarningMessage("SYSTEMATICVariableName", expectedCapitalCount),
            "64:7: " + getWarningMessage("RIGHT", expectedCapitalCount),
            "66:7: " + getWarningMessage("LEFT", expectedCapitalCount),
            "68:7: " + getWarningMessage("UP", expectedCapitalCount),
            "70:7: " + getWarningMessage("DOWN", expectedCapitalCount),
            "78:16: " + getWarningMessage("NonAAAAbstractClassName26", expectedCapitalCount),
            "80:16: " + getWarningMessage("serialNUMBER", expectedCapitalCount),
            "82:22: " + getWarningMessage("serial1NUMBER", expectedCapitalCount),
            "84:24: " + getWarningMessage("serial2NUMBER", expectedCapitalCount),
            "86:30: " + getWarningMessage("serial3NUMBER", expectedCapitalCount),
            "91:12: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "96:19: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "101:18: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "106:25: " + getWarningMessage("PARAMETER", expectedCapitalCount),
            "110:7: " + getWarningMessage("FIleNameFormatException6", expectedCapitalCount),
            "112:31: " + getWarningMessage("serialVersionUID", expectedCapitalCount),
        };
        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType6.java"), expected);
    }

    @Test
    public void testTypeNamesForZeroPermittedCapitalLetterPart2()
            throws Exception {
        final int expectedCapitalCount = 1;

        final String[] expected = {
            "21:9: " + getWarningMessage("userID", expectedCapitalCount),
            "31:12: " + getWarningMessage("VALUE", expectedCapitalCount),
            "36:19: " + getWarningMessage("VALUE", expectedCapitalCount),
            "41:18: " + getWarningMessage("VALUE", expectedCapitalCount),
            "46:25: " + getWarningMessage("VALUE", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType6Part2.java"), expected);

    }

    @Test
    public void testNullPointerException() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameAbstractMultisetSetCount.java"),
                expected);
    }

    @Test
    public void testAbbreviationAsWordInNameCheckEnhancedInstanceof()
            throws Exception {

        final int expectedCapitalCount = 4;

        final String[] expected = {
            "26:36: " + getWarningMessage("STRING", expectedCapitalCount),
            "28:43: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "38:41: " + getWarningMessage("ssSTRING", expectedCapitalCount),
            "42:35: " + getWarningMessage("XMLHTTP", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath(
                        "InputAbbreviationAsWordInNameCheckEnhancedInstanceof.java"),
                expected);
    }

    @Test
    public void testAbbreviationAsWordInNameCheckEnhancedInstanceofAllowXmlLength1()
            throws Exception {

        final int expectedCapitalCount = 2;

        final String[] expected = {
            "26:36: " + getWarningMessage("STRING", expectedCapitalCount),
            "28:43: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "37:39: " + getWarningMessage("aTXT", expectedCapitalCount),
            "39:41: " + getWarningMessage("ssSTRING", expectedCapitalCount),
            "43:35: " + getWarningMessage("XMLHTTP", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameCheckEnhancedInstanceofAllowXmlLength1.java"),
                expected);
    }

    @Test
    public void testAbbreviationAsWordInNameCheckRecords()
            throws Exception {

        final int expectedCapitalCount = 4;

        final String[] expected = {
            "23:11: " + getWarningMessage("myCLASS", expectedCapitalCount),
            "25:13: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "27:14: " + getWarningMessage("METHOD", expectedCapitalCount),
            "30:31: " + getWarningMessage("STRING", expectedCapitalCount),
            "32:17: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "38:12: " + getWarningMessage("myRECORD1", expectedCapitalCount),
            "38:29: " + getWarningMessage("STRING", expectedCapitalCount),
            "44:14: " + getWarningMessage("METHOD", expectedCapitalCount),
            "50:17: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "56:12: " + getWarningMessage("myRECORD2", expectedCapitalCount),
            "62:17: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "66:12: " + getWarningMessage("myRECORD3", expectedCapitalCount),
            "66:29: " + getWarningMessage("STRING", expectedCapitalCount),
            "66:41: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "66:57: " + getWarningMessage("NODES", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath(
                        "InputAbbreviationAsWordInNameCheckRecords.java"),
                expected);
    }

    @Test
    public void testAbbreviationAsWordInNameCheckRecordPatterns()
            throws Exception {

        final int expectedCapitalCount = 4;

        final String[] expected = {
            "23:39: " + getWarningMessage("POINT", expectedCapitalCount),
            "27:60: " + getWarningMessage("COLOR", expectedCapitalCount),
            "31:53: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "31:71: " + getWarningMessage("STRING", expectedCapitalCount),
            "39:52: " + getWarningMessage("COLOR", expectedCapitalCount),
            "40:52: " + getWarningMessage("INTEGER", expectedCapitalCount),
            "40:68: " + getWarningMessage("COLOR", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputAbbreviationAsWordInNameCheckRecordPatterns.java"),
                expected);
    }

    private String getWarningMessage(String typeName, int expectedCapitalCount) {
        return getCheckMessage(MSG_KEY, typeName, expectedCapitalCount);
    }

    @Test
    public void testReceiver() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameReceiver.java"),
                expected);
    }

    @Test
    public void testInputAbbreviationAsWordInNameTypeSnakeStyle() throws Exception {
        final String[] expected = {
            "21:20: " + getWarningMessage("FLAG_IS_FIRST_RUN", 4),
            "24:17: " + getWarningMessage("HYBRID_LOCK_PATH", 4),
            "29:17: " + getWarningMessage("__DEMOS__TESTS_VAR", 4),
            "36:16: " + getWarningMessage("TESTING_FAM_23456", 4),
            "41:16: " + getWarningMessage("TESTING_23456_FAM", 4),
            "46:16: " + getWarningMessage("_234VIOLATION", 4),
            "49:16: " + getWarningMessage("VIOLATION23456", 4),
            "80:21: " + getWarningMessage("getIsFIRST_Run", 4),
            "85:21: " + getWarningMessage("getBoolean_VALUES", 4),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameTypeSnakeStyle.java"), expected);
    }

    @Test
    public void testAnnotation() throws Exception {
        final String[] expected = {
            "26:12: " + getWarningMessage("readMETHOD", 4),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameAnnotation.java"), expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "19:5: " + getWarningMessage("useHTTPSConnection", expectedCapitalCount),
            "25:9: " + getWarningMessage("localHTTPSConnection", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "InputAbbreviationAsWordInNameCompactSourceFile.java"), expected);
    }

    @Test
    public void testAbbreviationAsWordInNameCompactSourceFileDefault() throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "19:5: " + getWarningMessage("useHTTPSConnection", expectedCapitalCount),
            "25:9: " + getWarningMessage("localHTTPSConnection", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                        + "InputAbbreviationAsWordInNameCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testAbbreviationAsWordInNameCompactSourceFileProperties1() throws Exception {
        final int expectedCapitalCount = 2;

        final String[] expected = {
            "21:5: " + getWarningMessage("useXMLParser", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                        + "InputAbbreviationAsWordInNameCompactSourceFileProperties1.java"),
                expected);
    }

    @Test
    public void testAbbreviationAsWordInNameCompactSourceFileProperties2() throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "19:11: " + getWarningMessage("myHTTPSField", expectedCapitalCount),
            "22:12: " + getWarningMessage("myHTTPSOther", expectedCapitalCount),
            "25:18: " + getWarningMessage("myHTTPSThird", expectedCapitalCount),
            "29:10: " + getWarningMessage("myHTTPSMethod", expectedCapitalCount),
            "35:17: " + getWarningMessage("myHTTPSMethod", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/"
                        + "InputAbbreviationAsWordInNameCompactSourceFileProperties2.java"),
                expected);
    }

    @Test
    public void testDefaultPart2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameTypePart2.java"), expected);
    }

    @Test
    public void testTypeNamesForThreePermittedCapitalLettersPart2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType2Part2.java"), expected);
    }

    @Test
    public void testTypeNamesForFourPermittedCapitalLettersPart2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType3Part2.java"), expected);
    }

    @Test
    public void testTypeNamesForFivePermittedCapitalLettersPart2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType4Part2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesPart2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameType5Part2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresFinalPart2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnoreFinalPart2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresStaticPart2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnoreStaticPart2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresStaticFinalPart2()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnoreStaticFinalPart2.java"), expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresFinalKeepStaticFinalPart2()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnoreFinalKeepStaticFinalPart2.java"),
                expected);
    }

    @Test
    public void testTypeAndVariablesAndMethodNamesWithIgnoresStaticKeepStaticFinalPart2()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameIgnoreStaticKeepStaticFinalPart2.java"),
                expected);
    }

    @Test
    public void testDigitsInAllowedAbbreviations() throws Exception {
        final int expectedCapitalCount = 2;

        final String[] expected = {
            "27:12: " + getWarningMessage("myHTMLField", expectedCapitalCount),
            "50:19: " + getWarningMessage("getXYZ3Dtest", expectedCapitalCount),
            "55:19: " + getWarningMessage("getSLF4JDKLogger", expectedCapitalCount),
            "60:19: " + getWarningMessage("getSLF4jdk", expectedCapitalCount),
            "65:19: " + getWarningMessage("getHTMLParser", expectedCapitalCount),
            "73:18: " + getWarningMessage("UTF8Codec", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameDigits.java"), expected);
    }

    @Test
    public void testDigitsInAllowedAbbreviationsClassNames() throws Exception {
        final int expectedCapitalCount = 4;

        final String[] expected = {
            "34:7: " + getWarningMessage("XHTML12Runner", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameDigitsClassNames.java"), expected);
    }

    @Test
    public void testDigitsInAllowedAbbreviationsOverlapping() throws Exception {
        final int expectedCapitalCount = 1;

        final String[] expected = {
            "33:19: " + getWarningMessage("getAB1JDKValue", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameDigitsOverlapping.java"), expected);
    }

    @Test
    public void testDigitsInAllowedAbbreviationsOverlappingReverseOrder() throws Exception {
        final int expectedCapitalCount = 1;

        final String[] expected = {
            "29:19: " + getWarningMessage("getAB1JDKValue", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameDigitsOverlappingReverseOrder.java"),
                expected);
    }

    @Test
    public void testDigitsInAllowedAbbreviationsTerms() throws Exception {
        final int expectedCapitalCount = 2;

        final String[] expected = {
            "29:19: " + getWarningMessage("getPIXEL3XYZTest", expectedCapitalCount),
            "34:19: " + getWarningMessage("getXMLValue", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameDigitsTerms.java"), expected);
    }

    @Test
    public void testDigitsInAllowedAbbreviationsInsideWords() throws Exception {
        final int expectedCapitalCount = 2;

        final String[] expected = {
            "41:19: " + getWarningMessage("getUTF8XYZValue", expectedCapitalCount),
            "46:19: " + getWarningMessage("getABC3D_Value", expectedCapitalCount),
        };

        verifyWithInlineConfigParser(
                getPath("InputAbbreviationAsWordInNameDigitsInsideWords.java"), expected);
    }

}
