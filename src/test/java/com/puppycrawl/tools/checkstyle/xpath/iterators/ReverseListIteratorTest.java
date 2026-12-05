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

package com.puppycrawl.tools.checkstyle.xpath.iterators;

import static com.google.common.truth.Truth.assertWithMessage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.xpath.AbstractNode;
import net.sf.saxon.om.GNode;
import net.sf.saxon.om.NamespaceUri;
import net.sf.saxon.om.NodeInfo;
import net.sf.saxon.om.SequenceIterator;
import net.sf.saxon.pattern.nodetest.NodePredicate;

public class ReverseListIteratorTest {

    /**
     * Verifies that the list is iterated from its end. A verify method is not used, as the iterator
     * is used directly and no check runs over a file.
     */
    @Test
    public void testCorrectOrder() {
        final List<AbstractNode> nodes = Arrays.asList(new TestNode(), new TestNode(),
                new TestNode());

        try (ReverseListIterator iterator = new ReverseListIterator(nodes)) {
            for (int index = nodes.size() - 1; index >= 0; index--) {
                assertWithMessage("Invalid node")
                        .that(iterator.next())
                        .isEqualTo(nodes.get(index));
            }
            assertWithMessage("Node should be null")
                    .that(iterator.next())
                    .isNull();
        }
    }

    /**
     * Verifies that a null list returns no node. A verify method is not used, as the iterator is
     * used directly and no check runs over a file.
     */
    @Test
    public void testNullList() {
        try (ReverseListIterator iterator = new ReverseListIterator(null)) {
            assertWithMessage("Node should be null")
                    .that(iterator.next())
                    .isNull();
        }
    }

    private static final class TestNode extends AbstractNode {

        private TestNode() {
            super(null);
        }

        @Override
        public int getTokenType() {
            return 0;
        }

        @Override
        public DetailAST getUnderlyingNode() {
            return null;
        }

        @Override
        public int getDepth() {
            return 0;
        }

        @Override
        protected List<AbstractNode> createChildren() {
            return new ArrayList<>();
        }

        @Override
        public int getNodeKind() {
            return 0;
        }

        @Override
        public int compareOrder(GNode other) {
            return 0;
        }

        @Override
        public String getLocalPart() {
            return null;
        }

        @Override
        public NodeInfo getParent() {
            return null;
        }

        @Override
        public String getAttributeValue(NamespaceUri uri, String local) {
            return null;
        }

        @Override
        public NodeInfo getRoot() {
            return null;
        }

        @Override
        public boolean hasChildNodes() {
            return false;
        }

        @Override
        public SequenceIterator iterateChildAxis(NodePredicate predicate) {
            return null;
        }

        @Override
        public SequenceIterator iterateFollowingSiblingAxis(NodePredicate predicate) {
            return null;
        }

        @Override
        public SequenceIterator iteratePrecedingSiblingAxis(NodePredicate predicate) {
            return null;
        }

    }

}
