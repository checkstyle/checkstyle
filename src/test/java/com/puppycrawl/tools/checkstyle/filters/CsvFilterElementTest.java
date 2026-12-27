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
import static com.puppycrawl.tools.checkstyle.checks.regexp.RegexpSinglelineCheck.MSG_REGEXP_EXCEEDED;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.checks.regexp.RegexpSinglelineCheck;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.EqualsVerifierReport;

public class CsvFilterElementTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/csvfilterelement";
    }

    @Test
    public void testDecideSingle() throws Exception {
        final String[] violationMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "34: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] suppressedMessages = {
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementSingle.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideSingleRange() throws Exception {
        final String[] violationMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "34: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] suppressedMessages = {
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementSingleRange.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecidePair() throws Exception {
        final String[] violationMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "34: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] suppressedMessages = {
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementPair.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideRange() throws Exception {
        final String[] violationMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "34: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] suppressedMessages = {
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementRange.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideEmptyRange() throws Exception {
        final String[] violationMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "34: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] suppressedMessages = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementEmptyRange.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testDecideRangePlusValue() throws Exception {
        final String[] violationMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "34: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] suppressedMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementRangePlusValue.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testEmptyChain() throws Exception {
        final String[] violationMessages = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "32: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "34: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] suppressedMessages = CommonUtil.EMPTY_STRING_ARRAY;

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementEmptyChain.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testEqualsAndHashCode() {
        final EqualsVerifierReport ev = EqualsVerifier.forClass(CsvFilterElement.class)
                .usingGetClass().report();
        assertWithMessage("Error: %s", ev.getMessage())
                .that(ev.isSuccessful())
                .isTrue();
    }

    @Test
    public void testEmptyTokens() throws Exception {
        final String[] expectedUnfiltered = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "30: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };
        final String[] expectedFiltered = {
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementEmptyTokens.java"),
                expectedUnfiltered,
                expectedFiltered);
    }

    @Test
    public void testBlankToken() {
        final String[] expectedViolation = {
            "26: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "28: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        final NumberFormatException ex = getExpectedThrowable(NumberFormatException.class, () -> {
            verifyFilterWithInlineConfigParser(
                    getPath("InputCsvFilterElementBlankToken.java"),
                    expectedViolation);
        });
        assertWithMessage("Invalid exception message")
                .that(ex.getMessage())
                .isEqualTo("For input string: \"\"");
    }

}
