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
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.EqualsVerifierReport;

public class CsvFilterElementTest extends AbstractModuleTestSupport {

    private static final int[] ALL_TODO_LINES = {26, 28, 30, 32, 34};

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/csvfilterelement";
    }

    /**
     * Creates the expected violations of {@code RegexpSinglelineCheck} on the given lines.
     *
     * @param lines lines with a violation
     * @return expected violations
     */
    private static String[] getExpected(int... lines) {
        final String message = getCheckMessage(RegexpSinglelineCheck.class,
                MSG_REGEXP_EXCEEDED, "TODO$");
        final String[] expected = new String[lines.length];
        for (int index = 0; index < lines.length; index++) {
            expected[index] = lines[index] + ": " + message;
        }
        return expected;
    }

    @Test
    public void testDecideSingle() throws Exception {
        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementSingle.java"),
                getExpected(ALL_TODO_LINES),
                getExpected(26, 30, 32, 34));
    }

    @Test
    public void testDecidePair() throws Exception {
        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementPair.java"),
                getExpected(ALL_TODO_LINES),
                getExpected(26, 30, 34));
    }

    @Test
    public void testDecideRange() throws Exception {
        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementRange.java"),
                getExpected(ALL_TODO_LINES),
                getExpected(26, 34));
    }

    @Test
    public void testDecideEmptyRange() throws Exception {
        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementEmptyRange.java"),
                getExpected(ALL_TODO_LINES),
                getExpected(26, 28, 30, 32, 34));
    }

    @Test
    public void testDecideRangePlusValue() throws Exception {
        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementRangePlusValue.java"),
                getExpected(ALL_TODO_LINES),
                getExpected(30, 34));
    }

    @Test
    public void testEmptyChain() throws Exception {
        verifyFilterWithInlineConfigParser(
                getPath("InputCsvFilterElementEmptyChain.java"),
                getExpected(ALL_TODO_LINES),
                getExpected(26, 28, 30, 32, 34));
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
