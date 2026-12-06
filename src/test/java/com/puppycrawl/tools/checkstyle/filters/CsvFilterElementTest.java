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

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/csvfilterelement";
    }

    /**
     * Verifies that a single value accepts only itself. A verify method is not used, as the filter
     * element is called directly and no check runs over a file.
     */
    @Test
    public void testDecideSingle() {
        final IntFilterElement filter = new CsvFilterElement("0");
        assertWithMessage("less than")
                .that(filter.accept(-1))
                .isFalse();
        assertWithMessage("equal")
                .that(filter.accept(0))
                .isTrue();
        assertWithMessage("greater than")
                .that(filter.accept(1))
                .isFalse();
    }

    /**
     * Verifies that a list of two values accepts only them. A verify method is not used, as the
     * filter element is called directly and no check runs over a file.
     */
    @Test
    public void testDecidePair() {
        final IntFilterElement filter = new CsvFilterElement("0, 2");
        assertWithMessage("less than")
                .that(filter.accept(-1))
                .isFalse();
        assertWithMessage("equal 0")
                .that(filter.accept(0))
                .isTrue();
        assertWithMessage("greater than")
                .that(filter.accept(1))
                .isFalse();
        assertWithMessage("equal 2")
                .that(filter.accept(2))
                .isTrue();
    }

    /**
     * Verifies that a range accepts the values inside it. A verify method is not used, as the
     * filter element is called directly and no check runs over a file.
     */
    @Test
    public void testDecideRange() {
        final IntFilterElement filter = new CsvFilterElement("0-2");
        assertWithMessage("less than")
                .that(filter.accept(-1))
                .isFalse();
        assertWithMessage("equal 0")
                .that(filter.accept(0))
                .isTrue();
        assertWithMessage("equal 1")
                .that(filter.accept(1))
                .isTrue();
        assertWithMessage("equal 2")
                .that(filter.accept(2))
                .isTrue();
        assertWithMessage("greater than")
                .that(filter.accept(3))
                .isFalse();
    }

    /**
     * Verifies that a reversed range accepts no value. A verify method is not used, as the filter
     * element is called directly and no check runs over a file.
     */
    @Test
    public void testDecideEmptyRange() {
        final IntFilterElement filter = new CsvFilterElement("2-0");
        assertWithMessage("less than")
                .that(filter.accept(-1))
                .isFalse();
        assertWithMessage("equal 0")
                .that(filter.accept(0))
                .isFalse();
        assertWithMessage("equal 1")
                .that(filter.accept(1))
                .isFalse();
        assertWithMessage("equal 2")
                .that(filter.accept(2))
                .isFalse();
        assertWithMessage("greater than")
                .that(filter.accept(3))
                .isFalse();
    }

    /**
     * Verifies a list with a range and a single value. A verify method is not used, as the filter
     * element is called directly and no check runs over a file.
     */
    @Test
    public void testDecideRangePlusValue() {
        final IntFilterElement filter = new CsvFilterElement("0-2, 10");
        assertWithMessage("less than")
                .that(filter.accept(-1))
                .isFalse();
        assertWithMessage("equal 0")
                .that(filter.accept(0))
                .isTrue();
        assertWithMessage("equal 1")
                .that(filter.accept(1))
                .isTrue();
        assertWithMessage("equal 2")
                .that(filter.accept(2))
                .isTrue();
        assertWithMessage("greater than")
                .that(filter.accept(3))
                .isFalse();
        assertWithMessage("equal 10")
                .that(filter.accept(10))
                .isTrue();
    }

    /**
     * Verifies that an empty list accepts no value. A verify method is not used, as the filter
     * element is called directly and no check runs over a file.
     */
    @Test
    public void testEmptyChain() {
        final CsvFilterElement filter = new CsvFilterElement("");
        assertWithMessage("0")
                .that(filter.accept(0))
                .isFalse();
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
