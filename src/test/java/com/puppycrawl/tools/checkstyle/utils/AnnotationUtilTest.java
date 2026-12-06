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

    /**
     * Verifies the contains annotation null case of {@code AnnotationUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testContainsAnnotationNull() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.containsAnnotation(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null");
    }

    /**
     * Verifies the contains annotation null2 case of {@code AnnotationUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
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

    /**
     * Verifies the contains annotation false case of {@code AnnotationUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testContainsAnnotationFalse() {
        final DetailAstImpl ast = new DetailAstImpl();
        ast.setType(1);
        assertWithMessage("AnnotationUtil should not contain %s", ast)
                .that(AnnotationUtil.containsAnnotation(ast))
                .isFalse();
    }

    /**
     * Verifies the contains annotation false2 case of {@code AnnotationUtil}. A verify method is
     * not used, as the utility method is called directly and no check runs over a file.
     */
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

    /**
     * Verifies the contains annotation true case of {@code AnnotationUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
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

    /**
     * Verifies the annotation holder null case of {@code AnnotationUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testAnnotationHolderNull() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotationHolder(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null");
    }

    /**
     * Verifies the annotation null case of {@code AnnotationUtil}. A verify method is not used, as
     * the utility method is called directly and no check runs over a file.
     */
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

    /**
     * Verifies the annotation null2 case of {@code AnnotationUtil}. A verify method is not used, as
     * the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testAnnotationNull2() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotation(new DetailAstImpl(), null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the annotation is null");
    }

    /**
     * Verifies the annotation empty case of {@code AnnotationUtil}. A verify method is not used, as
     * the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testAnnotationEmpty() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotation(new DetailAstImpl(), "");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the annotation is empty or spaces");
    }

    /**
     * Verifies the contains annotation with null case of {@code AnnotationUtil}. A verify method is
     * not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testContainsAnnotationWithNull() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.getAnnotation(null, "");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null");
    }

    /**
     * Verifies the contains annotation list with null ast case of {@code AnnotationUtil}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testContainsAnnotationListWithNullAst() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    AnnotationUtil.containsAnnotation(null, Set.of("Override"));
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("the ast is null");
    }

    /**
     * Verifies the contains annotation list with null list case of {@code AnnotationUtil}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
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
            .isEqualTo("annotations cannot be null");
    }

    /**
     * Verifies the contains annotation list with empty list case of {@code AnnotationUtil}. A
     * verify method is not used, as the utility method is called directly and no check runs over a
     * file.
     */
    @Test
    public void testContainsAnnotationListWithEmptyList() {
        final DetailAST ast = new DetailAstImpl();
        final Set<String> annotations = Set.of();
        final boolean result = AnnotationUtil.containsAnnotation(ast, annotations);
        assertWithMessage("An empty set should lead to a false result")
            .that(result)
            .isFalse();
    }

    /**
     * Verifies the contains annotation list with no annotation node case of {@code AnnotationUtil}.
     * A verify method is not used, as the utility method is called directly and no check runs over
     * a file.
     */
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

    /**
     * Verifies the contains annotation case of {@code AnnotationUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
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

    /**
     * Verifies the contains annotation with string false case of {@code AnnotationUtil}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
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

    /**
     * Verifies the contains annotation with comment case of {@code AnnotationUtil}. A verify method
     * is not used, as the utility method is called directly and no check runs over a file.
     */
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
