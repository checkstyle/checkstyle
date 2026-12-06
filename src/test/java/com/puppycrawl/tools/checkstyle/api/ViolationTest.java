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

package com.puppycrawl.tools.checkstyle.api;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.utils.CommonUtil.EMPTY_OBJECT_ARRAY;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.DefaultLocale;

import com.puppycrawl.tools.checkstyle.checks.annotation.AnnotationLocationCheck;
import com.puppycrawl.tools.checkstyle.checks.annotation.AnnotationOnSameLineCheck;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.EqualsVerifierReport;

public class ViolationTest {

    /**
     * Verifies that the violation keeps its own copy of the arguments. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     */
    @DefaultLocale("en")
    @Test
    public void testArgumentsAreCopied() {
        final Object[] arguments = {"original"};
        final Violation violation = new Violation(1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "illegal.catch",
                arguments, null, Violation.class, null);
        arguments[0] = "changed";

        assertWithMessage("The violation must retain its original arguments")
                .that(violation.getViolation())
                .isEqualTo("Catching 'original' is not allowed.");
    }

    @Test
    public void testEqualsAndHashCode() {
        final EqualsVerifierReport ev = EqualsVerifier.forClass(Violation.class)
                .usingGetClass().report();
        assertWithMessage("Error: %s", ev.getMessage())
                .that(ev.isSuccessful())
                .isTrue();
    }

    /**
     * Verifies the severity level of a violation. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testGetSeverityLevel() {
        final Violation violation = createSampleViolation();

        assertWithMessage("Invalid severity level")
            .that(violation.getSeverityLevel())
            .isEqualTo(SeverityLevel.ERROR);
    }

    /**
     * Verifies the module id of a violation. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testGetModuleId() {
        final Violation violation = createSampleViolation();

        assertWithMessage("Invalid module id")
            .that(violation.getModuleId())
            .isEqualTo("module");
    }

    /**
     * Verifies the source name of a violation. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testGetSourceName() {
        final Violation violation = createSampleViolation();

        assertWithMessage("Invalid source name")
            .that(violation.getSourceName())
            .isEqualTo("com.puppycrawl.tools.checkstyle.api.Violation");
    }

    /**
     * Verifies the message of a violation in English. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     */
    @DefaultLocale("en")
    @Test
    public void testMessageInEnglish() {
        final Violation violation = createSampleViolation();

        assertWithMessage("Invalid violation")
            .that(violation.getViolation())
            .isEqualTo("Empty statement.");
    }

    /**
     * Verifies the key of a violation. A verify method is not used, as the class is used directly
     * and no check runs over a file.
     */
    @DefaultLocale("fr")
    @Test
    public void testGetKey() {
        final Violation violation = createSampleViolation();

        assertWithMessage("Invalid violation key")
            .that(violation.getKey())
            .isEqualTo("empty.statement");
    }

    /**
     * Verifies the token type of a violation. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testTokenType() {
        final Violation violation1 = new Violation(1, 1, TokenTypes.CLASS_DEF,
                "messages.properties", "key", null, SeverityLevel.ERROR, null,
                getClass(), null);
        final Violation violation2 = new Violation(1, 1, TokenTypes.OBJBLOCK,
                "messages.properties", "key", EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, null,
                getClass(), null);

        assertWithMessage("Invalid token type")
            .that(violation1.getTokenType())
            .isEqualTo(TokenTypes.CLASS_DEF);
        assertWithMessage("Invalid token type")
            .that(violation2.getTokenType())
            .isEqualTo(TokenTypes.OBJBLOCK);
    }

    /**
     * Verifies the column character index of a violation. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetColumnCharIndex() {
        final Violation violation1 = new Violation(1, 1, 123,
                TokenTypes.CLASS_DEF, "messages.properties", "key", null, SeverityLevel.ERROR,
                null, getClass(), null);

        assertWithMessage("Invalid column char index")
            .that(violation1.getColumnCharIndex())
            .isEqualTo(123);
    }

    /**
     * Verifies the order for different module ids. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentModuleId() {
        final Violation violation1 = createSampleViolationWithId("module1");
        final Violation violation2 = createSampleViolationWithId("module2");
        final Violation violationNull = createSampleViolationWithId(null);

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violationNull) > 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violationNull.compareTo(violation1) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
    }

    /**
     * Verifies the order for violations of different checks. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentClass() {
        final Violation violation1 = createSampleViolationWithClass(AnnotationLocationCheck.class);
        final Violation violation2 =
                createSampleViolationWithClass(AnnotationOnSameLineCheck.class);
        final Violation violationNull = createSampleViolationWithClass(null);

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violationNull) > 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violationNull.compareTo(violation1) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
    }

    /**
     * Verifies the order for different lines. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentLines() {
        final Violation violation1 = createSampleViolationWithLine(1);
        final Violation violation1a = createSampleViolationWithLine(1);
        final Violation violation2 = createSampleViolationWithLine(2);

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) > 0)
                .isTrue();
        final int actual = violation1.compareTo(violation1a);
        assertWithMessage("Invalid comparing result")
            .that(actual)
            .isEqualTo(0);
    }

    /**
     * Verifies the order for different columns. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentColumns() {
        final Violation violation1 = createSampleViolationWithColumn(1);
        final Violation violation1a = createSampleViolationWithColumn(1);
        final Violation violation2 = createSampleViolationWithColumn(2);

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) > 0)
                .isTrue();
        final int actual = violation1.compareTo(violation1a);
        assertWithMessage("Invalid comparing result")
            .that(actual)
            .isEqualTo(0);
    }

    /**
     * Verifies the order for different token types. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentTokenType() {
        final Violation violation1 = new Violation(1, 1, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, null);
        final Violation violation2 = new Violation(1, 1, TokenTypes.OBJBLOCK,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, null);

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2))
                .isNotEqualTo(0);
        assertWithMessage("Invalid comparing result")
                .that(Integer.signum(violation1.compareTo(violation2)))
                .isEqualTo(-Integer.signum(violation2.compareTo(violation1)));
    }

    /**
     * Verifies the order for different column character indexes. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentColumnCharIndex() {
        final Violation violation1 = new Violation(1, 1, 1, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, null);
        final Violation violation2 = new Violation(1, 1, 2, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, null);

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) > 0)
                .isTrue();
    }

    /**
     * Verifies the order for different severity levels. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentSeverityLevel() {
        final Violation violation1 = new Violation(1, 1, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.INFO, "module", Violation.class, null);
        final Violation violation2 = new Violation(1, 1, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.WARNING, "module", Violation.class, null);

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) > 0)
                .isTrue();
    }

    /**
     * Verifies the order for different keys with the same custom message. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentKeySameCustomMessage() {
        final Violation violation1 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, "module", Violation.class, "custom text");
        final Violation violation2 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "other.key",
                EMPTY_OBJECT_ARRAY, "module", Violation.class, "custom text");

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) > 0)
                .isTrue();
    }

    /**
     * Verifies the order for different bundles with the same custom message. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentBundleSameCustomMessage() {
        final Violation violation1 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, "module", Violation.class, "custom text");
        final Violation violation2 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.naming.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, "module", Violation.class, "custom text");

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) > 0)
                .isTrue();
    }

    /**
     * Verifies the order when a custom message matches the bundle message. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     */
    @DefaultLocale("en")
    @Test
    public void testCompareToWithCustomMessageMatchingBundleMessage() {
        final Violation violation1 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, "module", Violation.class, null);
        final Violation violation2 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, "module", Violation.class, "Empty statement.");

        assertWithMessage("Rendered messages must match for this test to be valid")
                .that(violation1.getViolation())
                .isEqualTo(violation2.getViolation());
        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2))
                .isNotEqualTo(0);
        assertWithMessage("Invalid comparing result")
                .that(Integer.signum(violation1.compareTo(violation2)))
                .isEqualTo(-Integer.signum(violation2.compareTo(violation1)));
    }

    /**
     * Verifies the order for different arguments with the same message. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToWithDifferentArgsSameRenderedMessage() {
        final Violation violation1 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                new String[] {"first"}, "module", Violation.class, "custom text");
        final Violation violation2 = new Violation(1, 1,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                new String[] {"second"}, "module", Violation.class, "custom text");

        assertWithMessage("Rendered messages must match for this test to be valid")
                .that(violation1.getViolation())
                .isEqualTo(violation2.getViolation());
        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) > 0)
                .isTrue();
    }

    /**
     * Verifies that the message comes before the token type in the order. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToOrdersByTextBeforeTokenType() {
        // OBJBLOCK sorts before CLASS_DEF, so the token type alone would order these
        // the other way round
        final Violation violation1 = new Violation(1, 1, TokenTypes.OBJBLOCK,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, "zebra");
        final Violation violation2 = new Violation(1, 1, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, "apple");

        assertWithMessage("Invalid comparing result")
                .that(violation1.compareTo(violation2) > 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(violation2.compareTo(violation1) < 0)
                .isTrue();
    }

    /**
     * Verifies that the order is consistent with {@code equals}. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     */
    @Test
    public void testCompareToConsistentWithEquals() {
        final Violation violation1 = new Violation(1, 1, 1, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, "custom");
        final Violation violation2 = new Violation(1, 1, 1, TokenTypes.CLASS_DEF,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, SeverityLevel.ERROR, "module", Violation.class, "custom");

        assertWithMessage("Equal violations must compare to zero")
                .that(violation1.compareTo(violation2))
                .isEqualTo(0);
        assertWithMessage("Violations comparing to zero must be equal")
                .that(violation1)
                .isEqualTo(violation2);
    }

    private static Violation createSampleViolation() {
        return createSampleViolationWithId("module");
    }

    private static Violation createSampleViolationWithClass(Class<?> clss) {
        return new Violation(1, "com.puppycrawl.tools.checkstyle.checks.coding.messages",
                "empty.statement", EMPTY_OBJECT_ARRAY, null, clss, null);
    }

    private static Violation createSampleViolationWithId(String id) {
        return new Violation(1, "com.puppycrawl.tools.checkstyle.checks.coding.messages",
                "empty.statement", EMPTY_OBJECT_ARRAY, id, Violation.class, null);
    }

    private static Violation createSampleViolationWithLine(int line) {
        return new Violation(line, "com.puppycrawl.tools.checkstyle.checks.coding.messages",
                "empty.statement", EMPTY_OBJECT_ARRAY, "module", Violation.class, null);
    }

    private static Violation createSampleViolationWithColumn(int column) {
        return new Violation(1, column,
                "com.puppycrawl.tools.checkstyle.checks.coding.messages", "empty.statement",
                EMPTY_OBJECT_ARRAY, "module", Violation.class, null);
    }

}
