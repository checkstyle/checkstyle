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

package com.puppycrawl.tools.checkstyle.checks.header;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.header.MultiFileRegexpHeaderCheck.MSG_HEADER_MISMATCH;
import static com.puppycrawl.tools.checkstyle.checks.header.MultiFileRegexpHeaderCheck.MSG_HEADER_MISSING;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.utils.CommonUtil.EMPTY_STRING_ARRAY;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;

/**
 * Tests for {@link MultiFileRegexpHeaderCheck}.
 *
 * <p>
 * IMPORTANT TEST CONFIGURATION NOTE:
 * Test input files (like {@code Input...Config.java}) are loaded relative to
 * {@link #getPackageLocation()}. The check itself uses paths to header template
 * files. If a Java test input file's path is mistakenly used as a header
 * template path for the check, it will cause errors.
 * Always use distinct paths for test input files versus header template files.
 * </p>
 */
public class MultiFileRegexpHeaderCheckTest extends AbstractModuleTestSupport {

    @TempDir
    public File temporaryFolder;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/header/regexpheader";
    }

    @Test
    public void testSetHeaderUriNotSupport() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class,
                        () -> {
                            verifyWithInlineConfigParser(
                                    getPath("InputRegexpHeaderMultiFileUriNotSupported.java"),
                                    EMPTY_STRING_ARRAY);
                        });
        assertWithMessage("Invalid exception message")
                .that(exc.getMessage())
                .isEqualTo("cannot initialize module"
                        + " com.puppycrawl.tools.checkstyle.checks.header"
                        + ".MultiFileRegexpHeaderCheck");
        assertWithMessage("Invalid cause exception message")
                .that(exc)
                .hasCauseThat()
                .hasCauseThat()
                .hasCauseThat()
                .hasMessageThat()
                .isEqualTo("unable to load header file file://test");
    }

    /**
     * Checks that omitting {@code headerFiles} leaves external resource locations empty.
     * Cannot use {@code verify} because {@code verify} does not assert
     * {@code getExternalResourceLocations()}.
     */
    @Test
    public void testSetHeaderFilesNull() throws CheckstyleException {
        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);

        final MultiFileRegexpHeaderCheck instance = new MultiFileRegexpHeaderCheck();

        instance.configure(checkConfig);

        assertWithMessage(
                "Expected no header files to be configured when"
                + " 'headerFiles' property is not set")
            .that(instance.getExternalResourceLocations())
            .isEmpty();
    }

    /**
     * Checks that blank {@code headerFiles} leaves external resource locations empty.
     * Cannot use {@code verify} because {@code verify} does not assert
     * {@code getExternalResourceLocations()}.
     */
    @Test
    public void testSetHeaderFilesIsBlank() throws CheckstyleException {
        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles", " , ");

        final MultiFileRegexpHeaderCheck instance = new MultiFileRegexpHeaderCheck();

        instance.configure(checkConfig);

        assertWithMessage(
                "Expected no header files to be configured for a blank input string")
            .that(instance.getExternalResourceLocations())
            .isEmpty();
    }

    @Test
    public void testEmptyFilename() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles", "");

        final MultiFileRegexpHeaderCheck instance = new MultiFileRegexpHeaderCheck();
        instance.configure(checkConfig);
        assertWithMessage(
                "Expected no header files to be configured for an empty input string")
            .that(instance.getExternalResourceLocations())
            .isEmpty();

        verify(checkConfig, getPath("InputRegexpHeaderDefaultConfig.java"), EMPTY_STRING_ARRAY);
    }

    @Test
    public void testDefaultConfiguration() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderDefaultConfigConfig.java"),
                getPath("InputRegexpHeaderDefaultConfig.java"),
                EMPTY_STRING_ARRAY);
    }

    @Test
    public void testAllHeaderLinesMatchedWithEmptyLine() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles", getPath("InputRegexpHeaderNewLines.header"));

        final MultiFileRegexpHeaderCheck checkInstance = new MultiFileRegexpHeaderCheck();
        checkInstance.configure(checkConfig);

        final String[] expected = {
            "3: " + getCheckMessage(MSG_HEADER_MISMATCH, "^$",
                    getPath("InputRegexpHeaderNewLines.header")),
        };
        verify(checkConfig,
                getPath("InputRegexpHeaderConsecutiveNewLines.java"), expected);
    }

    @Test
    public void testEmptyHeaderFile() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class,
                        () -> {
                            verifyWithInlineConfigParser(
                                    getPath("InputRegexpHeaderMultiFileEmptyHeaderFile.java"),
                                    EMPTY_STRING_ARRAY);
                        });
        assertWithMessage("Invalid exception message")
                .that(exc.getMessage())
                .isEqualTo("cannot initialize module"
                        + " com.puppycrawl.tools.checkstyle.checks.header"
                        + ".MultiFileRegexpHeaderCheck");
        assertWithMessage("Unexpected exception message")
                .that(exc)
                .hasCauseThat()
                .hasCauseThat()
                .hasCauseThat()
                .hasMessageThat()
                .contains("Header file is empty: ");
    }

    @Test
    public void testRegexpHeader() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles", getPath("InputRegexpHeader.header"));

        final MultiFileRegexpHeaderCheck checkInstance = new MultiFileRegexpHeaderCheck();
        checkInstance.configure(checkConfig);

        final String[] expected = {
            "1: " + getCheckMessage(MSG_HEADER_MISMATCH, "^/*$",
                    getPath("InputRegexpHeader.header")),
        };
        verify(checkConfig, getPath("InputRegexpHeaderNonMatching.java"),
                expected);
    }

    @Test
    public void testRegexpHeaderUrl() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles", getUriString("InputRegexpHeader.header"));

        final MultiFileRegexpHeaderCheck checkInstance = new MultiFileRegexpHeaderCheck();
        checkInstance.configure(checkConfig);

        final String[] expected = {
            "1: " + getCheckMessage(MSG_HEADER_MISMATCH, "^/*$",
                    getUriString("InputRegexpHeader.header")),
        };
        verify(checkConfig, getPath("InputRegexpHeaderNonMatching.java"),
                expected);
    }

    @Test
    public void testInlineRegexpHeaderConsecutiveNewlinesThroughConfigFile() throws Exception {
        final String[] expected = {
            "3: " + getCheckMessage(MSG_HEADER_MISMATCH, "^$",
                    getUriString("InputRegexpHeaderNewLines.header")),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderNewlinesThroughConfigFileConfig.java"),
                getPath("InputRegexpHeaderNewlinesThroughConfigFile.java"), expected);
    }

    @Test
    public void testLogFirstMismatchNoMismatch() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles",
                getPath("InputRegexpHeader.header") + ","
                        + getPath("InputRegexpHeader1.header")
        );
        verify(checkConfig, getPath("InputRegexpHeaderIgnore.java"),
                EMPTY_STRING_ARRAY);
    }

    @Test
    public void testHeaderSameSizeAsFileWithMismatch() throws Exception {
        final String[] expected = {
            "2: " + getCheckMessage(MSG_HEADER_MISMATCH, "^// line 2$",
                    getPath("InputRegexpHeaderSameSize.header")),
        };

        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderSameSize.java"),
                getPath("InputRegexpHeaderSameSizeMismatch.java"),
                expected);
    }

    @Test
    public void testAllHeaderLinesMatchedExactly() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderIgnoreExactMatchConfig.java"),
                getPath("InputRegexpHeaderIgnore.java"), EMPTY_STRING_ARRAY);
    }

    @Test
    public void testBlankPatternBranch() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderBlankPatternConfig.java"),
                getPath("InputRegexpHeaderBlankPattern.txt"),
                EMPTY_STRING_ARRAY);
    }

    @Test
    public void testMismatchInMiddleOfHeader() throws Exception {
        final String headerPath = getPath("InputRegexpHeader.header");
        final String[] expected = {
            "2: " + getCheckMessage(MSG_HEADER_MISMATCH, "// .*", headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderMismatchInMiddleConfig.java"),
                getPath("InputRegexpHeaderMismatchInMiddle.txt"), expected);
    }

    @Test
    public void testMismatchInHeaderLine() throws Exception {
        final String headerPath = getPath("InputRegexpHeader.header");
        final String[] expected = {
            "2: " + getCheckMessage(MSG_HEADER_MISMATCH, "// .*", headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderMismatchInHeaderLineConfig.java"),
                getPath("InputRegexpHeaderMismatchInHeaderLine.txt"),
                expected);
    }

    @Test
    public void testNoWarningIfSingleLinedLeft() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderMulti5NoWarningConfig.java"),
                getPath("InputRegexpHeaderMulti5.java"), EMPTY_STRING_ARRAY);
    }

    @Test
    public void testEmptyPatternInHeader() throws Exception {
        final File headerFile = new File(temporaryFolder, "headerFiles.header");
        Files.write(headerFile.toPath(), List.of("", "valid"));

        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles", headerFile.getPath() + "," + headerFile.getPath());

        verify(checkConfig, headerFile.getPath(), EMPTY_STRING_ARRAY);
    }

    /**
     * Checks that {@code getExternalResourceLocations} is empty when no header files are set.
     * Cannot use {@code verify} because {@code verify} does not assert
     * {@code getExternalResourceLocations()}.
     */
    @Test
    public void testGetExternalResourceLocationsWithNoPropertySet() throws Exception {
        final DefaultConfiguration configNoHeaderFiles =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        final MultiFileRegexpHeaderCheck checkNoHeaders = new MultiFileRegexpHeaderCheck();
        checkNoHeaders.configure(configNoHeaderFiles);

        final Set<String> locationsNoHeaders = checkNoHeaders.getExternalResourceLocations();
        assertWithMessage(
                "External locations should be empty when headerFiles property is not set")
            .that(locationsNoHeaders)
            .isEmpty();
    }

    /**
     * Checks that {@code getExternalResourceLocations} returns URIs for all configured header
     * files. Cannot use {@code verify} because {@code verify} does not assert
     * {@code getExternalResourceLocations()}.
     */
    @Test
    public void testGetExternalResourceLocationsFromMultipleFilesSet() throws Exception {
        final DefaultConfiguration configWithHeaderFiles =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        final String header4Path = getPath("InputRegexpHeader4.header");
        final String header1Path = getPath("InputRegexpHeader1.header");
        configWithHeaderFiles.addProperty("headerFiles",
                header4Path + "," + header1Path);

        final MultiFileRegexpHeaderCheck checkWithHeaders = new MultiFileRegexpHeaderCheck();
        checkWithHeaders.configure(configWithHeaderFiles);

        final Set<String> locationsWithHeaders = checkWithHeaders.getExternalResourceLocations();
        assertWithMessage("Should have two external resource locations")
            .that(locationsWithHeaders.size())
            .isEqualTo(2);

        final String expectedUri4 = new File(header4Path).toURI().toASCIIString();
        final String expectedUri1 = new File(header1Path).toURI().toASCIIString();

        assertWithMessage(
                "Locations should include URI for InputRegexpHeader4.header")
            .that(locationsWithHeaders)
            .contains(expectedUri4);
        assertWithMessage(
                "Locations should include URI for InputRegexpHeader1.header")
            .that(locationsWithHeaders)
            .contains(expectedUri1);
    }

    @Test
    public void testAllLinesMatch() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderAllLinesMatchConfig.java"),
                getPath("InputRegexpHeaderAllLinesMatch.txt"),
                EMPTY_STRING_ARRAY);
    }

    @Test
    public void testEmptyPatternMatch() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderEmptyPatternConfig.java"),
                getPath("InputRegexpHeaderEmptyPattern.txt"),
                EMPTY_STRING_ARRAY);
    }

    @Test
    public void testBlankLineMismatch() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderBlankLineMismatch.header");
        final String[] expected = {
            "2: " + getCheckMessage(MSG_HEADER_MISMATCH, "^$", headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderBlankLineMismatchConfig.java"),
                getPath("InputRegexpHeaderBlankLineMismatch.txt"), expected);
    }

    @Test
    public void testMultipleHeaderFilesAllInvalid() throws Exception {
        final File testFile = new File(temporaryFolder, "test.java");
        Files.write(testFile.toPath(), List.of(
            "// Different content",
            "// Not matching any headers"));

        final File header1File = new File(temporaryFolder, "header1.header");
        Files.write(header1File.toPath(), List.of("// Header 1"));

        final File header2File = new File(temporaryFolder, "header2.header");
        Files.write(header2File.toPath(), List.of("// Header 2"));

        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles",
            header1File.getPath() + "," + header2File.getPath());

        final MultiFileRegexpHeaderCheck checkInstance = new MultiFileRegexpHeaderCheck();
        checkInstance.configure(checkConfig);

        final String[] expected = {
            "1: " + getCheckMessage(MSG_HEADER_MISMATCH, "// Header 1",
                    header1File.getPath() + ", " + header2File.getPath()),
        };
        verify(checkConfig, testFile.getPath(), expected);
    }

    @Test
    public void testMultipleHeaderFiles() throws Exception {
        final File headerFile1 = new File(temporaryFolder, "header1.header");
        Files.write(headerFile1.toPath(), List.of("Copyright", "Author: .*", ""));

        final File headerFile2 = new File(temporaryFolder, "header2.header");
        Files.write(headerFile2.toPath(), List.of("License", "Year: \\d{4}", ""));

        final File testFile = new File(temporaryFolder, "TestFile.java");
        Files.write(testFile.toPath(), List.of("Copyright", "Author: John Doe", ""));

        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles",
                headerFile1.getPath() + "," + headerFile2.getPath());

        verify(checkConfig, testFile.getPath(), EMPTY_STRING_ARRAY);
    }

    @Test
    public void testInvalidRegex() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class,
                        () -> {
                            verifyWithInlineConfigParser(
                                    getPath("InputRegexpHeaderMultiFileInvalidRegex.java"),
                                    EMPTY_STRING_ARRAY);
                        });
        assertWithMessage("Invalid exception message")
                .that(exc.getMessage())
                .isEqualTo("cannot initialize module"
                        + " com.puppycrawl.tools.checkstyle.checks.header"
                        + ".MultiFileRegexpHeaderCheck");
        assertWithMessage("Invalid exception message")
                .that(exc)
                .hasCauseThat()
                .hasCauseThat()
                .hasCauseThat()
                .hasMessageThat()
                .isEqualTo("Invalid regex pattern: Invalid regex [a-z");
    }

    @Test
    public void testInvalidFileName() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class,
                        () -> {
                            verifyWithInlineConfigParser(
                                    getPath("InputRegexpHeaderMultiFileInvalidFileName.java"),
                                    EMPTY_STRING_ARRAY);
                        });
        assertWithMessage("Invalid exception message")
                .that(exc.getMessage())
                .isEqualTo("cannot initialize module"
                        + " com.puppycrawl.tools.checkstyle.checks.header"
                        + ".MultiFileRegexpHeaderCheck");
        assertWithMessage("Exception message did not match for invalid file name.")
                .that(exc)
                .hasCauseThat()
                .hasCauseThat()
                .hasCauseThat()
                .hasMessageThat()
                .isEqualTo("Error reading or corrupted header file: UnExisted file");
    }

    @Test
    public void testHeaderMoreLinesThanFile() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderMoreLinesThanFile.header");
        final String[] expected = {
            "1: " + getCheckMessage(MSG_HEADER_MISSING, headerPath, headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderMoreLinesThanFileConfig.java"),
                getPath("InputRegexpHeaderMoreLinesThanFile.txt"), expected);
    }

    @Test
    public void testMismatchLineCondition() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderMismatchLineCondition.header");
        final String[] expected = {
            "2: " + getCheckMessage(MSG_HEADER_MISMATCH,
                "// Second line matches", headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderMismatchLineConditionConfig.java"),
                getPath("InputRegexpHeaderMismatchLineCondition.txt"),
                expected);
    }

    @Test
    public void testMismatchWhenFileSizeEqualsHeaderPatternSize() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderMismatchEqualSize.header");
        final String[] expected = {
            "2: " + getCheckMessage(MSG_HEADER_MISMATCH, "// Second line", headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderMismatchEqualSizeConfig.java"),
                getPath("InputRegexpHeaderMismatchEqualSize.txt"),
                expected);
    }

    @Test
    public void testFindFirstMismatch() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderFindFirstMismatch.header");
        final String[] expected = {
            "2: " + getCheckMessage(MSG_HEADER_MISMATCH, "// Different line",
                    headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderFindFirstMismatchConfig.java"),
                getPath("InputRegexpHeaderFindFirstMismatch.txt"),
                expected);
    }

    @Test
    public void testNoMatchingHeaderFile() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderNoMatchingHeaderFile.header");
        final String[] expected = {
            "1: " + getCheckMessage(MSG_HEADER_MISMATCH, "// Header content", headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderNoMatchingHeaderFileConfig.java"),
                getPath("InputRegexpHeaderNoMatchingHeaderFile.txt"), expected);
    }

    @Test
    public void testNonEmptyPatternsWithMismatchedCardinality() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderMismatchedCardinality.header");
        final String[] expected = {
            "3: " + getCheckMessage(MSG_HEADER_MISMATCH,
                    "// Third line with different pattern", headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderMismatchedCardinalityConfig.java"),
                getPath("InputRegexpHeaderMismatchedCardinality.txt"), expected);
    }

    @Test
    public void testFileFailsWhenShorterThanHeader() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderFileShorterThanHeader.header");
        final String[] expected = {
            "1: " + getCheckMessage(MSG_HEADER_MISSING, headerPath, headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderFileShorterThanHeaderConfig.java"),
                getPath("InputRegexpHeaderFileShorterThanHeader.txt"), expected);
    }

    @Test
    public void testHeaderWithTrailingBlanksFailsWhenFileIsShorter() throws Exception {
        final String headerPath =
                getPath("InputRegexpHeaderTrailingBlanksFileShorter.header");
        final String[] expected = {
            "1: " + getCheckMessage(MSG_HEADER_MISSING, headerPath, headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderTrailingBlanksFileShorterConfig.java"),
                getPath("InputRegexpHeaderTrailingBlanksFileShorter.txt"),
                expected);
    }

    @Test
    public void testFileSizeGreaterThanHeaderPatternSize() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderFileSizeGreaterConfig.java"),
                getPath("InputRegexpHeaderFileSizeGreater.txt"),
                EMPTY_STRING_ARRAY);
    }

    @Test
    public void testFileSizeEqualHeaderPatternSize() throws Exception {
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderFileSizeEqualConfig.java"),
                getPath("InputRegexpHeaderFileSizeEqual.txt"),
                EMPTY_STRING_ARRAY);
    }

    @Test
    public void testSpecificLineMismatch() throws Exception {
        final String headerPath = getPath("InputRegexpHeaderSpecificLineMismatch.header");
        final String[] expected = {
            "3: " + getCheckMessage(MSG_HEADER_MISMATCH, "// Third line with pattern .*",
                    headerPath),
        };
        verifyWithInlineConfigParserSeparateConfigAndTarget(
                getPath("InputRegexpHeaderSpecificLineMismatchConfig.java"),
                getPath("InputRegexpHeaderSpecificLineMismatch.txt"),
                expected);
    }

    @Test
    public void testMultipleHeaderFilesFirstMatchesSecondDoesnt() throws Exception {
        final File matchingHeaderFile = new File(temporaryFolder, "matching.header");
        Files.write(matchingHeaderFile.toPath(), List.of(
            "// This header matches",
            "// The file content"));

        final File nonMatchingHeaderFile = new File(temporaryFolder, "nonMatching.header");
        Files.write(nonMatchingHeaderFile.toPath(), List.of(
            "// This header doesn't match",
            "// Different content"));

        final File testFile = new File(temporaryFolder, "TestFile.java");
        Files.write(testFile.toPath(), List.of(
            "// This header matches",
            "// The file content"));

        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles",
            matchingHeaderFile.getPath() + "," + nonMatchingHeaderFile.getPath());
        verify(checkConfig, testFile.getPath(), EMPTY_STRING_ARRAY);
    }

    @Test
    public void testMultipleHeaderFilesNoneMatch() throws Exception {
        final File matchingHeader = new File(temporaryFolder, "nonMatching1.header");
        Files.write(matchingHeader.toPath(), List.of(
            "// First matching header",
            "// Second matching header"));

        final File nonMatchingHeader = new File(temporaryFolder, "nonMatching2.header");
        Files.write(nonMatchingHeader.toPath(), List.of(
            "// First matching header",
            "// Second no-matching header"));

        final File testFile = new File(temporaryFolder, "TestFile.java");
        Files.write(testFile.toPath(), List.of(
            "// First matching header",
            "// Second matching header"));

        final DefaultConfiguration checkConfig =
                createModuleConfig(MultiFileRegexpHeaderCheck.class);
        checkConfig.addProperty("headerFiles",
            matchingHeader.getPath() + "," + nonMatchingHeader.getPath());

        verify(checkConfig, testFile.getPath(), EMPTY_STRING_ARRAY);
    }

    /**
     * Checks that {@code setHeaderFiles((String) null)} throws {@link IllegalArgumentException}.
     * Cannot use {@code verify} because {@code Configuration} property conversion cannot pass a
     * {@code null} element inside a {@code String...} property.
     */
    @Test
    public void testSetHeaderFilesWithNullPathThrowsException() {
        final MultiFileRegexpHeaderCheck check = new MultiFileRegexpHeaderCheck();

        final IllegalArgumentException thrown =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    check.setHeaderFiles((String) null);
                });
        assertWithMessage("Exception message mismatch for null header path")
                .that(thrown.getMessage()).isEqualTo("Header file is not set: null");
    }

    /**
     * Checks that {@code setHeaderFiles((String[]) null)} leaves external resource locations
     * empty. Cannot use {@code verify} because {@code Configuration} cannot pass a {@code null}
     * {@code String[]} array to a {@code String...} property, and {@code verify} does not assert
     * {@code getExternalResourceLocations()}.
     */
    @Test
    public void testSetHeaderFilesWithNullVarargsArray() {
        final MultiFileRegexpHeaderCheck check = new MultiFileRegexpHeaderCheck();

        assertDoesNotThrow(() -> {
            check.setHeaderFiles((String[]) null);
        });

        assertWithMessage(
            "External locations should be empty when setHeaderFiles is called with null array")
            .that(check.getExternalResourceLocations())
            .isEmpty();
    }

    /**
     * Checks that subsequent {@code setHeaderFiles} calls replace previous locations.
     * Cannot use {@code verify} because {@code verify} configures {@code headerFiles} once per
     * {@code Checker} run and does not assert {@code getExternalResourceLocations()}.
     */
    @Test
    public void testSetHeaderFilesClearsPreviousConfiguration() throws IOException {
        final MultiFileRegexpHeaderCheck check = new MultiFileRegexpHeaderCheck();

        final File headerFileA = new File(temporaryFolder, "testHeaderA_clear_check.header");
        Files.write(headerFileA.toPath(), List.of("// Header A for clear check"));
        final String pathA = headerFileA.getAbsolutePath();
        final URI uriA = headerFileA.toURI();

        check.setHeaderFiles(pathA);
        assertWithMessage("After first set, only header A should be present")
                .that(check.getExternalResourceLocations())
                .containsExactly(uriA.toASCIIString());

        final File headerFileB = new File(temporaryFolder, "testHeaderB_clear_check.header");
        Files.write(headerFileB.toPath(), List.of("// Header B for clear check"));
        final String pathB = headerFileB.getAbsolutePath();
        final URI uriB = headerFileB.toURI();

        check.setHeaderFiles(pathB);
        assertWithMessage("After second set, only header B should be present")
                .that(check.getExternalResourceLocations())
                .containsExactly(uriB.toASCIIString());
    }

    /**
     * Checks that {@code getExternalResourceLocations} includes the loaded header file URI.
     * Cannot use {@code verify} because {@code verify} does not assert
     * {@code getExternalResourceLocations()}.
     */
    @Test
    public void testHeaderFileMetadataMethods() throws Exception {
        final File headerFile = new File(temporaryFolder, "header.header");
        Files.write(headerFile.toPath(), List.of(
            "// First line",
            "",
            "// Third line"));

        final MultiFileRegexpHeaderCheck check = new MultiFileRegexpHeaderCheck();
        check.setHeaderFiles(headerFile.getPath());

        final Set<String> locations = check.getExternalResourceLocations();
        assertWithMessage("Should have one external resource location")
            .that(locations.size())
            .isEqualTo(1);
        assertWithMessage("Location should include header.header")
            .that(locations.stream()
                .anyMatch(loc -> loc.contains("header.header")))
            .isTrue();
    }

    /**
     * Checks that {@code getLines} wraps an I/O failure for a nonexistent header file.
     * Cannot use {@code verify} because {@code verify} resolves {@code headerFiles} via
     * {@code CommonUtil.getUriByFilename} and fails before {@code getLines} is reached, whereas
     * this test invokes {@code getLines} directly with a nonexistent file URI.
     */
    @Test
    public void testIoExceptionInGetLines() {
        final File nonExistentFile = new File(temporaryFolder, "nonexistent.header");
        final URI fileUri = nonExistentFile.toURI();

        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class,
                        () -> MultiFileRegexpHeaderCheck.getLines("nonexistent.header", fileUri));
        assertWithMessage("Unexpected exception message")
                .that(exc.getMessage())
                .contains("unable to load header file nonexistent.header");
    }

}
