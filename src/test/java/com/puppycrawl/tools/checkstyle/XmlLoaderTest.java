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
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;

import java.io.FileNotFoundException;
import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class XmlLoaderTest {

    @Test
    public void testParserConfiguredSuccessfully() throws Exception {
        final Map<String, String> map = new HashMap<>(1);
        map.put("-//Checkstyle//DTD Package Names Configuration 1.0//EN",
                "com/puppycrawl/tools/checkstyle/packages_1_0.dtd");
        final DummyLoader dummyLoader = new DummyLoader(map);
        final InputSource inputSource = new InputSource(new StringReader(
                "<!DOCTYPE checkstyle-packages PUBLIC"
                + " \"-//Checkstyle//DTD Package Names Configuration 1.0//EN\""
                + " \"https://checkstyle.org/dtds/packages_1_0.dtd\">"
                + "<checkstyle-packages/>"));
        dummyLoader.parseInputSource(inputSource);
        final XMLReader parser = TestUtil.getInternalState(dummyLoader, "parser", XMLReader.class);
        assertWithMessage("Invalid content handler")
            .that(parser.getContentHandler())
            .isEqualTo(dummyLoader);
        assertWithMessage("Invalid entity resolver")
            .that(parser.getEntityResolver())
            .isEqualTo(dummyLoader);
        assertWithMessage("Invalid error handler")
            .that(parser.getErrorHandler())
            .isEqualTo(dummyLoader);
    }

    /**
     * Remote DTDs must not be retrieved when external DTD load is disabled.
     *
     * <p>A verify method is not used, as this test checks how the loader resolves a DTD
     * system id and there is no Checkstyle input file whose violations could be verified.</p>
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testResolveEntityRejectsRemoteDtdByDefault() throws Exception {
        final DummyLoader dummyLoader = new DummyLoader(new HashMap<>(1));
        final String[] remoteSystemIds = {
            "http://127.0.0.1:1/configuration_1_3.dtd",
            "HTTPS://127.0.0.1:1/configuration_1_3.dtd",
            "ftp://127.0.0.1:1/configuration_1_3.dtd",
            "jar:http://127.0.0.1:1/dtds.jar!/configuration_1_3.dtd",
            "file://127.0.0.1/share/configuration_1_3.dtd",
            "FILE://127.0.0.1/share/configuration_1_3.dtd",
            "file:////127.0.0.1/share/configuration_1_3.dtd",
            "file:\\\\127.0.0.1\\share\\configuration_1_3.dtd",
            "file:%2F%2F127.0.0.1/share/configuration_1_3.dtd",
            "file:%5c%5c127.0.0.1/share/configuration_1_3.dtd",
            "jar:file://127.0.0.1/share/dtds.jar!/configuration_1_3.dtd",
            "jar:file:////127.0.0.1/share/dtds.jar!/configuration_1_3.dtd",
            "//127.0.0.1/share/configuration_1_3.dtd",
            "\\\\127.0.0.1\\share\\configuration_1_3.dtd",
        };
        for (String systemId : remoteSystemIds) {
            final SAXException exc = getExpectedThrowable(SAXException.class,
                () -> dummyLoader.resolveEntity(null, systemId),
                "Remote DTD must be rejected: " + systemId);
            assertWithMessage("Invalid exception message")
                .that(exc.getMessage())
                .isEqualTo("Loading of external DTD '" + systemId + "' is not allowed,"
                    + " only local files are permitted unless system property"
                    + " 'checkstyle.enableExternalDtdLoad' is set to true");
        }
    }

    /**
     * A remote DTD with a public id that is not predefined must be rejected.
     *
     * <p>A verify method is not used, as this test checks how the loader resolves a DTD
     * system id and there is no Checkstyle input file whose violations could be verified.</p>
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testResolveEntityRejectsRemoteDtdWithUnknownPublicId() throws Exception {
        final DummyLoader dummyLoader = new DummyLoader(Map.of("predefined", "/google.xml"));
        final SAXException exc = getExpectedThrowable(SAXException.class,
            () -> dummyLoader.resolveEntity("notPredefined", "http://127.0.0.1:1/a.dtd"),
            "Remote DTD with unknown public id must be rejected");
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .startsWith("Loading of external DTD 'http://127.0.0.1:1/a.dtd' is not allowed");
    }

    /**
     * A predefined public id is resolved from the classpath, whatever its system id is.
     *
     * <p>A verify method is not used, as this test checks how the loader resolves a DTD
     * system id and there is no Checkstyle input file whose violations could be verified.</p>
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testResolveEntityAllowsRemoteSystemIdOfPredefinedPublicId() throws Exception {
        final DummyLoader dummyLoader = new DummyLoader(Map.of("predefined", "/google.xml"));
        assertWithMessage("Predefined public id must be resolved from the classpath")
            .that(dummyLoader.resolveEntity("predefined", "http://127.0.0.1:1/a.dtd"))
            .isNotNull();
    }

    /**
     * Local DTDs are left to the parser when external DTD load is disabled.
     *
     * <p>A verify method is not used, as this test checks how the loader resolves a DTD
     * system id and there is no Checkstyle input file whose violations could be verified.</p>
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testResolveEntityAllowsLocalDtdByDefault() throws Exception {
        final DummyLoader dummyLoader = new DummyLoader(new HashMap<>(1));
        final String[] localSystemIds = {
            null,
            "configuration_1_3.dtd",
            "dtds\\configuration_1_3.dtd",
            "/tmp/configuration_1_3.dtd",
            "file:/tmp/configuration_1_3.dtd",
            "file:///tmp/configuration_1_3.dtd",
            "file:/C:/dtds/configuration_1_3.dtd",
            "file:///C:/dtds/configuration_1_3.dtd",
            "file:C:\\dtds\\configuration_1_3.dtd",
            "FILE:/tmp/configuration_1_3.dtd",
            "jar:file:/tmp/dtds.jar!/configuration_1_3.dtd",
            "JAR:FILE:///tmp/dtds.jar!/configuration_1_3.dtd",
        };
        for (String systemId : localSystemIds) {
            assertWithMessage("Local DTD must be left to the parser: %s", systemId)
                .that(dummyLoader.resolveEntity(null, systemId))
                .isNull();
        }
    }

    /**
     * A Windows drive-letter path such as {@code C:/...} contains a colon but no
     * {@code file:} prefix. The parser expands it to a {@code file:///C:/...} URI before
     * {@code resolveEntity} is called, so it must pass the local file check and fail only
     * because the DTD does not exist.
     *
     * <p>A verify method is not used, as this test checks how the loader resolves a DTD
     * system id and there is no Checkstyle input file whose violations could be verified.</p>
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testParseAllowsWindowsDrivePathDtdByDefault() throws Exception {
        final DummyLoader dummyLoader = new DummyLoader(new HashMap<>(1));
        final String systemId = "C:/checkstyle-xml-loader-test/nonexistent_configuration.dtd";
        final InputSource inputSource = new InputSource(new StringReader(
            "<?xml version=\"1.0\"?><!DOCTYPE module SYSTEM \"" + systemId + "\"><module/>"));
        inputSource.setSystemId("file:///checkstyle-xml-loader-test/checkstyle.xml");
        final FileNotFoundException exc = getExpectedThrowable(FileNotFoundException.class,
            () -> dummyLoader.parseInputSource(inputSource),
            "Drive-letter DTD must reach the parser as a local file");
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .contains("nonexistent_configuration.dtd");
    }

    /**
     * A network path such as {@code //host/share/...} has no colon, but it denotes a DTD on
     * another host. The parser expands it to a {@code file://host/share/...} URI, which must
     * be rejected before the parser reads it.
     *
     * <p>A verify method is not used, as this test checks how the loader resolves a DTD
     * system id and there is no Checkstyle input file whose violations could be verified.</p>
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testParseRejectsNetworkPathDtdByDefault() throws Exception {
        final DummyLoader dummyLoader = new DummyLoader(new HashMap<>(1));
        final InputSource inputSource = new InputSource(new StringReader(
            "<?xml version=\"1.0\"?><!DOCTYPE module SYSTEM"
                + " \"//127.0.0.1/share/configuration_1_3.dtd\"><module/>"));
        inputSource.setSystemId("file:///checkstyle-xml-loader-test/checkstyle.xml");
        final SAXException exc = getExpectedThrowable(SAXException.class,
            () -> dummyLoader.parseInputSource(inputSource),
            "Network path DTD must be rejected");
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Loading of external DTD"
                + " 'file://127.0.0.1/share/configuration_1_3.dtd' is not allowed,"
                + " only local files are permitted unless system property"
                + " 'checkstyle.enableExternalDtdLoad' is set to true");
    }

    /**
     * Remote DTDs are left to the parser when external DTD load is enabled.
     *
     * <p>A verify method is not used, as this test checks how the loader resolves a DTD
     * system id and there is no Checkstyle input file whose violations could be verified.</p>
     *
     * @throws Exception if an error occurs
     */
    @Test
    @SetSystemProperty(key = XmlLoader.LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD,
        value = "true")
    public void testResolveEntityAllowsRemoteDtdWhenExternalDtdLoadEnabled() throws Exception {
        final DummyLoader dummyLoader = new DummyLoader(new HashMap<>(1));
        assertWithMessage("Remote DTD must be left to the parser when enabled")
            .that(dummyLoader.resolveEntity(null, "http://127.0.0.1:1/configuration_1_3.dtd"))
            .isNull();
    }

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(
                        XmlLoader.LoadExternalDtdFeatureProvider.class))
                .isTrue();
    }

    @Test
    public void testResolveEntityDefault() throws Exception {
        final Map<String, String> map = new HashMap<>();
        map.put("predefined", "/google.xml");
        final DummyLoader dummyLoader = new DummyLoader(map);
        assertWithMessage("Invalid entity")
            .that(dummyLoader.resolveEntity("notPredefined", "BAD"))
            .isNull();
    }

    @Test
    public void testResolveEntityMap() throws Exception {
        final Map<String, String> map = new HashMap<>();
        map.put("predefined", "/google.xml");
        final DummyLoader dummyLoader = new DummyLoader(map);
        assertWithMessage("Invalid entity")
            .that(dummyLoader.resolveEntity("predefined", "BAD"))
            .isNotNull();
    }

    private static final class DummyLoader extends XmlLoader {

        private DummyLoader(Map<String, String> publicIdToResourceNameMap)
                throws SAXException, ParserConfigurationException {
            super(publicIdToResourceNameMap);
        }

    }

}
