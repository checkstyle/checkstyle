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

package com.puppycrawl.tools.checkstyle.checks.annotation;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.annotation.MissingDeprecatedCheck.MSG_KEY_ANNOTATION_MISSING_DEPRECATED;
import static com.puppycrawl.tools.checkstyle.checks.annotation.MissingDeprecatedCheck.MSG_KEY_JAVADOC_DUPLICATE_TAG;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.JavadocCommentsTokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class MissingDeprecatedCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/annotation/missingdeprecated";
    }

    @Test
    public void testGetDefaultJavadocTokens() {
        final MissingDeprecatedCheck missingDeprecatedCheck =
                new MissingDeprecatedCheck();
        final int[] expected = {
            JavadocCommentsTokenTypes.JAVADOC_CONTENT,
        };

        assertWithMessage("Default javadoc tokens are invalid")
                .that(missingDeprecatedCheck.getDefaultJavadocTokens())
                .isEqualTo(expected);
    }

    @Test
    public void testGetRequiredJavadocTokens() {
        final MissingDeprecatedCheck checkObj = new MissingDeprecatedCheck();
        final int[] expected = {
            JavadocCommentsTokenTypes.JAVADOC_CONTENT,
        };
        assertWithMessage("Default required javadoc tokens are invalid")
                .that(checkObj.getRequiredJavadocTokens())
                .isEqualTo(expected);
    }

    /**
     * Tests that members that are only deprecated via javadoc are flagged.
     */
    @Test
    public void testBadDeprecatedAnnotation() throws Exception {

        final String[] expected = {
            "15: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "20: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "28: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "35: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "40: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "47: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "52: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "60: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "65: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedBadDeprecated.java"), expected);
    }

    /**
     * Tests that members that are only deprecated via the annotation are flagged.
     */
    @Test
    public void testBadDeprecatedJavadoc() throws Exception {

        final String[] expected = {
            "30: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "40: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "51: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "59: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedBadJavadoc.java"), expected);
    }

    /**
     * Tests various special deprecation conditions such as duplicate or empty tags.
     */
    @Test
    public void testSpecialCaseDeprecated() throws Exception {

        final String[] expected = {
            "13: " + getCheckMessage(MSG_KEY_JAVADOC_DUPLICATE_TAG, "@deprecated"),
            "21: " + getCheckMessage(MSG_KEY_JAVADOC_DUPLICATE_TAG, "@deprecated"),
            "23: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "28: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "41: " + getCheckMessage(MSG_KEY_JAVADOC_DUPLICATE_TAG, "@deprecated"),
            "50: " + getCheckMessage(MSG_KEY_JAVADOC_DUPLICATE_TAG, "@deprecated"),
            "59: " + getCheckMessage(MSG_KEY_JAVADOC_DUPLICATE_TAG, "@deprecated"),
            "95: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "102: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "109: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedSpecialCase.java"), expected);
    }

    /**
     * Tests that good forms of deprecation are not flagged.
     */
    @Test
    public void testGoodDeprecated() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedGood.java"), expected);
    }

    @Test
    public void testRecordComponentJavadoc() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedRecordComponent.java"), expected);
    }

    @Test
    public void testRecordComponentDeprecatedTag() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedRecordComponentDeprecatedTag.java"), expected);
    }

    @Test
    public void testRecordComponentAnnotation() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getNonCompilablePath("InputMissingDeprecatedRecordComponentAnnotation.java"), expected);
    }

    @Test
    public void testEnumConstantJavadoc() throws Exception {

        final String[] expected = {
            "19: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedEnumConstant.java"), expected);
    }

    @Test
    public void testTwoInJavadocWithoutAnnotation() throws Exception {

        final String[] expected = {
            "18: " + getCheckMessage(MSG_KEY_JAVADOC_DUPLICATE_TAG, "@deprecated"),
            "22: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedClass.java"), expected);
    }

    @Test
    public void testEmptyJavadocLine() throws Exception {

        final String[] expected = {
            "18: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedMethod.java"), expected);
    }

    @Test
    public void testPackageInfo() throws Exception {

        final String[] expected = {
            "9: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("package-info.java"), expected);
    }

    @Test
    public void testPackageInfoWithDeprecatedAnnotation() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("annotated/package-info.java"), expected);
    }

    @Test
    public void testTopLevelClassWithoutModifiers() throws Exception {
        final String[] expected = {
            "13: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };
        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedTopLevelClass.java"), expected);
    }

    @Test
    public void testDepPackageInfoBelowComment() throws Exception {

        final String[] expected = {
            "14: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedAbovePackage.java"), expected);
    }

    @Test
    public void testPackageInfoBelowComment() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedSingleComment.java"), expected);
    }

    @Test
    public void testPackageInfoWithTagBelowComment() throws Exception {

        final String[] expected = {
            "13: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getPath("InputMissingDeprecatedTagPackageBelowComment.java"), expected);
    }

    @Test
    public void testModuleInfo() throws Exception {

        final String[] expected = {
            "12: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("module-info/expected/module-info.java"), expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "15: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "30: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "42: " + getCheckMessage(MSG_KEY_JAVADOC_DUPLICATE_TAG, "@deprecated"),
            "51: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
            "60: " + getCheckMessage(MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputMissingDeprecatedCompactSourceFile.java"),
                expected);
    }

}
