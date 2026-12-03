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

package com.puppycrawl.tools.checkstyle.checks.metrics;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.metrics.ClassFanOutComplexityCheck.MSG_KEY;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.io.File;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class ClassFanOutComplexityCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/metrics/classfanoutcomplexity";
    }

    @Test
    public void test() throws Exception {

        final String[] expected = {
            "28:1: " + getCheckMessage(MSG_KEY, 3, 0),
            "61:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexity.java"), expected);
    }

    @Test
    public void testExcludedPackagesDirectPackages() throws Exception {
        final String[] expected = {
            "30:1: " + getCheckMessage(MSG_KEY, 2, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityExcludedPackagesDirectPackages.java"), expected);
    }

    @Test
    public void testExcludedPackagesCommonPackages() throws Exception {
        final String[] expected = {
            "29:1: " + getCheckMessage(MSG_KEY, 2, 0),
            "34:5: " + getCheckMessage(MSG_KEY, 2, 0),
            "41:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityExcludedPackagesCommonPackage.java"), expected);
    }

    /**
     * Verifies that an excluded package ending with a dot fails the configuration. A verify method
     * is not used, as the checker cannot be created for any file.
     */
    @Test
    public void testExcludedPackagesCommonPackagesWithEndingDot() {
        final DefaultConfiguration checkConfig =
            createModuleConfig(ClassFanOutComplexityCheck.class);

        checkConfig.addProperty("max", "0");
        checkConfig.addProperty("excludedPackages",
            "com.puppycrawl.tools.checkstyle.checks.metrics.inputs.a.");

        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class,
                        () -> createChecker(checkConfig));
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("cannot initialize module com.puppycrawl.tools.checkstyle.TreeWalker");
        assertWithMessage("Invalid exception message")
            .that(exc.getCause().getMessage())
            .isEqualTo("cannot initialize module com.puppycrawl.tools.checkstyle.checks."
                + "metrics.ClassFanOutComplexityCheck");
        assertWithMessage("Invalid exception message,")
            .that(exc.getCause().getCause().getCause().getCause().getMessage())
            .isEqualTo("the following values are not valid identifiers: ["
                        + "com.puppycrawl.tools.checkstyle.checks.metrics.inputs.a.]");
    }

    @Test
    public void testExcludedPackagesAllIgnored() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityExcludedPackagesAllIgnored.java"), expected);
    }

    @Test
    public void test15() throws Exception {

        final String[] expected = {
            "30:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexity15Extensions.java"), expected);
    }

    @Test
    public void testDefaultConfiguration() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexity2.java"), expected);
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final ClassFanOutComplexityCheck classFanOutComplexityCheckObj =
            new ClassFanOutComplexityCheck();
        final int[] actual = classFanOutComplexityCheckObj.getAcceptableTokens();
        final int[] expected = {
            TokenTypes.PACKAGE_DEF,
            TokenTypes.IMPORT,
            TokenTypes.CLASS_DEF,
            TokenTypes.EXTENDS_CLAUSE,
            TokenTypes.IMPLEMENTS_CLAUSE,
            TokenTypes.ANNOTATION,
            TokenTypes.INTERFACE_DEF,
            TokenTypes.ENUM_DEF,
            TokenTypes.TYPE,
            TokenTypes.LITERAL_NEW,
            TokenTypes.LITERAL_THROWS,
            TokenTypes.ANNOTATION_DEF,
            TokenTypes.RECORD_DEF,
            TokenTypes.COMPACT_COMPILATION_UNIT,
        };
        assertWithMessage("Acceptable tokens should not be null")
            .that(actual)
            .isNotNull();
        assertWithMessage("Invalid acceptable tokens")
            .that(actual)
            .isEqualTo(expected);
    }

    @Test
    public void testRegularExpression() throws Exception {

        final String[] expected = {
            "45:1: " + getCheckMessage(MSG_KEY, 2, 0),
            "78:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexity3.java"), expected);
    }

    @Test
    public void testEmptyRegularExpression() throws Exception {

        final String[] expected = {
            "45:1: " + getCheckMessage(MSG_KEY, 3, 0),
            "78:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexity4.java"), expected);
    }

    @Test
    public void testWithMultiDimensionalArray() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityMultiDimensionalArray.java"), expected);
    }

    @Test
    public void testPackageName() throws Exception {

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityPackageName.java"), expected);
    }

    @Test
    public void testExtends() throws Exception {
        final String[] expected = {
            "24:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityExtends.java"), expected);
    }

    @Test
    public void testImplements() throws Exception {
        final String[] expected = {
            "24:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityImplements.java"), expected);
    }

    @Test
    public void testAnnotation() throws Exception {
        final String[] expected = {
            "30:1: " + getCheckMessage(MSG_KEY, 2, 0),
            "47:5: " + getCheckMessage(MSG_KEY, 2, 0),
            "57:5: " + getCheckMessage(MSG_KEY, 3, 0),
            "68:5: " + getCheckMessage(MSG_KEY, 2, 0),
            "84:1: " + getCheckMessage(MSG_KEY, 1, 0),
            "105:1: " + getCheckMessage(MSG_KEY, 1, 0),
            "109:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityAnnotations.java"), expected);
    }

    @Test
    public void testImplementsAndNestedCount() throws Exception {
        final String[] expected = {
            "27:1: " + getCheckMessage(MSG_KEY, 3, 0),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityImplementsAndNestedCount.java"), expected);
    }

    @Test
    public void testClassFanOutComplexityRecords() throws Exception {
        final String[] expected = {
            "33:1: " + getCheckMessage(MSG_KEY, 4, 2),
            "55:1: " + getCheckMessage(MSG_KEY, 4, 2),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityRecords.java"), expected);
    }

    @Test
    public void testClassFanOutComplexityIgnoreVar() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityVar.java"), expected);
    }

    @Test
    public void testClassFanOutComplexityRemoveIncorrectAnnotationToken() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                  "InputClassFanOutComplexityRemoveIncorrectAnnotationToken.java"), expected);
    }

    @Test
    public void testClassFanOutComplexityRemoveIncorrectAnnotationTokenTesting() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                  "InputClassFanOutComplexityRemoveIncorrectAnnotationTokenTesting.java"),
                expected);
    }

    @Test
    public void testClassFanOutComplexityRemoveIncorrectAnnotationTokenValues() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                  "InputClassFanOutComplexityRemoveIncorrectAnnotationTokenValues.java"),
                expected);
    }

    @Test
    public void testClassFanOutComplexityRemoveIncorrectAnnotationTokenReturnValue()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                  "InputClassFanOutComplexityRemoveIncorrectAnnotationTokenReturnValue.java"),
                expected);
    }

    @Test
    public void testClassFanOutComplexityRemoveIncorrectAnnotationTokenTypes() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                  "InputClassFanOutComplexityRemoveIncorrectAnnotationTokenTypes.java"),
                expected);
    }

    @Test
    public void testClassFanOutComplexityRemoveIncorrectTypeParameter() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityRemoveIncorrectTypeParameter.java"), expected);
    }

    @Test
    public void testClassFanOutComplexityMultiCatchBitwiseOr() throws Exception {
        final String[] expected = {
            "28:1: " + getCheckMessage(MSG_KEY, 5, 4),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityMultiCatchBitwiseOr.java"), expected);
    }

    @Test
    public void testThrows() throws Exception {
        final String[] expected = {
            "25:1: " + getCheckMessage(MSG_KEY, 2, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityThrows.java"), expected);
    }

    @Test
    public void testSealedClasses() throws Exception {
        final String[] expected = {
            "25:1: " + getCheckMessage(MSG_KEY, 2, 0),
            "32:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexitySealedClasses.java"),
                expected);
    }

    @Test
    public void testCompactClasses() throws Exception {
        final String[] expected = {
            "13:1: " + getCheckMessage(MSG_KEY, 3, 0),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputClassFanOutComplexityCompact.java"),
                expected);
    }

    @Test
    public void testCompactClassesDefaultConfig() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputClassFanOutComplexityCompactDefaultConfig.java"),
                expected);
    }

    @Test
    public void testCompactClassesExcludeClassesRegexps() throws Exception {
        final String[] expected = {
            "24:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputClassFanOutComplexityCompactExcludeRegexp.java"),
                expected);
    }

    @Test
    public void testCompactClassesExcludedPackages() throws Exception {
        final String[] expected = {
            "24:1: " + getCheckMessage(MSG_KEY, 1, 0),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputClassFanOutComplexityCompactExcluded.java"),
                expected);
    }

    /**
     * We cannot reproduce situation when visitToken is called and leaveToken is not.
     * So, we have to use reflection to be sure that even in such situation
     * state of the field will be cleared.
     *
     * @throws Exception when code tested throws exception
     */
    @SuppressWarnings("unchecked")
    @Test
    public void testClearStateImportedClassPackages() throws Exception {
        final ClassFanOutComplexityCheck check = new ClassFanOutComplexityCheck();
        final DetailAST root = JavaParser.parseFile(
                new File(getPath("InputClassFanOutComplexity.java")),
                JavaParser.Options.WITHOUT_COMMENTS);
        final Optional<DetailAST> importAst = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.IMPORT);

        assertWithMessage("Ast should contain IMPORT")
                .that(importAst.isPresent())
                .isTrue();
        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check,
                    importAst.orElseThrow(), "importedClassPackages",
                    importedClssPackage -> ((Map<String, String>) importedClssPackage).isEmpty()))
                .isTrue();
    }

    /**
     * We cannot reproduce situation when visitToken is called and leaveToken is not.
     * So, we have to use reflection to be sure that even in such situation
     * state of the field will be cleared.
     *
     * @throws Exception when code tested throws exception
     */
    @Test
    public void testClearStateClassContexts() throws Exception {
        final ClassFanOutComplexityCheck check = new ClassFanOutComplexityCheck();
        final DetailAST root = JavaParser.parseFile(
                new File(getPath("InputClassFanOutComplexity.java")),
                JavaParser.Options.WITHOUT_COMMENTS);
        final Optional<DetailAST> classDef = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.CLASS_DEF);

        assertWithMessage("Ast should contain CLASS_DEF")
                .that(classDef.isPresent())
                .isTrue();
        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check, classDef.orElseThrow(),
                        "classesContexts",
                        classContexts -> ((Collection<?>) classContexts).size() == 1))
                .isTrue();
    }

    /**
     * We cannot reproduce situation when visitToken is called and leaveToken is not.
     * So, we have to use reflection to be sure that even in such situation
     * state of the field will be cleared.
     *
     * @throws Exception when code tested throws exception
     */
    @Test
    public void testClearStatePackageName() throws Exception {
        final ClassFanOutComplexityCheck check = new ClassFanOutComplexityCheck();
        final DetailAST root = JavaParser.parseFile(
                new File(getPath("InputClassFanOutComplexity.java")),
                JavaParser.Options.WITHOUT_COMMENTS);
        final Optional<DetailAST> packageDef = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.PACKAGE_DEF);

        assertWithMessage("Ast should contain PACKAGE_DEF")
                .that(packageDef.isPresent())
                .isTrue();
        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check,
                        packageDef.orElseThrow(), "packageName",
                        packageName -> ((CharSequence) packageName).isEmpty()))
                .isTrue();
    }

    /**
     * Test [ClassName]::new expression. Such expression will be processed as a
     * normal declaration of a new instance. We need to make sure this does not
     *
     * @throws Exception when code tested throws exception
     */
    @Test
    public void testLambdaNew() throws Exception {
        final String[] expected = {
            "30:1: " + getCheckMessage(MSG_KEY, 2, 0),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassFanOutComplexityLambdaNew.java"), expected);
    }

}
