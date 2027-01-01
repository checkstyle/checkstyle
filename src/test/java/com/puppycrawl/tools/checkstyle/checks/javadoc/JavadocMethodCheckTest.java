///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2027 the original author or authors.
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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.AbstractJavadocCheck.MSG_KEY_UNCLOSED_HTML_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_DUPLICATE_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_EXPECTED_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_INVALID_INHERIT_DOC;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_RETURN_EXPECTED;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_UNUSED_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_UNUSED_TAG_GENERAL;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.JavadocCommentsTokenTypes;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class JavadocMethodCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/javadocmethod";
    }

    @Test
    public void testModuleIdAcrossLoggingPaths() throws Exception {
        final String[] expectedUnfiltered = {
            "29:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "33:9: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "unused"),
            "39: " + getCheckMessage(MSG_KEY_UNCLOSED_HTML_TAG, "p"),
            "47:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        final String[] expectedFiltered = {
            "47:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        verifyFilterWithInlineConfigParser(getPath("InputJavadocMethodModuleId.java"),
                expectedUnfiltered, expectedFiltered);
    }

    @Test
    public void testTabColumns() throws Exception {
        final String[] expected = {
            "15:8: " + getCheckMessage(MSG_DUPLICATE_TAG, "@param"),
            "21:12: " + getCheckMessage(MSG_DUPLICATE_TAG, "@return"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTabColumns.java"), expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final JavadocMethodCheck javadocMethodCheck = new JavadocMethodCheck();

        final int[] actual = javadocMethodCheck.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.METHOD_DEF,
            TokenTypes.CTOR_DEF,
            TokenTypes.ANNOTATION_FIELD_DEF,
            TokenTypes.COMPACT_CTOR_DEF,
        };

        assertWithMessage("Default acceptable tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void extendAnnotationTest() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodExtendAnnotation.java"), expected);
    }

    @Test
    public void testThrowsTagBeforeMatchingParameterName() throws Exception {
        verifyWithInlineConfigParser(getPath("InputJavadocMethodThrowsBeforeParam.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testExcludedSurroundingType() throws Exception {
        verifyWithInlineConfigParser(getPath("InputJavadocMethodExcludedSurroundingType.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void allowedAnnotationsTest() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodAllowedAnnotations.java"), expected);
    }

    @Test
    public void testThrowsDetectionOne() throws Exception {
        final String[] expected = {
            "26:19: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "UnsupportedOperationException"),
            "38:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "UnsupportedOperationException"),
            "42:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "IllegalArgumentException"),
            "56:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "UnsupportedOperationException"),
            "61:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "IllegalArgumentException"),
            "73:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "UnsupportedOperationException"),
            "77:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "IllegalArgumentException"),
            "89:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "UnsupportedOperationException"),
            "93:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "IllegalArgumentException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodThrowsDetectionOne.java"), expected);
    }

    @Test
    public void testThrowsDetectionTwo() throws Exception {
        final String[] expected = {
            "27:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "IllegalArgumentException"),
            "42:31: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "IllegalArgumentException"),
            "55:19: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "UnsupportedOperationException"),
            "71:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "RuntimeException"),
            "85:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "RuntimeException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodThrowsDetectionTwo.java"), expected);
    }

    @Test
    public void testThrowsNoIdentifier() throws Exception {
        verifyWithInlineConfigParser(
                getJavadocWithErrorPath("InputJavadocMethodThrowsDetectionTwo.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testExtraThrowsOne() throws Exception {
        final String[] expected = {
            "51:56: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalStateException"),
            "67:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
            "80:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
            "93:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "java.lang.IllegalArgumentException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodExtraThrowsOne.java"), expected);
    }

    @Test
    public void testExtraThrowsTwo() throws Exception {
        final String[] expected = {
            "46:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "FileNotFoundException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodExtraThrowsTwo.java"), expected);
    }

    @Test
    public void testIgnoreThrowsOne() throws Exception {
        final String[] expected = {
            "35:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
            "38:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalStateException"),
            "55:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodIgnoreThrowsOne.java"), expected);
    }

    @Test
    public void testIgnoreThrowsTwo() throws Exception {
        final String[] expected = {
            "52:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
            "109:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodIgnoreThrowsTwo.java"), expected);
    }

    @Test
    public void testTagsOne() throws Exception {
        final String[] expected = {
            "50:5: " + getCheckMessage(MSG_INVALID_INHERIT_DOC),
            "90:8: " + getCheckMessage(MSG_DUPLICATE_TAG, "@return"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTags.java"), expected);
    }

    @Test
    public void testTagsTwo() throws Exception {
        final String[] expected = {
            "30:9: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "unused"),
            "36:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "45:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "51:22: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aOne"),
            "59:22: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aOne"),
            "64:9: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "WrongParam"),
            "65:23: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aOne"),
            "65:33: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aTwo"),
            "75:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "Unneeded"),
            "76:8: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "85:8: " + getCheckMessage(MSG_DUPLICATE_TAG, "@return"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTags1One.java"), expected);
    }

    @Test
    public void testTagsThree() throws Exception {
        final String[] expected = {
            "33:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "aParam"),
            "75:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "75:22: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aParam"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTags1Three.java"), expected);
    }

    @Test
    public void testThrowsTags() throws Exception {
        final String[] expected = {
            "21:16: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "29:16: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "35:16: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "35:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "NullPointerException"),
            "89:28: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IOException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodThrowsTags.java"), expected);
    }

    @Test
    public void testStrictJavadocOne() throws Exception {
        final String[] expected = {
            "78:29: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aA"),
            "83:22: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aA"),
            "88:41: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aA"),
            "93:37: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aA"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodPublicOnlyOne.java"), expected);
    }

    @Test
    public void testStrictJavadocTwo() throws Exception {
        final String[] expected = {
            "22:32: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aA"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodPublicOnlyTwo.java"), expected);
    }

    @Test
    public void testNoJavadocOne() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodPublicOnly1One.java"), expected);
    }

    @Test
    public void testNoJavadocTwo() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodPublicOnly1Two.java"), expected);
    }

    // pre 1.4 relaxed mode is roughly equivalent with check=protected
    @Test
    public void testRelaxedJavadoc() throws Exception {
        final String[] expected = {
            "48:41: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aA"),
            "53:37: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "aA"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodProtectedScopeJavadocTwo.java"), expected);
    }

    @Test
    public void testScopeInnerInterfacesPublic() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodScopeInnerInterfaces.java"), expected);
    }

    @Test
    public void testScopeAnonInnerPrivate() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodScopeAnonInner.java"), expected);
    }

    @Test
    public void testScopes() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "32:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "35:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "38:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodNoJavadocDefault.java"), expected);
    }

    @Test
    public void testScopes2() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "32:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodNoJavadocProtectedScope.java"), expected);
    }

    @Test
    public void testExcludeScope() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "34:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "37:9: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodNoJavadocOnlyPrivateScope.java"), expected);
    }

    @Test
    public void testAllowMissingJavadocTags() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodMissingJavadocNoMissingTags.java"),
                expected);
    }

    @Test
    public void testSurroundingAccessModifier() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodSurroundingAccessModifier.java"), expected);
    }

    @Test
    public void testSurroundingAccessModifierRecord() throws Exception {
        final String[] expected = {
            "22:9: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "a"),
            "28:32: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "x"),
            "57:36: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "x"),
            "67:36: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodSurroundingAccessModifierRecord.java"), expected);
    }

    @Test
    public void testTopLevelRecord() throws Exception {
        final String[] expected = {
            "20:5: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "a"),
            "26:28: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTopLevelRecord.java"), expected);
    }

    @Test
    public void testTopLevelPackageRecord() throws Exception {
        final String[] expected = {
            "20:5: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "a"),
            "26:21: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTopLevelPackageRecord.java"), expected);
    }

    @Test
    public void testCompactSourceTopLevelMethod() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputJavadocMethodCompactSourceTopLevelMethod.java"),
                expected);
    }

    @Test
    public void testDoAllowMissingJavadocTagsByDefault() throws Exception {
        final String[] expected = {
            "24:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "35:26: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "number"),
            "66:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "76:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "88:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodMissingJavadocTagsDefault.java"), expected);
    }

    @Test
    public void testSetterGetter() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodSetterGetter.java"), expected);
    }

    @Test
    public void testTypeParamsTags() throws Exception {
        final String[] expected = {
            "39:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<BB>"),
            "41:13: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "<Z>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTypeParamsTags.java"), expected);
    }

    @Test
    public void testAllowUndocumentedParamsTags() throws Exception {
        final String[] expected = {
            "34:6: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "unexpectedParam"),
            "35:6: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "unexpectedParam2"),
            "37:13: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "unexpectedParam3"),
            "38:6: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "unexpectedParam4"),
            "67:7: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "t"),
            "69:34: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "w"),
            "79:7: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "x"),
            "80:34: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "y"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodParamsTags.java"), expected);
    }

    @Test
    public void test11684081() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethod_01.java"), expected);
    }

    @Test
    public void test11684082() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethod_02.java"), expected);
    }

    @Test
    public void test11684083() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethod_03.java"), expected);
    }

    @Test
    public void testGenerics() throws Exception {
        final String[] expected = {
            "30:34: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "RE"),
            "47:13: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "<NPE>"),
            "58:38: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "RuntimeException"),
            "59:13: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "java.lang.RuntimeException"),
            "90:20: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "value"),
            "90:6: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "<T>"),
            "90:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodGenerics.java"), expected);
    }

    @Test
    public void test1379666() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethod_1379666.java"), expected);
    }

    @Test
    public void testInheritDoc() throws Exception {
        final String[] expected = {
            "19:5: " + getCheckMessage(MSG_INVALID_INHERIT_DOC),
            "24:5: " + getCheckMessage(MSG_INVALID_INHERIT_DOC),
            "44:5: " + getCheckMessage(MSG_INVALID_INHERIT_DOC),
            "49:5: " + getCheckMessage(MSG_INVALID_INHERIT_DOC),
            "55:5: " + getCheckMessage(MSG_INVALID_INHERIT_DOC),
            "60:5: " + getCheckMessage(MSG_INVALID_INHERIT_DOC),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodInheritDoc.java"), expected);
    }

    @Test
    public void testAllowToSkipOverridden() throws Exception {
        final String[] expected = {
            "21:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "BAD"),
            "32:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "BAD"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodsNotSkipWritten.java"), expected);
    }

    @Test
    public void testJava8ReceiverParameter() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodReceiverParameter.java"), expected);
    }

    @Test
    public void testJavadocInMethod() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodJavadocInMethod.java"), expected);
    }

    @Test
    public void testConstructor() throws Exception {
        final String[] expected = {
            "22:49: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "p1"),
            "25:50: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "p1"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodConstructor.java"), expected);
    }

    @Test
    public void testJavadocMethodRecordsAndCompactCtors() throws Exception {
        final String[] expected = {
            "30:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
            "44:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws",
                    "java.lang.IllegalArgumentException"),
            "57:12: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "properties"),
            "64:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
            "76:12: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "properties"),
            "79:9: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "myString"),
            "83:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
            "95:12: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "properties"),
            "98:35: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "myInt"),
            "103:27: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "IllegalArgumentException"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodRecordsAndCompactCtors.java"), expected);
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final int[] expected = CommonUtil.EMPTY_INT_ARRAY;
        final JavadocMethodCheck check = new JavadocMethodCheck();
        final int[] actual = check.getRequiredTokens();
        assertWithMessage("Required tokens differ from expected")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testWithoutLogErrors() throws Exception {
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodLoadErrors.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testCompilationUnit() throws Exception {
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodCompilationUnit.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testDefaultAccessModifier() throws Exception {
        final String[] expected = {
            "22:32: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "a"),
            "27:43: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "b"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodDefaultAccessModifier.java"), expected);
    }

    @Test
    public void testAccessModifierEnum() throws Exception {
        final String[] expected = {
            "28:17: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "i"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodEnum.java"), expected);
    }

    @Test
    public void testCustomMessages() throws Exception {
        final String msgReturnExpectedCustom =
            "@return tag should be present and have description :)";
        final String msgUnusedTagCustom = "Unused @param tag for 'unused' :)";
        final String msgExpectedTagCustom = "Expected @param tag for 'a' :)";
        final String[] expected = {
            "22:5: " + msgReturnExpectedCustom,
            "27:9: " + msgUnusedTagCustom,
            "34:22: " + msgExpectedTagCustom,
        };

        verifyWithInlineConfigParser(
            getPath("InputJavadocMethodCustomMessage.java"), expected);
    }

    @Test
    public void test1() throws Exception {
        final String[] expected = {
            "30:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethod1.java"), expected);
    }

    @Test
    public void test3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethod3.java"), expected);
    }

    @Test
    public void testJavadocMethodRecords() throws Exception {
        final String[] expected = {};
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodRecords.java"), expected);
    }

    @Test
    public void testJavadocMethodRecords2() throws Exception {
        final String[] expected = {
            "39:12: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "lastName"),
            "54:12: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "lastName"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodRecords2.java"), expected);
    }

    @Test
    public void testJavadocMethodRecords3() throws Exception {
        final String[] expected = {};
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodRecords3.java"), expected);
    }

    @Test
    public void testJavadocMethodAboveComments() throws Exception {
        final String[] expected = {
            "23:29: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "31:30: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "56:30: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "66:32: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "76:33: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "85:33: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
            "94:33: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Exception"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodAboveComments.java"), expected);
    }

    @Test
    public void testJavadocMethodAllowInlineReturn() throws Exception {
        final String[] expected = {
            "32:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "39:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodAllowInlineReturn.java"), expected);
    }

    @Test
    public void testJavadocMethodDoNotAllowInlineReturn() throws Exception {
        final String[] expected = {
            "21:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "33:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "40:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodDoNotAllowInlineReturn.java"), expected);
    }

    @Test
    public void testJavadocMethodBlockComment() throws Exception {
        final String[] expected = {
            "29:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodBlockComment.java"), expected);
    }

    @Test
    public void testJavadocMethodHtml() throws Exception {
        final String[] expected = {
            "20: " + getCheckMessage(MSG_KEY_UNCLOSED_HTML_TAG, "p"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodHtml.java"), expected);

    }

    @Test
    public void testJavadocMethodDuplicateThrows() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodDuplicateThrows.java"), expected);
    }

    @Test
    public void testJavadocMethodDuplicateParam() throws Exception {
        final String[] expected = {
            "21:8: " + getCheckMessage(MSG_DUPLICATE_TAG, "@param"),
            "30:8: " + getCheckMessage(MSG_DUPLICATE_TAG, "@param"),
            "38:8: " + getCheckMessage(MSG_DUPLICATE_TAG, "@param"),
            "47:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "extra"),
            "48:8: " + getCheckMessage(MSG_DUPLICATE_TAG, "@param"),
            "57:12: " + getCheckMessage(MSG_DUPLICATE_TAG, "@param"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodDuplicateParam.java"), expected);
    }

    /**
     * Verifies that the check fails on unsupported Javadoc tokens.
     *
     * <p>This case cannot be reproduced through real Javadoc parsing, so the AST
     * node is created manually instead of using {@code verifyWithInlineConfigParser}.</p>
     */
    @Test
    public void testImproperJavadocToken() {
        final JavadocMethodCheck check = new JavadocMethodCheck();

        final JavadocNodeImpl ast = new JavadocNodeImpl();
        ast.setType(JavadocCommentsTokenTypes.EQUALS);
        ast.setText("EQUALS");

        final IllegalArgumentException exc = TestUtil.getExpectedThrowable(
                IllegalArgumentException.class,
                () -> check.visitJavadocToken(ast));

        assertWithMessage("Message must include token name")
            .that(exc.getMessage())
            .contains("EQUALS");
    }

    @Test
    public void testCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "37:21: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "value"),
            "41:5: " + getCheckMessage(MSG_RETURN_EXPECTED),
            "46:9: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "other"),
            "51:16: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "size"),
            "62:5: " + getCheckMessage(MSG_EXPECTED_TAG, "@param", "x"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputJavadocMethodCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileAllowMissing() throws Exception {
        final String[] expected = {
            "38:9: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "other"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputJavadocMethodCompactSourceFileAllowMissing.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileThrows() throws Exception {
        final String[] expected = {
            "34:19: " + getCheckMessage(MSG_EXPECTED_TAG, "@throws", "Error"),
        };

        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputJavadocMethodCompactSourceFileThrows.java"),
                expected);
    }

    @Test
    public void testNoJavadocOnlyPrivateScopePackage() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodNoJavadocOnlyPrivateScopePackage.java"), expected);
    }

    @Test
    public void testNoJavadocProtectedScopePackage() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodNoJavadocProtectedScopePackage.java"), expected);
    }

    @Test
    public void testPackageClass() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodPackageClass.java"), expected);
    }

    @Test
    public void testPackageClass2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodPackageClass2.java"), expected);
    }

    @Test
    public void testRelaxedJavadocOne() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodProtectedScopeJavadocOne.java"), expected);
    }

    @Test
    public void testTags1Two() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocMethodTags1Two.java"), expected);
    }

}
