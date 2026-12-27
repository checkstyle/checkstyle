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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.AbstractJavadocCheck.MSG_KEY_UNCLOSED_HTML_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTypeCheck.MSG_MISSING_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTypeCheck.MSG_MISSING_TAG_WITH_QUOTES;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTypeCheck.MSG_TAG_FORMAT;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTypeCheck.MSG_UNKNOWN_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTypeCheck.MSG_UNUSED_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTypeCheck.MSG_UNUSED_TAG_GENERAL;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.JavadocCommentsTokenTypes;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class JavadocTypeCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/javadoctype";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final JavadocTypeCheck javadocTypeCheck = new JavadocTypeCheck();
        assertWithMessage("JavadocTypeCheck#getRequiredTokens should return empty array by default")
            .that(javadocTypeCheck.getRequiredTokens())
            .isEqualTo(CommonUtil.EMPTY_INT_ARRAY);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final JavadocTypeCheck javadocTypeCheck = new JavadocTypeCheck();

        final int[] actual = javadocTypeCheck.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.INTERFACE_DEF,
            TokenTypes.CLASS_DEF,
            TokenTypes.ENUM_DEF,
            TokenTypes.ANNOTATION_DEF,
            TokenTypes.RECORD_DEF,
        };

        assertWithMessage("Default acceptable tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testTags1() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTags1.java"), expected);
    }

    @Test
    public void testTags2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTags2.java"), expected);
    }

    @Test
    public void testTags3() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTags3.java"), expected);
    }

    @Test
    public void testTags4() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTags4.java"), expected);
    }

    @Test
    public void testInner() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeInner.java"), expected);
    }

    @Test
    public void testStrict() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypePublicOnly.java"), expected);
    }

    @Test
    public void testStrictInnerWithoutAuthor() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypePublicOnlyInnerWithoutAuthor.java"), expected);
    }

    @Test
    public void testProtected() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypePublicOnly1.java"), expected);
    }

    @Test
    public void testProtectedTwo() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypePublicOnly1Two.java"), expected);
    }

    @Test
    public void testPublic() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeScopeInnerInterfaces.java"),
               expected);
    }

    @Test
    public void testProtest() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeScopeInnerInterfaces1.java"),
               expected);
    }

    @Test
    public void testPkg() throws Exception {
        final String[] expected = {
            "53:5: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeScopeInnerClasses.java"), expected);
    }

    @Test
    public void testEclipse() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeScopeInnerClasses1.java"), expected);
    }

    @Test
    public void testAuthorRequired() throws Exception {
        final String[] expected = {
            "23:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeWhitespace.java"), expected);
    }

    @Test
    public void testAuthorRegularEx()
            throws Exception {
        final String[] expected = {
            "31:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "67:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeJavadoc.java"), expected);
    }

    @Test
    public void testAuthorRegularExAnnotations() throws Exception {
        final String[] expected = {
            "40:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAuthorAnnotations.java"), expected);
    }

    @Test
    public void testAuthorRegularExError()
            throws Exception {
        final String[] expected = {
            "22:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
            "31:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "40:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
            "64:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
            "73:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "82:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
            "90:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeJavadoc_1.java"), expected);
    }

    @Test
    public void testAuthorRegularExErrorAnnotations() throws Exception {
        final String[] expected = {
            "31:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
            "40:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "49:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAuthorErrorAnnotations.java"), expected);
    }

    @Test
    public void testVersionRequired()
            throws Exception {
        final String[] expected = {
            "23:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeWhitespace_1.java"), expected);
    }

    @Test
    public void testVersionRegularEx()
            throws Exception {
        final String[] expected = {
            "31:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
            "67:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeJavadoc_3.java"), expected);
    }

    @Test
    public void testVersionRegularExAnnotations() throws Exception {
        final String[] expected = {
            "39:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeVersionAnnotations.java"), expected);
    }

    @Test
    public void testAstParamAndVersionBranches() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAstCoverage.java"), expected);
    }

    @Test
    public void testVersionRegularExError()
            throws Exception {
        final String[] expected = {
            "22:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
            "31:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
            "40:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
            "49:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
            "58:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
            "67:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
            "76:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeJavadoc_2.java"), expected);
    }

    @Test
    public void testVersionRegularExErrorAnnotations() throws Exception {
        final String[] expected = {
            "22:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
            "31:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
            "40:1: " + getCheckMessage(MSG_MISSING_TAG, "@version"),
            "49:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
            "58:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\$Revision.*\\$"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeVersionErrorAnnotations.java"), expected);
    }

    @Test
    public void testScopes() throws Exception {
        final String[] expected = {
            "18:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeNoJavadoc.java"),
               expected);
    }

    @Test
    public void testScopesPackage() throws Exception {
        final String[] expected = {
            "87:5: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeNoJavadocPackage.java"), expected);
    }

    @Test
    public void testLimitViolationsBySpecifyingTokens() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeNoJavadocOnInterface.java"),
               expected);
    }

    @Test
    public void testScopes2() throws Exception {
        final String[] expected = {
            "18:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeNoJavadoc_2.java"),
               expected);
    }

    @Test
    public void testScopes2Package() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeNoJavadocProtectedScopePackage.java"), expected);
    }

    @Test
    public void testExcludeScope() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeNoJavadoc_1.java"),
               expected);
    }

    @Test
    public void testExcludeScopePackage() throws Exception {
        final String[] expected = {
            "87:5: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeNoJavadocExcludeScopePackage.java"), expected);
    }

    @Test
    public void testTypeParameters() throws Exception {
        final String[] expected = {
            "22:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<D123>"),
            "26:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<C456>"),
            "61:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<C>"),
            "64:5: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<B>"),
            "70:5: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "x"),
            "74:5: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL, "@param"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTypeParamsTags_1.java"), expected);
    }

    @Test
    public void testAllowMissingTypeParameters() throws Exception {
        final String[] expected = {
            "22:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<D123>"),
            "60:8: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<C>"),
            "69:5: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTypeParamsTags.java"), expected);
    }

    @Test
    public void testDontAllowUnusedParameterTag() throws Exception {
        final String[] expected = {
            "22:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "BAD"),
            "23:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<BAD>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeUnusedParamInJavadocForClass.java"),
                expected);
    }

    @Test
    public void testBadTag() throws Exception {
        final String[] expected = {
            "21:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "mytag"),
            "22:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "mytag"),
            "29:5: " + getCheckMessage(MSG_UNKNOWN_TAG, "mytag"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeBadTag.java"),
               expected);
    }

    @Test
    public void testBadTagSuppress() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeBadTag_1.java"),
                expected);
    }

    @Test
    public void testAllowedAnnotationsDefault() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAllowedAnnotations.java"),
            expected);
    }

    @Test
    public void testAllowedAnnotationsWithFullyQualifiedName() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAllowedAnnotations_1.java"),
                expected);
    }

    @Test
    public void testAllowedAnnotationsAllowed() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAllowedAnnotations_2.java"),
            expected);
    }

    @Test
    public void testAllowedAnnotationsNotAllowed() throws Exception {

        final String[] expected = {
            "39:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAllowedAnnotations_3.java"),
            expected);
    }

    @Test
    public void testJavadocTypeRecords() throws Exception {
        final String[] expected = {
            "24:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "33:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "42:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "55:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "ABC"),
            "65:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeRecords.java"), expected);
    }

    @Test
    public void testJavadocTypeRecordComponents() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeRecordComponents.java"), expected);
    }

    @Test
    public void testJavadocTypeRecordComponentNameMismatch() throws Exception {
        final String[] expected1 = {
            "21:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "valueExtra"),
            "23:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeRecordComponentNameMismatch.java"), expected1);
    }

    @Test
    public void testJavadocTypeParamDescriptionWithAngularTags() throws Exception {
        final String[] expected = {
            "53:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<P>"),
            "55:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<U>"),
            "60:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "region"),
        };

        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeParamDescriptionWithAngularTags.java"), expected);
    }

    @Test
    public void testJavadocTypeRecordParamDescriptionWithAngularTags() throws Exception {
        final String[] expected = {
            "60:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<P>"),
            "62:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<U>"),
            "67:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "region"),
            "69:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "a"),
            "83:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "e"),
            "85:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "c"),
        };

        verifyWithInlineConfigParser(
                getPath(
                        "InputJavadocTypeRecordParamDescriptionWithAngularTags.java"),
                expected);
    }

    @Test
    public void testJavadocTypeRecordComponents2() throws Exception {

        final String[] expected = {
            "44:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<X>"),
            "49:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "x"),
            "61:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "notMyString"),
            "64:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "myString"),
            "64:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "myInt"),
            "72:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "x"),
            "74:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "myList"),
            "81:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "X"),
            "85:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "notMyString"),
            "88:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
            "88:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "myInt"),
            "88:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "myString"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeRecordComponents2.java"), expected);
    }

    @Test
    public void testJavadocTypeInterfaceMemberScopeIsPublic() throws Exception {

        final String[] expected = {
            "20:9: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<T>"),
            "26:9: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeInterfaceMemberScopeIsPublic.java"), expected);
    }

    @Test
    public void testAuthorFormat() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocType1.java"), expected);
    }

    @Test
    public void testAuthorFormat2() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocType2.java"), expected);
    }

    @Test
    public void testJavadocType2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocType4.java"), expected);
    }

    @Test
    public void testJavadocTypeAboveComments() throws Exception {
        final String[] expected = {
            "22:1: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
            "48:15: " + getCheckMessage(MSG_MISSING_TAG, "@author"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAboveComments.java"), expected);
    }

    @Test
    public void testJavadocWithNative() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeWithNative.java"), expected);
    }

    @Test
    public void testJavadocTypeWithBlockComment() throws Exception {
        final String[] expected = {
            "21:5: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeWithBlockComment.java"), expected);
    }

    @Test
    public void testAnnotationsInCodeBlock() throws Exception {
        final String[] expected = {
            "99:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "106:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAnnotationsInCodeBlock.java"), expected);
    }

    @Test
    public void testAnnotationsInCodeBlock2() throws Exception {
        final String[] expected = {
            "35:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "49:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "57:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAnnotationsInCodeBlock2.java"), expected);
    }

    @Test
    public void testAnnotationsInCodeBlock3() throws Exception {
        final String[] expected = {
            "32:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "78:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "86:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "94:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAnnotationsInCodeBlock3.java"), expected);
    }

    @Test
    public void testAnnotationsInCodeBlock4() throws Exception {
        final String[] expected = {
            "29:5: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "42:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "50:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
            "58:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknown"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeAnnotationsInCodeBlock4.java"), expected);
    }

    @Test
    public void testJavadocTypeHtml() throws Exception {
        final String[] expected = {
            "19: " + getCheckMessage(MSG_KEY_UNCLOSED_HTML_TAG, "p"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeHtml.java"), expected);

    }

    /**
     * Verifies that the check fails on unsupported Javadoc tokens.
     *
     * <p>This case cannot be reproduced through real Javadoc parsing, so the AST
     * node is created manually instead of using {@code verifyWithInlineConfigParser}.</p>
     */
    @Test
    public void testImproperJavadocToken() {
        final JavadocTypeCheck check = new JavadocTypeCheck();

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
    public void testJavadocTypeCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "32:4: " + getCheckMessage(MSG_UNKNOWN_TAG, "unknownTag"),
            "41:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<X>"),
            "43:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
            "50:4: " + getCheckMessage(MSG_UNUSED_TAG_GENERAL),
            "58:1: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "value"),
            "66:5: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
            "84:5: " + getCheckMessage(MSG_MISSING_TAG_WITH_QUOTES, "@param", "<T>"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputJavadocTypeCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testJavadocTypeCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "48:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<X>"),
            "57:4: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "unused"),
            "80:12: " + getCheckMessage(MSG_UNUSED_TAG, "@param", "<X>"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputJavadocTypeCompactSourceFileProperties.java"),
                expected);
    }

    @Test
    public void testTagFormatFullDescription() throws Exception {
        final String[] expected = {
            "61:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "\\S+@\\S+"),
            "70:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "\\d+\\.\\d+"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTagFormat.java"),
                expected);
    }

    @Test
    public void testTagFormatMultiline() throws Exception {
        final String[] expected = {
            "40:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", "First Line\\s+Second Line"),
            "40:1: " + getCheckMessage(MSG_TAG_FORMAT, "@version", "^1\\.\\s+0$"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTagFormatMultiline.java"),
                expected);
    }

    @Test
    public void testTagFormatWhitespaceAndInlineTags() throws Exception {
        final String authorPattern = "^(First\\s+Second|\\{@code a\\}\\s+\\{@code b\\}"
                + "|<b>A</b>\\s+<i>B</i>)$";
        final String[] expected = {
            "55:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", authorPattern),
            "64:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", authorPattern),
            "73:1: " + getCheckMessage(MSG_TAG_FORMAT, "@author", authorPattern),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocTypeTagFormatWhitespace.java"),
                expected);
    }

}
