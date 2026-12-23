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

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.FileTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.SortedSet;
import java.util.UUID;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractFileSetCheck;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.api.Context;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileSetCheck;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.MessageDispatcher;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.TranslationCheck;
import com.puppycrawl.tools.checkstyle.filefilters.BeforeExecutionExclusionFileFilter;

/**
 * Tests for {@link Checker} cache interaction with {@link GlobalStatefulCheck} modules.
 */
public class GlobalStatefulCheckTest extends AbstractModuleTestSupport {

    @TempDir
    public File temporaryFolder;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checker";
    }

    private File createTempFile(String prefix) throws IOException {
        return createTempFile(prefix, ".tmp");
    }

    private File createTempFile(String prefix, String suffix) throws IOException {
        final String name = Objects.requireNonNull(prefix)
                + UUID.randomUUID()
                + Objects.requireNonNull(suffix);
        return Files.createFile(temporaryFolder.toPath().resolve(name)).toFile();
    }

    /**
     * Checks that cached runs re-process files only for global stateful checks.
     * Cannot use {@code verify} because it asserts internal {@code FileSetCheck} invocation counts.
     */
    @Test
    public void testCacheProcessesOnlyGlobalStatefulChecks() throws Exception {
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        final Checker checker = createChecker(checkerConfig);
        final GlobalCountingFileSetCheck globalCheck = new GlobalCountingFileSetCheck();
        final CountingFileSetCheck regularCheck = new CountingFileSetCheck();
        checker.addFileSetCheck(globalCheck);
        checker.addFileSetCheck(regularCheck);
        final File input = createTempFile("input", ".java");
        final List<File> files = Collections.singletonList(input);

        checker.process(files);
        checker.process(files);
        checker.destroy();

        assertWithMessage("Global stateful check did not receive cached file")
            .that(globalCheck.getProcessedFileCount())
            .isEqualTo(2);
        assertWithMessage("Regular check received cached file")
            .that(regularCheck.getProcessedFileCount())
            .isEqualTo(1);
    }

    /**
     * Checks that cached runs skip regular checks and listener events when no global check exists.
     * Cannot use {@code verify} because it asserts internal invocation and listener event counts.
     */
    @Test
    public void testCacheSkipsRegularCheckWithoutGlobalStatefulCheck() throws Exception {
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        final Checker checker = createChecker(checkerConfig);
        final CountingFileSetCheck regularCheck = new CountingFileSetCheck();
        checker.addFileSetCheck(regularCheck);
        final CountingAuditListener listener = new CountingAuditListener();
        checker.addListener(listener);
        final List<File> files = Collections.singletonList(createTempFile("input", ".java"));

        checker.process(files);
        checker.process(files);
        checker.destroy();

        assertWithMessage("Regular check received cached file")
            .that(regularCheck.getProcessedFileCount())
            .isEqualTo(1);
        assertWithMessage("Cached file received a file-started event")
            .that(listener.fileStartedCount)
            .isEqualTo(1);
        assertWithMessage("Cached file received a file-finished event")
            .that(listener.fileFinishedCount)
            .isEqualTo(1);
    }

    /**
     * Checks that regular checks process files when no cache file is configured.
     * Cannot use {@code verify} because it asserts internal {@code FileSetCheck} invocation counts.
     */
    @Test
    public void testRegularCheckProcessesFileWithoutCache() throws Exception {
        final Checker checker = createChecker(createRootConfig(null));
        final CountingFileSetCheck regularCheck = new CountingFileSetCheck();
        checker.addFileSetCheck(regularCheck);

        checker.process(Collections.singletonList(createTempFile("input", ".java")));
        checker.destroy();

        assertWithMessage("Regular check did not receive file without cache")
            .that(regularCheck.getProcessedFileCount())
            .isEqualTo(1);
    }

    /**
     * Checks that {@code TranslationCheck} uses unchanged cached files across multiple runs.
     * Cannot use {@code verify} because it modifies timestamps and re-executes across three runs.
     */
    @Test
    public void testTranslationCheckWithCacheUsesUnchangedFiles() throws Exception {
        final DefaultConfiguration translationConfig =
                createModuleConfig(TranslationCheck.class);
        translationConfig.addProperty("requiredTranslations", "fr");
        final DefaultConfiguration checkerConfig = createRootConfig(translationConfig);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        final File defaultTranslation = new File(temporaryFolder, "messages.properties");
        final File frenchTranslation = new File(temporaryFolder, "messages_fr.properties");
        Files.writeString(defaultTranslation.toPath(), "greeting=Hello\n");
        Files.writeString(frenchTranslation.toPath(), "greeting=Bonjour\n");
        final String[] files = {
            defaultTranslation.getPath(),
            frenchTranslation.getPath(),
        };
        execute(checkerConfig, files);
        getStream().reset();

        final long originalTimestamp = frenchTranslation.lastModified();
        Files.writeString(frenchTranslation.toPath(), "greeting=Bonjour!\n");
        Files.setLastModifiedTime(frenchTranslation.toPath(),
                FileTime.fromMillis(originalTimestamp + 2_000));
        execute(checkerConfig, files);

        assertWithMessage("Unchanged default translation was excluded from global check")
            .that(getStream().toString(StandardCharsets.UTF_8))
            .doesNotContain("[ERROR]");

        getStream().reset();
        Files.writeString(frenchTranslation.toPath(), "greeting=Bonjour!\nnew.key=Nouveau\n");
        Files.setLastModifiedTime(frenchTranslation.toPath(),
                FileTime.fromMillis(originalTimestamp + 4_000));
        execute(checkerConfig, files);

        assertWithMessage("Difference from cached default translation was not detected")
            .that(getStream().toString(StandardCharsets.UTF_8))
            .contains("Key 'new.key' missing.");
    }

    /**
     * Checks that {@code TranslationCheck} detects a file removed between cached runs.
     * Cannot use {@code verify} because it executes two runs with different file sets over
     * one cache.
     */
    @Test
    public void testTranslationCheckWithCacheDetectsDeletedFile() throws Exception {
        final DefaultConfiguration translationConfig =
                createModuleConfig(TranslationCheck.class);
        translationConfig.addProperty("requiredTranslations", "fr");
        final DefaultConfiguration checkerConfig = createRootConfig(translationConfig);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        final File defaultTranslation = new File(temporaryFolder, "messages.properties");
        final File frenchTranslation = new File(temporaryFolder, "messages_fr.properties");
        Files.writeString(defaultTranslation.toPath(), "greeting=Hello\n");
        Files.writeString(frenchTranslation.toPath(), "greeting=Bonjour\n");
        execute(checkerConfig, defaultTranslation.getPath(), frenchTranslation.getPath());
        getStream().reset();

        execute(checkerConfig, frenchTranslation.getPath());

        assertWithMessage("Deleted default translation was not detected")
            .that(getStream().toString(StandardCharsets.UTF_8))
            .contains("Properties file 'messages.properties' is missing.");
    }

    /**
     * Checks that {@code TranslationCheck} detects removed keys and added translation files
     * across cached runs.
     * Cannot use {@code verify} because it executes multiple runs with changing files over
     * one cache.
     */
    @Test
    public void testTranslationCheckWithCacheDetectsRemovedKeyAndAddedFile() throws Exception {
        final DefaultConfiguration translationConfig =
                createModuleConfig(TranslationCheck.class);
        translationConfig.addProperty("requiredTranslations", "fr");
        final DefaultConfiguration checkerConfig = createRootConfig(translationConfig);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        final File defaultTranslation = new File(temporaryFolder, "messages.properties");
        final File frenchTranslation = new File(temporaryFolder, "messages_fr.properties");
        final File germanTranslation = new File(temporaryFolder, "messages_de.properties");
        Files.writeString(defaultTranslation.toPath(), "greeting=Hello\nfarewell=Bye\n");
        Files.writeString(frenchTranslation.toPath(), "greeting=Bonjour\nfarewell=Au revoir\n");
        execute(checkerConfig, defaultTranslation.getPath(), frenchTranslation.getPath());
        getStream().reset();

        execute(checkerConfig, defaultTranslation.getPath(), frenchTranslation.getPath());
        assertWithMessage("Repeated unchanged cached audit should not report violations")
            .that(getStream().toString(StandardCharsets.UTF_8))
            .doesNotContain("[ERROR]");

        getStream().reset();
        final long originalTimestamp = frenchTranslation.lastModified();
        Files.writeString(frenchTranslation.toPath(), "greeting=Bonjour\n");
        Files.setLastModifiedTime(frenchTranslation.toPath(),
                FileTime.fromMillis(originalTimestamp + 2_000));
        execute(checkerConfig, defaultTranslation.getPath(), frenchTranslation.getPath());
        assertWithMessage("Removed key in cached bundle was not detected")
            .that(getStream().toString(StandardCharsets.UTF_8))
            .contains("Key 'farewell' missing.");

        getStream().reset();
        Files.writeString(germanTranslation.toPath(), "greeting=Hallo\n");
        execute(checkerConfig, defaultTranslation.getPath(),
                frenchTranslation.getPath(), germanTranslation.getPath());
        assertWithMessage("Added translation file missing key was not detected")
            .that(getStream().toString(StandardCharsets.UTF_8))
            .contains("Key 'farewell' missing.");
    }

    /**
     * Checks that {@code TreeWalker} skips cached Java files even when a global check is active.
     * Cannot use {@code verify} because it asserts internal {@code AbstractCheck} invocation
     * counts.
     */
    @Test
    public void testTreeWalkerSkipsCachedJavaFilesWithGlobalCheck() throws Exception {
        CountingJavaCheck.resetVisitCount();
        final DefaultConfiguration treeWalkerConfig = createModuleConfig(TreeWalker.class);
        treeWalkerConfig.addChild(createModuleConfig(CountingJavaCheck.class));
        final DefaultConfiguration checkerConfig = createRootConfig(treeWalkerConfig);
        final File cacheFile = createTempFile("cache");
        checkerConfig.addProperty("cacheFile", cacheFile.getPath());
        final Checker checker = createChecker(checkerConfig);
        final GlobalCountingFileSetCheck globalPropertiesCheck =
                new GlobalCountingFileSetCheck();
        globalPropertiesCheck.setFileExtensions("properties");
        checker.addFileSetCheck(globalPropertiesCheck);

        final File javaFile = new File(temporaryFolder, "Sample.java");
        Files.writeString(javaFile.toPath(), "class Sample {}\n");
        final File propertiesFile = new File(temporaryFolder, "messages.properties");
        Files.writeString(propertiesFile.toPath(), "key=value\n");
        final List<File> files = List.of(javaFile, propertiesFile);

        checker.process(files);
        checker.process(files);
        checker.destroy();

        assertWithMessage("Global properties check did not receive cached properties file")
            .that(globalPropertiesCheck.getProcessedFileCount())
            .isEqualTo(2);
        assertWithMessage("TreeWalker should not re-parse cached Java file")
            .that(CountingJavaCheck.getVisitCount())
            .isEqualTo(1);
    }

    /**
     * Checks that {@code BeforeExecutionFileFilter} and {@code fileExtensions} are respected
     * on cache hits for global stateful checks.
     * Cannot use {@code verify} because it asserts internal {@code FileSetCheck} invocation counts.
     */
    @Test
    public void testCacheWithGlobalCheckRespectsFiltersAndExtensions() throws Exception {
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        checkerConfig.addProperty("fileExtensions", "properties,java");
        final Checker checker = createChecker(checkerConfig);
        final GlobalCountingFileSetCheck globalCheck = new GlobalCountingFileSetCheck();
        globalCheck.setFileExtensions("properties");
        checker.addFileSetCheck(globalCheck);
        final BeforeExecutionExclusionFileFilter filter =
                new BeforeExecutionExclusionFileFilter();
        filter.setFileNamePattern(Pattern.compile(".*excluded\\.properties$"));
        checker.addBeforeExecutionFileFilter(filter);

        final File includedProps = new File(temporaryFolder, "messages.properties");
        final File excludedProps = new File(temporaryFolder, "excluded.properties");
        final File javaFile = new File(temporaryFolder, "Sample.java");
        final File txtFile = new File(temporaryFolder, "notes.txt");
        Files.writeString(includedProps.toPath(), "k=v\n");
        Files.writeString(excludedProps.toPath(), "k=v\n");
        Files.writeString(javaFile.toPath(), "class Sample {}\n");
        Files.writeString(txtFile.toPath(), "notes\n");
        final List<File> files = List.of(includedProps, excludedProps, javaFile, txtFile);

        checker.process(files);
        checker.process(files);
        checker.destroy();

        assertWithMessage("Only included properties file should be processed on both runs")
            .that(globalCheck.getProcessedFileCount())
            .isEqualTo(2);
    }

    /**
     * Checks that global check exceptions on cached files obey {@code haltOnException} and
     * remove the failing file from cache.
     * Cannot use {@code verify} because it inspects cache contents and thrown exceptions.
     */
    @Test
    public void testCacheWithGlobalCheckExceptionHandling() throws Exception {
        final File cacheFile = createTempFile("cache");
        final File input = createTempFile("input", ".java");
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", cacheFile.getPath());

        final Checker checkerHalt = createChecker(checkerConfig);
        final GlobalCountingFileSetCheck failingCheck = new GlobalCountingFileSetCheck();
        checkerHalt.addFileSetCheck(failingCheck);
        checkerHalt.process(Collections.singletonList(input));
        failingCheck.setShouldThrow(true);

        final CheckstyleException exc = getExpectedThrowable(CheckstyleException.class, () -> {
            checkerHalt.process(Collections.singletonList(input));
        });
        assertWithMessage("Expected exception message to reference input file")
            .that(exc.getMessage())
            .contains(input.getPath());
        checkerHalt.destroy();

        final Properties persistedAfterHalt = new Properties();
        try (InputStream in = Files.newInputStream(cacheFile.toPath())) {
            persistedAfterHalt.load(in);
        }
        assertWithMessage("Failing cached file should be removed from cache")
            .that(persistedAfterHalt.getProperty(input.getAbsolutePath()))
            .isNull();

        checkerConfig.addProperty("haltOnException", "false");
        final Checker checkerNoHalt = createChecker(checkerConfig);
        final GlobalCountingFileSetCheck noHaltCheck = new GlobalCountingFileSetCheck();
        checkerNoHalt.addFileSetCheck(noHaltCheck);
        checkerNoHalt.process(Collections.singletonList(input));
        noHaltCheck.setShouldThrow(true);

        final int errorCount = checkerNoHalt.process(Collections.singletonList(input));
        checkerNoHalt.destroy();
        assertWithMessage("Exception with haltOnException=false should be reported as violation")
            .that(errorCount)
            .isEqualTo(1);
    }

    /**
     * Checks that a global check reporting a violation on a cached file fires listener events
     * and invalidates the cache entry.
     * Cannot use {@code verify} because it asserts listener event counts and cache persistence.
     */
    @Test
    public void testCacheInvalidationWhenGlobalCheckReportsViolation() throws Exception {
        final File cacheFile = createTempFile("cache");
        final File input = createTempFile("input", ".java");
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", cacheFile.getPath());
        final Checker checker = createChecker(checkerConfig);
        final GlobalCountingFileSetCheck globalCheck = new GlobalCountingFileSetCheck();
        globalCheck.configure(createModuleConfig(GlobalCountingFileSetCheck.class));
        checker.addFileSetCheck(globalCheck);
        final CountingAuditListener listener = new CountingAuditListener();
        checker.addListener(listener);

        checker.process(Collections.singletonList(input));
        assertWithMessage("First clean run should fire fileStarted once")
            .that(listener.fileStartedCount)
            .isEqualTo(1);

        globalCheck.setShouldReportViolation(true);
        final int errors = checker.process(Collections.singletonList(input));
        checker.destroy();

        assertWithMessage("Global violation on cached file should be reported")
            .that(errors)
            .isEqualTo(1);
        assertWithMessage("Violation on cached file should fire fileStarted")
            .that(listener.fileStartedCount)
            .isEqualTo(2);
        assertWithMessage("Violation on cached file should fire fileFinished")
            .that(listener.fileFinishedCount)
            .isEqualTo(2);

        final Properties persisted = new Properties();
        try (InputStream in = Files.newInputStream(cacheFile.toPath())) {
            persisted.load(in);
        }
        assertWithMessage("Cached file with global violation should be removed from cache")
            .that(persisted.getProperty(input.getAbsolutePath()))
            .isNull();
    }

    /**
     * Checks that a global stateful {@code FileSetCheck} not extending
     * {@code AbstractFileSetCheck} still receives cached files.
     * Cannot use {@code verify} because it asserts internal invocation counts on a custom
     * {@code FileSetCheck} implementation.
     */
    @Test
    public void testDirectGlobalFileSetCheckReceivesCachedFiles() throws Exception {
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        final Checker checker = createChecker(checkerConfig);
        final DirectGlobalFileSetCheck directGlobalCheck = new DirectGlobalFileSetCheck();
        checker.addFileSetCheck(directGlobalCheck);
        final List<File> files = Collections.singletonList(createTempFile("input", ".java"));

        checker.process(files);
        checker.process(files);
        checker.destroy();

        assertWithMessage("Direct global FileSetCheck did not receive cached file")
            .that(directGlobalCheck.getProcessedCount())
            .isEqualTo(2);
    }

    /**
     * Checks that cached files do not invoke {@code BeforeExecutionFileFilter} when no global
     * stateful check is configured.
     * Cannot use {@code verify} because it asserts internal filter invocation counts.
     */
    @Test
    public void testCacheSkipsBeforeExecutionFilterWithoutGlobalCheck() throws Exception {
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        final Checker checker = createChecker(checkerConfig);
        checker.addFileSetCheck(new CountingFileSetCheck());
        final int[] filterCallCount = {0};
        checker.addBeforeExecutionFileFilter(uri -> {
            filterCallCount[0]++;
            return true;
        });
        final List<File> files = Collections.singletonList(createTempFile("input", ".java"));

        checker.process(files);
        checker.process(files);
        checker.destroy();

        assertWithMessage("BeforeExecutionFileFilter should not run on cached file without global"
                + " check")
            .that(filterCallCount[0])
            .isEqualTo(1);
    }

    /**
     * Checks that cached files excluded by global check {@code fileExtensions} are neither
     * processed nor read from disk.
     * Cannot use {@code verify} because it deletes a zero-timestamp cached file to verify disk
     * read avoidance.
     */
    @Test
    public void testCacheSkipsReadingNonMatchingCachedFileForGlobalCheck() throws Exception {
        final DefaultConfiguration checkerConfig = createRootConfig(null);
        checkerConfig.addProperty("cacheFile", createTempFile("cache").getPath());
        checkerConfig.addProperty("fileExtensions", "properties,java");
        final Checker checker = createChecker(checkerConfig);
        final GlobalCountingFileSetCheck globalPropertiesCheck =
                new GlobalCountingFileSetCheck();
        globalPropertiesCheck.setFileExtensions("properties");
        checker.addFileSetCheck(globalPropertiesCheck);

        final File javaFile = createTempFile("deleted", ".java");
        Files.setLastModifiedTime(javaFile.toPath(), FileTime.fromMillis(0));
        final List<File> files = Collections.singletonList(javaFile);

        checker.process(files);
        Files.delete(javaFile.toPath());
        final int errors = checker.process(files);
        checker.destroy();

        assertWithMessage("Non-matching cached file should not be read or report errors")
            .that(errors)
            .isEqualTo(0);
    }

    public static final class CountingAuditListener extends DefaultLogger {

        private int fileStartedCount;
        private int fileFinishedCount;

        public CountingAuditListener() {
            super(OutputStream.nullOutputStream(),
                    AbstractAutomaticBean.OutputStreamOptions.NONE,
                    OutputStream.nullOutputStream(),
                    AbstractAutomaticBean.OutputStreamOptions.NONE);
        }

        @Override
        public void fileStarted(AuditEvent event) {
            fileStartedCount++;
            super.fileStarted(event);
        }

        @Override
        public void fileFinished(AuditEvent event) {
            fileFinishedCount++;
            super.fileFinished(event);
        }

    }

    public static class CountingFileSetCheck extends AbstractFileSetCheck {

        private int processedFileCount;

        @Override
        protected void processFiltered(File file, FileText fileText) {
            processedFileCount++;
        }

        public final int getProcessedFileCount() {
            return processedFileCount;
        }

    }

    @GlobalStatefulCheck
    public static final class GlobalCountingFileSetCheck extends CountingFileSetCheck {

        private boolean shouldThrow;
        private boolean shouldReportViolation;

        public void setShouldThrow(boolean shouldThrow) {
            this.shouldThrow = shouldThrow;
        }

        public void setShouldReportViolation(boolean shouldReportViolation) {
            this.shouldReportViolation = shouldReportViolation;
        }

        @Override
        protected void processFiltered(File file, FileText fileText) {
            super.processFiltered(file, fileText);
            if (shouldThrow) {
                throw new IllegalStateException("simulated failure");
            }
            if (shouldReportViolation) {
                log(1, "test");
            }
        }

    }

    @GlobalStatefulCheck
    public static final class DirectGlobalFileSetCheck implements FileSetCheck {

        private int processedCount;

        public int getProcessedCount() {
            return processedCount;
        }

        @Override
        public void setMessageDispatcher(MessageDispatcher dispatcher) {
            // No-op for test.
        }

        @Override
        public void init() {
            // No-op for test.
        }

        @Override
        public void destroy() {
            // No-op for test.
        }

        @Override
        public void beginProcessing(String charset) {
            // No-op for test.
        }

        @Override
        public SortedSet<Violation> process(File file, FileText fileText) {
            processedCount++;
            return Collections.emptySortedSet();
        }

        @Override
        public void finishProcessing() {
            // No-op for test.
        }

        @Override
        public void configure(Configuration configuration) {
            // No-op for test.
        }

        @Override
        public void contextualize(Context context) {
            // No-op for test.
        }

    }

    public static final class CountingJavaCheck extends AbstractCheck {

        private static int visitCount;

        public static int getVisitCount() {
            return visitCount;
        }

        public static void resetVisitCount() {
            visitCount = 0;
        }

        @Override
        public int[] getDefaultTokens() {
            return new int[] {TokenTypes.CLASS_DEF};
        }

        @Override
        public int[] getAcceptableTokens() {
            return getDefaultTokens();
        }

        @Override
        public int[] getRequiredTokens() {
            return getDefaultTokens();
        }

        @Override
        public void visitToken(DetailAST ast) {
            visitCount++;
        }

    }

}
