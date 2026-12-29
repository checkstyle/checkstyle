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
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocVariableCheck.MSG_JAVADOC_MISSING;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class JavadocVariableCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/javadocvariable";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final JavadocVariableCheck javadocVariableCheck = new JavadocVariableCheck();
        final int[] actual = javadocVariableCheck.getRequiredTokens();
        final int[] expected = {
            TokenTypes.VARIABLE_DEF,
        };
        assertWithMessage("Default required tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final JavadocVariableCheck javadocVariableCheck = new JavadocVariableCheck();

        final int[] actual = javadocVariableCheck.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.VARIABLE_DEF,
            TokenTypes.ENUM_CONSTANT_DEF,
        };

        assertWithMessage("Default acceptable tokens are invalid")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testMethods1() throws
            Exception {
        final String[] expected = {
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "mMissingJavadoc"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableTagsMethods1.java"), expected);
    }

    @Test
    public void testMethods2()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableTagsMethods2.java"), expected);
    }

    @Test
    public void testMethods3()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableTagsMethods3.java"), expected);
    }

    @Test
    public void testEnums()
            throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "CONSTANT_A"),
            "23:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "CONSTANT_C"),
            "42:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "A_CONSTANT"),
            "78:38: " + getCheckMessage(MSG_JAVADOC_MISSING, "INVALID"),
            "78:47: " + getCheckMessage(MSG_JAVADOC_MISSING, "CHECKED"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableTagsEnums.java"), expected);
    }

    @Test
    public void testAnother()
            throws Exception {
        final String[] expected = {
            "22:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "fData"),
            "29:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "data"),
            "35:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "rData"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableInner.java"), expected);
    }

    @Test
    public void testAnother2()
            throws Exception {
        final String[] expected = {
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "data"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableInner2.java"), expected);
    }

    @Test
    public void testAnother3()
            throws Exception {
        final String[] expected = {
            "16:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "CONST"),
            "21:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "mData"),
            "41:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "mDiff"),
            "48:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "mSize"),
            "49:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "mLen"),
            "50:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "mDeer"),
            "51:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "aFreddo"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariablePublicOnly.java"), expected);
    }

    @Test
    public void testAnother4()
            throws Exception {
        final String[] expected = {
            "16:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "CONST"),
            "51:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "aFreddo"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariablePublicOnly2.java"), expected);
    }

    @Test
    public void testJavadocVariableOnInnerClassFields() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "25:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "37:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "39:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "40:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "49:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "50:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "51:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "52:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableOnInnerClassFields.java"),
               expected);
    }

    @Test
    public void testJavadocVariableOnPublicInnerClassFields() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "24:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "25:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "36:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "37:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "39:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "48:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "49:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "50:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "51:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "60:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "61:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "62:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "63:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "73:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "logger"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableOnPublicInnerClassFields.java"),
               expected);
    }

    @Test
    public void testAccessModifiersPublicProtectedPublic() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "25:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "37:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "49:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "50:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableNoJavadoc2Public.java"), expected);
    }

    @Test
    public void testAccessModifiersPublicProtectedPackage() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "25:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "37:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "49:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "50:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "61:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "62:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "83:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "CONSTANT"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableNoJavadoc2Package.java"), expected);
    }

    @Test
    public void testAccessModifiersPackagePrivatePublic() throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "39:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "40:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "51:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "52:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableNoJavadoc3Public.java"), expected);
    }

    @Test
    public void testAccessModifiersPackagePrivatePackage() throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "39:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "40:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "51:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "52:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "63:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "64:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "74:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "logger"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableNoJavadoc3Package.java"), expected);
    }

    @Test
    public void testIgnoredVariableNames()
            throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "25:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "37:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "39:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "40:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "49:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "50:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "51:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "52:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableOnIgnoredVariableNames.java"),
                expected);
    }

    @Test
    public void testIgnoredVariableNames2()
            throws Exception {
        final String[] expected = {
            "15:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "16:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "17:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "18:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "26:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "27:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "28:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "29:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "38:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "39:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "40:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "41:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "50:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "51:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "52:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "53:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "62:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "63:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "64:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "65:13: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableOnIgnoredVariableNames2.java"),
                expected);
    }

    @Test
    public void testDoNotIgnoreAnythingWhenIgnoreNamePatternIsEmptyPublic() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "25:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "37:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "39:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "40:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "49:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "50:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "51:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "52:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableNoJavadoc5Public.java"), expected);
    }

    @Test
    public void testDoNotIgnoreAnythingWhenIgnoreNamePatternIsEmptyPackage() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "25:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "27:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "37:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "39:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "40:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "49:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "50:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "51:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "52:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "61:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i1"),
            "62:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i2"),
            "63:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i3"),
            "64:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "i4"),
            "74:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "logger"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableNoJavadoc5Package.java"), expected);
    }

    @Test
    public void testLambdaLocalVariablesDoNotNeedJavadoc() throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "FUNCTION1"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableNoJavadocNeededInLambda.java"),
                expected);
    }

    @Test
    public void testInterfaceMemberScopeIsPublic() throws Exception {
        final String[] expected = {
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field2"),
            "19:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field3"),
            "26:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "B"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocVariableInterfaceMemberScopeIsPublic.java"),
                expected);
    }

    @Test
    public void testMethodInnerClass() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "variablePublic"),
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "variableProtected"),
            "15:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "variablePackage"),
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "variablePrivate"),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocVariableMethodInnerClass.java"),
            expected);
    }

    @Test
    public void testJavadocVariableAboveComment() throws Exception {
        final String[] expected = {
            "27:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "x"),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocVariableAboveComment.java"),
            expected);
    }

    @Test
    public void testJavadocVariableOddCases() throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field22"),
            "22:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "INVALID"),
            "22:18: " + getCheckMessage(MSG_JAVADOC_MISSING, "CHECKED"),
            "47:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "pinned"),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocVariableOddCases.java"),
            expected);
    }

    @Test
    public void testJavadocVariableCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "shown"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputJavadocVariableCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testJavadocVariableCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "16:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "shown"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputJavadocVariableCompactSourceFileProperties.java"),
                expected);
    }

    @Test
    public void testConsiderEnclosingScope() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field1"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "anon"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field3"),
            "48:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "A"),
            "63:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "C"),
            "78:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field10"),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocVariableConsiderEnclosingScope.java"),
            expected);
    }

    @Test
    public void testConsiderEnclosingScopeTopLevelEnum() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "RED"),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocVariableConsiderEnclosingScopeEnum.java"),
            expected);
    }

    @Test
    public void testConsiderEnclosingScopeFalse() throws Exception {
        final String[] expected = {
            "14:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field1"),
            "17:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "anon"),
            "19:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field2"),
            "28:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field3"),
            "33:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field4"),
            "38:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field5"),
            "43:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field8"),
            "48:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "A"),
            "59:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field6"),
            "63:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "C"),
            "69:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field7"),
            "74:5: " + getCheckMessage(MSG_JAVADOC_MISSING, "field9"),
            "78:9: " + getCheckMessage(MSG_JAVADOC_MISSING, "field10"),
        };
        verifyWithInlineConfigParser(
            getPath("InputJavadocVariableConsiderEnclosingScope2.java"),
            expected);
    }

    @Test
    public void testConsiderEnclosingScopeCompactSource() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MSG_JAVADOC_MISSING, "topLevel"),
        };
        verifyWithInlineConfigParser(
            getNonCompilablePath("compact/InputJavadocVariableConsiderEnclosingScopeCompact.java"),
            expected);
    }

}
