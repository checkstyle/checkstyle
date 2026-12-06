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
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractPathTestSupport;
import com.puppycrawl.tools.checkstyle.internal.utils.CheckUtil;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class FileTextTest extends AbstractPathTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/api/filetext";
    }

    /**
     * Verifies the error for an unsupported charset. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     */
    @Test
    public void testUnsupportedCharset() {
        // just to make UT coverage 100%
        final String charsetName = "STRANGE_CHARSET";
        final File file = new File("any name");
        final List<FileText> result = new ArrayList<>();
        final IllegalStateException exc =
                getExpectedThrowable(IllegalStateException.class, () -> {
                    result.add(new FileText(file, charsetName));
                }, "UnsupportedEncodingException is expected");
        assertWithMessage("Object should not be created")
                .that(result)
                .isEmpty();
        assertWithMessage("Invalid exception message")
                .that(exc)
                .hasMessageThat()
                .isEqualTo("Unsupported charset: " + charsetName);
    }

    /**
     * Verifies the error for a file that does not exist. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testFileNotFound() {
        final String charsetName = StandardCharsets.ISO_8859_1.name();
        final File file = new File("any name");
        final List<FileText> result = new ArrayList<>();
        final FileNotFoundException exc =
                getExpectedThrowable(FileNotFoundException.class, () -> {
                    result.add(new FileText(file, charsetName));
                }, "FileNotFoundException is expected");
        assertWithMessage("Object should not be created")
                .that(result)
                .isEmpty();
        assertWithMessage("Invalid exception message")
                .that(exc)
                .hasMessageThat()
                .isEqualTo("any name (No such file or directory)");
    }

    /**
     * Verifies that a supported charset is used. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testSupportedCharset() throws IOException {
        final String charsetName = StandardCharsets.ISO_8859_1.name();
        final FileText fileText = new FileText(new File(getPath("InputFileTextImportControl.xml")),
                charsetName);
        assertWithMessage("Invalid charset name")
                .that(fileText.getCharset().name())
                .isEqualTo(charsetName);
    }

    /**
     * Verifies the line and column lookup before copying the text. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testLineColumnBeforeCopyConstructor() throws IOException {
        final String charsetName = StandardCharsets.ISO_8859_1.name();
        final FileText fileText = new FileText(new File(getPath("InputFileTextImportControl.xml")),
                charsetName);
        final LineColumn lineColumn = fileText.lineColumn(100);
        final FileText copy = new FileText(fileText);
        assertWithMessage("LineBreaks not copied")
                .that(TestUtil.getInternalState(copy, "lineBreaks", int[].class))
                .isNotNull();
        final LineColumn actual = copy.lineColumn(100);
        assertWithMessage("Invalid line column")
                .that(actual)
                .isEqualTo(lineColumn);
    }

    /**
     * Verifies the line and column lookup of a copied text. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testLineColumnAfterCopyConstructor() throws IOException {
        final Charset charset = StandardCharsets.ISO_8859_1;
        final String filepath = getPath("InputFileTextImportControl.xml");
        final FileText fileText = new FileText(new File(filepath), charset.name());
        final FileText copy = new FileText(fileText);
        assertWithMessage("LineBreaks not null")
                .that(TestUtil.getInternalState(copy, "lineBreaks", int[].class))
                .isNull();
        final LineColumn lineColumn = copy.lineColumn(100);
        assertWithMessage("Invalid line")
                .that(lineColumn.getLine())
                .isEqualTo(3);
        if (CheckUtil.CRLF.equals(CheckUtil.getLineSeparatorForFile(filepath, charset))) {
            assertWithMessage("Invalid column")
                    .that(lineColumn.getColumn())
                    .isEqualTo(44);
        }
        else {
            assertWithMessage("Invalid column")
                    .that(lineColumn.getColumn())
                    .isEqualTo(46);
        }
    }

    /**
     * Verifies the line and column at the start of the file. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testLineColumnAtTheStartOfFile() throws IOException {
        final String charsetName = StandardCharsets.ISO_8859_1.name();
        final FileText fileText = new FileText(new File(getPath("InputFileTextImportControl.xml")),
                charsetName);
        final FileText copy = new FileText(fileText);
        final LineColumn lineColumn = copy.lineColumn(0);
        assertWithMessage("Invalid line")
                .that(lineColumn.getLine())
                .isEqualTo(1);
        assertWithMessage("Invalid column")
                .that(lineColumn.getColumn())
                .isEqualTo(0);
    }

    /**
     * Verifies the lines of the text. A verify method is not used, as the class is used directly
     * and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testLines() throws IOException {
        final List<String> lines = Collections.singletonList("abc");
        final FileText fileText = new FileText(new File(getPath("InputFileTextImportControl.xml")),
                lines);
        assertWithMessage("Invalid line")
                .that(fileText.toLinesArray())
                .isEqualTo(new String[] {"abc"});
    }

    /**
     * Verifies the line breaks found in the text. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testFindLineBreaks() throws Exception {
        final FileText fileText = new FileText(new File("fileName"), Arrays.asList("1", "2"));

        assertWithMessage("Invalid line breaks")
                .that(TestUtil.invokeMethod(fileText, "findLineBreaks", int[].class))
                .isEqualTo(new int[] {0, 2, 4});

        final FileText fileText2 = new FileText(new File("fileName"), Arrays.asList("1", "2"));
        TestUtil.setInternalState(fileText2, "fullText", "1\n2");

        assertWithMessage("Invalid line breaks")
                .that(TestUtil.invokeMethod(fileText2, "findLineBreaks", int[].class))
                .isEqualTo(new int[] {0, 2, 3});
    }

    /**
     * Reflection is the only way to test that a field is cached since we can't
     * access the field directly or receive notice when the field is initialized.
     *
     * @throws Exception if there is an error.
     */
    @Test
    public void testFindLineBreaksCache() throws Exception {
        final FileText fileText = new FileText(new File("fileName"), Collections.emptyList());
        final int[] lineBreaks = {5};
        TestUtil.setInternalState(fileText, "lineBreaks", lineBreaks);
        // produces NPE if used
        TestUtil.setInternalState(fileText, "fullText", null);

        assertWithMessage("Invalid line breaks")
                .that(TestUtil.invokeMethod(fileText, "findLineBreaks", int[].class))
                .isEqualTo(lineBreaks);
    }

    /**
     * Verifies that a copied text keeps its charset. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testCharsetAfterCopyConstructor() throws IOException {
        final Charset charset = StandardCharsets.ISO_8859_1;
        final String filepath = getPath("InputFileTextImportControl.xml");
        final FileText fileText = new FileText(new File(filepath), charset.name());
        final FileText copy = new FileText(fileText);
        assertWithMessage("Should not be null")
                .that(copy.getCharset()).isNotNull();
    }

}
