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
import static com.puppycrawl.tools.checkstyle.AbstractPathTestSupport.addEndOfLine;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;
import static com.puppycrawl.tools.checkstyle.utils.XpathUtil.getTextAttributeValue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.xpath.AbstractNode;
import com.puppycrawl.tools.checkstyle.xpath.RootNode;
import net.sf.saxon.Configuration;
import net.sf.saxon.lib.EnvironmentVariableResolver;
import net.sf.saxon.lib.Feature;
import net.sf.saxon.sxpath.XPathEvaluator;
import net.sf.saxon.sxpath.XPathExpression;
import net.sf.saxon.trans.XPathException;

public class XpathUtilTest {

    @TempDir
    public File tempFolder;

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(XpathUtil.class))
                .isTrue();
    }

    @Test
    public void testSupportsTextAttribute() {
        assertWithMessage("Should return true for supported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.IDENT)))
                .isTrue();
        assertWithMessage("Should return true for supported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.NUM_INT)))
                .isTrue();
        assertWithMessage("Should return true for supported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.STRING_LITERAL)))
                .isTrue();
        assertWithMessage("Should return true for supported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.CHAR_LITERAL)))
                .isTrue();
        assertWithMessage("Should return true for supported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.NUM_DOUBLE)))
                .isTrue();
        assertWithMessage("Should return false for unsupported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.VARIABLE_DEF)))
                .isFalse();
        assertWithMessage("Should return false for unsupported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.OBJBLOCK)))
                .isFalse();
        assertWithMessage("Should return true for supported token types")
                .that(XpathUtil.supportsTextAttribute(createDetailAST(TokenTypes.LITERAL_CHAR)))
                .isFalse();
    }

    @Test
    public void testGetValue() {
        assertWithMessage("Returned value differs from expected")
            .that(getTextAttributeValue(
                createDetailAST(TokenTypes.STRING_LITERAL, "\"HELLO WORLD\"")))
            .isEqualTo("HELLO WORLD");
        assertWithMessage("Returned value differs from expected")
            .that(getTextAttributeValue(createDetailAST(TokenTypes.NUM_INT, "123")))
            .isEqualTo("123");
        assertWithMessage("Returned value differs from expected")
            .that(getTextAttributeValue(createDetailAST(TokenTypes.IDENT, "HELLO WORLD")))
            .isEqualTo("HELLO WORLD");
        assertWithMessage("Returned value differs from expected")
            .that(getTextAttributeValue(createDetailAST(TokenTypes.STRING_LITERAL, "HELLO WORLD")))
            .isNotEqualTo("HELLO WORLD");
    }

    @Test
    public void testPrintXpathNotComment() throws Exception {
        final String fileContent = "class Test { public void method() {int a = 5;}}";
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File file = new File(tempFolder, uniqueFileName);
        Files.writeString(file.toPath(), fileContent);
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "`--CLASS_DEF -> CLASS_DEF [1:1]",
            "    `--OBJBLOCK -> OBJBLOCK [1:12]",
            "        |--METHOD_DEF -> METHOD_DEF [1:14]",
            "        |   `--SLIST -> { [1:35]",
            "        |       |--VARIABLE_DEF -> VARIABLE_DEF [1:36]",
            "        |       |   |--IDENT -> a [1:40]");
        final String result = XpathUtil.printXpathBranch(
            "//CLASS_DEF//METHOD_DEF//VARIABLE_DEF//IDENT", file);
        assertWithMessage("Branch string is different")
            .that(result)
            .isEqualTo(expected);
    }

    @Test
    public void testPrintXpathComment() throws Exception {
        final String fileContent = "class Test { /* comment */ }";
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File file = new File(tempFolder, uniqueFileName);
        Files.writeString(file.toPath(), fileContent);
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "`--CLASS_DEF -> CLASS_DEF [1:1]",
            "    `--OBJBLOCK -> OBJBLOCK [1:12]",
            "        |--BLOCK_COMMENT_BEGIN -> /* [1:14]");
        final String result = XpathUtil.printXpathBranch(
            "//CLASS_DEF//BLOCK_COMMENT_BEGIN", file);
        assertWithMessage("Branch string is different")
            .that(result)
            .isEqualTo(expected);
    }

    @Test
    public void testPrintXpathTwo() throws Exception {
        final String fileContent = "class Test { public void method() {int a = 5; int b = 5;}}";
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File file = new File(tempFolder, uniqueFileName);
        Files.writeString(file.toPath(), fileContent);
        final String expected = addEndOfLine(
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "`--CLASS_DEF -> CLASS_DEF [1:1]",
            "    `--OBJBLOCK -> OBJBLOCK [1:12]",
            "        |--METHOD_DEF -> METHOD_DEF [1:14]",
            "        |   `--SLIST -> { [1:35]",
            "        |       |--VARIABLE_DEF -> VARIABLE_DEF [1:36]",
            "        |       |   |--IDENT -> a [1:40]",
            "---------",
            "COMPILATION_UNIT -> COMPILATION_UNIT [1:1]",
            "`--CLASS_DEF -> CLASS_DEF [1:1]",
            "    `--OBJBLOCK -> OBJBLOCK [1:12]",
            "        |--METHOD_DEF -> METHOD_DEF [1:14]",
            "        |   `--SLIST -> { [1:35]",
            "        |       |--VARIABLE_DEF -> VARIABLE_DEF [1:47]",
            "        |       |   |--IDENT -> b [1:51]");
        final String result = XpathUtil.printXpathBranch(
            "//CLASS_DEF//METHOD_DEF//VARIABLE_DEF//IDENT", file);
        assertWithMessage("Branch string is different")
            .that(result)
            .isEqualTo(expected);
    }

    @Test
    public void testInvalidXpath() throws IOException {
        final String fileContent = "class Test { public void method() {int a = 5; int b = 5;}}";
        final String uniqueFileName = "junit_" + UUID.randomUUID() + ".java";
        final File file = new File(tempFolder, uniqueFileName);
        Files.writeString(file.toPath(), fileContent);
        final String invalidXpath = "\\//CLASS_DEF"
                + "//METHOD_DEF//VARIABLE_DEF//IDENT";
        final CheckstyleException exc = getExpectedThrowable(CheckstyleException.class, () -> {
            XpathUtil.printXpathBranch(invalidXpath, file);
        });

        final String expectedMessage =
            "Error during evaluation for xpath: " + invalidXpath
                + ", file: " + file.getCanonicalPath();
        assertWithMessage("Exception message is different")
            .that(exc.getMessage())
            .isEqualTo(expectedMessage);
    }

    @Test
    public void testCreateChildren() {
        final DetailAstImpl rootAst = new DetailAstImpl();
        final DetailAstImpl elementAst = new DetailAstImpl();
        rootAst.addChild(elementAst);
        final RootNode rootNode = new RootNode(rootAst);
        final List<AbstractNode> children =
                XpathUtil.createChildren(rootNode, rootNode, elementAst);

        assertWithMessage("Expected one child node")
                .that(children)
                .hasSize(1);
        assertWithMessage("Node depth should be 1")
                .that(children.getFirst().getDepth())
                .isEqualTo(1);
    }

    /**
     * XPath queries must not read files or open connections.
     */
    @Test
    public void testXpathCannotAccessExternalResources() throws IOException {
        final File secret = new File(tempFolder, "secret.txt");
        Files.writeString(secret.toPath(), "CANARY-SECRET");
        final String secretUri = secret.toURI().toString();
        final List<String> queries = List.of(
                "contains(unparsed-text('" + secretUri + "'), 'CANARY')",
                "contains(unparsed-text('http://127.0.0.1:18099/meta'), 'x')",
                "doc('" + secretUri + "')",
                "collection('" + tempFolder.toURI() + "')",
                "json-doc('" + secretUri + "')");
        for (String query : queries) {
            final XPathException exc = getExpectedThrowable(XPathException.class, () -> {
                evaluateXpath(query);
            });
            assertWithMessage("External access should be blocked for query: " + query)
                    .that(exc.getMessage())
                    .containsMatch("prohibited|disallowed");
        }
    }

    /**
     * XPath queries must not read files through parse-xml external entities.
     */
    @Test
    public void testXpathParseXmlCannotAccessExternalEntities()
            throws IOException, XPathException {
        final File secret = new File(tempFolder, "secret.txt");
        Files.writeString(secret.toPath(), "CANARY-SECRET");
        final String query = "contains(parse-xml('<!DOCTYPE x [<!ENTITY e SYSTEM \""
                + secret.toURI() + "\">]><x>&e;</x>'), 'CANARY')";
        final XPathException exc = getExpectedThrowable(XPathException.class, () -> {
            evaluateXpath(query);
        });
        assertWithMessage("External entity access should be blocked for query: " + query)
                .that(exc.getMessage())
                .containsMatch("prohibited|disallowed");
        assertWithMessage("Plain parse-xml should still work")
                .that(evaluateXpath("string(parse-xml('<x>abc</x>'))"))
                .containsExactly("abc");
    }

    /**
     * A reused configuration must keep blocking external entities in parse-xml
     * even after a plain parse-xml call ran on it first. MatchXpathCheck and
     * XpathFilterElement reuse one configuration across nodes and files, and
     * Saxon pools the XML parser, so the restriction must survive parser reuse.
     */
    @Test
    public void testXpathParseXmlReusedConfigurationCannotAccessExternalEntities()
            throws IOException, XPathException {
        final File secret = new File(tempFolder, "secret.txt");
        Files.writeString(secret.toPath(), "CANARY-SECRET");
        final Configuration configuration = XpathUtil.createSecureConfiguration();
        assertWithMessage("Plain parse-xml should work on a fresh configuration")
                .that(evaluateXpath(configuration, "string(parse-xml('<x>abc</x>'))"))
                .containsExactly("abc");
        final String query = "contains(parse-xml('<!DOCTYPE x [<!ENTITY e SYSTEM \""
                + secret.toURI() + "\">]><x>&e;</x>'), 'CANARY')";
        final XPathException exc = getExpectedThrowable(XPathException.class, () -> {
            evaluateXpath(configuration, query);
        });
        assertWithMessage("External entity access should stay blocked after parser reuse")
                .that(exc.getMessage())
                .containsMatch("prohibited|disallowed");
        assertWithMessage("Plain parse-xml should still work after the blocked call")
                .that(evaluateXpath(configuration, "string(parse-xml('<x>abc</x>'))"))
                .containsExactly("abc");
    }

    /**
     * XPath queries must not expose environment variables.
     */
    @Test
    public void testXpathCannotAccessEnvironmentVariables() throws XPathException {
        assertWithMessage("Environment variable should not be visible")
                .that(evaluateXpath("environment-variable('HOME')"))
                .containsExactly("");
        assertWithMessage("No environment variables should be listed")
                .that(evaluateXpath("count(available-environment-variables())"))
                .containsExactly("0");
        final EnvironmentVariableResolver resolver =
                XpathUtil.createSecureConfiguration()
                        .getConfigurationProperty(Feature.ENVIRONMENT_VARIABLE_RESOLVER);
        assertWithMessage("Resolver should return no value")
                .that(resolver.getEnvironmentVariable("HOME"))
                .isNull();
        assertWithMessage("Resolver should list no variables")
                .that(resolver.getAvailableEnvironmentVariables())
                .isEmpty();
    }

    /**
     * Normal XPath functions must keep working with the restricted configuration.
     */
    @Test
    public void testXpathNormalFunctionsStillWork() throws XPathException {
        assertWithMessage("Normal XPath functions should still work")
                .that(evaluateXpath("upper-case('abc')"))
                .containsExactly("ABC");
    }

    private static List<String> evaluateXpath(String query) throws XPathException {
        return evaluateXpath(XpathUtil.createSecureConfiguration(), query);
    }

    private static List<String> evaluateXpath(Configuration configuration, String query)
            throws XPathException {
        final XPathEvaluator evaluator = new XPathEvaluator(configuration);
        final XPathExpression expression = evaluator.createExpression(query);
        return expression.evaluate(expression.createDynamicContext(null)).stream()
                .map(Object::toString)
                .toList();
    }

    private static DetailAST createDetailAST(int type) {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(type);
        return detailAST;
    }

    private static DetailAST createDetailAST(int type, String text) {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(type);
        detailAST.setText(text);
        return detailAST;
    }

}
