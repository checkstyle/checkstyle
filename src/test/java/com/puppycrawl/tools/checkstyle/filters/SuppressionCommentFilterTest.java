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
import static com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck.MSG_INVALID_PATTERN;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.TreeWalkerAuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.TextBlock;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.coding.IllegalCatchCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.AbstractNameCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.ConstantNameCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.EqualsVerifierReport;

public class SuppressionCommentFilterTest extends AbstractModuleTestSupport {

    private static final String[] ALL_MESSAGES = {
        "42:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "I", "^[a-z][a-zA-Z0-9]*$"),
        "45:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "J", "^[a-z][a-zA-Z0-9]*$"),
        "48:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "K", "^[a-z][a-zA-Z0-9]*$"),
        "51:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "L", "^[a-z][a-zA-Z0-9]*$"),
        "52:30: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "m", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
        "56:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "M2", "^[a-z][a-zA-Z0-9]*$"),
        "57:30: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "n", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
        "61:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "P", "^[a-z][a-zA-Z0-9]*$"),
        "64:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "Q", "^[a-z][a-zA-Z0-9]*$"),
        "67:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "R", "^[a-z][a-zA-Z0-9]*$"),
        "68:30: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "s", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
        "72:17: "
            + getCheckMessage(AbstractNameCheck.class,
                MSG_INVALID_PATTERN, "T", "^[a-z][a-zA-Z0-9]*$"),
        "93:23: "
            + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        "100:11: "
            + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        "106:11: "
            + getCheckMessage(IllegalCatchCheck.class,
                IllegalCatchCheck.MSG_KEY, "RuntimeException"),
        "107:11: "
            + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        "115:31: "
            + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
    };

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/suppressioncommentfilter";
    }

    @Test
    public void testNone() throws Exception {
        final String[] messages = {
            "35:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "I", "^[a-z][a-zA-Z0-9]*$"),
            "38:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "J", "^[a-z][a-zA-Z0-9]*$"),
            "41:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "K", "^[a-z][a-zA-Z0-9]*$"),
            "44:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "L", "^[a-z][a-zA-Z0-9]*$"),
            "45:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "m", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "49:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "M2", "^[a-z][a-zA-Z0-9]*$"),
            "50:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "n", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "P", "^[a-z][a-zA-Z0-9]*$"),
            "57:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "Q", "^[a-z][a-zA-Z0-9]*$"),
            "60:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "R", "^[a-z][a-zA-Z0-9]*$"),
            "61:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "s", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "65:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "T", "^[a-z][a-zA-Z0-9]*$"),
            "86:23: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
            "93:11: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
            "99:11: "
                + getCheckMessage(IllegalCatchCheck.class,
                    IllegalCatchCheck.MSG_KEY, "RuntimeException"),
            "100:11: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
            "108:31: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        };
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifySuppressedWithParser(getPath("InputSuppressionCommentFilter.java"),
                messages, suppressed);
    }

    // Suppress all checks between default comments
    @Test
    public void testDefault() throws Exception {
        final String[] suppressed = {
            "45:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "J", "^[a-z][a-zA-Z0-9]*$"),
            "72:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "T", "^[a-z][a-zA-Z0-9]*$"),
            "93:23: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
            "100:11: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
            "115:31: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        };
        verifySuppressedWithParser("InputSuppressionCommentFilter2.java", suppressed);
    }

    @Test
    public void testCheckC() throws Exception {
        final String[] suppressed = {
            "72:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "T", "^[a-z][a-zA-Z0-9]*$"),
            "93:23: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
            "100:11: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        };
        verifySuppressedWithParser("InputSuppressionCommentFilter3.java", suppressed);
    }

    @Test
    public void testTabs() throws Exception {
        final String pattern = "^[a-z][a-zA-Z0-9]*$";
        final String[] messages = {
            "25:21: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "A", pattern),
            "26:21: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "B", pattern),
            "27:21: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "C", pattern),
            "28:21: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "D", pattern),
            "29:42: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "E", pattern),
            "30:41: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "F", pattern),
            "31:42: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "G", pattern),
            "32:41: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "H", pattern),
        };
        final String[] expected = {
            messages[0], messages[2], messages[5], messages[7],
        };
        verifyFilterWithInlineConfigParser(getPath("InputSuppressionCommentFilterTabs.java"),
                messages, expected);
    }

    @Test
    public void testTabsWithSupplementaryCharacters() throws Exception {
        final String pattern = "^[a-z][a-zA-Z0-9]*$";
        final String[] messages = {
            "25:38: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "A", pattern),
            "26:38: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "B", pattern),
            "27:44: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "C", pattern),
            "28:43: " + getCheckMessage(AbstractNameCheck.class, MSG_INVALID_PATTERN, "D", pattern),
        };
        final String[] expected = {
            messages[0], messages[3],
        };
        verifyFilterWithInlineConfigParser(
                getPath("InputSuppressionCommentFilterTabsSupplementary.java"),
                messages, expected);
    }

    /**
     * Checks that the event column is the tab-expanded column while the
     * column char index ignores tab expansion. No verify method applies
     * because the event is built directly from a violation.
     */
    @Test
    public void testTabExpandedEventColumn() {
        final Violation violation = new Violation(25, 21, 6, 0, null, null, null,
                SeverityLevel.ERROR, null, MemberNameCheck.class, null);
        final TreeWalkerAuditEvent event =
                new TreeWalkerAuditEvent(null, null, violation, null);

        assertWithMessage("Event column should be the tab-expanded column")
                .that(event.getColumn())
                .isEqualTo(21);
        assertWithMessage("Event column char index should ignore tab expansion")
                .that(event.getColumnCharIndex())
                .isEqualTo(6);
    }

    @Test
    public void testCheckCpp() throws Exception {
        final String[] suppressed = {
            "45:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "J", "^[a-z][a-zA-Z0-9]*$"),
            "115:31: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        };
        verifySuppressedWithParser("InputSuppressionCommentFilter4.java", suppressed);
    }

    // Suppress all checks between CS_OFF and CS_ON
    @Test
    public void testOffFormat() throws Exception {
        final String[] suppressed = {
            "61:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "P", "^[a-z][a-zA-Z0-9]*$"),
            "67:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "R", "^[a-z][a-zA-Z0-9]*$"),
            "68:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "s", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
        };
        verifySuppressedWithParser("InputSuppressionCommentFilter5.java", suppressed);
    }

    // Test suppression of checks of only one type
    //  Suppress only ConstantNameCheck between CS_OFF and CS_ON
    @Test
    public void testOffFormatCheck() throws Exception {
        final String[] suppressed = {
            "68:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "s", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
        };
        verifySuppressedWithParser("InputSuppressionCommentFilter6.java", suppressed);
    }

    @Test
    public void testArgumentSuppression() throws Exception {
        final String[] suppressed = {
            "107:11: "
                + getCheckMessage(IllegalCatchCheck.class, IllegalCatchCheck.MSG_KEY, "Exception"),
        };
        verifySuppressedWithParser("InputSuppressionCommentFilter7.java", suppressed);
    }

    @Test
    public void testExpansion() throws Exception {
        final String[] suppressed = {
            "51:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "L", "^[a-z][a-zA-Z0-9]*$"),
            "52:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "m", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "57:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "n", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
        };
        verifySuppressedWithParser("InputSuppressionCommentFilter8.java", suppressed);
    }

    @Test
    public void testMessage() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser("InputSuppressionCommentFilter9.java", suppressed);
    }

    @Test
    public void testDollarSignInMatchedText() throws Exception {
        final String[] messages = {
            "29:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "low$price", "^[a-z][a-zA-Z0-9]*$"),
        };
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;

        verifySuppressedWithParser(getPath("InputSuppressionCommentFilter12.java"),
                messages, suppressed);
    }

    private void verifySuppressedWithParser(String fileName, String... suppressed)
            throws Exception {
        verifyFilterWithInlineConfigParser(getPath(fileName), ALL_MESSAGES,
                removeSuppressed(ALL_MESSAGES, suppressed));
    }

    private void verifySuppressedWithParser(String fileName, String[] messages,
                                            String... suppressed)
            throws Exception {
        verifyFilterWithInlineConfigParser(fileName, messages,
                removeSuppressed(messages, suppressed));
    }

    @Test
    public void testEqualsAndHashCodeOfTagClass() {
        final Object tag = getTagsAfterExecutionOnDefaultFilter("//CHECKSTYLE:OFF").getFirst();
        final EqualsVerifierReport ev = EqualsVerifier.forClass(tag.getClass())
                .usingGetClass().report();
        assertWithMessage("Error: %s", ev.getMessage())
                .that(ev.isSuccessful())
                .isTrue();
    }

    @Test
    public void testToStringOfTagClass() {
        final Object tag = getTagsAfterExecutionOnDefaultFilter("//CHECKSTYLE:OFF").getFirst();
        assertWithMessage("Invalid toString result")
            .that(tag.toString())
            .isEqualTo("Tag[text='CHECKSTYLE:OFF', line=1, column=0, type=OFF,"
                    + " tagCheckRegexp=.*, tagMessageRegexp=null, tagIdRegexp=null]");
    }

    @Test
    public void testToStringOfTagClassWithMessage() {
        final SuppressionCommentFilter filter = new SuppressionCommentFilter();
        filter.setMessageFormat(".*");
        final Object tag =
                getTagsAfterExecution(filter, "filename", "//CHECKSTYLE:ON").getFirst();
        assertWithMessage("Invalid toString result")
            .that(tag.toString())
            .isEqualTo("Tag[text='CHECKSTYLE:ON', line=1, column=0, type=ON,"
                + " tagCheckRegexp=.*, tagMessageRegexp=.*, tagIdRegexp=null]");
    }

    @Test
    public void testToStringOfTagClassWithIdFormat() {
        final SuppressionCommentFilter filter = new SuppressionCommentFilter();
        filter.setIdFormat("id");
        final Object tag =
                getTagsAfterExecution(filter, "filename", "//CHECKSTYLE:OFF").getFirst();
        assertWithMessage("Invalid toString result")
            .that(tag.toString())
            .isEqualTo("Tag[text='CHECKSTYLE:OFF', line=1, column=0, type=OFF,"
                    + " tagCheckRegexp=.*, tagMessageRegexp=null, tagIdRegexp=id]");
    }

    @Test
    public void testCompareToOfTagClass() {
        final List<Comparable<Object>> tags1 =
                getTagsAfterExecutionOnDefaultFilter("//CHECKSTYLE:OFF", " //CHECKSTYLE:ON");
        final Comparable<Object> tag1 = tags1.getFirst();
        final Comparable<Object> tag2 = tags1.get(1);

        final List<Comparable<Object>> tags2 =
                getTagsAfterExecutionOnDefaultFilter(" //CHECKSTYLE:OFF");
        final Comparable<Object> tag3 = tags2.getFirst();

        final List<Comparable<Object>> tags3 =
                getTagsAfterExecutionOnDefaultFilter("//CHECKSTYLE:ON");
        final Comparable<Object> tag4 = tags3.getFirst();

        assertWithMessage("Invalid comparing result")
                .that(tag1.compareTo(tag2) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(tag2.compareTo(tag1) > 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(tag1.compareTo(tag3) < 0)
                .isTrue();
        assertWithMessage("Invalid comparing result")
                .that(tag3.compareTo(tag1) > 0)
                .isTrue();
        final int actual = tag1.compareTo(tag4);
        assertWithMessage("Invalid comparing result")
            .that(actual)
            .isEqualTo(0);
    }

    @Test
    public void testInvalidCheckFormat() {
        final DefaultConfiguration treeWalkerConfig =
            createModuleConfig(TreeWalker.class);
        final DefaultConfiguration filterConfig =
            createModuleConfig(SuppressionCommentFilter.class);
        filterConfig.addProperty("checkFormat", "e[l");
        final DefaultConfiguration checkConfig =
            createModuleConfig(ConstantNameCheck.class);
        treeWalkerConfig.addChild(filterConfig);
        treeWalkerConfig.addChild(checkConfig);

        final CheckstyleException exc = getExpectedThrowable(
                CheckstyleException.class,
                () -> {
                    execute(treeWalkerConfig,
                            getPath("InputSuppressionCommentFilter10.java"));
                });
        final IllegalArgumentException cause = (IllegalArgumentException) exc.getCause();
        assertWithMessage("Invalid exception message")
            .that(cause)
            .hasMessageThat()
            .isEqualTo("unable to parse expanded comment e[l");
    }

    @Test
    public void testInvalidMessageFormat() {
        final DefaultConfiguration treeWalkerConfig =
            createModuleConfig(TreeWalker.class);
        final DefaultConfiguration filterConfig =
            createModuleConfig(SuppressionCommentFilter.class);
        filterConfig.addProperty("messageFormat", "e[l");
        final DefaultConfiguration checkConfig =
            createModuleConfig(ConstantNameCheck.class);
        treeWalkerConfig.addChild(filterConfig);
        treeWalkerConfig.addChild(checkConfig);

        final CheckstyleException exc = getExpectedThrowable(
                CheckstyleException.class,
                () -> {
                    execute(treeWalkerConfig,
                            getPath("InputSuppressionCommentFilter11.java"));
                });
        final IllegalArgumentException cause = (IllegalArgumentException) exc.getCause();
        assertWithMessage("Invalid exception message")
            .that(cause)
            .hasMessageThat()
            .isEqualTo("unable to parse expanded comment e[l");
    }

    @Test
    public void testAcceptNullViolation() {
        final SuppressionCommentFilter filter = new SuppressionCommentFilter();
        final FileContents contents = new FileContents(new FileText(new File("filename"),
                Arrays.asList("//CHECKSTYLE:OFF: ConstantNameCheck", "line2")));
        contents.reportSingleLineComment(1, 0);
        final TreeWalkerAuditEvent auditEvent =
                new TreeWalkerAuditEvent(contents, null, null, null);
        assertWithMessage("Filter should accept audit event")
            .that(filter.accept(auditEvent))
                .isTrue();
        assertWithMessage("File name should not be null")
            .that(auditEvent.fileName())
            .isNull();
    }

    @Test
    public void testAcceptNullFileContents() {
        final SuppressionCommentFilter filter = new SuppressionCommentFilter();
        final FileContents contents = null;
        final TreeWalkerAuditEvent auditEvent = new TreeWalkerAuditEvent(contents, null,
                new Violation(1, null, null, null, null, Object.class, null), null);
        assertWithMessage("Filter should accept audit event")
                .that(filter.accept(auditEvent))
                .isTrue();
    }

    @Test
    public void testSuppressByCheck() throws Exception {
        final String[] suppressedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
        };
        final String[] expectedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "45:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "abc", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
            "51:18: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "ID", "^[a-z][a-zA-Z0-9]*$"),
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "DEF", "^[a-z][a-zA-Z0-9]*$"),
            "57:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "XYZ", "^[a-z][a-zA-Z0-9]*$"),
            };

        verifySuppressedWithParser(getPath("InputSuppressionCommentFilterSuppressById.java"),
                expectedViolation, suppressedViolation);
    }

    @Test
    public void testSuppressById() throws Exception {
        final String[] suppressedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
        };
        final String[] expectedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "45:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "abc", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
            "51:18: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "ID", "^[a-z][a-zA-Z0-9]*$"),
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "DEF", "^[a-z][a-zA-Z0-9]*$"),
            "57:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "XYZ", "^[a-z][a-zA-Z0-9]*$"),
            };

        verifySuppressedWithParser(getPath("InputSuppressionCommentFilterSuppressById2.java"),
                expectedViolation, suppressedViolation);
    }

    @Test
    public void testSuppressByCheckAndId() throws Exception {
        final String[] suppressedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
            };
        final String[] expectedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "45:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "abc", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
            "51:18: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "ID", "^[a-z][a-zA-Z0-9]*$"),
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "DEF", "^[a-z][a-zA-Z0-9]*$"),
            "57:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "XYZ", "^[a-z][a-zA-Z0-9]*$"),
            };

        verifySuppressedWithParser(getPath("InputSuppressionCommentFilterSuppressById3.java"),
                expectedViolation, suppressedViolation);
    }

    @Test
    public void testSuppressByIdAndMessage() throws Exception {
        final String[] suppressedViolation = {
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "DEF", "^[a-z][a-zA-Z0-9]*$"),
        };
        final String[] expectedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "45:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "abc", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
            "51:18: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "ID", "^[a-z][a-zA-Z0-9]*$"),
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "DEF", "^[a-z][a-zA-Z0-9]*$"),
            "57:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "XYZ", "^[a-z][a-zA-Z0-9]*$"),
            };

        verifySuppressedWithParser(getPath("InputSuppressionCommentFilterSuppressById4.java"),
                expectedViolation, suppressedViolation);
    }

    @Test
    public void testSuppressByCheckAndMessage() throws Exception {
        final String[] suppressedViolation = {
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "DEF", "^[a-z][a-zA-Z0-9]*$"),
            };
        final String[] expectedViolation = {
            "42:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "A1", "^[a-z][a-zA-Z0-9]*$"),
            "45:30: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "abc", "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$"),
            "48:9: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "line_length", "^[a-z][a-zA-Z0-9]*$"),
            "51:18: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "ID", "^[a-z][a-zA-Z0-9]*$"),
            "54:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "DEF", "^[a-z][a-zA-Z0-9]*$"),
            "57:17: "
                + getCheckMessage(AbstractNameCheck.class,
                    MSG_INVALID_PATTERN, "XYZ", "^[a-z][a-zA-Z0-9]*$"),
            };

        verifySuppressedWithParser(getPath("InputSuppressionCommentFilterSuppressById5.java"),
                expectedViolation, suppressedViolation);
    }

    @Test
    public void testFindNearestMatchDontAllowSameColumn() {
        final SuppressionCommentFilter suppressionCommentFilter = new SuppressionCommentFilter();
        final FileContents contents = new FileContents(new FileText(new File("filename"),
                Arrays.asList("//CHECKSTYLE:OFF: ConstantNameCheck", "line2")));
        contents.reportSingleLineComment(1, 0);
        final TreeWalkerAuditEvent dummyEvent = new TreeWalkerAuditEvent(contents, "filename",
                new Violation(1, null, null, null, null, Object.class, null), null);
        final boolean result = suppressionCommentFilter.accept(dummyEvent);
        assertWithMessage("Filter should not accept event")
            .that(result)
            .isFalse();
    }

    @Test
    public void testTagsAreClearedEachRun() {
        final SuppressionCommentFilter suppressionCommentFilter = new SuppressionCommentFilter();
        final List<?> tags1 = getTagsAfterExecution(suppressionCommentFilter,
                "filename1", "//CHECKSTYLE:OFF", "line2");
        assertWithMessage("Invalid tags size")
            .that(tags1)
            .hasSize(1);
        final List<?> tags2 = getTagsAfterExecution(suppressionCommentFilter,
                "filename2", "No comments in this file");
        assertWithMessage("Invalid tags size")
            .that(tags2)
            .isEmpty();
    }

    private static List<Comparable<Object>> getTagsAfterExecutionOnDefaultFilter(String... lines) {
        return getTagsAfterExecution(new SuppressionCommentFilter(), "filename", lines);
    }

    /**
     * Calls the filter with a minimal set of inputs and returns a list of
     * {@link SuppressionCommentFilter} internal type {@code Tag}.
     * Our goal is 100% test coverage, for this we use white-box testing.
     * So we need access to the implementation details. For this reason,
     * it is necessary to use reflection to gain access to the inner field here.
     *
     * @return {@code Tag} list
     */
    private static List<Comparable<Object>> getTagsAfterExecution(SuppressionCommentFilter filter,
            String filename, String... lines) {
        final FileContents contents = new FileContents(
                new FileText(new File(filename), Arrays.asList(lines)));
        for (int lineNo = 0; lineNo < lines.length; lineNo++) {
            final int colNo = lines[lineNo].indexOf("//");
            if (colNo >= 0) {
                contents.reportSingleLineComment(lineNo + 1, colNo);
            }
        }
        final TreeWalkerAuditEvent dummyEvent = new TreeWalkerAuditEvent(contents, filename,
                new Violation(1, null, null, null, null, Object.class, ""), null);
        filter.accept(dummyEvent);
        return TestUtil.getInternalStateListComparable(filter, "tags");
    }

    @Test
    public void testCachingByFileContentsInstance() throws Exception {

        final File file = new File(getPath("InputSuppressionCommentFilterSuppressById6.java"));
        final DetailAST rootAst = JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS);
        final String[] lines = {"//CSOFF", "//CSON"};
        final FileContents fileContents = new FileContents(
                new FileText(file, Arrays.asList(lines)));
        for (int lineNo = 0; lineNo < lines.length; lineNo++) {
            final int colNo = lines[lineNo].indexOf("//");
            if (colNo >= 0) {
                fileContents.reportSingleLineComment(lineNo + 1, colNo);
            }
        }

        final FileContents mockedContents = mock();
        final Map<Integer, TextBlock> returnValue = fileContents.getSingleLineComments();
        when(mockedContents.getSingleLineComments())
                .thenReturn(returnValue)
                .thenThrow(new IllegalStateException("Second call is not allowed"));

        final String[] args = {"line_length", "^[a-z][a-zA-Z0-9]*$"};
        final Violation violation = new Violation(27, 9, 58,
                "com.puppycrawl.tools.checkstyle.checks.naming.messages",
                "name.invalidPattern",
                args,
                SeverityLevel.ERROR,
                "ignore",
                MemberNameCheck.class,
                null);

        final TreeWalkerAuditEvent event = new TreeWalkerAuditEvent(
                mockedContents, file.getAbsolutePath(), violation, rootAst);

        final SuppressionCommentFilter filter = new SuppressionCommentFilter();
        filter.setOffCommentFormat(Pattern.compile("CSOFF"));
        filter.setOnCommentFormat(Pattern.compile("CSON"));
        filter.setCheckFormat("MemberNameCheck");
        filter.finishLocalSetup();

        assertWithMessage("should accept")
                .that(filter.accept(event)).isTrue();
        // due to caching in filter second execution should not do parsing of comments in file
        // so exception is not expected
        assertWithMessage("should accept")
                .that(filter.accept(event)).isTrue();
    }

}
