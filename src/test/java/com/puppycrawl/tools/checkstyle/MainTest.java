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
import static com.puppycrawl.tools.checkstyle.AbstractPathTestSupport.addEndOfLine;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Serial;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.itsallcode.io.Capturable;
import org.itsallcode.junit.sysextensions.SystemErrGuard;
import org.itsallcode.junit.sysextensions.SystemErrGuard.SysErr;
import org.itsallcode.junit.sysextensions.SystemOutGuard;
import org.itsallcode.junit.sysextensions.SystemOutGuard.SysOut;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junitpioneer.jupiter.DefaultLocale;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.puppycrawl.tools.checkstyle.AbstractAutomaticBean.OutputStreamOptions;
import com.puppycrawl.tools.checkstyle.api.AuditListener;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.internal.testmodules.TestRootModuleChecker;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.ChainedPropertyUtil;

@DefaultLocale("en")
@ExtendWith({SystemErrGuard.class, SystemOutGuard.class})
@SetSystemProperty(key = "picocli.ansi", value = "false")
public class MainTest {

    private static final String EOL = System.lineSeparator();

    private static final String SHORT_USAGE = denormalizeLineEnding(
            """
            Usage: checkstyle [OPTIONS]... file(s) or folder(s) ...
            Try 'checkstyle --help' for more information.
            """);

    private static final String USAGE = denormalizeLineEnding(
            """
            Usage: checkstyle [-dEgGhjJtTV] [-b=<xpath>] [-c=<configurationFile>] \
            [-f=<format>]
                              [-o=<outputPath>] [-p=<propertiesFile>] \
            [-s=<suppressionLineColumnNumber>]
                              [-w=<tabWidth>] [-e=<exclude>]... [-x=<excludeRegex>]... \
            <files or folders>...
            Checkstyle verifies that the specified source code files adhere to the\
             specified rules. By default,
            violations are reported to standard out in plain format. Checkstyle requires\
             a configuration XML
            file that configures the checks to apply.
                  <files or folders>... One or more source files to verify
              -b, --branch-matching-xpath=<xpath>
                                        Shows Abstract Syntax Tree(AST) branches that\
             match given XPath query.
              -c=<configurationFile>    Specifies the location of the file that defines\
             the configuration
                                          modules. The location can either be a\
             filesystem location, or a name
                                          passed to the ClassLoader.getResource()\
             method.
              -d, --debug               Prints all debug logging of CheckStyle utility.
              -e, --exclude=<exclude>   Directory/file to exclude from CheckStyle. The\
             path can be the full,
                                          absolute path, or relative to the current\
             path. Multiple excludes are
                                          allowed.
              -E, --executeIgnoredModules
                                        Allows ignored modules to be run.
              -f=<format>               Specifies the output format. Valid values: \
            xml, sarif, plain for
                                          XMLLogger, SarifLogger, and \
            DefaultLogger respectively. Defaults to
                                          plain.
              -g, --generate-xpath-suppression
                                        Generates an output xpath suppression XML to use\
             to suppress all
                                          violations from user's config. Instead of\
             printing every violation,
                                          all violations will be caught and single\
             suppressions xml file will
                                          be printed out. Used only with -c option. Output\
             location can be
                                          specified with -o option.
              -G, --generate-checks-and-files-suppression
                                        Generates an output suppression XML that will\
             have suppress elements
                                          with "checks" and "files" attributes only to\
             use to suppress all
                                          violations from user's config. Instead of\
             printing every violation,
                                          all violations will be caught and single\
             suppressions xml file will
                                          be printed out. Used only with -c option. Output\
             location can be
                                          specified with -o option.
              -h, --help                Show this help message and exit.
              -j, --javadocTree         This option is used to print the Parse Tree of\
             the Javadoc comment. The
                                          file has to contain only Javadoc comment\
             content excluding '/**' and
                                          '*/' at the beginning and at the end\
             respectively. It can only be
                                          used on a single file and cannot be\
             combined with other options.
              -J, --treeWithJavadoc     This option is used to display the Abstract\
             Syntax Tree (AST) with
                                          Javadoc nodes of the specified file. It can\
             only be used on a single
                                          file and cannot be combined\
             with other options.
              -o=<outputPath>           Sets the output file. Defaults to stdout.
              -p=<propertiesFile>       Sets the property files to load.
              -s=<suppressionLineColumnNumber>
                                        Prints xpath suppressions at the file's line and\
             column position.
                                          Argument is the line and column number\
             (separated by a : ) in the
                                          file that the suppression should be generated\
             for. The option cannot
                                          be used with other options and requires exactly\
             one file to run on to
                                          be specified. Note that the generated result\
             will have few queries,
                                          joined by pipe(|). Together they will match all\
             AST nodes on
                                          specified line and column. You need to choose\
             only one and recheck
                                          that it works. Usage of all of them is also ok,\
             but might result in
                                          undesirable matching and suppress other\
             issues.
              -t, --tree                This option is used to display the Abstract\
             Syntax Tree (AST) without
                                          any comments of the specified file. It can\
             only be used on a single
                                          file and cannot be combined with\
             other options.
              -T, --treeWithComments    This option is used to display the Abstract\
             Syntax Tree (AST) with
                                          comment nodes excluding Javadoc of the\
             specified file. It can only be
                                          used on a single file and cannot be combined\
             with other options.
              -V, --version             Print version information and exit.
              -w, --tabWidth=<tabWidth> Sets the length of the tab character. Used only\
             with -s option. Default
                                          value is 8.
              -x, --exclude-regexp=<excludeRegex>
                                        Directory/file pattern to exclude from CheckStyle.\
             Multiple excludes
                                          are allowed.
            """);

    private static final Logger LOG = Logger.getLogger(MainTest.class.getName()).getParent();
    private static final Handler[] HANDLERS = LOG.getHandlers();
    private static final Level ORIGINAL_LOG_LEVEL = LOG.getLevel();

    @TempDir
    public File temporaryFolder;

    private final LocalizedMessage auditStartMessage = new LocalizedMessage(
            Definitions.CHECKSTYLE_BUNDLE, getClass(),
            "DefaultLogger.auditStarted");

    private final LocalizedMessage auditFinishMessage = new LocalizedMessage(
            Definitions.CHECKSTYLE_BUNDLE, getClass(),
            "DefaultLogger.auditFinished");

    private final String noViolationsOutput = auditStartMessage.getMessage() + EOL
                    + auditFinishMessage.getMessage() + EOL;

    private static String getPath(String filename) {
        return "src/test/resources/com/puppycrawl/tools/checkstyle/main/" + filename;
    }

    private static String getNonCompilablePath(String filename) {
        return "src/test/resources-noncompilable/com/puppycrawl/tools/checkstyle/main/" + filename;
    }

    private static String getFilePath(String filename) throws IOException {
        return new File(getPath(filename)).getCanonicalPath();
    }

    /**
     * Configures the environment for each test.
     * <ul>
     * <li>Restore original logging level and HANDLERS to prevent bleeding into other tests;</li>
     * <li>Turn off colors for picocli to not conflict with tests if they are auto turned on.</li>
     * <li>Start output capture for {@link System#err} and {@link System#out}</li>
     * </ul>
     *
     * @param systemErr wrapper for {@code System.err}
     * @param systemOut wrapper for {@code System.out}
     */
    @BeforeEach
    public void setUp(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        systemErr.captureMuted();
        systemOut.captureMuted();

        LOG.setLevel(ORIGINAL_LOG_LEVEL);

        for (Handler handler : LOG.getHandlers()) {
            boolean found = false;

            for (Handler savedHandler : HANDLERS) {
                if (Objects.equals(handler, savedHandler)) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                LOG.removeHandler(handler);
            }
        }
    }

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(Main.class))
                .isTrue();
    }

    /**
     * Verifies the version print case of the command line interface. A verify method is not used,
     * as the command line is run directly and its output and exit code are compared instead of
     * violations.
     */
    @Test
    public void testVersionPrint(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-V");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Checkstyle version: null" + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the usage help print case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testUsageHelpPrint(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-h");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(USAGE);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the wrong argument case of the command line interface. A verify method is not used,
     * as the command line is run directly and its output and exit code are compared instead of
     * violations.
     */
    @Test
    public void testWrongArgument(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        // need to specify a file:
        // <files> is defined as a required positional param;
        // picocli verifies required parameters before checking unknown options
        assertMainReturnCode(-1, "-q", "file");
        final String usage = "Unknown option: '-q'" + EOL + SHORT_USAGE;
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(usage);
    }

    /**
     * Verifies the wrong argument missing files case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testWrongArgumentMissingFiles(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-q");
        // files is defined as a required positional param;
        // picocli verifies required parameters before checking unknown options
        final String usage = "Missing required parameter: '<files or folders>'" + EOL + SHORT_USAGE;
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(usage);
    }

    /**
     * Verifies the no config specified case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testNoConfigSpecified(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Must specify a config XML file." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the non existent target file case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testNonExistentTargetFile(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-c", "/google_checks.xml", "NonExistentFile.java");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Files to process must be specified, found 0." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the existing target file but without read access case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testExistingTargetFileButWithoutReadAccess(
            @SysErr Capturable systemErr, @SysOut Capturable systemOut)
                    throws IOException {
        final File file = Files.createTempFile(temporaryFolder.toPath(),
                "testExistingTargetFileButWithoutReadAccess", null).toFile();
        // skip execution if file is still readable, it is possible on some Windows machines
        // see https://github.com/checkstyle/checkstyle/issues/7032 for details
        assumeTrue(file.setReadable(false), "file is still readable");

        final String canonicalPath = file.getCanonicalPath();
        assertMainReturnCode(-1, "-c", "/google_checks.xml", canonicalPath);
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Files to process must be specified, found 0." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the custom severity variable for google config case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testCustomSeverityVariableForGoogleConfig(@SysOut Capturable systemOut) {
        assertMainReturnCode(1, "-c", "/google_checks.xml",
                "-p", getPath("InputMainCustomSeverityForGoogleConfig.properties"),
                getPath("InputMainCustomSeverityForGoogleConfig.java"));

        final String expectedOutputStart = addEndOfLine(auditStartMessage.getMessage())
            + "[ERROR] ";
        final String expectedOutputEnd = addEndOfLine(
                "InputMainCustomSeverityForGoogleConfig.java:3:1:"
                    + " Missing a Javadoc comment for 'InputMainCustomSeverityForGoogleConfig'."
                    + " [MissingJavadocType]",
                auditFinishMessage.getMessage());
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .startsWith(expectedOutputStart);
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .endsWith(expectedOutputEnd);
    }

    /**
     * Verifies the default severity variable for google config case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testDefaultSeverityVariableForGoogleConfig(@SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", "/google_checks.xml",
                getPath("InputMainCustomSeverityForGoogleConfig.java"));

        final String expectedOutputStart = addEndOfLine(auditStartMessage.getMessage())
                + "[WARN] ";
        final String expectedOutputEnd = addEndOfLine(
                "InputMainCustomSeverityForGoogleConfig.java:3:1:"
                        + " Missing a Javadoc comment for"
                        + " 'InputMainCustomSeverityForGoogleConfig'. [MissingJavadocType]",
                auditFinishMessage.getMessage());
        assertWithMessage("Unexpected output log")
                .that(systemOut.getCapturedData())
                .startsWith(expectedOutputStart);
        assertWithMessage("Unexpected output log")
                .that(systemOut.getCapturedData())
                .endsWith(expectedOutputEnd);
    }

    /**
     * Verifies the non existent config file case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testNonExistentConfigFile(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-c", "src/main/resources/non_existent_config.xml",
                    getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine("Could not find config XML file "
                    + "'src/main/resources/non_existent_config.xml'."));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the non existent output format case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testNonExistentOutputFormat(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-c", "/google_checks.xml", "-f", "xmlp",
                getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("Invalid value for option '-f': expected one of [XML, SARIF, PLAIN]"
                    + " (case-insensitive) but was 'xmlp'" + EOL + SHORT_USAGE);
    }

    /**
     * Verifies the non existent class case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testNonExistentClass(@SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-non-existent-classname.xml"),
                    getPath("InputMain.java"));
        final String cause = "com.puppycrawl.tools.checkstyle.api.CheckstyleException:"
                + " cannot initialize module TreeWalker" + EOL;
        final String nestedCause = "Caused by: com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: cannot initialize module NonExistentClass" + EOL;
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .startsWith(cause);
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .contains(nestedCause);
    }

    /**
     * Verifies the existing target file case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testExistingTargetFile(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname.xml"),
                getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the existing target file xml output case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testExistingTargetFileXmlOutput(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname.xml"), "-f", "xml",
                getPath("InputMain.java"));
        final String expectedPath = getFilePath("InputMain.java");
        final String version = Main.class.getPackage().getImplementationVersion();
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
                "<checkstyle version=\"" + version + "\">",
                "<file name=\"" + expectedPath + "\">",
                "</file>",
                "</checkstyle>"));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * This test method is created only to cover
     * pitest mutation survival at {@code Main#getOutputStreamOptions}.
     * Parameters {@code systemErr} and {@code systemOut} are used to restore
     * the original system streams.
     *
     * @param systemErr the system error stream
     * @param systemOut the system output stream
     */
    @Test
    public void testNonClosedSystemStreams(@SysErr Capturable systemErr,
           @SysOut Capturable systemOut) {
        try (ShouldNotBeClosedStream stream = new ShouldNotBeClosedStream()) {
            System.setOut(stream);
            System.setErr(stream);
            assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname.xml"), "-f", "xml",
                    getPath("InputMain.java"));
            assertWithMessage("stream should not be closed")
                .that(stream.isClosed)
                .isFalse();
            assertWithMessage("System.err should be not used")
                .that(systemErr.getCapturedData())
                .isEmpty();
            assertWithMessage("System.out should be not used")
                .that(systemOut.getCapturedData())
                .isEmpty();
        }
    }

    /**
     * This test method is created only to cover
     * pitest mutation survival at Main#getOutputStreamOptions.
     * No ability to test it by out general tests.
     * It is hard test that inner stream is closed, so pure UT is created to validate result
     * of private method Main.getOutputStreamOptions
     *
     * @throws Exception if there is an error.
     */
    @Test
    public void testGetOutputStreamOptionsMethod() throws Exception {
        final Path path = new File(getPath("InputMain.java")).toPath();
        final OutputStreamOptions option =
                TestUtil.invokeStaticMethod(Main.class, "getOutputStreamOptions",
                        OutputStreamOptions.class, path);
        assertWithMessage("Main.getOutputStreamOptions return CLOSE on not null Path")
                .that(option)
                .isEqualTo(OutputStreamOptions.CLOSE);
    }

    /**
     * Verifies the existing target file plain output case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testExistingTargetFilePlainOutput(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname.xml"), "-f", "plain",
                getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the existing target file with violations case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testExistingTargetFileWithViolations(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname2.xml"),
                getPath("InputMain.java"));
        final Violation invalidPatternMessageMain = new Violation(1,
                "com.puppycrawl.tools.checkstyle.checks.naming.messages",
                "name.invalidPattern", new String[] {"InputMain", "^[a-z0-9]*$"},
                null, getClass(), null);
        final Violation invalidPatternMessageMainInner = new Violation(1,
                "com.puppycrawl.tools.checkstyle.checks.naming.messages",
                "name.invalidPattern", new String[] {"InputMainInner", "^[a-z0-9]*$"},
                null, getClass(), null);
        final String expectedPath = getFilePath("InputMain.java");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                    "[WARN] " + expectedPath + ":3:14: "
                        + invalidPatternMessageMain.getViolation()
                        + " [TypeName]",
                    "[WARN] " + expectedPath + ":5:7: "
                        + invalidPatternMessageMainInner.getViolation()
                        + " [TypeName]",
                    auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the violations by google and xpath suppressions case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testViolationsByGoogleAndXpathSuppressions(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", "/google_checks.xml",
                "-p", getPath("InputMainViolationsForGoogleXpathSuppressions.properties"),
                getPath("InputMainViolationsForGoogle.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(noViolationsOutput);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the violations by google and suppressions case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testViolationsByGoogleAndSuppressions(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", "/google_checks.xml",
                "-p", getPath("InputMainViolationsForGoogleSuppressions.properties"),
                getPath("InputMainViolationsForGoogle.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(noViolationsOutput);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the existing target file with error case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testExistingTargetFileWithError(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws Exception {
        assertMainReturnCode(2, "-c", getPath("InputMainConfig-classname2-error.xml"),
                    getPath("InputMain.java"));
        final Violation errorCounterTwoMessage = new Violation(1,
                Definitions.CHECKSTYLE_BUNDLE, Main.ERROR_COUNTER,
                new String[] {String.valueOf(2)}, null, getClass(), null);
        final Violation invalidPatternMessageMain = new Violation(1,
                "com.puppycrawl.tools.checkstyle.checks.naming.messages",
                "name.invalidPattern", new String[] {"InputMain", "^[a-z0-9]*$"},
                null, getClass(), null);
        final Violation invalidPatternMessageMainInner = new Violation(1,
                "com.puppycrawl.tools.checkstyle.checks.naming.messages",
                "name.invalidPattern", new String[] {"InputMainInner", "^[a-z0-9]*$"},
                null, getClass(), null);
        final String expectedPath = getFilePath("InputMain.java");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                    "[ERROR] " + expectedPath + ":3:14: "
                        + invalidPatternMessageMain.getViolation() + " [TypeName]",
                    "[ERROR] " + expectedPath + ":5:7: "
                        + invalidPatternMessageMainInner.getViolation() + " [TypeName]",
                    auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(addEndOfLine(errorCounterTwoMessage.getViolation()));
    }

    /**
     * Similar test to {@link #testExistingTargetFileWithError}, but for PIT mutation tests:
     * this test fails if the boundary condition is changed from {@code if (exitStatus > 0)}
     * to {@code if (exitStatus > 1)}.
     *
     * @throws Exception should not throw anything
     */
    @Test
    public void testExistingTargetFileWithOneError(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws Exception {
        assertMainReturnCode(1, "-c", getPath("InputMainConfig-classname2-error.xml"),
                    getPath("InputMain1.java"));
        final Violation errorCounterTwoMessage = new Violation(1,
                Definitions.CHECKSTYLE_BUNDLE, Main.ERROR_COUNTER,
                new String[] {String.valueOf(1)}, null, getClass(), null);
        final Violation invalidPatternMessageMain = new Violation(1,
                "com.puppycrawl.tools.checkstyle.checks.naming.messages",
                "name.invalidPattern", new String[] {"InputMain1", "^[a-z0-9]*$"},
                null, getClass(), null);
        final String expectedPath = getFilePath("InputMain1.java");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                    "[ERROR] " + expectedPath + ":3:14: "
                        + invalidPatternMessageMain.getViolation() + " [TypeName]",
                    auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(addEndOfLine(errorCounterTwoMessage.getViolation()));
    }

    /**
     * Verifies the main exit code on256 errors case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testMainExitCodeOn256Errors(@SysErr Capturable systemErr) {
        assertMainReturnCode(255, "-c", getPath("InputMainConfig-magicnumber.xml"),
                getPath("InputMainMagicNumber256Errors.java"));
        final Violation errorCounterMessage = new Violation(1,
                Definitions.CHECKSTYLE_BUNDLE, Main.ERROR_COUNTER,
                new String[] {String.valueOf(256)}, null, getClass(), null);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(addEndOfLine(errorCounterMessage.getViolation()));
    }

    /**
     * Verifies the main exit code on300 errors case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testMainExitCodeOn300Errors(@SysErr Capturable systemErr) {
        assertMainReturnCode(255, "-c", getPath("InputMainConfig-magicnumber.xml"),
                getPath("InputMainMagicNumber300Errors.java"));
        final Violation errorCounterMessage = new Violation(1,
                Definitions.CHECKSTYLE_BUNDLE, Main.ERROR_COUNTER,
                new String[] {String.valueOf(300)}, null, getClass(), null);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(addEndOfLine(errorCounterMessage.getViolation()));
    }

    /**
     * Verifies the existing target file with one error against sun check case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testExistingTargetFileWithOneErrorAgainstSunCheck(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws Exception {
        assertMainReturnCode(1, "-c", "/sun_checks.xml", getPath("InputMain1.java"));
        final Violation errorCounterTwoMessage = new Violation(1,
                Definitions.CHECKSTYLE_BUNDLE, Main.ERROR_COUNTER,
                new String[] {String.valueOf(1)}, null, getClass(), null);
        final Violation message = new Violation(1,
                "com.puppycrawl.tools.checkstyle.checks.javadoc.messages",
                "javadoc.packageInfo", new String[] {},
                null, getClass(), null);
        final String expectedPath = getFilePath("InputMain1.java");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                "[ERROR] " + expectedPath + ":1: " + message.getViolation() + " [JavadocPackage]",
                auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(addEndOfLine(errorCounterTwoMessage.getViolation()));
    }

    /**
     * Verifies the existent target file plain output to non existent file case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testExistentTargetFilePlainOutputToNonExistentFile(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname.xml"), "-f", "plain",
                "-o", temporaryFolder + "/output.txt", getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the existing target file plain output to file case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testExistingTargetFilePlainOutputToFile(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws Exception {
        final String outputFile =
                Files.createTempFile(temporaryFolder.toPath(), "file", ".output").toFile()
                    .getCanonicalPath();
        assertWithMessage("File must exist")
                .that(new File(outputFile).exists())
                .isTrue();
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname.xml"), "-f", "plain",
                "-o", outputFile, getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the create non existent output file case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testCreateNonExistentOutputFile() throws IOException {
        final String outputFile = new File(temporaryFolder, "nonexistent.out").getCanonicalPath();
        assertWithMessage("File must not exist")
                .that(new File(outputFile).exists())
                .isFalse();
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname.xml"), "-f", "plain",
                "-o", outputFile, getPath("InputMain.java"));
        assertWithMessage("File must exist")
                .that(new File(outputFile).exists())
                .isTrue();
    }

    /**
     * Verifies the existing target file plain output properties case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testExistingTargetFilePlainOutputProperties(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname-prop.xml"),
                "-p", getPath("InputMainMycheckstyle.properties"), getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the property file with property chaining case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testPropertyFileWithPropertyChaining(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-classname-prop.xml"),
            "-p", getPath("InputMainPropertyChaining.properties"), getPath("InputMain.java"));

        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(addEndOfLine(auditStartMessage.getMessage(),
                auditFinishMessage.getMessage()));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the property file with property chaining undefined property case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testPropertyFileWithPropertyChainingUndefinedProperty(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-classname-prop.xml"),
                "-p", getPath("InputMainPropertyChainingUndefinedProperty.properties"),
                getPath("InputMain.java"));

        assertWithMessage("Invalid error message")
            .that(systemErr.getCapturedData())
            .contains(ChainedPropertyUtil.UNDEFINED_PROPERTY_MESSAGE);
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the existing target file plain output nonexistent properties case of the command
     * line interface. A verify method is not used, as the command line is run directly and its
     * output and exit code are compared instead of violations.
     */
    @Test
    public void testExistingTargetFilePlainOutputNonexistentProperties(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-c", getPath("InputMainConfig-classname-prop.xml"),
                    "-p", "nonexistent.properties", getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Could not find file 'nonexistent.properties'."
                + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the existing incorrect config file case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testExistingIncorrectConfigFile(@SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-Incorrect.xml"),
                getPath("InputMain.java"));
        final String errorOutput = "com.puppycrawl.tools.checkstyle.api."
            + "CheckstyleException: unable to parse configuration stream - ";
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .startsWith(errorOutput);
    }

    /**
     * Verifies the existing incorrect children in config file case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testExistingIncorrectChildrenInConfigFile(@SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-incorrectChildren.xml"),
                    getPath("InputMain.java"));
        final String errorOutput = "com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: cannot initialize module RegexpSingleline" + EOL;
        final String causeOutput = "Caused by: com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: RegexpSingleline is not allowed as a child in "
                + "RegexpSingleline";
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .startsWith(errorOutput);
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .contains(causeOutput);
    }

    /**
     * Verifies the existing incorrect children in config file2 case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testExistingIncorrectChildrenInConfigFile2(@SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-incorrectChildren2.xml"),
                    getPath("InputMain.java"));
        final String errorOutput = "com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: cannot initialize module TreeWalker" + EOL;
        final String causeOutput = "Caused by: com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: cannot initialize module JavadocMethod" + EOL;
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .startsWith(errorOutput);
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .contains(causeOutput);
    }

    /**
     * Verifies the load properties io exception case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testLoadPropertiesIoException() throws Exception {
        final Class<?> cliOptionsClass = Class.forName(Main.class.getName());
        final ReflectiveOperationException exc =
                getExpectedThrowable(ReflectiveOperationException.class, () -> {
                    TestUtil.invokeVoidStaticMethod(cliOptionsClass,
                            "loadProperties", new File("."));
                }, "Exception was expected");
        assertWithMessage("Invalid error cause")
                .that(exc)
                .hasCauseThat()
                .isInstanceOf(CheckstyleException.class);
        // We do separate validation for message as in Windows
        // disk drive letter appear in message,
        // so we skip that drive letter for compatibility issues
        final Violation loadPropertiesMessage = new Violation(1,
                Definitions.CHECKSTYLE_BUNDLE, Main.LOAD_PROPERTIES_EXCEPTION,
                new String[] {""}, null, getClass(), null);
        final String causeMessage = exc.getCause().getLocalizedMessage();
        final String violation = loadPropertiesMessage.getViolation();
        final boolean samePrefix = causeMessage.substring(0, causeMessage.indexOf(' '))
                .equals(violation
                        .substring(0, violation.indexOf(' ')));
        final boolean sameSuffix =
                causeMessage.substring(causeMessage.lastIndexOf(' '))
                .equals(violation
                        .substring(violation.lastIndexOf(' ')));
        assertWithMessage("Invalid violation")
                .that(samePrefix || sameSuffix)
                .isTrue();
        assertWithMessage("Invalid violation")
                .that(causeMessage)
                .contains(".'");
    }

    /**
     * Verifies the existing directory with violations case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testExistingDirectoryWithViolations(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        // we just reference there all violations
        final String[][] outputValues = {
                {"InputMainComplexityOverflow", "1", "108"},
        };

        final int allowedLength = 106;
        final String msgKey = "maxLen.file";
        final String bundle = "com.puppycrawl.tools.checkstyle.checks.sizes.messages";

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-filelength.xml"),
                getPath(""));
        final String expectedPath = getFilePath("") + File.separator;
        final StringBuilder sb = new StringBuilder(28);
        sb.append(auditStartMessage.getMessage())
                .append(EOL);
        final String format = "[WARN] " + expectedPath + outputValues[0][0] + ".java:"
                + outputValues[0][1] + ": ";
        for (String[] outputValue : outputValues) {
            final String violation = new Violation(1, bundle,
                    msgKey, new Integer[] {Integer.valueOf(outputValue[2]), allowedLength},
                    null, getClass(), null).getViolation();
            final String line = format + violation + " [FileLength]";
            sb.append(line).append(EOL);
        }
        sb.append(auditFinishMessage.getMessage())
                .append(EOL);
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(sb.toString());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Test doesn't need to be serialized.
     *
     * @noinspection SerializableInnerClassWithNonSerializableOuterClass
     * @noinspectionreason SerializableInnerClassWithNonSerializableOuterClass - mocked file
     *      for test does not require serialization
     */
    @Test
    public void testListFilesNotFile() throws Exception {
        final File fileMock = new File("") {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            public boolean canRead() {
                return true;
            }

            @Override
            public boolean isDirectory() {
                return false;
            }

            @Override
            public boolean isFile() {
                return false;
            }
        };

        final List<File> result = TestUtil.invokeStaticMethodList(Main.class, "listFiles",
                fileMock, new ArrayList<>());
        assertWithMessage("Invalid result size")
            .that(result)
            .isEmpty();
    }

    /**
     * Test doesn't need to be serialized.
     *
     * @noinspection SerializableInnerClassWithNonSerializableOuterClass
     * @noinspectionreason SerializableInnerClassWithNonSerializableOuterClass - mocked file
     *      for test does not require serialization
     */
    @Test
    public void testListFilesDirectoryWithNull() throws Exception {
        final File[] nullResult = null;
        final File fileMock = new File("") {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            public boolean canRead() {
                return true;
            }

            @Override
            public boolean isDirectory() {
                return true;
            }

            @Override
            public File[] listFiles() {
                return nullResult;
            }
        };

        final List<File> result = TestUtil.invokeStaticMethodList(Main.class, "listFiles",
                fileMock, new ArrayList<>());
        assertWithMessage("Invalid result size")
            .that(result)
            .isEmpty();
    }

    /**
     * Verifies the file reference during exception case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testFileReferenceDuringException(@SysErr Capturable systemErr) {
        // We put xml as source to cause parse exception
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-classname.xml"),
                    getNonCompilablePath("InputMainIncorrectClass.java"));
        final String exceptionMessage = addEndOfLine("com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: Exception was thrown while processing "
                + new File(getNonCompilablePath("InputMainIncorrectClass.java")).getPath());
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .contains(exceptionMessage);
    }

    /**
     * Verifies the remove lexer default error listener case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testRemoveLexerDefaultErrorListener(@SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-t", getNonCompilablePath("InputMainIncorrectClass.java"));

        assertWithMessage("First line of exception message should not contain lexer error.")
            .that(systemErr.getCapturedData().startsWith("line 2:2 token recognition error"))
                .isFalse();
    }

    /**
     * Verifies the remove parser default error listener case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testRemoveParserDefaultErrorListener(@SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-t", getNonCompilablePath("InputMainIncorrectClass.java"));
        final String capturedData = systemErr.getCapturedData();

        assertWithMessage("First line of exception message should not contain parser error.")
            .that(capturedData.startsWith("line 2:0 no viable alternative"))
                .isFalse();
        assertWithMessage("Second line of exception message should not contain parser error.")
            .that(capturedData.startsWith("line 2:0 no viable alternative",
                    capturedData.indexOf('\n') + 1))
                .isFalse();
    }

    /**
     * Verifies the print tree on more than one file case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testPrintTreeOnMoreThanOneFile(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-t", getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Printing AST is allowed for only one file." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print tree option case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testPrintTreeOption(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "|--PACKAGE_DEF -> package [1:1]",
            "|   |--ANNOTATIONS -> ANNOTATIONS [1:40]",
            "|   |--DOT -> . [1:40]",
            "|   |   |--DOT -> . [1:29]",
            "|   |   |   |--DOT -> . [1:23]",
            "|   |   |   |   |--DOT -> . [1:12]",
            "|   |   |   |   |   |--IDENT -> com [1:9]",
            "|   |   |   |   |   `--IDENT -> puppycrawl [1:13]",
            "|   |   |   |   `--IDENT -> tools [1:24]",
            "|   |   |   `--IDENT -> checkstyle [1:30]",
            "|   |   `--IDENT -> main [1:41]",
            "|   `--SEMI -> ; [1:45]",
            "|--CLASS_DEF -> CLASS_DEF [3:1]",
            "|   |--MODIFIERS -> MODIFIERS [3:1]",
            "|   |   `--LITERAL_PUBLIC -> public [3:1]",
            "|   |--LITERAL_CLASS -> class [3:8]",
            "|   |--IDENT -> InputMain [3:14]",
            "|   `--OBJBLOCK -> OBJBLOCK [3:24]",
            "|       |--LCURLY -> { [3:24]",
            "|       `--RCURLY -> } [4:1]",
            "`--CLASS_DEF -> CLASS_DEF [5:1]",
            "    |--MODIFIERS -> MODIFIERS [5:1]",
            "    |--LITERAL_CLASS -> class [5:1]",
            "    |--IDENT -> InputMainInner [5:7]",
            "    `--OBJBLOCK -> OBJBLOCK [5:22]",
            "        |--LCURLY -> { [5:22]",
            "        `--RCURLY -> } [6:1]");

        assertMainReturnCode(0, "-t", getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print xpath option case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testPrintXpathOption(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "|--CLASS_DEF -> CLASS_DEF [3:1]",
            "|   `--OBJBLOCK -> OBJBLOCK [3:29]",
            "|       |--METHOD_DEF -> METHOD_DEF [4:5]",
            "|       |   `--SLIST -> { [4:21]",
            "|       |       |--VARIABLE_DEF -> VARIABLE_DEF [5:9]",
            "|       |       |   |--IDENT -> a [5:13]");
        assertMainReturnCode(0, "-b",
                "/COMPILATION_UNIT/CLASS_DEF//METHOD_DEF[./IDENT[@text='methodOne']]"
                        + "//VARIABLE_DEF/IDENT",
                getPath("InputMainXPath.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the cli tree and suppression consistency case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testCliTreeAndSuppressionConsistency(@SysOut Capturable systemOut) {
        final String filePath = getPath("InputMain.java");

        assertMainReturnCode(0, "-t", filePath);

        final String treeOutput = systemOut.getCapturedData();

        final Pattern pattern = Pattern.compile("(\\w+) -> .*?\\[(\\d+:\\d+)]");
        final Matcher matcher = pattern.matcher(treeOutput);

        boolean foundAtLeastOne = false;
        while (matcher.find()) {
            foundAtLeastOne = true;
            final String tokenName = matcher.group(1);

            if (!"COMPILATION_UNIT".equals(tokenName)) {
                final String coordinates = matcher.group(2);

                final int previousLength = systemOut.getCapturedData().length();

                assertMainReturnCode(0, "-s", coordinates, filePath);

                final String allOutput = systemOut.getCapturedData();
                final String newOutput = allOutput.substring(previousLength);

                assertWithMessage("CLI -s should return XPath ending in /%s for coordinates %s",
                        tokenName, coordinates)
                        .that(newOutput)
                        .contains("/" + tokenName);
            }
        }

        assertWithMessage("Should have found at least one token in -t output")
                .that(foundAtLeastOne)
                .isTrue();
    }

    /**
     * Verifies the print xpath comment node case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testPrintXpathCommentNode(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "`--CLASS_DEF -> CLASS_DEF [17:1]",
            "    `--OBJBLOCK -> OBJBLOCK [17:20]",
            "        |--CTOR_DEF -> CTOR_DEF [19:5]",
            "        |   |--BLOCK_COMMENT_BEGIN -> /* [18:5]");
        assertMainReturnCode(0, "-b", "/COMPILATION_UNIT/CLASS_DEF//BLOCK_COMMENT_BEGIN",
                getPath("InputMainXPath.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print xpath node parent null case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testPrintXpathNodeParentNull(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = addEndOfLine("COMPILATION_UNIT -> COMPILATION_UNIT [1:1]");
        assertMainReturnCode(0, "-b", "/COMPILATION_UNIT", getPath("InputMainXPath.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print xpath full option case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testPrintXpathFullOption(
            @SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "|--CLASS_DEF -> CLASS_DEF [3:1]",
            "|   `--OBJBLOCK -> OBJBLOCK [3:29]",
            "|       |--METHOD_DEF -> METHOD_DEF [8:5]",
            "|       |   `--SLIST -> { [8:27]",
            "|       |       |--VARIABLE_DEF -> VARIABLE_DEF [9:9]",
            "|       |       |   |--IDENT -> a [9:13]");
        final String xpath = "/COMPILATION_UNIT/CLASS_DEF//METHOD_DEF[./IDENT[@text='method']]"
                + "//VARIABLE_DEF/IDENT";
        assertMainReturnCode(0, "--branch-matching-xpath", xpath, getPath("InputMainXPath.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print xpath two results case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testPrintXpathTwoResults(
            @SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "|--CLASS_DEF -> CLASS_DEF [12:1]",
            "|   `--OBJBLOCK -> OBJBLOCK [12:11]",
            "|       |--METHOD_DEF -> METHOD_DEF [13:5]",
            "---------",
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "|--CLASS_DEF -> CLASS_DEF [12:1]",
            "|   `--OBJBLOCK -> OBJBLOCK [12:11]",
            "|       |--METHOD_DEF -> METHOD_DEF [14:5]");
        assertMainReturnCode(0, "--branch-matching-xpath",
                "/COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='Two']]//METHOD_DEF",
                getPath("InputMainXPath.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print xpath invalid xpath case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testPrintXpathInvalidXpath(@SysErr Capturable systemErr) throws Exception {
        final String invalidXpath = "\\/COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='Two']]"
                + "//METHOD_DEF";
        final String filePath = getFilePath("InputMainXPath.java");
        assertMainReturnCode(-2, "--branch-matching-xpath", invalidXpath, filePath);
        final String exceptionFirstLine = addEndOfLine("com.puppycrawl.tools.checkstyle.api."
            + "CheckstyleException: Error during evaluation for xpath: " + invalidXpath
            + ", file: " + filePath);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .startsWith(exceptionFirstLine);
    }

    /**
     * Verifies the print tree comments option case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testPrintTreeCommentsOption(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "|--PACKAGE_DEF -> package [1:1]",
            "|   |--ANNOTATIONS -> ANNOTATIONS [1:40]",
            "|   |--DOT -> . [1:40]",
            "|   |   |--DOT -> . [1:29]",
            "|   |   |   |--DOT -> . [1:23]",
            "|   |   |   |   |--DOT -> . [1:12]",
            "|   |   |   |   |   |--IDENT -> com [1:9]",
            "|   |   |   |   |   `--IDENT -> puppycrawl [1:13]",
            "|   |   |   |   `--IDENT -> tools [1:24]",
            "|   |   |   `--IDENT -> checkstyle [1:30]",
            "|   |   `--IDENT -> main [1:41]",
            "|   `--SEMI -> ; [1:45]",
            "|--CLASS_DEF -> CLASS_DEF [3:1]",
            "|   |--MODIFIERS -> MODIFIERS [3:1]",
            "|   |   |--BLOCK_COMMENT_BEGIN -> /* [2:1]",
            "|   |   |   |--COMMENT_CONTENT -> comment [2:3]",
            "|   |   |   `--BLOCK_COMMENT_END -> */ [2:9]",
            "|   |   `--LITERAL_PUBLIC -> public [3:1]",
            "|   |--LITERAL_CLASS -> class [3:8]",
            "|   |--IDENT -> InputMain [3:14]",
            "|   `--OBJBLOCK -> OBJBLOCK [3:24]",
            "|       |--LCURLY -> { [3:24]",
            "|       `--RCURLY -> } [4:1]",
            "`--CLASS_DEF -> CLASS_DEF [5:1]",
            "    |--MODIFIERS -> MODIFIERS [5:1]",
            "    |--LITERAL_CLASS -> class [5:1]",
            "    |--IDENT -> InputMainInner [5:7]",
            "    `--OBJBLOCK -> OBJBLOCK [5:22]",
            "        |--LCURLY -> { [5:22]",
            "        `--RCURLY -> } [6:1]");

        assertMainReturnCode(0, "-T", getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the output of the command line parameter "-j".
     *
     * @param systemErr wrapper for {@code System.err}
     * @param systemOut wrapper for {@code System.out}
     * @throws IOException if I/O exception occurs while reading the test input.
     * @noinspection RedundantThrows
     * @noinspectionreason RedundantThrows - false positive
     */
    @Test
    public void testPrintTreeJavadocOption(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        final String expected = Files.readString(Path.of(
            getPath("InputMainExpectedInputJavadocComment.txt")))
            .replace("\\\\r\\\\n", "\\\\n").replace("\r\n", "\n");

        assertMainReturnCode(0, "-j", getPath("InputMainJavadocComment.javadoc"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData().replaceAll("\\\\r\\\\n", "\\\\n")
                        .replace("\r\n", "\n"))
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print suppression option case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testPrintSuppressionOption(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "/COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputMainSuppressionsStringPrinter']]",
                "/COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputMainSuppressionsStringPrinter']]"
                        + "/MODIFIERS",
                "/COMPILATION_UNIT/CLASS_DEF[./IDENT[@text='InputMainSuppressionsStringPrinter']"
                        + "]/LITERAL_CLASS");

        assertMainReturnCode(0, getPath("InputMainSuppressionsStringPrinter.java"), "-s", "3:1");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print suppression and tab width option case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testPrintSuppressionAndTabWidthOption(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = addEndOfLine(
            "/COMPILATION_UNIT/CLASS_DEF"
                    + "[./IDENT[@text='InputMainSuppressionsStringPrinter']]/OBJBLOCK"
                    + "/METHOD_DEF[./IDENT[@text='getName']]"
                    + "/SLIST/VARIABLE_DEF[./IDENT[@text='var']]",
                "/COMPILATION_UNIT/CLASS_DEF"
                    + "[./IDENT[@text='InputMainSuppressionsStringPrinter']]/OBJBLOCK"
                    + "/METHOD_DEF[./IDENT[@text='getName']]/SLIST"
                    + "/VARIABLE_DEF[./IDENT[@text='var']]/MODIFIERS",
                "/COMPILATION_UNIT/CLASS_DEF"
                    + "[./IDENT[@text='InputMainSuppressionsStringPrinter']]/OBJBLOCK"
                    + "/METHOD_DEF[./IDENT[@text='getName']]/SLIST"
                    + "/VARIABLE_DEF[./IDENT[@text='var']]/TYPE",
                "/COMPILATION_UNIT/CLASS_DEF"
                    + "[./IDENT[@text='InputMainSuppressionsStringPrinter']]/OBJBLOCK"
                    + "/METHOD_DEF[./IDENT[@text='getName']]/SLIST"
                    + "/VARIABLE_DEF[./IDENT[@text='var']]/TYPE/LITERAL_INT");

        assertMainReturnCode(0, getPath("InputMainSuppressionsStringPrinter.java"),
                "-s", "7:9", "--tabWidth", "2");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print suppression conflicting options tvs c case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testPrintSuppressionConflictingOptionsTvsC(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-c", "/google_checks.xml", getPath(""), "-s", "2:4");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-s' cannot be used with other options."
                + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print suppression conflicting options tvs p case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testPrintSuppressionConflictingOptionsTvsP(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-p", getPath("InputMainMycheckstyle.properties"), "-s", "2:4",
                getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-s' cannot be used with other options."
                + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print suppression conflicting options tvs f case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testPrintSuppressionConflictingOptionsTvsF(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-f", "plain", "-s", "2:4", getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-s' cannot be used with other options."
                + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print suppression conflicting options tvs o case of the command line interface.
     * A verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testPrintSuppressionConflictingOptionsTvsO(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        final String outputPath = new File(temporaryFolder, "file.output").getCanonicalPath();

        assertMainReturnCode(-1, "-o", outputPath, "-s", "2:4", getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-s' cannot be used with other options."
                + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the print suppression on more than one file case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testPrintSuppressionOnMoreThanOneFile(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-s", "2:4", getPath(""), getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Printing xpath suppressions is allowed for only one file."
                + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate xpath suppression option one case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testGenerateXpathSuppressionOptionOne(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionXpathFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2_xpath.dtd">
                <suppressions>
                  <suppress-xpath
                       files="InputMainComplexityOverflow.java"
                       checks="MissingJavadocMethodCheck"
                       query="/COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputMainComplexityOverflow']]/OBJBLOCK/METHOD_DEF[./IDENT\
                [@text='provokeNpathIntegerOverflow']]"/>
                  <suppress-xpath
                       files="InputMainComplexityOverflow.java"
                       id="LeftCurlyEol"
                       query="/COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputMainComplexityOverflow']]/OBJBLOCK/METHOD_DEF[./IDENT\
                [@text='provokeNpathIntegerOverflow']]/SLIST"/>
                </suppressions>
                """.replace("\n", EOL);

        assertMainReturnCode(0, "-c", "/google_checks.xml", "--generate-xpath-suppression",
                getPath("InputMainComplexityOverflow.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate xpath suppression option two case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testGenerateXpathSuppressionOptionTwo(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionXpathFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2_xpath.dtd">
                <suppressions>
                  <suppress-xpath
                       files="InputMainGenerateXpathSuppressions.java"
                       checks="ExplicitInitializationCheck"
                       query="/COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputMainGenerateXpathSuppressions']]/OBJBLOCK/VARIABLE_DEF/IDENT\
                [@text='low']"/>
                  <suppress-xpath
                       files="InputMainGenerateXpathSuppressions.java"
                       checks="IllegalThrowsCheck"
                       query="/COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputMainGenerateXpathSuppressions']]/OBJBLOCK/METHOD_DEF[./IDENT\
                [@text='test']]/LITERAL_THROWS/IDENT[@text='RuntimeException']"/>
                  <suppress-xpath
                       files="InputMainGenerateXpathSuppressions.java"
                       checks="NestedForDepthCheck"
                       query="/COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputMainGenerateXpathSuppressions']]/OBJBLOCK/METHOD_DEF[./IDENT\
                [@text='test']]/SLIST/LITERAL_FOR/SLIST/LITERAL_FOR/SLIST/LITERAL_FOR"/>
                </suppressions>
                """.replace("\n", EOL);

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-xpath-suppressions.xml"),
                "--generate-xpath-suppression",
                getPath("InputMainGenerateXpathSuppressions.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate xpath suppression option empty config case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateXpathSuppressionOptionEmptyConfig(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = "";

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-empty.xml"),
                "--generate-xpath-suppression", getPath("InputMainComplexityOverflow.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate xpath suppression option custom output case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateXpathSuppressionOptionCustomOutput(@SysErr Capturable systemErr)
            throws IOException {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionXpathFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2_xpath.dtd">
                <suppressions>
                  <suppress-xpath
                       files="InputMainGenerateXpathSuppressionsTabWidth.java"
                       checks="ExplicitInitializationCheck"
                       query="/COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputMainGenerateXpathSuppressionsTabWidth']]\
                /OBJBLOCK/VARIABLE_DEF/IDENT[@text='low']"/>
                </suppressions>
                """.replace("\n", EOL);
        final File file = new File(temporaryFolder, "file.output");
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-xpath-suppressions.xml"), "-o",
                file.getPath(), "--generate-xpath-suppression",
                getPath("InputMainGenerateXpathSuppressionsTabWidth.java"));
        try (BufferedReader br = Files.newBufferedReader(file.toPath())) {
            final String fileContent = br.lines().collect(Collectors.joining(EOL, "", EOL));
            assertWithMessage("Unexpected output log")
                .that(fileContent)
                .isEqualTo(expected);
            assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .isEqualTo("");
        }
    }

    /**
     * Verifies the generate xpath suppression option default tab width case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateXpathSuppressionOptionDefaultTabWidth(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionXpathFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2_xpath.dtd">
                <suppressions>
                  <suppress-xpath
                       files="InputMainGenerateXpathSuppressionsTabWidth.java"
                       checks="ExplicitInitializationCheck"
                       query="/COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputMainGenerateXpathSuppressionsTabWidth']]\
                /OBJBLOCK/VARIABLE_DEF/IDENT[@text='low']"/>
                </suppressions>
                """.replace("\n", EOL);

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-xpath-suppressions.xml"),
                "--generate-xpath-suppression",
                getPath("InputMainGenerateXpathSuppressionsTabWidth.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate xpath suppression option custom tab width case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateXpathSuppressionOptionCustomTabWidth(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = "";

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-xpath-suppressions.xml"),
                "--generate-xpath-suppression", "--tabWidth", "20",
                getPath("InputMainGenerateXpathSuppressionsTabWidth.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate checks and files suppression option one case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateChecksAndFilesSuppressionOptionOne(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2.dtd">
                <suppressions>
                  <suppress
                      files="InputMainComplexityOverflow.java"
                      checks="MissingJavadocMethodCheck"/>
                  <suppress
                      files="InputMainComplexityOverflow.java"
                      id="LeftCurlyEol"/>
                </suppressions>
                """.replace("\n", EOL);

        assertMainReturnCode(0, "-c", "/google_checks.xml",
                "--generate-checks-and-files-suppression",
                getPath("InputMainComplexityOverflow.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate checks and files suppression option two case of the command line
     * interface. A verify method is not used, as the command line is run directly and its output
     * and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateChecksAndFilesSuppressionOptionTwo(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2.dtd">
                <suppressions>
                  <suppress
                      files="InputMainGenerateChecksAndFilesSuppressions.java"
                      id="InitializeViolation"/>
                  <suppress
                      files="InputMainGenerateChecksAndFilesSuppressions.java"
                      checks="IllegalThrowsCheck"/>
                  <suppress
                      files="InputMainGenerateChecksAndFilesSuppressions.java"
                      checks="NestedForDepthCheck"/>
                  <suppress
                      files="InputMainGenerateChecksAndFilesSuppressions.java"
                      id="MethodNaming"/>
                </suppressions>
                """.replace("\n", EOL);

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-Checks-And-Files-suppressions.xml"),
                "--generate-checks-and-files-suppression",
                getPath("InputMainGenerateChecksAndFilesSuppressions.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate checks and files suppression option empty config case of the command
     * line interface. A verify method is not used, as the command line is run directly and its
     * output and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateChecksAndFilesSuppressionOptionEmptyConfig(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        final String expected = "";

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-empty.xml"),
                "--generate-checks-and-files-suppression",
                getPath("InputMainComplexityOverflow.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate checks and files suppression option custom output case of the command
     * line interface. A verify method is not used, as the command line is run directly and its
     * output and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateChecksAndFilesSuppressionOptionCustomOutput(
            @SysErr Capturable systemErr)
                    throws IOException {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2.dtd">
                <suppressions>
                  <suppress
                      files="InputMainGenerateChecksAndFilesSuppressionsTabWidth.java"
                      id="InitializeViolation"/>
                </suppressions>
                """.replace("\n", EOL);
        final File file = new File(temporaryFolder, "file.output");
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-Checks-And-Files-suppressions.xml"),
                "-o", file.getPath(), "--generate-checks-and-files-suppression",
                getPath("InputMainGenerateChecksAndFilesSuppressionsTabWidth.java"));
        try (BufferedReader br = Files.newBufferedReader(file.toPath())) {
            final String fileContent = br.lines().collect(Collectors.joining(EOL, "", EOL));
            assertWithMessage("Unexpected output log")
                .that(fileContent)
                .isEqualTo(expected);
            assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .isEqualTo("");
        }
    }

    /**
     * Verifies the generate checks and files suppression option default tab width case of the
     * command line interface. A verify method is not used, as the command line is run directly and
     * its output and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateChecksAndFilesSuppressionOptionDefaultTabWidth(
            @SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2.dtd">
                <suppressions>
                  <suppress
                      files="InputMainGenerateChecksAndFilesSuppressionsTabWidth.java"
                      id="InitializeViolation"/>
                </suppressions>
                """.replace("\n", EOL);

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-Checks-And-Files-suppressions.xml"),
                "--generate-checks-and-files-suppression",
                getPath("InputMainGenerateChecksAndFilesSuppressionsTabWidth.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the generate checks and files suppression option custom tab width case of the
     * command line interface. A verify method is not used, as the command line is run directly and
     * its output and exit code are compared instead of violations.
     */
    @Test
    public void testGenerateChecksAndFilesSuppressionOptionCustomTabWidth(
            @SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        final String expected =
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE suppressions PUBLIC
                    "-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN"
                    "https://checkstyle.org/dtds/suppressions_1_2.dtd">
                <suppressions>
                  <suppress
                      files="InputMainGenerateChecksAndFilesSuppressionsTabWidth.java"
                      id="InitializeViolation"/>
                </suppressions>
                """.replace("\n", EOL);

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-Checks-And-Files-suppressions.xml"),
                "--generate-checks-and-files-suppression", "--tabWidth", "20",
                getPath("InputMainGenerateChecksAndFilesSuppressionsTabWidth.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the output of the command line parameter "-J".
     *
     * @param systemErr wrapper for {@code System.err}
     * @param systemOut wrapper for {@code System.out}
     * @throws IOException if I/O exception occurs while reading the test input.
     * @noinspection RedundantThrows
     * @noinspectionreason RedundantThrows - false positive
     */
    @Test
    public void testPrintFullTreeOption(@SysErr Capturable systemErr, @SysOut Capturable systemOut)
            throws IOException {
        final String expected = Files.readString(Path.of(
            getPath("InputMainExpectedInputAstTreeStringPrinterJavadoc.txt")))
                .replaceAll("\\\\r\\\\n", "\\\\n")
                .replace("\r\n", "\n");

        assertMainReturnCode(0, "-J", getPath("InputMainAstTreeStringPrinterJavadoc.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData().replaceAll("\\\\r\\\\n", "\\\\n")
                        .replace("\r\n", "\n"))
            .isEqualTo(expected);
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the conflicting options tvs c case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testConflictingOptionsTvsC(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-c", "/google_checks.xml", "-t", getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-t' cannot be used with other options." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the conflicting options tvs p case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testConflictingOptionsTvsP(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-p", getPath("InputMainMycheckstyle.properties"), "-t",
                getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-t' cannot be used with other options." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the conflicting options tvs f case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testConflictingOptionsTvsF(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut) {
        assertMainReturnCode(-1, "-f", "plain", "-t", getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-t' cannot be used with other options." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the conflicting options tvs s case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testConflictingOptionsTvsS(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        final String outputPath = new File(temporaryFolder, "file.output").getCanonicalPath();

        assertMainReturnCode(-1, "-s", outputPath, "-t", getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-t' cannot be used with other options." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the conflicting options tvs o case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testConflictingOptionsTvsO(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        final String outputPath = new File(temporaryFolder, "file.output").getCanonicalPath();

        assertMainReturnCode(-1, "-o", outputPath, "-t", getPath(""));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Option '-t' cannot be used with other options." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the debug option case of the command line interface. A verify method is not used, as
     * the command line is run directly and its output and exit code are compared instead of
     * violations.
     */
    @Test
    public void testDebugOption(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        assertMainReturnCode(0, "-c", "/google_checks.xml", getPath("InputMain.java"), "-d");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .contains("FINE: Checkstyle debug logging enabled");
        assertWithMessage("Unexpected system error log")
            .that(systemOut.getCapturedData())
            .contains("Audit done.");

    }

    /**
     * Verifies the exclude option case of the command line interface. A verify method is not used,
     * as the command line is run directly and its output and exit code are compared instead of
     * violations.
     */
    @Test
    public void testExcludeOption(@SysErr Capturable systemErr, @SysOut Capturable systemOut)
            throws IOException {
        final String filePath = getFilePath("");
        assertMainReturnCode(-1, "-c", "/google_checks.xml", filePath, "-e", filePath);
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Files to process must be specified, found 0." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the exclude option file case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testExcludeOptionFile(@SysErr Capturable systemErr, @SysOut Capturable systemOut)
            throws IOException {
        final String filePath = getFilePath("InputMain.java");
        assertMainReturnCode(-1, "-c", "/google_checks.xml", filePath, "-e", filePath);
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Files to process must be specified, found 0." + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the exclude regexp option case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testExcludeRegexpOption(@SysErr Capturable systemErr, @SysOut Capturable systemOut)
            throws IOException {
        final String filePath = getFilePath("");
        assertMainReturnCode(-1, "-c", "/google_checks.xml", filePath, "-x", ".");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Files to process must be specified, found 0." + System.lineSeparator());
        assertWithMessage("Unexpected output log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the exclude regexp option file case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testExcludeRegexpOptionFile(@SysErr Capturable systemErr,
            @SysOut Capturable systemOut)
                    throws IOException {
        final String filePath = getFilePath("InputMain.java");
        assertMainReturnCode(-1, "-c", "/google_checks.xml", filePath, "-x", ".");
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("Files to process must be specified, found 0." + System.lineSeparator());
        assertWithMessage("Unexpected output log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
    }

    /**
     * Verifies the exclude directory not match case of the command line interface. A verify method
     * is not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testExcludeDirectoryNotMatch() throws Exception {
        final Class<?> optionsClass = Class.forName(Main.class.getName());
        final List<Pattern> list = new ArrayList<>();
        list.add(Pattern.compile("BAD_PATH"));

        final List<File> result = TestUtil.invokeStaticMethodList(
                optionsClass, "listFiles", new File(getFilePath("")), list);
        assertWithMessage("Invalid result size")
            .that(result)
            .isNotEmpty();
    }

    /**
     * Verifies the custom root module case of the command line interface. A verify method is not
     * used, as the command line is run directly and its output and exit code are compared instead
     * of violations.
     */
    @Test
    public void testCustomRootModule(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        TestRootModuleChecker.reset();

        assertMainReturnCode(0, "-c", getPath("InputMainConfig-custom-root-module.xml"),
                getPath("InputMain.java"));
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Invalid Checker state")
                .that(TestRootModuleChecker.isProcessed())
                .isTrue();
        assertWithMessage("RootModule should be destroyed")
                .that(TestRootModuleChecker.isDestroyed())
                .isTrue();
    }

    /**
     * Verifies the custom simple root module case of the command line interface. A verify method is
     * not used, as the command line is run directly and its output and exit code are compared
     * instead of violations.
     */
    @Test
    public void testCustomSimpleRootModule(@SysErr Capturable systemErr) {
        TestRootModuleChecker.reset();
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-custom-simple-root-module.xml"),
                getPath("InputMain.java"));
        final String checkstylePackage = "com.puppycrawl.tools.checkstyle.";
        final LocalizedMessage unableToInstantiateExceptionMessage = new LocalizedMessage(
                Definitions.CHECKSTYLE_BUNDLE,
                getClass(),
                "PackageObjectFactory.unableToInstantiateExceptionMessage",
                "TestRootModuleChecker",
                checkstylePackage
                        + "TestRootModuleChecker, "
                        + "TestRootModuleCheckerCheck, " + checkstylePackage
                        + "TestRootModuleCheckerCheck");
        assertWithMessage(
                "Unexpected system error log")
                        .that(systemErr.getCapturedData())
                        .startsWith(checkstylePackage + "api.CheckstyleException: "
                                + unableToInstantiateExceptionMessage.getMessage());
        assertWithMessage("Invalid checker state")
                .that(TestRootModuleChecker.isProcessed())
                .isFalse();
    }

    /**
     * Verifies the exception on execute ignored module with unknown module name case of the command
     * line interface. A verify method is not used, as the command line is run directly and its
     * output and exit code are compared instead of violations.
     */
    @Test
    public void testExceptionOnExecuteIgnoredModuleWithUnknownModuleName(
            @SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-non-existent-classname-ignore.xml"),
                    "--executeIgnoredModules", getPath("InputMain.java"));
        final String cause = "com.puppycrawl.tools.checkstyle.api.CheckstyleException:"
                + " cannot initialize module TreeWalker" + EOL;
        final String nestedCause = "Caused by: com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: cannot initialize module NonExistentClass" + EOL;
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .startsWith(cause);
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .contains(nestedCause);
    }

    /**
     * Verifies the exception on execute ignored module with bad property value case of the command
     * line interface. A verify method is not used, as the command line is run directly and its
     * output and exit code are compared instead of violations.
     */
    @Test
    public void testExceptionOnExecuteIgnoredModuleWithBadPropertyValue(
            @SysErr Capturable systemErr) {
        assertMainReturnCode(-2, "-c", getPath("InputMainConfig-TypeName-bad-value.xml"),
                    "--executeIgnoredModules", getPath("InputMain.java"));
        final String cause = "com.puppycrawl.tools.checkstyle.api.CheckstyleException:"
                + " cannot initialize module TreeWalker" + EOL;
        final String nestedCause = "Caused by: com.puppycrawl.tools.checkstyle.api."
                + "CheckstyleException: cannot initialize module TypeName" + EOL;
        final String causeDetail = "it is not a boolean";
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .startsWith(cause);
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .contains(nestedCause);
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .contains(causeDetail);
    }

    /**
     * Verifies the no problem on execute ignored module with bad property value case of the command
     * line interface. A verify method is not used, as the command line is run directly and its
     * output and exit code are compared instead of violations.
     */
    @Test
    public void testNoProblemOnExecuteIgnoredModuleWithBadPropertyValue(
            @SysErr Capturable systemErr) {
        assertMainReturnCode(0, "-c", getPath("InputMainConfig-TypeName-bad-value.xml"),
                    "", getPath("InputMain.java"));
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
                .isEmpty();
    }

    /**
     * Verifies the missing files case of the command line interface. A verify method is not used,
     * as the command line is run directly and its output and exit code are compared instead of
     * violations.
     */
    @Test
    public void testMissingFiles(@SysErr Capturable systemErr, @SysOut Capturable systemOut) {
        assertMainReturnCode(-1);
        final String usage = "Missing required parameter: '<files or folders>'" + EOL + SHORT_USAGE;
        assertWithMessage("Unexpected output log")
            .that(systemOut.getCapturedData())
            .isEqualTo("");
        assertWithMessage("Unexpected system error log")
            .that(systemErr.getCapturedData())
            .isEqualTo(usage);
    }

    /**
     * Verifies the output format to string lowercase case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     */
    @Test
    public void testOutputFormatToStringLowercase() {
        assertWithMessage("expected xml")
            .that(Main.OutputFormat.XML.toString())
            .isEqualTo("xml");
        assertWithMessage("expected plain")
            .that(Main.OutputFormat.PLAIN.toString())
            .isEqualTo("plain");
    }

    /**
     * Verifies the xml output format create listener case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testXmlOutputFormatCreateListener() throws IOException {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final AuditListener listener = Main.OutputFormat.XML.createListener(out,
                OutputStreamOptions.CLOSE);
        assertWithMessage("listener is XMLLogger")
                .that(listener)
                .isInstanceOf(XMLLogger.class);
    }

    /**
     * Verifies the sarif output format create listener case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testSarifOutputFormatCreateListener() throws IOException {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final AuditListener listener = Main.OutputFormat.SARIF.createListener(out,
                OutputStreamOptions.CLOSE);
        assertWithMessage("listener is SarifLogger")
                .that(listener)
                .isInstanceOf(SarifLogger.class);
    }

    /**
     * Verifies the plain output format create listener case of the command line interface. A verify
     * method is not used, as the command line is run directly and its output and exit code are
     * compared instead of violations.
     *
     * @throws IOException if an error occurs
     */
    @Test
    public void testPlainOutputFormatCreateListener() throws IOException {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final AuditListener listener = Main.OutputFormat.PLAIN.createListener(out,
                OutputStreamOptions.CLOSE);
        assertWithMessage("listener is DefaultLogger")
                .that(listener)
                .isInstanceOf(DefaultLogger.class);
    }

    /**
     * Verifies the exclude option directory with plus in name case of the command line interface. A
     * verify method is not used, as the command line is run directly and its output and exit code
     * are compared instead of violations.
     */
    @Test
    public void testExcludeOptionDirectoryWithPlusInName(@SysErr Capturable systemErr,
                                                         @SysOut Capturable systemOut)
            throws IOException {

        final File specialDir = new File(temporaryFolder, "dir+name");
        assertWithMessage("Directory must be created")
                .that(specialDir.mkdirs())
                .isTrue();

        final File inputFile = new File(specialDir, "InputMainExclude.java");
        Files.writeString(inputFile.toPath(),
                "public class InputMainExclude { }" + System.lineSeparator());

        final String dirPath = specialDir.getCanonicalPath();

        assertMainReturnCode(-1, "-c", "/google_checks.xml", dirPath,
                "-e", dirPath);

        assertWithMessage("Unexpected output log")
                .that(systemOut.getCapturedData())
                .isEqualTo("Files to process must be specified, found 0."
                        + System.lineSeparator());
        assertWithMessage("Unexpected system error log")
                .that(systemErr.getCapturedData())
                .isEqualTo("");
    }

    /**
     * Helper method to run {@link Main#main(String...)} and verify the exit code.
     * Uses {@link Mockito#mockStatic(Class)} to mock method {@link Runtime#exit(int)}
     * to avoid VM termination.
     *
     * @param expectedExitCode the expected exit code to verify
     * @param arguments the command line arguments
     * @noinspection CallToSystemExit, ResultOfMethodCallIgnored
     * @noinspectionreason CallToSystemExit - test helper method requires workaround to
     *      verify exit code
     * @noinspectionreason ResultOfMethodCallIgnored - Setup for mockito to only
     *                     mock getRuntime to avoid VM termination.
     */
    private static void assertMainReturnCode(int expectedExitCode,
            String... arguments) {
        final Runtime mock = mock();
        try (MockedStatic<Runtime> runtime = mockStatic(Runtime.class)) {
            runtime.when(Runtime::getRuntime)
                    .thenReturn(mock);
            Main.main(arguments);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Unexpected IOException for "
                    + Arrays.toString(arguments), exception);
        }
        verify(mock).exit(expectedExitCode);
    }

    /**
     * Replaces LF line endings with the platform-specific line separator.
     * Java text blocks normalize their line terminators to LF, including on Windows
     * (<a href="https://docs.oracle.com/en/java/javase/21/text-blocks/index.html">
     * Java text-block guide</a>, "Normalization Of Line Terminators").
     *
     * @param text the text with normalized LF line endings
     * @return the text with platform-specific line endings
     */
    private static String denormalizeLineEnding(String text) {
        return text.replace("\n", EOL);
    }

    /**
     * Print stream that shouldn't be closed. The purpose of this class is to ensure that
     * {@code System.out} and {@code System.err} are not closed by Checkstyle.
     */
    private static final class ShouldNotBeClosedStream extends PrintStream {

        private boolean isClosed;

        private ShouldNotBeClosedStream() {
            super(new ByteArrayOutputStream(), false, StandardCharsets.UTF_8);
        }

        @Override
        public void close() {
            isClosed = true;
            super.close();
        }

    }

}
