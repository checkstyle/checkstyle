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
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.mockito.MockedConstruction;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.puppycrawl.tools.checkstyle.ConfigurationLoader.IgnoredModulesOptions;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

/**
 * Unit test for ConfigurationLoader.
 */
public class ConfigurationLoaderTest extends AbstractPathTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/configurationloader";
    }

    private Configuration loadConfiguration(String name) throws Exception {
        return loadConfiguration(name, new Properties());
    }

    private Configuration loadConfiguration(
        String name, Properties props)
                throws Exception {
        final String fName = getPath(name);

        return ConfigurationLoader.loadConfiguration(fName, new PropertiesExpander(props));
    }

    private static Object getInternalLoaderInstance(PropertyResolver resolver)
             throws Exception {

        final ConfigurationLoader loader = TestUtil.instantiate(ConfigurationLoader.class,
                resolver, false, ThreadModeSettings.SINGLE_THREAD_MODE_INSTANCE);

        return TestUtil.getInternalState(loader, "saxHandler", Object.class);
    }

    private static String invokeReplacePropertiesMethod(
            Object internalLoader, String value, String defaultValue)
                    throws ReflectiveOperationException {
        return TestUtil.invokeMethod(internalLoader, "replaceProperties",
                String.class, value, defaultValue);
    }

    private static void invokeParsePropertyStringMethod(
            Object internalLoader,
            String value,
            Collection<String> fragments,
            Collection<String> propertyRefs)
                    throws ReflectiveOperationException {
        TestUtil.invokeVoidMethod(
                internalLoader, "parsePropertyString", value, fragments, propertyRefs);
    }

    /**
     * Verifies the replace properties no replace case of {@code ConfigurationLoader}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testReplacePropertiesNoReplace() throws Exception {
        final String[] testValues = {"", "a", "$a", "{a",
                                     "{a}", "a}", "$a}", "$", "a$b", };
        final Properties props = initProperties();
        final Object internalLoader = getInternalLoaderInstance(new PropertiesExpander(props));

        for (String testValue : testValues) {
            final String value = invokeReplacePropertiesMethod(internalLoader, testValue, null);
            assertWithMessage("\"%s\"", testValue)
                .that(testValue)
                .isEqualTo(value);
        }
    }

    /**
     * Verifies the replace properties syntax error case of {@code ConfigurationLoader}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testReplacePropertiesSyntaxError() throws Exception {
        final Properties props = initProperties();
        final Object internalLoader = getInternalLoaderInstance(new PropertiesExpander(props));

        final ReflectiveOperationException exc =
                getExpectedThrowable(ReflectiveOperationException.class, () -> {
                    invokeReplacePropertiesMethod(internalLoader, "${a", null);
                }, "expected to fail");
        assertWithMessage("Invalid exception cause message")
            .that(exc.getCause())
            .isInstanceOf(CheckstyleException.class);
        assertWithMessage("Invalid exception message")
            .that(exc.getCause().getMessage())
            .isEqualTo("Syntax error in property: ${a");
    }

    /**
     * Verifies the replace properties missing property case of {@code ConfigurationLoader}. A
     * verify method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testReplacePropertiesMissingProperty() throws Exception {
        final Properties props = initProperties();
        final Object internalLoader = getInternalLoaderInstance(new PropertiesExpander(props));

        final ReflectiveOperationException exc =
                getExpectedThrowable(ReflectiveOperationException.class, () -> {
                    invokeReplacePropertiesMethod(internalLoader, "${c}", null);
                }, "expected to fail");
        assertWithMessage("Invalid exception cause message")
            .that(exc.getCause())
            .isInstanceOf(CheckstyleException.class);
        assertWithMessage("Invalid exception message")
            .that(exc.getCause().getMessage())
            .isEqualTo("Property ${c} has not been set");
    }

    /**
     * Verifies the replace properties replace case of {@code ConfigurationLoader}. A verify method
     * is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testReplacePropertiesReplace() throws Exception {
        final String[][] testValues = {
            {"${a}", "A"},
            {"x${a}", "xA"},
            {"${a}x", "Ax"},
            {"${a}${b}", "AB"},
            {"x${a}${b}", "xAB"},
            {"${a}x${b}", "AxB"},
            {"${a}${b}x", "ABx"},
            {"x${a}y${b}", "xAyB"},
            {"${a}x${b}y", "AxBy"},
            {"x${a}${b}y", "xABy"},
            {"x${a}y${b}z", "xAyBz"},
            {"$$", "$"},
        };
        final Properties props = initProperties();
        final Object internalLoader = getInternalLoaderInstance(new PropertiesExpander(props));

        for (String[] testValue : testValues) {
            final String value = invokeReplacePropertiesMethod(internalLoader, testValue[0], null);
            assertWithMessage("\"%s\"", testValue[0])
                .that(value)
                .isEqualTo(testValue[1]);
        }
    }

    /**
     * Verifies the replace properties default case of {@code ConfigurationLoader}. A verify method
     * is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testReplacePropertiesDefault() throws Exception {
        final Properties props = new Properties();
        final String defaultValue = "defaultValue";
        final Object internalLoader = getInternalLoaderInstance(new PropertiesExpander(props));

        final String value =
                invokeReplacePropertiesMethod(
                        internalLoader, "${checkstyle.basedir}", defaultValue);

        assertWithMessage("Invalid property value")
            .that(value)
            .isEqualTo(defaultValue);
    }

    /**
     * Verifies the parse property string case of {@code ConfigurationLoader}. A verify method is
     * not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testParsePropertyString() throws Exception {
        final Properties props = initProperties();
        final Object internalLoader = getInternalLoaderInstance(new PropertiesExpander(props));

        final List<String> propertyRefs = new ArrayList<>();
        final List<String> fragments = new ArrayList<>();

        invokeParsePropertyStringMethod(internalLoader, "$", fragments, propertyRefs);
        assertWithMessage("Fragments list has unexpected amount of items")
            .that(fragments)
            .hasSize(1);
    }

    private static Properties initProperties() {
        final Properties props = new Properties();
        props.setProperty("a", "A");
        props.setProperty("b", "B");
        return props;
    }

    @Test
    public void testResourceLoadConfiguration() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        // load config that's only found in the classpath
        final DefaultConfiguration config =
            (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                getPath("InputConfigurationLoaderChecks.xml"), new PropertiesExpander(props));

        // verify the root, and property substitution
        final Properties attributes = new Properties();
        attributes.setProperty("tabWidth", "4");
        attributes.setProperty("basedir", "basedir");
        verifyConfigNode(config, "Checker", 3, attributes);
    }

    /**
     * Verifies the resource load configuration with multi thread configuration case of
     * {@code ConfigurationLoader}. A verify method is not used, as the class is used directly and
     * no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testResourceLoadConfigurationWithMultiThreadConfiguration() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final PropertiesExpander propertiesExpander = new PropertiesExpander(props);
        final String configPath = getPath("InputConfigurationLoaderChecks.xml");
        final ThreadModeSettings multiThreadModeSettings =
            new ThreadModeSettings(4, 2);

        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    ConfigurationLoader.loadConfiguration(
                        configPath, propertiesExpander, multiThreadModeSettings);
                }, "An exception is expected");
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Multi thread mode for Checker module is not implemented");
    }

    @Test
    public void testResourceLoadConfigurationWithSingleThreadConfiguration() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final PropertiesExpander propertiesExpander = new PropertiesExpander(props);
        final String configPath = getPath("InputConfigurationLoaderChecks.xml");
        final ThreadModeSettings singleThreadModeSettings =
            ThreadModeSettings.SINGLE_THREAD_MODE_INSTANCE;

        final DefaultConfiguration config =
            (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                configPath, propertiesExpander, singleThreadModeSettings);

        final Properties attributes = new Properties();
        attributes.setProperty("tabWidth", "4");
        attributes.setProperty("basedir", "basedir");
        verifyConfigNode(config, "Checker", 3, attributes);
    }

    @Test
    public void testEmptyConfiguration() throws Exception {
        final DefaultConfiguration config =
            (DefaultConfiguration) loadConfiguration("InputConfigurationLoaderEmpty.xml");
        verifyConfigNode(config, "Checker", 0, new Properties());
    }

    @Test
    public void testEmptyModuleResolver() throws Exception {
        final DefaultConfiguration config =
            (DefaultConfiguration) loadConfiguration(
                "InputConfigurationLoaderEmpty.xml", new Properties());
        verifyConfigNode(config, "Checker", 0, new Properties());
    }

    /**
     * Verifies the missing property name case of {@code ConfigurationLoader}. A verify method is
     * not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testMissingPropertyName() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    loadConfiguration("InputConfigurationLoaderMissingPropertyName.xml");
                }, "missing property name");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"name\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"property\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .endsWith(":8:41");
    }

    /**
     * Verifies the missing property name in method with boolean parameter case of
     * {@code ConfigurationLoader}. A verify method is not used, as the class is used directly and
     * no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testMissingPropertyNameInMethodWithBooleanParameter() throws Exception {
        final String fName = getPath("InputConfigurationLoaderMissingPropertyName.xml");
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    ConfigurationLoader.loadConfiguration(fName,
                            new PropertiesExpander(new Properties()),
                            IgnoredModulesOptions.EXECUTE);
                }, "missing property name");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"name\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"property\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .endsWith(":8:41");
    }

    /**
     * Verifies the missing property value case of {@code ConfigurationLoader}. A verify method is
     * not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testMissingPropertyValue() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    loadConfiguration("InputConfigurationLoaderMissingPropertyValue.xml");
                }, "missing property value");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"value\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"property\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .endsWith(":8:43");
    }

    /**
     * Verifies the missing config name case of {@code ConfigurationLoader}. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testMissingConfigName() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    loadConfiguration("InputConfigurationLoaderMissingConfigName.xml");
                }, "missing module name");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"name\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"module\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .endsWith(":7:23");
    }

    /**
     * Verifies the missing config parent case of {@code ConfigurationLoader}. A verify method is
     * not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testMissingConfigParent() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    loadConfiguration("InputConfigurationLoaderMissingConfigParent.xml");
                }, "missing module parent");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"property\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .contains("\"module\"");
        assertWithMessage("Invalid exception message: %s", exc.getMessage())
            .that(exc.getMessage())
            .endsWith(":8:38");
    }

    @Test
    public void testCheckstyleChecks() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final DefaultConfiguration config =
            (DefaultConfiguration) loadConfiguration(
                "InputConfigurationLoaderChecks.xml", props);

        // verify the root, and property substitution
        final Properties atts = new Properties();
        atts.setProperty("tabWidth", "4");
        atts.setProperty("basedir", "basedir");
        verifyConfigNode(config, "Checker", 3, atts);

        // verify children
        final Configuration[] children = config.getChildren();
        atts.clear();
        verifyConfigNode(
            (DefaultConfiguration) children[1], "JavadocPackage", 0, atts);
        verifyConfigNode(
            (DefaultConfiguration) children[2], "Translation", 0, atts);
        atts.setProperty("testName", "testValue");
        verifyConfigNode(
            (DefaultConfiguration) children[0],
            "TreeWalker",
            8,
            atts);

        // verify TreeWalker's first, last, NoWhitespaceAfterCheck
        final Configuration[] grandchildren = children[0].getChildren();
        atts.clear();
        verifyConfigNode(
            (DefaultConfiguration) grandchildren[0],
            "AvoidStarImport",
            0,
            atts);
        atts.setProperty("format", "System.out.println");
        verifyConfigNode(
            (DefaultConfiguration) grandchildren[grandchildren.length - 1],
            "GenericIllegalRegexp",
            0,
            atts);
        atts.clear();
        atts.setProperty("tokens", "DOT");
        atts.setProperty("allowLineBreaks", "true");
        verifyConfigNode(
            (DefaultConfiguration) grandchildren[6],
            "NoWhitespaceAfter",
            0,
            atts);
    }

    /**
     * Verifies the custom messages case of {@code ConfigurationLoader}. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCustomMessages() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final DefaultConfiguration config =
            (DefaultConfiguration) loadConfiguration(
                "InputConfigurationLoaderCustomMessages.xml", props);

        final Configuration[] children = config.getChildren();
        final Configuration[] grandchildren = children[0].getChildren();
        final List<String> messages = new ArrayList<>(grandchildren[0].getMessages().values());
        final String expectedKey = "name.invalidPattern";
        final List<String> expectedMessages = Collections
                .singletonList("Member ''{0}'' must start with ''m'' (checked pattern ''{1}'').");
        assertWithMessage("Messages should contain key: %s", expectedKey)
                .that(grandchildren[0].getMessages())
                .containsKey(expectedKey);
        assertWithMessage("Message is not expected")
                .that(messages)
                .isEqualTo(expectedMessages);
    }

    private static void verifyConfigNode(
        DefaultConfiguration config, String name, int childrenLength,
        Properties atts)
                throws Exception {
        assertWithMessage("name.")
            .that(config.getName())
            .isEqualTo(name);
        assertWithMessage("children.length.")
            .that(config.getChildren().length)
            .isEqualTo(childrenLength);

        final String[] attNames = config.getPropertyNames();
        assertWithMessage("attributes.length")
            .that(attNames.length)
            .isEqualTo(atts.size());

        for (String attName : attNames) {
            final String attribute = config.getProperty(attName);
            assertWithMessage("attribute[%s]", attName)
                .that(attribute)
                .isEqualTo(atts.getProperty(attName));
        }
    }

    @Test
    public void testSystemEntity() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final DefaultConfiguration config =
            (DefaultConfiguration) loadConfiguration(
                "InputConfigurationLoaderSystemDoctype.xml", props);

        final Properties atts = new Properties();
        atts.setProperty("tabWidth", "4");

        verifyConfigNode(config, "Checker", 0, atts);
    }

    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testExternalEntity() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final DefaultConfiguration config =
            (DefaultConfiguration) loadConfiguration(
                "InputConfigurationLoaderExternalEntity.xml", props);

        final Properties atts = new Properties();
        atts.setProperty("tabWidth", "4");
        atts.setProperty("basedir", "basedir");
        verifyConfigNode(config, "Checker", 2, atts);
    }

    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testExternalEntitySubdirectory() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final DefaultConfiguration config =
            (DefaultConfiguration) loadConfiguration(
                "subdirectory/InputConfigurationLoaderExternalEntitySubDir.xml", props);

        final Properties attributes = new Properties();
        attributes.setProperty("tabWidth", "4");
        attributes.setProperty("basedir", "basedir");
        verifyConfigNode(config, "Checker", 2, attributes);
    }

    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testExternalEntityFromUri() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");

        final File file = new File(
                getPath("subdirectory/InputConfigurationLoaderExternalEntitySubDir.xml"));
        final DefaultConfiguration config =
            (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                    file.toURI().toString(), new PropertiesExpander(props));

        final Properties atts = new Properties();
        atts.setProperty("tabWidth", "4");
        atts.setProperty("basedir", "basedir");
        verifyConfigNode(config, "Checker", 2, atts);
    }

    /**
     * Verifies the incorrect tag case of {@code ConfigurationLoader}. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testIncorrectTag() throws Exception {
        final Class<?> aClassParent = ConfigurationLoader.class;
        final Object objParent = TestUtil.instantiate(aClassParent, null, true, null);

        final Class<?> aClass = Class.forName("com.puppycrawl.tools.checkstyle."
                + "ConfigurationLoader$InternalLoader");
        final Object obj = TestUtil.instantiate(aClass, objParent);

        final ReflectiveOperationException exc =
                getExpectedThrowable(ReflectiveOperationException.class, () -> {
                    TestUtil.invokeVoidMethod(obj, "startElement", "", "", "hello", null);
                }, "InvocationTargetException is expected");
        assertWithMessage("Invalid exception cause message")
            .that(exc)
            .hasCauseThat()
            .hasMessageThat()
            .isEqualTo("Unknown name:" + "hello" + ".");
    }

    /**
     * Verifies the non existent property name case of {@code ConfigurationLoader}. A verify method
     * is not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testNonExistentPropertyName() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    loadConfiguration("InputConfigurationLoaderNonexistentProperty.xml");
                }, "exception in expected");
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("unable to parse configuration stream");
        assertWithMessage("Expected cause of type SAXException")
            .that(exc.getCause())
            .isInstanceOf(SAXException.class);
        assertWithMessage("Expected cause of type CheckstyleException")
            .that(exc.getCause().getCause())
            .isInstanceOf(CheckstyleException.class);
        assertWithMessage("Invalid exception cause message")
            .that(exc)
            .hasCauseThat()
            .hasCauseThat()
            .hasMessageThat()
            .isEqualTo("Property ${nonexistent} has not been set");
    }

    /**
     * Verifies the config with ignore case of {@code ConfigurationLoader}. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testConfigWithIgnore() throws Exception {
        final DefaultConfiguration config =
                (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                        getPath("InputConfigurationLoaderModuleIgnoreSeverity.xml"),
                        new PropertiesExpander(new Properties()), IgnoredModulesOptions.OMIT);

        final Configuration[] children = config.getChildren();
        final int length = children[0].getChildren().length;
        assertWithMessage("Invalid children count")
            .that(length)
            .isEqualTo(0);
    }

    /**
     * Verifies the config with ignore using input source case of {@code ConfigurationLoader}. A
     * verify method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testConfigWithIgnoreUsingInputSource() throws Exception {
        final DefaultConfiguration config =
                (DefaultConfiguration) ConfigurationLoader.loadConfiguration(new InputSource(
                        new File(getPath("InputConfigurationLoaderModuleIgnoreSeverity.xml"))
                            .toURI().toString()),
                        new PropertiesExpander(new Properties()), IgnoredModulesOptions.OMIT);

        final Configuration[] children = config.getChildren();
        final int length = children[0].getChildren().length;
        assertWithMessage("Invalid children count")
            .that(length)
            .isEqualTo(0);
    }

    /**
     * Verifies the config checker with ignore case of {@code ConfigurationLoader}. A verify method
     * is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testConfigCheckerWithIgnore() throws Exception {
        final DefaultConfiguration config =
                (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                        getPath("InputConfigurationLoaderCheckerIgnoreSeverity.xml"),
                        new PropertiesExpander(new Properties()), IgnoredModulesOptions.OMIT);

        final Configuration[] children = config.getChildren();
        assertWithMessage("Invalid children count")
            .that(children.length)
            .isEqualTo(0);
    }

    /**
     * Verifies the load configuration wrong url case of {@code ConfigurationLoader}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testLoadConfigurationWrongUrl() {
        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class, () -> {
                    ConfigurationLoader.loadConfiguration(
                            ";InputConfigurationLoaderModuleIgnoreSeverity.xml",
                            new PropertiesExpander(new Properties()),
                            IgnoredModulesOptions.OMIT);
                }, "Exception is expected");
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Unable to find: ;InputConfigurationLoaderModuleIgnoreSeverity.xml");
    }

    /**
     * Verifies the load configuration deprecated case of {@code ConfigurationLoader}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testLoadConfigurationDeprecated() throws Exception {
        final DefaultConfiguration config =
                (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                        new InputSource(Files.newInputStream(Path.of(
                            getPath("InputConfigurationLoaderModuleIgnoreSeverity.xml")))),
                        new PropertiesExpander(new Properties()), IgnoredModulesOptions.OMIT);

        final Configuration[] children = config.getChildren();
        final int length = children[0].getChildren().length;
        assertWithMessage("Invalid children count")
            .that(length)
            .isEqualTo(0);
    }

    /**
     * Verifies the load configuration from class path case of {@code ConfigurationLoader}. A verify
     * method is not used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testLoadConfigurationFromClassPath() throws Exception {
        final DefaultConfiguration config =
                (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                        getPath("InputConfigurationLoaderModuleIgnoreSeverity.xml"),
                        new PropertiesExpander(new Properties()), IgnoredModulesOptions.OMIT);

        final Configuration[] children = config.getChildren();
        final int length = children[0].getChildren().length;
        assertWithMessage("Invalid children count")
            .that(length)
            .isEqualTo(0);
    }

    @Test
    public void testLoadConfigurationFromClassPathWithNonAsciiSymbolsInPath() throws Exception {
        final DefaultConfiguration config =
                (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                    getResourcePath("æ£µ¥/InputConfigurationLoaderDefaultProperty.xml"),
                        new PropertiesExpander(new Properties()));

        final Properties expectedPropertyValues = new Properties();
        expectedPropertyValues.setProperty("tabWidth", "2");
        expectedPropertyValues.setProperty("basedir", ".");
        // charset property uses 2 variables, one is not defined, so default becomes a result value
        expectedPropertyValues.setProperty("charset", "ASCII");
        verifyConfigNode(config, "Checker", 0, expectedPropertyValues);
    }

    /**
     * Verifies the constructors case of {@code ConfigurationLoader}. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testConstructors() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.basedir", "basedir");
        final String fName = getPath("InputConfigurationLoaderChecks.xml");

        final Configuration configuration = ConfigurationLoader.loadConfiguration(fName,
                new PropertiesExpander(props), ConfigurationLoader.IgnoredModulesOptions.OMIT);
        assertWithMessage("Name is not expected")
            .that(configuration.getName())
            .isEqualTo("Checker");

        final DefaultConfiguration configuration1 =
                (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                        new InputSource(Files.newInputStream(Path.of(
                            getPath("InputConfigurationLoaderModuleIgnoreSeverity.xml")))),
                        new PropertiesExpander(new Properties()),
                        ConfigurationLoader.IgnoredModulesOptions.EXECUTE);

        final Configuration[] children = configuration1.getChildren();
        final int length = children[0].getChildren().length;
        assertWithMessage("Unexpected children size")
            .that(length)
            .isEqualTo(1);
    }

    /**
     * Verifies the config with ignore exceptional attributes case of {@code ConfigurationLoader}. A
     * verify method is not used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testConfigWithIgnoreExceptionalAttributes() {
        try (MockedConstruction<DefaultConfiguration> mocked = mockConstruction(
                DefaultConfiguration.class, (mock, context) -> {
                    when(mock.getPropertyNames()).thenReturn(new String[] {"severity"});
                    when(mock.getName()).thenReturn("MemberName");
                    when(mock.getProperty("severity")).thenThrow(CheckstyleException.class);
                })) {
            final CheckstyleException ex =
                    getExpectedThrowable(CheckstyleException.class, () -> {
                        ConfigurationLoader.loadConfiguration(
                                getPath("InputConfigurationLoaderModuleIgnoreSeverity.xml"),
                                new PropertiesExpander(
                                        new Properties()), IgnoredModulesOptions.OMIT);
                    });
            final String expectedMessage =
                "Problem during accessing 'severity' attribute for MemberName";
            assertWithMessage("Invalid exception cause message")
                .that(ex)
                .hasCauseThat()
                    .hasMessageThat()
                    .isEqualTo(expectedMessage);
        }
    }

    /**
     * Verifies the load configuration3 case of {@code ConfigurationLoader}. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testLoadConfiguration3() throws Exception {
        final String[] configFiles = {
            "InputConfigurationLoaderOldConfig0.xml",
            "InputConfigurationLoaderOldConfig1.xml",
            "InputConfigurationLoaderOldConfig2.xml",
            "InputConfigurationLoaderOldConfig3.xml",
            "InputConfigurationLoaderOldConfig4.xml",
            "InputConfigurationLoaderOldConfig5.xml",
            "InputConfigurationLoaderOldConfig6.xml",
            "InputConfigurationLoaderOldConfig7.xml",
        };

        for (String configFile : configFiles) {
            final DefaultConfiguration config =
                    (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                            new InputSource(Files.newInputStream(Path.of(
                                    getPath(configFile)))),
                            new PropertiesExpander(new Properties()),
                            IgnoredModulesOptions.OMIT);

            assertWithMessage("should have properties")
                    .that(config.getPropertyNames()).asList()
                    .contains("severity");

            assertWithMessage("should have properties")
                    .that(config.getPropertyNames()).asList()
                    .contains("fileExtensions");

            assertWithMessage("")
                    .that(config.getAttribute("severity"))
                    .isEqualTo("error");

            assertWithMessage("")
                    .that(config.getAttribute("fileExtensions"))
                    .isEqualTo("java, properties, xml");

            assertWithMessage("")
                    .that(config.getChildren().length)
                    .isEqualTo(1);

            final Configuration[] children = config.getChildren();
            final Configuration[] grandchildren = children[0].getChildren();

            assertWithMessage("")
                    .that(children[0].getPropertyNames()).asList()
                    .contains("severity");

            assertWithMessage("")
                    .that(grandchildren[0].getPropertyNames()).asList()
                    .contains("query");
        }
    }

    @Test
    public void testDefaultValuesForNonDefinedProperties() throws Exception {
        final Properties props = new Properties();
        props.setProperty("checkstyle.charset.base", "UTF");

        final File file = new File(
                getPath("InputConfigurationLoaderDefaultProperty.xml"));
        final DefaultConfiguration config =
            (DefaultConfiguration) ConfigurationLoader.loadConfiguration(
                    file.toURI().toString(), new PropertiesExpander(props));

        final Properties expectedPropertyValues = new Properties();
        expectedPropertyValues.setProperty("tabWidth", "2");
        expectedPropertyValues.setProperty("basedir", ".");
        // charset property uses 2 variables, one is not defined, so default becomes a result value
        expectedPropertyValues.setProperty("charset", "ASCII");
        verifyConfigNode(config, "Checker", 0, expectedPropertyValues);
    }

}
