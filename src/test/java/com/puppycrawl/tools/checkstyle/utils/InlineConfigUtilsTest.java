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

package com.puppycrawl.tools.checkstyle.utils;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.utils.InlineConfigUtils.MatchedDelimiter;

public class InlineConfigUtilsTest {

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(InlineConfigUtils.class))
                .isTrue();
    }

    /**
     * Verifies the match delimiter empty lines case of {@code InlineConfigUtils}. A verify method
     * is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterEmptyLines() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of(), "Example.java");

        assertWithMessage("Result should be null for empty lines")
                .that(result)
                .isNull();
    }

    /**
     * Verifies the match delimiter java xml style case of {@code InlineConfigUtils}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterJavaXmlStyle() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("/*xml", "content", "*/"), "Example.java");

        assertWithMessage("Should match java xml-style config")
                .that(result)
                .isEqualTo(new MatchedDelimiter(InlineConfigUtils.JAVA_CONFIG_END, true));
    }

    /**
     * Verifies the match delimiter java key value style case of {@code InlineConfigUtils}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterJavaKeyValueStyle() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("/*", "ModuleName", "*/"), "Example.java");

        assertWithMessage("Should match java key-value style config")
                .that(result)
                .isEqualTo(new MatchedDelimiter(InlineConfigUtils.JAVA_CONFIG_END, false));
    }

    /**
     * Verifies the match delimiter xml target style case of {@code InlineConfigUtils}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterXmlTargetStyle() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("<!--xml", "content", "-->"), "Example.xml");

        assertWithMessage("Should match xml target style config")
                .that(result)
                .isEqualTo(new MatchedDelimiter(InlineConfigUtils.XML_TARGET_CONFIG_END, true));
    }

    /**
     * Verifies the match delimiter xml file without xml marker falls through to null case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterXmlFileWithoutXmlMarkerFallsThroughToNull() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("<project>", "content"), "Example.xml");

        assertWithMessage("Should not match when first line is neither convention")
                .that(result)
                .isNull();
    }

    /**
     * Verifies the match delimiter properties target style case of {@code InlineConfigUtils}. A
     * verify method is not used, as the utility method is called directly and no check runs over a
     * file.
     */
    @Test
    public void testMatchDelimiterPropertiesTargetStyle() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of(
                    "#<module name=\"Checker\">",
                    "#  <module name=\"UniqueProperties\"/>",
                    "#</module>"),
                "Example.properties");

        assertWithMessage("Should match properties target style config")
                .that(result)
                .isEqualTo(new MatchedDelimiter(null, true));
    }

    /**
     * Verifies the match delimiter properties file without marker falls through to null case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterPropertiesFileWithoutMarkerFallsThroughToNull() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("key=value"), "Example.properties");

        assertWithMessage("Should not match when first line is neither convention")
                .that(result)
                .isNull();
    }

    /**
     * Verifies the match delimiter properties file with comment prefix case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterPropertiesFileWithCommentPrefix() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("#<module name=\"Checker\">"), "Example.properties");

        assertWithMessage("Should match when first line starts with #")
                .that(result)
                .isEqualTo(new MatchedDelimiter(null, true));
    }

    /**
     * Verifies the match delimiter sql file uses java convention case of {@code InlineConfigUtils}.
     * A verify method is not used, as the utility method is called directly and no check runs over
     * a file.
     */
    @Test
    public void testMatchDelimiterSqlFileUsesJavaConvention() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("/*xml", "content", "*/"), "Example.sql");

        assertWithMessage("Sql files should use the java convention")
                .that(result)
                .isEqualTo(new MatchedDelimiter(InlineConfigUtils.JAVA_CONFIG_END, true));
    }

    /**
     * Verifies the describe expected delimiters java file case of {@code InlineConfigUtils}. A
     * verify method is not used, as the utility method is called directly and no check runs over a
     * file.
     */
    @Test
    public void testDescribeExpectedDelimitersJavaFile() {
        final String result = InlineConfigUtils.describeExpectedDelimiters("Example.java");

        assertWithMessage("Description should mention java convention only")
                .that(result)
                .isEqualTo("\"/*xml\" or \"/*\" (Java-comment style)");
    }

    /**
     * Verifies the describe expected delimiters xml file case of {@code InlineConfigUtils}. A
     * verify method is not used, as the utility method is called directly and no check runs over a
     * file.
     */
    @Test
    public void testDescribeExpectedDelimitersXmlFile() {
        final String result = InlineConfigUtils.describeExpectedDelimiters("Example.xml");

        assertWithMessage("Description should mention xml convention")
                .that(result)
                .isEqualTo("\"/*xml\" or \"/*\" (Java-comment style), or \"<!--xml\""
                    + " (XML-comment style)");
    }

    /**
     * Verifies the describe expected delimiters properties file case of {@code InlineConfigUtils}.
     * A verify method is not used, as the utility method is called directly and no check runs over
     * a file.
     */
    @Test
    public void testDescribeExpectedDelimitersPropertiesFile() {
        final String result = InlineConfigUtils.describeExpectedDelimiters("Example.properties");

        assertWithMessage("Description should mention properties convention")
                .that(result)
                .isEqualTo("\"/*xml\" or \"/*\" (Java-comment style), or \"#\""
                    + " leading comment block, ending at the first blank line");
    }

    /**
     * Verifies the strip properties comment prefix with hash case of {@code InlineConfigUtils}. A
     * verify method is not used, as the utility method is called directly and no check runs over a
     * file.
     */
    @Test
    public void testStripPropertiesCommentPrefixWithHash() {
        final List<String> result = InlineConfigUtils.stripPropertiesCommentPrefix(
                List.of("#<module name=\"Checker\">", "#</module>"));

        assertWithMessage("Leading hash should be stripped")
                .that(result)
                .containsExactly("<module name=\"Checker\">", "</module>")
                .inOrder();
    }

    /**
     * Verifies the strip properties comment prefix without hash case of {@code InlineConfigUtils}.
     * A verify method is not used, as the utility method is called directly and no check runs over
     * a file.
     */
    @Test
    public void testStripPropertiesCommentPrefixWithoutHash() {
        final List<String> result = InlineConfigUtils.stripPropertiesCommentPrefix(
                List.of("", "not a comment"));

        assertWithMessage("Lines without a leading hash should pass through unchanged")
                .that(result)
                .containsExactly("", "not a comment")
                .inOrder();
    }

    /**
     * Verifies the strip properties comment prefix mixed lines case of {@code InlineConfigUtils}. A
     * verify method is not used, as the utility method is called directly and no check runs over a
     * file.
     */
    @Test
    public void testStripPropertiesCommentPrefixMixedLines() {
        final List<String> result = InlineConfigUtils.stripPropertiesCommentPrefix(
                List.of("#line with hash", "line without hash", "#another hash"));

        assertWithMessage("Mixed lines should be processed correctly")
                .that(result)
                .containsExactly("line with hash", "line without hash", "another hash")
                .inOrder();
    }

    /**
     * Verifies the match delimiter xml marker ignored for non xml extension case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterXmlMarkerIgnoredForNonXmlExtension() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("<!--xml", "content", "-->"), "Example.properties");

        assertWithMessage("XML marker should not match when file extension is not .xml")
                .that(result)
                .isNull();
    }

    /**
     * Verifies the match delimiter properties marker ignored for non properties extension case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testMatchDelimiterPropertiesMarkerIgnoredForNonPropertiesExtension() {
        final MatchedDelimiter result = InlineConfigUtils.matchDelimiter(
                List.of("#<module name=\"Checker\">"), "Example.xml");

        assertWithMessage("Properties marker should not match when file extension"
                + " is not .properties")
                .that(result)
                .isNull();
    }

    /**
     * Verifies the get config end index with null end delimiter case of {@code InlineConfigUtils}.
     * A verify method is not used, as the utility method is called directly and no check runs over
     * a file.
     */
    @Test
    public void testGetConfigEndIndexWithNullEndDelimiter() {
        final int result = InlineConfigUtils.getConfigEndIndex(
                List.of(
                    "#<module name=\"Checker\">",
                    "#  <module name=\"UniqueProperties\"/>",
                    "",
                    "key=value"),
                new MatchedDelimiter(null, true));

        assertWithMessage("Should find end at first blank line")
                .that(result)
                .isEqualTo(2);
    }

    /**
     * Verifies the get config end index with null end delimiter no blank line case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testGetConfigEndIndexWithNullEndDelimiterNoBlankLine() {
        final int result = InlineConfigUtils.getConfigEndIndex(
                List.of(
                    "#<module name=\"Checker\">",
                    "#  <module name=\"UniqueProperties\"/>",
                    "#</module>"),
                new MatchedDelimiter(null, true));

        assertWithMessage("Should find end at end of file when no blank line")
                .that(result)
                .isEqualTo(3);
    }

    /**
     * Verifies the get config end index with explicit end delimiter case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testGetConfigEndIndexWithExplicitEndDelimiter() {
        final int result = InlineConfigUtils.getConfigEndIndex(
                List.of("/*xml", "#<module name=\"Checker\">", "*/", "key=value"),
                new MatchedDelimiter(InlineConfigUtils.JAVA_CONFIG_END, true));

        assertWithMessage("Should find end at explicit delimiter")
                .that(result)
                .isEqualTo(2);
    }

    /**
     * Verifies the get config end index with explicit end delimiter not found case of
     * {@code InlineConfigUtils}. A verify method is not used, as the utility method is called
     * directly and no check runs over a file.
     */
    @Test
    public void testGetConfigEndIndexWithExplicitEndDelimiterNotFound() {
        final int result = InlineConfigUtils.getConfigEndIndex(
                List.of("/*xml", "#<module name=\"Checker\">", "key=value"),
                new MatchedDelimiter(InlineConfigUtils.JAVA_CONFIG_END, true));

        assertWithMessage("Should return -1 when end delimiter not found")
                .that(result)
                .isEqualTo(-1);
    }

}
