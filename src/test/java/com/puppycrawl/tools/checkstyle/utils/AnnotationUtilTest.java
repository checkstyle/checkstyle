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
import static com.puppycrawl.tools.checkstyle.checks.annotation.SuppressWarningsCheck.MSG_KEY_SUPPRESSED_WARNING_NOT_ALLOWED;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.instantiate;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.annotation.SuppressWarningsCheck;

public class AnnotationUtilTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/utils/annotationutil";
    }

    @Test
    public void testIsProperUtilsClass() {
        final ReflectiveOperationException exc =
                getExpectedThrowable(ReflectiveOperationException.class, () -> {
                    instantiate(AnnotationUtil.class);
                });
        assertWithMessage("Invalid exception message")
            .that(exc)
            .hasCauseThat()
            .hasMessageThat()
            .isEqualTo("do not instantiate.");
    }

    @Test
    public void testContainsAnnotationNull() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.containsAnnotation(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null. Pass a parsed DetailAST node.");
    }

    @Test
    public void testContainsAnnotationNull2() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.containsAnnotation(null, "");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null");
    }

    @Test
    public void testContainsAnnotationFalse() {
        final DetailAstImpl ast = new DetailAstImpl();
        ast.setType(1);
        assertWithMessage("AnnotationUtil should not contain %s", ast)
                .that(AnnotationUtil.containsAnnotation(ast))
                .isFalse();
    }

    @Test
    public void testContainsAnnotationFalse2() {
        final DetailAstImpl ast = new DetailAstImpl();
        ast.setType(1);
        final DetailAstImpl ast2 = new DetailAstImpl();
        ast2.setType(TokenTypes.MODIFIERS);
        ast.addChild(ast2);
        assertWithMessage("AnnotationUtil should not contain %s", ast)
                .that(AnnotationUtil.containsAnnotation(ast))
                .isFalse();
    }

    @Test
    public void testContainsAnnotationTrue() {
        final DetailAstImpl ast = new DetailAstImpl();
        ast.setType(1);
        final DetailAstImpl ast2 = new DetailAstImpl();
        ast2.setType(TokenTypes.MODIFIERS);
        ast.addChild(ast2);
        final DetailAstImpl ast3 = new DetailAstImpl();
        ast3.setType(TokenTypes.ANNOTATION);
        ast2.addChild(ast3);
        assertWithMessage("AnnotationUtil should contain %s", ast)
                .that(AnnotationUtil.containsAnnotation(ast))
                .isTrue();
    }

    @Test
    public void testAnnotationHolderNull() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotationHolder(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null. Pass a parsed DetailAST node.");
    }

    @Test
    public void testAnnotationNull() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotation(null, null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null");
    }

    @Test
    public void testAnnotationNull2() {
        final DetailAST ast = new DetailAstImpl();
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotation(ast, null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the annotation is null for node " + ast);
    }

    @Test
    public void testAnnotationEmpty() {
        final DetailAST ast = new DetailAstImpl();
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotation(ast, "");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the annotation is empty or spaces for node " + ast);
    }

    @Test
    public void testContainsAnnotationWithNull() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotation(null, "Override");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null while looking for annotation 'Override'");
    }

    @Test
    public void testContainsAnnotationListWithNullAst() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.containsAnnotation(null, Set.of("Override"));
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null. Pass a parsed DetailAST node.");
    }

    @Test
    public void testContainsAnnotationListWithNullList() {
        final DetailAST ast = new DetailAstImpl();
        final Set<String> annotations = null;
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.containsAnnotation(ast, annotations);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("annotations cannot be null for node " + ast);
    }

    @Test
    public void testContainsAnnotationListWithEmptyList() {
        final DetailAST ast = new DetailAstImpl();
        final Set<String> annotations = Set.of();
        final boolean result = AnnotationUtil.containsAnnotation(ast, annotations);
        assertWithMessage("An empty set should lead to a false result")
            .that(result)
            .isFalse();
    }

    @Test
    public void testContainsAnnotationListWithNoAnnotationNode() {
        final DetailAstImpl ast = new DetailAstImpl();
        final DetailAstImpl modifiersAst = new DetailAstImpl();
        modifiersAst.setType(TokenTypes.MODIFIERS);
        ast.addChild(modifiersAst);
        final Set<String> annotations = Set.of("Override");
        final boolean result = AnnotationUtil.containsAnnotation(ast, annotations);
        assertWithMessage("An empty ast should lead to a false result")
            .that(result)
            .isFalse();
    }

    @Test
    public void testContainsAnnotationListWithNoMatchingAnnotation() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
            getPath("InputAnnotationUtilNoMatchingAnnotation.java"), expected);
    }

    @Test
    public void testContainsAnnotation() {
        final DetailAstImpl astForTest = new DetailAstImpl();
        astForTest.setType(TokenTypes.PACKAGE_DEF);
        final DetailAstImpl child = new DetailAstImpl();
        final DetailAstImpl annotations = new DetailAstImpl();
        final DetailAstImpl annotation = new DetailAstImpl();
        final DetailAstImpl annotationNameHolder = new DetailAstImpl();
        final DetailAstImpl annotationName = new DetailAstImpl();
        annotations.setType(TokenTypes.ANNOTATIONS);
        annotation.setType(TokenTypes.ANNOTATION);
        annotationNameHolder.setType(TokenTypes.AT);
        annotationName.setText("Annotation");

        annotationNameHolder.setNextSibling(annotationName);
        annotation.setFirstChild(annotationNameHolder);
        annotations.setFirstChild(annotation);
        child.setNextSibling(annotations);
        astForTest.setFirstChild(child);

        assertWithMessage("Annotation should contain %s", astForTest)
                .that(AnnotationUtil.containsAnnotation(astForTest, "Annotation"))
                .isTrue();
    }

    @Test
    public void testContainsAnnotationOnRecordComponent() {
        final DetailAstImpl astForTest = new DetailAstImpl();
        astForTest.setType(TokenTypes.RECORD_COMPONENT_DEF);
        final DetailAstImpl annotations = new DetailAstImpl();
        final DetailAstImpl annotation = new DetailAstImpl();
        final DetailAstImpl annotationNameHolder = new DetailAstImpl();
        final DetailAstImpl annotationName = new DetailAstImpl();
        annotations.setType(TokenTypes.ANNOTATIONS);
        annotation.setType(TokenTypes.ANNOTATION);
        annotationNameHolder.setType(TokenTypes.AT);
        annotationName.setText("Annotation");

        annotationNameHolder.setNextSibling(annotationName);
        annotation.setFirstChild(annotationNameHolder);
        annotations.setFirstChild(annotation);
        astForTest.setFirstChild(annotations);

        assertWithMessage("Annotation on record component should be found")
                .that(AnnotationUtil.containsAnnotation(astForTest, "Annotation"))
                .isTrue();
    }

    @Test
    public void testContainsAnnotationOnRecordComponentFalse() {
        final DetailAstImpl astForTest = new DetailAstImpl();
        astForTest.setType(TokenTypes.RECORD_COMPONENT_DEF);
        final DetailAstImpl annotations = new DetailAstImpl();
        final DetailAstImpl annotation = new DetailAstImpl();
        final DetailAstImpl annotationNameHolder = new DetailAstImpl();
        final DetailAstImpl annotationName = new DetailAstImpl();
        annotations.setType(TokenTypes.ANNOTATIONS);
        annotation.setType(TokenTypes.ANNOTATION);
        annotationNameHolder.setType(TokenTypes.AT);
        annotationName.setText("Annotation");

        annotationNameHolder.setNextSibling(annotationName);
        annotation.setFirstChild(annotationNameHolder);
        annotations.setFirstChild(annotation);
        astForTest.setFirstChild(annotations);

        assertWithMessage("Record component should not contain the queried annotation")
                .that(AnnotationUtil.containsAnnotation(astForTest, "AnnotationBad"))
                .isFalse();
    }

    @Test
    public void testContainsAnnotationWithStringFalse() {
        final DetailAstImpl astForTest = new DetailAstImpl();
        astForTest.setType(TokenTypes.PACKAGE_DEF);
        final DetailAstImpl child = new DetailAstImpl();
        final DetailAstImpl annotations = new DetailAstImpl();
        final DetailAstImpl annotation = new DetailAstImpl();
        final DetailAstImpl annotationNameHolder = new DetailAstImpl();
        final DetailAstImpl annotationName = new DetailAstImpl();
        annotations.setType(TokenTypes.ANNOTATIONS);
        annotation.setType(TokenTypes.ANNOTATION);
        annotationNameHolder.setType(TokenTypes.AT);
        annotationName.setText("Annotation");

        annotationNameHolder.setNextSibling(annotationName);
        annotation.setFirstChild(annotationNameHolder);
        annotations.setFirstChild(annotation);
        child.setNextSibling(annotations);
        astForTest.setFirstChild(child);

        assertWithMessage("Annotation should not contain %s", astForTest)
                .that(AnnotationUtil.containsAnnotation(astForTest, "AnnotationBad"))
                .isFalse();
    }

    @Test
    public void testContainsAnnotationWithComment() {
        final DetailAstImpl astForTest = new DetailAstImpl();
        astForTest.setType(TokenTypes.PACKAGE_DEF);
        final DetailAstImpl child = new DetailAstImpl();
        final DetailAstImpl annotations = new DetailAstImpl();
        final DetailAstImpl annotation = new DetailAstImpl();
        final DetailAstImpl annotationNameHolder = new DetailAstImpl();
        final DetailAstImpl annotationName = new DetailAstImpl();
        final DetailAstImpl comment = new DetailAstImpl();
        annotations.setType(TokenTypes.ANNOTATIONS);
        annotation.setType(TokenTypes.ANNOTATION);
        annotationNameHolder.setType(TokenTypes.AT);
        comment.setType(TokenTypes.BLOCK_COMMENT_BEGIN);
        annotationName.setText("Annotation");

        annotationNameHolder.setNextSibling(annotationName);
        annotation.setFirstChild(comment);
        comment.setNextSibling(annotationNameHolder);
        annotations.setFirstChild(annotation);
        child.setNextSibling(annotations);
        astForTest.setFirstChild(child);

        assertWithMessage("Annotation should contain %s", astForTest)
                .that(AnnotationUtil.containsAnnotation(astForTest, "Annotation"))
                .isTrue();
    }

    @Test
    public void testCompactNoUnchecked() throws Exception {

        final String[] expected = {
            "16:20: " + getCheckMessage(SuppressWarningsCheck.class,
                    MSG_KEY_SUPPRESSED_WARNING_NOT_ALLOWED, "unchecked"),
            "22:28: " + getCheckMessage(SuppressWarningsCheck.class,
                    MSG_KEY_SUPPRESSED_WARNING_NOT_ALLOWED, "unchecked"),
            "41:36: " + getCheckMessage(SuppressWarningsCheck.class,
                    MSG_KEY_SUPPRESSED_WARNING_NOT_ALLOWED, "unchecked"),
            "69:28: " + getCheckMessage(SuppressWarningsCheck.class,
                    MSG_KEY_SUPPRESSED_WARNING_NOT_ALLOWED, "unchecked"),
            "72:49: " + getCheckMessage(SuppressWarningsCheck.class,
                    MSG_KEY_SUPPRESSED_WARNING_NOT_ALLOWED, "unchecked"),
        };

        verifyWithInlineConfigParser(
                getPath("InputAnnotationUtil1.java"), expected);
    }

    @Test
    public void testValuePairAnnotation() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getPath("InputAnnotationUtil2.java"), expected);
    }

}
