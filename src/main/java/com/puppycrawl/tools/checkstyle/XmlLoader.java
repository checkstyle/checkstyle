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

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Contains the common implementation of a loader, for loading a configuration from an XML file.
 *
 * <p>
 * The error handling policy can be described as being austere, dead set,
 * disciplinary, dour, draconian, exacting, firm, forbidding, grim, hard,
 * hard-boiled, harsh, harsh, in line, iron-fasted, no-nonsense, oppressive,
 * persnickety, picky, prudish, punctilious, puritanical, rigid, rigorous,
 * scrupulous, set, severe, square, stern, stickler, straight, strait-laced,
 * stringent, stuffy, stuffy, tough, unpermissive, unsparing and uptight.
 * </p>
 *
 * @noinspection ThisEscapedInObjectConstruction
 * @noinspectionreason ThisEscapedInObjectConstruction - only reference is used and not
 *      accessed until initialized
 */
public class XmlLoader extends DefaultHandler {

    /** Separator that backslashes and their escaped forms are normalized to. */
    private static final String SLASH = "/";

    /** Prefix of a {@code file} URI. */
    private static final String FILE_URI_PREFIX = "file:";

    /** Prefix of a {@code jar} URI whose nested URI is a {@code file} URI. */
    private static final String JAR_FILE_URI_PREFIX = "jar:" + FILE_URI_PREFIX;

    /** Prefix of a path or a {@code file} URI path that starts with a host. */
    private static final String NETWORK_PATH_PREFIX = "//";

    /** Prefix of a {@code file} URI path with an empty authority. */
    private static final String EMPTY_AUTHORITY_PREFIX = "///";

    /** Prefix of a {@code file} URI path that denotes a UNC path. */
    private static final String UNC_URI_PATH_PREFIX = "////";

    /** Maps public id to resolve to resource name for the DTD. */
    private final Map<String, String> publicIdToResourceNameMap;
    /** Parser to read XML files. */
    private final XMLReader parser;

    /**
     * Creates a new instance.
     *
     * @param publicIdToResourceNameMap maps public IDs to DTD resource names
     * @throws ParserConfigurationException if an error occurs
     * @throws SAXException if an error occurs
     */
    protected XmlLoader(Map<String, String> publicIdToResourceNameMap)
            throws SAXException, ParserConfigurationException {
        this.publicIdToResourceNameMap = Map.copyOf(publicIdToResourceNameMap);
        parser = createXmlReader(this);
    }

    /**
     * Parses the specified input source.
     *
     * @param inputSource the input source to parse.
     * @throws IOException if an error occurs
     * @throws SAXException in an error occurs
     */
    public void parseInputSource(InputSource inputSource)
            throws IOException, SAXException {
        parser.parse(inputSource);
    }

    /**
     * Resolves the DTD of a known public id from the classpath. Any other external entity,
     * including the DTD referenced by a {@code DOCTYPE} declaration, is left to the parser
     * only if it is a local file or external DTD load is enabled. A validating parser fetches
     * that DTD regardless of the features set by
     * {@link LoadExternalDtdFeatureProvider#setFeaturesBySystemProperty(SAXParserFactory)},
     * so this check prevents its retrieval over the network. It is done here and not through
     * a parser property, as not every JAXP implementation supports such properties.
     *
     * @param publicId the public identifier of the external entity, or {@code null}
     * @param systemId the system identifier of the external entity, or {@code null}
     * @return the input source of a known DTD, or {@code null} to let the parser resolve it
     * @throws SAXException if the entity is not a local file and external DTD load is disabled
     */
    @Override
    public InputSource resolveEntity(String publicId, String systemId) throws SAXException {
        InputSource inputSource = null;
        if (publicId != null) {
            final String dtdResourceName = publicIdToResourceNameMap.get(publicId);

            if (dtdResourceName != null) {
                final ClassLoader loader = getClass().getClassLoader();
                final InputStream dtdIs = loader.getResourceAsStream(dtdResourceName);
                if (dtdIs == null) {
                    // -@cs[IllegalInstantiation] SAXException is in the overridden
                    // method signature
                    throw new SAXException("Unable to load DTD resource " + dtdResourceName
                            + " for public ID " + publicId);
                }
                inputSource = new InputSource(dtdIs);
            }
        }
        if (inputSource == null && systemId != null && !isLocalFile(systemId)
                && !LoadExternalDtdFeatureProvider.isExternalDtdLoadEnabled()) {
            // -@cs[IllegalInstantiation] SAXException is in the overridden method signature
            throw new SAXException("Loading of external DTD '" + systemId
                + "' is not allowed, only local files are permitted unless system property '"
                + LoadExternalDtdFeatureProvider.ENABLE_EXTERNAL_DTD_LOAD
                + "' is set to true");
        }
        return inputSource;
    }

    @Override
    public void error(SAXParseException exception) throws SAXException {
        throw exception;
    }

    /**
     * Checks whether the system identifier denotes a local file, i.e. it is a path without
     * a scheme, a {@code file} URI without a host, or a {@code jar} URI whose nested URI is
     * such a {@code file} URI. Network forms are not local: a path or {@code file} URI with
     * a host ({@code //host/share}, {@code file://host/share}) or a UNC path
     * ({@code \\host\share}, {@code file:////host/share}). Backslashes and their escaped
     * forms are treated as slashes, as a parser or the file system may do on Windows.
     *
     * @param systemId the system identifier to check
     * @return true if the system identifier denotes a local file
     */
    private static boolean isLocalFile(String systemId) {
        final String normalizedSystemId = systemId.toLowerCase(Locale.ROOT)
            .replace('\\', '/')
            .replace("%2f", SLASH)
            .replace("%5c", SLASH);
        final boolean result;
        if (normalizedSystemId.startsWith(JAR_FILE_URI_PREFIX)) {
            result = isLocalFileUriPath(
                normalizedSystemId.substring(JAR_FILE_URI_PREFIX.length()));
        }
        else if (normalizedSystemId.startsWith(FILE_URI_PREFIX)) {
            result = isLocalFileUriPath(normalizedSystemId.substring(FILE_URI_PREFIX.length()));
        }
        else {
            result = normalizedSystemId.indexOf(':') == -1
                && !normalizedSystemId.startsWith(NETWORK_PATH_PREFIX);
        }
        return result;
    }

    /**
     * Checks whether the part of a {@code file} URI after its scheme denotes a local file,
     * i.e. it has no authority ({@code file:/path}) or an empty one ({@code file:///path}).
     *
     * @param path the part of a {@code file} URI after {@code file:}
     * @return true if the path has no host and is not a UNC path
     */
    private static boolean isLocalFileUriPath(String path) {
        return !path.startsWith(NETWORK_PATH_PREFIX)
            || path.startsWith(EMPTY_AUTHORITY_PREFIX) && !path.startsWith(UNC_URI_PATH_PREFIX);
    }

    /**
     * Helper method to create {@code XMLReader}.
     *
     * @param handler the content handler
     * @return new XMLReader instance
     * @throws ParserConfigurationException if a parser cannot be created
     * @throws SAXException for SAX errors
     */
    private static XMLReader createXmlReader(DefaultHandler handler)
            throws SAXException, ParserConfigurationException {
        final SAXParserFactory factory = SAXParserFactory.newInstance();
        LoadExternalDtdFeatureProvider.setFeaturesBySystemProperty(factory);
        factory.setValidating(true);
        final XMLReader xmlReader = factory.newSAXParser().getXMLReader();
        xmlReader.setContentHandler(handler);
        xmlReader.setEntityResolver(handler);
        xmlReader.setErrorHandler(handler);
        return xmlReader;
    }

    /**
     * Used for setting specific for secure java installations features to SAXParserFactory.
     * Pulled out as a separate class in order to suppress Pitest mutations.
     */
    public static final class LoadExternalDtdFeatureProvider {

        /** System property name to enable external DTD load. */
        public static final String ENABLE_EXTERNAL_DTD_LOAD = "checkstyle.enableExternalDtdLoad";

        /** Feature that enables loading external DTD when loading XML files. */
        public static final String LOAD_EXTERNAL_DTD =
                "http://apache.org/xml/features/nonvalidating/load-external-dtd";
        /** Feature that enables including external general entities in XML files. */
        public static final String EXTERNAL_GENERAL_ENTITIES =
                "http://xml.org/sax/features/external-general-entities";
        /** Feature that enables including external parameter entities in XML files. */
        public static final String EXTERNAL_PARAMETER_ENTITIES =
                "http://xml.org/sax/features/external-parameter-entities";

        /** Stop instances being created. */
        private LoadExternalDtdFeatureProvider() {
        }

        /**
         * Configures SAXParserFactory with features required
         * to use external DTD file loading, this is not activated by default to no allow
         * usage of schema files that checkstyle do not know
         * it is even security problem to allow files from outside.
         *
         * @param factory factory to be configured with special features
         * @throws ParserConfigurationException if an error occurs
         * @throws SAXException if an error occurs
         */
        public static void setFeaturesBySystemProperty(SAXParserFactory factory)
                throws SAXException, ParserConfigurationException {

            final boolean enableExternalDtdLoad = isExternalDtdLoadEnabled();

            factory.setFeature(LOAD_EXTERNAL_DTD, enableExternalDtdLoad);
            factory.setFeature(EXTERNAL_GENERAL_ENTITIES, enableExternalDtdLoad);
            factory.setFeature(EXTERNAL_PARAMETER_ENTITIES, enableExternalDtdLoad);
        }

        /**
         * Checks whether external DTD load is enabled by the system property.
         *
         * @return true if external DTD load is enabled
         */
        private static boolean isExternalDtdLoadEnabled() {
            return Boolean.parseBoolean(System.getProperty(ENABLE_EXTERNAL_DTD_LOAD, "false"));
        }

    }

}
