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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.sf.saxon.om.NamespaceUri;
import net.sf.saxon.om.SequenceIterator;

public class AttributeNodeTest {

    private static AttributeNode attributeNode;

    @BeforeEach
    public void init() {
        attributeNode = new AttributeNode("name", "value");
    }

    /**
     * Verifies the namespace uri value of the attribute node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetNamespaceUri() {
        assertWithMessage("Attribute node should have default namespace URI")
            .that(attributeNode.getNamespaceUri())
            .isEqualTo(NamespaceUri.NULL);
    }

    /**
     * Verifies the uri value of the attribute node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetUri() {
        assertWithMessage("Attribute node should have blank URI")
            .that(attributeNode.getURI())
            .isEqualTo("");
    }

    /**
     * Verifies the compare order behavior of the attribute node. A verify method is not used, as
     * the node is used directly and no check runs over a file.
     */
    @Test
    public void testCompareOrder() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    attributeNode.compareOrder(null);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the depth value of the attribute node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetDepth() {
        final UnsupportedOperationException exception =
            getExpectedThrowable(UnsupportedOperationException.class, attributeNode::getDepth);
        assertWithMessage("Invalid exception message")
            .that(exception)
            .hasMessageThat()
                .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies whether the attribute node has child nodes. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testHasChildNodes() {
        assertWithMessage("Attribute node shouldn't have children")
            .that(attributeNode.hasChildNodes())
            .isFalse();
    }

    /**
     * Verifies the attribute value value of the attribute node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetAttributeValue() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, () -> {
                    attributeNode.getAttributeValue(NamespaceUri.NULL, "");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the children value of the attribute node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetChildren() {
        final UnsupportedOperationException exception =
            getExpectedThrowable(UnsupportedOperationException.class, attributeNode::getChildren);
        assertWithMessage("Invalid exception message")
            .that(exception)
            .hasMessageThat()
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the parent value of the attribute node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetParent() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, attributeNode::getParent);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the root value of the attribute node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     */
    @Test
    public void testGetRoot() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class, attributeNode::getRoot);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the string value value of the attribute node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetStringValue() {
        assertWithMessage("Invalid string value")
            .that(attributeNode.getStringValue())
            .isEqualTo("value");
    }

    /**
     * Verifies the iteration over the child axis of the attribute node. A verify method is not
     * used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIterateChildAxis() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        () -> callIterateChildAxis(attributeNode));
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the iteration over the following sibling axis of the attribute node. A verify method
     * is not used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIterateFollowingSiblingAxis() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        () -> callIterateFollowingSiblingAxis(attributeNode));
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the iteration over the preceding sibling axis of the attribute node. A verify method
     * is not used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIteratePrecedingSiblingAxis() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        () -> callIteratePrecedingSiblingAxis(attributeNode));
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    private static void callIterateChildAxis(AttributeNode node) {
        try (SequenceIterator ignored = node.iterateChildAxis(null)) {
            assertWithMessage("Exception is expected")
                    .that(ignored)
                    .isNotNull();
        }
    }

    private static void callIterateFollowingSiblingAxis(AttributeNode node) {
        try (SequenceIterator ignored = node.iterateFollowingSiblingAxis(null)) {
            assertWithMessage("Exception is expected")
                    .that(ignored)
                    .isNotNull();
        }
    }

    private static void callIteratePrecedingSiblingAxis(AttributeNode node) {
        try (SequenceIterator ignored = node.iteratePrecedingSiblingAxis(null)) {
            assertWithMessage("Exception is expected")
                    .that(ignored)
                    .isNotNull();
        }
    }

    /**
     * Verifies the line number value of the attribute node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetLineNumber() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        attributeNode::getLineNumber);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the column number value of the attribute node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetColumnNumber() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        attributeNode::getColumnNumber);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the token type value of the attribute node. A verify method is not used, as the node
     * is used directly and no check runs over a file.
     */
    @Test
    public void testGetTokenType() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        attributeNode::getTokenType);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the underlying node value of the attribute node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetUnderlyingNode() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        attributeNode::getUnderlyingNode);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

    /**
     * Verifies the all namespaces value of the attribute node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetAllNamespaces() {
        final UnsupportedOperationException exc =
                getExpectedThrowable(UnsupportedOperationException.class,
                        attributeNode::getAllNamespaces);
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Operation is not supported");
    }

}
