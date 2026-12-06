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
import com.puppycrawl.tools.checkstyle.xpath.iterators.DescendantIterator;
import net.sf.saxon.om.NodeInfo;
import net.sf.saxon.om.SequenceIterator;
import net.sf.saxon.tree.iter.ArrayIterator;
import net.sf.saxon.tree.iter.EmptyIterator;

public class ElementNodeTest extends AbstractPathTestSupport {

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
     * Verifies the parent child ordering behavior of the element node. A verify method is not used,
     * as the node is used directly and no check runs over a file.
     */
    @Test
    public void testParentChildOrdering() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.VARIABLE_DEF);

        final DetailAstImpl parentAST = new DetailAstImpl();
        parentAST.setFirstChild(detailAST);
        parentAST.setType(TokenTypes.METHOD_DEF);

        final AbstractNode parentNode = new ElementNode(rootNode, rootNode, parentAST, 1, 0);
        final AbstractNode childNode = new ElementNode(rootNode, parentNode, detailAST, 2, 0);
        assertWithMessage("Incorrect ordering value")
            .that(parentNode.compareOrder(childNode))
            .isEqualTo(-1);
        assertWithMessage("Incorrect ordering value")
            .that(childNode.compareOrder(parentNode))
            .isEqualTo(1);
    }

    /**
     * Verifies the siblings ordering behavior of the element node. A verify method is not used, as
     * the node is used directly and no check runs over a file.
     */
    @Test
    public void testSiblingsOrdering() {
        final DetailAstImpl detailAst1 = new DetailAstImpl();
        detailAst1.setType(TokenTypes.VARIABLE_DEF);

        final DetailAstImpl detailAst2 = new DetailAstImpl();
        detailAst2.setType(TokenTypes.NUM_INT);

        final DetailAstImpl parentAST = new DetailAstImpl();
        parentAST.setType(TokenTypes.METHOD_DEF);
        parentAST.addChild(detailAst1);
        parentAST.addChild(detailAst2);

        final AbstractNode parentNode = new ElementNode(rootNode, rootNode, parentAST, 1, 0);
        final List<AbstractNode> children = parentNode.getChildren();

        assertWithMessage("Incorrect ordering value")
            .that(children.getFirst().compareOrder(children.get(1)))
            .isEqualTo(-1);
        assertWithMessage("Incorrect ordering value")
            .that(children.get(1).compareOrder(children.getFirst()))
            .isEqualTo(1);
    }

    /**
     * Verifies the compare order wrong instance behavior of the element node. A verify method is
     * not used, as the node is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testCompareOrderWrongInstance() throws Exception {
        final String xpath = "//OBJBLOCK";
        final List<NodeInfo> nodes = getXpathItems(xpath, rootNode);
        final int result = nodes.getFirst().compareOrder(null);
        assertWithMessage("Expected result wrong")
            .that(result)
            .isEqualTo(0);
    }

    /**
     * Verifies the parent value of the element node. A verify method is not used, as the node is
     * used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testGetParent() throws Exception {
        final String xpath = "//OBJBLOCK";
        final List<NodeInfo> nodes = getXpathItems(xpath, rootNode);
        assertWithMessage("Invalid number of nodes")
            .that(nodes)
            .hasSize(1);
        final AbstractNode parent = (AbstractNode) nodes.getFirst().getParent();
        assertWithMessage("Invalid token type")
            .that(parent.getTokenType())
            .isEqualTo(TokenTypes.CLASS_DEF);
    }

    /**
     * Verifies the root of element node behavior of the element node. A verify method is not used,
     * as the node is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testRootOfElementNode() throws Exception {
        final String xpath = "//OBJBLOCK";
        final List<NodeInfo> nodes = getXpathItems(xpath, rootNode);
        assertWithMessage("Invalid number of nodes")
            .that(nodes)
            .hasSize(1);
        final AbstractNode root = (AbstractNode) nodes.getFirst().getRoot();
        assertWithMessage("Invalid token type")
            .that(root.getTokenType())
            .isEqualTo(TokenTypes.COMPILATION_UNIT);
        assertWithMessage("Should return true, because selected node is RootNode")
                .that(root)
                .isInstanceOf(RootNode.class);
    }

    /**
     * Verifies the node by value num int value of the element node. A verify method is not used, as
     * the node is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testGetNodeByValueNumInt() throws Exception {
        final String xPath = "//NUM_INT[@text = 123]";
        final List<NodeInfo> nodes = getXpathItems(xPath, rootNode);
        assertWithMessage("Invalid number of nodes")
            .that(nodes)
            .hasSize(1);
        final int tokenType = ((AbstractNode) nodes.getFirst()).getTokenType();
        assertWithMessage("Invalid token type")
            .that(tokenType)
            .isEqualTo(TokenTypes.NUM_INT);
    }

    /**
     * Verifies the node by value string literal value of the element node. A verify method is not
     * used, as the node is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testGetNodeByValueStringLiteral() throws Exception {
        final String xPath = "//STRING_LITERAL[@text = 'HelloWorld']";
        final List<NodeInfo> nodes = getXpathItems(xPath, rootNode);
        assertWithMessage("Invalid number of nodes")
            .that(nodes)
            .hasSize(2);
        final int tokenType = ((AbstractNode) nodes.getFirst()).getTokenType();
        assertWithMessage("Invalid token type")
            .that(tokenType)
            .isEqualTo(TokenTypes.STRING_LITERAL);
    }

    /**
     * Verifies the node by value with same token text value of the element node. A verify method is
     * not used, as the node is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testGetNodeByValueWithSameTokenText() throws Exception {
        final String xPath = "//MODIFIERS[@text = 'MODIFIERS']";
        final List<NodeInfo> nodes = getXpathItems(xPath, rootNode);
        assertWithMessage("Invalid number of nodes")
            .that(nodes)
            .hasSize(0);
    }

    /**
     * Verifies the attribute value value of the element node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetAttributeValue() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.IDENT);
        detailAST.setText("HelloWorld");

        final ElementNode elementNode = new ElementNode(rootNode, rootNode, detailAST, 1, 0);

        assertWithMessage("Invalid text attribute")
            .that(elementNode.getAttributeValue(null, "text"))
            .isEqualTo("HelloWorld");
    }

    /**
     * Verifies the attribute cached value of the element node. A verify method is not used, as the
     * node is used directly and no check runs over a file.
     */
    @Test
    public void testGetAttributeCached() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.IDENT);
        detailAST.setText("HelloWorld");

        final ElementNode elementNode = new ElementNode(rootNode, rootNode, detailAST, 1, 0);
        try (SequenceIterator first = elementNode.iterateAttributeAxis(null);
             SequenceIterator second = elementNode.iterateAttributeAxis(null)) {
            assertWithMessage("Expected same attribute node")
                .that(second.next())
                .isSameInstanceAs(first.next());
        }
    }

    /**
     * Verifies the attribute value no attribute value of the element node. A verify method is not
     * used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testGetAttributeValueNoAttribute() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.CLASS_DEF);
        detailAST.setText("HelloWorld");

        final ElementNode elementNode = new ElementNode(rootNode, rootNode, detailAST, 1, 0);

        assertWithMessage("Must be null")
            .that(elementNode.getAttributeValue(null, "text"))
            .isNull();
    }

    /**
     * Verifies the attribute value wrong attribute value of the element node. A verify method is
     * not used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testGetAttributeValueWrongAttribute() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.IDENT);
        detailAST.setText("HelloWorld");

        final ElementNode elementNode = new ElementNode(rootNode, rootNode, detailAST, 1, 0);

        assertWithMessage("Must be null")
            .that(elementNode.getAttributeValue(null, "testAttribute"))
            .isNull();
    }

    /**
     * Verifies the iteration over the axis empty children of the element node. A verify method is
     * not used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIterateAxisEmptyChildren() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.METHOD_DEF);
        final ElementNode elementNode = new ElementNode(rootNode, rootNode, detailAST, 1, 0);
        try (SequenceIterator iterator = elementNode.iterateChildAxis(null)) {
            assertWithMessage("Invalid iterator")
                    .that(iterator)
                    .isInstanceOf(EmptyIterator.class);
        }
        try (SequenceIterator iterator = elementNode.iterateDescendantAxis(null)) {
            assertWithMessage("Invalid iterator")
                    .that(iterator)
                    .isInstanceOf(EmptyIterator.class);
        }
    }

    /**
     * Verifies the iteration over the axis with children of the element node. A verify method is
     * not used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIterateAxisWithChildren() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.METHOD_DEF);
        final DetailAstImpl childAst = new DetailAstImpl();
        childAst.setType(TokenTypes.VARIABLE_DEF);
        detailAST.addChild(childAst);
        final ElementNode elementNode = new ElementNode(rootNode, rootNode, detailAST, 1, 0);
        try (SequenceIterator iterator = elementNode.iterateChildAxis(null)) {
            assertWithMessage("Invalid iterator")
                    .that(iterator)
                    .isInstanceOf(ArrayIterator.OfNodes.class);
        }
        try (SequenceIterator iterator = elementNode.iterateDescendantAxis(null)) {
            assertWithMessage("Invalid iterator")
                    .that(iterator)
                    .isInstanceOf(DescendantIterator.class);
        }
    }

    /**
     * Verifies the iteration over the axis with no siblings of the element node. A verify method is
     * not used, as the node is used directly and no check runs over a file.
     */
    @Test
    public void testIterateAxisWithNoSiblings() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.VARIABLE_DEF);

        final DetailAstImpl parentAST = new DetailAstImpl();
        parentAST.setFirstChild(detailAST);
        parentAST.setType(TokenTypes.METHOD_DEF);
        final AbstractNode parentNode = new ElementNode(rootNode, rootNode, parentAST, 1, 0);

        final AbstractNode elementNode = parentNode.getChildren().getFirst();
        try (SequenceIterator iterator = elementNode.iterateFollowingSiblingAxis(null)) {
            assertWithMessage("Invalid iterator")
                    .that(iterator)
                    .isInstanceOf(EmptyIterator.class);
        }
        try (SequenceIterator iterator = elementNode.iteratePrecedingSiblingAxis(null)) {
            assertWithMessage("Invalid iterator")
                    .that(iterator)
                    .isInstanceOf(EmptyIterator.class);
        }
    }

}
