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

package com.puppycrawl.tools.checkstyle.xpath;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.utils.XpathUtil.getXpathItems;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractPathTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import net.sf.saxon.om.NamespaceUri;
import net.sf.saxon.om.NodeInfo;
import net.sf.saxon.om.SequenceIterator;
import net.sf.saxon.pattern.nodetest.NodePredicate;
import net.sf.saxon.tree.iter.EmptyIterator;
import net.sf.saxon.type.Untyped;

public class RootNodeTest extends AbstractPathTestSupport {

    private static RootNode rootNode;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/xpath/xpathmapper";
    }

    @BeforeEach
    public void init() throws Exception {
        final File file = new File(getPath("InputXpathMapperAst.java"));
        final DetailAST rootAst = JavaParser.parseFile(file, JavaParser.Options.WITHOUT_COMMENTS);
        rootNode = new RootNode(rootAst);
    }

    /**
     * Verifies the compare order behavior of the root node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testCompareOrder() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    rootNode.compareOrder(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the xpath behavior of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testXpath() throws Exception {
        final String xpath = "/";
        final List<NodeInfo> nodes = getXpathItems(xpath, rootNode);
        assertWithMessage("Invalid number of nodes")
            .that(nodes)
            .hasSize(1);
        final NodeInfo firstNode = nodes.getFirst();
        assertWithMessage("Should return true, because selected node is RootNode")
                .that(firstNode)
                .isInstanceOf(RootNode.class);
        assertWithMessage("Result node should have same reference as expected")
            .that(rootNode)
            .isEqualTo(firstNode);
    }

    /**
     * Verifies the depth value of the root node. A verify method is not used, as the node is used
     * directly and no check runs over a file.
     */
    @Test
    public void testGetDepth() {
        assertWithMessage("Root node depth should be 0")
                .that(rootNode.getDepth())
                .isEqualTo(0);
    }

    /**
     * Verifies the token type value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetTokenType() {
        assertWithMessage("Invalid token type")
            .that(rootNode.getTokenType())
            .isEqualTo(TokenTypes.COMPILATION_UNIT);
    }

    /**
     * Verifies the line number value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetLineNumber() {
        assertWithMessage("Invalid line number")
            .that(rootNode.getLineNumber())
            .isEqualTo(1);
    }

    /**
     * Verifies the column number value of the root node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetColumnNumber() {
        assertWithMessage("Invalid column number")
            .that(rootNode.getColumnNumber())
            .isEqualTo(0);
    }

    /**
     * Verifies the non real get column number behavior of the root node. A verify method is not
     * used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testNonRealGetColumnNumber() {
        final DetailAstImpl nonRealNode = new DetailAstImpl();
        nonRealNode.setType(TokenTypes.PACKAGE_DEF);
        nonRealNode.setLineNo(555);
        nonRealNode.setColumnNo(888);

        final RootNode nonRealRootNode = new RootNode(nonRealNode);
        assertWithMessage("Invalid column number")
            .that(nonRealRootNode.getColumnNumber())
            .isEqualTo(888);
    }

    /**
     * Verifies the local part value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetLocalPart() {
        assertWithMessage("Invalid local part")
            .that(rootNode.getLocalPart())
            .isEqualTo("ROOT");
    }

    /**
     * Verifies the iterate behavior of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testIterate() {
        assertEmptyIterator(rootNode.iterateAncestorAxis(null));
        assertEmptyIterator(rootNode.iterateFollowingAxis(null));
        assertEmptyIterator(rootNode.iterateFollowingSiblingAxis(null));
        assertEmptyIterator(rootNode.iteratePrecedingAxis(null));
        assertEmptyIterator(rootNode.iteratePrecedingSiblingAxis(null));
        assertEmptyIterator(rootNode.iterateParentAxis(null));
    }

    /**
     * Verifies the iteration over the with rejecting predicate of the root node. A verify method is
     * not used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIterateWithRejectingPredicate() {
        final NodePredicate rejectAll = node -> false;
        assertEmptyIterator(rootNode.iterateSelfAxis(rejectAll));
        assertEmptyIterator(rootNode.iterateAncestorOrSelfAxis(rejectAll));
        assertEmptyIterator(rootNode.iterateDescendantOrSelfAxis(rejectAll));
    }

    /**
     * Verifies the root with null detail ast behavior of the root node. A verify method is not
     * used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testRootWithNullDetailAst() {
        final RootNode emptyRootNode = new RootNode(null);
        assertWithMessage("Empty node should not have children")
                .that(emptyRootNode.hasChildNodes())
                .isFalse();

        assertSameEmptyIterator(emptyRootNode.iterateDescendantAxis(null));
        assertSameEmptyIterator(emptyRootNode.iterateChildAxis(null));
    }

    private static void assertEmptyIterator(SequenceIterator iterator) {
        try (SequenceIterator closeable = iterator) {
            assertWithMessage("Result iterator should be empty")
                .that(closeable.next())
                .isNull();
        }
    }

    private static void assertSameEmptyIterator(SequenceIterator iterator) {
        try (SequenceIterator closeable = iterator) {
            assertWithMessage("Childless root should return the shared empty iterator")
                .that(closeable)
                .isSameInstanceAs(EmptyIterator.getInstance());
        }
    }

    /**
     * Verifies the string value value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetStringValue() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::getStringValue);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the attribute value value of the root node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetAttributeValue() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    rootNode.getAttributeValue(NamespaceUri.NULL, "");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the declared namespaces value of the root node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetDeclaredNamespaces() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    rootNode.getDeclaredNamespaces(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the id flag of the root node. A verify method is not used, as the node is used
     * directly and no check runs over a file.
     */
    @Test
    public void testIsId() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::isId);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the ID reference flag of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testIsIdref() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::isIdref);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the nilled flag of the root node. A verify method is not used, as the node is used
     * directly and no check runs over a file.
     */
    @Test
    public void testIsNilled() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::isNilled);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the streamed flag of the root node. A verify method is not used, as the node is used
     * directly and no check runs over a file.
     */
    @Test
    public void testIsStreamed() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::isStreamed);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the configuration value of the root node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetConfiguration() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        rootNode::getConfiguration);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the set system id behavior of the root node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testSetSystemId() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    rootNode.setSystemId("1");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the system id value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetSystemId() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::getSystemId);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the public id value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetPublicId() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::getPublicId);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the base uri behavior of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testBaseUri() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::getBaseURI);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the save location behavior of the root node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testSaveLocation() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::saveLocation);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the string value cs value of the root node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetStringValueCs() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        rootNode::getUnicodeStringValue);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the fingerprint behavior of the root node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testFingerprint() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::getFingerprint);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the display name value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetDisplayName() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::getDisplayName);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the prefix value of the root node. A verify method is not used, as the node is used
     * directly and no check runs over a file.
     */
    @Test
    public void testGetPrefix() {
        assertWithMessage("Invalid prefix")
                .that(rootNode.getPrefix())
                .isEmpty();
    }

    /**
     * Verifies the schema type value of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetSchemaType() {
        assertWithMessage("Invalid schema type")
            .that(rootNode.getSchemaType())
            .isEqualTo(Untyped.getInstance());
    }

    /**
     * Verifies the iteration over the attribute axis of the root node. A verify method is not used,
     * as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIterateAttributeAxis() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    try (SequenceIterator iterator = rootNode.iterateAttributeAxis(null)) {
                        iterator.next();
                    }
                });
        assertWithMessage("Invalid exception message")
                .that(exc.getMessage())
                .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the atomize behavior of the root node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testAtomize() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, rootNode::atomize);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the generate id behavior of the root node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGenerateId() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    rootNode.generateId(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the copy behavior of the root node. A verify method is not used, as the node is used
     * directly and no check runs over a file.
     */
    @Test
    public void testCopy() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    rootNode.copy(null, -1, null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the all namespaces value of the root node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetAllNamespaces() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        rootNode::getAllNamespaces);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the same node info behavior of the root node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testSameNodeInfo() {
        assertWithMessage("Should return true, because object is being compared to itself")
                .that(rootNode.isSameNodeInfo(rootNode))
                .isTrue();
        assertWithMessage("Should return false, because object does not equal null")
                .that(rootNode.isSameNodeInfo(null))
                .isFalse();
    }

}
