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

import static com.google.common.collect.ImmutableList.toImmutableList;
import static com.google.common.truth.Truth.assertWithMessage;
import static java.lang.Integer.parseInt;

import java.beans.PropertyDescriptor;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.beanutils.PropertyUtils;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.ConfigurationLoader.IgnoredModulesOptions;
import com.puppycrawl.tools.checkstyle.ModuleFactory;
import com.puppycrawl.tools.checkstyle.PropertiesExpander;
import com.puppycrawl.tools.checkstyle.XdocsPropertyType;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractFileSetCheck;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.checks.javadoc.AbstractJavadocCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.AccessModifierOption;
import com.puppycrawl.tools.checkstyle.internal.annotation.PreserveOrder;
import com.puppycrawl.tools.checkstyle.internal.utils.CheckUtil;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.internal.utils.XdocUtil;
import com.puppycrawl.tools.checkstyle.internal.utils.XmlUtil;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * Validates xdocs pages generated during the Maven {@code process-classes} phase.
 */
public class XdocsPagesTest {

    private static final Path SITE_PATH = Path.of("src/site/site.xml");
    private static final Path CHECKSTYLE_JS_PATH = Path.of(
        "src/site/resources/js/checkstyle.js");

    private static final Path AVAILABLE_CHECKS_PATH = Path.of("src/site/xdoc/checks.xml");
    private static final Path AVAILABLE_FILE_FILTERS_PATH = Path.of(
        "src/site/xdoc/filefilters/index.xml");
    private static final Path AVAILABLE_FILTERS_PATH = Path.of("src/site/xdoc/filters/index.xml");

    private static final Pattern VERSION = Pattern.compile("\\d+\\.\\d+(\\.\\d+)?");

    private static final Pattern DESCRIPTION_VERSION = Pattern
            .compile("^Since Checkstyle \\d+\\.\\d+(\\.\\d+)?");

    private static final Pattern END_OF_SENTENCE = Pattern.compile("(.*?\\.)\\s", Pattern.DOTALL);

    /** Matches the numeric id, e.g. "Example3" or "UseCase1", from a "-config" paragraph id. */
    private static final Pattern EXAMPLE_ID_PATTERN =
            Pattern.compile("^((?:Example|UseCase)\\d+)-config$");

    /** Strips inline HTML tags left in scraped paragraph text except {@code <code>} tags. */
    private static final Pattern TAG_PATTERN = Pattern.compile("</?(?!code\\b)[a-zA-Z][^>]*>");

    private static final List<String> XML_FILESET_LIST = List.of(
            "TreeWalker",
            "name=\"Checker\"",
            "name=\"Header\"",
            "name=\"LineLength\"",
            "name=\"Translation\"",
            "name=\"SeverityMatchFilter\"",
            "name=\"SuppressWithNearbyTextFilter\"",
            "name=\"SuppressWithPlainTextCommentFilter\"",
            "name=\"SuppressionFilter\"",
            "name=\"SuppressionSingleFilter\"",
            "name=\"SuppressWarningsFilter\"",
            "name=\"BeforeExecutionExclusionFileFilter\"",
            "name=\"RegexpHeader\"",
            "name=\"MultiFileRegexpHeader\"",
            "name=\"RegexpOnFilename\"",
            "name=\"RegexpSingleline\"",
            "name=\"RegexpMultiline\"",
            "name=\"JavadocPackage\"",
            "name=\"LineEnding\"",
            "name=\"NewlineAtEndOfFile\"",
            "name=\"OrderedProperties\"",
            "name=\"UniqueProperties\"",
            "name=\"FileLength\"",
            "name=\"FileTabCharacter\""
    );

    private static final Set<String> CHECK_PROPERTIES = getProperties(AbstractCheck.class);
    private static final Set<String> JAVADOC_CHECK_PROPERTIES =
            getProperties(AbstractJavadocCheck.class);
    private static final Set<String> FILESET_PROPERTIES = getProperties(AbstractFileSetCheck.class);

    private static final Set<String> UNDOCUMENTED_PROPERTIES = Set.of(
            "Checker.classLoader",
            "Checker.classloader",
            "Checker.moduleClassLoader",
            "Checker.moduleFactory",
            "TreeWalker.classLoader",
            "TreeWalker.moduleFactory",
            "TreeWalker.cacheFile",
            "TreeWalker.upChild",
            "SuppressWithNearbyCommentFilter.fileContents",
            "SuppressionCommentFilter.fileContents"
    );

    private static final Set<String> PROPERTIES_ALLOWED_GET_TYPES_FROM_METHOD = Set.of(
            // static field (all upper case)
            "SuppressWarningsHolder.aliasList",
            // loads string into memory similar to file
            "Header.header",
            "RegexpHeader.header",
            // property is an int, but we cut off excess to accommodate old versions
            "RedundantModifier.jdkVersion",
            // until https://github.com/checkstyle/checkstyle/issues/13376
            "CustomImportOrder.customImportOrderRules"
    );

    private static final Set<String> SUN_MODULES = Collections.unmodifiableSet(
        CheckUtil.getConfigSunStyleModules());
    // ignore the not yet properly covered modules while testing newly added ones
    // add proper sections to the coverage report and integration tests
    // and then remove this list eventually
    private static final Set<String> IGNORED_SUN_MODULES = Set.of(
            "ArrayTypeStyle",
            "AvoidNestedBlocks",
            "AvoidStarImport",
            "ConstantName",
            "DesignForExtension",
            "EmptyBlock",
            "EmptyForIteratorPad",
            "EmptyStatement",
            "EqualsHashCode",
            "FileLength",
            "FileTabCharacter",
            "FinalClass",
            "FinalParameters",
            "GenericWhitespace",
            "HideUtilityClassConstructor",
            "IllegalImport",
            "IllegalInstantiation",
            "InnerAssignment",
            "InterfaceIsType",
            "JavadocMethod",
            "JavadocPackage",
            "JavadocType",
            "JavadocVariable",
            "LocalFinalVariableName",
            "LocalVariableName",
            "MagicNumber",
            "MemberName",
            "MethodLength",
            "MethodName",
            "MissingJavadocMethod",
            "MissingSwitchDefault",
            "ModifierOrder",
            "NewlineAtEndOfFile",
            "PackageName",
            "ParameterName",
            "ParameterNumber",
            "ParenPad",
            "RedundantImport",
            "RedundantModifier",
            "RegexpSingleline",
            "SimplifyBooleanExpression",
            "SimplifyBooleanReturn",
            "StaticVariableName",
            "TodoComment",
            "Translation",
            "TypecastParenPad",
            "TypeName",
            "UnusedImports",
            "UpperEll",
            "VisibilityModifier"
    );

    private static final Set<String> GOOGLE_MODULES = Collections.unmodifiableSet(
        CheckUtil.getConfigGoogleStyleModules());

    // Requirement is not yet public.
    private static final Set<String> IGNORED_GOOGLE_MODULES = Set.of(
            "RegexpSingleline"
    );

    private static final Set<String> OPENJDK_MODULES = Collections.unmodifiableSet(
        CheckUtil.getConfigOpenJdkStyleModules());

    private static final Set<String> DOC_COMMENTS_MODULES = Collections.unmodifiableSet(
        CheckUtil.getConfigDocCommentsStyleModules());

    private static final Set<String> NON_MODULE_XDOC = Set.of(
        "config-system-properties.xml",
        "sponsoring.xml",
        "consulting.xml",
        "index.xml",
        "extending.xml",
        "contributing.xml",
        "running.xml",
        "checks.xml",
        "property-types.xml",
        "google-style.xml",
        "openjdk-style.xml",
        "sun-style.xml",
        "doc-comments-style.xml",
        "style-configs.xml",
        "writing-filters.xml",
        "writing-filefilters.xml",
        "eclipse.xml",
        "netbeans.xml",
        "idea.xml",
        "beginning-development.xml",
        "writing-checks.xml",
        "config.xml",
        "report-issue.xml",
        "result-reports.xml",
        "xpath.xml",
        "google_style.xml",
        "openjdk_style.xml",
        "sun_style.xml",
        "property_types.xml",
        "releasenotes.xml",
        "report_issue.xml",
        "result_reports.xml",
        "style_configs.xml",
        "writingchecks.xml",
        "writingfilefilters.xml",
        "writingfilters.xml",
        "writingjavadocchecks.xml",
        "writinglisteners.xml",
        "anttask.xml",
        "beginning_development.xml",
        "doc_comments_style.xml"
    );

    private static final String NAMES_MUST_BE_IN_ALPHABETICAL_ORDER_SITE_PATH =
            " names must be in alphabetical order at " + SITE_PATH;

    /**
     * Verifies that every check is listed on the checks page. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllChecksPresentOnAvailableChecksPage() throws Exception {
        final String availableChecks = Files.readString(AVAILABLE_CHECKS_PATH);

        CheckUtil.getSimpleNames(CheckUtil.getCheckstyleChecks())
            .forEach(checkName -> {
                if (!isPresent(availableChecks, checkName)) {
                    assertWithMessage(
                            "%s is not correctly listed on Available Checks page - add it to %s",
                            checkName, AVAILABLE_CHECKS_PATH).fail();
                }
            });
    }

    private static boolean isPresent(String availableChecks, String checkName) {
        final String linkPattern = String.format(Locale.ROOT,
                "(?s).*<a href=\"[^\"]+#%1$s\">([\\r\\n\\s])*%1$s([\\r\\n\\s])*</a>.*",
                checkName);
        return availableChecks.matches(linkPattern);
    }

    /**
     * Verifies that every configuration page is linked from the site. A verify method is not used,
     * as this validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllConfigsHaveLinkInSite() throws Exception {
        final String siteContent = Files.readString(SITE_PATH);

        for (Path path : XdocUtil.getXdocsConfigFilePaths(XdocUtil.getXdocsFilePaths())) {
            final String expectedFile = path.toString()
                    .replace(".xml", ".html")
                    .replaceAll("\\\\", "/")
                    .replaceAll("src[\\\\/]site[\\\\/]xdoc[\\\\/]", "");
            final boolean isConfigHtmlFile = Pattern.matches("config_[a-z]+.html", expectedFile);
            final boolean isChecksIndexHtmlFile = "checks/index.html".equals(expectedFile);
            final boolean isOldReleaseNotes = path.toString().contains("release-notes-");
            final boolean isInnerPage = "report-issue.html".equals(expectedFile);
            final boolean isRedirectStub = Set.of(
                    "google_style.html",
                    "openjdk_style.html",
                    "sun_style.html",
                    "property_types.html",
                    "releasenotes.html",
                    "report_issue.html",
                    "result_reports.html",
                    "style_configs.html",
                    "writingchecks.html",
                    "writingfilefilters.html",
                    "writingfilters.html",
                    "writingjavadocchecks.html",
                    "writinglisteners.html",
                    "anttask.html",
                    "beginning_development.html",
                    "doc_comments_style.html"
            ).contains(expectedFile);

            if (!isConfigHtmlFile && !isChecksIndexHtmlFile
                && !isOldReleaseNotes && !isInnerPage && !isRedirectStub) {
                final String expectedLink = String.format(Locale.ROOT, "href=\"%s\"", expectedFile);
                assertWithMessage("Expected to find link to '%s' in %s", expectedLink, SITE_PATH)
                        .that(siteContent)
                        .contains(expectedLink);
            }
        }
    }

    /**
     * Verifies that the modules page matches the module summaries. A verify method is not used, as
     * this validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllModulesPageInSyncWithModuleSummaries() throws Exception {
        validateModulesSyncWithTheirSummaries(AVAILABLE_CHECKS_PATH,
            (Path path) -> {
                final String fileName = path.getFileName().toString();
                return isNonModulePage(fileName) || !path.toString().contains("checks");
            });

        validateModulesSyncWithTheirSummaries(AVAILABLE_FILTERS_PATH,
            (Path path) -> {
                final String fileName = path.getFileName().toString();
                return isNonModulePage(fileName)
                    || path.toString().contains("checks")
                    || path.toString().contains("filefilters");
            });

        validateModulesSyncWithTheirSummaries(AVAILABLE_FILE_FILTERS_PATH,
            (Path path) -> {
                final String fileName = path.getFileName().toString();
                return isNonModulePage(fileName) || !path.toString().contains("filefilters");
            });
    }

    private static void validateModulesSyncWithTheirSummaries(Path availablePagePath,
                                                              PredicateProcess skipPredicate)
            throws Exception {
        for (Path path : XdocUtil.getXdocsConfigFilePaths(XdocUtil.getXdocsFilePaths())) {
            if (skipPredicate.hasFit(path)) {
                continue;
            }

            final String fileName = path.getFileName().toString();
            final Map<String, String> summaries = readSummaries(availablePagePath);
            final NodeList subsectionSources = getTagSourcesNode(path, "subsection");

            for (int position = 0; position < subsectionSources.getLength(); position++) {
                final Node subsection = subsectionSources.item(position);
                final String subsectionName = XmlUtil.getNameAttributeOfNode(subsection);
                if (!"Description".equals(subsectionName)) {
                    continue;
                }

                final String moduleName = XmlUtil.getNameAttributeOfNode(
                    subsection.getParentNode());
                final Matcher matcher = END_OF_SENTENCE.matcher(subsection.getTextContent());
                assertWithMessage(
                    "The first sentence of the \"Description\" subsection for "
                        + "the module %s in the file \"%s\" should end with a period",
                    moduleName, fileName)
                    .that(matcher.find())
                    .isTrue();

                final String firstSentence = XmlUtil.sanitizeXml(matcher.group(1));

                assertWithMessage(
                    "The summary for module %s in the file \"%s\" "
                        + "should match the first sentence of "
                        + "the \"Description\" subsection for this module in the file \"%s\"",
                    moduleName, availablePagePath, fileName)
                    .that(summaries.get(moduleName))
                    .isEqualTo(firstSentence);
            }
        }
    }

    /**
     * Verifies that the category tables match the checks page. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCategoryIndexPageTableInSyncWithAllChecksPageTable() throws Exception {
        final Map<String, String> summaries = readSummaries(AVAILABLE_CHECKS_PATH);
        for (Path path : XdocUtil.getXdocsConfigFilePaths(XdocUtil.getXdocsFilePaths())) {
            final String fileName = path.getFileName().toString();
            if (!"index.xml".equals(fileName)
                    // Filters are excluded because they are not included in the main checks.xml
                    // file and have their own separate validation in
                    // testAllFiltersIndexPageTable()
                    || path.getParent().toString().contains("filters")) {
                continue;
            }

            final NodeList sources = getTagSourcesNode(path, "tr");

            for (int position = 0; position < sources.getLength(); position++) {
                final Node tableRow = sources.item(position);
                final Iterator<Node> cells = XmlUtil
                        .findChildElementsByTag(tableRow, "td").iterator();
                final String checkName = XmlUtil.sanitizeXml(cells.next().getTextContent());
                final String description = XmlUtil.sanitizeXml(cells.next().getTextContent());
                assertWithMessage(
                    "The summary for check %s in the file \"%s\" "
                        + "should match the summary for this check in the file \"%s\"",
                    checkName, path, AVAILABLE_CHECKS_PATH)
                    .that(description)
                    .isEqualTo(summaries.get(checkName));
            }
        }
    }

    /**
     * Verifies the tables of the filter index pages. A verify method is not used, as this validates
     * project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllFiltersIndexPageTable() throws Exception {
        validateFilterTypeIndexPage(AVAILABLE_FILTERS_PATH);
        validateFilterTypeIndexPage(AVAILABLE_FILE_FILTERS_PATH);
    }

    private static void validateFilterTypeIndexPage(Path availablePath)
            throws Exception {
        final NodeList tableRowSources = getTagSourcesNode(availablePath, "tr");

        for (int position = 0; position < tableRowSources.getLength(); position++) {
            final Node tableRow = tableRowSources.item(position);
            final Iterator<Node> tdCells = XmlUtil
                .findChildElementsByTag(tableRow, "td").iterator();

            assertWithMessage("Filter name cell at row %s in %s should exist", position + 1,
                availablePath)
                .that(tdCells.hasNext())
                .isTrue();
            final Node nameCell = tdCells.next();
            final String filterName = XmlUtil.sanitizeXml(nameCell.getTextContent().trim());

            assertWithMessage("Description cell for %s in index.xml should exist", filterName)
                .that(tdCells.hasNext())
                .isTrue();

            assertWithMessage("Filter name at row %s in %s should not be empty", position + 1,
                availablePath)
                .that(filterName)
                .isNotEmpty();

            final Node descriptionCell = tdCells.next();
            final String description = XmlUtil.sanitizeXml(
                descriptionCell.getTextContent().trim());

            assertWithMessage("Filter description for %s in %s should not be empty", filterName,
                availablePath)
                .that(description)
                .isNotEmpty();

            assertWithMessage("Filter description for %s in %s should end with a period",
                filterName, availablePath)
                .that(description.charAt(description.length() - 1))
                .isEqualTo('.');
        }
    }

    private static NodeList getTagSourcesNode(Path availablePath, String tagName)
            throws Exception {
        final String input = Files.readString(availablePath);
        final Document document = XmlUtil.getRawXml(
            availablePath.toString(), input, input);

        return document.getElementsByTagName(tagName);
    }

    /**
     * Verifies the alphabetical order of the site navigation. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAlphabetOrderInNames() throws Exception {
        final NodeList nodes = getTagSourcesNode(SITE_PATH, "item");

        for (int nodeIndex = 0; nodeIndex < nodes.getLength(); nodeIndex++) {
            final Node current = nodes.item(nodeIndex);

            if ("Checks".equals(XmlUtil.getNameAttributeOfNode(current))) {
                final List<String> groupNames = getNames(current);
                final List<String> groupNamesSorted = groupNames.stream()
                        .sorted()
                        .toList();

                assertWithMessage("Group%s", NAMES_MUST_BE_IN_ALPHABETICAL_ORDER_SITE_PATH)
                        .that(groupNames)
                        .containsExactlyElementsIn(groupNamesSorted)
                        .inOrder();

                Node groupNode = current.getFirstChild();
                int index = 0;
                final int totalGroups = XmlUtil.getChildrenElements(current).size();
                while (index < totalGroups) {
                    if ("item".equals(groupNode.getNodeName())) {
                        final List<String> checkNames = getNames(groupNode);
                        final List<String> checkNamesSorted = checkNames.stream()
                                .sorted()
                                .toList();
                        assertWithMessage("Check%s", NAMES_MUST_BE_IN_ALPHABETICAL_ORDER_SITE_PATH)
                                .that(checkNames)
                                .containsExactlyElementsIn(checkNamesSorted)
                                .inOrder();
                        index++;
                    }
                    groupNode = groupNode.getNextSibling();
                }
            }
            if ("Filters".equals(XmlUtil.getNameAttributeOfNode(current))) {
                final List<String> filterNames = getNames(current);
                final List<String> filterNamesSorted = filterNames.stream()
                        .sorted()
                        .toList();
                assertWithMessage("Filter%s", NAMES_MUST_BE_IN_ALPHABETICAL_ORDER_SITE_PATH)
                        .that(filterNames)
                        .containsExactlyElementsIn(filterNamesSorted)
                        .inOrder();
            }
            if ("File Filters".equals(XmlUtil.getNameAttributeOfNode(current))) {
                final List<String> fileFilterNames = getNames(current);
                final List<String> fileFilterNamesSorted = fileFilterNames.stream()
                        .sorted()
                        .toList();
                assertWithMessage("File Filter%s", NAMES_MUST_BE_IN_ALPHABETICAL_ORDER_SITE_PATH)
                        .that(fileFilterNames)
                        .containsExactlyElementsIn(fileFilterNamesSorted)
                        .inOrder();
            }
        }
    }

    /**
     * Verifies that the site navigation uses the actual module names. A verify method is not used,
     * as this validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testSiteXmlModuleNamesAreInSyncWithActualNames() throws Exception {
        final NodeList nodes = getTagSourcesNode(SITE_PATH, "item");
        final Set<Class<?>> modules = CheckUtil.getCheckstyleModules();

        final List<String> checkNames = new ArrayList<>();
        final List<String> filterNames = new ArrayList<>();
        final List<String> fileFilterNames = new ArrayList<>();

        for (int nodeIndex = 0; nodeIndex < nodes.getLength(); nodeIndex++) {
            final Node current = nodes.item(nodeIndex);
            final String itemName = XmlUtil.getNameAttributeOfNode(current);

            if ("Checks".equals(itemName)) {
                for (Node groupNode : XmlUtil.getChildrenElements(current)) {
                    checkNames.addAll(getNames(groupNode));
                }
            }
            if ("Filters".equals(itemName)) {
                filterNames.addAll(getNames(current));
            }
            if ("File Filters".equals(itemName)) {
                fileFilterNames.addAll(getNames(current));
            }
        }

        assertWithMessage("Check names must be in sync with actual names at %s", SITE_PATH)
                .that(checkNames)
                .containsExactlyElementsIn(getModuleNames(modules, "checks"));
        assertWithMessage("Filter names must be in sync with actual names at %s", SITE_PATH)
                .that(filterNames)
                .containsExactlyElementsIn(getModuleNames(modules, "filters"));
        assertWithMessage("File Filter names must be in sync with actual names at %s", SITE_PATH)
                .that(fileFilterNames)
                .containsExactlyElementsIn(getModuleNames(modules, "filefilters"));
    }

    private static Set<String> getModuleNames(Set<Class<?>> modules, String subPackage) {
        final String packagePrefix = "com.puppycrawl.tools.checkstyle." + subPackage;
        final Set<Class<?>> packageModules = modules.stream()
                .filter(module -> {
                    return module.getPackageName().equals(packagePrefix)
                            || module.getPackageName().startsWith(packagePrefix + ".");
                })
                .collect(Collectors.toSet());
        return CheckUtil.getSimpleNames(packageModules);
    }

    /**
     * Verifies the alphabetical order of the index pages. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAlphabetOrderAtIndexPages() throws Exception {
        final Path allChecks = Path.of("src/site/xdoc/checks.xml");
        validateOrder(allChecks, "Check");

        final String[] groupNames = {"annotation", "blocks", "design",
            "coding", "header", "imports", "javadoc", "metrics",
            "misc", "modifier", "naming", "regexp", "sizes", "whitespace"};
        for (String name : groupNames) {
            final Path checks = Path.of("src/site/xdoc/checks/" + name + "/index.xml");
            validateOrder(checks, "Check");
        }
        validateOrder(AVAILABLE_FILTERS_PATH, "Filter");

        final Path fileFilters = Path.of("src/site/xdoc/filefilters/index.xml");
        validateOrder(fileFilters, "File Filter");
    }

    public static void validateOrder(Path path, String name) throws Exception {
        final NodeList nodes = getTagSourcesNode(path, "div");

        for (int nodeIndex = 0; nodeIndex < nodes.getLength(); nodeIndex++) {
            final Node current = nodes.item(nodeIndex);
            final List<String> names = getNamesFromIndexPage(current);
            final List<String> namesSorted = names.stream()
                    .sorted()
                    .toList();

            assertWithMessage("%s%s%s", name, NAMES_MUST_BE_IN_ALPHABETICAL_ORDER_SITE_PATH, path)
                    .that(names)
                    .containsExactlyElementsIn(namesSorted)
                    .inOrder();
        }
    }

    private static List<String> getNamesFromIndexPage(Node node) {
        final List<String> result = new ArrayList<>();
        final Set<Node> children = XmlUtil.findChildElementsByTag(node, "a");

        Node current = node.getFirstChild();
        Node treeNode = current;
        boolean getFirstChild = false;
        int index = 0;
        while (current != null && index < children.size()) {
            if ("tr".equals(current.getNodeName())) {
                treeNode = current.getNextSibling();
            }
            if ("a".equals(current.getNodeName())) {
                final String name = current.getFirstChild().getTextContent()
                    .replace(" ", "").replace("\n", "");
                result.add(name);
                current = treeNode;
                getFirstChild = false;
                index++;
            }
            else if (getFirstChild) {
                current = current.getFirstChild();
                getFirstChild = false;
            }
            else {
                current = current.getNextSibling();
                getFirstChild = true;
            }
        }
        return result;
    }

    private static List<String> getNames(Node node) {
        final Set<Node> children = XmlUtil.getChildrenElements(node);
        final List<String> result = new ArrayList<>();
        Node current = node.getFirstChild();
        int index = 0;
        while (index < children.size()) {
            if ("item".equals(current.getNodeName())) {
                final String name = XmlUtil.getNameAttributeOfNode(current);
                result.add(name);
                index++;
            }
            current = current.getNextSibling();
        }
        return result;
    }

    private static Map<String, String> readSummaries(Path availablePath) throws Exception {
        final NodeList rows = getTagSourcesNode(availablePath, "tr");
        final Map<String, String> result = new HashMap<>();

        for (int position = 0; position < rows.getLength(); position++) {
            final Node row = rows.item(position);
            final Iterator<Node> cells = XmlUtil.findChildElementsByTag(row, "td").iterator();
            final String name = XmlUtil.sanitizeXml(cells.next().getTextContent());
            final String summary = XmlUtil.sanitizeXml(cells.next().getTextContent());

            result.put(name, summary);
        }

        return result;
    }

    /**
     * Verifies the subsections of every xdoc page. A verify method is not used, as this validates
     * project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllSubSections() throws Exception {
        for (Path path : XdocUtil.getXdocsFilePaths()) {
            final String fileName = path.getFileName().toString();
            final NodeList subSections = getTagSourcesNode(path, "subsection");

            for (int position = 0; position < subSections.getLength(); position++) {
                final Node subSection = subSections.item(position);
                final Node name = subSection.getAttributes().getNamedItem("name");
                assertWithMessage("All sub-sections in '%s' must have a name", fileName)
                    .that(name)
                    .isNotNull();
                final Node id = subSection.getAttributes().getNamedItem("id");
                assertWithMessage("All sub-sections in '%s' must have an id", fileName)
                    .that(id)
                    .isNotNull();
                // Checks and filters have their own xdocs files, so the section name
                // is the same as the section id by default.
                String sectionName = XmlUtil.getNameAttributeOfNode(subSection.getParentNode());
                final String nameString = name.getNodeValue();
                final String subsectionId = id.getNodeValue();
                final String expectedId;
                if ("google-style.xml".equals(fileName)) {
                    sectionName = "Google";
                    expectedId = (sectionName + "_" + nameString).replace(' ', '_');
                }
                else if ("sun-style.xml".equals(fileName)) {
                    sectionName = "Sun";
                    expectedId = (sectionName + "_" + nameString).replace(' ', '_');
                }
                else if ("openjdk-style.xml".equals(fileName)) {
                    sectionName = "OpenJDK";
                    expectedId = (sectionName + "_" + nameString).replace(' ', '_');
                }
                else if ("doc-comments-style.xml".equals(fileName)) {
                    sectionName = "Documentation Comments";
                    expectedId = (sectionName + "_" + nameString).replace(' ', '_');
                }
                else if (sectionName.isEmpty()) {
                    expectedId = nameString.replace(' ', '_');
                }
                else {
                    expectedId = (sectionName + "_" + nameString).replace(' ', '_');
                }
                assertWithMessage("%s sub-section %s for section %s must match", fileName,
                    nameString, sectionName)
                    .that(subsectionId)
                    .isEqualTo(expectedId);
            }
        }
    }

    /**
     * Verifies that every XML example in the xdocs is valid. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllXmlExamples() throws Exception {
        for (Path path : XdocUtil.getXdocsFilePaths()) {
            final String fileName = path.getFileName().toString();
            final NodeList sources = getTagSourcesNode(path, "source");

            for (int position = 0; position < sources.getLength(); position++) {
                final String unserializedSource = sources.item(position).getTextContent()
                        .replace("...", "").trim();

                if (unserializedSource.length() > 1 && (unserializedSource.charAt(0) != '<'
                        || unserializedSource.charAt(unserializedSource.length() - 1) != '>'
                        // no dtd testing yet
                        || unserializedSource.contains("<!"))) {
                    continue;
                }

                final String code = buildXml(unserializedSource);
                // validate only
                XmlUtil.getRawXml(fileName, code, unserializedSource);

                // can't test ant structure, or old and outdated checks
                assertWithMessage("Xml is invalid, old or has outdated structure")
                        .that(fileName.startsWith("ant-task")
                                || fileName.startsWith("release-notes")
                                || fileName.startsWith("writing-javadoc-checks")
                                || isValidCheckstyleXml(fileName, code, unserializedSource))
                        .isTrue();
            }
        }
    }

    private static String buildXml(String unserializedSource) throws IOException {
        // not all examples come with the full xml structure
        String code = unserializedSource
            // don't corrupt our own cachefile
            .replace("target/cachefile", "target/cachefile-test");

        if (!hasFileSetClass(code)) {
            code = "<module name=\"TreeWalker\">\n" + code + "\n</module>";
        }
        if (!code.contains("name=\"Checker\"")) {
            code = "<module name=\"Checker\">\n" + code + "\n</module>";
        }
        if (!code.startsWith("<?xml")) {
            final String dtdPath = new File(
                    "src/main/resources/com/puppycrawl/tools/checkstyle/configuration_1_3.dtd")
                    .getCanonicalPath();

            final String template =
                """
                <?xml version="1.0"?>
                <!DOCTYPE module PUBLIC "-//Checkstyle//DTD Checkstyle Configuration 1.3//EN" "%s">
                %s\
                """;
            code = String.format(Locale.ROOT, template, dtdPath, code);
        }
        return code;
    }

    private static boolean hasFileSetClass(String xml) {
        boolean found = false;

        for (String find : XML_FILESET_LIST) {
            if (xml.contains(find)) {
                found = true;
                break;
            }
        }

        return found;
    }

    private static boolean isValidCheckstyleXml(String fileName, String code,
                                                String unserializedSource)
            throws IOException, CheckstyleException {
        // can't process non-existent examples, or out of context snippets
        if (!code.contains("com.mycompany") && !code.contains("checkstyle-packages")
                && !code.contains("MethodLimit") && !code.contains("<suppress ")
                && !code.contains("<suppress-xpath ")
                && !code.contains("<import-control ")
                && !unserializedSource.startsWith("<property ")
                && !unserializedSource.startsWith("<taskdef ")) {
            // validate checkstyle structure and contents
            try {
                final Properties properties = new Properties();

                properties.setProperty("checkstyle.header.file",
                        new File("config/java.header").getCanonicalPath());
                properties.setProperty("config.folder",
                        new File("config").getCanonicalPath());

                final PropertiesExpander expander = new PropertiesExpander(properties);
                final Configuration config = ConfigurationLoader.loadConfiguration(new InputSource(
                        new StringReader(code)), expander, IgnoredModulesOptions.EXECUTE);
                final Checker checker = new Checker();

                try {
                    final ClassLoader moduleClassLoader = Checker.class.getClassLoader();
                    checker.setModuleClassLoader(moduleClassLoader);
                    checker.configure(config);
                }
                finally {
                    checker.destroy();
                }
            }
            catch (CheckstyleException exc) {
                throw new CheckstyleException(fileName + " has invalid Checkstyle xml: "
                        + unserializedSource, exc);
            }
        }
        return true;
    }

    /**
     * Verifies the sections of every module xdoc page. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllCheckSections() throws Exception {
        final ModuleFactory moduleFactory = TestUtil.getPackageObjectFactory();

        for (Path path : XdocUtil.getXdocsConfigFilePaths(XdocUtil.getXdocsFilePaths())) {
            final String fileName = path.getFileName().toString();

            if (isNonModulePage(fileName)) {
                continue;
            }

            final NodeList sources = getTagSourcesNode(path, "section");
            String lastSectionName = null;

            for (int position = 0; position < sources.getLength(); position++) {
                final Node section = sources.item(position);
                final String sectionName = XmlUtil.getNameAttributeOfNode(section);

                if ("Content".equals(sectionName) || "Overview".equals(sectionName)) {
                    assertWithMessage("%s section '%s' should be first", fileName, sectionName)
                        .that(lastSectionName)
                        .isNull();
                    continue;
                }

                assertWithMessage(
                        "%s section '%s' shouldn't end with 'Check'", fileName, sectionName)
                                .that(sectionName.endsWith("Check"))
                                .isFalse();
                if (lastSectionName != null) {
                    assertWithMessage("%s section '%s' is out of order compared to '%s'", fileName,
                        sectionName, lastSectionName)
                                    .that(sectionName.toLowerCase(Locale.ENGLISH).compareTo(
                                            lastSectionName.toLowerCase(Locale.ENGLISH)) >= 0)
                                    .isTrue();
                }

                validateCheckSection(moduleFactory, fileName, sectionName, section);

                lastSectionName = sectionName;
            }
        }
    }

    public static boolean isNonModulePage(String fileName) {
        return NON_MODULE_XDOC.contains(fileName)
            || fileName.startsWith("release-notes")
            || Pattern.matches("config_[a-z]+.xml", fileName);
    }

    /**
     * Verifies the sections of the configuration xdoc page. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllCheckSectionsEx() throws Exception {
        final ModuleFactory moduleFactory = TestUtil.getPackageObjectFactory();

        final Path path = Path.of(XdocUtil.DIRECTORY_PATH + "/config.xml");
        final String fileName = path.getFileName().toString();

        final NodeList sources = getTagSourcesNode(path, "section");

        for (int position = 0; position < sources.getLength(); position++) {
            final Node section = sources.item(position);
            final String sectionName = XmlUtil.getNameAttributeOfNode(section);

            if (!"Checker".equals(sectionName) && !"TreeWalker".equals(sectionName)) {
                continue;
            }

            validateCheckSection(moduleFactory, fileName, sectionName, section);
        }
    }

    private static void validateCheckSection(ModuleFactory moduleFactory, String fileName,
            String sectionName, Node section)
                    throws Exception {
        final Object instance;

        try {
            instance = moduleFactory.createModule(sectionName);
        }
        catch (CheckstyleException exc) {
            throw new CheckstyleException(fileName + " couldn't find class: " + sectionName, exc);
        }

        int subSectionPos = 0;
        for (Node subSection : XmlUtil.getChildrenElements(section)) {
            if (subSectionPos == 0 && "p".equals(subSection.getNodeName())) {
                validateSinceDescriptionSection(fileName, sectionName, subSection);
                continue;
            }
            if ("div".equals(subSection.getNodeName())) {
                continue;
            }

            final String subSectionName = XmlUtil.getNameAttributeOfNode(subSection);

            // can be in different orders, and completely optional
            if ("Notes".equals(subSectionName)
                    || "Rule Description".equals(subSectionName)
                    || "Metadata".equals(subSectionName)) {
                continue;
            }

            subSectionPos = handleOptionalSubSections(subSectionPos, subSectionName, fileName,
                    sectionName, instance);

            assertWithMessage("%s section '%s' should be in order", fileName, sectionName)
                .that(subSectionName)
                .isEqualTo(getSubSectionName(subSectionPos));

            switch (subSectionPos) {
                case 0 -> validateDescriptionSection(fileName, sectionName, subSection);
                case 1 -> validatePropertySection(fileName, sectionName, subSection, instance);
                case 4 -> validateUsageExample(fileName, sectionName, subSection);
                case 5 -> validateViolationSection(fileName, sectionName, subSection, instance);
                case 6 -> validateFullyQualifiedNameSection(
                        fileName, sectionName, subSection, instance);
                case 7 -> validateParentSection(fileName, sectionName, subSection);
                default -> {
                    // no code by design
                }
            }

            subSectionPos++;
        }

        if ("Checker".equals(sectionName)) {
            assertWithMessage("%s section '%s' should contain up to 'Package' sub-section",
                fileName, sectionName)
                    .that(subSectionPos)
                    .isGreaterThan(6);
        }
        else {
            assertWithMessage("%s section '%s' should contain up to 'Parent' sub-section", fileName,
                sectionName)
                    .that(subSectionPos)
                    .isGreaterThan(7);
        }
    }

    /**
     * Handles optional subsections that can be skipped if they have nothing to report.
     *
     * @param subSectionPos the current subsection position
     * @param subSectionName the subsection name
     * @param fileName the file name for error messages
     * @param sectionName the section name for error messages
     * @param instance the module instance
     * @return the updated subsection position
     * @throws Exception if validation fails
     */
    private static int handleOptionalSubSections(int subSectionPos, String subSectionName,
            String fileName, String sectionName, Object instance)
                    throws Exception {
        int resultPos = subSectionPos;

        if (resultPos == 1 && !"Properties".equals(subSectionName)) {
            validatePropertySection(fileName, sectionName, null, instance);
            resultPos++;
        }
        if (resultPos == 3 && !"Use Cases".equals(subSectionName)) {
            resultPos++;
        }
        if (resultPos == 5 && !"Violation Messages".equals(subSectionName)) {
            validateViolationSection(fileName, sectionName, null, instance);
            resultPos++;
        }

        return resultPos;
    }

    private static void validateSinceDescriptionSection(String fileName, String sectionName,
            Node subSection) {
        assertWithMessage(
            "%s section '%s' should have a valid version at the start of the description like:\n%s",
                    fileName, sectionName, DESCRIPTION_VERSION.pattern())
                .that(DESCRIPTION_VERSION.matcher(subSection.getTextContent().trim()).find())
                .isTrue();
    }

    private static Object getSubSectionName(int subSectionPos) {
        return switch (subSectionPos) {
            case 0 -> "Description";
            case 1 -> "Properties";
            case 2 -> "Examples";
            case 3 -> "Use Cases";
            case 4 -> "Example of Usage";
            case 5 -> "Violation Messages";
            case 6 -> "Fully Qualified Name";
            case 7 -> "Parent Module";
            default -> null;
        };
    }

    private static void validateDescriptionSection(String fileName, String sectionName,
            Node subSection) {
        if ("config-filters.xml".equals(fileName) && "SuppressionXpathFilter".equals(sectionName)) {
            validateListOfSuppressionXpathFilterIncompatibleChecks(subSection);
        }
    }

    private static void validateListOfSuppressionXpathFilterIncompatibleChecks(Node subSection) {
        assertWithMessage(
            "Incompatible check list should match XpathRegressionTest.INCOMPATIBLE_CHECK_NAMES")
            .that(getListById(subSection, "SuppressionXpathFilter_IncompatibleChecks"))
            .isEqualTo(XpathRegressionTest.INCOMPATIBLE_CHECK_NAMES);
        final Set<String> suppressionXpathFilterJavadocChecks = getListById(subSection,
                "SuppressionXpathFilter_JavadocChecks");
        assertWithMessage(
            "Javadoc check list should match XpathRegressionTest.INCOMPATIBLE_JAVADOC_CHECK_NAMES")
            .that(suppressionXpathFilterJavadocChecks)
            .isEqualTo(XpathRegressionTest.INCOMPATIBLE_JAVADOC_CHECK_NAMES);
    }

    private static void validatePropertySection(String fileName, String sectionName,
            Node subSection, Object instance)
                    throws Exception {
        final Set<String> properties = getProperties(instance.getClass());
        final Class<?> clss = instance.getClass();

        fixCapturedProperties(sectionName, instance, clss, properties);

        if (subSection != null) {
            assertWithMessage("%s section '%s' should have no properties to show", fileName,
                sectionName)
                .that(properties)
                .isNotEmpty();

            final Set<Node> nodes = XmlUtil.getChildrenElements(subSection);
            assertWithMessage("%s section '%s' subsection 'Properties' should have one child node",
                fileName, sectionName)
                .that(nodes)
                .hasSize(1);

            final Node div = nodes.iterator().next();
            assertWithMessage("%s section '%s' subsection 'Properties' has unexpected child node",
                fileName, sectionName)
                .that(div.getNodeName())
                .isEqualTo("div");
            final String wrapperMessage = String.format(Locale.ROOT,
                "%s section '%s' subsection 'Properties'"
                    + " wrapping div for table needs the class 'wrapper'",
                fileName, sectionName);
            assertWithMessage(wrapperMessage)
                    .that(div.hasAttributes())
                    .isTrue();
            assertWithMessage(wrapperMessage)
                .that(div.getAttributes().getNamedItem("class").getNodeValue())
                .isNotNull();
            assertWithMessage(wrapperMessage)
                    .that(div.getAttributes().getNamedItem("class").getNodeValue())
                    .contains("wrapper");

            final Node table = XmlUtil.getFirstChildElement(div);
            assertWithMessage("%s section '%s' subsection 'Properties' has unexpected child node",
                fileName, sectionName)
                .that(table.getNodeName())
                .isEqualTo("table");

            validatePropertySectionPropertiesOrder(fileName, sectionName, table, properties);

            validatePropertySectionProperties(fileName, sectionName, table, instance,
                    properties);
        }

        assertWithMessage(
                "%s section '%s' should show properties: %s", fileName, sectionName, properties)
            .that(properties)
            .isEmpty();
    }

    private static void validatePropertySectionPropertiesOrder(String fileName, String sectionName,
                                                               Node table, Set<String> properties) {
        final Set<Node> rows = XmlUtil.getChildrenElements(table);
        final List<String> orderedPropertyNames = new ArrayList<>(properties);
        final List<String> tablePropertyNames = new ArrayList<>();

        // javadocTokens and tokens should be last
        if (orderedPropertyNames.contains("javadocTokens")) {
            orderedPropertyNames.remove("javadocTokens");
            orderedPropertyNames.add("javadocTokens");
        }
        if (orderedPropertyNames.contains("tokens")) {
            orderedPropertyNames.remove("tokens");
            orderedPropertyNames.add("tokens");
        }

        rows
            .stream()
            // First row is header row
            .skip(1)
            .forEach(row -> {
                final List<Node> columns = new ArrayList<>(XmlUtil.getChildrenElements(row));
                assertWithMessage("%s section '%s' should have the requested columns", fileName,
                    sectionName)
                    .that(columns)
                    .hasSize(5);

                final String propertyName = columns.getFirst().getTextContent();
                tablePropertyNames.add(propertyName);
            });

        assertWithMessage("%s section '%s' should have properties in the requested order", fileName,
            sectionName)
            .that(tablePropertyNames)
            .isEqualTo(orderedPropertyNames);
    }

    private static void fixCapturedProperties(String sectionName, Object instance, Class<?> clss,
            Set<String> properties) {
        // remove global properties that don't need documentation
        if (hasParentModule(sectionName)) {
            if (AbstractJavadocCheck.class.isAssignableFrom(clss)) {
                properties.removeAll(JAVADOC_CHECK_PROPERTIES);

                // override
                properties.add("violateExecutionOnNonTightHtml");
            }
            else if (AbstractCheck.class.isAssignableFrom(clss)) {
                properties.removeAll(CHECK_PROPERTIES);
            }
        }
        if (AbstractFileSetCheck.class.isAssignableFrom(clss)) {
            properties.removeAll(FILESET_PROPERTIES);

            // override
            properties.add("fileExtensions");
        }

        // remove undocumented properties
        new HashSet<>(properties).stream()
            .filter(prop -> UNDOCUMENTED_PROPERTIES.contains(clss.getSimpleName() + "." + prop))
            .forEach(properties::remove);

        if (AbstractCheck.class.isAssignableFrom(clss)) {
            final AbstractCheck check = (AbstractCheck) instance;

            final int[] acceptableTokens = check.getAcceptableTokens();
            Arrays.sort(acceptableTokens);
            final int[] defaultTokens = check.getDefaultTokens();
            Arrays.sort(defaultTokens);
            final int[] requiredTokens = check.getRequiredTokens();
            Arrays.sort(requiredTokens);

            if (!Arrays.equals(acceptableTokens, defaultTokens)
                    || !Arrays.equals(acceptableTokens, requiredTokens)) {
                properties.add("tokens");
            }
        }

        if (AbstractJavadocCheck.class.isAssignableFrom(clss)) {
            final AbstractJavadocCheck check = (AbstractJavadocCheck) instance;

            final int[] acceptableJavadocTokens = check.getAcceptableJavadocTokens();
            Arrays.sort(acceptableJavadocTokens);
            final int[] defaultJavadocTokens = check.getDefaultJavadocTokens();
            Arrays.sort(defaultJavadocTokens);
            final int[] requiredJavadocTokens = check.getRequiredJavadocTokens();
            Arrays.sort(requiredJavadocTokens);

            if (!Arrays.equals(acceptableJavadocTokens, defaultJavadocTokens)
                    || !Arrays.equals(acceptableJavadocTokens, requiredJavadocTokens)) {
                properties.add("javadocTokens");
            }
        }
    }

    private static void validatePropertySectionProperties(String fileName, String sectionName,
            Node table, Object instance, Set<String> properties)
                    throws Exception {
        boolean skip = true;
        boolean didJavadocTokens = false;
        boolean didTokens = false;

        for (Node row : XmlUtil.getChildrenElements(table)) {
            final List<Node> columns = new ArrayList<>(XmlUtil.getChildrenElements(row));

            assertWithMessage("%s section '%s' should have the requested columns", fileName,
                sectionName)
                .that(columns)
                .hasSize(5);

            if (skip) {
                assertWithMessage("%s section '%s' should have the specific title", fileName,
                    sectionName)
                    .that(columns.getFirst().getTextContent())
                    .isEqualTo("name");
                assertWithMessage("%s section '%s' should have the specific title", fileName,
                    sectionName)
                    .that(columns.get(1).getTextContent())
                    .isEqualTo("description");
                assertWithMessage("%s section '%s' should have the specific title", fileName,
                    sectionName)
                    .that(columns.get(2).getTextContent())
                    .isEqualTo("type");
                assertWithMessage("%s section '%s' should have the specific title", fileName,
                    sectionName)
                    .that(columns.get(3).getTextContent())
                    .isEqualTo("default value");
                assertWithMessage("%s section '%s' should have the specific title", fileName,
                    sectionName)
                    .that(columns.get(4).getTextContent())
                    .isEqualTo("since");

                skip = false;
                continue;
            }

            assertWithMessage("%s section '%s' should have token properties last", fileName,
                sectionName)
                    .that(didTokens)
                    .isFalse();

            final String propertyName = columns.getFirst().getTextContent();
            assertWithMessage("%s section '%s' should not contain the property: %s", fileName,
                sectionName, propertyName)
                    .that(properties.remove(propertyName))
                    .isTrue();

            if ("tokens".equals(propertyName)) {
                final AbstractCheck check = (AbstractCheck) instance;
                validatePropertySectionPropertyTokens(fileName, sectionName, check, columns);
                didTokens = true;
            }
            else if ("javadocTokens".equals(propertyName)) {
                final AbstractJavadocCheck check = (AbstractJavadocCheck) instance;
                validatePropertySectionPropertyJavadocTokens(fileName, sectionName, check, columns);
                didJavadocTokens = true;
            }
            else {
                assertWithMessage(
                    "%s section '%s' should have javadoc token properties"
                        + " next to last, before tokens",
                    fileName, sectionName)
                    .that(didJavadocTokens)
                    .isFalse();

                validatePropertySectionPropertyEx(fileName, sectionName, instance, columns,
                        propertyName);
            }

            assertWithMessage("%s section '%s' should have a version for %s",
                            fileName, sectionName, propertyName)
                    .that(columns.get(4).getTextContent().trim())
                    .isNotEmpty();
            assertWithMessage("%s section '%s' should have a valid version for %s",
                            fileName, sectionName, propertyName)
                    .that(columns.get(4).getTextContent().trim())
                    .matches(VERSION);
        }
    }

    private static void validatePropertySectionPropertyEx(String fileName, String sectionName,
            Object instance, List<Node> columns, String propertyName)
                    throws Exception {
        assertWithMessage("%s section '%s' should have a description for %s",
                        fileName, sectionName, propertyName)
                .that(columns.get(1).getTextContent().trim())
                .isNotEmpty();
        assertWithMessage("%s section '%s' should have a description for %s"
                        + " that starts with uppercase character",
                        fileName, sectionName, propertyName)
                .that(Character.isUpperCase(columns.get(1).getTextContent().trim().charAt(0)))
                .isTrue();

        final String actualTypeName = columns.get(2).getTextContent().replace("\n", "")
                .replace("\r", "").replaceAll(" +", " ").trim();

        assertWithMessage(
                "%s section '%s' should have a type for %s", fileName, sectionName, propertyName)
                        .that(actualTypeName)
                        .isNotEmpty();

        final Field field = getField(instance.getClass(), propertyName);
        final Class<?> fieldClass = getFieldClass(fileName, sectionName, instance, field,
                propertyName);

        final String expectedTypeName = Optional.ofNullable(field)
                .map(nonNullField -> nonNullField.getAnnotation(XdocsPropertyType.class))
                .map(propertyType -> propertyType.value().getDescription())
                .map(XdocsPagesTest::simplifyTypeName)
                .orElseGet(fieldClass::getSimpleName);
        final String expectedValue = getModulePropertyExpectedValue(sectionName, propertyName,
                field, fieldClass, instance);

        assertWithMessage("%s section '%s' should have the type for %s", fileName, sectionName,
            propertyName)
            .that(actualTypeName)
            .isEqualTo(expectedTypeName);

        if (expectedValue != null) {
            final String actualValue = columns.get(3).getTextContent().trim()
                    .replaceAll("\\s+", " ")
                    .replaceAll("\\s,", ",");

            assertWithMessage("%s section '%s' should have the value for %s", fileName, sectionName,
                propertyName)
                .that(actualValue)
                .isEqualTo(expectedValue);
        }
    }

    private static String simplifyTypeName(String fullTypeName) {
        final int separatorIndex = Math.max(fullTypeName.lastIndexOf('$'),
                fullTypeName.lastIndexOf('.'));
        return fullTypeName.substring(separatorIndex + 1);
    }

    private static void validatePropertySectionPropertyTokens(String fileName, String sectionName,
            AbstractCheck check, List<Node> columns) {
        assertWithMessage("%s section '%s' should have the basic token description", fileName,
            sectionName)
            .that(columns.get(1).getTextContent())
            .isEqualTo("tokens to check");

        final String acceptableTokenText = columns.get(2).getTextContent().trim();
        String expectedAcceptableTokenText = "subset of tokens "
                + CheckUtil.getTokenText(check.getAcceptableTokens(),
                check.getRequiredTokens());
        if (isAllTokensAcceptable(check)) {
            expectedAcceptableTokenText = "set of any supported tokens";
        }
        assertWithMessage("%s section '%s' should have all the acceptable tokens", fileName,
            sectionName)
            .that(acceptableTokenText
                        .replaceAll("\\s+", " ")
                        .replaceAll("\\s,", ",")
                        .replaceAll("\\s\\.", "."))
            .isEqualTo(expectedAcceptableTokenText);
        assertWithMessage(
            "%s's acceptable token section: %s should have ',' & '.' "
                + "at beginning of the next corresponding lines.",
            fileName, sectionName)
                        .that(isInvalidTokenPunctuation(acceptableTokenText))
                        .isFalse();

        final String defaultTokenText = columns.get(3).getTextContent().trim();
        final String expectedDefaultTokenText = CheckUtil.getTokenText(check.getDefaultTokens(),
                check.getRequiredTokens());
        if (expectedDefaultTokenText.isEmpty()) {
            assertWithMessage("Empty tokens should have 'empty' string in xdoc")
                .that(defaultTokenText)
                .isEqualTo("empty");
        }
        else {
            assertWithMessage("%s section '%s' should have all the default tokens", fileName,
                sectionName)
                .that(defaultTokenText
                            .replaceAll("\\s+", " ")
                            .replaceAll("\\s,", ",")
                            .replaceAll("\\s\\.", "."))
                .isEqualTo(expectedDefaultTokenText);
            assertWithMessage(
                "%s's default token section: %s should have ',' or '.' "
                    + "at beginning of the next corresponding lines.",
                fileName, sectionName)
                            .that(isInvalidTokenPunctuation(defaultTokenText))
                            .isFalse();
        }

    }

    private static boolean isAllTokensAcceptable(AbstractCheck check) {
        return Arrays.equals(check.getAcceptableTokens(), TokenUtil.getAllTokenIds());
    }

    private static void validatePropertySectionPropertyJavadocTokens(String fileName,
            String sectionName, AbstractJavadocCheck check, List<Node> columns) {
        assertWithMessage("%s section '%s' should have the basic token javadoc description",
            fileName, sectionName)
            .that(columns.get(1).getTextContent())
            .isEqualTo("javadoc tokens to check");

        final String acceptableTokenText = columns.get(2).getTextContent().trim();
        assertWithMessage("%s section '%s' should have all the acceptable javadoc tokens", fileName,
            sectionName)
            .that(acceptableTokenText
                        .replaceAll("\\s+", " ")
                        .replaceAll("\\s,", ",")
                        .replaceAll("\\s\\.", "."))
            .isEqualTo("subset of javadoc tokens "
                        + CheckUtil.getJavadocTokenText(check.getAcceptableJavadocTokens(),
                check.getRequiredJavadocTokens()));
        assertWithMessage(
            "%s's acceptable javadoc token section: %s should have ',' & '.' "
                + "at beginning of the next corresponding lines.",
            fileName, sectionName)
                        .that(isInvalidTokenPunctuation(acceptableTokenText))
                        .isFalse();

        final String defaultTokenText = columns.get(3).getTextContent().trim();
        assertWithMessage("%s section '%s' should have all the default javadoc tokens", fileName,
            sectionName)
            .that(defaultTokenText
                        .replaceAll("\\s+", " ")
                        .replaceAll("\\s,", ",")
                        .replaceAll("\\s\\.", "."))
            .isEqualTo(CheckUtil.getJavadocTokenText(check.getDefaultJavadocTokens(),
                check.getRequiredJavadocTokens()));
        assertWithMessage(
            "%s's default javadoc token section: %s should have ',' & '.' "
                + "at beginning of the next corresponding lines.",
            fileName, sectionName)
                        .that(isInvalidTokenPunctuation(defaultTokenText))
                        .isFalse();
    }

    private static boolean isInvalidTokenPunctuation(String tokenText) {
        return Pattern.compile("\\w,").matcher(tokenText).find()
                || Pattern.compile("\\w\\.").matcher(tokenText).find();
    }

    /**
     * Gets the name of the bean property's default value for the class.
     *
     * @param sectionName The name of the section/module being worked on
     * @param propertyName The property name to work with
     * @param field The bean property's field
     * @param fieldClass The bean property's type
     * @param instance The class instance to work with
     * @return String form of property's default value
     */
    private static String getModulePropertyExpectedValue(String sectionName, String propertyName,
            Field field, Class<?> fieldClass, Object instance)
                    throws Exception {
        String result = null;

        if (field != null) {
            result = getSpecialPropertyExpectedValue(sectionName, propertyName, fieldClass);

            if (result == null) {
                result = getPropertyExpectedValueByType(propertyName, field, fieldClass,
                        field.get(instance));
            }

            if (result == null) {
                result = "null";
            }
        }

        return result;
    }

    /**
     * Gets the default value of properties that are documented in a special way and
     * can not be derived from the property's type.
     *
     * @param sectionName The name of the section/module being worked on
     * @param propertyName The property name to work with
     * @param fieldClass The bean property's type
     * @return String form of property's default value, or {@code null} if the property
     *      is not a special case
     */
    private static String getSpecialPropertyExpectedValue(String sectionName, String propertyName,
            Class<?> fieldClass) {
        String result = null;

        if ("Checker".equals(sectionName)) {
            if ("localeCountry".equals(propertyName)) {
                result = "default locale country for the Java Virtual Machine";
            }
            else if ("localeLanguage".equals(propertyName)) {
                result = "default locale language for the Java Virtual Machine";
            }
            else if ("charset".equals(propertyName)) {
                result = "UTF-8";
            }
        }
        else if ("charset".equals(propertyName)) {
            result = "the charset property of the parent"
                + " <a href=\"https://checkstyle.org/config.html#Checker\">Checker</a> module";
        }

        if (result == null && "PropertyCacheFile".equals(fieldClass.getSimpleName())) {
            result = "null (no cache file)";
        }

        return result;
    }

    /**
     * Gets the name of the bean property's default value based on the property's type.
     *
     * @param propertyName The property name to work with
     * @param field The bean property's field
     * @param fieldClass The bean property's type
     * @param value The bean property's value
     * @return String form of property's default value
     * @noinspection IfStatementWithTooManyBranches
     * @noinspectionreason IfStatementWithTooManyBranches - complex nature of getting properties
     *      from XML files requires giant if/else statement
     */
    private static String getPropertyExpectedValueByType(String propertyName, Field field,
            Class<?> fieldClass, Object value) {
        String result = null;

        if (fieldClass == boolean.class || fieldClass == int.class) {
            result = value.toString();
        }
        else if (fieldClass == int[].class) {
            result = getIntArrayPropertyValue(value);
        }
        else if (fieldClass == double[].class) {
            result = getDoubleArrayPropertyValue(value);
        }
        else if (fieldClass == String[].class) {
            result = getStringArrayPropertyValue(propertyName, value,
                    hasPreserveOrderAnnotation(field));
        }
        else if (fieldClass == URI.class || fieldClass == String.class) {
            result = Objects.toString(value, null);
        }
        else if (fieldClass == Pattern.class) {
            result = getPatternPropertyValue(value);
        }
        else if (fieldClass == Pattern[].class) {
            result = getPatternArrayPropertyValue(value);
        }
        else if (fieldClass.isEnum()) {
            result = getEnumPropertyValue(value);
        }
        else if (fieldClass == AccessModifierOption[].class) {
            result = Arrays.toString((Object[]) value).replace("[", "").replace("]", "");
        }
        else {
            assertWithMessage("Unknown property type: %s", fieldClass.getSimpleName()).fail();
        }

        return result;
    }

    /**
     * Gets the name of the bean property's default value for the double array class.
     *
     * @param value The bean property's value
     * @return String form of property's default value
     */
    private static String getDoubleArrayPropertyValue(Object value) {
        String result = Arrays.toString((double[]) value).replace("[", "").replace("]", "")
                .replace(".0", "");

        if (result.isEmpty()) {
            result = "{}";
        }

        return result;
    }

    /**
     * Gets the name of the bean property's default value for the Pattern class.
     *
     * @param value The bean property's value
     * @return String form of property's default value, or {@code null} if there is no value
     */
    private static String getPatternPropertyValue(Object value) {
        String result = null;

        if (value != null) {
            result = value.toString().replace("\n", "\\n").replace("\t", "\\t")
                    .replace("\r", "\\r").replace("\f", "\\f");
        }

        return result;
    }

    /**
     * Gets the name of the bean property's default value for an enum class.
     *
     * @param value The bean property's value
     * @return String form of property's default value, or {@code null} if there is no value
     */
    private static String getEnumPropertyValue(Object value) {
        String result = null;

        if (value != null) {
            result = value.toString().toLowerCase(Locale.ENGLISH);
        }

        return result;
    }

    private static boolean hasPreserveOrderAnnotation(Field field) {
        return field != null && field.isAnnotationPresent(PreserveOrder.class);
    }

    /**
     * Gets the name of the bean property's default value for the Pattern array class.
     *
     * @param fieldValue The bean property's value
     * @return String form of property's default value
     */
    private static String getPatternArrayPropertyValue(Object fieldValue) {
        Object value = fieldValue;
        String result;
        if (value instanceof final Collection<?> collection) {
            final Pattern[] newArray = new Pattern[collection.size()];
            final Iterator<?> iterator = collection.iterator();
            int index = 0;

            while (iterator.hasNext()) {
                final Object next = iterator.next();
                newArray[index] = (Pattern) next;
                index++;
            }

            value = newArray;
        }

        if (value != null && Array.getLength(value) > 0) {
            final String[] newArray = new String[Array.getLength(value)];

            for (int index = 0; index < newArray.length; index++) {
                newArray[index] = ((Pattern) Array.get(value, index)).pattern();
            }

            result = Arrays.toString(newArray).replace("[", "").replace("]", "");
        }
        else {
            result = "";
        }

        if (result.isEmpty()) {
            result = "{}";
        }
        return result;
    }

    /**
     * Gets the name of the bean property's default value for the string array class.
     *
     * @param propertyName The bean property's name
     * @param value The bean property's value
     * @param preserveOrder whether to preserve the original order
     * @return String form of property's default value
     */
    private static String getStringArrayPropertyValue(String propertyName, Object value,
            boolean preserveOrder) {
        String result;
        if (value == null) {
            result = "";
        }
        else {
            final Stream<?> valuesStream;
            if (value instanceof final Collection<?> collection) {
                valuesStream = collection.stream();
            }
            else {
                final Object[] array = (Object[]) value;
                valuesStream = Arrays.stream(array);
            }

            Stream<String> stringStream = valuesStream.map(String.class::cast);

            if (!preserveOrder) {
                stringStream = stringStream.sorted();
            }

            result = stringStream.collect(Collectors.joining(", "));

        }

        if (result.isEmpty()) {
            if ("fileExtensions".equals(propertyName)) {
                result = "all files";
            }
            else {
                result = "{}";
            }
        }
        return result;
    }

    /**
     * Returns the name of the bean property's default value for the int array class.
     *
     * @param value The bean property's value.
     * @return String form of property's default value.
     */
    private static String getIntArrayPropertyValue(Object value) {
        final IntStream stream = switch (value) {
            case null -> throw new IllegalArgumentException("value is null");
            case Collection<?> collection -> collection.stream()
                    .mapToInt(number -> (int) number);
            case BitSet set -> set.stream();
            default -> Arrays.stream((int[]) value);
        };
        String result = stream
                .mapToObj(TokenUtil::getTokenName)
                .sorted()
                .collect(Collectors.joining(", "));
        if (result.isEmpty()) {
            result = "{}";
        }
        return result;
    }

    /**
     * Returns the bean property's field.
     *
     * @param fieldClass The bean property's type
     * @param propertyName The bean property's name
     * @return the bean property's field
     */
    private static Field getField(Class<?> fieldClass, String propertyName) {
        Field result = null;
        Class<?> currentClass = fieldClass;

        while (!Object.class.equals(currentClass)) {
            try {
                result = currentClass.getDeclaredField(propertyName);
                result.trySetAccessible();
                break;
            }
            catch (NoSuchFieldException ignored) {
                currentClass = currentClass.getSuperclass();
            }
        }

        return result;
    }

    private static Class<?> getFieldClass(String fileName, String sectionName, Object instance,
            Field field, String propertyName)
                    throws Exception {
        Class<?> result = null;

        if (PROPERTIES_ALLOWED_GET_TYPES_FROM_METHOD.contains(sectionName + "." + propertyName)) {
            final PropertyDescriptor descriptor = PropertyUtils.getPropertyDescriptor(instance,
                    propertyName);
            result = descriptor.getPropertyType();
        }
        if (field != null && result == null) {
            result = field.getType();
        }
        if (result == null) {
            assertWithMessage(
                    "%s section '%s' could not find field %s", fileName, sectionName, propertyName)
                    .fail();
        }
        if (field != null && (result == List.class || result == Set.class)) {
            final ParameterizedType type = (ParameterizedType) field.getGenericType();
            final Class<?> parameterClass = (Class<?>) type.getActualTypeArguments()[0];

            if (parameterClass == Integer.class) {
                result = int[].class;
            }
            else if (parameterClass == String.class) {
                result = String[].class;
            }
            else if (parameterClass == Pattern.class) {
                result = Pattern[].class;
            }
            else {
                assertWithMessage("Unknown parameterized type: %s", parameterClass.getSimpleName())
                        .fail();
            }
        }
        else if (result == BitSet.class) {
            result = int[].class;
        }

        return result;
    }

    private static Set<String> getListById(Node subSection, String id) {
        final Set<String> result;
        final Node node = XmlUtil.findChildElementById(subSection, id);
        if (node != null) {
            result = XmlUtil.getChildrenElements(node)
                    .stream()
                    .map(Node::getTextContent)
                    .collect(Collectors.toUnmodifiableSet());
        }
        else {
            result = Set.of();
        }
        return result;
    }

    private static void validateViolationSection(String fileName, String sectionName,
                                                 Node subSection,
                                                 Object instance)
            throws Exception {
        final Class<?> clss = instance.getClass();
        final Set<Field> fields = CheckUtil.getCheckMessagesWithDeepScan(clss);
        final Set<String> list = new TreeSet<>();

        for (Field field : fields) {
            // below is required for package/private classes
            field.trySetAccessible();

            list.add(field.get(null).toString());
        }

        final StringBuilder expectedText = new StringBuilder(120);

        for (String message : list) {
            expectedText.append(message)
                    .append('\n');
        }

        if (!expectedText.isEmpty()) {
            expectedText.append(
                """
                All messages can be customized if the default message doesn't suit you.
                Please see the documentation to learn how to.
                """);
        }

        if (subSection == null) {
            assertWithMessage("%s section '%s' should have the expected error keys", fileName,
                sectionName)
                .that(expectedText.toString())
                .isEqualTo("");
        }
        else {
            final String subsectionTextContent = subSection.getTextContent()
                    .replaceAll("\n\\s+", "\n")
                    .replaceAll("\\s+", " ")
                    .trim();
            assertWithMessage("%s section '%s' should have the expected error keys", fileName,
                sectionName)
                .that(subsectionTextContent)
                .isEqualTo(expectedText.toString().replace("\n", " ").trim());

            for (Node node : XmlUtil.findChildElementsByTag(subSection, "a")) {
                final String url = node.getAttributes().getNamedItem("href").getTextContent();
                final String linkText = node.getTextContent().trim();
                final String expectedUrl;

                if ("see the documentation".equals(linkText)) {
                    expectedUrl = "../../config.html#Custom_messages";
                }
                else {
                    final String query = "path:src/main/resources/"
                            + clss.getPackage().getName().replace('.', '/')
                            + " path:**/messages*.properties repo:checkstyle/checkstyle \""
                            + linkText + "\"";
                    expectedUrl = "https://github.com/search?q="
                            + URLEncoder.encode(query, StandardCharsets.UTF_8);
                }

                assertWithMessage("%s section '%s' should have matching url for '%s'", fileName,
                    sectionName, linkText)
                    .that(url)
                    .isEqualTo(expectedUrl);
            }
        }
    }

    private static void validateUsageExample(String fileName, String sectionName, Node subSection) {
        final String text = subSection.getTextContent()
            .replace("Checkstyle Style", "")
            .replace("Google Style", "")
            .replace("Sun Style", "")
            .replace("OpenJDK Style", "")
            .replace("Documentation Comments Style", "")
            .replace("Checkstyle's Import Control Config", "")
            .trim();

        assertWithMessage("%s section '%s' has unknown text in 'Example of Usage': %s", fileName,
            sectionName, text)
            .that(text)
            .isEmpty();

        boolean hasCheckstyle = false;
        boolean hasGoogle = false;
        boolean hasSun = false;
        boolean hasOpenjdk = false;
        boolean hasDocComments = false;

        for (Node node : XmlUtil.findChildElementsByTag(subSection, "a")) {
            final String url = node.getAttributes().getNamedItem("href").getTextContent();
            final String linkText = node.getTextContent().trim();
            String expectedUrl = null;

            if ("Checkstyle Style".equals(linkText)) {
                hasCheckstyle = true;
                expectedUrl = "https://github.com/search?q="
                        + "path%3Aconfig%20path%3A**%2Fcheckstyle-checks.xml+"
                        + "repo%3Acheckstyle%2Fcheckstyle+" + sectionName;
            }
            else if ("Google Style".equals(linkText)) {
                hasGoogle = true;
                expectedUrl = getExpectedStyleGuideUrl("google_checks.xml")
                        + sectionName;

                assertWithMessage(
                    "%s section '%s' should be in google_checks.xml"
                        + " or not reference 'Google Style'",
                    fileName, sectionName)
                        .that(GOOGLE_MODULES)
                        .contains(sectionName);
            }
            else if ("Sun Style".equals(linkText)) {
                hasSun = true;
                expectedUrl = getExpectedStyleGuideUrl("sun_checks.xml")
                        + sectionName;

                assertWithMessage(
                    "%s section '%s' should be in sun_checks.xml or not reference 'Sun Style'",
                    fileName, sectionName)
                    .that(SUN_MODULES)
                    .contains(sectionName);
            }
            else if ("OpenJDK Style".equals(linkText)) {
                hasOpenjdk = true;
                expectedUrl = getExpectedStyleGuideUrl("openjdk_checks.xml")
                        + sectionName;
                assertWithMessage(
                    "%s section '%s' should be in openjdk_checks.xml "
                           + "or not reference 'OpenJDK Style'",
                    fileName, sectionName)
                    .that(OPENJDK_MODULES)
                    .contains(sectionName);
            }
            else if ("Documentation Comments Style".equals(linkText)) {
                hasDocComments = true;
                expectedUrl = getExpectedStyleGuideUrl("doc_comments_checks.xml")
                        + sectionName;
                assertWithMessage(
                    "%s section '%s' should be in doc_comments_checks.xml "
                           + "or not reference 'Documentation Comments Style'",
                    fileName, sectionName)
                    .that(DOC_COMMENTS_MODULES)
                    .contains(sectionName);
            }
            else if ("Checkstyle's Import Control Config".equals(linkText)) {
                expectedUrl = "https://github.com/checkstyle/checkstyle/blob/master/config/"
                    + "import-control.xml";
            }

            assertWithMessage("%s section '%s' should have matching url", fileName, sectionName)
                .that(url)
                .isEqualTo(expectedUrl);
        }

        assertWithMessage("%s section '%s' should have a checkstyle section", fileName, sectionName)
                .that(hasCheckstyle)
                .isTrue();
        assertWithMessage("%s section '%s' should have a google section since it is in it's config",
            fileName, sectionName)
                .that(hasGoogle
                    || !GOOGLE_MODULES.contains(sectionName)
                    || IGNORED_GOOGLE_MODULES.contains(sectionName))
                .isTrue();
        assertWithMessage("%s section '%s' should have a sun section since it is in it's config",
            fileName, sectionName)
                .that(hasSun || !SUN_MODULES.contains(sectionName))
                .isTrue();
        assertWithMessage("%s section '%s' should have an openjdk section since "
                        + "it is in its config",
            fileName, sectionName)
                .that(hasOpenjdk || !OPENJDK_MODULES.contains(sectionName))
                .isTrue();
        assertWithMessage("%s section '%s' should have a documentation comments section since "
                        + "it is in its config",
            fileName, sectionName)
                .that(hasDocComments || !DOC_COMMENTS_MODULES.contains(sectionName))
                .isTrue();
    }

    private static void validateFullyQualifiedNameSection(String fileName, String sectionName,
                                                          Node subSection, Object instance) {
        final String fullyQualifiedName = subSection.getTextContent()
                .replaceAll("\\s+", "");

        assertWithMessage("%s section '%s' should have matching fully qualified name",
                fileName, sectionName)
                .that(fullyQualifiedName)
                .contains(instance.getClass().getName());
    }

    private static void validateParentSection(String fileName, String sectionName,
            Node subSection) {
        final String expected;

        if (!"TreeWalker".equals(sectionName) && hasParentModule(sectionName)) {
            expected = "TreeWalker";
        }
        else {
            expected = "Checker";
        }

        assertWithMessage("%s section '%s' should have matching parent", fileName, sectionName)
            .that(subSection.getTextContent().trim())
            .isEqualTo(expected);
    }

    private static boolean hasParentModule(String sectionName) {
        final String search = "\"" + sectionName + "\"";
        boolean result = true;

        for (String find : XML_FILESET_LIST) {
            if (find.contains(search)) {
                result = false;
                break;
            }
        }

        return result;
    }

    private static Set<String> getProperties(Class<?> clss) {
        final Set<String> result = new TreeSet<>();
        final PropertyDescriptor[] map = PropertyUtils.getPropertyDescriptors(clss);

        for (PropertyDescriptor descriptor : map) {
            if (descriptor.getWriteMethod() != null) {
                result.add(descriptor.getName());
            }
        }

        return result;
    }

    private static boolean shouldSkipStyleFile(String fileName, String styleName) {
        return "doc_comments".equals(styleName) || "openjdk".equals(styleName)
                || "google_style.xml".equals(fileName) || "openjdk_style.xml".equals(fileName)
                || "sun_style.xml".equals(fileName) || "doc_comments_style.xml".equals(fileName);
    }

    /**
     * Verifies the rule tables of the style pages. A verify method is not used, as this validates
     * project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllStyleRules() throws Exception {
        for (Path path : XdocUtil.getXdocsStyleFilePaths(XdocUtil.getXdocsFilePaths())) {
            final String fileName = path.getFileName().toString();
            final String styleName = fileName.substring(0, fileName.lastIndexOf('_'));
            if (shouldSkipStyleFile(fileName, styleName)) {
                continue;
            }
            final NodeList sources = getTagSourcesNode(path, "tr");

            final Set<String> styleChecks = switch (styleName) {
                case "google" -> {
                    final Set<String> checks = new HashSet<>(GOOGLE_MODULES);
                    checks.removeAll(IGNORED_GOOGLE_MODULES);
                    yield checks;
                }
                case "sun" -> {
                    final Set<String> checks = new HashSet<>(SUN_MODULES);
                    checks.removeAll(IGNORED_SUN_MODULES);
                    yield checks;
                }
                case null -> {
                    assertWithMessage("Style name is unexpectedly null")
                            .fail();
                    yield null;
                }
                default -> {
                    assertWithMessage("Missing modules list for style file '%s'", fileName)
                            .fail();
                    yield null;
                }
            };

            String lastRuleName = null;
            String[] lastRuleNumberParts = null;

            for (int position = 0; position < sources.getLength(); position++) {
                final Node row = sources.item(position);
                final List<Node> columns = new ArrayList<>(
                        XmlUtil.findChildElementsByTag(row, "td"));

                if (columns.isEmpty()) {
                    continue;
                }

                final String ruleName = columns.get(1).getTextContent().trim();
                lastRuleNumberParts = validateRuleNameOrder(
                        fileName, lastRuleName, lastRuleNumberParts, ruleName);

                if (!"--".equals(ruleName)) {
                    validateStyleAnchors(XmlUtil.findChildElementsByTag(columns.getFirst(), "a"),
                            fileName, ruleName);
                }

                validateStyleModules(XmlUtil.findChildElementsByTag(columns.get(2), "a"),
                        XmlUtil.findChildElementsByTag(columns.get(3), "a"), styleChecks, styleName,
                        ruleName);

                lastRuleName = ruleName;
            }

            removeCommonUndocumentedModules(styleChecks);
            assertWithMessage(
                    "%s requires the following check(s) to appear: %s", fileName, styleChecks)
                .that(styleChecks)
                .isEmpty();
        }
    }

    private static String[] validateRuleNameOrder(String fileName, String lastRuleName,
                                                  String[] lastRuleNumberParts, String ruleName) {
        final String[] ruleNumberParts = ruleName.split(" ", 2)[0].split("\\.");

        if (lastRuleName != null) {
            final int ruleNumberPartsAmount = ruleNumberParts.length;
            final int lastRuleNumberPartsAmount = lastRuleNumberParts.length;
            final String outOfOrderReason = fileName + " rule '" + ruleName
                    + "' is out of order compared to '" + lastRuleName + "'";
            boolean lastRuleNumberPartWasEqual = false;
            int partIndex;
            for (partIndex = 0; partIndex < ruleNumberPartsAmount; partIndex++) {
                if (lastRuleNumberPartsAmount <= partIndex) {
                    // equal up to here and last rule has fewer parts,
                    // thus order is correct, stop comparing
                    break;
                }

                final String ruleNumberPart = ruleNumberParts[partIndex];
                final String lastRuleNumberPart = lastRuleNumberParts[partIndex];
                final boolean ruleNumberPartsAreNumeric = IntStream.concat(
                        ruleNumberPart.chars(),
                        lastRuleNumberPart.chars()
                ).allMatch(Character::isDigit);

                if (ruleNumberPartsAreNumeric) {
                    final int numericRuleNumberPart = parseInt(ruleNumberPart);
                    final int numericLastRuleNumberPart = parseInt(lastRuleNumberPart);
                    assertWithMessage(outOfOrderReason)
                        .that(numericRuleNumberPart)
                        .isAtLeast(numericLastRuleNumberPart);
                }
                else {
                    assertWithMessage(outOfOrderReason)
                        .that(ruleNumberPart.compareToIgnoreCase(lastRuleNumberPart))
                        .isAtLeast(0);
                }
                lastRuleNumberPartWasEqual = ruleNumberPart.equalsIgnoreCase(lastRuleNumberPart);
                if (!lastRuleNumberPartWasEqual) {
                    // number part is not equal but properly ordered,
                    // thus order is correct, stop comparing
                    break;
                }
            }
            if (ruleNumberPartsAmount == partIndex && lastRuleNumberPartWasEqual) {
                if (lastRuleNumberPartsAmount == partIndex) {
                    assertWithMessage("%s rule '%s' and rule '%s' have the same rule number",
                        fileName, ruleName, lastRuleName).fail();
                }
                else {
                    assertWithMessage(outOfOrderReason).fail();
                }
            }
        }

        return ruleNumberParts;
    }

    private static void validateStyleAnchors(Set<Node> anchors, String fileName, String ruleName) {
        assertWithMessage("%s rule '%s' must have two row anchors", fileName, ruleName)
            .that(anchors)
            .hasSize(2);

        final int space = ruleName.indexOf(' ');
        assertWithMessage(
            "%s rule '%s' must have have a space between the rule's number and the rule's name",
            fileName, ruleName)
            .that(space)
            .isNotEqualTo(-1);

        final String ruleNumber = ruleName.substring(0, space);

        int position = 1;

        for (Node anchor : anchors) {
            final String actualUrl;
            final String expectedUrl;

            if (position == 1) {
                actualUrl = XmlUtil.getNameAttributeOfNode(anchor);
                expectedUrl = "a" + ruleNumber;
            }
            else {
                actualUrl = anchor.getAttributes().getNamedItem("href").getTextContent();
                expectedUrl = "#" + ruleNumber;
            }

            assertWithMessage("%s rule '%s' anchor %s should have matching name/url", fileName,
                ruleName, position)
                .that(actualUrl)
                .isEqualTo(expectedUrl);

            position++;
        }
    }

    private static void validateStyleModules(Set<Node> checks, Set<Node> configs,
            Set<String> styleChecks, String styleName, String ruleName) {
        final Iterator<Node> itrChecks = checks.iterator();
        final Iterator<Node> itrConfigs = configs.iterator();
        final boolean isGoogleDocumentation = "google".equals(styleName);
        final boolean isSunDocumentation = "sun".equals(styleName);

        if (isGoogleDocumentation || isSunDocumentation) {
            validateChapterWiseTesting(itrChecks, itrConfigs, styleChecks, styleName, ruleName);
        }
        else {
            validateModuleWiseTesting(itrChecks, itrConfigs, styleChecks, styleName, ruleName);
        }

        assertWithMessage("%s_style.xml rule '%s' has too many configs", styleName, ruleName)
                .that(itrConfigs.hasNext())
                .isFalse();
    }

    private static void validateModuleWiseTesting(Iterator<Node> itrChecks,
          Iterator<Node> itrConfigs, Set<String> styleChecks, String styleName, String ruleName) {
        while (itrChecks.hasNext()) {
            final Node module = itrChecks.next();
            final String moduleName = module.getTextContent().trim();
            final String href = module.getAttributes().getNamedItem("href").getTextContent();
            final boolean moduleIsCheck = href.startsWith("checks/");

            if (!moduleIsCheck) {
                continue;
            }

            assertWithMessage("%s_style.xml rule '%s' module '%s' shouldn't end with 'Check'",
                styleName, ruleName, moduleName)
                    .that(moduleName.endsWith("Check"))
                    .isFalse();

            styleChecks.remove(moduleName);

            for (String configName : new String[] {"config", "test"}) {
                Node config = null;

                try {
                    config = itrConfigs.next();
                }
                catch (NoSuchElementException ignore) {
                    assertWithMessage(
                        "%s_style.xml rule '%s' module '%s' is missing the config link: %s",
                        styleName, ruleName, moduleName, configName).fail();
                }

                assertWithMessage(
                    "%s_style.xml rule '%s' module '%s' has mismatched config/test links",
                    styleName, ruleName, moduleName)
                    .that(config.getTextContent().trim())
                    .isEqualTo(configName);

                final String configUrl = config.getAttributes().getNamedItem("href")
                        .getTextContent();

                if ("config".equals(configName)) {
                    final String expectedUrl = getExpectedStyleGuideUrl(styleName + "_checks.xml")
                            + moduleName;

                    assertWithMessage(
                        "%s_style.xml rule '%s' module '%s' should have matching %s url", styleName,
                        ruleName, moduleName, configName)
                        .that(configUrl)
                        .isEqualTo(expectedUrl);
                }
                else if ("test".equals(configName)) {
                    assertWithMessage(
                        "%s_style.xml rule '%s' module '%s' should have matching %s url", styleName,
                        ruleName, moduleName, configName)
                            .that(configUrl)
                            .startsWith("https://github.com/checkstyle/checkstyle/"
                                    + "blob/master/src/it/java/com/" + styleName
                                    + "/checkstyle/test/");
                    assertWithMessage(
                        "%s_style.xml rule '%s' module '%s' should have matching %s url", styleName,
                        ruleName, moduleName, configName)
                            .that(configUrl)
                            .endsWith("/" + moduleName + "Test.java");

                    assertWithMessage(
                        "%s_style.xml rule '%s' module '%s' should have a test that exists",
                        styleName, ruleName, moduleName)
                            .that(new File(configUrl.substring(53).replace('/',
                                            File.separatorChar)).exists())
                            .isTrue();
                }
            }
        }
    }

    private static void validateChapterWiseTesting(Iterator<Node> itrChecks,
          Iterator<Node> itrSample, Set<String> styleChecks, String styleName, String ruleName) {
        boolean hasChecks = false;
        final Set<String> usedModules = new HashSet<>();

        while (itrChecks.hasNext()) {
            final Node module = itrChecks.next();
            final String moduleName = module.getTextContent().trim();
            final String href = module.getAttributes().getNamedItem("href").getTextContent();
            final boolean moduleIsCheck = href.startsWith("checks/");

            final String partialConfigUrl = "https://github.com/search?q="
                    + "path%3Asrc%2Fmain%2Fresources%20path%3A**%2F" + styleName;

            if (!moduleIsCheck) {
                if (href.startsWith(partialConfigUrl)) {
                    assertWithMessage(
                        "%s_style.xml rule '%s' module '%s' has too many config links",
                        styleName, ruleName, moduleName).fail();
                }
                continue;
            }

            hasChecks = true;

            final Node idAttr = module.getAttributes().getNamedItem("id");
            String moduleId = "";
            if (idAttr != null) {
                moduleId = idAttr.getTextContent();
            }
            final String moduleKey;
            if (moduleId.isEmpty()) {
                moduleKey = moduleName;
            }
            else {
                moduleKey = moduleName + "#" + moduleId;
            }

            assertWithMessage(
                "Module ids should be unique. Duplicate id '%s' was found for "
                    + "module '%s' in rule '%s' of style guide '%s_style.xml'",
                moduleId, moduleName, ruleName, styleName)
                .that(usedModules)
                .doesNotContain(moduleKey);

            usedModules.add(moduleKey);

            assertWithMessage("%s_style.xml rule '%s' module '%s' shouldn't end with 'Check'",
                styleName, ruleName, moduleName)
                .that(moduleName.endsWith("Check"))
                .isFalse();

            styleChecks.remove(moduleName);

            if (itrChecks.hasNext()) {
                final Node config = itrChecks.next();

                final String configUrl = config.getAttributes()
                                       .getNamedItem("href").getTextContent();

                final String expectedUrl =
                    partialConfigUrl + "_checks.xml+repo%3Acheckstyle%2Fcheckstyle+" + moduleName;

                if (moduleId.isEmpty()) {
                    assertWithMessage(
                            "%s_style.xml rule '%s' module '%s' should have matching config url",
                            styleName, ruleName, moduleName)
                            .that(configUrl)
                            .isEqualTo(expectedUrl);
                }
                else {
                    final String expectedUrlWithId = expectedUrl + "+" + moduleId;
                    assertWithMessage(
                            "%s_style.xml rule '%s' module '%s' should have matching config url",
                            styleName, ruleName, moduleName)
                            .that(configUrl)
                            .isEqualTo(expectedUrlWithId);
                }
            }
            else {
                assertWithMessage("%s_style.xml rule '%s' module '%s' is missing the config link",
                    styleName, ruleName, moduleName).fail();
            }
        }

        if (itrSample.hasNext()) {
            assertWithMessage("%s_style.xml rule '%s' should have checks if it has sample links",
                styleName, ruleName)
                    .that(hasChecks)
                    .isTrue();

            final Node sample = itrSample.next();
            final String inputFolderUrl = sample.getAttributes().getNamedItem("href")
                    .getTextContent();
            final String extractedChapterNumber = getExtractedChapterNumber(ruleName);
            final String extractedSectionNumber = getExtractedSectionNumber(ruleName);

            assertWithMessage("%s_style.xml rule '%s' rule '' should have matching sample url",
                styleName, ruleName)
                    .that(inputFolderUrl)
                    .startsWith("https://github.com/checkstyle/checkstyle/"
                        + "tree/master/src/it/resources/com/" + styleName
                        + "/checkstyle/test/");

            assertWithMessage("%s_style.xml rule '%s' should have matching sample url",
                styleName, ruleName)
                .that(inputFolderUrl)
                .containsMatch(
                    "/chapter" + extractedChapterNumber
                          + "\\D[^/]+/rule" + extractedSectionNumber + "\\D");

            assertWithMessage(
                "%s_style.xml rule '%s' should have a inputs test folder that exists", styleName,
                ruleName)
                    .that(new File(inputFolderUrl.substring(53).replace('/',
                            File.separatorChar)).exists())
                    .isTrue();

            assertWithMessage("%s_style.xml rule '%s' has too many samples link", styleName,
                ruleName)
                    .that(itrSample.hasNext())
                    .isFalse();
        }
        else {
            assertWithMessage("%s_style.xml rule '%s' is missing sample link", styleName, ruleName)
                .that(hasChecks)
                .isFalse();
        }
    }

    private static String getExpectedStyleGuideUrl(String styleGuideName) {
        return "https://github.com/search?q=path%3Asrc%2Fmain%2Fresources%20path%3A**%2F"
            + styleGuideName
            + "+repo%3Acheckstyle%2Fcheckstyle+";
    }

    private static String getExtractedChapterNumber(String ruleName) {
        final Pattern pattern = Pattern.compile("^\\d+");
        final Matcher matcher = pattern.matcher(ruleName);
        matcher.find();
        return matcher.group();
    }

    private static String getExtractedSectionNumber(String ruleName) {
        final Pattern pattern = Pattern.compile("^\\d+(\\.\\d+)*");
        final Matcher matcher = pattern.matcher(ruleName);
        matcher.find();
        return matcher.group().replaceAll("\\.", "");
    }

    /**
     * Verifies the rule table of the doc comments style page. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testDocCommentsStyleRules() throws Exception {
        final Path path = Path.of("src/site/xdoc/doc-comments-style.xml");
        final NodeList sources = getTagSourcesNode(path, "tr");
        final Set<String> styleChecks = new HashSet<>(DOC_COMMENTS_MODULES);

        for (int position = 0; position < sources.getLength(); position++) {
            final Node row = sources.item(position);
            final List<Node> columns = new ArrayList<>(
                    XmlUtil.findChildElementsByTag(row, "td"));

            if (columns.isEmpty()) {
                continue;
            }

            final String ruleName = columns.get(1).getTextContent().trim();

            validateDocCommentsStyleModules(XmlUtil.findChildElementsByTag(columns.get(2), "a"),
                    XmlUtil.findChildElementsByTag(columns.get(3), "a"), styleChecks, ruleName);
        }

        removeCommonUndocumentedModules(styleChecks);
        assertWithMessage(
                "doc-comments-style.xml requires the following check(s) to appear: %s",
                styleChecks)
            .that(styleChecks)
            .isEmpty();
    }

    private static void validateDocCommentsStyleModules(Set<Node> checks, Set<Node> samples,
            Set<String> styleChecks, String ruleName) {
        final Iterator<Node> itrChecks = checks.iterator();
        boolean hasChecks = false;
        final Set<String> usedModules = new HashSet<>();

        while (itrChecks.hasNext()) {
            final Node module = itrChecks.next();
            final String moduleName = module.getTextContent().trim();
            final String href = module.getAttributes().getNamedItem("href").getTextContent();
            final boolean moduleIsCheck = href.startsWith("checks/");

            final String partialConfigUrl = getExpectedStyleGuideUrl("doc_comments_checks.xml");

            if (!moduleIsCheck) {
                if (href.startsWith(partialConfigUrl)) {
                    assertWithMessage(
                        "doc-comments-style.xml rule '%s' module '%s' has too many config links",
                        ruleName, moduleName).fail();
                }
                continue;
            }

            hasChecks = true;

            assertWithMessage(
                "The module '%s' in the rule '%s' of the style guide 'doc-comments-style.xml'"
                    + " should not appear more than once in the section.",
                moduleName, ruleName)
                .that(usedModules)
                .doesNotContain(moduleName);

            usedModules.add(moduleName);

            assertWithMessage("doc-comments-style.xml rule '%s' module '%s' shouldn't end"
                    + " with 'Check'", ruleName, moduleName)
                .that(moduleName.endsWith("Check"))
                .isFalse();

            styleChecks.remove(moduleName);

            if (itrChecks.hasNext()) {
                final Node config = itrChecks.next();

                final String configUrl = config.getAttributes()
                                       .getNamedItem("href").getTextContent();

                final String expectedUrl = partialConfigUrl + moduleName;

                assertWithMessage(
                    "doc-comments-style.xml rule '%s' module '%s' should have matching config url",
                    ruleName, moduleName)
                    .that(configUrl)
                    .isEqualTo(expectedUrl);
            }
            else {
                assertWithMessage("doc-comments-style.xml rule '%s' module '%s' is missing the"
                        + " config link", ruleName, moduleName).fail();
            }
        }

        validateDocCommentsStyleSamples(samples.iterator(), hasChecks, ruleName);
    }

    private static void validateDocCommentsStyleSamples(Iterator<Node> itrSample,
            boolean hasChecks, String ruleName) {
        if (itrSample.hasNext()) {
            assertWithMessage("doc-comments-style.xml rule '%s' should have checks if it has"
                    + " sample links", ruleName)
                    .that(hasChecks)
                    .isTrue();

            final Node sample = itrSample.next();
            final String inputFolderUrl = sample.getAttributes().getNamedItem("href")
                    .getTextContent();

            assertWithMessage("doc-comments-style.xml rule '%s' should have matching sample url",
                ruleName)
                    .that(inputFolderUrl)
                    .startsWith("https://github.com/checkstyle/checkstyle/"
                        + "tree/master/src/it/resources/com/doccomments/checkstyle/test/");

            assertWithMessage(
                "doc-comments-style.xml rule '%s' should have a inputs test folder that exists",
                ruleName)
                    .that(new File(inputFolderUrl.substring(53).replace('/',
                            File.separatorChar)).exists())
                    .isTrue();

            assertWithMessage("doc-comments-style.xml rule '%s' has too many samples link",
                ruleName)
                    .that(itrSample.hasNext())
                    .isFalse();
        }
        else {
            assertWithMessage("doc-comments-style.xml rule '%s' is missing sample link", ruleName)
                .that(hasChecks)
                .isFalse();
        }
    }

    /**
     * Verifies the rule table of the OpenJDK style page. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testOpenJdkStyleRules() throws Exception {
        final Path path = Path.of("src/site/xdoc/openjdk-style.xml");
        final NodeList source = getTagSourcesNode(path, "tr");
        final Set<String> styleChecks = new HashSet<>(OPENJDK_MODULES);

        for (int position = 0; position < source.getLength(); position++) {
            final Node row = source.item(position);
            final List<Node> columns = new ArrayList<>(
                    XmlUtil.findChildElementsByTag(row, "td"));

            if (columns.isEmpty()) {
                continue;
            }
            final String ruleName = columns.get(1).getTextContent().trim();

            if (!"--".equals(ruleName)) {
                validateStyleAnchorsForOpenjdk(
                    XmlUtil.findChildElementsByTag(columns.getFirst(), "a"),
                    "openjdk_checks.xml", columns.get(1));
            }

            validateOpenJdkStyleModules(XmlUtil.findChildElementsByTag(columns.get(2), "a"),
                    XmlUtil.findChildElementsByTag(columns.get(3), "a"), styleChecks, ruleName);
        }

        removeCommonUndocumentedModules(styleChecks);
        assertWithMessage(
            "openjdk-style.xml requires the following check(s) to appear: %s", styleChecks)
            .that(styleChecks)
            .isEmpty();
    }

    private static void validateOpenJdkStyleModules(Set<Node> checks, Set<Node> samples,
            Set<String> styleChecks, String ruleName) {
        final Iterator<Node> itrChecks = checks.iterator();
        boolean hasChecks = false;
        final Set<String> usedModules = new HashSet<>();

        while (itrChecks.hasNext()) {
            final Node module = itrChecks.next();
            final String moduleName = module.getTextContent().trim();
            final String href = module.getAttributes().getNamedItem("href").getTextContent();
            final boolean moduleIsCheck = href.startsWith("checks/");

            final String partialConfigUrl = getExpectedStyleGuideUrl("openjdk_checks.xml");

            if (!moduleIsCheck) {
                if (href.startsWith(partialConfigUrl)) {
                    assertWithMessage(
                        "openjdk-style.xml rule '%s' module '%s' has too many config links",
                        ruleName, moduleName).fail();
                }
                continue;
            }

            hasChecks = true;

            assertWithMessage(
                "The module '%s' in the rule '%s' of the style guide 'openjdk-style.xml'"
                    + " should not appear more than once in the section.",
                moduleName, ruleName)
                .that(usedModules)
                .doesNotContain(moduleName);

            usedModules.add(moduleName);

            assertWithMessage("openjdk-style.xml rule '%s' module '%s' shouldn't end"
                    + " with 'Check'", ruleName, moduleName)
                .that(moduleName.endsWith("Check"))
                .isFalse();

            styleChecks.remove(moduleName);

            if (itrChecks.hasNext()) {
                final Node config = itrChecks.next();

                final String configUrl = config.getAttributes()
                                       .getNamedItem("href").getTextContent();

                final String expectedUrl = partialConfigUrl + moduleName;

                assertWithMessage(
                    "openjdk-style.xml rule '%s' module '%s' should have matching config url",
                    ruleName, moduleName)
                    .that(configUrl)
                    .isEqualTo(expectedUrl);
            }
            else {
                assertWithMessage("openjdk-style.xml rule '%s' module '%s' is missing the"
                        + " config link", ruleName, moduleName).fail();
            }
        }

        validateOpenJdkStyleSamples(samples.iterator(), hasChecks, ruleName);
    }

    private static void validateOpenJdkStyleSamples(Iterator<Node> itrSample,
            boolean hasChecks, String ruleName) {
        if (itrSample.hasNext()) {
            assertWithMessage("openjdk-style.xml rule '%s' should have checks if it has"
                    + " sample links", ruleName)
                    .that(hasChecks)
                    .isTrue();

            final Node sample = itrSample.next();
            final String inputFolderUrl = sample.getAttributes().getNamedItem("href")
                    .getTextContent();

            assertWithMessage("openjdk-style.xml rule '%s' should have matching sample url",
                ruleName)
                    .that(inputFolderUrl)
                    .startsWith("https://github.com/checkstyle/checkstyle/"
                        + "tree/master/src/it/resources/com/openjdk/checkstyle/test/");

            assertWithMessage(
                "openjdk-style.xml rule '%s' should have a inputs test folder that exists",
                ruleName)
                    .that(new File(inputFolderUrl.substring(53).replace('/',
                            File.separatorChar)).exists())
                    .isTrue();

            assertWithMessage("openjdk-style.xml rule '%s' has too many samples link",
                ruleName)
                    .that(itrSample.hasNext())
                    .isFalse();
        }
        else {
            assertWithMessage("openjdk-style.xml rule '%s' is missing sample link", ruleName)
                .that(hasChecks)
                .isFalse();
        }
    }

    private static void validateStyleAnchorsForOpenjdk(Set<Node> anchors,
            String fileName, Node ruleColumn) {

        final String ruleName = ruleColumn.getTextContent().trim();
        assertWithMessage("%s rule '%s' must have two row anchors", fileName, ruleName)
            .that(anchors)
            .hasSize(2);

        final Node ruleAnchor = XmlUtil.findChildElementsByTag(ruleColumn, "a")
                                    .iterator().next();
        final String ruleHref = ruleAnchor.getAttributes()
                                    .getNamedItem("href").getTextContent();

        final String anchorUrl = ruleHref.substring(ruleHref.indexOf('#') + 1);

        int position = 1;

        for (Node anchor : anchors) {
            final String actualUrl;
            final String expectedUrl;

            if (position == 1) {
                actualUrl = XmlUtil.getNameAttributeOfNode(anchor);
                expectedUrl = anchorUrl;
            }
            else {
                actualUrl = anchor.getAttributes().getNamedItem("href").getTextContent();
                expectedUrl = "#" + anchorUrl;
            }

            assertWithMessage("%s rule '%s' anchor %s should have matching name/url", fileName,
                ruleName, position)
                .that(actualUrl)
                .isEqualTo(expectedUrl);

            position++;
        }
    }

    /**
     * Removes modules that are present in style configs but are not documented
     * in the style guide tables.
     *
     * @param styleChecks modules still expected to be documented.
     */
    private static void removeCommonUndocumentedModules(Set<String> styleChecks) {
        styleChecks.remove("BeforeExecutionExclusionFileFilter");
        styleChecks.remove("SuppressionFilter");
        styleChecks.remove("SuppressionXpathFilter");
        styleChecks.remove("SuppressionXpathSingleFilter");
        styleChecks.remove("TreeWalker");
        styleChecks.remove("Checker");
        styleChecks.remove("SuppressWithNearbyCommentFilter");
        styleChecks.remove("SuppressionCommentFilter");
        styleChecks.remove("SuppressWarningsFilter");
        styleChecks.remove("SuppressWarningsHolder");
        styleChecks.remove("SuppressWithNearbyTextFilter");
        styleChecks.remove("SuppressWithPlainTextCommentFilter");
    }

    /**
     * Verifies that every example macro follows a paragraph with an id. A verify method is not
     * used, as this validates project files or modules rather than the violations of one input
     * file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllExampleMacrosHaveParagraphWithIdBeforeThem() throws Exception {
        for (Path path : XdocUtil.getXdocsTemplatesFilePaths()) {
            final String fileName = path.getFileName().toString();
            final NodeList sources = getTagSourcesNode(path, "macro");

            for (int position = 0; position < sources.getLength(); position++) {
                final Node macro = sources.item(position);
                final String macroName = macro.getAttributes()
                        .getNamedItem("name").getTextContent();

                if (!"example".equals(macroName)) {
                    continue;
                }

                final Node precedingParagraph = getPrecedingParagraph(macro);
                assertWithMessage("%s: paragraph before example macro should have an id attribute",
                    fileName)
                        .that(precedingParagraph.hasAttributes())
                        .isTrue();

                final Node idAttribute = precedingParagraph.getAttributes().getNamedItem("id");
                assertWithMessage("%s: paragraph before example macro should have an id attribute",
                    fileName)
                        .that(idAttribute)
                        .isNotNull();

                validatePrecedingParagraphId(macro, fileName, idAttribute);
            }
        }
    }

    private static void validatePrecedingParagraphId(
            Node macro, String fileName, Node idAttribute) {
        String exampleName = "";
        String exampleType = "";
        final NodeList params = macro.getChildNodes();
        for (int paramPosition = 0; paramPosition < params.getLength(); paramPosition++) {
            final Node item = params.item(paramPosition);

            if (!"param".equals(item.getNodeName())) {
                continue;
            }

            final String paramName = item.getAttributes()
                    .getNamedItem("name").getTextContent();
            final String paramValue = item.getAttributes()
                    .getNamedItem("value").getTextContent();
            if ("path".equals(paramName)) {
                final int lastSlash = paramValue.lastIndexOf('/');
                final int lastDot = paramValue.lastIndexOf('.');
                exampleName = paramValue.substring(lastSlash + 1, lastDot);
                if ("package-info".equals(exampleName)) {
                    final int prevSlash = paramValue.lastIndexOf('/', lastSlash - 1);
                    final String parentDir = paramValue.substring(prevSlash + 1, lastSlash);
                    if (parentDir.matches("(example|usecase)\\d+")) {
                        exampleName = parentDir
                                .replace("example", "Example")
                                .replace("usecase", "UseCase");
                    }
                }
            }
            else if ("type".equals(paramName)) {
                exampleType = paramValue;
            }
        }

        final String id = idAttribute.getTextContent();
        final String expectedId = String.format(Locale.ROOT, "%s-%s", exampleName,
                exampleType);
        assertWithMessage(
            "%s: paragraph before example macro should have the expected id value", fileName)
            .that(id)
            .isEqualTo(expectedId);
    }

    private static Node getPrecedingParagraph(Node macro) {
        Node precedingNode = macro.getPreviousSibling();
        while (!"p".equals(precedingNode.getNodeName())) {
            precedingNode = precedingNode.getPreviousSibling();
        }
        return precedingNode;
    }

    /**
     * Verifies that examples and use cases are in separate sections. A verify method is not used,
     * as this validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void validateExampleSectionSeparation() throws Exception {
        final List<Path> templates = collectAllXmlTemplatesUnderSrcSite();
        assertWithMessage("Expected to find at least one XML template file")
            .that(templates)
            .isNotEmpty();

        for (final Path template : templates) {
            processTemplateForExampleSeparation(template);
        }
    }

    /**
     * Processes a single template file to validate example section separation.
     *
     * @param template the template file path
     * @throws Exception if parsing or validation fails
     */
    private static void processTemplateForExampleSeparation(Path template) throws Exception {
        final Document doc = parseXmlToDomDocument(template);
        final NodeList subsectionList = doc.getElementsByTagName("subsection");

        for (int index = 0; index < subsectionList.getLength(); index++) {
            final Element subsection = (Element) subsectionList.item(index);
            final String subSectionName = subsection.getAttribute("name");

            if (isExampleOrUseCasesSection(subSectionName)) {
                validateSubSectionExampleSeparation(template, subsection);
            }
        }
    }

    /**
     * Checks if the subsection is an Examples or Use Cases section.
     *
     * @param subSectionName the subsection name
     * @return true if it's an Examples or Use Cases section
     */
    private static boolean isExampleOrUseCasesSection(String subSectionName) {
        return "Examples".equals(subSectionName) || "Use Cases".equals(subSectionName);
    }

    /**
     * Validates example separation within a subsection.
     *
     * @param template the template file path
     * @param subsection the subsection element
     */
    private static void validateSubSectionExampleSeparation(Path template, Element subsection) {
        final NodeList children = subsection.getChildNodes();
        String lastConfigExamplePrefix = null;
        boolean separatorSeen = false;

        for (int childIndex = 0; childIndex < children.getLength(); childIndex++) {
            final Node child = children.item(childIndex);
            if (child.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }

            final Element element = (Element) child;
            if (isExampleSeparator(element)) {
                separatorSeen = true;
            }
            else {
                final String currentId = element.getAttribute("id");
                if (isExampleConfigElement(currentId)) {
                    final String currentExPrefix = getExamplePrefix(currentId);
                    if (lastConfigExamplePrefix != null
                            && !lastConfigExamplePrefix.equals(currentExPrefix)) {
                        assertWithMessage(
                            "Missing <hr class=\"example-separator\"/> "
                                + "between %s and %s in file: %s",
                            lastConfigExamplePrefix, currentExPrefix, template)
                                .that(separatorSeen)
                                .isTrue();
                    }
                    lastConfigExamplePrefix = currentExPrefix;
                    separatorSeen = false;
                }
            }
        }
    }

    /**
     * Checks if an element is an example separator.
     *
     * @param element the element to check
     * @return true if it's an example separator
     */
    private static boolean isExampleSeparator(Element element) {
        return "hr".equals(element.getTagName())
                && "example-separator".equals(element.getAttribute("class"));
    }

    /**
     * Checks if an element ID represents an example's "-config" paragraph.
     *
     * @param currentId the element ID
     * @return true if it's an example "-config" element
     */
    private static boolean isExampleConfigElement(String currentId) {
        return currentId != null && EXAMPLE_ID_PATTERN.matcher(currentId).matches();
    }

    private static List<Path> collectAllXmlTemplatesUnderSrcSite() throws IOException {
        final Path root = Path.of("src/site/xdoc");
        try (Stream<Path> walk = Files.walk(root)) {
            return walk
                    .filter(path -> path.getFileName().toString().endsWith(".xml.template"))
                    .collect(toImmutableList());
        }
    }

    private static Document parseXmlToDomDocument(Path template) throws Exception {
        final DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        dbFactory.setNamespaceAware(true);
        final DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        final Document doc = dBuilder.parse(template.toFile());
        doc.getDocumentElement().normalize();
        return doc;
    }

    private static String getExamplePrefix(String id) {
        final int dash = id.indexOf('-');
        final String result;
        if (dash == -1) {
            result = id;
        }
        else {
            result = id.substring(0, dash);
        }
        return result;
    }

    /**
     * Verifies that every old release notes page has a redirect. A verify method is not used, as
     * this validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllOldReleaseNotesHaveRedirectInCheckstyleJs() throws Exception {
        final String checkstyleJsContent = Files.readString(CHECKSTYLE_JS_PATH);
        for (Path path : XdocUtil.getXdocsFilePaths()) {
            if (!path.toString().contains("release-notes-old-")) {
                continue;
            }
            final String fileNameWithoutExtension =
                    path.getFileName().toString().replace(".xml", "");
            final String expectedRedirect = String.format(Locale.ROOT,
                    "window.location.replace(`./%s.html", fileNameWithoutExtension);
            assertWithMessage(String.format(
                        Locale.ROOT,
                        "Missing redirect for %s: expected '%s...' in %s",
                        fileNameWithoutExtension,
                        expectedRedirect,
                        CHECKSTYLE_JS_PATH))
                    .that(checkstyleJsContent)
                    .contains(expectedRedirect);
        }
    }

    /**
     * Verifies that every module template starts with the since macro. A verify method is not used,
     * as this validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllXdocsModulesTemplatesHaveSinceMacroAtTheBeginning() throws Exception {
        for (Path path : XdocUtil.getXdocsTemplatesFilePaths()) {
            final String fileName = path.getFileName().toString();

            if (isNonModulePage(fileName.replace(".template", ""))) {
                continue;
            }

            final NodeList sources = getTagSourcesNode(path, "section");
            final Node section = sources.item(0);
            final String sectionName = section.getNodeName();
            final Node firstChild = XmlUtil.getFirstChildElement(section);
            assertWithMessage(
                "%s first child of section %s should be a <macro> tag", fileName, sectionName)
                .that(firstChild.getNodeName())
                .isEqualTo("macro");
            assertWithMessage(
                "%s first child of section %s should be a <macro> tag with name 'since'", fileName,
                sectionName)
                .that(firstChild.getAttributes().getNamedItem("name").getTextContent())
                .isEqualTo("since");
        }
    }

    /**
     * Verifies that pages with use case ids have a use cases section. A verify method is not used,
     * as this validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testUseCasesSectionExistsWhenUseCaseIdsPresent() throws Exception {
        final List<Path> templates = collectAllXmlTemplatesUnderSrcSite();
        final List<Path> violations = new ArrayList<>();

        for (final Path template : templates) {
            final Document doc = parseXmlToDomDocument(template);

            if (hasAnyUseCaseId(doc) && !hasUseCasesSubsection(doc)) {
                violations.add(template);
            }
        }

        final String message;
        if (violations.isEmpty()) {
            message = "";
        }
        else {
            final StringBuilder builder = new StringBuilder(256);
            builder.append("Found ")
                .append(violations.size())
                .append(" template(s) with 'UseCase' ids but no "
                    + "<subsection name=\"Use Cases\" .../> to hold them:\n");
            for (Path violation : violations) {
                builder.append("  ").append(violation).append('\n');
            }
            message = builder.toString();
        }

        assertWithMessage(message)
            .that(violations)
            .isEmpty();
    }

    /**
     * Verifies that every example paragraph has a description. A verify method is not used, as this
     * validates project files or modules rather than the violations of one input file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllExampleAndUseCaseParagraphsHaveDescriptiveText() throws Exception {
        final List<Path> templates = collectAllXmlTemplatesUnderSrcSite();

        assertWithMessage("Expected to find at least one xdoc template under src/site")
                .that(templates)
                .isNotEmpty();

        final List<String> failures = new ArrayList<>();

        for (final Path template : templates) {
            final String content = Files.readString(template);
            final String fileName = template.getFileName().toString();

            failures.addAll(validateTocExtractableDescriptions(fileName, content));
        }

        assertWithMessage("TOC-extractable description problems found:\n%s",
                String.join("\n", failures))
                .that(failures)
                .isEmpty();
    }

    /**
     * Verifies that every example appears in the generated table of contents. A verify method is
     * not used, as this validates project files or modules rather than the violations of one input
     * file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testAllExamplesPresentInGeneratedToc() throws Exception {
        final List<Path> templates = collectAllXmlTemplatesUnderSrcSite();

        assertWithMessage("Expected to find at least one xdoc template under src/site")
                .that(templates)
                .isNotEmpty();

        final List<String> failures = new ArrayList<>();

        for (final Path template : templates) {
            final String content = Files.readString(template);
            final String fileName = template.getFileName().toString();

            failures.addAll(validateTocMacroCanExtractAllExamples(fileName, content));
        }

        assertWithMessage("TOC macro failed to extract all examples:\n%s",
                String.join("\n", failures))
                .that(failures)
                .isEmpty();
    }

    /**
     * Validates that the TocMacro can extract all Example/UseCase ids from the
     * template. This uses the same ANCHOR_PATTERN as TocMacro to detect cases
     * where the macro would silently fail to extract some examples.
     *
     * @param fileName the file name, for failure messages.
     * @param content the full template source text.
     * @return the list of failure messages.
     */
    private static List<String> validateTocMacroCanExtractAllExamples(String fileName,
            String content)
                    throws Exception {
        final List<String> failures = new ArrayList<>();

        final Pattern anchorPattern = Pattern.compile(
                "<p\\s+id=\"((?:Example|UseCase)\\d+)-(config|raw)\"[^>]*>\\s*(.*?)\\s*</p>",
                Pattern.DOTALL);

        final Set<String> exampleIdsInContent = findAllExampleAndUseCaseIds(content);
        final Set<String> exampleIdsExtractedByMacro = new TreeSet<>();

        final Matcher matcher = anchorPattern.matcher(content);
        while (matcher.find()) {
            final String anchorId = matcher.group(1);
            exampleIdsExtractedByMacro.add(anchorId);
        }

        final Set<String> missingFromMacro = new TreeSet<>(exampleIdsInContent);
        missingFromMacro.removeAll(exampleIdsExtractedByMacro);

        if (!missingFromMacro.isEmpty()) {
            final String template =
                """
                %s: TOC macro failed to extract the following examples: %s. \
                The ToC macro could not match these example IDs with its ANCHOR_PATTERN. \
                Check that each example has a <p id="ExampleN-config"> or \
                <p id="UseCaseN-config"> paragraph with proper formatting.\
                """;
            failures.add(String.format(Locale.ROOT, template, fileName, missingFromMacro));
        }

        return failures;
    }

    /**
     * Validates that every Example/UseCase id found in the template has a
     * matching descriptive paragraph immediately before its example macro,
     * with non-empty text content once tags are stripped -- the same
     * extraction TocMacro performs to build nested TOC entries.
     *
     * @param fileName the template's file name, for failure messages.
     * @param content the full template source text.
     * @return the list of failure messages.
     * @throws Exception if the content cannot be parsed as XML.
     */
    private static List<String> validateTocExtractableDescriptions(String fileName,
            String content)
                    throws Exception {
        final Document doc = parseXml(content);
        final Set<String> matchedIds = new HashSet<>();
        final List<String> failures = new ArrayList<>();
        final NodeList paragraphs = doc.getElementsByTagName("p");

        for (int index = 0; index < paragraphs.getLength(); index++) {
            final Element paragraph = (Element) paragraphs.item(index);
            final Matcher idMatcher = EXAMPLE_ID_PATTERN.matcher(paragraph.getAttribute("id"));

            if (!idMatcher.matches()) {
                continue;
            }

            final Element nextElement = nextSiblingElement(paragraph);
            if (nextElement == null
                    || !"macro".equals(nextElement.getTagName())
                    || !"example".equals(nextElement.getAttribute("name"))
                    || !hasPathParam(nextElement)) {
                continue;
            }

            final String exampleId = idMatcher.group(1);
            final String strippedText = TAG_PATTERN.matcher(paragraph.getTextContent())
                    .replaceAll("")
                    .replaceAll("\\s+", " ")
                    .trim();

            if ("Notes:".equals(strippedText)) {
                matchedIds.add(exampleId);
                continue;
            }

            if (strippedText.isEmpty()) {
                failures.add(String.format(Locale.ROOT,
                        "%s: description paragraph for '%s-config' must have non-empty text "
                                + "so TocMacro can extract a TOC title from it",
                        fileName, exampleId));
            }

            matchedIds.add(exampleId);
        }

        final Set<String> unmatchedIds = new TreeSet<>(findAllExampleAndUseCaseIds(content));
        unmatchedIds.removeAll(matchedIds);

        if (!unmatchedIds.isEmpty()) {
            failures.add(String.format(Locale.ROOT,
                    "%s: the following Example/UseCase ids have a config paragraph that "
                            + "TocMacro's extraction pattern cannot match (paragraph must "
                            + "immediately precede a <macro name=\"example\"> with a 'path' "
                            + "param): %s",
                    fileName, unmatchedIds));
        }
        return failures;
    }

    /**
     * Finds every {@code ExampleN}/{@code UseCaseN} id declared via a
     * {@code -config} paragraph anywhere in the template,
     * regardless of whether it matches the extraction pattern -- used to detect ids that
     * exist but silently fail extraction.
     *
     * @param content the full template source text.
     * @return the set of "ExampleN"/"UseCaseN" prefixes found.
     * @throws Exception if the content cannot be parsed as XML.
     */
    private static Set<String> findAllExampleAndUseCaseIds(String content) throws Exception {
        final Document doc = parseXml(content);
        final Set<String> result = new TreeSet<>();
        final NodeList paragraphs = doc.getElementsByTagName("p");

        final Pattern idPattern = Pattern.compile(
                "^((?:Example|UseCase)\\d+)-config$");

        for (int index = 0; index < paragraphs.getLength(); index++) {
            final Element paragraph = (Element) paragraphs.item(index);
            final Matcher idMatcher = idPattern.matcher(paragraph.getAttribute("id"));
            if (idMatcher.matches()) {
                result.add(idMatcher.group(1));
            }
        }

        return result;
    }

    /**
     * Parses the given xdoc source text into a DOM {@link Document}.
     *
     * @param content the full template source text.
     * @return the parsed document.
     * @throws Exception if parsing fails.
     */
    private static Document parseXml(String content) throws Exception {
        final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        final DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(content)));
    }

    /**
     * Finds the next sibling that is itself an {@link Element}, skipping over
     * text/whitespace nodes and {@code <ul>} elements (which are allowed between
     * a config paragraph and its example macro).
     *
     * @param node the node to start from.
     * @return the next sibling element, or {@code null} if none exists.
     */
    private static Element nextSiblingElement(Node node) {
        Node sibling = node.getNextSibling();
        Element result = null;
        while (sibling != null) {
            if (sibling.getNodeType() == Node.ELEMENT_NODE) {
                final Element element = (Element) sibling;
                // Skip <ul> elements as they're allowed between paragraph and macro
                if (!"ul".equals(element.getTagName())) {
                    result = element;
                    break;
                }
            }
            sibling = sibling.getNextSibling();
        }
        return result;
    }

    /**
     * Checks whether the given {@code <macro name="example">} element has a
     * child {@code <param name="path">}.
     *
     * @param macroElement the macro element to inspect.
     * @return {@code true} if a path param child is present.
     */
    private static boolean hasPathParam(Element macroElement) {
        final NodeList params = macroElement.getElementsByTagName("param");
        boolean result = false;
        for (int index = 0; index < params.getLength(); index++) {
            final Element param = (Element) params.item(index);
            if ("path".equals(param.getAttribute("name"))) {
                result = true;
                break;
            }
        }
        return result;
    }

    private static boolean hasAnyUseCaseId(Document doc) {
        final NodeList allParagraphElements = doc.getElementsByTagName("p");
        boolean found = false;

        for (int index = 0; !found && index < allParagraphElements.getLength(); index++) {
            final Element element = (Element) allParagraphElements.item(index);
            final String id = element.getAttribute("id");
            if (id != null && id.startsWith("UseCase")) {
                found = true;
            }
        }

        return found;
    }

    private static boolean hasUseCasesSubsection(Document doc) {
        final NodeList subsections = doc.getElementsByTagName("subsection");
        boolean found = false;

        for (int index = 0; !found && index < subsections.getLength(); index++) {
            final Element subsection = (Element) subsections.item(index);
            if ("Use Cases".equals(subsection.getAttribute("name"))) {
                found = true;
            }
        }

        return found;
    }

    @FunctionalInterface
    private interface PredicateProcess {

        boolean hasFit(Path path);

    }

}
