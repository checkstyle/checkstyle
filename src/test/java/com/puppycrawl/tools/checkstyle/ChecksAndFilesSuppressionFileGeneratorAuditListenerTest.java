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

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractAutomaticBean.OutputStreamOptions;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.blocks.LeftCurlyCheck;
import com.puppycrawl.tools.checkstyle.internal.utils.CloseAndFlushTestByteArrayOutputStream;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class ChecksAndFilesSuppressionFileGeneratorAuditListenerTest
        extends AbstractModuleTestSupport {

    /** OS specific line separator. */
    private static final String EOL = System.lineSeparator();

    private static final String SUPPRESSION_XML_HEADER =
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE suppressions PUBLIC
                "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                "https://checkstyle.org/dtds/suppressions_1_2.dtd">
            """.replace("\n", EOL);

    private static final Violation FIRST_MESSAGE = createViolation(3, 51,
            TokenTypes.LCURLY, null, LeftCurlyCheck.class);

    private final CloseAndFlushTestByteArrayOutputStream outStream =
            new CloseAndFlushTestByteArrayOutputStream();

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/"
                + "checksandfilessuppressionfilegeneratorauditlistener";
    }

    private static Violation createViolation(int lineNumber,
                        int columnNumber, int tokenType,
                        String moduleId,
                        Class<?> sourceClass) {

        return new Violation(lineNumber, columnNumber, tokenType,
            "messages.properties", null, null,
            SeverityLevel.ERROR, moduleId, sourceClass, null);
    }

    /**
     * Verifies the fileStarted method separately to give empty output
     * which is not possible to get from the CLI run test.
     */
    @Test
    public void testFileStarted() {
        final OutputStream out = new ByteArrayOutputStream();
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(
                        out, OutputStreamOptions.CLOSE);
        final AuditEvent ev = new AuditEvent(this, "Test.java", null);
        listener.fileStarted(ev);
        listener.auditFinished(null);
        final String actual = out.toString();
        assertWithMessage("Output should be empty")
            .that(actual)
            .isEmpty();
    }

    /**
     * Verifies the fileFinished method separately to give empty output.
     */
    @Test
    public void testFileFinished() {
        final OutputStream out = new ByteArrayOutputStream();
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(out,
                        OutputStreamOptions.CLOSE);
        final AuditEvent ev = new AuditEvent(this, "Test.java", null);
        listener.fileFinished(ev);
        listener.auditFinished(null);
        final String actual = out.toString();
        assertWithMessage("Output should be empty")
            .that(actual)
            .isEmpty();
    }

    /**
     * Verifies the addException method.
     *
     * @throws UnsupportedOperationException this method is not supported
     *     in {@link ChecksAndFilesSuppressionFileGeneratorAuditListener}.
     */
    @Test
    public void testAddException() {
        final OutputStream out = new ByteArrayOutputStream();
        final ChecksAndFilesSuppressionFileGeneratorAuditListener logger =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(out,
                        OutputStreamOptions.CLOSE);
        logger.auditStarted(null);
        final Violation violation =
                new Violation(1, 1,
                        "messages.properties", null, null, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "Test.java", violation);

        final UnsupportedOperationException exception =
            getExpectedThrowable(UnsupportedOperationException.class,
                () -> logger.addException(ev, null));
        assertWithMessage("Invalid exception message")
            .that(exception.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the close count through {@link CloseAndFlushTestByteArrayOutputStream}
     * which is not supported by OutputStreams uses in 'Main.java'.
     */
    @Test
    public void testCloseStream() {
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(outStream,
                OutputStreamOptions.CLOSE);
        listener.finishLocalSetup();
        listener.auditStarted(null);
        listener.auditFinished(null);

        assertWithMessage("Invalid close count")
            .that(outStream.getCloseCount())
            .isEqualTo(1);
    }

    /**
     * Verifies the close count through {@link CloseAndFlushTestByteArrayOutputStream}.
     */
    @Test
    public void testNoCloseStream() {
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(outStream,
                        OutputStreamOptions.NONE);
        listener.finishLocalSetup();
        listener.auditStarted(null);
        listener.auditFinished(null);

        assertWithMessage("Invalid close count")
            .that(outStream.getCloseCount())
            .isEqualTo(0);
    }

    @Test
    public void testCorrectOne() throws Exception {
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(outStream,
                        OutputStreamOptions.CLOSE);

        verifyWithInlineConfigParserAndLogger(
                getPath("InputChecksAndFilesSuppressionFileGeneratorAuditListener.java"),
                getPath("ExpectedChecksAndFilesSuppressionFileGeneratorAuditListenerOne.xml"),
                listener,
                outStream);

        assertWithMessage("Output stream flush count")
            .that(outStream.getFlushCount())
            .isEqualTo(TestUtil.adjustFlushCountForOutputStreamClose(1));
        assertWithMessage("Output stream close count")
            .that(outStream.getCloseCount())
            .isEqualTo(1);
    }

    @Test
    public void testCorrectTwo() throws Exception {
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(outStream,
                        OutputStreamOptions.CLOSE);

        verifyWithInlineConfigParserAndLogger(
                getPath("InputChecksAndFilesSuppressionFileGeneratorAuditListenerTwo.java"),
                getPath("ExpectedChecksAndFilesSuppressionFileGeneratorAuditListenerTwo.xml"),
                listener,
                outStream);

        assertWithMessage("Output stream flush count")
            .that(outStream.getFlushCount())
            .isEqualTo(TestUtil.adjustFlushCountForOutputStreamClose(1));
        assertWithMessage("Output stream close count")
            .that(outStream.getCloseCount())
            .isEqualTo(1);
    }

    /**
     * Verifies XML escaping of {@code &} in the generated {@code files} value.
     * The name only travels on the audit event and is never read from disk,
     * and {@code &} is not a valid Java identifier character for a compilable input class.
     */
    @Test
    public void testFileNameWithXmlSpecialCharacter() throws Exception {
        final AuditEvent event = createAuditEvent(
                "Input&SuppressionFileGenerator.java", FIRST_MESSAGE);

        final String suppressionXml =
                """
                <suppressions>
                  <suppress
                      files="Input&amp;SuppressionFileGenerator\\.java"
                      checks="LeftCurlyCheck"/>
                </suppressions>
                """.replace("\n", EOL);

        verifyOutput(SUPPRESSION_XML_HEADER + suppressionXml, event);
    }

    /**
     * Verifies the generated {@code files} value for a name that holds a regex
     * metacharacter. The name only travels on the audit event and is never read from
     * disk, so there is no input file for a verify method to validate.
     */
    @Test
    public void testFileNameWithRegexSpecialCharacter() throws Exception {
        final AuditEvent event = createAuditEvent(
                "Input+SuppressionFileGenerator.java", FIRST_MESSAGE);

        final String suppressionXml =
                """
                <suppressions>
                  <suppress
                      files="Input\\+SuppressionFileGenerator\\.java"
                      checks="LeftCurlyCheck"/>
                </suppressions>
                """.replace("\n", EOL);

        verifyOutput(SUPPRESSION_XML_HEADER + suppressionXml, event);
    }

    /**
     * Verifies that an audit event whose path has no file name component (such as {@code "/"})
     * writes no {@code <suppress>} entry. A verify method requires a regular input file path,
     * which always has a non-null file name.
     */
    @Test
    public void testFileNameNullCase() {
        final AuditEvent event1 = new AuditEvent(this, "/", FIRST_MESSAGE);

        final String suppressionXml =
                """
                <suppressions>
                </suppressions>
                """.replace("\n", EOL);

        verifyOutput(SUPPRESSION_XML_HEADER + suppressionXml, event1);
    }

    /**
     * Verifies the finishLocalSetup method separately to give empty output.
     */
    @Test
    public void testFinishLocalSetup() {
        final OutputStream out = new ByteArrayOutputStream();
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                new ChecksAndFilesSuppressionFileGeneratorAuditListener(out,
                        OutputStreamOptions.CLOSE);

        listener.finishLocalSetup();
        listener.auditStarted(null);
        listener.auditFinished(null);
        final String actual = out.toString();
        assertWithMessage("Output should be empty")
            .that(actual)
            .isEmpty();
    }

    /**
     * Verifies constructor rejection of a {@code null} {@code OutputStreamOptions} argument
     * before any {@link Checker} or input file is involved.
     */
    @Test
    public void testNullOutputStreamOptions() {
        final OutputStream out = new ByteArrayOutputStream();
        final IllegalArgumentException exception =
            getExpectedThrowable(IllegalArgumentException.class,
                () -> new ChecksAndFilesSuppressionFileGeneratorAuditListener(out, null));
        assertWithMessage("Invalid error message")
                .that(exception.getMessage())
                .isEqualTo("Parameter outputStreamOptions can not be null. Use CLOSE or NONE.");
    }

    private AuditEvent createAuditEvent(String fileName, Violation violation) throws Exception {
        return new AuditEvent(this,
                getPath(fileName), violation);
    }

    private void verifyOutput(String expected, AuditEvent... events) {
        final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
            new ChecksAndFilesSuppressionFileGeneratorAuditListener(outStream,
                OutputStreamOptions.CLOSE);

        for (AuditEvent event : events) {
            listener.addError(event);
        }

        listener.auditFinished(null);

        assertWithMessage("Output stream flush count")
            .that(outStream.getFlushCount())
            .isEqualTo(TestUtil.adjustFlushCountForOutputStreamClose(1));
        assertWithMessage("Output stream close count")
            .that(outStream.getCloseCount())
            .isEqualTo(1);

        final String actual = outStream.toString(StandardCharsets.UTF_8);
        assertWithMessage("Invalid suppressions file content")
            .that(actual)
            .isEqualTo(expected);
    }

}
