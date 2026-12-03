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
import static com.puppycrawl.tools.checkstyle.checks.coding.UnusedPrivateFieldCheck.MSG_PRIVATE_FIELD;

import java.util.AbstractMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

class UnusedPrivateFieldCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {

        return "com/puppycrawl/tools/checkstyle/checks/coding/unusedprivatefield";
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final UnusedPrivateFieldCheck checkObj =
                new UnusedPrivateFieldCheck();
        final int[] actual = checkObj.getRequiredTokens();

        final int[] expected = {
            TokenTypes.IMPORT,
            TokenTypes.OBJBLOCK,
            TokenTypes.VARIABLE_DEF,
            TokenTypes.PARAMETER_DEF,
            TokenTypes.PARAMETERS,
            TokenTypes.SLIST,
            TokenTypes.IDENT,
            TokenTypes.METHOD_DEF,
            TokenTypes.CTOR_DEF,
            TokenTypes.LAMBDA,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_CATCH,
        };
        assertWithMessage("Required tokens are invalid")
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
        final UnusedPrivateFieldCheck typeParameterNameCheckObj =
                new UnusedPrivateFieldCheck();
        final int[] actual = typeParameterNameCheckObj.getAcceptableTokens();

        final int[] expected = {
            TokenTypes.IMPORT,
            TokenTypes.OBJBLOCK,
            TokenTypes.VARIABLE_DEF,
            TokenTypes.PARAMETER_DEF,
            TokenTypes.PARAMETERS,
            TokenTypes.SLIST,
            TokenTypes.IDENT,
            TokenTypes.METHOD_DEF,
            TokenTypes.CTOR_DEF,
            TokenTypes.LAMBDA,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_CATCH,
        };
        assertWithMessage("Acceptable tokens are invalid")
                .that(actual)
                .isEqualTo(expected);
    }

    @Test
    public void testUnusedPrivateField() throws Exception {
        final String[] expected = {
            "12:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
            "20:30: " + getCheckMessage(MSG_PRIVATE_FIELD, "CONSTANT"),
            "26:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "innerUnused"),
            "31:24: " + getCheckMessage(MSG_PRIVATE_FIELD, "field"),
            "33:23: " + getCheckMessage(MSG_PRIVATE_FIELD, "field2"),
            "49:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "x"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateField.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldNames() throws Exception {
        final String[] expected = {
            "12:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "value"),
            "29:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "data"),
            "55:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "i"),

        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldNameConflict.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldScope() throws Exception {
        final String[] expected = {
            "20:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "count"),
            "28:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "size"),
            "33:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "flag"),
            "44:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "limit"),
            "46:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "index"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldScopeEdgeCases.java"), expected);
    }

    @Test
    public void testUnusedPrivateField2() throws Exception {
        final String[] expected = {
            "12:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
            "14:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "anotherUnused"),
            "16:20: " + getCheckMessage(MSG_PRIVATE_FIELD, "yetAnother"),
            "25:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "field"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateField2.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldThis() throws Exception {
        final String[] expected = {
            "24:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "value"),
            "30:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "count"),
            "43:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "flag"),
            "51:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "data"),
            "60:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "size"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldThisAccess.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationLombok() throws Exception {
        final String[] expected = {
            "17:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),

        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationLombok.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationIgnored() throws Exception {
        final String[] expected = {
            "17:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),

        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationIgnored.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldQualifiedThis() throws Exception {
        final String[] expected = {
            "15:29: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldQualifiedThis.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationNotIgnored() throws Exception {
        final String[] expected = {
            "15:20: " + getCheckMessage(MSG_PRIVATE_FIELD, "service"),
            "17:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationNotIgnored.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldUnresolvable() throws Exception {
        final String[] expected = {
            "15:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "field"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputUnusedPrivateFieldQualifiedThisUnresolvable.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationShortName() throws Exception {
        final String[] expected = {
            "17:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationShortName.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationMultiple() throws Exception {
        final String[] expected = {
            "25:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationMultiple.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationCanonicalNameUsage() throws Exception {
        final String[] expected = {
            "17:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationCanonicalNameUsage.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationSecondOfMultiple() throws Exception {
        final String[] expected = {
            "19:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationSecondOfMultiple.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldIgnoredFieldNamesCustom() throws Exception {
        final String[] expected = {
            "16:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldIgnoredFieldNamesCustom.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationClassLevel() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationClassLevel.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotation() throws Exception {
        final String[] expected = {
            "14:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnonymousClass.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldString() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputUnusedPrivateFieldEmptyString.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldIgnored() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputUnusedPrivateFieldIgnored.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldEmpty() throws Exception {
        final String[] expected = {
            "14:26: " + getCheckMessage(MSG_PRIVATE_FIELD, "obj"),
            "20:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "value"),
            "22:32: " + getCheckMessage(MSG_PRIVATE_FIELD, "r"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldScopeStackEmpty.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldTwo() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputUnusedPrivateFieldAnnotation.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldNested() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldNestedAccess.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldNestedScopes() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldNestedScopes.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldAnnotationSerialShortName() throws Exception {
        final String[] expected = {
            "17:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldAnnotationSerialShortName.java"),
                expected);
    }

    @Test
    public void testUnusedPrivateFieldMethodDef() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldMethodDef.java"), expected);
    }

    @Test
    public void testUnusedPrivateField3() throws Exception {
        final String[] expected = {
            "19:30: " + getCheckMessage(MSG_PRIVATE_FIELD, "CONSTANT"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateField3.java"), expected);
    }

    @Test
    public void testUsedFieldBranch() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateField4.java"), expected);
    }

    @Test
    public void testStateClearedWithinSingleFile() throws Exception {
        final String[] expected = {
            "11:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "a"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldState.java"), expected);
    }

    @Test
    public void testStateClearedBetweenFiles() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldFirst.java"),
                getPath("InputUnusedPrivateFieldTwo.java"), expected
        );
    }

    @Test
    public void testUnusedPrivateFieldLambdaScope() throws Exception {
        final String[] expected = {
            "21:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
            "38:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "size"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldLambdaScope.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldDeclarationNameCollision() throws Exception {
        final String[] expected = {
            "12:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "myClass"),
            "15:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "myInterface"),
            "18:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "myEnum"),
            "21:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "myRecord"),
            "24:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "myAnnotation"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldDeclarationNameCollision.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldForCatchScope() throws Exception {
        final String[] expected = {
            "38:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "unused"),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldForCatchScope.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldOuterUsed() throws Exception {
        final String[] expected = {
            "16:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "value"),
            "26:25: " + getCheckMessage(MSG_PRIVATE_FIELD, "x"),
            "36:29: " + getCheckMessage(MSG_PRIVATE_FIELD, "unusedField"),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldOuterUsed.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldOuterUnused() throws Exception {
        final String[] expected = {
            "12:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "value"),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldOuterUnused.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldDotAccessForms() throws Exception {
        final String[] expected = {
            "24:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "objField"),
            "26:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "shared"),
            "60:21: " + getCheckMessage(MSG_PRIVATE_FIELD, "middleField"),
            "79:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "shadowTarget"),
        };

        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldDotAccessForms.java"), expected);
    }

    @Test
    public void testUnusedPrivateFieldLocalVarType() throws Exception {
        final String[] expected = {
            "11:17: " + getCheckMessage(MSG_PRIVATE_FIELD, "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputUnusedPrivateFieldLocalVarType.java"), expected);
    }

    /**
     * Verifies that the check clears its enclosing type names in {@code beginTree}. A verify method
     * is not used, as an input file cannot show state left over from a previous tree, so the field
     * is checked through reflection.
     */
    @Test
    public void testClearStateVariables() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();
        final Deque<Set<String>> usedFieldsStack = new ArrayDeque<>();
        usedFieldsStack.push(new HashSet<>());
        TestUtil.setInternalState(check, "enclosingTypeNames", usedFieldsStack);
        check.beginTree(null);
        final Deque<?> clearedStack = (Deque<?>) TestUtil.getInternalState(check,
                "enclosingTypeNames", Deque.class);
        assertWithMessage("usedFieldsStack state is not cleared on beginTree")
                .that(clearedStack)
                .isEmpty();
    }

    /**
     * Verifies that the check clears its private fields stack in {@code beginTree}. A verify method
     * is not used, as an input file cannot show state left over from a previous tree, so the field
     * is checked through reflection.
     */
    @Test
    public void testClearStatePrivateFieldsStack() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();

        final Deque<Map<String, DetailAST>> stack = new ArrayDeque<>();
        stack.push(new HashMap<>());
        TestUtil.setInternalState(check, "privateFields", stack);
        check.beginTree(null);

        final Deque<?> privateFieldsStack = (Deque<?>) TestUtil.getInternalState(check,
            "privateFields", Deque.class);
        assertWithMessage("privateFields state is not cleared on beginTree")
                .that(privateFieldsStack)
                .isEmpty();
    }

    /**
     * Verifies that the check clears its used global fields in {@code beginTree}. A verify method
     * is not used, as an input file cannot show state left over from a previous tree, so the field
     * is checked through reflection.
     */
    @Test
    public void testClearStateGlobalFields() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();
        final Set<String> globalUsedFields = new HashSet<>();
        globalUsedFields.add("someField");
        TestUtil.setInternalState(check, "globalUsedFields", globalUsedFields);
        check.beginTree(null);
        final Set<?> cleared = (Set<?>) TestUtil.getInternalState(check,
                "globalUsedFields", Set.class);
        assertWithMessage("globalUsedFields state is not cleared on beginTree")
                .that(cleared)
                .isEmpty();
    }

    /**
     * Verifies that the check clears its scope stack in {@code beginTree}. A verify method is not
     * used, as an input file cannot show state left over from a previous tree, so the field is
     * checked through reflection.
     */
    @Test
    public void testClearStateScopeStack() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();

        final Deque<Set<String>> stack = new ArrayDeque<>();
        stack.push(new HashSet<>());
        TestUtil.setInternalState(check, "scopeStack", stack);
        check.beginTree(null);

        final Deque<?> scopeStack = (Deque<?>) TestUtil.getInternalState(check,
            "scopeStack", Deque.class);

        assertWithMessage("scopeStack state is not cleared on beginTree")
                .that(scopeStack)
                .isEmpty();
    }

    /**
     * Verifies that the check clears its scope stack snapshots in {@code beginTree}. A verify
     * method is not used, as an input file cannot show state left over from a previous tree, so the
     * field is checked through reflection.
     */
    @Test
    public void testClearStateScopeStackSnapshots() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();

        final Deque<Set<String>> stack = new ArrayDeque<>();
        stack.push(new HashSet<>());
        TestUtil.setInternalState(check, "scopeStackSnapshots", stack);
        check.beginTree(null);

        final Deque<?> scopeStack = (Deque<?>) TestUtil.getInternalState(check,
            "scopeStackSnapshots", Deque.class);

        assertWithMessage("scopeStackSnapshots state is not cleared on beginTree")
                .that(scopeStack)
                .isEmpty();
    }

    /**
     * Verifies that the check clears its pending fields in {@code beginTree}. A verify method is
     * not used, as an input file cannot show state left over from a previous tree, so the field is
     * checked through reflection.
     */
    @Test
    public void testClearStatePendingFields() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();
        final List<Map.Entry<String, DetailAST>> list = new ArrayList<>();
        list.add(new AbstractMap.SimpleEntry<>("someField", null));

        TestUtil.setInternalState(check, "pendingFields", list);
        check.beginTree(null);

        final List<?> pendingFields =
                (List<?>) TestUtil.getInternalState(check, "pendingFields", List.class);

        assertWithMessage("pendingFields state is not cleared on beginTree")
                .that(pendingFields)
                .isEmpty();
    }

    /**
     * Verifies that the ignored annotation names start empty. A verify method is not used, as the
     * field is read through reflection right after construction.
     */
    @Test
    public void testIgnoreAnnotationShortNamesInitializedInConstructor() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();
        final Set<?> shortNames =
                (Set<?>) TestUtil.getInternalState(
                        check, "ignoreAnnotationShortNames", Set.class);

        assertWithMessage("ignoreAnnotationShortNames should be initialized, not null")
                .that(shortNames)
                .isNotNull();
        assertWithMessage("ignoreAnnotationShortNames should start empty")
                .that(shortNames)
                .isEmpty();
    }

    /**
     * Verifies that the check clears its field usages in {@code beginTree}. A verify method is not
     * used, as an input file cannot show state left over from a previous tree, so the field is
     * checked through reflection.
     */
    @Test
    public void testClearStateFieldUsages() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();
        final List<Object> usages = new ArrayList<>();
        usages.add(new Object());
        TestUtil.setInternalState(check, "fieldUsages", usages);
        check.beginTree(null);
        final List<?> cleared = (List<?>)
                TestUtil.getInternalState(check, "fieldUsages", List.class);
        assertWithMessage("fieldUsages state is not cleared on beginTree")
                .that(cleared).isEmpty();
    }

    /**
     * Verifies that the check clears its typed usages in {@code beginTree}. A verify method is not
     * used, as an input file cannot show state left over from a previous tree, so the field is
     * checked through reflection.
     */
    @Test
    public void testClearStateFieldTypedUsages() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();
        final List<Object> usages = new ArrayList<>();
        usages.add(new Object());
        TestUtil.setInternalState(check, "typedUsages", usages);
        check.beginTree(null);
        final List<?> cleared = (List<?>)
                TestUtil.getInternalState(check, "typedUsages", List.class);
        assertWithMessage("fieldUsages state is not cleared on beginTree")
                .that(cleared).isEmpty();
    }

    /**
     * Verifies that the check clears its private fields by type in {@code beginTree}. A verify
     * method is not used, as an input file cannot show state left over from a previous tree, so the
     * field is checked through reflection.
     */
    @Test
    public void testClearStatePrivateFieldsByType() {
        final UnusedPrivateFieldCheck check = new UnusedPrivateFieldCheck();
        final Map<Object, Object> map = new HashMap<>();
        map.put("clear", new Object());
        TestUtil.setInternalState(check, "privateFieldsByType", map);
        check.beginTree(null);
        final Map<?, ?> cleared = (Map<?, ?>)
                TestUtil.getInternalState(check, "privateFieldsByType", Map.class);
        assertWithMessage("privateFieldsByType state is not cleared on beginTree")
                .that(cleared).isEmpty();
    }

}
