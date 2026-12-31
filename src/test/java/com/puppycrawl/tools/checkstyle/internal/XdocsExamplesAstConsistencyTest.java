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

package com.puppycrawl.tools.checkstyle.internal;

import static com.google.common.truth.Truth.assertWithMessage;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.internal.utils.CheckUtil;
import com.puppycrawl.tools.checkstyle.internal.utils.XdocUtil;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * Ensures xdocs Java examples for a check differ only by comments, and that
 * example count matches documented property count.
 */
public class XdocsExamplesAstConsistencyTest {

    public static final String XDOC_START_MARKER = "// xdoc section - start";
    public static final String XDOC_END_MARKER = "// xdoc section - end";

    public static final Path XDOCS_ROOT = Path.of(
            "src/xdocs-examples/resources/com/puppycrawl/tools/checkstyle"
    );

    private static final Path XDOCS_NONCOMPILABLE_ROOT = Path.of(
            "src/xdocs-examples/resources-noncompilable/com/puppycrawl/tools/checkstyle"
    );

    private static final Pattern BLOCK_COMMENT_PATTERN = Pattern.compile("(?s)/\\*.*?\\*/");

    /**
     * Examples that cannot be parsed as valid Java.
     */
    private static final Set<String> UNPARSEABLE_EXAMPLES = Set.of(
            "checks/regexp/regexponfilename/Example1",
            "checks/translation/Example1",
            "filters/suppressionxpathsinglefilter/Example7"
    );

    /**
     * Properties intentionally never demonstrated in an example.
     */
    private static final Set<String> IGNORED_PROPERTIES_FOR_COVERAGE = Set.of(
        "violateExecutionOnNonTightHtml"
    );

    /**
     * Cache for module property counts.
     */
    private static final ConcurrentMap<String, Integer> PROPERTY_COUNT_CACHE =
        new ConcurrentHashMap<>();

    /**
     * Cache mapping a lower-cased xdocs directory name to the check's simple class name.
     */
    private static final ConcurrentMap<String, String> MODULE_SIMPLE_NAME_CACHE =
        buildModuleSimpleNameIndex();

    /**
     * Examples that have independent code structure and should not be compared.
     * Format: "directory/ExampleN" where the example has unique code.
     */
    private static final Set<String> SUPPRESSED_EXAMPLES = Set.of(
            // Note: customImport/ImportOrder changes import group ORDER affecting AST structure
            "checks/imports/customimportorder/Example10",
            "checks/imports/customimportorder/Example11",
            "checks/imports/customimportorder/Example12",
            "checks/imports/customimportorder/Example13",
            "checks/imports/customimportorder/Example14",
            "checks/imports/customimportorder/Example15",
            "checks/imports/customimportorder/Example2",
            "checks/imports/customimportorder/Example3",
            "checks/imports/customimportorder/Example4",
            "checks/imports/customimportorder/Example5",
            "checks/imports/customimportorder/Example6",
            "checks/imports/customimportorder/Example7",
            "checks/imports/customimportorder/Example8",
            "checks/imports/customimportorder/Example9",
            "checks/imports/importorder/Example10",
            "checks/imports/importorder/Example11",
            "checks/imports/importorder/Example12",
            "checks/imports/importorder/Example2",
            "checks/imports/importorder/Example3",
            "checks/imports/importorder/Example4",
            "checks/imports/importorder/Example5",
            "checks/imports/importorder/Example6",
            "checks/imports/importorder/Example7",
            "checks/imports/importorder/Example8",
            "checks/imports/importorder/Example9",
            // Uses exception-handling constructs that are absent from the threshold examples.
            "checks/metrics/npathcomplexity/Example3"
    );

    /**
     * Tests that examples with same code structure maintain consistency.
     *
     * @throws IOException if an I/O error occurs
     */
    @Test
    public void testExamplesDifferOnlyByComments() throws IOException {
        final List<Violation> violations = new ArrayList<>();

        try (Stream<Path> pathStream = Files.walk(XDOCS_ROOT)) {
            final List<Path> exampleDirs = pathStream
                    .filter(Files::isDirectory)
                    .filter(XdocsExamplesAstConsistencyTest::isModuleDirectory)
                    .filter(XdocsExamplesAstConsistencyTest::containsMultipleExamples)
                    .toList();

            for (Path dir : exampleDirs) {
                final List<Violation> dirViolations = checkExamplesInDirectory(dir);
                violations.addAll(dirViolations);
            }
        }

        final String message;

        if (violations.isEmpty()) {
            message = "";
        }
        else {
            final StringBuilder builder = new StringBuilder(1024);

            builder.append("Found ")
                    .append(violations.size())
                    .append(" example files with AST mismatches.\n\n");

            for (Violation violation : violations) {
                builder.append(violation)
                        .append("\n\n");
            }

            builder.append(
                    """
                    Note: a mismatch reason of "line numbers differ only" usually means \
                    an example has an extra/missing blank line or shifted code relative to its \
                    reference - fix the line alignment before considering suppression.
                    """);

            for (Violation violation : violations) {
                final String pattern = violation.getSuppressionPattern();
                builder.append('"').append(pattern).append("\",\n");
            }

            message = builder.toString();
        }

        assertWithMessage(message)
                .that(violations)
                .isEmpty();
    }

    /**
     * Tests that no example uses block comments as {@code ok} or {@code violation} markers.
     *
     * @throws IOException if an I/O error occurs
     */
    @Test
    public void testNoBlockCommentMarkers() throws IOException {
        final List<String> violations = new ArrayList<>();

        try (Stream<Path> pathStream = Files.walk(XDOCS_ROOT)) {
            pathStream
                    .filter(path -> path.getFileName().toString().matches("Example\\d+\\.java"))
                    .filter(path -> {
                        final String relativePath = getRelativePath(path.getParent());
                        final String fileName = path.getFileName().toString();
                        return !isExampleIndependent(relativePath, fileName);
                    })
                    .sorted()
                    .forEach(path -> {
                        try {
                            violations.addAll(checkForBlockCommentMarkers(path));
                        }
                        catch (IOException exception) {
                            throw new IllegalStateException(
                                    "Failed to read file: " + path, exception);
                        }
                    });
        }

        final String message;
        if (violations.isEmpty()) {
            message = "";
        }
        else {
            message = formatBlockCommentMarkerViolationsMessage(violations);
        }

        assertWithMessage(message)
                .that(violations)
                .isEmpty();
    }

    /**
     * Tests that AST-consistent example count matches property count + 1.
     *
     * @throws IOException if an I/O error occurs
     */
    @Test
    public void testExampleCountMatchesPropertyCount() throws IOException {
        final List<String> violations = Collections.synchronizedList(new ArrayList<>());

        try (Stream<Path> pathStream = Files.walk(XDOCS_ROOT)) {
            pathStream
                .filter(Files::isDirectory)
                .filter(XdocsExamplesAstConsistencyTest::isModuleDirectory)
                .parallel()
                .forEach(dir -> processDirectory(dir, violations));
        }

        final String message = formatViolationsMessage(violations);

        assertWithMessage(message)
            .that(violations)
            .isEmpty();
    }

    /**
     * Tests that every documented property is configured by at least one example.
     *
     * @throws IOException if an I/O error occurs
     */
    @Test
    public void testEveryPropertyHasAnExample() throws IOException {
        final List<String> violations = Collections.synchronizedList(new ArrayList<>());

        try (Stream<Path> pathStream = Files.walk(XDOCS_ROOT)) {
            pathStream
                .filter(Files::isDirectory)
                .filter(XdocsExamplesAstConsistencyTest::isModuleDirectory)
                .parallel()
                .forEach(dir -> processDirectoryForPropertyCoverage(dir, violations));
        }

        final String message = formatPropertyCoverageViolationsMessage(violations);

        assertWithMessage(message)
            .that(violations)
            .isEmpty();
    }

    @Test
    public void testEveryModuleHasDefaultConfigExample() throws IOException {
        final List<String> violations = Collections.synchronizedList(new ArrayList<>());

        try (Stream<Path> pathStream = Files.walk(XDOCS_ROOT)) {
            pathStream
                    .filter(Files::isDirectory)
                    .filter(XdocsExamplesAstConsistencyTest::isModuleDirectory)
                    .parallel()
                    .forEach(dir -> processDirectoryForDefaultConfigCheck(dir, violations));
        }

        final String message = formatDefaultConfigViolationsMessage(violations);

        assertWithMessage(message)
                .that(violations)
                .isEmpty();
    }

    /**
     * Processes directory to check for default config example.
     *
     * @param dir the directory to check
     * @param violations a thread-safe list to collect any discovered violations
     */
    private static void processDirectoryForDefaultConfigCheck(Path dir, List<String> violations) {
        try {
            final List<Path> examples = new ArrayList<>(getExamplePropertyCoverageFiles(dir));
            examples.addAll(getNonCompilableExamplePropertyCoverageFiles(dir));

            final String moduleName = toModuleClassSimpleName(dir.getFileName().toString());

            if (moduleName != null && !examples.isEmpty()
                    && !isModuleWithNoProperties(examples)) {
                final String xmlModuleName = stripCheckSuffix(moduleName);
                boolean hasDefaultConfig = false;

                for (Path example : examples) {
                    if (hasExampleDefaultConfig(example, xmlModuleName)) {
                        hasDefaultConfig = true;
                        break;
                    }
                }

                if (!hasDefaultConfig) {
                    final String relativePath = getRelativePath(dir);
                    final String template =
                        """
                        Directory: %s
                        No example uses the default configuration \
                        (module element with zero configured properties).\
                        """;
                    violations.add(String.format(Locale.ROOT, template, relativePath));
                }
            }
        }
        catch (IOException | ParserConfigurationException | SAXException exception) {
            throw new IllegalStateException("Failed processing directory: " + dir, exception);
        }
    }

    /**
     * Checks if example demonstrates module's default configuration.
     *
     * @param example the example file to check
     * @param xmlModuleName the module's simple name as it appears in embedded XML
     * @return true if the example's config block has a module element with no properties
     * @throws IOException if an I/O error occurs
     * @throws ParserConfigurationException if a document builder cannot be created
     * @throws SAXException if the XML content is malformed
     */
    private static boolean hasExampleDefaultConfig(Path example, String xmlModuleName)
            throws IOException, ParserConfigurationException, SAXException {
        final String xmlBlock = extractXmlConfigBlock(example);
        final Element moduleElement;
        if (xmlBlock == null) {
            moduleElement = null;
        }
        else {
            moduleElement = parseConfigModuleElement(xmlBlock, xmlModuleName);
        }
        return moduleElement != null && collectPropertyNames(moduleElement).isEmpty();
    }

    /**
     * Formats default-config violations into a readable error message.
     *
     * @param violations the list of violation strings
     * @return a formatted string detailing all found gaps
     */
    private static String formatDefaultConfigViolationsMessage(List<String> violations) {
        final StringBuilder builder = new StringBuilder(1024);
        if (!violations.isEmpty()) {
            builder.append(String.format(Locale.ROOT,
                    "Found %d modules with no example demonstrating the default"
                            + "configuration.%n%n",
                    violations.size()));

            violations.stream()
                    .sorted()
                    .forEach(violation -> builder.append(violation).append("\n\n"));
        }
        return builder.toString();
    }

    /**
     * Collects files from {@code dir} and its subdirectories.
     *
     * @param dir the directory to search
     * @param fileFilter predicate selecting which regular files to collect
     * @return the collected files, in no particular order
     * @throws IOException if an I/O error occurs
     */
    private static List<Path> collectFilesWithinModule(Path dir,
                   Predicate<Path> fileFilter)
            throws IOException {
        final List<Path> result = new ArrayList<>();

        try (Stream<Path> pathStream = Files.list(dir)) {
            for (Path entry : pathStream.toList()) {
                if (Files.isDirectory(entry)) {
                    if (!isModuleDirectory(entry)) {
                        result.addAll(collectFilesWithinModule(entry, fileFilter));
                    }
                }
                else if (fileFilter.test(entry)) {
                    result.add(entry);
                }
            }
        }

        return result;
    }

    /**
     * Checks if directory resolves to a checkstyle module.
     *
     * @param dir the directory to check
     * @return true if the directory name resolves to a known module
     */
    public static boolean isModuleDirectory(Path dir) {
        return toModuleClassSimpleName(dir.getFileName().toString()) != null;
    }

    private static void processDirectoryForPropertyCoverage(Path dir, List<String> violations) {
        try {
            final List<Path> examples = new ArrayList<>(getExamplePropertyCoverageFiles(dir));
            examples.addAll(getNonCompilableExamplePropertyCoverageFiles(dir));

            if (examples.size() > 1) {
                final String violation = checkPropertyCoverage(dir, examples);
                if (violation != null) {
                    violations.add(violation);
                }
            }
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed processing directory: " + dir, exception);
        }
    }

    /**
     * Gets Example* files with embedded XML config from non-compilable directory.
     *
     * @param dir the compilable xdocs directory
     * @return list of example file paths from the non-compilable sibling directory
     * @throws IOException if an I/O error occurs
     */
    public static List<Path> getNonCompilableExamplePropertyCoverageFiles(Path dir)
            throws IOException {
        final String relativePath = getRelativePath(dir);
        final Path nonCompilableDir = XDOCS_NONCOMPILABLE_ROOT.resolve(relativePath);

        List<Path> examples = List.of();
        if (Files.isDirectory(nonCompilableDir)) {
            examples = getExamplePropertyCoverageFiles(nonCompilableDir);
        }
        return examples;
    }

    /**
     * Formats property-coverage violations into a readable error message.
     *
     * @param violations the list of violation strings
     * @return a formatted string detailing all found gaps
     */
    private static String formatPropertyCoverageViolationsMessage(List<String> violations) {
        final StringBuilder builder = new StringBuilder(1024);
        if (!violations.isEmpty()) {
            builder.append("Found ").append(violations.size())
                .append(" module(s) with a documented property not covered by any example.\n\n");

            violations.stream()
                .sorted()
                .forEach(violation -> builder.append(violation).append("\n\n"));

            builder.append("If intentional add to EXAMPLE_PROPERTY_COVERAGE_SUPPRESSED_MODULES.\n");
        }
        return builder.toString();
    }

    /**
     * Checks module directory: compares configured vs documented properties.
     *
     * @param dir the directory to check
     * @param examples the list of pre-fetched example files
     * @return a violation message, or null if every property is covered / not applicable
     * @throws IOException if an I/O error occurs
     */
    private static String checkPropertyCoverage(Path dir, List<Path> examples)
            throws IOException {
        String result = null;

        if (!isModuleWithNoProperties(examples)) {

            final String moduleName = toModuleClassSimpleName(dir.getFileName().toString());

            if (moduleName != null) {
                final Set<String> documentedProperties = resolveDocumentedPropertyNames(dir);

                if (!documentedProperties.isEmpty()) {
                    final String xmlModuleName = stripCheckSuffix(moduleName);

                    final Set<String> configuredProperties = new HashSet<>();
                    for (Path example : examples) {
                        configuredProperties.addAll(
                                extractConfiguredPropertyNames(example,
                                        xmlModuleName));
                    }

                    final Set<String> uncoveredProperties = new HashSet<>(documentedProperties);
                    uncoveredProperties.removeAll(configuredProperties);
                    uncoveredProperties.removeAll(IGNORED_PROPERTIES_FOR_COVERAGE);

                    if (!uncoveredProperties.isEmpty()) {
                        final String relativePath = getRelativePath(dir);
                        final String template =
                            """
                            Directory: %s
                            Documented properties: %s
                            Properties with no covering example: %s\
                            """;
                        result = String.format(Locale.ROOT, template,
                                relativePath, documentedProperties, uncoveredProperties);
                    }
                }
            }
        }

        return result;
    }

    /**
     * Resolves full set of documented property names for the module.
     *
     * @param dir the example directory
     * @return the set of documented property names, or an empty set
     */
    private static Set<String> resolveDocumentedPropertyNames(Path dir) {
        final String moduleName = toModuleClassSimpleName(dir.getFileName().toString());
        Set<String> result = Set.of();

        if (moduleName != null) {
            result = XdocUtil.getDocumentedProperties(moduleName);
        }

        return result;
    }

    /**
     * Extracts property names configured for {@code moduleName} in example's XML.
     *
     * @param example the example file
     * @param moduleName the module's simple name as it appears in the embedded XML
     * @return the set of property names configured for that module in this example
     * @throws IOException if reading the file fails
     */
    private static Set<String> extractConfiguredPropertyNames(Path example, String moduleName)
            throws IOException {
        Set<String> result = Set.of();
        final String xmlBlock = extractXmlConfigBlock(example);

        if (xmlBlock != null) {
            try {
                final Element moduleElement = parseConfigModuleElement(xmlBlock, moduleName);
                if (moduleElement != null) {
                    result = collectPropertyNames(moduleElement);
                }
            }
            catch (ParserConfigurationException | SAXException exception) {
                throw new IllegalStateException(
                    "Failed to parse example config XML: " + example, exception);
            }
        }

        return result;
    }

    /**
     * Parses XML config fragment and finds the {@code <module>} element.
     *
     * @param xmlBlock the raw XML content, rooted at {@code <module name="Checker">}
     * @param moduleName the module simple name to find
     * @return the matching module {@link Element}, or null if not found
     * @throws ParserConfigurationException if a document builder cannot be created
     * @throws SAXException if the XML content is malformed
     */
    public static Element parseConfigModuleElement(String xmlBlock, String moduleName)
            throws ParserConfigurationException, SAXException {
        final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setValidating(false);
        factory.setNamespaceAware(false);
        factory.setFeature(
            "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setFeature(
            "http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature(
            "http://xml.org/sax/features/external-parameter-entities", false);

        final DocumentBuilder builder = factory.newDocumentBuilder();
        final Document document;
        try {
            document = builder.parse(
                new ByteArrayInputStream(xmlBlock.getBytes(StandardCharsets.UTF_8)));
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed to parse in-memory XML block for "
                    + moduleName, exception);
        }

        return findModuleElement(document.getDocumentElement(), moduleName);
    }

    /**
     * Recursively searches XML {@link Element} tree for {@code <module>} element.
     *
     * @param element the element to search from
     * @param moduleName the module simple name to find
     * @return the matching element, or null if not found
     */
    private static Element findModuleElement(Element element, String moduleName) {
        Element result = null;

        if (moduleName.equals(element.getAttribute("name"))) {
            result = element;
        }
        else {
            final NodeList children = element.getChildNodes();
            for (int index = 0; result == null && index < children.getLength(); index++) {
                final Node node = children.item(index);
                if (node instanceof final Element childElement
                    && "module".equals(node.getNodeName())) {
                    result = findModuleElement(childElement, moduleName);
                }
            }
        }

        return result;
    }

    /**
     * Collects {@code name} attribute of every direct {@code <property>} child.
     *
     * @param moduleElement the module element to read properties from
     * @return the set of configured property names
     */
    public static Set<String> collectPropertyNames(Element moduleElement) {
        final Set<String> names = new HashSet<>();
        final NodeList children = moduleElement.getChildNodes();

        for (int index = 0; index < children.getLength(); index++) {
            final Node node = children.item(index);
            if (node instanceof final Element childElement
                && "property".equals(node.getNodeName())) {
                names.add(childElement.getAttribute("name"));
            }
        }

        return names;
    }

    /**
     * Extracts embedded XML configuration block from example file. Examples use
     * {@code /*xml ... *}{@code /} in Java-like files, {@code <!--xml ... -->} in
     * XML files, and a {@code #}-commented module element in properties files.
     *
     * @param file the example file to read
     * @return the XML content between the markers, or null if no such block is present
     * @throws IOException if an I/O error occurs
     */
    public static String extractXmlConfigBlock(Path file) throws IOException {
        final String content = Files.readString(file);
        String result = extractDelimitedXmlConfigBlock(content, "/*xml", "*/");

        if (result == null) {
            result = extractDelimitedXmlConfigBlock(content, "<!--xml", "-->");
        }
        if (result == null) {
            result = extractPropertiesXmlConfigBlock(content);
        }

        return result;
    }

    /**
     * Extracts XML configuration block delimited by comment markers.
     *
     * @param content the example file content
     * @param startMarker the marker before the XML content
     * @param endMarker the marker after the XML content
     * @return the XML content between the markers, or null if no such block is present
     */
    private static String extractDelimitedXmlConfigBlock(String content, String startMarker,
            String endMarker) {
        String result = null;

        final int start = content.indexOf(startMarker);
        if (start >= 0) {
            final int contentStart = start + startMarker.length();
            final int end = content.indexOf(endMarker, contentStart);
            if (end >= 0) {
                result = content.substring(contentStart, end).strip();
            }
        }

        return result;
    }

    /**
     * Extracts XML configuration block from a properties example, where each line
     * of the module element is commented out with a leading {@code #}.
     *
     * @param content the example file content
     * @return the uncommented XML content, or null if no such block is present
     */
    private static String extractPropertiesXmlConfigBlock(String content) {
        final StringBuilder builder = new StringBuilder(256);
        boolean started = false;
        boolean finished = false;
        boolean collecting = true;
        int depth = 0;

        for (String line : content.lines().toList()) {
            if (!started && line.startsWith("#<module")) {
                started = true;
            }
            if (started && collecting) {
                if (line.startsWith("#")) {
                    depth = appendPropertiesConfigLine(builder, line, depth);
                    finished = depth == 0;
                    collecting = !finished;
                }
                else {
                    collecting = false;
                }
            }
        }

        String result = null;
        if (finished) {
            result = builder.toString().strip();
        }
        return result;
    }

    /**
     * Appends one commented properties config line and updates module depth.
     *
     * @param builder the builder collecting the uncommented XML
     * @param line the commented line
     * @param depth the current module element depth
     * @return the updated module element depth
     */
    private static int appendPropertiesConfigLine(StringBuilder builder, String line,
            int depth) {
        builder.append(line.substring(1)).append('\n');
        return updateModuleDepth(line.substring(1).strip(), depth);
    }

    /**
     * Updates module nesting depth for one uncommented properties config line.
     *
     * @param uncommented the line without the leading {@code #}, stripped
     * @param depth the current nesting depth
     * @return the nesting depth after this line
     */
    private static int updateModuleDepth(String uncommented, int depth) {
        int result = depth;
        if (uncommented.startsWith("<module") && !uncommented.endsWith("/>")) {
            result++;
        }
        else if ("</module>".equals(uncommented)) {
            result--;
        }
        return result;
    }

    /**
     * Processes a directory to identify example-count-vs-property-count violations.
     */
    private static void processDirectory(Path dir, List<String> violations) {
        try {
            final List<Path> examples = getExampleFiles(dir);
            if (examples.size() > 1) {
                final String violation = checkExampleCount(dir, examples);
                if (violation != null) {
                    violations.add(violation);
                }
            }
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed processing directory: " + dir, exception);
        }
    }

    /**
     * Formats violations into a readable error message.
     *
     * @param violations the list of violation strings
     * @return a formatted string detailing all found inconsistencies
     */
    private static String formatViolationsMessage(List<String> violations) {
        final StringBuilder builder = new StringBuilder(1024);
        if (!violations.isEmpty()) {
            builder.append("Found ").append(violations.size())
                .append(" module(s) whose example count does not match property count + 1.\n\n");

            violations.stream()
                .sorted()
                .forEach(violation -> builder.append(violation).append("\n\n"));
        }
        return builder.toString();
    }

    /**
     * Checks module directory: compares documented property count vs AST-matching examples.
     *
     * @param dir the directory to check
     * @param examples the list of pre-fetched example files
     * @return a violation message, or null if consistent / not applicable
     * @throws IOException if an I/O error occurs
     */
    private static String checkExampleCount(Path dir, List<Path> examples) throws IOException {
        String result = null;

        if (!isModuleWithNoProperties(examples)) {
            final String relativePath = getRelativePath(dir);
            final String moduleName = toModuleClassSimpleName(dir.getFileName().toString());
            final String xmlModuleName;
            if (moduleName == null) {
                xmlModuleName = null;
            }
            else {
                xmlModuleName = stripCheckSuffix(moduleName);
            }

            final List<Path> regularExamples = examples.stream()
                    .filter(example -> {
                        return !isExampleIndependent(
                                relativePath, example.getFileName().toString());
                    })
                    .filter(example -> {
                        return xmlModuleName == null
                                || !hasConfiguresOnlyIgnoredProperties(example, xmlModuleName);
                    })
                    .toList();

            result = validateExampleCount(dir, relativePath, regularExamples);
        }
        return result;
    }

    /**
     * Validates example count against property count.
     *
     * @param dir the directory to check
     * @param relativePath the relative path of the module
     * @param regularExamples the list of regular example files
     * @return a violation message, or null if consistent
     * @throws IOException if an I/O error occurs
     */
    private static String validateExampleCount(Path dir, String relativePath,
                                                List<Path> regularExamples)
            throws IOException {
        String result = null;
        final int propertyCount = resolvePropertyCount(dir);

        if (propertyCount >= 0 && regularExamples.size() > 1) {
            final List<Path> parseableExamples = new ArrayList<>();
            for (Path example : regularExamples) {
                if (isActuallyParseable(example)) {
                    parseableExamples.add(example);
                }
            }

            if (parseableExamples.isEmpty()) {
                result = checkPropertyCoverageFallback(dir, relativePath,
                        regularExamples, propertyCount);
            }
            else {
                final int largestAstGroupSize =
                        findLargestAstMatchingGroupSize(parseableExamples);
                final int expected = propertyCount + 1;

                if (largestAstGroupSize != expected) {
                    final String template =
                        """
                        Directory: %s
                        Properties: %d
                        Expected AST-matching examples: %d
                        Actual largest AST-matching group: %d (of %d total example files)\
                        """;
                    result = String.format(Locale.ROOT, template,
                            relativePath, propertyCount, expected, largestAstGroupSize,
                            parseableExamples.size());
                }
            }
        }
        return result;
    }

    /**
     * Checks if an example's config only contains ignored properties.
     * Such examples are default-config and shouldn't count as demonstrating real properties.
     *
     * @param example the example file
     * @param xmlModuleName the module's simple name as it appears in the embedded XML
     * @return true if the example's only configured properties (if any) are ignored ones
     */
    private static boolean hasConfiguresOnlyIgnoredProperties(Path example, String xmlModuleName) {
        final boolean result;
        try {
            final Set<String> configured = new HashSet<>(
                    extractConfiguredPropertyNames(example, xmlModuleName));
            result = !configured.isEmpty()
                    && IGNORED_PROPERTIES_FOR_COVERAGE.containsAll(configured);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed to read example: " + example, exception);
        }
        return result;
    }

    /**
     * Checks whether an example's xdoc section actually parses as valid Java.
     *
     * @param example the example file path
     * @return true if the xdoc section parses successfully as Java
     * @throws IOException if an I/O error occurs
     */
    private static boolean isActuallyParseable(Path example) throws IOException {
        final String xdocSection = extractXdocSection(example);
        boolean result;
        try {
            result = parseContent(xdocSection) != null;
        }
        catch (CheckstyleException exception) {
            result = false;
        }
        return result;
    }

    /**
     * Fallback validation for pseudo-path modules whose examples cannot be parsed.
     *
     * @param dir the directory being checked
     * @param relativePath the directory's relative path, for messaging
     * @param examples the regular (non-suppressed) examples in this directory
     * @param propertyCount the documented property count, for context in the message
     * @return a violation message, or null if every property is covered
     * @throws IOException if an I/O error occurs
     */
    private static String checkPropertyCoverageFallback(Path dir, String relativePath,
                    List<Path> examples, int propertyCount)
            throws IOException {
        String result = null;

        final Set<String> documentedProperties = resolveDocumentedPropertyNames(dir);
        if (!documentedProperties.isEmpty()) {
            final String moduleName = toModuleClassSimpleName(dir.getFileName().toString());
            final String xmlModuleName = stripCheckSuffix(moduleName);

            final Set<String> configuredProperties = new HashSet<>();
            for (Path example : examples) {
                configuredProperties.addAll(
                        extractConfiguredPropertyNames(example, xmlModuleName));
            }

            final Set<String> uncoveredProperties = new HashSet<>(documentedProperties);
            uncoveredProperties.removeAll(configuredProperties);
            uncoveredProperties.removeAll(IGNORED_PROPERTIES_FOR_COVERAGE);

            if (uncoveredProperties.isEmpty()) {
                final int expected = propertyCount + 1;
                if (examples.size() < expected) {
                    final String template =
                        """
                        Directory: %s
                        Properties: %d
                        Expected examples (at least, including a baseline): %d
                        Actual example count: %d\
                        """;
                    result = String.format(Locale.ROOT, template,
                            relativePath, propertyCount, expected, examples.size());
                }
            }
            else {
                final String template =
                    """
                    Directory: %s
                    Properties: %d
                    Properties with no covering example (pseudo-path format): %s\
                    """;
                result = String.format(Locale.ROOT, template,
                        relativePath, propertyCount, uncoveredProperties);
            }
        }

        return result;
    }

    /**
     * Groups examples by structural AST equality and returns largest group size.
     * Examples are pre-split by constructor presence.
     *
     * @param examples candidate example files (already filtered for suppression)
     * @return size of the largest AST-identical group, or 0 if none parse
     * @throws IOException if reading a file fails
     */
    private static int findLargestAstMatchingGroupSize(List<Path> examples) throws IOException {
        final List<Path> ctorExamples = new ArrayList<>();
        final List<Path> nonCtorExamples = new ArrayList<>();

        for (Path example : examples) {
            if (containsConstructorDefinition(example)) {
                ctorExamples.add(example);
            }
            else {
                nonCtorExamples.add(example);
            }
        }

        return Math.max(
            largestGroupWithinSubset(nonCtorExamples),
            largestGroupWithinSubset(ctorExamples)
        );
    }

    /**
     * Finds size of largest group of structurally-identical ASTs within example subset.
     *
     * @param examples the subset of examples to group
     * @return size of the largest AST-identical group, or 0 if none parse
     * @throws IOException if reading a file fails
     */
    private static int largestGroupWithinSubset(List<Path> examples) throws IOException {
        final List<StructuralAstNode> asts = new ArrayList<>();

        for (Path example : examples) {
            try {
                final String xdocSection = extractXdocSection(example);
                final DetailAST detailAst = parseContent(xdocSection);
                if (detailAst != null) {
                    asts.add(toStructuralAst(detailAst));
                }
            }
            catch (CheckstyleException exception) {
                // unparseable excluded from grouping, handled by UNPARSEABLE_EXAMPLES elsewhere
            }
        }

        int best = 0;
        for (StructuralAstNode candidate : asts) {
            int count = 0;
            for (StructuralAstNode other : asts) {
                if (candidate.equals(other)) {
                    count++;
                }
            }
            best = Math.max(best, count);
        }
        return best;
    }

    /**
     * Checks if examples in this directory define any module properties.
     *
     * @param examples the list of example files in the directory
     * @return true if no example file contains a {@code <property} element in its XML config
     * @throws IOException if an I/O error occurs reading an example file
     */
    public static boolean isModuleWithNoProperties(List<Path> examples) throws IOException {
        boolean noProperties = true;

        for (Path example : examples) {
            final String content = Files.readString(example);

            if (content.contains("<property ")) {
                noProperties = false;
                break;
            }
        }

        return noProperties;
    }

    /**
     * Retrieves documented property count for a module using cache to optimize performance.
     *
     * @param dir the directory path associated with the module
     * @return the number of properties, or -1 if the module cannot be resolved
     */
    private static int resolvePropertyCount(Path dir) {
        final String moduleName = toModuleClassSimpleName(dir.getFileName().toString());
        int result = -1;

        if (moduleName != null) {
            result = PROPERTY_COUNT_CACHE.computeIfAbsent(moduleName,
                XdocsExamplesAstConsistencyTest::loadPropertyCount);
        }

        return result;
    }

    /**
     * Helper method to load property count via reflection.
     *
     * @param moduleName the simple class name of the check
     * @return the property count, or -1 on failure
     */
    private static int loadPropertyCount(String moduleName) {
        final Set<String> properties = new HashSet<>(
                XdocUtil.getDocumentedProperties(moduleName));
        properties.removeAll(IGNORED_PROPERTIES_FOR_COVERAGE);
        return properties.size();
    }

    /**
     * Converts a lower-cased directory name (e.g. {@code declarationorder}) into
     * the check's simple class name (e.g. {@code DeclarationOrderCheck}) as expected by
     * the generated documentation, using an index built once from all known Checkstyle
     * module classes.
     *
     * @param dirName the last path segment of the example directory
     * @return the resolved module simple name, or null if no matching module class was found
     */
    public static String toModuleClassSimpleName(String dirName) {
        return MODULE_SIMPLE_NAME_CACHE.get(dirName.toLowerCase(Locale.ROOT));
    }

    /**
     * Builds a one-time index mapping lower-cased simple class name stem
     * (i.e. class simple name with any trailing {@code Check} removed, lower-cased)
     * to the actual module simple class name.
     * Built once to avoid repeating an expensive classpath scan per directory.
     *
     * @return the populated index
     */
    private static ConcurrentMap<String, String> buildModuleSimpleNameIndex() {
        final ConcurrentMap<String, String> index = new ConcurrentHashMap<>();

        try {
            for (Class<?> moduleClass : CheckUtil.getCheckstyleModules()) {
                final String simpleName = moduleClass.getSimpleName();
                final String stem = stripCheckSuffix(simpleName);
                index.putIfAbsent(stem.toLowerCase(Locale.ROOT), simpleName);
            }
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed to build module simple name index into "
                + index.getClass().getName(), exception);
        }

        return index;
    }

    /**
     * Removes trailing {@code Check} suffix from class simple name, if present.
     *
     * @param simpleName the class simple name
     * @return the name with any trailing {@code Check} removed
     */
    public static String stripCheckSuffix(String simpleName) {
        String result = simpleName;
        if (simpleName.endsWith("Check")) {
            result = simpleName.substring(0, simpleName.length() - "Check".length());
        }
        return result;
    }

    /**
     * Formats violation message for block comment markers.
     *
     * @param violations the list of violations
     * @return formatted message
     */
    private static String formatBlockCommentMarkerViolationsMessage(List<String> violations) {
        final StringBuilder builder = new StringBuilder(1024);
        builder.append("Found ")
                .append(violations.size())
                .append(
                        """
                         example file(s) using block comments as ok/violation markers.
                        Convert them to single-line comments, e.g.:
                          BAD:  /* ok, allowMissingReturnTag is true */
                          GOOD: // ok, allowMissingReturnTag is true

                        """);

        for (String violation : violations) {
            builder.append(violation).append('\n');
        }

        return builder.toString();
    }

    /**
     * Checks example file for block comments used as ok/violation markers.
     *
     * @param file the example file to check
     * @return the list of violation messages
     * @throws IOException if an I/O error occurs
     */
    private static List<String> checkForBlockCommentMarkers(Path file)
            throws IOException {
        final List<String> fileViolations = new ArrayList<>();
        final String content = Files.readString(file);
        final Matcher matcher = BLOCK_COMMENT_PATTERN.matcher(content);

        while (matcher.find()) {
            final String block = matcher.group();
            final String inner = block
                    .replaceAll("^/\\*+", "")
                    .replaceAll("\\*/$", "")
                    .replace("*", "")
                    .strip();

            if (inner.startsWith("ok") || inner.startsWith("violation")) {
                int lineNo = 1;
                for (int index = 0; index < matcher.start(); index++) {
                    if (content.charAt(index) == '\n') {
                        lineNo++;
                    }
                }
                fileViolations.add(file + ":" + lineNo
                        + " - use single-line comment instead: // "
                        + inner);
            }
        }
        return fileViolations;
    }

    /**
     * Checks if directory contains multiple example files, including any
     * contained in its own non-module subdirectories.
     *
     * @param dir the directory to check
     * @return true if the directory (recursively, stopping at nested module
     *         boundaries) contains 2 or more Example*.java files
     */
    private static boolean containsMultipleExamples(Path dir) {
        try {
            return collectFilesWithinModule(dir,
                    path -> path.getFileName().toString().matches("Example\\d+\\.java"))
                    .size() > 1;
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed to list files in directory: " + dir,
                exception);
        }
    }

    /**
     * Checks examples in a directory. Non-independent examples must match.
     *
     * @param dir the directory containing example files
     * @return list of violation messages for mismatches
     * @throws IOException if an I/O error occurs
     */
    private static List<Violation> checkExamplesInDirectory(Path dir) throws IOException {
        final List<Violation> violations = new ArrayList<>();
        final List<Path> examples = getExampleFiles(dir);

        if (!examples.isEmpty()) {
            violations.addAll(compareExamples(dir, examples));
        }

        return violations;
    }

    /**
     * Gets all Example*.java files from a directory, including those in its own
     * subdirectories. The walk stops at nested module directory boundaries via
     * {@link #collectFilesWithinModule}, so it never crosses into sibling modules.
     *
     * @param dir the module directory to search
     * @return list of example file paths
     * @throws IOException if an I/O error occurs
     */
    private static List<Path> getExampleFiles(Path dir) throws IOException {
        final List<Path> examples = collectFilesWithinModule(dir,
                path -> path.getFileName().toString().matches("Example\\d+\\.java"));
        return examples.stream()
                .sorted(Comparator.comparing(Path::toString))
                .toList();
    }

    /**
     * Gets all Example* files from a directory (and its own subdirectories) that
     * contain an embedded XML config block, regardless of file extension.
     * Used only for property-coverage checking
     * ({@link #testEveryPropertyHasAnExample}), which inspects the embedded block
     * rather than parsing the file as Java. Files matching the {@code Example<N>}
     * pattern without a config block are excluded.
     *
     * @param dir the module directory to search
     * @return list of example file paths containing an XML config block
     * @throws IOException if an I/O error occurs
     */
    public static List<Path> getExamplePropertyCoverageFiles(Path dir) throws IOException {
        final List<Path> examples = collectFilesWithinModule(dir, path -> {
            return path.getFileName().toString().matches("Example\\d+(\\..+)?")
                    && hasXmlConfigBlock(path);
        });
        return examples.stream()
                .sorted(Comparator.comparing(Path::toString))
                .toList();
    }

    /**
     * Checks whether a file contains an embedded XML configuration block.
     *
     * @param file the file to check
     * @return true if an XML config block is present
     */
    private static boolean hasXmlConfigBlock(Path file) {
        final boolean result;
        try {
            result = extractXmlConfigBlock(file) != null;
        }
        catch (IOException exception) {
            throw new IllegalStateException("Failed to read file: " + file, exception);
        }
        return result;
    }

    /**
     * Checks if a specific example is marked as unparseable.
     *
     * @param relativePath the relative directory path
     * @param exampleFileName the example filename (e.g., "Example1.java")
     * @return true if this example cannot be parsed
     */
    private static boolean isExampleUnparseable(String relativePath, String exampleFileName) {
        final String exampleName = exampleFileName.replace(".java", "");
        final String fullPath = relativePath + "/" + exampleName;
        return UNPARSEABLE_EXAMPLES.contains(fullPath);
    }

    /**
     * Checks if a specific example is marked as independent.
     *
     * @param relativePath the relative directory path
     * @param exampleFileName the example filename (e.g., "Example1.java")
     * @return true if this example is independent
     */
    private static boolean isExampleIndependent(String relativePath, String exampleFileName) {
        final String exampleName = exampleFileName.replace(".java", "");
        final String fullPath = relativePath + "/" + exampleName;
        return SUPPRESSED_EXAMPLES.contains(fullPath);
    }

    /**
     * Gets the relative path from the common base path.
     *
     * @param dir the directory path
     * @return the relative path string
     */
    private static String getRelativePath(Path dir) {
        return XDOCS_ROOT.relativize(dir).toString().replace('\\', '/');
    }

    /**
     * Compares examples: groups by AST, validates groups, reports mismatches.
     *
     * @param dir the directory containing the examples
     * @param examples the list of example files
     * @return list of violation messages for mismatches
     */
    private static List<Violation> compareExamples(Path dir, List<Path> examples)
            throws IOException {
        final List<Violation> violations = new ArrayList<>();

        if (!isModuleWithNoProperties(examples)) {
            final String relativePath = getRelativePath(dir);

            final List<Path> regularExamples = new ArrayList<>();

            for (Path example : examples) {
                final String fileName = example.getFileName().toString();
                if (!isExampleIndependent(relativePath, fileName)) {
                    regularExamples.add(example);
                }
            }

            if (regularExamples.size() > 1) {
                violations.addAll(validateExamplesByConstructorPresence(dir, regularExamples));
            }
        }

        return violations;
    }

    /**
     * Validates examples by comparing files with and without constructors separately.
     *
     * @param dir the directory containing examples
     * @param examples the list of examples that must be validated
     * @return list of violation messages for mismatches
     * @throws IOException if an I/O error occurs
     */
    private static List<Violation> validateExamplesByConstructorPresence(Path dir,
                                                                         List<Path> examples)
            throws IOException {
        final List<Violation> violations = new ArrayList<>();
        final List<Path> constructorExamples = new ArrayList<>();
        final List<Path> nonConstructorExamples = new ArrayList<>();

        for (Path example : examples) {
            if (containsConstructorDefinition(example)) {
                constructorExamples.add(example);
            }
            else {
                nonConstructorExamples.add(example);
            }
        }

        if (nonConstructorExamples.size() > 1) {
            violations.addAll(validateAllMatch(dir, nonConstructorExamples));
        }
        if (constructorExamples.size() > 1) {
            violations.addAll(validateAllMatch(dir, constructorExamples));
        }

        return violations;
    }

    /**
     * Checks whether an example contains at least one constructor definition.
     *
     * @param example the example file path
     * @return true if the parsed xdoc section contains a constructor definition
     * @throws IOException if an I/O error occurs
     */
    private static boolean containsConstructorDefinition(Path example) throws IOException {
        final String xdocSection = extractXdocSection(example);
        boolean result;
        try {
            final DetailAST ast = parseContent(xdocSection);
            result = ast != null && hasDescendantOfType(ast, TokenTypes.CTOR_DEF);
        }
        catch (CheckstyleException exception) {
            result = false;
        }

        return result;
    }

    /**
     * Checks whether an AST contains a descendant of the given token type.
     *
     * @param ast the AST root to inspect
     * @param tokenType the token type to find
     * @return true if a matching node is found
     */
    private static boolean hasDescendantOfType(DetailAST ast, int tokenType) {
        boolean result = false;
        if (ast.getType() == tokenType) {
            result = true;
        }
        else {
            for (DetailAST child = ast.getFirstChild(); child != null;
                 child = child.getNextSibling()) {
                if (hasDescendantOfType(child, tokenType)) {
                    result = true;
                    break;
                }
            }
        }

        return result;
    }

    /**
     * Validates that all examples in the list have identical AST structure,
     * including identical line numbers for each node within the xdoc section.
     *
     * @param dir the directory containing the examples
     * @param examples the list of examples that must all match
     * @return list of violation messages for mismatches
     * @throws IOException if an I/O error occurs
     */
    private static List<Violation> validateAllMatch(Path dir, List<Path> examples)
            throws IOException {
        final List<Violation> violations = new ArrayList<>();
        final Path reference = examples.getFirst();
        final String referenceXdocSection = extractXdocSection(reference);

        try {
            final DetailAST referenceDetailAst = parseContent(referenceXdocSection);
            if (referenceDetailAst != null) {
                final StructuralAstNode referenceAst = toStructuralAst(referenceDetailAst);
                final List<String> referenceComments =
                        extractComments(referenceXdocSection);
                for (int index = 1; index < examples.size(); index++) {
                    final Path example = examples.get(index);
                    final Violation violation = compareSingleExample(
                            dir, example, reference, referenceAst, referenceComments
                    );
                    if (violation != null) {
                        violations.add(violation);
                    }
                }
            }
        }
        catch (CheckstyleException exception) {
            // Skip examples that can't be parsed as Java
        }

        return violations;
    }

    /**
     * Extracts content between xdoc section markers from a file. The extracted
     * lines are re-joined and parsed fresh by {@link #parseContent}, so AST line
     * numbers are relative to the start of the section, independent of header
     * length above the marker.
     *
     * @param file the file to read
     * @return the content between markers, or entire file if no markers
     * @throws IOException if an I/O error occurs
     */
    private static String extractXdocSection(Path file) throws IOException {
        final List<String> lines = Files.readAllLines(file);
        int startIndex = -1;
        int endIndex = -1;

        for (int index = 0; index < lines.size(); index++) {
            final String line = lines.get(index);
            if (line.contains(XDOC_START_MARKER)) {
                startIndex = index + 1;
            }
            else if (line.contains(XDOC_END_MARKER)) {
                endIndex = index;
                break;
            }
        }

        final String result;
        if (startIndex == -1 || endIndex == -1 || startIndex >= endIndex) {
            result = String.join("\n", lines);
        }
        else {
            result = String.join("\n", lines.subList(startIndex, endIndex));
        }

        return result;
    }

    /**
     * Parses Java content string into a DetailAST.
     *
     * @param content the Java code content to parse
     * @return the parsed AST, or null if parsing fails
     * @throws CheckstyleException if parsing fails
     */
    private static DetailAST parseContent(String content) throws CheckstyleException {
        final FileText text = new FileText(
                new File("Example.java").getAbsoluteFile(),
                content.lines().toList()
        );
        final FileContents contents = new FileContents(text);
        return JavaParser.parse(contents);
    }

    /**
     * Compares a single example file against the reference.
     *
     * @param dir          the directory containing the examples
     * @param example      the example file to compare
     * @param reference    the reference file
     * @param referenceAst the reference AST
     * @return violation message if mismatch found, null otherwise
     * @throws IOException if an I/O error occurs
     */
    private static Violation compareSingleExample(Path dir, Path example,
                                                  Path reference,
                                                  StructuralAstNode referenceAst,
                                                  List<String> referenceComments)
            throws IOException {
        final String exampleXdocSection = extractXdocSection(example);
        final String relativePath = getRelativePath(dir);
        final String exampleFileName = example.getFileName().toString();

        DetailAST exampleDetailAst = null;
        try {
            exampleDetailAst = parseContent(exampleXdocSection);
        }
        catch (CheckstyleException exception) {
            if (!isExampleUnparseable(relativePath, exampleFileName)) {
                throw new IllegalStateException(
                        "Failed to parse example: " + example, exception);
            }
        }

        final Violation result;
        if (exampleDetailAst == null) {
            result = null;
        }
        else {
            final StructuralAstNode ast = toStructuralAst(exampleDetailAst);

            final List<String> exampleComments =
                    extractComments(exampleXdocSection);

            if (referenceAst.equals(ast) && referenceComments.equals(exampleComments)) {
                result = null;
            }
            else if (referenceAst.equals(ast)) {
                result = new Violation(relativePath, reference.getFileName().toString(),
                        example.getFileName().toString(), "Comments mismatch");
            }
            else if (referenceAst.equalsIgnoringLineNumbers(ast)) {
                result = new Violation(relativePath, reference.getFileName().toString(),
                    example.getFileName().toString(),
                    "AST structure mismatch (line numbers differ only - "
                        + "check for added/removed blank lines or shifted code)");
            }
            else {
                result = new Violation(relativePath, reference.getFileName().toString(),
                        example.getFileName().toString(), "AST structure mismatch");
            }
        }

        return result;
    }

    /**
     * Converts a DetailAST into a structural representation that excludes only
     * {@code ok}, {@code violation}, and {@code xdoc section} single-line comments.
     *
     * @param ast the AST to convert
     * @return structural representation of the AST, or null if the node is a skippable comment
     */
    private static StructuralAstNode toStructuralAst(DetailAST ast) {
        final boolean ignoreName = isTypeName(ast)
                || isConstructorName(ast)
                || isExtendsAnExampleClass(ast);
        final StructuralAstNode node = new StructuralAstNode(
                ast.getType(), ast.getText(), ignoreName, ast.getLineNo(), ignoreName
        );

        for (DetailAST child = ast.getFirstChild();
             child != null;
             child = child.getNextSibling()) {
            final StructuralAstNode structuralChild = toStructuralAst(child);
            if (structuralChild != null) {
                node.addChild(structuralChild);
            }
        }
        return node;
    }

    /**
     * Checks if an AST node is an identifier representing a type name.
     *
     * @param ast the AST node to check
     * @return true if the node is a type name identifier
     */
    private static boolean isTypeName(DetailAST ast) {
        final DetailAST parent = ast.getParent();
        return parent != null
                && ast.getType() == TokenTypes.IDENT
                && (parent.getType() == TokenTypes.CLASS_DEF
                    || parent.getType() == TokenTypes.INTERFACE_DEF
                    || parent.getType() == TokenTypes.ENUM_DEF
                    || parent.getType() == TokenTypes.RECORD_DEF
                    || parent.getType() == TokenTypes.ANNOTATION_DEF);
    }

    /**
     * Checks if an AST node is an identifier representing a constructor name.
     *
     * @param ast the AST node to check
     * @return true if the node is a constructor name identifier
     */
    private static boolean isConstructorName(DetailAST ast) {
        final DetailAST parent = ast.getParent();
        return parent != null
                && ast.getType() == TokenTypes.IDENT
                && parent.getType() == TokenTypes.CTOR_DEF;
    }

    /**
     * Checks if an AST node is an identifier in an extends clause of an example class.
     *
     * @param ast the AST node to check
     * @return true if the node is an identifier in an extends clause of an example class
     */
    private static boolean isExtendsAnExampleClass(DetailAST ast) {
        final DetailAST parent = ast.getParent();
        boolean result = false;
        if (parent != null
                && ast.getType() == TokenTypes.IDENT
                && parent.getType() == TokenTypes.EXTENDS_CLAUSE) {
            final DetailAST classDef = parent.getParent();
            if (classDef != null && classDef.getType() == TokenTypes.CLASS_DEF) {
                final DetailAST className = classDef.findFirstToken(TokenTypes.IDENT);
                result = className != null
                        && className.getText().matches("Example\\d+");
            }
        }
        return result;
    }

    /**
     * Checks whether a comment is a documentation marker that should be
     * excluded from structural comparison. Skipped prefixes include
     * {@code ok}, {@code violation} (including {@code filtered violation}),
     * {@code xdoc section}, count-style {@code N violation(s)}, and
     * single-quoted continuation lines.
     *
     * @param comment the stripped comment text (everything after {@code //})
     * @return true if the comment is a marker that should be ignored
     */
    private static boolean isIgnoredComment(String comment) {
        return comment.startsWith("ok")
                || comment.startsWith("violation")
                || comment.startsWith("filtered violation")
                || comment.startsWith("xdoc section")
                || comment.contains("// ok")
                || comment.contains("// violation")
                || comment.matches("\\d+\\s+violations?.*")
                || comment.matches("'.*'");
    }

    /**
     * Extracts comments that participate in comparison. Ignored comments are
     * {@code ok}, {@code violation} (including count-style {@code N violations}),
     * xdoc section markers, and standalone continuation lines immediately
     * following a skipped marker. All other comments, including javadoc, are
     * included; inline marker comments within javadoc are excluded per
     * {@link #isIgnoredComment}.
     *
     * @param content example content
     * @return comments participating in comparison
     */
    private static List<String> extractComments(String content) {
        final List<String> comments = new ArrayList<>();
        comments.addAll(extractJavadocComments(content));
        comments.addAll(extractSingleLineComments(content));
        return comments;
    }

    /**
     * Extracts javadoc comments, stripping any trailing inline marker comment
     * (ok/violation/etc., per {@link #isIgnoredComment}) from each line rather
     * than dropping the whole line. Javadocs that become empty after stripping
     * are excluded entirely.
     *
     * @param content example content
     * @return filtered javadoc comments, excluding any that become empty
     */
    private static List<String> extractJavadocComments(String content) {
        final List<String> javadocComments = new ArrayList<>();
        final Matcher javadocMatcher = Pattern.compile("/\\*\\*[\\s\\S]*?\\*/").matcher(content);

        while (javadocMatcher.find()) {
            final String originalJavadoc = javadocMatcher.group().strip();
            final StringBuilder filteredJavadoc = new StringBuilder(256);

            for (String line : originalJavadoc.lines().toList()) {
                filteredJavadoc.append(stripInlineMarkers(line)).append('\n');
            }

            final String filteredJavadocStr = filteredJavadoc.toString().strip();
            if (!filteredJavadocStr.isEmpty()) {
                javadocComments.add(filteredJavadocStr);
            }
        }

        return javadocComments;
    }

    /**
     * Removes a trailing inline marker comment (ok/violation/filtered violation/
     * N violations/etc., per {@link #isIgnoredComment}) from a single line,
     * keeping the code (or whitespace) that precedes it. Lines whose trailing
     * {@code //} comment is not a recognized marker are returned unchanged.
     *
     * @param line the line to strip
     * @return the line with any trailing marker comment removed
     */
    private static String stripInlineMarkers(String line) {
        String result = line;
        final int commentIndex = findCommentStart(line);

        if (commentIndex >= 0) {
            final String comment = line.substring(commentIndex + 2).strip();
            if (isIgnoredComment(comment)) {
                result = line.substring(0, commentIndex).stripTrailing();
            }
        }

        return result;
    }

    /**
     * Extracts single-line ({@code //}) comments that participate in comparison,
     * skipping ok/violation/xdoc-section markers and standalone continuation
     * lines that immediately follow such a marker.
     *
     * @param content example content
     * @return single-line comments participating in comparison
     */
    private static List<String> extractSingleLineComments(String content) {
        final List<String> comments = new ArrayList<>();
        boolean prevLineWasMarker = false;

        for (String line : content.lines().toList()) {
            final int commentIndex = findCommentStart(line);

            if (commentIndex < 0) {
                prevLineWasMarker = false;
                continue;
            }

            final String comment = line.substring(commentIndex + 2).strip();
            final boolean isCodeBefore = !line.substring(0, commentIndex).isBlank();

            if (isIgnoredComment(comment)) {
                prevLineWasMarker = true;
            }
            else if (!prevLineWasMarker || isCodeBefore) {
                comments.add(comment);
                prevLineWasMarker = false;
            }
        }

        return comments;
    }

    /**
     * Finds the starting index of a single-line comment ({@code //}) in a given line,
     * ignoring comments within string literals or character literals.
     *
     * @param line the string line to search
     * @return the index of the first {@code //}, or -1 if not found or within a literal
     */
    private static int findCommentStart(String line) {
        int result = -1;
        boolean inString = false;
        boolean inChar = false;
        boolean escaped = false;

        for (int index = 0; index < line.length() - 1; index++) {
            final char current = line.charAt(index);

            if (escaped) {
                escaped = false;
            }
            else if (current == '\\') {
                escaped = true;
            }
            else if (!inChar && current == '"') {
                inString = !inString;
            }
            else if (!inString && current == '\'') {
                inChar = !inChar;
            }
            else if (isCommentAt(line, index, inString, inChar)) {
                result = index;
                break;
            }
        }

        return result;
    }

    /**
     * Checks if a single-line comment starts at the given index.
     *
     * @param line current line
     * @param index current index
     * @param inString whether currently inside a string literal
     * @param inChar whether currently inside a character literal
     * @return true if comment starts at index
     */
    private static boolean isCommentAt(String line, int index, boolean inString, boolean inChar) {
        return !inString && !inChar
                && line.charAt(index) == '/'
                && line.charAt(index + 1) == '/';
    }

    /**
     * Represents a structural AST node without skippable comments.
     * This allows for structural comparison between example files.
     * Includes literal text values and identifier names for semantic comparison,
     * and line numbers for positional consistency validation.
     *
     * <p>Line numbers are section-relative (line 1 = first line of the extracted
     * xdoc section) because {@link #parseContent} re-parses only the extracted
     * section string. Class and constructor name nodes have their line number
     * set to {@code null} so that intentional name differences do not cause false positives.
     */
    private static final class StructuralAstNode {

        private final int type;
        private final String text;
        /** Section-relative line number; null when position is intentionally ignored. */
        private final Integer lineNo;
        private final List<StructuralAstNode> children = new ArrayList<>();

        /**
         * Constructs a structural AST node.
         *
         * @param type           the token type
         * @param text           the token text from the source
         * @param ignoreText     if true, the text field is not stored (class/ctor names)
         * @param lineNo         the line number of this node within the parsed section
         * @param ignorePosition if true, the line number is not stored (class/ctor names)
         */
        private StructuralAstNode(int type, String text, boolean ignoreText,
                                  int lineNo, boolean ignorePosition) {
            this.type = type;
            if (ignoreText) {
                this.text = null;
            }
            else if (isLiteralToken(type)) {
                this.text = text;
            }
            else {
                this.text = null;
            }
            if (ignorePosition) {
                this.lineNo = null;
            }
            else {
                this.lineNo = lineNo;
            }
        }

        /**
         * Checks if a token type represents a value whose text should be compared.
         * This includes numeric, string, boolean, null literals, and identifiers.
         * Identifiers are included so that differences in variable names, parameter
         * names, annotation names, etc. are detected as mismatches.
         * Class and constructor name identifiers are excluded via the
         * {@code ignoreText} flag set in {@link #toStructuralAst}.
         *
         * @param tokenType the token type
         * @return true if the token text carries semantic value
         */
        private static boolean isLiteralToken(int tokenType) {
            return switch (tokenType) {
                case TokenTypes.NUM_INT, TokenTypes.NUM_LONG, TokenTypes.NUM_FLOAT,
                     TokenTypes.NUM_DOUBLE, TokenTypes.STRING_LITERAL,
                     TokenTypes.CHAR_LITERAL, TokenTypes.LITERAL_TRUE,
                     TokenTypes.LITERAL_FALSE, TokenTypes.LITERAL_NULL,
                     TokenTypes.IDENT -> true;
                default -> false;
            };
        }

        private void addChild(StructuralAstNode child) {
            children.add(child);
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof final StructuralAstNode other)) {
                return false;
            }
            final boolean typeMatch = type == other.type;
            final boolean textMatch = Objects.equals(text, other.text);
            final boolean lineNoMatch = Objects.equals(lineNo, other.lineNo);
            final boolean childrenMatch = children.equals(other.children);
            return typeMatch && textMatch && lineNoMatch && childrenMatch;
        }

        /**
         * Compares this node against another, ignoring line-number differences.
         * Used to distinguish a genuine structural mismatch from one caused purely
         * by a shift in line numbers (e.g. an added or removed blank line), so the
         * violation message can point reviewers toward the right kind of fix.
         *
         * @param other the node to compare against
         * @return true if the two nodes (and their children) are structurally
         *         identical except possibly for line numbers
         */
        private boolean equalsIgnoringLineNumbers(StructuralAstNode other) {
            final boolean typeMatch = type == other.type;
            final boolean textMatch = Objects.equals(text, other.text);
            boolean childrenMatch = children.size() == other.children.size();
            if (childrenMatch) {
                for (int index = 0; index < children.size(); index++) {
                    if (!children.get(index)
                        .equalsIgnoringLineNumbers(other.children.get(index))) {
                        childrenMatch = false;
                        break;
                    }
                }
            }
            return typeMatch && textMatch && childrenMatch;
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, text, lineNo, children);
        }

        @Override
        public String toString() {
            final StringBuilder sb = new StringBuilder(128);
            sb.append("StructuralAstNode{type=");
            try {
                sb.append(TokenUtil.getTokenName(type));
            }
            catch (IllegalArgumentException exception) {
                sb.append(type);
            }
            if (text != null) {
                sb.append(", text='").append(text).append('\'');
            }
            if (lineNo != null) {
                sb.append(", line=").append(lineNo);
            }
            if (!children.isEmpty()) {
                sb.append(", children=").append(children.size());
            }
            sb.append('}');
            return sb.toString();
        }

    }

    /**
     * Represents a violation found during consistency check.
     *
     * @param relativePath      relative directory path
     * @param referenceFileName reference file name
     * @param mismatchFileName  mismatch file name
     * @param reason            mismatch reason
     */
    private record Violation(String relativePath, String referenceFileName,
                             String mismatchFileName, String reason) {
        @Override
        public String toString() {
            final String template =
                """
                Directory: %s
                Reference: %s
                Mismatch:  %s
                Reason:    %s\
                """;
            return String.format(Locale.ROOT, template,
                    relativePath, referenceFileName, mismatchFileName, reason);
        }

        /**
         * Gets the pattern to use for suppression.
         *
         * @return the suppression pattern
         */
        /* package */ String getSuppressionPattern() {
            return relativePath + "/" + mismatchFileName.replace(".java", "");
        }
    }

}
