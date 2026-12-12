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
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.puppycrawl.tools.checkstyle.AbstractAutomaticBean.OutputStreamOptions;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.blocks.LeftCurlyCheck;
import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocVariableCheck;
import com.puppycrawl.tools.checkstyle.checks.whitespace.MethodParamPadCheck;
import com.puppycrawl.tools.checkstyle.filters.SuppressionsLoader;
import com.puppycrawl.tools.checkstyle.internal.utils.CloseAndFlushTestByteArrayOutputStream;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class ChecksAndFilesSuppressionFileGeneratorAuditListenerTest {

    /** OS specific line separator. */
    private static final String EOL = System.lineSeparator();

    private static final String SUPPRESSION_XML_HEADER =
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE suppressions PUBLIC
                "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                "https://checkstyle.org/dtds/suppressions_1_2.dtd">
            """.replace("\n", EOL);

    /** Suppressions file content when no suppressions are generated. */
    private static final String EMPTY_SUPPRESSIONS =
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE suppressions PUBLIC
                "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                "https://checkstyle.org/dtds/suppressions_1_2.dtd">
            <suppressions>
            </suppressions>
            """.replace("\n", EOL);

    private static final Violation FIRST_MESSAGE = createViolation(3, 51,
            TokenTypes.LCURLY, null, LeftCurlyCheck.class);

    private static final Violation SECOND_MESSAGE = createViolation(5, 5,
            TokenTypes.VARIABLE_DEF, "JavadocModuleId", JavadocVariableCheck.class);

    private static final Violation THIRD_MESSAGE = createViolation(7, 5,
            TokenTypes.METHOD_DEF, "MyModule", MethodParamPadCheck.class);

    private final CloseAndFlushTestByteArrayOutputStream outStream =
            new CloseAndFlushTestByteArrayOutputStream();

    private static Violation createViolation(int lineNumber,
                        int columnNumber, int tokenType,
                        String moduleId,
                        Class<?> sourceClass) {

        return new Violation(lineNumber, columnNumber, tokenType,
            "messages.properties", null, null,
            SeverityLevel.ERROR, moduleId, sourceClass, null);
    }

    /**
     * Verifies the fileStarted method separately to give an empty suppressions file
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
        assertWithMessage("Output should be an empty suppressions file")
            .that(actual)
            .isEqualTo(EMPTY_SUPPRESSIONS);
    }

    /**
     * Verifies the fileFinished method separately to give an empty suppressions file.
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
        assertWithMessage("Output should be an empty suppressions file")
            .that(actual)
            .isEqualTo(EMPTY_SUPPRESSIONS);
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
    public void testCorrectOne() {
        final AuditEvent event1 = createAuditEvent(
                "InputChecksAndFilesSuppressionFileGeneratorAuditListener.java", FIRST_MESSAGE);
        final AuditEvent event2 = createAuditEvent(
                "InputChecksAndFilesSuppressionFileGeneratorAuditListener.java", SECOND_MESSAGE);

        final String suppressionXml =
                """
                <suppressions>
                  <suppress
                      files="InputChecksAndFilesSuppressionFileGeneratorAuditListener.java"
                      checks="LeftCurlyCheck"/>
                  <suppress
                      files="InputChecksAndFilesSuppressionFileGeneratorAuditListener.java"
                      id="JavadocModuleId"/>
                </suppressions>
                """.replace("\n", EOL);

        verifyOutput(SUPPRESSION_XML_HEADER + suppressionXml, event1, event2);
    }

    @Test
    public void testCorrectTwo() {
        final AuditEvent event1 = createAuditEvent(
                "InputChecksAndFilesSuppressionFileGeneratorAuditListener.java",
                5, 5, JavadocVariableCheck.class);

        final AuditEvent event2 = createAuditEvent(
                "InputChecksAndFilesSuppressionFileGeneratorAuditListener.java", THIRD_MESSAGE);

        final String suppressionXml =
                """
                <suppressions>
                  <suppress
                      files="InputChecksAndFilesSuppressionFileGeneratorAuditListener.java"
                      checks="JavadocVariableCheck"/>
                  <suppress
                      files="InputChecksAndFilesSuppressionFileGeneratorAuditListener.java"
                      id="MyModule"/>
                </suppressions>
                """.replace("\n", EOL);

        verifyOutput(SUPPRESSION_XML_HEADER + suppressionXml, event1, event2);
    }

    @Test
    public void testFileNameWithXmlSpecialCharacter() {
        final AuditEvent event = createAuditEvent(
                "Input&SuppressionFileGenerator.java", FIRST_MESSAGE);

        final String suppressionXml =
                """
                <suppressions>
                  <suppress
                      files="Input&amp;SuppressionFileGenerator.java"
                      checks="LeftCurlyCheck"/>
                </suppressions>
                """.replace("\n", EOL);

        verifyOutput(SUPPRESSION_XML_HEADER + suppressionXml, event);
    }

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
     * Verifies that the output of a run without violations is a suppressions file that can be
     * loaded. A verify method is not used, as it checks the report and not the generated file.
     */
    @Test
    public void testNoViolationsOutputIsLoadable(@TempDir Path tempDir) throws Exception {
        final Path suppressionsFile = tempDir.resolve("suppressions.xml");
        try (OutputStream out = Files.newOutputStream(suppressionsFile)) {
            final ChecksAndFilesSuppressionFileGeneratorAuditListener listener =
                    new ChecksAndFilesSuppressionFileGeneratorAuditListener(
                            out, OutputStreamOptions.NONE);
            listener.auditStarted(null);
            listener.auditFinished(null);
        }

        assertWithMessage("Generated suppressions file should have no suppressions")
            .that(SuppressionsLoader.loadSuppressions(suppressionsFile.toString()).getFilters())
            .isEmpty();
    }

    /**
     * Verifies the finishLocalSetup method separately to give an empty suppressions file.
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
        assertWithMessage("Output should be an empty suppressions file")
            .that(actual)
            .isEqualTo(EMPTY_SUPPRESSIONS);
    }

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

    private AuditEvent createAuditEvent(String fileName, Violation violation) {
        return new AuditEvent(this,
                getPath(fileName), violation);
    }

    private AuditEvent createAuditEvent(String fileName, int lineNumber, int columnNumber,
                                        Class<?> sourceClass) {
        final Violation violation =
                new Violation(lineNumber, columnNumber, "messages.properties", null,
                        null, null, sourceClass, null);

        return new AuditEvent(this,
                getPath(fileName), violation);
    }

    private static String getPath(String filename) {
        return "src/test/resources/com/puppycrawl/tools/checkstyle/"
                + "checksandfilessuppressionfilegeneratorauditlistener/"
                + filename;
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
