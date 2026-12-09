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

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.SortedSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.DefaultLogger;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.api.MessageDispatcher;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.regexp.RegexpSinglelineCheck;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class SuppressionSingleFilterTest extends AbstractModuleTestSupport {

    private static final String FORMAT = "TODO$";
    private static final String MESSAGE = getCheckMessage(RegexpSinglelineCheck.class,
        "regexp.exceeded", FORMAT);
    private static final String[] ALL_MESSAGES = {
        "25: " + MESSAGE,
    };

    private static final String UNUSED_MESSAGE = ResourceBundle.getBundle(
            "com.puppycrawl.tools.checkstyle.filters.messages", Locale.ROOT)
            .getString(SuppressionSingleFilter.MSG_KEY_UNUSED);

    /** A filter that suppresses the violation of the audited file that has one. */
    private static final String USED_FILTER =
            "<module name=\"SuppressionSingleFilter\">"
            + "<property name=\"checks\" value=\"RegexpSingleline\"/>"
            + "<property name=\"reportUnused\" value=\"true\"/></module>";

    /** A filter that suppresses no violation. */
    private static final String UNUSED_FILTER =
            "<module name=\"SuppressionSingleFilter\">"
            + "<property name=\"checks\" value=\"NoSuchCheck\"/>"
            + "<property name=\"reportUnused\" value=\"true\"/></module>";

    @TempDir
    public File temporaryFolder;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/suppressionsinglefilter";
    }

    @Test
    public void testDefault() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter2.java"), suppressed);
    }

    @Test
    public void testMatching() throws Exception {
        final String[] suppressed = {
            "25: " + MESSAGE,
        };
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter3.java"), suppressed);
    }

    @Test
    public void testNonMatchingLineNumber() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter4.java"), suppressed);
    }

    @Test
    public void testNonMatchingColumnNumber() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter5.java"), suppressed);
    }

    @Test
    public void testFilesOnlyConfigured() throws Exception {
        final String[] suppressed = {
            "25: " + MESSAGE,
        };
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter11.java"), suppressed);
    }

    @Test
    public void testChecksOnlyConfigured() throws Exception {
        final String[] suppressed = {
            "25: " + MESSAGE,
        };
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter12.java"), suppressed);
    }

    @Test
    public void testLinesOnlyConfigured() throws Exception {
        final String[] suppressed = {
            "25: " + MESSAGE,
        };
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter13.java"), suppressed);
    }

    @Test
    public void testColumnsOnlyConfigured() throws Exception {
        final String[] suppressed = {
            "25: " + MESSAGE,
        };
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter14.java"), suppressed);
    }

    @Test
    public void testNonMatchingFileRegexp() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter6.java"), suppressed);
    }

    @Test
    public void testNonMatchingModuleId() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter7.java"), suppressed);
    }

    @Test
    public void testMatchingModuleId() throws Exception {
        final String[] suppressed = {
            "25: " + MESSAGE,
        };
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter10.java"), suppressed);
    }

    @Test
    public void testNonMatchingChecks() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter8.java"), suppressed);
    }

    @Test
    public void testNotMatchingMessage() throws Exception {
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter9.java"), suppressed);
    }

    @Test
    public void testMatchMessage() throws Exception {
        final String[] suppressed = {
            "25: " + MESSAGE,
        };
        verifySuppressedWithParser(getPath("InputSuppressionSingleFilter.java"), suppressed);
    }

    private void verifySuppressedWithParser(String fileName, String... suppressed)
            throws Exception {
        verifyFilterWithInlineConfigParser(fileName, ALL_MESSAGES,
                                           removeSuppressed(ALL_MESSAGES, suppressed));
    }

    /**
     * Tests that a filter that suppresses nothing is reported at the line of its module
     * element in the configuration file, and that a used filter is not reported.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedReportsFilterAtModuleLine() throws Exception {
        final File config = writeConfig(temporaryFolder, "", USED_FILTER, UNUSED_FILTER);
        final AuditRecorder recorder = new AuditRecorder();

        final int errors = runChecker(config, recorder, writeFileWithTodo());

        assertWithMessage("Only the unused filter should be reported, as an error")
                .that(recorder.errors)
                .containsExactly(config.getAbsolutePath() + ":7: " + UNUSED_MESSAGE
                        + " [ERROR] " + SuppressionSingleFilter.class.getName());
        assertWithMessage("The violation of the audited file should be suppressed")
                .that(errors)
                .isEqualTo(1);
    }

    /**
     * Tests that an unused filter is not reported when {@code reportUnused} is not set.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsOffByDefault() throws Exception {
        final File config = writeConfig(temporaryFolder, "",
                "<module name=\"SuppressionSingleFilter\">"
                + "<property name=\"checks\" value=\"NoSuchCheck\"/></module>");
        final AuditRecorder recorder = new AuditRecorder();

        runChecker(config, recorder, writeFileWithoutTodo());

        assertWithMessage("Unused filters should not be reported by default")
                .that(recorder.errors)
                .isEmpty();
    }

    /**
     * Tests that the report of an unused filter has the severity set by the filter.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedWithSeverity() throws Exception {
        final File config = writeConfig(temporaryFolder, "",
                "<module name=\"SuppressionSingleFilter\">"
                + "<property name=\"checks\" value=\"NoSuchCheck\"/>"
                + "<property name=\"reportUnused\" value=\"true\"/>"
                + "<property name=\"severity\" value=\"info\"/></module>");
        final AuditRecorder recorder = new AuditRecorder();

        final int errors = runChecker(config, recorder, writeFileWithoutTodo());

        assertWithMessage("The unused filter should be reported with its severity")
                .that(recorder.errors)
                .containsExactly(config.getAbsolutePath() + ":6: " + UNUSED_MESSAGE
                        + " [INFO] " + SuppressionSingleFilter.class.getName());
        assertWithMessage("A report with the info severity should not count as an error")
                .that(errors)
                .isEqualTo(0);
    }

    /**
     * Tests that the report of an unused filter takes the severity of {@code Checker}
     * when the filter does not set one.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedTakesSeverityOfChecker() throws Exception {
        final File config = writeConfig(temporaryFolder,
                "<property name=\"severity\" value=\"warning\"/>", UNUSED_FILTER);
        final AuditRecorder recorder = new AuditRecorder();

        final int errors = runChecker(config, recorder, writeFileWithoutTodo());

        assertWithMessage("The unused filter should be reported with the Checker severity")
                .that(recorder.errors)
                .containsExactly(config.getAbsolutePath() + ":6: " + UNUSED_MESSAGE
                        + " [WARNING] " + SuppressionSingleFilter.class.getName());
        assertWithMessage("A report with the warning severity should not count as an error")
                .that(errors)
                .isEqualTo(0);
    }

    /**
     * Tests that the configuration file is reported by its path when the path has a space
     * and a percent sign, which are encoded in its URI.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedWithSpacesInPath() throws Exception {
        final File folder = new File(temporaryFolder, "conf dir %20");
        Files.createDirectories(folder.toPath());
        final File config = writeConfig(folder, "", UNUSED_FILTER);
        final AuditRecorder recorder = new AuditRecorder();

        runChecker(config, recorder, writeFileWithoutTodo());

        assertWithMessage("The path of the configuration file should be decoded")
                .that(recorder.errors)
                .containsExactly(config.getAbsolutePath() + ":6: " + UNUSED_MESSAGE
                        + " [ERROR] " + SuppressionSingleFilter.class.getName());
    }

    /**
     * Tests that several unused filters of one configuration file are reported in one
     * audit of that file, in the order of their lines.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedSeveralFiltersGiveOneAudit() throws Exception {
        final File config = writeConfig(temporaryFolder, "",
                UNUSED_FILTER, USED_FILTER, UNUSED_FILTER);
        final AuditRecorder recorder = new AuditRecorder();

        final File fileWithTodo = writeFileWithTodo();
        runChecker(config, recorder, fileWithTodo);

        final String suffix = UNUSED_MESSAGE + " [ERROR] "
                + SuppressionSingleFilter.class.getName();
        assertWithMessage("Both unused filters should be reported")
                .that(recorder.errors)
                .containsExactly(config.getAbsolutePath() + ":6: " + suffix,
                        config.getAbsolutePath() + ":8: " + suffix)
                .inOrder();
        assertWithMessage("The configuration file should be audited once, after the files")
                .that(recorder.startedFiles)
                .containsExactly(fileWithTodo.getAbsolutePath(), config.getAbsolutePath())
                .inOrder();
        assertWithMessage("The audit of the configuration file should be finished once")
                .that(recorder.finishedFiles)
                .containsExactly(fileWithTodo.getAbsolutePath(), config.getAbsolutePath())
                .inOrder();
    }

    /**
     * Tests that a filter matching the configuration file does not hide the report of an
     * unused filter, which is not passed to the filters.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsNotHiddenBySuppressions() throws Exception {
        final File config = writeConfig(temporaryFolder, "", UNUSED_FILTER,
                "<module name=\"SuppressionSingleFilter\">"
                + "<property name=\"files\" value=\".\"/></module>");
        final AuditRecorder recorder = new AuditRecorder();

        runChecker(config, recorder, writeFileWithTodo());

        assertWithMessage("The unused filter should be reported even if all is suppressed")
                .that(recorder.errors)
                .containsExactly(config.getAbsolutePath() + ":6: " + UNUSED_MESSAGE
                        + " [ERROR] " + SuppressionSingleFilter.class.getName());
    }

    /**
     * Tests that a filter used in an earlier run is reported in a run where it is unused,
     * and the other way around.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsComputedForEachRun() throws Exception {
        final File config = writeConfig(temporaryFolder, "", USED_FILTER);
        final Checker checker = createChecker(ConfigurationLoader.loadConfiguration(
                config.getAbsolutePath(), name -> null));
        final AuditRecorder recorder = new AuditRecorder();
        checker.addListener(recorder);
        final File fileWithTodo = writeFileWithTodo();
        final File fileWithoutTodo = writeFileWithoutTodo();

        checker.process(List.of(fileWithTodo));
        final List<String> firstRun = new ArrayList<>(recorder.errors);
        recorder.errors.clear();
        checker.process(List.of(fileWithoutTodo));
        final List<String> secondRun = new ArrayList<>(recorder.errors);
        recorder.errors.clear();
        checker.process(List.of(fileWithTodo));

        assertWithMessage("The filter should not be reported in a run where it is used")
                .that(firstRun)
                .isEmpty();
        assertWithMessage("The filter should be reported in a run where it is unused")
                .that(secondRun)
                .containsExactly(config.getAbsolutePath() + ":6: " + UNUSED_MESSAGE
                        + " [ERROR] " + SuppressionSingleFilter.class.getName());
        assertWithMessage("The filter should not be reported when it is used again")
                .that(recorder.errors)
                .isEmpty();
    }

    /**
     * Tests that an unused filter is not reported when its configuration is not a file on
     * the file system, as there is no file to report it in.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsSkippedForConfigurationInJar() throws Exception {
        final File config = writeConfig(temporaryFolder, "", UNUSED_FILTER);
        final File jar = new File(temporaryFolder, "config.jar");
        try (FileSystem jarFileSystem = FileSystems.newFileSystem(
                URI.create("jar:" + jar.toURI()), Map.of("create", "true"))) {
            Files.copy(config.toPath(), jarFileSystem.getPath("config.xml"));
        }
        final String location = "jar:" + jar.toURI() + "!/config.xml";
        final Checker checker;
        // the cached jar file would stay open and the temporary folder could not be deleted
        URLConnection.setDefaultUseCaches("jar", false);
        try {
            checker = createChecker(ConfigurationLoader.loadConfiguration(
                    location, name -> null));
        }
        finally {
            URLConnection.setDefaultUseCaches("jar", true);
        }
        final AuditRecorder recorder = new AuditRecorder();
        checker.addListener(recorder);

        checker.process(List.of(writeFileWithoutTodo()));

        assertWithMessage("A filter of a configuration in a jar should not be reported")
                .that(recorder.errors)
                .isEmpty();
    }

    /**
     * Tests that an unused filter of a configuration that is not loaded from a document,
     * as the configurations made by integrations, is not reported.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsSkippedForProgrammaticConfiguration() throws Exception {
        final DefaultConfiguration filterConfig =
                createModuleConfig(SuppressionSingleFilter.class);
        filterConfig.addProperty("checks", "NoSuchCheck");
        filterConfig.addProperty("reportUnused", "true");
        final Checker checker = createChecker(createRootConfig(filterConfig));
        final AuditRecorder recorder = new AuditRecorder();
        checker.addListener(recorder);

        checker.process(List.of(writeFileWithoutTodo()));

        assertWithMessage("A filter of a configuration without a document should not be reported")
                .that(recorder.errors)
                .isEmpty();
    }

    /**
     * Tests that an unused filter reports one complete audit of the configuration file to
     * the dispatcher: the file is started, the violation is fired and the file is finished.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedDispatchesOneAuditOfConfigurationFile() throws Exception {
        final File config = writeConfig(temporaryFolder, "", UNUSED_FILTER);
        final Configuration filterConfig = ConfigurationLoader.loadConfiguration(
                config.getAbsolutePath(), name -> null).getChildren()[1];
        final SuppressionSingleFilter filter = new SuppressionSingleFilter();
        filter.configure(filterConfig);
        final List<String> dispatched = new ArrayList<>();

        filter.beginProcessing();
        filter.finishProcessing(new RecordingDispatcher(dispatched));

        final String fileName = config.getAbsolutePath();
        assertWithMessage("The filter should report one audit of the configuration file")
                .that(dispatched)
                .containsExactly("started " + fileName, "error " + fileName + " 6",
                        "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that an unused filter configured by a {@code Configuration} that is not a
     * {@code DefaultConfiguration} is not reported, as its location is not known.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsSkippedForOtherConfiguration() throws Exception {
        final SuppressionSingleFilter filter = new SuppressionSingleFilter();
        filter.configure(new ReportUnusedConfiguration());
        final List<String> dispatched = new ArrayList<>();

        filter.beginProcessing();
        filter.finishProcessing(new RecordingDispatcher(dispatched));

        assertWithMessage("Nothing should be reported without a known location")
                .that(dispatched)
                .isEmpty();
    }

    /**
     * Tests that a configuration file loaded by a file URI with a fragment, which cannot be
     * turned into a path, does not fail the audit and its unused filter is not reported.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsSkippedForFileUriWithFragment() throws Exception {
        final File config = writeConfig(temporaryFolder, "", UNUSED_FILTER);
        final Checker checker = createChecker(ConfigurationLoader.loadConfiguration(
                config.toURI() + "#fragment", name -> null));
        final AuditRecorder recorder = new AuditRecorder();
        checker.addListener(recorder);

        checker.process(List.of(writeFileWithoutTodo()));

        assertWithMessage("A filter without a usable file location should not be reported")
                .that(recorder.errors)
                .isEmpty();
    }

    private static File writeConfig(File folder, String checkerProperties, String... filters)
            throws IOException {
        final List<String> lines = new ArrayList<>(List.of(
                "<?xml version=\"1.0\"?>",
                "<!DOCTYPE module PUBLIC \"-//Checkstyle//DTD Checkstyle Configuration 1.3//EN\"",
                "  \"https://checkstyle.org/dtds/configuration_1_3.dtd\">",
                "<module name=\"Checker\">" + checkerProperties,
                "  <module name=\"RegexpSingleline\">"
                        + "<property name=\"format\" value=\"TODO$\"/></module>"));
        lines.addAll(List.of(filters));
        lines.add("</module>");
        final File config = new File(folder, "config.xml");
        Files.write(config.toPath(), lines, StandardCharsets.UTF_8);
        return config;
    }

    private File writeFileWithTodo() throws IOException {
        final File file = new File(temporaryFolder, "WithTodo.txt");
        Files.writeString(file.toPath(), "first\n// TODO\n", StandardCharsets.UTF_8);
        return file;
    }

    private File writeFileWithoutTodo() throws IOException {
        final File file = new File(temporaryFolder, "WithoutTodo.txt");
        Files.writeString(file.toPath(), "first\n", StandardCharsets.UTF_8);
        return file;
    }

    private int runChecker(File config, AuditRecorder recorder, File file) throws Exception {
        final Checker checker = createChecker(ConfigurationLoader.loadConfiguration(
                config.getAbsolutePath(), name -> null));
        checker.addListener(recorder);
        return checker.process(List.of(file));
    }

    /** Records the audit events as text. */
    private static final class AuditRecorder extends DefaultLogger {

        private final List<String> errors = new ArrayList<>();
        private final List<String> startedFiles = new ArrayList<>();
        private final List<String> finishedFiles = new ArrayList<>();

        private AuditRecorder() {
            super(OutputStream.nullOutputStream(), OutputStreamOptions.CLOSE);
        }

        @Override
        public void fileStarted(AuditEvent event) {
            startedFiles.add(event.getFileName());
        }

        @Override
        public void fileFinished(AuditEvent event) {
            finishedFiles.add(event.getFileName());
        }

        @Override
        public void addError(AuditEvent event) {
            errors.add(event.getFileName() + ":" + event.getLine() + ": " + event.getMessage()
                    + " [" + event.getSeverityLevel().getName().toUpperCase(Locale.ROOT)
                    + "] " + event.getSourceName());
        }

    }

    /** Records what a filter dispatches. */
    private static final class RecordingDispatcher implements MessageDispatcher {

        private final List<String> dispatched;

        private RecordingDispatcher(List<String> dispatched) {
            this.dispatched = dispatched;
        }

        @Override
        public void fireFileStarted(String fileName) {
            dispatched.add("started " + fileName);
        }

        @Override
        public void fireErrors(String fileName, SortedSet<Violation> errors) {
            errors.forEach(error -> dispatched.add("error " + fileName + " " + error.getLineNo()));
        }

        @Override
        public void fireFileFinished(String fileName) {
            dispatched.add("finished " + fileName);
        }

    }

    /** A configuration, as an integration may make, that sets {@code reportUnused}. */
    private static final class ReportUnusedConfiguration implements Configuration {

        private static final long serialVersionUID = 1L;

        @Override
        @Deprecated(since = "8.45")
        public String[] getAttributeNames() {
            return getPropertyNames();
        }

        @Override
        @Deprecated(since = "8.45")
        public String getAttribute(String name) {
            return getProperty(name);
        }

        @Override
        public String[] getPropertyNames() {
            return new String[] {"checks", "reportUnused"};
        }

        @Override
        public String getProperty(String name) {
            final String value;
            if ("checks".equals(name)) {
                value = "NoSuchCheck";
            }
            else {
                value = "true";
            }
            return value;
        }

        @Override
        public Configuration[] getChildren() {
            return new Configuration[0];
        }

        @Override
        public String getName() {
            return "SuppressionSingleFilter";
        }

        @Override
        public Map<String, String> getMessages() {
            return Map.of();
        }

    }

}
