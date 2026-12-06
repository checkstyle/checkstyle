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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class IndentationTrailingCommentsVerticalAlignmentTest {

    private static final String INDENTATION_TEST_FILES_PATH =
        "com/puppycrawl/tools/checkstyle/checks/indentation/indentation";

    /**
     * Verifies the trailing comments alignment case of
     * {@code IndentationTrailingCommentsVerticalAlignment}. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @MethodSource("indentationTestFiles")
    @ParameterizedTest
    public final void testTrailingCommentsAlignment(Path testFile) throws Exception {
        final int currentTabWidth = getTabWidth(testFile);
        final List<String> lines = Files.readAllLines(testFile);
        int expectedStartIndex = -1;

        for (int idx = 0; idx < lines.size(); idx++) {
            final String line = lines.get(idx);
            if (line.trim().startsWith("import ") || line.trim().startsWith("package ")) {
                continue;
            }
            final int commentStartIndex = line.indexOf("//indent:");
            if (commentStartIndex > 0) {
                final String codePart = line.substring(0, commentStartIndex);
                if (!codePart.isBlank()) {
                    int actualStartIndex =
                        CommonUtil.lengthExpandedTabs(line, commentStartIndex, currentTabWidth);

                    // for unicode characters having supplementary code points
                    final long extraWidth = codePart.codePoints().filter(
                        Character::isSupplementaryCodePoint).count();
                    actualStartIndex -= Math.toIntExact(extraWidth);

                    if (expectedStartIndex == -1) {
                        expectedStartIndex = actualStartIndex;
                    }
                    else {
                        assertWithMessage(
                                "Trailing comment alignment mismatch in file: %s on line %s",
                                testFile, idx + 1)
                                .that(actualStartIndex)
                                .isEqualTo(expectedStartIndex);
                    }
                }
            }
        }
    }

    private static int getTabWidth(Path testFile) throws Exception {
        final Optional<Path> matchingConfig = findConfigForFile(testFile);
        int result = 4;

        if (matchingConfig.isPresent()) {
            final Configuration config = ConfigurationLoader.loadConfiguration(
                matchingConfig.get().toString(),
                new PropertiesExpander(System.getProperties()));
            result = extractTabWidthFromConfig(config);
        }
        return result;
    }

    private static Optional<Path> findConfigForFile(Path testFile) throws IOException {
        final String fileName = testFile.getFileName().toString();
        final Path configDir = Path.of("src", "test", "resources",
            "com", "puppycrawl", "tools", "checkstyle",
            "checks", "indentation", "indentation");
        final Optional<Path> result;

        try (Stream<Path> configs = Files.walk(configDir)) {
            result = configs
                .filter(path -> path.toString().endsWith(".xml"))
                .filter(path -> isConfigFileContainingFileName(path, fileName))
                .findFirst();
        }
        return result;
    }

    private static boolean isConfigFileContainingFileName(Path configPath, String fileName) {
        boolean result;
        try {
            result = Files.readString(configPath).contains(fileName);
        }
        catch (IOException exception) {
            result = false;
        }
        return result;
    }

    private static int extractTabWidthFromConfig(Configuration config) throws CheckstyleException {
        int result = 4;
        final Configuration indentModule = findIndentationModule(config);
        if (indentModule != null) {
            result = readTabWidthProperty(indentModule, result);
        }
        return result;
    }

    private static Configuration findIndentationModule(Configuration config) {
        Configuration result = null;
        for (Configuration child : config.getChildren()) {
            if ("TreeWalker".equals(child.getName())) {
                result = findIndentationChild(child);
            }
        }
        return result;
    }

    private static Configuration findIndentationChild(Configuration treeWalker) {
        Configuration result = null;
        for (Configuration module : treeWalker.getChildren()) {
            if ("IndentationCheck".equals(module.getName())
                    || "Indentation".equals(module.getName())) {
                result = module;
            }
        }
        return result;
    }

    private static int readTabWidthProperty(Configuration module, int defaultValue)
            throws CheckstyleException {
        int result = defaultValue;
        for (String propertyName : module.getPropertyNames()) {
            if ("tabWidth".equals(propertyName)) {
                result = Integer.parseInt(module.getProperty(propertyName));
            }
        }
        return result;
    }

    private static Stream<Path> indentationTestFiles() {
        final Path resourcesDir = Path.of("src", "test", "resources");
        final Path indentationDir = resourcesDir.resolve(INDENTATION_TEST_FILES_PATH);
        Stream<Path> result;
        try (Stream<Path> testFiles = Files.walk(indentationDir)) {
            final List<Path> collected = testFiles
                .filter(path -> {
                    final String fileName = path.getFileName().toString();
                    return fileName.startsWith("InputIndentation")
                            && fileName.endsWith(".java");
                }).toList();
            result = collected.stream();
        }
        catch (IOException exception) {
            assertWithMessage("Failed to find indentation test files")
                    .that(exception)
                    .isNull();
            result = Stream.empty();
        }
        return result;
    }

}
