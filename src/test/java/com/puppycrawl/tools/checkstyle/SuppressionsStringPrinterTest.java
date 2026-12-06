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

package com.puppycrawl.tools.checkstyle;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;

import java.io.File;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.CheckstyleException;

public class SuppressionsStringPrinterTest extends AbstractTreeTestSupport {

    private static final String EOL = System.lineSeparator();

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/suppressionsstringprinter";
    }

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(SuppressionsStringPrinter.class))
                .isTrue();
    }

    /**
     * Verifies the correct case of {@code SuppressionsStringPrinter}. A verify method is not used,
     * as the tool is run directly and its output is compared instead of violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCorrect() throws Exception {
        final String expected =
                """
                /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputSuppressionsStringPrinter']]
                /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputSuppressionsStringPrinter']]\
                /MODIFIERS
                /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputSuppressionsStringPrinter']]\
                /MODIFIERS/LITERAL_PUBLIC
                """.replace("\n", EOL);

        final File input = new File(getPath("InputSuppressionsStringPrinter.java"));
        final String lineAndColumnNumber = "3:1";
        final int tabWidth = 2;
        final String result = SuppressionsStringPrinter.printSuppressions(input,
                lineAndColumnNumber, tabWidth);

        assertWithMessage("Invalid xpath queries")
            .that(result)
            .isEqualTo(expected);
    }

    /**
     * Verifies the custom tab width case of {@code SuppressionsStringPrinter}. A verify method is
     * not used, as the tool is run directly and its output is compared instead of violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCustomTabWidth() throws Exception {
        final String expected =
                """
                /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputSuppressionsStringPrinter']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='toString']]
                /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputSuppressionsStringPrinter']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='toString']]/MODIFIERS
                /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputSuppressionsStringPrinter']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='toString']]/MODIFIERS/LITERAL_PUBLIC
                """.replace("\n", EOL);

        final File input = new File(getPath("InputSuppressionsStringPrinter.java"));
        final String lineAndColumnNumber = "5:13";
        final int tabWidth = 4;
        final String result = SuppressionsStringPrinter.printSuppressions(input,
                lineAndColumnNumber, tabWidth);

        assertWithMessage("Invalid xpath queries")
            .that(result)
            .isEqualTo(expected);
    }

    /**
     * Verifies the custom tab width empty result case of {@code SuppressionsStringPrinter}. A
     * verify method is not used, as the tool is run directly and its output is compared instead of
     * violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCustomTabWidthEmptyResult() throws Exception {
        final File input = new File(getPath("InputSuppressionsStringPrinter.java"));
        final String lineAndColumnNumber = "5:13";
        final int tabWidth = 6;
        final String result = SuppressionsStringPrinter.printSuppressions(input,
                lineAndColumnNumber, tabWidth);
        assertWithMessage("Invalid xpath queries")
            .that(result)
            .isEqualTo(EOL);
    }

    /**
     * Verifies the invalid line and column number parameter case of
     * {@code SuppressionsStringPrinter}. A verify method is not used, as the tool is run directly
     * and its output is compared instead of violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testInvalidLineAndColumnNumberParameter() throws Exception {
        final File input = new File(getPath("InputSuppressionsStringPrinter.java"));
        final String invalidLineAndColumnNumber = "abc-432";
        final int tabWidth = 2;
        final IllegalStateException exc =
                getExpectedThrowable(IllegalStateException.class, () -> {
                    SuppressionsStringPrinter.printSuppressions(input,
                            invalidLineAndColumnNumber, tabWidth);
                }, "exception expected");
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("abc-432 does not match valid format 'line:column'.");
    }

    /**
     * Verifies the parse file text throwable case of {@code SuppressionsStringPrinter}. A verify
     * method is not used, as the tool is run directly and its output is compared instead of
     * violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testParseFileTextThrowable() throws Exception {
        final File input = new File(getNonCompilablePath("InputSuppressionsStringPrinter.java"));
        final String lineAndColumnNumber = "2:3";
        final int tabWidth = 2;
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    SuppressionsStringPrinter.printSuppressions(input,
                            lineAndColumnNumber, tabWidth);
                }, "exception expected");
        assertWithMessage("Invalid class")
            .that(exc.getCause())
            .isInstanceOf(IllegalStateException.class);
        assertWithMessage("Invalid exception message")
            .that(exc.getCause().toString())
            .isEqualTo(IllegalStateException.class.getName()
                        + ": 2:9: no viable alternative at input 'classDa{'");
    }

}
