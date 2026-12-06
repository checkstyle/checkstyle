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

package com.puppycrawl.tools.checkstyle.utils;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.Scope;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class ScopeUtilTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/utils/scopeutil";
    }

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(ScopeUtil.class))
                .isTrue();
    }

    /**
     * Verifies the in class block case of {@code ScopeUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testInClassBlock() {
        assertWithMessage("Should return false when passed is not class")
                .that(ScopeUtil.isInClassBlock(new DetailAstImpl()))
                .isFalse();
        assertWithMessage("Should return false when passed is not class")
                .that(ScopeUtil
                        .isInClassBlock(getNode(TokenTypes.LITERAL_NEW, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return true when passed is class")
                .that(ScopeUtil.isInClassBlock(
                        getNode(TokenTypes.OBJBLOCK, TokenTypes.CLASS_DEF, TokenTypes.MODIFIERS)))
                .isTrue();
        assertWithMessage("Should return false when passed is not class")
                .that(ScopeUtil.isInClassBlock(getNode(TokenTypes.CLASS_DEF,
                        TokenTypes.INTERFACE_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not class")
                .that(ScopeUtil.isInClassBlock(getNode(TokenTypes.CLASS_DEF,
                        TokenTypes.ANNOTATION_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not class")
                .that(ScopeUtil.isInClassBlock(
                        getNode(TokenTypes.CLASS_DEF, TokenTypes.ENUM_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not class")
                .that(ScopeUtil.isInClassBlock(
                        getNode(TokenTypes.CLASS_DEF, TokenTypes.LITERAL_NEW, TokenTypes.IDENT)))
                .isFalse();
        assertWithMessage("Should return false when passed is not expected")
                .that(ScopeUtil.isInClassBlock(getNode(TokenTypes.PACKAGE_DEF, TokenTypes.DOT)))
                .isFalse();
    }

    /**
     * Verifies the in enum block case of {@code ScopeUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testInEnumBlock() {
        assertWithMessage("Should return false when passed is not enum")
                .that(ScopeUtil.isInEnumBlock(new DetailAstImpl()))
                .isFalse();
        assertWithMessage("Should return false when passed is not enum")
                .that(ScopeUtil
                        .isInEnumBlock(getNode(TokenTypes.LITERAL_NEW, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return true when passed is enum")
                .that(ScopeUtil.isInEnumBlock(
                        getNode(TokenTypes.OBJBLOCK, TokenTypes.ENUM_DEF, TokenTypes.MODIFIERS)))
                .isTrue();
        assertWithMessage("Should return false when passed is not enum")
                .that(ScopeUtil.isInEnumBlock(getNode(TokenTypes.ENUM_DEF, TokenTypes.INTERFACE_DEF,
                        TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not enum")
                .that(ScopeUtil.isInEnumBlock(getNode(TokenTypes.ENUM_DEF,
                        TokenTypes.ANNOTATION_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not enum")
                .that(ScopeUtil.isInEnumBlock(
                        getNode(TokenTypes.ENUM_DEF, TokenTypes.CLASS_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not enum")
                .that(ScopeUtil.isInEnumBlock(
                        getNode(TokenTypes.ENUM_DEF, TokenTypes.LITERAL_NEW, TokenTypes.IDENT)))
                .isFalse();
        assertWithMessage("Should return false when passed is not expected")
                .that(ScopeUtil.isInEnumBlock(getNode(TokenTypes.PACKAGE_DEF, TokenTypes.DOT)))
                .isFalse();
    }

    /**
     * Verifies the is in code block case of {@code ScopeUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsInCodeBlock() {
        assertWithMessage("invalid result")
                .that(ScopeUtil.isInCodeBlock(getNode(TokenTypes.CLASS_DEF)))
                .isFalse();
        assertWithMessage("invalid result")
                .that(ScopeUtil.isInCodeBlock(getNode(TokenTypes.METHOD_DEF)))
                .isFalse();
        assertWithMessage("invalid result")
                .that(ScopeUtil.isInCodeBlock(getNode(TokenTypes.ASSIGN, TokenTypes.VARIABLE_DEF)))
                .isFalse();
        assertWithMessage("invalid result")
                .that(ScopeUtil.isInCodeBlock(getNode(TokenTypes.METHOD_DEF, TokenTypes.OBJBLOCK)))
                .isTrue();
        assertWithMessage("invalid result")
                .that(ScopeUtil.isInCodeBlock(getNode(TokenTypes.CTOR_DEF, TokenTypes.OBJBLOCK)))
                .isTrue();
        assertWithMessage("invalid result")
                .that(ScopeUtil
                        .isInCodeBlock(getNode(TokenTypes.INSTANCE_INIT, TokenTypes.OBJBLOCK)))
                .isTrue();
        assertWithMessage("invalid result")
                .that(ScopeUtil.isInCodeBlock(getNode(TokenTypes.STATIC_INIT, TokenTypes.OBJBLOCK)))
                .isTrue();
        assertWithMessage("invalid result")
                .that(ScopeUtil.isInCodeBlock(getNode(TokenTypes.LAMBDA, TokenTypes.ASSIGN)))
                .isTrue();
    }

    @Test
    public void testIsInCodeBlockWithCompactCtor() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputScopeUtilJavadocVariableCompactCtor.java"), expected);
    }

    /**
     * Verifies the in record block case of {@code ScopeUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testInRecordBlock() {
        assertWithMessage("Should return false when passed is not record")
                .that(ScopeUtil.isInRecordBlock(new DetailAstImpl()))
                .isFalse();
        assertWithMessage("Should return false when passed is not record")
                .that(ScopeUtil
                        .isInRecordBlock(getNode(TokenTypes.LITERAL_NEW, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return true when passed is record")
                .that(ScopeUtil.isInRecordBlock(
                        getNode(TokenTypes.OBJBLOCK, TokenTypes.RECORD_DEF, TokenTypes.MODIFIERS)))
                .isTrue();
        assertWithMessage("Should return false when passed is not record")
                .that(ScopeUtil.isInRecordBlock(getNode(TokenTypes.RECORD_DEF,
                        TokenTypes.INTERFACE_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not record")
                .that(ScopeUtil.isInRecordBlock(getNode(TokenTypes.RECORD_DEF,
                        TokenTypes.ANNOTATION_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not record")
                .that(ScopeUtil.isInRecordBlock(
                        getNode(TokenTypes.RECORD_DEF, TokenTypes.ENUM_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
        assertWithMessage("Should return false when passed is not record")
                .that(ScopeUtil.isInRecordBlock(
                        getNode(TokenTypes.RECORD_DEF, TokenTypes.LITERAL_NEW, TokenTypes.IDENT)))
                .isFalse();
        assertWithMessage("Should return false when passed is not expected")
                .that(ScopeUtil.isInRecordBlock(getNode(TokenTypes.PACKAGE_DEF, TokenTypes.DOT)))
                .isFalse();
    }

    /**
     * Verifies the is outer most type interface case of {@code ScopeUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsOuterMostTypeInterface() {
        assertWithMessage("Should return false when passed is not outer most type")
                .that(ScopeUtil
                        .isOuterMostType(getNode(TokenTypes.INTERFACE_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
    }

    /**
     * Verifies the is outer most type annotation case of {@code ScopeUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsOuterMostTypeAnnotation() {
        assertWithMessage("Should return false when passed is not outer most type")
                .that(ScopeUtil
                        .isOuterMostType(getNode(TokenTypes.ANNOTATION_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
    }

    /**
     * Verifies the is outer most type enum case of {@code ScopeUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsOuterMostTypeEnum() {
        assertWithMessage("Should return false when passed is not outer most type")
                .that(ScopeUtil.isOuterMostType(getNode(TokenTypes.ENUM_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
    }

    /**
     * Verifies the is outer most type class case of {@code ScopeUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsOuterMostTypeClass() {
        assertWithMessage("Should return false when passed is not outer most type")
                .that(ScopeUtil
                        .isOuterMostType(getNode(TokenTypes.CLASS_DEF, TokenTypes.MODIFIERS)))
                .isFalse();
    }

    /**
     * Verifies the is outer most type package def case of {@code ScopeUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsOuterMostTypePackageDef() {
        assertWithMessage("Should return false when passed is not outer most type")
                .that(ScopeUtil.isOuterMostType(getNode(TokenTypes.PACKAGE_DEF, TokenTypes.DOT)))
                .isTrue();
    }

    /**
     * Verifies the is local variable def catch case of {@code ScopeUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsLocalVariableDefCatch() {
        assertWithMessage("Should return true when passed is variable def")
            .that(ScopeUtil
                .isLocalVariableDef(getNode(TokenTypes.LITERAL_CATCH, TokenTypes.PARAMETER_DEF)))
                .isTrue();
    }

    /**
     * Verifies the is local variable def unexpected case of {@code ScopeUtil}. A verify method is
     * not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsLocalVariableDefUnexpected() {
        assertWithMessage("Should return false when passed is not variable def")
                .that(ScopeUtil.isLocalVariableDef(getNode(TokenTypes.LITERAL_CATCH)))
                .isFalse();
        assertWithMessage("Should return false when passed is not variable def")
                .that(ScopeUtil
                        .isLocalVariableDef(getNode(TokenTypes.COMMA, TokenTypes.PARAMETER_DEF)))
                .isFalse();
    }

    /**
     * Verifies the is local variable def resource case of {@code ScopeUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsLocalVariableDefResource() {
        final DetailAstImpl node = getNode(TokenTypes.RESOURCE);
        final DetailAstImpl modifiers = new DetailAstImpl();
        modifiers.setType(TokenTypes.MODIFIERS);
        node.addChild(modifiers);
        final DetailAstImpl ident = new DetailAstImpl();
        ident.setType(TokenTypes.IDENT);
        node.addChild(ident);
        assertWithMessage("invalid result")
                .that(ScopeUtil.isLocalVariableDef(node))
                .isTrue();
        final DetailAstImpl resourceWithIdent = getNode(TokenTypes.RESOURCE);
        resourceWithIdent.addChild(ident);
        assertWithMessage("invalid result")
                .that(ScopeUtil.isLocalVariableDef(resourceWithIdent))
                .isFalse();
        assertWithMessage("invalid result")
                .that(ScopeUtil.isLocalVariableDef(getNode(TokenTypes.RESOURCE)))
                .isFalse();
    }

    /**
     * Verifies the is local variable def variable case of {@code ScopeUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsLocalVariableDefVariable() {
        assertWithMessage("invalid result")
                .that(ScopeUtil
                        .isLocalVariableDef(getNode(TokenTypes.SLIST, TokenTypes.VARIABLE_DEF)))
                .isTrue();
        assertWithMessage("invalid result")
                .that(ScopeUtil
                        .isLocalVariableDef(getNode(TokenTypes.FOR_INIT, TokenTypes.VARIABLE_DEF)))
                .isTrue();
        assertWithMessage("invalid result")
            .that(ScopeUtil
                .isLocalVariableDef(getNode(TokenTypes.FOR_EACH_CLAUSE, TokenTypes.VARIABLE_DEF)))
                .isTrue();
        assertWithMessage("invalid result")
                .that(ScopeUtil
                        .isLocalVariableDef(getNode(TokenTypes.CLASS_DEF, TokenTypes.VARIABLE_DEF)))
                .isFalse();
    }

    /**
     * Verifies the is class field def case of {@code ScopeUtil}. A verify method is not used, as
     * the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsClassFieldDef() {
        assertWithMessage("Should return true when passed is class field def")
                .that(ScopeUtil.isClassFieldDef(getNode(TokenTypes.CLASS_DEF, TokenTypes.OBJBLOCK,
                        TokenTypes.VARIABLE_DEF)))
                .isTrue();
        assertWithMessage("Should return false when passed is unexpected")
                .that(ScopeUtil.isClassFieldDef(getNode(TokenTypes.CLASS_DEF)))
                .isFalse();
        assertWithMessage("Should return false when passed is method variable def")
                .that(ScopeUtil.isClassFieldDef(
                        getNode(TokenTypes.METHOD_DEF, TokenTypes.SLIST, TokenTypes.VARIABLE_DEF)))
                .isFalse();
    }

    /**
     * Verifies the surrounding scope case of {@code ScopeUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testSurroundingScope() {
        final Optional<Scope> publicScope = ScopeUtil.getSurroundingScope(getNodeWithParentScope(
                TokenTypes.LITERAL_PUBLIC, "public", TokenTypes.ANNOTATION_DEF));
        assertWithMessage("Invalid surrounding scope")
            .that(publicScope)
            .isEqualTo(Optional.of(Scope.PUBLIC));
        final Optional<Scope> protectedScope = ScopeUtil.getSurroundingScope(getNodeWithParentScope(
                TokenTypes.LITERAL_PROTECTED, "protected", TokenTypes.INTERFACE_DEF));
        assertWithMessage("Invalid surrounding scope")
            .that(protectedScope)
            .isEqualTo(Optional.of(Scope.PROTECTED));
        final Optional<Scope> privateScope = ScopeUtil.getSurroundingScope(getNodeWithParentScope(
                TokenTypes.LITERAL_PRIVATE, "private", TokenTypes.ENUM_DEF));
        assertWithMessage("Invalid surrounding scope")
            .that(privateScope)
            .isEqualTo(Optional.of(Scope.PRIVATE));
        final Optional<Scope> staticScope = ScopeUtil.getSurroundingScope(getNodeWithParentScope(
                TokenTypes.LITERAL_STATIC, "static", TokenTypes.CLASS_DEF));
        assertWithMessage("Invalid surrounding scope")
            .that(staticScope)
            .isEqualTo(Optional.of(Scope.PACKAGE));
    }

    /**
     * Verifies the is in scope case of {@code ScopeUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsInScope() {
        assertWithMessage("Should return true when node is in valid scope")
                .that(ScopeUtil.isInScope(getNodeWithParentScope(TokenTypes.LITERAL_PUBLIC,
                        "public", TokenTypes.ANNOTATION_DEF), Scope.PUBLIC))
                .isTrue();
        assertWithMessage("Should return false when node is in invalid scope")
                .that(ScopeUtil.isInScope(getNodeWithParentScope(TokenTypes.LITERAL_PROTECTED,
                        "protected", TokenTypes.INTERFACE_DEF), Scope.PRIVATE))
                .isFalse();
    }

    /**
     * Verifies the surrounding scope of node child of literal new is anoninner case of
     * {@code ScopeUtil}. A verify method is not used, as the utility method is called directly and
     * no check runs over a file.
     */
    @Test
    public void testSurroundingScopeOfNodeChildOfLiteralNewIsAnoninner() {
        final Optional<Scope> scope =
                ScopeUtil.getSurroundingScope(getNode(TokenTypes.LITERAL_NEW, TokenTypes.IDENT));
        assertWithMessage("Invalid surrounding scope")
            .that(scope)
            .isEqualTo(Optional.of(Scope.ANONINNER));
    }

    /**
     * Verifies the get scope of enum constant is public case of {@code ScopeUtil}. A verify method
     * is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetScopeOfEnumConstantIsPublic() {
        final Scope scope = ScopeUtil.getScope(
                getNode(TokenTypes.ENUM_DEF, TokenTypes.OBJBLOCK, TokenTypes.ENUM_CONSTANT_DEF));

        assertWithMessage("Invalid enum constant scope")
                .that(scope)
                .isEqualTo(Scope.PUBLIC);
    }

    /**
     * Verifies the is in interface block case of {@code ScopeUtil}. A verify method is not used, as
     * the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsInInterfaceBlock() {
        final DetailAST ast = getNode(TokenTypes.INTERFACE_DEF, TokenTypes.OBJBLOCK,
                TokenTypes.CLASS_DEF, TokenTypes.MODIFIERS);

        assertWithMessage("Should return true when node is interface block")
                .that(ScopeUtil.isInInterfaceBlock(ast.getParent()))
                .isTrue();
        assertWithMessage("Should return false when node is not interface block")
                .that(ScopeUtil.isInInterfaceBlock(ast))
                .isFalse();
    }

    /**
     * Verifies the is in annotation block case of {@code ScopeUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testIsInAnnotationBlock() {
        final DetailAST ast = getNode(TokenTypes.ANNOTATION_DEF, TokenTypes.OBJBLOCK,
                TokenTypes.INTERFACE_DEF, TokenTypes.MODIFIERS);

        assertWithMessage("Should return true when node is annotation block")
                .that(ScopeUtil.isInAnnotationBlock(ast.getParent()))
                .isTrue();
        assertWithMessage("Should return false when node is not annotation block")
                .that(ScopeUtil.isInAnnotationBlock(ast))
                .isFalse();
    }

    /**
     * Verifies the is in interface or annotation block case of {@code ScopeUtil}. A verify method
     * is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testisInInterfaceOrAnnotationBlock() {
        assertWithMessage("Should return true when node is in interface or annotation block")
                .that(ScopeUtil.isInInterfaceOrAnnotationBlock(
                        getNode(TokenTypes.ANNOTATION_DEF, TokenTypes.OBJBLOCK)))
                .isTrue();
        assertWithMessage("Should return true when node is in interface or annotation block")
                .that(ScopeUtil.isInInterfaceOrAnnotationBlock(
                        getNode(TokenTypes.INTERFACE_DEF, TokenTypes.OBJBLOCK)))
                .isTrue();
        assertWithMessage("Should return false when node is not in interface or annotation block")
                .that(ScopeUtil.isInInterfaceOrAnnotationBlock(
                        getNode(TokenTypes.CLASS_DEF, TokenTypes.OBJBLOCK)))
                .isFalse();
        assertWithMessage("Should return false when node is not in interface or annotation block")
                .that(ScopeUtil.isInInterfaceOrAnnotationBlock(
                        getNode(TokenTypes.LITERAL_NEW, TokenTypes.IDENT)))
                .isFalse();
        assertWithMessage("Should return false when node is not in interface or annotation block")
                .that(ScopeUtil.isInInterfaceOrAnnotationBlock(
                        getNode(TokenTypes.ENUM_DEF, TokenTypes.OBJBLOCK)))
                .isFalse();
    }

    private static DetailAstImpl getNode(int... nodeTypes) {
        DetailAstImpl ast = new DetailAstImpl();
        ast.setType(nodeTypes[0]);
        for (int index = 1; index < nodeTypes.length; index++) {
            final DetailAstImpl astChild = new DetailAstImpl();
            astChild.setType(nodeTypes[index]);
            ast.addChild(astChild);
            ast = astChild;
        }
        return ast;
    }

    private static DetailAST getNodeWithParentScope(int literal, String scope,
                                                    int parentTokenType) {
        final DetailAstImpl ast = getNode(parentTokenType, TokenTypes.MODIFIERS, literal);
        ast.setText(scope);
        final DetailAstImpl ast2 = getNode(TokenTypes.OBJBLOCK);
        ((DetailAstImpl) ast.getParent().getParent()).addChild(ast2);
        return ast;
    }

}
