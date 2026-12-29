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
import static com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck.MSG_INVALID_PATTERN;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junitpioneer.jupiter.SetSystemProperty;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.DefaultLogger;
import com.puppycrawl.tools.checkstyle.XmlLoader;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AutomaticBean.OutputStreamOptions;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.MessageDispatcher;
import com.puppycrawl.tools.checkstyle.api.SeverityLevel;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.bdd.InlineConfigParser;
import com.puppycrawl.tools.checkstyle.checks.naming.ConstantNameCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class SuppressionFilterTest extends AbstractModuleTestSupport {

    @TempDir
    public File temporaryFolder;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/suppressionfilter";
    }

    @Test
    public void testAccept() throws Exception {
        final String fileName = getPath("InputSuppressionFilterNone.xml");
        final boolean optional = false;
        final SuppressionFilter filter = createSuppressionFilter(fileName, optional);

        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", null);

        assertWithMessage("Audit event should be excepted when there are no suppressions")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testAcceptFalse() throws Exception {
        final String fileName = getPath("InputSuppressionFilterSuppress.xml");
        final boolean optional = false;
        final SuppressionFilter filter = createSuppressionFilter(fileName, optional);

        final Violation violation = new Violation(1, 1, null, "msg", null,
                SeverityLevel.ERROR, null, getClass(), null);
        final AuditEvent ev = new AuditEvent(this, "FirstTest.java", violation);

        assertWithMessage("Audit event should be rejected when there is a matching suppression")
                .that(filter.accept(ev))
                .isFalse();
    }

    @Test
    public void testAcceptOnNullFile() throws CheckstyleException {
        final String fileName = null;
        final boolean optional = false;
        final SuppressionFilter filter = createSuppressionFilter(fileName, optional);

        final AuditEvent ev = new AuditEvent(this, "AnyJava.java", null);
        assertWithMessage("Audit event on null file should be excepted, but was not")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testNonExistentSuppressionFileWithFalseOptional() {
        final String fileName = "non_existent_suppression_file.xml";
        final boolean optional = false;
        final CheckstyleException exc = getExpectedThrowable(
                CheckstyleException.class,
                () -> {
                    createSuppressionFilter(fileName, optional);
                });
        assertWithMessage("Invalid error message")
            .that(exc.getMessage())
            .isEqualTo("Unable to find: " + fileName);
    }

    @Test
    public void testExistingInvalidSuppressionFileWithTrueOptional() throws Exception {
        final String fileName = getPath("InputSuppressionFilterInvalidFile.xml");
        final boolean optional = true;
        final CheckstyleException exc = getExpectedThrowable(
                CheckstyleException.class,
                () -> {
                    createSuppressionFilter(fileName, optional);
                });
        assertWithMessage("Invalid error message")
            .that(exc.getMessage())
            .isEqualTo("Unable to parse " + fileName
                    + " - invalid files or checks or message format for checks: abc");
    }

    @Test
    public void testExistingSuppressionFileWithTrueOptional() throws Exception {
        final String fileName = getPath("InputSuppressionFilterNone.xml");
        final boolean optional = true;
        final SuppressionFilter filter = createSuppressionFilter(fileName, optional);

        final AuditEvent ev = new AuditEvent(this, "AnyFile.java", null);

        assertWithMessage("Suppression file with true optional was not accepted")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testNonExistentSuppressionFileWithTrueOptional() throws Exception {
        final String fileName = "non_existent_suppression_file.xml";
        final boolean optional = true;
        final SuppressionFilter filter = createSuppressionFilter(fileName, optional);

        final AuditEvent ev = new AuditEvent(this, "AnyFile.java", null);

        assertWithMessage("Should except event when suppression file does not exist")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testNonExistentSuppressionUrlWithTrueOptional() throws Exception {
        final String fileName =
                "https://checkstyle.org/non_existent_suppression.xml";
        final boolean optional = true;
        final SuppressionFilter filter = createSuppressionFilter(fileName, optional);

        final AuditEvent ev = new AuditEvent(this, "AnyFile.java", null);

        assertWithMessage("Should except event when suppression file url does not exist")
                .that(filter.accept(ev))
                .isTrue();
    }

    @Test
    public void testUseCacheLocalFileExternalResourceContentDoesNotChange() throws Exception {
        final DefaultConfiguration filterConfig = createModuleConfig(SuppressionFilter.class);
        filterConfig.addProperty("file", getPath("InputSuppressionFilterNone.xml"));

        final DefaultConfiguration checkerConfig = createRootConfig(filterConfig);
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File cacheFile = new File(temporaryFolder, uniqueFileName);
        checkerConfig.addProperty("cacheFile", cacheFile.getPath());

        final File filePath = new File(temporaryFolder, uniqueFileName);

        execute(checkerConfig, filePath.toString());
        // One more time to use cache.
        execute(checkerConfig, filePath.toString());
    }

    @Test
    public void testUseCacheRemoteFileExternalResourceContentDoesNotChange() throws Exception {
        final String[] urlCandidates = {
            "https://checkstyle.org/files/suppressions_none.xml",
            "https://raw.githubusercontent.com/checkstyle/checkstyle/master/src/site/resources/"
                + "files/suppressions_none.xml",
        };

        String urlForTest = null;
        for (String url : urlCandidates) {
            if (isConnectionAvailableAndStable(url)) {
                urlForTest = url;
                break;
            }
        }

        assumeTrue(urlForTest != null, "No Internet connection.");
        final DefaultConfiguration firstFilterConfig = createModuleConfig(SuppressionFilter.class);
        // -@cs[CheckstyleTestMakeup] need to test dynamic property
        firstFilterConfig.addProperty("file", urlForTest);

        final DefaultConfiguration firstCheckerConfig = createRootConfig(firstFilterConfig);
        final String uniqueFileName1 = "junit_" + UUID.randomUUID() + ".java";
        final File cacheFile = new File(temporaryFolder, uniqueFileName1);
        firstCheckerConfig.addProperty("cacheFile", cacheFile.getPath());

        final String uniqueFileName2 = "file_" + UUID.randomUUID() + ".java";
        final File pathToEmptyFile = new File(temporaryFolder, uniqueFileName2);

        execute(firstCheckerConfig, pathToEmptyFile.toString());

        // One more time to use cache.
        final DefaultConfiguration secondFilterConfig =
            createModuleConfig(SuppressionFilter.class);
        // -@cs[CheckstyleTestMakeup] need to test dynamic property
        secondFilterConfig.addProperty("file", urlForTest);

        final DefaultConfiguration secondCheckerConfig = createRootConfig(secondFilterConfig);
        secondCheckerConfig.addProperty("cacheFile", cacheFile.getPath());

        execute(secondCheckerConfig, pathToEmptyFile.toString());
    }

    private static boolean isConnectionAvailableAndStable(String url) throws Exception {
        boolean available = false;

        if (isUrlReachable(url)) {
            final int attemptLimit = 5;
            int attemptCount = 0;

            while (attemptCount <= attemptLimit) {
                try (InputStream stream = URI.create(url).toURL().openStream()) {
                    // Attempt to read a byte in order to check whether file content is available
                    available = stream.read() != -1;
                    break;
                }
                catch (IOException exc) {
                    if (attemptCount < attemptLimit && exc.getMessage()
                            .contains("Unable to read")) {
                        attemptCount++;
                        available = false;
                        // wait for bad / disconnection time to pass
                        TimeUnit.SECONDS.sleep(1);
                    }
                    else {
                        throw exc;
                    }
                }
            }
        }
        return available;
    }

    private static boolean isUrlReachable(String url) {
        boolean result = true;
        try {
            final URL verifiableUrl = URI.create(url).toURL();
            final HttpURLConnection urlConnect = (HttpURLConnection) verifiableUrl.openConnection();
            urlConnect.getContent();
        }
        catch (IOException ignored) {
            result = false;
        }
        return result;
    }

    private static SuppressionFilter createSuppressionFilter(String fileName, boolean optional)
            throws CheckstyleException {
        final SuppressionFilter suppressionFilter = new SuppressionFilter();
        suppressionFilter.setFile(fileName);
        suppressionFilter.setOptional(optional);
        suppressionFilter.finishLocalSetup();
        return suppressionFilter;
    }

    @Test
    public void testXpathSuppression() throws Exception {
        final String[] inputFiles = {
            "InputSuppressionFilter1.java",
            "InputSuppressionFilter2.java",
            "InputSuppressionFilter3.java",
            "InputSuppressionFilter4.java",
            "InputSuppressionFilter5.java",
            "InputSuppressionFilter6.java",
        };
        final String pattern = "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$";
        final String[] expected = {
            "20:29: " + getCheckMessage(ConstantNameCheck.class, MSG_INVALID_PATTERN,
                    "different_name_than_suppression", pattern),
        };
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        for (String inputFile : inputFiles) {
            verifyFilterWithInlineConfigParser(getPath(inputFile), expected, suppressed);
        }
    }

    @Test
    public void testSuppression2() throws Exception {
        final String pattern = "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$";
        final String[] expected = {
            "20:29: " + getCheckMessage(ConstantNameCheck.class,
                                        MSG_INVALID_PATTERN, "bad_name", pattern),
        };
        final String[] suppressed = {
            "20:29: " + getCheckMessage(ConstantNameCheck.class,
                                        MSG_INVALID_PATTERN, "bad_name", pattern),

        };
        verifyFilterWithInlineConfigParser(getPath("InputSuppressionFilter7.java"),
                                           expected, removeSuppressed(expected, suppressed));
    }

    @Test
    public void testSuppression3() throws Exception {
        final String pattern = "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$";
        final String[] expected = {
            "20:29: " + getCheckMessage(ConstantNameCheck.class,
                                        MSG_INVALID_PATTERN, "bad_name", pattern),
        };
        final String[] suppressed = CommonUtil.EMPTY_STRING_ARRAY;
        verifyFilterWithInlineConfigParser(getPath("InputSuppressionFilter8.java"),
                                           expected, removeSuppressed(expected, suppressed));
    }

    /**
     * Tests that the suppressions that matched no violation are reported.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnused() throws Exception {
        final String suppressionsFile = getPath("InputSuppressionFilterUnused.xml");
        final SuppressionFilter filter = createSuppressionFilter(suppressionsFile, false);
        filter.setReportUnused(true);
        final Violation violation = new Violation(21, 29, null, "msg", null,
                SeverityLevel.ERROR, null, ConstantNameCheck.class, null);
        final AuditEvent event = new AuditEvent(this,
                "InputSuppressionFilterUnused.java", violation);

        assertWithMessage("Audit event should be rejected by the matching suppressions")
                .that(filter.accept(event))
                .isFalse();

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = new File(suppressionsFile).getAbsolutePath();
        assertWithMessage("Unused suppressions should be reported on the suppressions file")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 9",
                        "error " + fileName + " 10", "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that {@code suppress-xpath} entries, which need the AST and are used by
     * {@code SuppressionXpathFilter}, neither filter events nor are reported as unused.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIgnoresXpathSuppressions() throws Exception {
        final String suppressionsFile = getPath("InputSuppressionFilterWithXpath.xml");
        final SuppressionFilter filter = createSuppressionFilter(suppressionsFile, false);
        filter.setReportUnused(true);
        final Violation constantName = new Violation(21, 29, null, "msg", null,
                SeverityLevel.ERROR, null, ConstantNameCheck.class, null);
        final Violation memberName = new Violation(22, 9, null, "msg", null,
                SeverityLevel.ERROR, null, MemberNameCheck.class, null);

        assertWithMessage("Audit event should be rejected by the suppress element")
                .that(filter.accept(new AuditEvent(this,
                        "InputSuppressionFilterUnused.java", constantName)))
                .isFalse();
        assertWithMessage("Audit event should not be rejected by the suppress-xpath element")
                .that(filter.accept(new AuditEvent(this,
                        "InputSuppressionFilterUnused.java", memberName)))
                .isTrue();

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("The suppress-xpath element should not be reported as unused")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that two unused suppressions on the same line are both reported, each at the
     * column where its start tag ends. The reports are compared by line and column, so
     * without the column they would be merged into one.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedOnSameLine() throws Exception {
        final String suppressionsFile = getPath("InputSuppressionFilterUnusedSameLine.xml");
        final SuppressionFilter filter = createSuppressionFilter(suppressionsFile, false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = new File(suppressionsFile).getAbsolutePath();
        assertWithMessage("Both unused suppressions on line 7 should be reported")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 7",
                        "error " + fileName + " 7", "finished " + fileName)
                .inOrder();
        assertWithMessage("Each suppression should be reported where its start tag ends")
                .that(dispatcher.columns)
                .containsExactly(35, 68)
                .inOrder();
    }

    /**
     * Tests that an unused suppression from an external entity is reported at its line in
     * the file of the entity, not at that line in the suppressions file.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testReportUnusedFromExternalEntity() throws Exception {
        final String suppressionsFile = getPath("InputSuppressionFilterUnusedEntity.xml");
        final SuppressionFilter filter = createSuppressionFilter(suppressionsFile, false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = new File(suppressionsFile).getAbsolutePath();
        final String entityFileName =
                new File(getPath("InputSuppressionFilterUnusedEntityPart.xml")).getAbsolutePath();
        assertWithMessage("Each unused suppression should be reported in its own file")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 9",
                        "finished " + fileName, "started " + entityFileName,
                        "error " + entityFileName + " 2", "finished " + entityFileName);
    }

    /**
     * Tests that an unused suppression from an external entity that is not a file on the
     * file system, here an entry of a jar, is not reported, while the unused suppression
     * of the suppressions file itself still is.
     *
     * @param tempDir a temporary directory for the jar and the suppressions file.
     * @throws Exception if an error occurs.
     */
    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testReportUnusedSkipsEntityThatIsNotLocalFile(@TempDir Path tempDir)
            throws Exception {
        final Path jar = tempDir.resolve("suppressions.jar");
        try (FileSystem jarFileSystem =
                     FileSystems.newFileSystem(jar, Map.of("create", "true"))) {
            Files.writeString(jarFileSystem.getPath("part.xml"),
                    "<suppress checks=\"UnusedInJar\"/>\n");
        }
        final String entityUri = "jar:" + jar.toUri() + "!/part.xml";
        final Path suppressions = tempDir.resolve("suppressions.xml");
        Files.writeString(suppressions, String.join("\n",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
                "<!DOCTYPE suppressions PUBLIC",
                "    \"-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN\"",
                "    \"com/puppycrawl/tools/checkstyle/suppressions_1_2.dtd\" [",
                "    <!ENTITY part SYSTEM \"" + entityUri + "\">",
                "]>",
                "<suppressions>",
                "  <suppress checks=\"UnusedInMainFile\"/>",
                "  &part;",
                "</suppressions>",
                ""));
        final SuppressionFilter filter;
        // The parser reads the entity through the cached jar file opened here, which
        // must be closed so that, on Windows, the temporary directory can be deleted.
        try (JarFile cachedJar = ((JarURLConnection) URI.create(entityUri).toURL()
                .openConnection()).getJarFile()) {
            filter = createSuppressionFilter(suppressions.toString(), false);
            assertWithMessage("The entity should be read from the jar")
                    .that(cachedJar.getEntry("part.xml"))
                    .isNotNull();
        }
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = suppressions.toAbsolutePath().toString();
        assertWithMessage("Only the unused suppression of the local file should be reported")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 8",
                        "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that unused suppressions of a file given by a relative path are reported
     * with the absolute path of the file.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedWithRelativePath() throws Exception {
        final String relativePath = "src/test/resources/" + getPackageLocation()
                + "/InputSuppressionFilterAllUsed.xml";
        final SuppressionFilter filter = createSuppressionFilter(relativePath, false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = new File(relativePath).getAbsolutePath();
        assertWithMessage("Unused suppressions should be reported with the absolute path")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 7",
                        "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that nothing is reported when every suppression matched a violation.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedWhenAllSuppressionsAreUsed() throws Exception {
        final SuppressionFilter filter =
                createSuppressionFilter(getPath("InputSuppressionFilterAllUsed.xml"), false);
        filter.setReportUnused(true);
        final Violation violation = new Violation(21, 29, null, "msg", null,
                SeverityLevel.ERROR, null, ConstantNameCheck.class, null);
        final AuditEvent event = new AuditEvent(this,
                "InputSuppressionFilterUnused.java", violation);

        assertWithMessage("Audit event should be rejected by the matching suppression")
                .that(filter.accept(event))
                .isFalse();

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Nothing should be reported when every suppression is used")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that unused suppressions are not reported by default.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testUnusedSuppressionsAreNotReportedByDefault() throws Exception {
        final SuppressionFilter filter =
                createSuppressionFilter(getPath("InputSuppressionFilterUnused.xml"), false);
        final AuditEvent event = new AuditEvent(this, "Other.java", null);

        assertWithMessage("Audit event should be accepted")
                .that(filter.accept(event))
                .isTrue();

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Unused suppressions should not be reported by default")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that nothing is reported without a suppressions file.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedWithoutFile() throws Exception {
        final SuppressionFilter filter = createSuppressionFilter(null, false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Nothing should be reported without a suppressions file")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that unused suppressions of a classpath resource are not reported.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedForClasspathResource() throws Exception {
        final SuppressionFilter filter = createSuppressionFilter(
                getPackageLocation() + "/InputSuppressionFilterUnused.xml", false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Unused suppressions of a classpath resource should not be reported")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that nothing is reported when the suppressions location is not a valid path
     * on the file system, as a URL is on Windows.
     */
    @Test
    public void testReportUnusedForInvalidPath() {
        final SuppressionFilter filter = new SuppressionFilter();
        filter.setFile("invalid" + Character.MIN_VALUE + "path.xml");
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Nothing should be reported for a location that is not a valid path")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that unused suppressions are reported when the suppressions file is given
     * as a {@code file:} URL, as it is a file on the file system.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedForFileUrl() throws Exception {
        final File suppressionsFile = new File(getPath("InputSuppressionFilterUnused.xml"));
        final SuppressionFilter filter = createSuppressionFilter(
                suppressionsFile.toURI().toString(), false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = suppressionsFile.getAbsolutePath();
        assertWithMessage("Unused suppressions of a file URL should be reported")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 7",
                        "error " + fileName + " 8", "error " + fileName + " 9",
                        "error " + fileName + " 10", "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that nothing is reported when the suppressions file is given as a URL
     * that is not a {@code file:} URL.
     */
    @Test
    public void testReportUnusedForWebUrl() {
        final SuppressionFilter filter = new SuppressionFilter();
        filter.setFile("https://checkstyle.org/suppressions.xml");
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Nothing should be reported for a URL that is not a file URL")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that nothing is reported for a {@code file:} URL that does not name a path,
     * here because it has a query.
     */
    @Test
    public void testReportUnusedForFileUrlWithQuery() {
        final SuppressionFilter filter = new SuppressionFilter();
        filter.setFile("file:///suppressions.xml?query");
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Nothing should be reported for a file URL that names no path")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that nothing is reported for a {@code file:} URL that names a directory,
     * as only a suppressions file is reported.
     *
     * @param tempDir a temporary directory.
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedForFileUrlOfDirectory(@TempDir Path tempDir) throws Exception {
        final SuppressionFilter filter =
                createSuppressionFilter(getPath("InputSuppressionFilterUnused.xml"), false);
        filter.setReportUnused(true);
        filter.setFile(tempDir.toUri().toString());

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Nothing should be reported for a file URL of a directory")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that nothing is reported for a {@code file:} URL with a host, as it does not
     * name a local file. Here the host is the first directory of the path of an existing
     * file, so reading the URL as a path would find that file. On Windows such a URL
     * names a network path instead.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    @DisabledOnOs(OS.WINDOWS)
    public void testReportUnusedForFileUrlWithHost() throws Exception {
        final String fileName = getPath("InputSuppressionFilterUnused.xml");
        final SuppressionFilter filter = createSuppressionFilter(fileName, false);
        filter.setReportUnused(true);
        filter.setFile("file:/" + new File(fileName).getAbsolutePath());

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("Nothing should be reported for a file URL with a host")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Tests that unused suppressions are reported when the suppressions file is given
     * as a relative {@code file:} URL, which names a path relative to the current
     * directory, as the suppressions are loaded from there.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedForRelativeFileUrl() throws Exception {
        final File suppressionsFile = new File(getPath("InputSuppressionFilterUnused.xml"));
        final String relativePath = Path.of("").toAbsolutePath()
                .relativize(suppressionsFile.toPath().toAbsolutePath())
                .toString().replace('\\', '/');
        final SuppressionFilter filter =
                createSuppressionFilter("file:" + relativePath, false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = suppressionsFile.getAbsolutePath();
        assertWithMessage("Unused suppressions of a relative file URL should be reported")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 7",
                        "error " + fileName + " 8", "error " + fileName + " 9",
                        "error " + fileName + " 10", "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that an unused suppression from an external entity given as a {@code file:} URL
     * with characters that a URI does not allow, which the parser accepts, is reported in
     * the file of the entity.
     *
     * @param tempDir a temporary directory for the suppressions files.
     * @throws Exception if an error occurs.
     */
    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testReportUnusedFromEntityWithBracesInUrl(@TempDir Path tempDir)
            throws Exception {
        final Path part = tempDir.resolve("part{1}.xml");
        Files.writeString(part, "<suppress checks=\"UnusedInEntity\"/>\n");
        final Path suppressions = writeEntitySuppressions(tempDir,
                tempDir.toUri() + "part{1}.xml", "  &part;");
        final SuppressionFilter filter =
                createSuppressionFilter(suppressions.toString(), false);
        filter.setReportUnused(true);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = part.toAbsolutePath().toString();
        assertWithMessage("The unused suppression should be reported in the entity file")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 1",
                        "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that a suppression of an external entity that is included twice is not
     * reported as a repeat, as it is the same suppression at the same place.
     *
     * @param tempDir a temporary directory for the suppressions files.
     * @throws Exception if an error occurs.
     */
    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testReportUnusedEntityIncludedTwice(@TempDir Path tempDir) throws Exception {
        Files.writeString(tempDir.resolve("part.xml"),
                "<suppress checks=\"ConstantNameCheck\"/>\n");
        final Path suppressions = writeEntitySuppressions(tempDir,
                tempDir.resolve("part.xml").toUri().toString(), "  &part;\n  &part;");
        final SuppressionFilter filter =
                createSuppressionFilter(suppressions.toString(), false);
        filter.setReportUnused(true);
        final Violation violation = new Violation(21, 29, null, "msg", null,
                SeverityLevel.ERROR, null, ConstantNameCheck.class, null);
        final AuditEvent event = new AuditEvent(this,
                "InputSuppressionFilterUnused.java", violation);

        assertWithMessage("Audit event should be rejected by the suppression of the entity")
                .that(filter.accept(event))
                .isFalse();

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        assertWithMessage("The used suppression of the entity should not be reported")
                .that(dispatcher.calls)
                .isEmpty();
    }

    /**
     * Writes a suppressions file that includes an external entity.
     *
     * @param directory the directory of the suppressions file.
     * @param entityUrl the URL of the entity.
     * @param references the references to the entity in the suppressions.
     * @return the path of the suppressions file.
     * @throws IOException if the file cannot be written.
     */
    private static Path writeEntitySuppressions(Path directory, String entityUrl, String references)
            throws IOException {
        final Path suppressions = directory.resolve("suppressions.xml");
        Files.writeString(suppressions, String.join("\n",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
                "<!DOCTYPE suppressions PUBLIC",
                "    \"-//Checkstyle//DTD SuppressionFilter Configuration 1.2//EN\"",
                "    \"com/puppycrawl/tools/checkstyle/suppressions_1_2.dtd\" [",
                "    <!ENTITY part SYSTEM \"" + entityUrl + "\">",
                "]>",
                "<suppressions>",
                references,
                "</suppressions>",
                ""));
        return suppressions;
    }

    @Test
    public void testReportUnusedThroughChecker() throws Exception {
        final String inputFile = getPath("InputSuppressionFilterUnused.java");
        final String suppressionsFile =
                new File(getPath("InputSuppressionFilterUnused.xml")).getAbsolutePath();
        final DefaultConfiguration config =
                InlineConfigParser.parse(inputFile).createConfiguration();
        final Checker checker = createChecker(config);
        final String message = new Violation(0, "com.puppycrawl.tools.checkstyle.filters.messages",
                SuppressionFilter.MSG_KEY_UNUSED, CommonUtil.EMPTY_OBJECT_ARRAY, null,
                SuppressionFilter.class, null).getViolation();

        verify(checker, new File[] {new File(inputFile)}, Map.of(
                inputFile, List.of(),
                suppressionsFile, List.of("9:81: " + message, "10:65: " + message)));
    }

    /**
     * Runs the same checker twice. The suppressions used in the first run are not used
     * in the second, over a file they do not match, so the second run reports them too.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedForEachRunOfChecker() throws Exception {
        final String inputFile = getPath("InputSuppressionFilterUnused.java");
        final String secondInputFile = getPath("InputSuppressionFilterUnusedSecondRun.java");
        final DefaultConfiguration config =
                InlineConfigParser.parse(inputFile).createConfiguration();
        final Checker checker = createChecker(config);

        assertWithMessage("The first run should report the suppressions at lines 9 and 10")
                .that(checker.process(List.of(new File(inputFile))))
                .isEqualTo(2);
        assertWithMessage("The second run should report all four suppressions")
                .that(checker.process(List.of(new File(secondInputFile))))
                .isEqualTo(4);
    }

    /**
     * Tests that a suppress that repeats an earlier one is reported, because the earlier
     * one already suppresses its violations.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedReportsRepeatedSuppression() throws Exception {
        final String suppressionsFile = getPath("InputSuppressionFilterUnusedRepeated.xml");
        final SuppressionFilter filter = createSuppressionFilter(suppressionsFile, false);
        filter.setReportUnused(true);
        final Violation violation = new Violation(21, 29, null, "msg", null,
                SeverityLevel.ERROR, null, ConstantNameCheck.class, null);
        final AuditEvent event = new AuditEvent(this,
                "InputSuppressionFilterUnused.java", violation);

        assertWithMessage("Audit event should be rejected by the repeated suppressions")
                .that(filter.accept(event))
                .isFalse();

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = new File(suppressionsFile).getAbsolutePath();
        assertWithMessage("Only the repeated suppression should be reported")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 8",
                        "finished " + fileName)
                .inOrder();
    }

    /**
     * Tests that the unused suppressions are reported with the severity set by the
     * {@code severity} property.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedWithSeverity() throws Exception {
        final SuppressionFilter filter = createSuppressionFilter(
                getPath("InputSuppressionFilterUnused.xml"), false);
        filter.setReportUnused(true);
        filter.setSeverity(SeverityLevel.WARNING);

        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);

        assertWithMessage("Unused suppressions should be reported with the configured severity")
                .that(dispatcher.severities)
                .containsExactly(SeverityLevel.WARNING, SeverityLevel.WARNING,
                        SeverityLevel.WARNING, SeverityLevel.WARNING);
    }

    /**
     * Tests that the unused suppressions take the severity of {@code Checker}, like checks,
     * so that a warning is not counted as an error.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedTakesSeverityOfChecker() throws Exception {
        final DefaultConfiguration filterConfig = createModuleConfig(SuppressionFilter.class);
        filterConfig.addProperty("file", getPath("InputSuppressionFilterUnused.xml"));
        filterConfig.addProperty("reportUnused", "true");
        final DefaultConfiguration checkerConfig = createRootConfig(filterConfig);
        checkerConfig.addProperty("severity", "warning");
        final Checker checker = createChecker(checkerConfig);
        final List<SeverityLevel> severities = new ArrayList<>();
        checker.addListener(new DefaultLogger(OutputStream.nullOutputStream(),
                OutputStreamOptions.CLOSE) {
            @Override
            public void addError(AuditEvent event) {
                severities.add(event.getSeverityLevel());
            }
        });

        assertWithMessage("Unused suppressions with the warning severity should not be errors")
                .that(checker.process(List.of(new File(getPath(
                        "InputSuppressionFilterUnused.java")))))
                .isEqualTo(0);
        assertWithMessage("All four suppressions should be reported as warnings")
                .that(severities)
                .containsExactly(SeverityLevel.WARNING, SeverityLevel.WARNING,
                        SeverityLevel.WARNING, SeverityLevel.WARNING);
    }

    /**
     * Tests that a suppression matching the suppressions file does not hide the reports
     * of the unused suppressions, which are not passed to the filters.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testReportUnusedIsNotHiddenBySuppressions() throws Exception {
        final String inputFile = getPath("InputSuppressionFilterUnusedNotHidden.java");
        final String suppressionsFile =
                new File(getPath("InputSuppressionFilterUnusedNotHidden.xml")).getAbsolutePath();
        final DefaultConfiguration config =
                InlineConfigParser.parse(inputFile).createConfiguration();
        final Checker checker = createChecker(config);
        final String message = new Violation(0, "com.puppycrawl.tools.checkstyle.filters.messages",
                SuppressionFilter.MSG_KEY_UNUSED, CommonUtil.EMPTY_OBJECT_ARRAY, null,
                SuppressionFilter.class, null).getViolation();

        verify(checker, new File[] {new File(inputFile)}, Map.of(
                inputFile, List.of(),
                suppressionsFile, List.of("8:42: " + message, "9:90: " + message)));
    }

    /**
     * Tests that the suppresses are not recorded as used while {@code reportUnused} is off,
     * so that the default mode keeps no state. A suppress that matched while it was off is
     * reported once it is turned on.
     *
     * @throws Exception if an error occurs.
     */
    @Test
    public void testUsageIsNotRecordedWhenReportUnusedIsOff() throws Exception {
        final String suppressionsFile = getPath("InputSuppressionFilterUnused.xml");
        final SuppressionFilter filter = createSuppressionFilter(suppressionsFile, false);
        final Violation violation = new Violation(21, 29, null, "msg", null,
                SeverityLevel.ERROR, null, ConstantNameCheck.class, null);
        final AuditEvent event = new AuditEvent(this,
                "InputSuppressionFilterUnused.java", violation);

        assertWithMessage("Audit event should be rejected by the matching suppressions")
                .that(filter.accept(event))
                .isFalse();

        filter.setReportUnused(true);
        final RecordingDispatcher dispatcher = new RecordingDispatcher();
        filter.finishProcessing(dispatcher);
        final String fileName = new File(suppressionsFile).getAbsolutePath();
        assertWithMessage("A suppress matched while reportUnused was off should not count")
                .that(dispatcher.calls)
                .containsExactly("started " + fileName, "error " + fileName + " 7",
                        "error " + fileName + " 8", "error " + fileName + " 9",
                        "error " + fileName + " 10", "finished " + fileName)
                .inOrder();
    }

    /** Records the calls of the filter to a message dispatcher. */
    private static final class RecordingDispatcher implements MessageDispatcher {

        /** The recorded calls. */
        private final List<String> calls = new ArrayList<>();

        /** The severities of the recorded violations. */
        private final List<SeverityLevel> severities = new ArrayList<>();

        /** The columns of the recorded violations. */
        private final List<Integer> columns = new ArrayList<>();

        @Override
        public void fireFileStarted(String fileName) {
            calls.add("started " + fileName);
        }

        @Override
        public void fireFileFinished(String fileName) {
            calls.add("finished " + fileName);
        }

        @Override
        public void fireErrors(String fileName, SortedSet<Violation> errors) {
            errors.forEach(error -> {
                calls.add("error " + fileName + " " + error.getLineNo());
                severities.add(error.getSeverityLevel());
                columns.add(error.getColumnNo());
            });
        }

    }

}
