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
import static com.puppycrawl.tools.checkstyle.checks.whitespace.EmptyLineSeparatorCheck.MSG_EXTRA_SEMICOLON;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.EmptyLineSeparatorCheck.MSG_MULTIPLE_LINES;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.EmptyLineSeparatorCheck.MSG_MULTIPLE_LINES_AFTER;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.EmptyLineSeparatorCheck.MSG_MULTIPLE_LINES_INSIDE;
import static com.puppycrawl.tools.checkstyle.checks.whitespace.EmptyLineSeparatorCheck.MSG_SHOULD_BE_SEPARATED;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class EmptyLineSeparatorCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/whitespace/emptylineseparator";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final EmptyLineSeparatorCheck checkObj = new EmptyLineSeparatorCheck();
        assertWithMessage("EmptyLineSeparatorCheck#getRequiredTokens should return empty array "
                + "by default")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(CommonUtil.EMPTY_INT_ARRAY);
    }

    @Test
    public void testMultipleLinesEmptyWithJavadoc() throws Exception {

        final String[] expected = {
            "27:3: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "43:3: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "51:3: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "56:3: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "65:3: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "75:13: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "86:3: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "93:3: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "99:3: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
        };
        verifyWithInlineXmlConfig(
                getPath("InputEmptyLineSeparatorWithJavadoc.java"), expected);
    }

    @Test
    public void testMultipleLinesEmptyWithJavadoc2() throws Exception {

        final String[] expected = {
            "65:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "70:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "75:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "85:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "96:7: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "107:7: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
        };
        verifyWithInlineXmlConfig(
                getPath("InputEmptyLineSeparatorWithJavadoc2.java"), expected);
    }

    @Test
    public void testSeparationOfClassAndPackageWithComment() throws Exception {

        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "//"),
            "13:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };

        verifyWithInlineXmlConfig(
                getPath("InputEmptyLineSeparatorClassPackageSeparation.java"), expected);
    }

    /**
     * The target file stays without an inline config header so that a TYPE-child token
     * can land at line 2 and keep the boundary check in
     * EmptyLineSeparatorCheck#isTwoPrecedingPreviousLinesFromCommentEmpty covered.
     * The check config is provided by a sidecar file.
     */
    @Test
    public void testCompactNoPackage() throws Exception {
        final String[] expected = {
            "7:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "11:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "16:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "20:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "25:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "29:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "34:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputEmptyLineSeparatorCompactNoPackageConfig.java"),
                getNonCompilablePath("InputEmptyLineSeparatorCompactNoPackage.java"),
                expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "16:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
            "17:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
            "23:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputEmptyLineSeparatorCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileMultipleEmptyLines() throws Exception {
        final String[] expected = {
            "18:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "22:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                    "compact/InputEmptyLineSeparatorCompactSourceFileMultipleEmptyLines.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "16:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
            "17:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
            "27:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputEmptyLineSeparatorCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "20:22: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "27:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputEmptyLineSeparatorCompactSourceFileProperties.java"),
                expected);
    }

    @Test
    public void testMethodInAnonymousClass() throws Exception {
        final String[] expected = {
            "21:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMethodInAnonymousClass.java"), expected);
    }

    /**
     * The target file must stay a single line so the check's one-line handling
     * is what is being tested. The check config therefore lives in a sidecar file.
     */
    @Test
    public void testMultipleEmptyLinesInOneLine() throws Exception {
        final String[] expected = {
            "1:79: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputEmptyLineSeparatorOneLineConfig.java"),
                getPath("InputEmptyLineSeparatorOneLine.java"),
                expected);
    }

    @Test
    public void testDefault() throws Exception {

        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "import"),
            "31:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
            "34:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
            "35:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "STATIC_INIT"),
            "39:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "INSTANCE_INIT"),
            "53:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CTOR_DEF"),
            "58:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "75:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "106:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "INTERFACE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparator.java"), expected);
    }

    @Test
    public void testDefaultClasses() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorClasses.java"), expected);
    }

    @Test
    public void testEmptyLineSeparatorException() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorException.java"), expected);
    }

    @Test
    public void testAllowNoEmptyLineBetweenFields() throws Exception {

        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "import"),
            "31:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
            "35:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "STATIC_INIT"),
            "39:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "INSTANCE_INIT"),
            "53:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CTOR_DEF"),
            "58:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "75:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "106:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "INTERFACE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparator2.java"), expected);
    }

    @Test
    public void testAllowNoEmptyLineBetweenFieldsClasses() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparator2Classes.java"), expected);
    }

    @Test
    public void testHeader() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorHeader.java"), expected);
    }

    @Test
    public void testMultipleEmptyLinesBetweenClassMembers() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "package"),
            "17:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "import"),
            "22:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "CLASS_DEF"),
            "26:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "31:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "36:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "38:33: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "}"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleEmptyLines.java"), expected);
    }

    @Test
    public void testFormerArrayIndexOutOfBounds() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorFormerException.java"), expected);
    }

    @Test
    public void testAllowMultipleFieldInClass() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleFieldsInClass.java"), expected);
    }

    @Test
    public void testMultiVariableDeclaration() throws Exception {
        final String[] expected = {
            "22:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultiVariableDeclaration.java"), expected);
    }

    @Test
    public void testMultiVariableDeclarationAllowNoEmptyLine() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultiVariableDeclarationAllowNoEmptyLine.java"),
                expected);
    }

    @Test
    public void testAllowMultipleImportSeparatedFromPackage() throws Exception {
        final String[] expected = {
            "13:78: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "import"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleImportEmptyClass.java"),
            expected);
    }

    @Test
    public void testImportSeparatedFromPackage() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorImportSeparatedFromPackage.java"),
            expected);
    }

    @Test
    public void testStaticImport() throws Exception {
        final String[] expected = {
            "17:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorStaticImport.java"),
            expected);
    }

    @Test
    public void testModuleImport() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputEmptyLineSeparatorModuleImport.java"),
            expected);
    }

    @Test
    public void testModuleImportSeparated() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputEmptyLineSeparatorModuleImportSeparated.java"),
            expected);
    }

    @Test
    public void testModuleImportMultipleEmptyLines() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "import"),
            "21:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputEmptyLineSeparatorModuleImportMultipleEmptyLines.java"),
            expected);
    }

    @Test
    public void testBlockCommentNotSeparatedFromPackage() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "/*"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorBlockCommentUnderPackage.java"),
            expected);
    }

    @Test
    public void testSingleCommentNotSeparatedFromPackage() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorSingleCommentUnderPackage.java"),
            expected);
    }

    @Test
    public void testClassDefinitionNotSeparatedFromPackage() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorModifierUnderPackage.java"),
            expected);
    }

    @Test
    public void testCommentAfterPackageWithImports() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorSingleLineCommentAfterPackage.java"),
                expected);
    }

    @Test
    public void testJavadocCommentAfterPackageWithImports() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "/*"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorJavadocCommentAfterPackage.java"),
                expected);
    }

    @Test
    public void testPackageImportsClassInSingleLine() throws Exception {
        final String[] expected = {
            "13:79: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "import"),
            "13:101: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorPackageImportClassInOneLine.java"),
                expected);
    }

    @Test
    public void testEmptyLineAfterPackageForPackageAst() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "/*"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEmptyLineAfterPackageForPackageAst.java"),
                expected);
    }

    @Test
    public void testEmptyLineAfterPackageForImportAst() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEmptyLineAfterPackageForImportAst.java"),
                expected);
    }

    @Test
    public void testClassDefinitionAndCommentNotSeparatedFromPackage() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "//"),
            "15:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        final String testFile =
            "InputEmptyLineSeparatorClassDefinitionAndCommentNotSeparatedFromPackage.java";
        verifyWithInlineConfigParser(
                getPath(testFile), expected);
    }

    @Test
    public void testBlockCommentSeparatedFromPackage() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorBlockCommentSeparatedFromPackage.java"),
            expected);
    }

    @Test
    public void testSingleCommentSeparatedFromPackage() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorSingleCommentSeparatedFromPackage.java"),
            expected);
    }

    @Test
    public void testEnumMembers() throws Exception {
        final String[] expected = {
            "22:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "27:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "28:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
            "31:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "CTOR_DEF"),
            "36:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "STATIC_INIT"),
            "40:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "STATIC_INIT"),
        };
        verifyWithInlineConfigParser(
            getPath("InputEmptyLineSeparatorEnumMembers.java"), expected
        );
    }

    @Test
    public void testEmptyLineWithEnumConstant() throws Exception {
        final String[] expected = {
            "20:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "24:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "28:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "32:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "41:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "50:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "68:7: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEnumConstant.java"), expected
        );
    }

    @Test
    public void testEmptyLineWithEnumConstantWithDefaultProperties() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEnumConstantDefault.java"), expected
        );
    }

    @Test
    public void testEmptyLineWithEnum() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_DEF"),
            "23:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_DEF"),
            "27:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "27:23: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "ENUM_CONSTANT_DEF"),
            "39:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "42:9: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "ENUM_CONSTANT_DEF"),
            "42:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "52:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "76:9: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "ENUM_CONSTANT_DEF"),
            "91:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "94:13: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "97:21: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "113:9: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "ENUM_CONSTANT_DEF"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEnum.java"), expected);
    }

    @Test
    public void testEmptyLineSeparatorEnumSharedLine() throws Exception {
        final String[] expected = {
            "21:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
            "28:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_CONSTANT_DEF"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEnumSharedLine.java"), expected);
    }

    @Test
    public void testEmptyLineBetweenEnumConstantWithComments() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "34:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "39:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "47:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "53:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "57:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "62:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "ENUM_DEF"),
            "65:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "71:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "77:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "86:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "97:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "107:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEnumWithComments.java"), expected);
    }

    @Test
    public void testEmptyLineBetweenEnumConstantWithJavadoc() throws Exception {
        final String[] expected = {
            "20:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "26:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "32:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "35:9: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "ENUM_CONSTANT_DEF"),
            "44:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "55:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "61:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "70:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "77:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "86:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "103:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "115:9: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "ENUM_CONSTANT_DEF"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEnumWithJavadoc.java"), expected);
    }

    @Test
    public void testEmptyLineWithEnumMembersWithJavadoc() throws Exception {
        final String[] expected = {
            "20:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "32:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "57:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "64:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "69:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "76:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "81:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "90:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "98:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "111:9: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorEnumMembersWithJavadoc.java"),
                expected);
    }

    @Test
    public void testInterfaceFields() throws Exception {
        final String[] expected = {
            "21:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "25:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "34:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "38:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "45:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
        };
        verifyWithInlineConfigParser(
            getPath("InputEmptyLineSeparatorInterfaceFields.java"), expected
        );
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final EmptyLineSeparatorCheck emptyLineSeparatorCheckObj = new EmptyLineSeparatorCheck();
        final int[] actual = emptyLineSeparatorCheckObj.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.PACKAGE_DEF,
            TokenTypes.IMPORT,
            TokenTypes.STATIC_IMPORT,
            TokenTypes.MODULE_IMPORT,
            TokenTypes.CLASS_DEF,
            TokenTypes.INTERFACE_DEF,
            TokenTypes.ENUM_DEF,
            TokenTypes.ENUM_CONSTANT_DEF,
            TokenTypes.STATIC_INIT,
            TokenTypes.INSTANCE_INIT,
            TokenTypes.METHOD_DEF,
            TokenTypes.CTOR_DEF,
            TokenTypes.VARIABLE_DEF,
            TokenTypes.RECORD_DEF,
            TokenTypes.COMPACT_CTOR_DEF,
            TokenTypes.ANNOTATION_FIELD_DEF,
        };
        assertWithMessage("Default acceptable tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    /**
     * Verifies the default tokens of the check directly. A verify method is not used, as an input
     * file can only show the default tokens that produce violations, not the full default list.
     */
    @Test
    public void testGetDefaultTokens() {
        final EmptyLineSeparatorCheck emptyLineSeparatorCheckObj = new EmptyLineSeparatorCheck();
        final int[] actual = emptyLineSeparatorCheckObj.getDefaultTokens();
        final int[] expected = {
            TokenTypes.PACKAGE_DEF,
            TokenTypes.IMPORT,
            TokenTypes.STATIC_IMPORT,
            TokenTypes.MODULE_IMPORT,
            TokenTypes.CLASS_DEF,
            TokenTypes.INTERFACE_DEF,
            TokenTypes.ENUM_DEF,
            TokenTypes.ENUM_CONSTANT_DEF,
            TokenTypes.STATIC_INIT,
            TokenTypes.INSTANCE_INIT,
            TokenTypes.METHOD_DEF,
            TokenTypes.CTOR_DEF,
            TokenTypes.VARIABLE_DEF,
            TokenTypes.RECORD_DEF,
            TokenTypes.COMPACT_CTOR_DEF,
        };
        assertWithMessage("Default tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testPrePreviousLineEmptiness() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorPrePreviousLineEmptiness.java"), expected);
    }

    /**
     * The target file stays without an inline config header so that the package
     * declaration keeps sitting at line 3 with two blank lines above it, keeping
     * the boundary check in EmptyLineSeparatorCheck#isPrePreviousLineEmpty
     * covered. The check config is provided by a sidecar file.
     */
    @Test
    public void testPrePreviousLineIsEmpty() throws Exception {
        final String[] expected = {
            "3:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "package"),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputEmptyLineSeparatorPrePreviousLineIsEmptyConfig.java"),
                getPath("InputEmptyLineSeparatorPrePreviousLineIsEmpty.java"),
                expected);
    }

    @Test
    public void testPreviousLineEmptiness() throws Exception {
        final String[] expected = {
            "21:30: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "26:5: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "32:67: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "41:48: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "51:21: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorPreviousLineEmptiness.java"), expected);
    }

    @Test
    public void testDisAllowMultipleEmptyLinesInsideClassMembers() throws Exception {
        final String[] expected = {
            "18:11: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "30:11: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "36:11: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "41:35: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "46:11: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "53:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleEmptyLinesInside.java"),
                expected);
    }

    @Test
    public void testDisAllowMultipleEmptyLinesInsideClassMembers1() throws Exception {
        final String[] expected = {
            "23:27: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "26:19: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "31:64: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "36:19: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorInsideClassMembers.java"),
                expected);
    }

    @Test
    public void testAllowMultipleEmptyLinesInsideClassMembers() throws Exception {
        final String[] expected = {
            "53:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleEmptyLinesInside2.java"),
                expected);
    }

    @Test
    public void testImportsAndStaticImports() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorImports.java"), expected);
    }

    @Test
    public void testAllowPackageAnnotation() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("packageinfo/test1/package-info.java"),
                expected);
    }

    @Test
    public void testAllowJavadocBeforePackage() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("packageinfo/test2/package-info.java"),
                expected);
    }

    @Test
    public void testDisAllowBlockCommentBeforePackage() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
        };
        verifyWithInlineConfigParser(
                getPath("packageinfo/test3/package-info.java"),
                expected);
    }

    @Test
    public void testAllowSingleLineCommentPackage() throws Exception {
        final String[] expected = {
            "16:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
        };
        verifyWithInlineConfigParser(
                getPath("packageinfo/test4/package-info.java"),
                expected);
    }

    @Test
    public void testBlockCommentsBeforePackage() throws Exception {
        final String[] expected = {
            "16:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
        };
        verifyWithInlineConfigParser(
                getPath("packageinfo/test5/package-info.java"),
                expected);
    }

    @Test
    public void testNonPackageInfoWithJavadocBeforePackage() throws Exception {
        final String[] expected = {
            "15:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorNonPackageInfoWithJavadocBeforePackage.java"),
                expected);
    }

    @Test
    public void testClassOnly() throws Exception {
        final String[] expected = {
            "51:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleEmptyLinesInside3.java"),
                expected);
    }

    @Test
    public void testLineSeparationBeforeComments() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
            "16:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "20:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "import"),
            "25:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "32:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "43:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "60:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "71:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "76:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "import"),
            "82:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "86:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "/*"),
            "94:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "102:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "111:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithComments.java"), expected);
    }

    @Test
    public void testLineSeparationBeforeCommentsFields() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "23:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "30:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "44:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "58:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "78:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "86:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithCommentsFields.java"), expected);
    }

    @Test
    public void testLineSeparationBeforeCommentsMethods() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "25:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "35:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "51:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithCommentsMethods.java"), expected);
    }

    @Test
    public void testLineSeparationBeforeCommentsClasses() throws Exception {
        final String[] expected = {
            "20:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "CLASS_DEF"),
            "26:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "30:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "36:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "48:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "62:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithCommentsClasses.java"), expected);
    }

    @Test
    public void testLineSeparationBeforeCommentsInterfaces() throws Exception {
        final String[] expected = {
            "21:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "24:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "INTERFACE_DEF"),
            "29:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithCommentsInterfaces.java"), expected);
    }

    @Test
    public void testLineSeparationBeforeCommentsEnums() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "27:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "40:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
            "45:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "//"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithCommentsEnums.java"), expected);
    }

    @Test
    public void testIgnoreEmptyLinesBeforeCommentsWhenItIsAllowed() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithComments2.java"), expected);
    }

    @Test
    public void testIgnoreEmptyLinesBeforeCommentsWhenItIsAllowedFields() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithComments2Fields.java"), expected);
    }

    @Test
    public void testIgnoreEmptyLinesBeforeCommentsWhenItIsAllowedMethods() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithComments2Methods.java"), expected);
    }

    @Test
    public void testIgnoreEmptyLinesBeforeCommentsWhenItIsAllowedClasses() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithComments2Classes.java"), expected);
    }

    @Test
    public void testIgnoreEmptyLinesBeforeCommentsWhenItIsAllowedInterfaces() throws Exception {
        final String[] expected = {
            "24:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "INTERFACE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithComments2Interfaces.java"), expected);
    }

    @Test
    public void testIgnoreEmptyLinesBeforeCommentsWhenItIsAllowedEnums() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithComments2Enums.java"), expected);
    }

    @Test
    public void testNoViolationsOnEmptyLinesBeforeComments() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorNoViolationOnEmptyLineBeforeComments.java"),
                expected);
    }

    @Test
    public void testNoViolationsOnEmptyLinesBeforeCommentsFields() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorNoViolationOnEmptyLineBeforeCommentsFields.java"),
                expected);
    }

    @Test
    public void testNoViolationsOnEmptyLinesBeforeCommentsMethods() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorNoViolationOnEmptyLineBeforeCommentsMethods.java"),
                expected);
    }

    @Test
    public void testNoViolationsOnEmptyLinesBeforeCommentsClasses() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorNoViolationOnEmptyLineBeforeCommentsClasses.java"),
                expected);
    }

    @Test
    public void testNoViolationsOnEmptyLinesBeforeCommentsInterfaces() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
            getPath(
                "InputEmptyLineSeparatorNoViolationOnEmptyLineBeforeCommentsInterfaces.java"),
            expected);
    }

    @Test
    public void testNoViolationsOnEmptyLinesBeforeCommentsEnums() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorNoViolationOnEmptyLineBeforeCommentsEnums.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorRecordsAndCompactCtors() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
            "18:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "RECORD_DEF"),
            "20:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "21:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "COMPACT_CTOR_DEF"),
            "22:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CTOR_DEF"),
            "23:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "STATIC_INIT"),
            "25:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "RECORD_DEF"),
            "26:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
            "28:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "29:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CTOR_DEF"),
            "30:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CTOR_DEF"),
            "35:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "COMPACT_CTOR_DEF"),
            "36:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "41:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "COMPACT_CTOR_DEF"),
            "42:9: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
        };

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorRecordsAndCompactCtors.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorRecordsAndCompactCtorsNoEmptyLines() throws Exception {

        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "package"),
            "17:27: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "23:29: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
        };

        verifyWithInlineConfigParser(
                getPath(
                        "InputEmptyLineSeparatorRecordsAndCompactCtorsNoEmptyLines.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorMultipleSingleTypeVariables() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorSingleTypeVariables.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorEmptyLinesInsideClassMembersRecursive() throws Exception {
        final String[] expected = {
            "27:15: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorRecursive.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorNewMethodDef() throws Exception {
        final String[] expected = {
            "29:34: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "38:26: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorNewMethodDef.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorPostFixCornerCases() throws Exception {
        final String[] expected = {
            "18:19: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "32:29: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "43:29: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorPostFixCornerCases.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorAnnotation() throws Exception {
        final String[] expected = {
            "18:22: " + getCheckMessage(MSG_MULTIPLE_LINES_AFTER, "}"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorAnnotations.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorAnnotationMembers() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "ANNOTATION_FIELD_DEF"),
            "21:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "ANNOTATION_FIELD_DEF"),
            "24:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "ANNOTATION_FIELD_DEF"),
            "27:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorAnnotationMembers.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparatorWithEmoji() throws Exception {

        final String[] expected = {
            "22:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "27:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
            "33:15: " + getCheckMessage(MSG_MULTIPLE_LINES_INSIDE),
            "41:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorWithEmoji.java"),
                expected);
    }

    @Test
    public void testMultipleLines() throws Exception {
        final String[] expected = {
            "24:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "29:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "31:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
            "39:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "51:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "60:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "76:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "83:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "CLASS_DEF"),
            "94:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleLines.java"),
                expected);
    }

    @Test
    public void testMultipleLines2() throws Exception {
        final String[] expected = {
            "15:1: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "CLASS_DEF"),
            "29:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "METHOD_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleLines2.java"),
                expected);
    }

    @Test
    public void testMultipleLines3() throws Exception {
        final String[] expected = {
            "24:5: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleLines3.java"),
                expected);
    }

    @Test
    public void testMultipleLines4() throws Exception {
        final String[] expected = {
            "25:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
            "36:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "METHOD_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorMultipleLines4.java"),
                expected);
    }

    @Test
    public void testEmptyLineSeparator() throws Exception {
        final String[] expected = {
            "16:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "package"),
            "21:1: " + getCheckMessage(MSG_MULTIPLE_LINES, "CLASS_DEF"),
            "25:5: " + getCheckMessage(MSG_MULTIPLE_LINES, "VARIABLE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparator3.java"),
                expected
        );
    }

    @Test
    public void testExtraSemicolon() throws Exception {
        final String[] expected = {
            "17:3: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
            "22:4: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
            "25:3: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
            "28:3: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
            "31:17: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
            "36:3: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
            "43:3: " + getCheckMessage(MSG_SHOULD_BE_SEPARATED, "VARIABLE_DEF"),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorExtraSemicolon.java"),
                expected
        );
    }

    @Test
    public void testExtraSemicolonAfterImport() throws Exception {
        final String[] expected = {
            "16:1: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorExtraSemicolonImport.java"),
                expected
        );
    }

    @Test
    public void testExtraSemicolonAfterPackage() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(MSG_EXTRA_SEMICOLON),
        };
        verifyWithInlineConfigParser(
                getPath("InputEmptyLineSeparatorExtraSemicolonPackage.java"),
                expected
        );
    }

}
