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

package com.puppycrawl.tools.checkstyle.filters;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.coding.MagicNumberCheck.MSG_KEY;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.MissingJavadocTypeCheck.MSG_JAVADOC_MISSING;
import static com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck.MSG_INVALID_PATTERN;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.TreeWalkerAuditEvent;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.coding.MagicNumberCheck;
import com.puppycrawl.tools.checkstyle.checks.javadoc.MissingJavadocTypeCheck;
import com.puppycrawl.tools.checkstyle.checks.modifier.RedundantModifierCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.TypeNameCheck;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class SuppressionXpathSingleFilterTest
        extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/suppressionxpathsinglefilter";
    }

    @Test
    public void testMatching() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterMatchingTokenType"),
        };

        final String[] suppressed = {
            "20:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterMatchingTokenType"),
        };

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterMatchingTokenType.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingTokenType() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNonMatchingTokenType"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingTokenType.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingTokenTypeByXpath() throws Exception {
        final String[] expected = {
            "18:5: " + getCheckMessage(RedundantModifierCheck.class, "redundantModifier", "public"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingTokenType2.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingLineNumber() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNonMatchingLineNumber"),
            "22:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "TestClass"),
        };

        final String[] suppressed = {
            "22:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "TestClass"),
        };

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingLineNumber.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingColumnNumber() throws Exception {
        final String[] expected = {
            "23:11: " + getCheckMessage(TypeNameCheck.class, MSG_INVALID_PATTERN,
                                        "testClass", "^[A-Z][a-zA-Z0-9]*$"),
            "26:11: " + getCheckMessage(TypeNameCheck.class, MSG_INVALID_PATTERN,
                                        "anotherTestClass", "^[A-Z][a-zA-Z0-9]*$"),
        };
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingColumnNumber.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingColumnNumberByXpath() throws Exception {
        final String[] expected = {
            "22:13: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "11"),
            "22:18: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "12"),
        };

        final String[] suppressed = {
            "22:18: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "12"),
        };

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingColumnNumber2.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testComplexQuery() throws Exception {
        final String[] expected = {
            "27:21: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "3.14"),
            "28:16: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "123"),
            "32:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "123"),
        };
        final String[] suppressed = {
            "27:21: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "3.14"),
        };
        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterComplexQuery.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    /**
     * Verifies that an invalid XPath query causes an {@link IllegalArgumentException}.
     * The filter setup helper is called directly because an invalid XPath query fails during
     * filter initialization before any input file can be processed by a {@code verify*} method.
     */
    @Test
    public void testIncorrectQuery() {
        final String xpath = "1@#";
        final IllegalArgumentException exc = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> {
                    createSuppressionXpathSingleFilter(
                            "InputSuppressionXpathSingleFilterComplexQuery", "Test",
                            null, null, xpath);
                });
        assertWithMessage("Message should be: Unexpected xpath query")
                .that(exc.getMessage())
                .contains("Incorrect xpath query");
    }

    @Test
    public void testNoQuery() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNoQuery"),
        };

        final String[] suppressed = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNoQuery"),
        };

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNoQuery.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNullFileName() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNullFileName"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNullFileName.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingFileRegexp() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNonMatchingFileRegexp"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingFileRegexp.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    /**
     * Verifies that calling {@code setFiles} with an invalid pattern throws a
     * {@link PatternSyntaxException} directly.
     * Configuration through the {@code verify*} methods wraps the exception in a
     * {@code CheckstyleException} during module setup.
     */
    @Test
    public void testInvalidFileRegexp() {
        final SuppressionXpathSingleFilter filter = new SuppressionXpathSingleFilter();
        final PatternSyntaxException exc = getExpectedThrowable(
                PatternSyntaxException.class,
                () -> {
                    filter.setFiles("e[l");
                });
        assertWithMessage("Message should be: Unclosed character class")
                .that(exc.getMessage())
                .contains("Unclosed character class");
    }

    /**
     * Verifies that calling {@code setChecks} with an invalid pattern throws a
     * {@link PatternSyntaxException} directly.
     * Configuration through the {@code verify*} methods wraps the exception in a
     * {@code CheckstyleException} during module setup.
     */
    @Test
    public void testInvalidCheckRegexp() {
        final SuppressionXpathSingleFilter filter = new SuppressionXpathSingleFilter();
        final PatternSyntaxException exc = getExpectedThrowable(
                PatternSyntaxException.class,
                () -> {
                    filter.setChecks("e[l");
                });
        assertWithMessage("Message should be: Unclosed character class")
                .that(exc.getMessage())
                .contains("Unclosed character class");
    }

    @Test
    public void testNullViolation() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNullViolation.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingModuleId() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNonMatchingModuleId"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingModuleId.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testMatchingModuleId() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterMatchingModuleId"),
        };

        final String[] suppressed = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterMatchingModuleId"),
        };

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterMatchingModuleId.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingChecks() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNonMatchingCheck"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingCheck.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingFileNameModuleIdAndCheck() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNonMatchingFileNameModuleIdAndCheck"),
        };
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingFileNameModuleIdAndCheck.java"),
            expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNullModuleIdAndNonMatchingChecks() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNullModuleIdAndNonMatchingCheck"),
        };
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNullModuleIdAndNonMatchingCheck.java"),
            expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testDecideByMessage() throws Exception {
        final String[] expected = {
            "29:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideByMessage"),
            "32:21: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "3.14"),
            "33:16: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "123"),
            "37:28: " + getCheckMessage(MagicNumberCheck.class, MSG_KEY, "123"),
        };

        final String[] suppressed = {
            "29:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideByMessage"),
        };

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterDecideByMessage.java"),
            expected, removeSuppressed(expected, suppressed));
    }

    /**
     * Verifies that {@code accept} throws an {@link IllegalStateException} when evaluating an
     * XPath query against a {@link TreeWalkerAuditEvent} whose root AST is null.
     * The event is constructed manually with a {@code CLASS_DEF} violation and a null root AST,
     * a synthetic combination that cannot be produced by running a {@code verify*} method on an
     * input file.
     *
     * @throws Exception if reading the input file fails
     */
    @Test
    public void testThrowException() throws Exception {
        final String xpath = "//CLASS_DEF[@text='InputSuppressionXpathSingleFilterComplexQuery']";
        final SuppressionXpathSingleFilter filter =
                createSuppressionXpathSingleFilter("InputSuppressionXpathSingleFilterComplexQuery",
                        "Test", null, null, xpath);
        final Violation violation =
                new Violation(3, 0, TokenTypes.CLASS_DEF, "",
                        "", null, null, "id19",
                        getClass(), null);
        final FileContents fileContents = new FileContents(new FileText(
            new File(getPath("InputSuppressionXpathSingleFilterComplexQuery.java")),
            StandardCharsets.UTF_8.name()));
        final TreeWalkerAuditEvent ev = new TreeWalkerAuditEvent(fileContents,
                "InputSuppressionXpathSingleFilterComplexQuery.java", violation, null);
        final IllegalStateException exc = getExpectedThrowable(
                IllegalStateException.class,
                () -> {
                    filter.accept(ev);
                });
        assertWithMessage("Exception message does not match expected one")
                .that(exc.getMessage())
                .contains("Cannot initialize context and evaluate query");
    }

    @Test
    public void testAllNullConfiguration() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterAllNullConfiguration"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressionXpathSingleFilterAllNullConfiguration.java"),
                expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testDecideByIdAndExpression() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideByIdAndExpression"),
        };

        final String[] suppressed = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideByIdAndExpression"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressionXpathSingleFilterDecideByIdAndExpression.java"),
                expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testDefaultFileProperty() throws Exception {
        final String[] expected = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDefaultFileProperty"),
        };

        final String[] suppressed = {
            "21:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDefaultFileProperty"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressionXpathSingleFilterDefaultFileProperty.java"),
                expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testDecideByCheck() throws Exception {
        final String[] expected = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideByCheck"),
        };

        final String[] suppressed = {
            "19:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideByCheck"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressionXpathSingleFilterDecideByCheck.java"),
                expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testDecideById() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideById"),
        };

        final String[] suppressed = {
            "20:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterDecideById"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressionXpathSingleFilterDecideById.java"),
                expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testNonMatchingCheckRegexp() throws Exception {
        final String[] expected = {
            "20:1: " + getCheckMessage(MissingJavadocTypeCheck.class,
                    MSG_JAVADOC_MISSING,
                    "InputSuppressionXpathSingleFilterNonMatchingCheckRegexp"),
        };

        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
            getPath("InputSuppressionXpathSingleFilterNonMatchingCheckRegexp.java"), expected,
            removeSuppressed(expected, suppressed));
    }

    /**
     * This test is required to cover pitest mutation
     * for reset of 'file' field in SuppressionXpathSingleFilter.
     * This not possible to reproduce by natural execution of Checkstyle
     * as config is never changed in runtime.
     * Projects that use us by api can reproduce this case.
     * We need to allow users to reset module property to default state.
     *
     * @throws Exception when there is problem to load Input file
     */
    @Test
    public void testUpdateFilterFileSettingInRunTime() throws Exception {
        final File file = new File(getPath("InputSuppressionXpathSingleFilterComplexQuery.java"));

        final SuppressionXpathSingleFilter filter = new SuppressionXpathSingleFilter();
        filter.setChecks("MagicNumber");
        filter.finishLocalSetup();

        final Violation violation = new Violation(27, 21, TokenTypes.NUM_DOUBLE, "",
                        "", null, null, null,
                        MagicNumberCheck.class, null);

        final FileContents fileContents =
                new FileContents(new FileText(file, StandardCharsets.UTF_8.name()));

        final TreeWalkerAuditEvent ev = new TreeWalkerAuditEvent(fileContents, file.getName(),
                violation, JavaParser.parseFile(file, JavaParser.Options.WITHOUT_COMMENTS));

        assertWithMessage("match ia expected as 'files' is defaulted")
                .that(filter.accept(ev))
                .isFalse();

        // set non-default value for files
        filter.setFiles(Pattern.quote(file.getPath() + ".never.match"));
        filter.finishLocalSetup();

        assertWithMessage("no match is expected due to weird value in 'files'")
                .that(filter.accept(ev))
                .isTrue();

        // reset files to default value of filter
        filter.setFiles(null);
        filter.finishLocalSetup();

        assertWithMessage("match is expected as 'files' is defaulted")
                .that(filter.accept(ev))
                .isFalse();
    }

    /**
     * This test is required to cover pitest mutation
     * for reset of 'checks' field in SuppressionXpathSingleFilter.
     * This not possible to reproduce by natural execution of Checkstyle
     * as config is never changed in runtime.
     * Projects that use us by api can reproduce this case.
     * We need to allow users to reset module property to default state.
     *
     * @throws Exception when there is problem to load Input file
     */
    @Test
    public void testUpdateFilterChecksSettingInRunTime() throws Exception {
        final File file = new File(getPath("InputSuppressionXpathSingleFilterComplexQuery.java"));

        final SuppressionXpathSingleFilter filter = new SuppressionXpathSingleFilter();
        filter.setChecks("MagicNumber");
        filter.finishLocalSetup();

        final Violation violation = new Violation(27, 21, TokenTypes.NUM_DOUBLE, "",
                "", null, null, null,
                MagicNumberCheck.class, null);

        final FileContents fileContents =
                new FileContents(new FileText(file, StandardCharsets.UTF_8.name()));

        final TreeWalkerAuditEvent ev = new TreeWalkerAuditEvent(fileContents, file.getName(),
                violation, JavaParser.parseFile(file, JavaParser.Options.WITHOUT_COMMENTS));

        assertWithMessage("match is expected as 'checks' is set")
                .that(filter.accept(ev))
                .isFalse();

        // reset checks to default value of filter
        filter.setChecks(null);
        filter.finishLocalSetup();

        assertWithMessage("no match is expected as whole filter is defaulted (empty)")
                .that(filter.accept(ev))
                .isTrue();
    }

    /**
     * This test is required to cover pitest mutation
     * for reset of 'message' field in SuppressionXpathSingleFilter.
     * This not possible to reproduce by natural execution of Checkstyle
     * as config is never changed in runtime.
     * Projects that use us by api can reproduce this case.
     * We need to allow users to reset module property to default state.
     *
     * @throws Exception when there is problem to load Input file
     */

    @Test
    public void testSetMessageHandlesNullCorrectly() throws Exception {
        final File file = new File(getPath("InputSuppressionXpathSingleFilterComplexQuery.java"));

        final SuppressionXpathSingleFilter filter = new SuppressionXpathSingleFilter();
        filter.setMessage("MagicNumber");
        filter.finishLocalSetup();

        final Violation violation = new Violation(27, 21, TokenTypes.NUM_DOUBLE, "",
                "", null, null, null,
                MagicNumberCheck.class, "MagicNumber");

        final FileContents fileContents =
                new FileContents(new FileText(file, StandardCharsets.UTF_8.name()));

        final TreeWalkerAuditEvent ev = new TreeWalkerAuditEvent(fileContents, file.getName(),
                violation, JavaParser.parseFile(file, JavaParser.Options.WITHOUT_COMMENTS));

        assertWithMessage("match is expected as 'message' is set")
                .that(filter.accept(ev))
                .isFalse();

        filter.setMessage(null);
        filter.finishLocalSetup();

        assertWithMessage("no match is expected as whole filter is defaulted (empty)")
                .that(filter.accept(ev))
                .isTrue();
    }

    private static SuppressionXpathSingleFilter createSuppressionXpathSingleFilter(
            String files, String checks, String message, String moduleId, String query) {
        final SuppressionXpathSingleFilter filter = new SuppressionXpathSingleFilter();
        filter.setFiles(files);
        filter.setChecks(checks);
        filter.setMessage(message);
        filter.setId(moduleId);
        filter.setQuery(query);
        filter.finishLocalSetup();
        return filter;
    }

}
