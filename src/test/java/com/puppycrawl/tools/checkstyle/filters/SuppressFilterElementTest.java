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

package com.puppycrawl.tools.checkstyle.filters;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.TodoCommentCheck.MSG_KEY;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.TreeWalkerTest;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.TodoCommentCheck;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.EqualsVerifierReport;
import nl.jqno.equalsverifier.Warning;

public class SuppressFilterElementTest extends AbstractModuleTestSupport {

    private SuppressFilterElement filter;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/suppressfilterelement";
    }

    @BeforeEach
    public void setUp() {
        filter = new SuppressFilterElement("Test", "Test", null, null, null, null);
    }

    @Test
    public void testDecideByLine() throws Exception {
        final String[] violationMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };
        final String[] suppressedMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressFilterElementLineRange.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideByLineNotInList() throws Exception {
        final String[] violationMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };
        final String[] suppressedMessages = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressFilterElementLineNotInList.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideByLineNotConfigured() throws Exception {
        final String[] violationMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };
        final String[] suppressedMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressFilterElementLineNotConfigured.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideByLineOnlyConfigured() throws Exception {
        final String[] violationMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };
        final String[] suppressedMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressFilterElementLineOnlyConfigured.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideByColumn() throws Exception {
        final String[] violationMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };
        final String[] suppressedMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressFilterElementColumnRange.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideByColumnNotInList() throws Exception {
        final String[] violationMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };
        final String[] suppressedMessages = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressFilterElementColumnNotInList.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideByColumnOnlyConfigured() throws Exception {
        final String[] violationMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "23:15: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };
        final String[] suppressedMessages = {
            "21:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
            "25:7: "
                + getCheckMessage(TodoCommentCheck.class, MSG_KEY, "T[O]DO"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressFilterElementColumnOnlyConfigured.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    /**
     * Direct unit test: when both line and column are configured, only an event
     * matching both is suppressed. No input file or verify method is involved,
     * as the decision is checked on synthetic audit events.
     */
    @Test
    public void testDecideByLineAndColumnBothConfigured() {
        final SuppressFilterElement myFilter =
                new SuppressFilterElement("Test", null, null, null, "10", "5");

        final Violation exactViolation =
                new Violation(10, 5, "", "", null, null, getClass(), null);
        assertWithMessage("Line and column both match, event should be suppressed")
                .that(myFilter.accept(new AuditEvent(this, "FirstTest.java", exactViolation)))
                .isFalse();

        final Violation lineOnlyViolation =
                new Violation(10, 99, "", "", null, null, getClass(), null);
        assertWithMessage("Only line matches, event should not be suppressed")
                .that(myFilter.accept(new AuditEvent(this, "FirstTest.java", lineOnlyViolation)))
                .isTrue();

        final Violation columnOnlyViolation =
                new Violation(99, 5, "", "", null, null, getClass(), null);
        assertWithMessage("Only column matches, event should not be suppressed")
                .that(myFilter.accept(
                        new AuditEvent(this, "FirstTest.java", columnOnlyViolation)))
                .isTrue();

        final Violation neitherViolation =
                new Violation(99, 99, "", "", null, null, getClass(), null);
        assertWithMessage("Neither line nor column matches, event should not be suppressed")
                .that(myFilter.accept(new AuditEvent(this, "FirstTest.java", neitherViolation)))
                .isTrue();
    }

    @Test
    public void testDecideDefault() {
        final AuditEvent ev = new AuditEvent(this, "Test.java");
        assertWithMessage(ev.getFileName())
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideViolation() {
        final Violation violation =
            new Violation(1, 0, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        // deny because there are matches on file and check names
        assertWithMessage("Names match")
            .that(filter.accept(ev))
            .isFalse();
    }

    @Test
    public void testDecideByMessage() {
        final Violation violation =
            new Violation(1, 0, "", "", null, null, getClass(), "Test");
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        final SuppressFilterElement filter1 =
                new SuppressFilterElement(null, null, "Test", null, null, null);
        final SuppressFilterElement filter2 =
                new SuppressFilterElement(null, null, "Bad", null, null, null);
        assertWithMessage("Message match")
                .that(filter1.accept(ev))
                .isFalse();
        assertWithMessage("Message not match")
                .that(filter2.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideByNoCriteriaConfigured() {
        final Violation violation =
                new Violation(1, 0, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        final SuppressFilterElement myFilter =
                new SuppressFilterElement((String) null, null, null, null, null, null);
        assertWithMessage("filter should accept all events")
                .that(myFilter.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideByCheckRegExpOnlyConfigured() {
        final Violation matchingViolation =
                new Violation(10, 10, "", "", null, null, getClass(), null);
        final AuditEvent matchingEvent = new AuditEvent(this, "FirstTest.java", matchingViolation);
        final SuppressFilterElement myFilter =
                new SuppressFilterElement(null, getClass().getCanonicalName(),
                        null, null, null, null);
        assertWithMessage("Event matching only the check should be suppressed")
                .that(myFilter.accept(matchingEvent))
                .isFalse();
    }

    @Test
    public void testDecideByModuleIdOnlyConfigured() {
        final Violation matchingViolation =
                new Violation(1, 0, "", "", null, "MyModule", getClass(), null);
        final AuditEvent matchingEvent = new AuditEvent(this, "FirstTest.java", matchingViolation);
        final SuppressFilterElement myFilter =
                new SuppressFilterElement((String) null, null, null, "MyModule", null, null);
        assertWithMessage("Event matching only the module id should be suppressed")
                .that(myFilter.accept(matchingEvent))
                .isFalse();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingFileNameNull() {
        final Violation violation =
                new Violation(10, 10, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, null, violation);
        assertWithMessage("Filter should accept valid event")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingMessageNull() {
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", null);
        assertWithMessage("Filter should accept valid event")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingModuleNull() {
        final Violation violation =
                new Violation(10, 10, "", "", null, "MyModule", getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        assertWithMessage("Filter should not accept invalid event")
                .that(filter.accept(ev))
                .isFalse();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingModuleEqual() {
        final Violation violation =
                new Violation(10, 10, "", "", null, "MyModule", getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        final SuppressFilterElement myFilter =
                new SuppressFilterElement("Test", "Test", null, "MyModule", null, null);

        assertWithMessage("Filter should not accept invalid event")
                .that(myFilter.accept(ev))
                .isFalse();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingModuleNotEqual() {
        final Violation violation =
                new Violation(10, 10, "", "", null, "TheirModule", getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        final SuppressFilterElement myFilter =
                new SuppressFilterElement("Test", "Test", null, "MyModule", null, null);

        assertWithMessage("Filter should accept valid event")
                .that(myFilter.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingRegExpNotMatch() {
        final Violation violation =
                new Violation(10, 10, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "T1est", violation);
        assertWithMessage("Filter should accept valid event")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingRegExpMatch() {
        final Violation violation =
                new Violation(10, 10, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "TestSUFFIX", violation);
        final SuppressFilterElement myFilter =
                new SuppressFilterElement("Test", null, null, null, null, null);
        assertWithMessage("Filter should not accept invalid event")
                .that(myFilter.accept(ev))
                .isFalse();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingCheckRegExpNotMatch() {
        final Violation violation =
                new Violation(10, 10, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        final SuppressFilterElement myFilter = new SuppressFilterElement("Test",
                "NON_EXISTENT_CHECK", null, "MyModule", null, null);
        assertWithMessage("Filter should accept valid event")
                .that(myFilter.accept(ev))
                .isTrue();
    }

    @Test
    public void testDecideByFileNameAndModuleMatchingCheckRegExpMatch() {
        final Violation violation =
                new Violation(10, 10, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        final SuppressFilterElement myFilter = new SuppressFilterElement("Test",
                getClass().getCanonicalName(), null, null, null, null);

        assertWithMessage("Filter should not accept invalid event")
                .that(myFilter.accept(ev))
                .isFalse();
    }

    @Test
    public void testDecideByFileNameAndSourceNameCheckRegExpNotMatch() {
        final Violation violation =
                new Violation(10, 10, "", "", null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);
        final SuppressFilterElement myFilter =
                new SuppressFilterElement("Test", TreeWalkerTest.class.getCanonicalName(),
                        null, null, null, null);

        assertWithMessage("Filter should not accept invalid event")
                .that(myFilter.accept(ev))
                .isTrue();
    }

    @Test
    public void testEquals() {
        // filterBased is used instead of filter field only to satisfy IntelliJ IDEA Inspection
        // Inspection "Arguments to assertEquals() in wrong order "
        final SuppressFilterElement filterBased =
                new SuppressFilterElement("Test", "Test", null, null, null, null);

        final SuppressFilterElement filter2 =
                new SuppressFilterElement("Test", "Test", null, null, null, null);
        assertWithMessage("filter, filter2")
            .that(filter2)
            .isEqualTo(filterBased);
        final SuppressFilterElement filter3 =
                new SuppressFilterElement("Test", "Test3", null, null, null, null);
        assertWithMessage("filter, filter3")
            .that(filter3)
            .isNotEqualTo(filterBased);
        final SuppressFilterElement filterBased1 =
                new SuppressFilterElement("Test", "Test", null, null, null, "1-10");

        assertWithMessage("filter, filter2")
            .that(filter2)
            .isNotEqualTo(filterBased1);
        final SuppressFilterElement filter22 =
                new SuppressFilterElement("Test", "Test", null, null, null, "1-10");
        assertWithMessage("filter, filter2")
            .that(filter22)
            .isEqualTo(filterBased1);
        assertWithMessage("filter, filter2")
            .that(filter2)
            .isNotEqualTo(filterBased1);
        final SuppressFilterElement filterBased2 =
                new SuppressFilterElement("Test", "Test", null, null, "3,4", null);
        assertWithMessage("filter, filter2")
            .that(filter2)
            .isNotEqualTo(filterBased2);
        final SuppressFilterElement filter23 =
                new SuppressFilterElement("Test", "Test", null, null, "3,4", null);
        assertWithMessage("filter, filter2")
            .that(filter23)
            .isEqualTo(filterBased2);
        assertWithMessage("filter, filter2")
            .that(filter2)
            .isNotEqualTo(filterBased2);
        assertWithMessage("filter, filter2")
            .that(filter23)
            .isEqualTo(filterBased2);
    }

    @Test
    public void testEqualsAndHashCode() {
        final EqualsVerifierReport ev = EqualsVerifier.forClass(SuppressFilterElement.class)
                .usingGetClass()
                .withIgnoredFields("columnFilter", "lineFilter")
                .suppress(Warning.NONFINAL_FIELDS)
                .report();
        assertWithMessage("Error: %s", ev.getMessage())
                .that(ev.isSuccessful())
                .isTrue();
    }

    /**
     * We cannot use standard Input files for this test because we need to explicitly
     * simulate a Windows path separator ('\') to verify the fallback logic. If we used
     * real Input files, the path separator would be '/' when tests run on Linux CI.
     */
    @Test
    public void testWindowsPathSeparatorFallback() {
        final SuppressFilterElement testFilter = new SuppressFilterElement(
                "/src/main/java/MyClass\\.java", null, null, null, null, null);

        final Violation violation = new Violation(1, 0, "", "", null, null, getClass(), null);
        final AuditEvent event = new AuditEvent(this,
                "C:\\src\\main\\java\\MyClass.java", violation);

        assertWithMessage("Windows file path should match Unix-style regex")
                .that(testFilter.accept(event))
                .isFalse();
    }

    @Test
    public void testWindowsPathSeparatorFallbackNoMatch() {
        final SuppressFilterElement testFilter = new SuppressFilterElement(
                "/src/main/java/MyClass\\.java", null, null, null, null, null);

        final Violation violation = new Violation(1, 0, "", "", null, null, getClass(), null);
        final AuditEvent event = new AuditEvent(this,
                "C:\\src\\main\\java\\OtherClass.java", violation);

        assertWithMessage("Windows file path should not match regex for different file")
                .that(testFilter.accept(event))
                .isTrue();
    }

    @Test
    public void testWindowsPathSeparatorFallbackWithBackslashesInRegex() {
        final SuppressFilterElement testFilter = new SuppressFilterElement(
                "\\\\MyClass\\.java", null, null, null, null, null);

        final Violation violation = new Violation(1, 0, "", "", null, null, getClass(), null);
        final AuditEvent event = new AuditEvent(this,
                "\\MyClass.java", violation);

        assertWithMessage("Path with backslash should match regex with backslash")
                .that(testFilter.accept(event))
                .isFalse();
    }

}
