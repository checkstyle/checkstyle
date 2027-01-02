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

package com.puppycrawl.tools.checkstyle.checks.coding;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.coding.RequireThisCheck.MSG_METHOD;
import static com.puppycrawl.tools.checkstyle.checks.coding.RequireThisCheck.MSG_VARIABLE;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.SortedSet;
import java.util.stream.Stream;

import org.antlr.v4.runtime.CommonToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class RequireThisCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/requirethis";
    }

    @Test
    public void testIt() throws Exception {
        final String[] expected = {
            "20:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "26:9: " + getCheckMessage(MSG_METHOD, "method1", ""),
            "40:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "58:13: " + getCheckMessage(MSG_VARIABLE, "z", ""),
            "65:9: " + getCheckMessage(MSG_VARIABLE, "z", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisEnumInnerClassesAndBugs.java"), expected);
    }

    @Test
    public void testShadowedNestedFramesDefault() throws Exception {
        final String[] expected = {
            "18:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "19:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "20:9: " + getCheckMessage(MSG_METHOD, "instanceMethod", ""),
            "26:13: " + getCheckMessage(MSG_METHOD, "instanceMethod", "Issue2240."),
            "27:13: " + getCheckMessage(MSG_VARIABLE, "i", "Issue2240."),
            "39:9: " + getCheckMessage(MSG_METHOD, "foo", ""),
            "47:9: " + getCheckMessage(MSG_VARIABLE, "s", ""),
            "73:16: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "73:20: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "73:24: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "83:16: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "83:20: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "83:24: " + getCheckMessage(MSG_VARIABLE, "b", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisShadowedNestedFramesDefault.java"), expected);
    }

    @Test
    public void testAnonymousInner() throws Exception {
        final String[] expected = {
            "39:25: " + getCheckMessage(MSG_VARIABLE, "field", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnonymousInner.java"), expected);
    }

    @Test
    public void testMethodsOnly() throws Exception {
        final String[] expected = {
            "25:9: " + getCheckMessage(MSG_METHOD, "method1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisEnumInnerClassesAndBugs2.java"),
               expected);
    }

    @Test
    public void testShadowedNestedFrames() throws Exception {
        final String[] expected = {
            "20:9: " + getCheckMessage(MSG_METHOD, "instanceMethod", ""),
            "26:13: " + getCheckMessage(MSG_METHOD, "instanceMethod", "Issue22402."),
            "39:9: " + getCheckMessage(MSG_METHOD, "foo", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisShadowedNestedFrames.java"),
                expected);
    }

    @Test
    public void testFieldsOnly() throws Exception {
        final String[] expected = {
            "19:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "39:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "58:13: " + getCheckMessage(MSG_VARIABLE, "z", ""),
            "65:9: " + getCheckMessage(MSG_VARIABLE, "z", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisEnumInnerClassesAndBugs3.java"),
               expected);
    }

    @Test
    public void testShadowedNestedFramesCheckMethodsFalse() throws Exception {
        final String[] expected = {
            "18:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "19:9: " + getCheckMessage(MSG_VARIABLE, "i", ""),
            "27:13: " + getCheckMessage(MSG_VARIABLE, "i", "Issue22403."),
            "48:9: " + getCheckMessage(MSG_VARIABLE, "s", ""),
            "75:16: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "75:20: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "75:24: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "85:16: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "85:20: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "85:24: " + getCheckMessage(MSG_VARIABLE, "b", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisShadowedNestedFramesCheckMethodsFalse.java"),
                expected);
    }

    @Test
    public void testFieldsInExpressions() throws Exception {
        final String[] expected = {
            "18:28: " + getCheckMessage(MSG_VARIABLE, "id", ""),
            "19:28: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "20:28: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "21:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "22:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "23:25: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "24:25: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "25:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "26:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "27:33: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "28:36: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "29:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "30:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "31:28: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "32:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "33:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "34:26: " + getCheckMessage(MSG_VARIABLE, "length", ""),
            "35:31: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "36:32: " + getCheckMessage(MSG_VARIABLE, "b", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisExpressions.java"),
               expected);
    }

    @Test
    public void testGenerics() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThis15Extensions.java"), expected);
    }

    @Test
    public void testGithubIssue41() throws Exception {
        final String[] expected = {
            "16:19: " + getCheckMessage(MSG_VARIABLE, "number", ""),
            "17:16: " + getCheckMessage(MSG_METHOD, "other", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisSimple.java"),
                expected);
    }

    @Test
    public void testTokensNotNull() {
        final RequireThisCheck check = new RequireThisCheck();
        assertWithMessage("Acceptable tokens should not be null")
            .that(check.getAcceptableTokens())
            .isNotNull();
        assertWithMessage("Default tokens should not be null")
            .that(check.getDefaultTokens())
            .isNotNull();
        assertWithMessage("Required tokens should not be null")
            .that(check.getRequiredTokens())
            .isNotNull();
    }

    @Test
    public void testWithAnonymousClass() throws Exception {
        final String[] expected = {
            "29:25: " + getCheckMessage(MSG_METHOD, "doSideEffect", ""),
            "33:24: " + getCheckMessage(MSG_VARIABLE, "bar", "InputRequireThisAnonymousEmpty."),
            "56:17: " + getCheckMessage(MSG_VARIABLE, "foobar", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnonymousEmpty.java"),
                expected);
    }

    @Test
    public void testAnonymousClassParentField() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnonymousClassParentField.java"),
                expected);
    }

    @Test
    public void testAnonymousClassInheritedMembers() throws Exception {
        final String outer = "InputRequireThisAnonymousInherited.";
        final String[] expected = {
            "27:17: " + getCheckMessage(MSG_VARIABLE, "other", outer),
            "66:17: " + getCheckMessage(MSG_VARIABLE, "other", outer),
            "78:17: " + getCheckMessage(MSG_VARIABLE, "field", outer),
            "87:17: " + getCheckMessage(MSG_METHOD, "outerMethod", outer),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnonymousInherited.java"),
                expected);
    }

    @Test
    public void testAnonymousClassPrivateMembersAreNotInherited() throws Exception {
        final String outer = "InputRequireThisAnonymousInheritedPrivate.";
        final String[] expected = {
            "22:17: " + getCheckMessage(MSG_VARIABLE, "separator", outer),
            "34:17: " + getCheckMessage(MSG_METHOD, "helper", outer),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnonymousInheritedPrivate.java"),
                expected);
    }

    @Test
    public void testAnonymousClassInheritedInterfaceMembers() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnonymousInheritedInterfaces.java"),
                expected);
    }

    @Test
    public void testAnonymousClassCyclicInheritance() throws Exception {
        final String[] expected = {
            "21:17: " + getCheckMessage(MSG_VARIABLE, "field",
                    "InputRequireThisAnonymousCyclicInheritance."),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputRequireThisAnonymousCyclicInheritance.java"),
                expected);
    }

    @Test
    public void testCompactSourceFile() throws Exception {
        final String[] expected = {
            "15:15: " + getCheckMessage(MSG_VARIABLE, "field", ""),
            "20:5: " + getCheckMessage(MSG_VARIABLE, "field", ""),
            "20:13: " + getCheckMessage(MSG_VARIABLE, "field", ""),
            "28:5: " + getCheckMessage(MSG_METHOD, "increment", ""),
            "35:9: " + getCheckMessage(MSG_VARIABLE, "innerField", ""),
            "35:22: " + getCheckMessage(MSG_VARIABLE, "innerField", ""),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputRequireThisCompactSourceFile.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileDefault() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputRequireThisCompactSourceFileDefault.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileCheckFields() throws Exception {
        final String[] expected = {
            "19:5: " + getCheckMessage(MSG_METHOD, "increment", ""),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputRequireThisCompactSourceFileCheckFields.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileCheckMethods() throws Exception {
        final String[] expected = {
            "15:5: " + getCheckMessage(MSG_VARIABLE, "field", ""),
            "15:13: " + getCheckMessage(MSG_VARIABLE, "field", ""),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputRequireThisCompactSourceFileCheckMethods.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileNestedReference() throws Exception {
        final String[] expected = {
            "22:9: " + getCheckMessage(MSG_VARIABLE, "innerField", ""),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputRequireThisCompactSourceFileNestedReference.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileImport() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_VARIABLE, "java", ""),
            "18:12: " + getCheckMessage(MSG_VARIABLE, "java", ""),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputRequireThisCompactSourceFileImport.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileModuleImport() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_VARIABLE, "java", ""),
            "18:12: " + getCheckMessage(MSG_VARIABLE, "java", ""),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputRequireThisCompactSourceFileModuleImport.java"),
                expected);
    }

    @Test
    public void testCompactSourceFilePatternVariables() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(MSG_VARIABLE, "p", ""),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputRequireThisCompactSourceFilePatternVariables.java"),
                expected);
    }

    @Test
    public void testDefaultSwitch() {
        final RequireThisCheck check = new RequireThisCheck();

        final DetailAstImpl ast = new DetailAstImpl(new CommonToken(TokenTypes.ENUM, "ENUM"));

        check.visitToken(ast);
        final SortedSet<Violation> violations = check.getViolations();

        assertWithMessage("No exception violations expected")
            .that(violations)
            .isEmpty();
    }

    @Test
    public void testValidateOnlyOverlappingFalse() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "30:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal1", ""),
            "31:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal2", ""),
            "32:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal3", ""),
            "36:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal1", ""),
            "37:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal2", ""),
            "38:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal3", ""),
            "42:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal1", ""),
            "46:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal3", ""),
            "50:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal1", ""),
            "52:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "54:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal3", ""),
            "58:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal2", ""),
            "59:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal3", ""),
            "69:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal1", ""),
            "70:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal2", ""),
            "89:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalse.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingFalse2() throws Exception {
        final String[] expected = {
            "42:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "51:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "55:9: " + getCheckMessage(MSG_METHOD, "method1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalse2.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingFalse3() throws Exception {
        final String[] expected = {
            "33:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal1", ""),
            "34:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal2", ""),
            "35:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal3", ""),
            "37:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "41:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal1", ""),
            "42:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal2", ""),
            "43:9: " + getCheckMessage(MSG_VARIABLE, "fieldFinal3", ""),
            "45:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "50:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "54:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "75:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "82:29: " + getCheckMessage(MSG_VARIABLE, "booleanField", ""),
            "93:21: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalse3.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingFalse4() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "44:9: " + getCheckMessage(MSG_VARIABLE, "booleanField", ""),
            "53:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "61:18: " + getCheckMessage(MSG_METHOD, "addSuf2F", ""),
            "66:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "66:18: " + getCheckMessage(MSG_METHOD, "addSuf2F", ""),
            "95:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalse4.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingFalse5() throws Exception {
        final String[] expected = {
            "47:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "81:25: " + getCheckMessage(MSG_METHOD, "getAction", ""),
            "83:20: " + getCheckMessage(MSG_METHOD, "processAction", ""),
            "91:16: " + getCheckMessage(MSG_METHOD, "processAction", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalse5.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingFalse6() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalse6.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingFalse7() throws Exception {
        final String[] expected = {
            "40:22: " + getCheckMessage(MSG_VARIABLE, "add", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalse7.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingFalseLeaves() throws Exception {
        final String[] expected = {
            "26:31: " + getCheckMessage(MSG_METHOD, "id", ""),
            "36:16: " + getCheckMessage(MSG_VARIABLE, "_a", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingFalseLeaves.java"),
                expected);
    }

    @Test
    public void testValidateOnlyOverlappingTrue() throws Exception {
        final String[] expected = {
            "29:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "52:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "89:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingTrue.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingTrue2() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingTrue2.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingTrue3() throws Exception {
        final String[] expected = {
            "38:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingTrue3.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingTrue4() throws Exception {
        final String[] expected = {
            "33:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "41:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingTrue4.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingTrue5() throws Exception {
        final String[] expected = {
            "25:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "40:9: " + getCheckMessage(MSG_VARIABLE, "booleanField", ""),
            "49:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "62:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
            "88:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingTrue5.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingTrue6() throws Exception {
        final String[] expected = {
            "42:9: " + getCheckMessage(MSG_VARIABLE, "field1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingTrue6.java"), expected);
    }

    @Test
    public void testValidateOnlyOverlappingTrue7() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisValidateOnlyOverlappingTrue7.java"), expected);
    }

    @Test
    public void testUserDefinedArrangementAfterNestedBlocks() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisArrangementAfterNestedBlocks.java"), expected);
    }

    @Test
    public void testReceiverParameter() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisReceiver.java"), expected);
    }

    @Test
    public void testBraceAlone() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisBraceAlone.java"), expected);
    }

    @Test
    public void testStatic() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisStatic.java"), expected);
    }

    @Test
    public void testMethodReferences() throws Exception {
        final String[] expected = {
            "24:9: " + getCheckMessage(MSG_VARIABLE, "tags", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisMethodReferences.java"), expected);
    }

    @Test
    public void testAllowLocalVars() throws Exception {
        final String[] expected = {
            "18:9: " + getCheckMessage(MSG_VARIABLE, "s1", ""),
            "26:9: " + getCheckMessage(MSG_VARIABLE, "s1", ""),
            "39:9: " + getCheckMessage(MSG_VARIABLE, "s2", ""),
            "44:9: " + getCheckMessage(MSG_VARIABLE, "s2", ""),
            "50:9: " + getCheckMessage(MSG_VARIABLE, "s2", ""),
            "51:16: " + getCheckMessage(MSG_VARIABLE, "s1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAllowLocalVars.java"), expected);
    }

    @Test
    public void testAllowLambdaParameters() throws Exception {
        final String[] expected = {
            "24:9: " + getCheckMessage(MSG_VARIABLE, "s1", ""),
            "46:21: " + getCheckMessage(MSG_VARIABLE, "z", ""),
            "71:29: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "71:34: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "84:17: " + getCheckMessage(MSG_VARIABLE, "thread", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAllowLambdaParameters.java"), expected);
    }

    @Test
    public void testTryWithResources() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisTryWithResources.java"), expected);
    }

    @Test
    public void testTryWithResourcesOnlyOverlappingFalse() throws Exception {
        final String[] expected = {
            "44:23: " + getCheckMessage(MSG_VARIABLE, "fldCharset", ""),
            "57:13: " + getCheckMessage(MSG_VARIABLE, "fldCharset", ""),
            "69:45: " + getCheckMessage(MSG_METHOD, "methodToInvoke", ""),
            "77:24: " + getCheckMessage(MSG_METHOD, "methodToInvoke", ""),
            "100:51: " + getCheckMessage(MSG_VARIABLE, "fldBufferedReader", ""),
            "104:23: " + getCheckMessage(MSG_VARIABLE, "fldBufferedReader", ""),
            "104:54: " + getCheckMessage(MSG_VARIABLE, "fldScanner", ""),
            "110:24: " + getCheckMessage(MSG_VARIABLE, "fldStreamReader", ""),
            "111:23: " + getCheckMessage(MSG_VARIABLE, "fldBufferedReader", ""),
            "111:54: " + getCheckMessage(MSG_VARIABLE, "fldScanner", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisTryWithResourcesOnlyOverlappingFalse.java"), expected);
    }

    @Test
    public void testFinallyResourceScope() throws Exception {
        final String[] expected = {
            "20:32: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
            "22:32: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
            "25:28: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
            "32:32: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
            "33:32: " + getCheckMessage(MSG_VARIABLE, "other", ""),
            "44:36: " + getCheckMessage(MSG_VARIABLE, "other", ""),
            "48:32: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
            "72:32: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
            "80:32: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
            "100:36: " + getCheckMessage(MSG_VARIABLE, "resource", ""),
        };
        verifyWithInlineConfigParser(getPath("InputRequireThisFinally.java"), expected);
    }

    @Test
    public void testFinallyResourceScopeDefault() throws Exception {
        verifyWithInlineConfigParser(getPath("InputRequireThisFinallyDefault.java"));
    }

    @Test
    public void testFinallyResourceScopeFieldsDisabled() throws Exception {
        verifyWithInlineConfigParser(getPath("InputRequireThisFinallyFieldsDisabled.java"));
    }

    @Test
    public void testCatchVariables() throws Exception {
        final String[] expected = {
            "38:21: " + getCheckMessage(MSG_VARIABLE, "ex", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisCatchVariables.java"), expected);
    }

    @Test
    public void testEnumConstant() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisEnumConstant.java"), expected);
    }

    @Test
    public void testAnnotationInterface() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationInterface.java"), expected);
    }

    @Test
    public void testFor() throws Exception {
        final String[] expected = {
            "22:13: " + getCheckMessage(MSG_VARIABLE, "bottom", ""),
            "30:32: " + getCheckMessage(MSG_VARIABLE, "name", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisFor.java"), expected);
    }

    @Test
    public void testFinalInstanceVariable() throws Exception {
        final String[] expected = {
            "18:13: " + getCheckMessage(MSG_VARIABLE, "y", ""),
            "19:13: " + getCheckMessage(MSG_VARIABLE, "z", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisFinalInstanceVariable.java"), expected);
    }

    @Test
    public void testFinalInstanceVariableViolationLocation() throws Exception {
        final String[] expected = {
            "18:13: " + getCheckMessage(MSG_VARIABLE, "z", ""),
            "19:9: " + getCheckMessage(MSG_VARIABLE, "v", ""),
            "21:17: " + getCheckMessage(MSG_VARIABLE, "y", ""),
            "35:9: " + getCheckMessage(MSG_VARIABLE, "w", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisFinalInstanceVariableViolationLocation.java"), expected);
    }

    @Test
    public void testFinalInstanceVariableViolationLocation2() throws Exception {
        final String[] expected = {
            "28:13: " + getCheckMessage(MSG_VARIABLE, "b", ""),
            "29:9: " + getCheckMessage(MSG_VARIABLE, "b", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisFinalInstanceVariableViolationLocation2.java"), expected);
    }

    @Test
    public void testFinalInstanceVariableViolationLocation3() throws Exception {
        final String[] expected = {
            "22:9: " + getCheckMessage(MSG_VARIABLE, "other", ""),
            "24:9: " + getCheckMessage(MSG_VARIABLE, "helper", ""),
            "29:17: " + getCheckMessage(MSG_VARIABLE, "g", ""),
            "32:9: " + getCheckMessage(MSG_VARIABLE, "e", ""),
            "37:13: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "39:17: " + getCheckMessage(MSG_VARIABLE, "d", ""),
            "41:13: " + getCheckMessage(MSG_VARIABLE, "e", ""),
            "42:13: " + getCheckMessage(MSG_VARIABLE, "f", ""),
            "46:9: " + getCheckMessage(MSG_VARIABLE, "other", ""),
            "46:17: " + getCheckMessage(MSG_VARIABLE, "a", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisFinalInstanceVariableViolationLocation3.java"),
                expected);
    }

    @Test
    public void testFinalInstanceVariableViolationLocation4() throws Exception {
        final String[] expected = {
            "17:9: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "18:21: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "27:13: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "29:17: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "47:13: " + getCheckMessage(MSG_VARIABLE, "a", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisFinalInstanceVariableViolationLocation4.java"), expected);
    }

    @Test
    public void testFinalInstanceVariableViolationLocation5() throws Exception {
        final String[] expected = {
            "19:9: " + getCheckMessage(MSG_VARIABLE, "other", ""),
            "21:9: " + getCheckMessage(MSG_VARIABLE, "helper", ""),
            "30:17: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "34:13: " + getCheckMessage(MSG_VARIABLE, "other", ""),
            "41:9: " + getCheckMessage(MSG_VARIABLE, "a", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisFinalInstanceVariableViolationLocation5.java"), expected);
    }

    @Test
    public void test() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisCaseGroup.java"), expected);
    }

    @Test
    public void testExtendedMethod() throws Exception {
        final String[] expected = {
            "31:9: " + getCheckMessage(MSG_VARIABLE, "EXPR", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisExtendedMethod.java"), expected);
    }

    @Test
    public void testRecordsAndCompactCtors() throws Exception {
        final String[] expected = {
            "18:13: " + getCheckMessage(MSG_METHOD, "method1", ""),
            "19:13: " + getCheckMessage(MSG_METHOD, "method2", ""),
            "20:13: " + getCheckMessage(MSG_METHOD, "method3", ""),
            "30:13: " + getCheckMessage(MSG_METHOD, "method1", ""),
            "56:13: " + getCheckMessage(MSG_METHOD, "method1", ""),
            "57:13: " + getCheckMessage(MSG_METHOD, "method2", ""),
            "58:13: " + getCheckMessage(MSG_METHOD, "method3", ""),
            "68:13: " + getCheckMessage(MSG_METHOD, "method1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisRecordsAndCompactCtors.java"),
                expected);
    }

    @Test
    public void testRecordCompactCtors() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisRecordCompactCtors.java"),
                expected);
    }

    @Test
    public void testRecordsAsTopLevel() throws Exception {
        final String[] expected = {
            "17:9: " + getCheckMessage(MSG_METHOD, "method1", ""),
            "18:9: " + getCheckMessage(MSG_METHOD, "method2", ""),
            "19:9: " + getCheckMessage(MSG_METHOD, "method3", ""),
            "26:9: " + getCheckMessage(MSG_METHOD, "method1", ""),
            "30:21: " + getCheckMessage(MSG_VARIABLE, "x", ""),
            "38:17: " + getCheckMessage(MSG_VARIABLE, "y", ""),
            "45:9: " + getCheckMessage(MSG_METHOD, "method1", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisRecordAsTopLevel.java"),
                expected);
    }

    @Test
    public void testRecordsDefault() throws Exception {
        final String[] expected = {
            "26:9: " + getCheckMessage(MSG_VARIABLE, "x", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisRecordDefault.java"),
                expected);
    }

    @Test
    public void testRecordsWithCheckFields() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputRequireThisRecordsWithCheckFields.java"),
                expected);
    }

    @Test
    public void testRecordsWithCheckFieldsOverlap() throws Exception {
        final String[] expected = {
            "20:20: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "39:20: " + getCheckMessage(MSG_VARIABLE, "a", ""),
            "46:16: " + getCheckMessage(MSG_VARIABLE, "a", ""),
        };
        verifyWithInlineConfigParser(
                getPath("InputRequireThisRecordsWithCheckFieldsOverlap.java"),
                expected);
    }

    @Test
    public void testLocalClassesInsideLambdas() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
            getPath("InputRequireThisLocalClassesInsideLambdas.java"),
            expected);
    }

    /**
     * We cannot confirm the type of the private class unless using reflection.
     * Until <a href="https://github.com/checkstyle/checkstyle/issues/12666">#12666</a>.
     *
     * @throws Exception when code tested throws an exception.
     */
    @Test
    public void testUnusedMethodCatch() throws Exception {
        final DetailAstImpl ident = new DetailAstImpl();
        ident.setText("testName");

        final Class<?> cls = Class.forName(RequireThisCheck.class.getName() + "$CatchFrame");
        final Object o = TestUtil.instantiate(cls, null, ident);

        final DetailAstImpl actual = TestUtil.invokeMethod(o,
                "getFrameNameIdent", DetailAstImpl.class);
        assertWithMessage("expected ident token")
            .that(actual)
            .isSameInstanceAs(ident);
        assertWithMessage("expected catch frame type")
            .that(TestUtil.invokeMethod(o, "getType", Object.class).toString())
            .isEqualTo("CATCH_FRAME");
    }

    /**
     * We cannot confirm the type of the private class unless using reflection.
     * Until <a href="https://github.com/checkstyle/checkstyle/issues/12666">#12666</a>.
     *
     * @throws Exception when code tested throws an exception.
     */
    @Test
    public void testUnusedMethodFor() throws Exception {
        final DetailAstImpl ident = new DetailAstImpl();
        ident.setText("testName");

        final Class<?> cls = Class.forName(RequireThisCheck.class.getName() + "$ForFrame");
        final Object o = TestUtil.instantiate(cls, null, ident);

        assertWithMessage("expected for frame type")
            .that(TestUtil.invokeMethod(o, "getType", Object.class).toString())
            .isEqualTo("FOR_FRAME");
    }

    /**
     * We cannot reproduce situation when visitToken is called and leaveToken is not.
     * So, we have to use reflection to be sure that even in such situation
     * state of the field will be cleared.
     *
     * @throws Exception when code tested throws exception
     */
    @Test
    public void testClearState() throws Exception {
        final RequireThisCheck check = new RequireThisCheck();
        final DetailAST root = JavaParser.parseFile(
                new File(getPath("InputRequireThisSimple.java")),
                JavaParser.Options.WITHOUT_COMMENTS);
        final Optional<DetailAST> classDef = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.CLASS_DEF);

        assertWithMessage("Ast should contain CLASS_DEF")
                .that(classDef.isPresent())
                .isTrue();
        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, classDef.orElseThrow(),
                        "current", current -> ((Collection<?>) current).isEmpty()))
                .isTrue();
    }

    @Test
    public void testLocalTypeDefsInsideLambdasTwo() throws Exception {
        final String[] expected = {
            "89:9: " + getCheckMessage(MSG_VARIABLE, "index", ""),
            "98:21: " + getCheckMessage(MSG_VARIABLE, "index", ""),
            "112:29: " + getCheckMessage(MSG_VARIABLE, "index", ""),
        };
        verifyWithInlineConfigParser(
            getPath("InputRequireThisLocalTypeDefsInsideLambdas.java"), expected);
    }

    @Test
    public void testAnnotationFieldDoesNotRequireThis() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationField.java"), expected);
    }

    @Test
    public void testAnnotationDefaultValueIsIgnored() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationDefault.java"), expected);
    }

    @Test
    public void testAnnotationUsageIsIgnored() throws Exception {
        final String[] expected = {
            "45:9: " + getCheckMessage(MSG_VARIABLE, "value", ""),
            "46:9: " + getCheckMessage(MSG_VARIABLE, "name", ""),
            "47:9: " + getCheckMessage(MSG_VARIABLE, "outer", ""),
        };

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationMutation.java"), expected);
    }

    @Test
    public void testAnnotationConstantOverlappingTrue() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationConstantOverlappingTrue.java"), expected);
    }

    @Test
    public void testAnnotationConstantOverlappingFalse() throws Exception {
        final String[] expected = {
            "20:18: " + getCheckMessage(MSG_VARIABLE, "CONTAINER", ""),
            "27:31: " + getCheckMessage(MSG_VARIABLE, "warningsType", ""),
        };

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationConstantOverlappingFalse.java"), expected);
    }

    @Test
    public void testAnnotationQualified() throws Exception {
        final String[] expected = {
            "20:19: " + getCheckMessage(MSG_VARIABLE, "CONTAINER", ""),
        };

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationQualified.java"), expected);
    }

    @Test
    public void testAnnotationQualifiedDot() throws Exception {
        final String[] expected = {
            "31:22: " + getCheckMessage(MSG_VARIABLE, "value", ""),
        };

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationQualifiedDot.java"), expected);
    }

    @Test
    public void testAnnotationOverlappingTrue() throws Exception {
        final String[] expected = {
            "31:9: " + getCheckMessage(MSG_VARIABLE, "value", ""),
            "39:9: " + getCheckMessage(MSG_VARIABLE, "Outer", ""),
        };

        verifyWithInlineConfigParser(
                getPath("InputRequireThisAnnotationOverlappingTrue.java"), expected);
    }

    /**
     * Verifies that {@link RequireThisCheckPatternScopeHelper} has a private constructor.
     *
     * @throws Exception if reflection fails.
     */
    @Test
    public void testPatternScopeHelperPrivateConstructor() throws Exception {
        assertWithMessage("Constructor is not private")
                .that(TestUtil.isUtilsClassHasPrivateConstructor(
                        RequireThisCheckPatternScopeHelper.class))
                .isTrue();
    }

    /**
     * Verifies that {@link RequireThisCheckPatternScopeHelper#isPatternVariableInScope}
     * stops cleanly when walking up to a root AST node with a {@code null} parent.
     */
    @Test
    public void testPatternScopeHelperNullParent() {
        final DetailAstImpl ast = new DetailAstImpl();
        ast.setText("p");
        final DetailAstImpl boundary = new DetailAstImpl();
        assertWithMessage("Orphan IDENT should not be in pattern variable scope")
                .that(RequireThisCheckPatternScopeHelper.isPatternVariableInScope(ast, boundary))
                .isFalse();
    }

    @ParameterizedTest
    @MethodSource("patternVariableCases")
    public final void testPatternVariables(String inputFile, String[]... rawExpected)
            throws Exception {
        final String[] expected = Arrays.stream(rawExpected)
                .map(entry -> entry[0] + ": " + getCheckMessage(MSG_VARIABLE, entry[1], ""))
                .toArray(String[]::new);
        verifyWithInlineConfigParser(getPath(inputFile), expected);
    }

    private static Stream<Arguments> patternVariableCases() {
        return Stream.of(
            Arguments.of("InputRequireThisPatternVariables.java", new String[][] {
                {"23:13", "p"},
                {"27:13", "s"},
                {"28:13", "n"},
                {"50:22", "p"},
                {"58:13", "p"},
                {"63:38", "p"},
                {"65:13", "p"},
                {"71:46", "p"},
                {"86:13", "p"},
                {"99:9", "p"},
            }),
            Arguments.of("InputRequireThisPatternVariables2.java", new String[][] {
                {"50:16", "p"},
                {"57:16", "p"},
                {"65:28", "p"},
            }),
            Arguments.of("InputRequireThisPatternVariables3.java", new String[][] {
                {"21:21", "p"},
                {"38:24", "p"},
                {"46:31", "p"},
                {"53:30", "p"},
                {"55:58", "p"},
                {"60:50", "p"},
                {"64:25", "p"},
                {"68:23", "p"},
                {"73:13", "p"},
                {"79:23", "p"},
                {"83:51", "p"},
            }),
            Arguments.of("InputRequireThisPatternVariables4.java", new String[][] {
                {"21:13", "p"},
                {"23:41", "p"},
                {"25:13", "p"},
                {"27:22", "p"},
                {"37:65", "p"},
                {"64:9", "p"},
                {"77:9", "p"},
                {"93:9", "p"},
            }),
            Arguments.of("InputRequireThisPatternVariables5.java", new String[][] {
                {"17:31", "p"},
                {"22:13", "p"},
                {"28:13", "p"},
                {"34:13", "p"},
                {"40:32", "p"},
                {"42:46", "p"},
                {"45:24", "p"},
                {"51:13", "p"},
                {"53:50", "p"},
                {"55:33", "p"},
                {"57:22", "p"},
                {"70:9", "p"},
                {"90:9", "p"},
            }),
            Arguments.of("InputRequireThisPatternVariablesValidateOnlyOverlapping.java",
                    new String[0][])
        );
    }

}
