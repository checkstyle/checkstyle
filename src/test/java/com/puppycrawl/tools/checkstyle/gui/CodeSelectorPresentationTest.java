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

package com.puppycrawl.tools.checkstyle.gui;

import static com.google.common.truth.Truth.assertWithMessage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.collect.ImmutableList;
import com.puppycrawl.tools.checkstyle.AbstractPathTestSupport;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.DetailNode;
import com.puppycrawl.tools.checkstyle.gui.MainFrameModel.ParseMode;

public class CodeSelectorPresentationTest extends AbstractPathTestSupport {

    private MainFrameModel model;

    private DetailAST tree;

    private ImmutableList<Integer> linesToPosition;

    @BeforeEach
    public void loadFile() throws Exception {
        model = new MainFrameModel();
        model.setParseMode(ParseMode.JAVA_WITH_JAVADOC_AND_COMMENTS);
        model.openFile(new File(getPath("InputCodeSelectorPresentation.java")));
        tree = ((DetailAST) model.getParseTreeTableModel().getRoot())
                .getFirstChild().getNextSibling();
        linesToPosition = ImmutableList.copyOf(convertLinesToPosition(model.getLinesToPosition()));
    }

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/gui/codeselectorpresentation";
    }

    /**
     * Converts lineToPosition from multi-character to one-character line separator
     * needs to support cross-platform line separators.
     *
     * @param systemLinesToPosition lines to position mapping for current system
     * @return lines to position mapping with one character line separator
     */
    private static List<Integer> convertLinesToPosition(List<Integer> systemLinesToPosition) {
        final List<Integer> convertedLinesToPosition = new ArrayList<>();
        final int lineSeparationCorrection = System.lineSeparator().length() - 1;
        convertedLinesToPosition.addFirst(systemLinesToPosition.getFirst());
        for (int index = 1; index < systemLinesToPosition.size(); index++) {
            convertedLinesToPosition.add(index,
                    systemLinesToPosition.get(index) - lineSeparationCorrection * (index - 1));
        }
        return convertedLinesToPosition;
    }

    /**
     * Verifies the selection positions for a node of the Java tree. A verify method is not used, as
     * this tests the GUI classes directly and no check runs over a file.
     */
    @Test
    public void testDetailASTSelection() {
        final CodeSelectorPresentation selector = new CodeSelectorPresentation(tree,
                linesToPosition);
        selector.findSelectionPositions();
        assertWithMessage("Invalid selection start")
                .that(selector.getSelectionStart())
                .isEqualTo(94);
        assertWithMessage("Invalid selection end")
                .that(selector.getSelectionEnd())
                .isEqualTo(279);
    }

    /**
     * Verifies the selection positions for a leaf node of the Java tree. A verify method is not
     * used, as this tests the GUI classes directly and no check runs over a file.
     */
    @Test
    public void testDetailASTLeafSelection() {
        final DetailAST leaf = tree.getLastChild().getFirstChild();
        final CodeSelectorPresentation selector = new CodeSelectorPresentation(leaf,
                linesToPosition);
        selector.findSelectionPositions();
        assertWithMessage("Invalid selection start")
                .that(selector.getSelectionStart())
                .isEqualTo(130);
        assertWithMessage("Invalid selection end")
                .that(selector.getSelectionEnd())
                .isEqualTo(131);
    }

    /**
     * Checks that an AST node without source text produces a zero-length GUI selection.
     * The test asserts the selection offsets directly because the {@code verify} methods
     * only compare audit events.
     */
    @Test
    public void testDetailAstNoSelection() {
        final DetailAST leaf = tree.getFirstChild();
        final CodeSelectorPresentation selector = new CodeSelectorPresentation(leaf,
                linesToPosition);
        selector.findSelectionPositions();
        assertWithMessage("Invalid selection start")
                .that(selector.getSelectionStart())
                .isEqualTo(94);
        assertWithMessage("Invalid selection end")
                .that(selector.getSelectionEnd())
                .isEqualTo(94);
    }

    /**
     * Verifies the selection positions for a node of the Javadoc tree. A verify method is not used,
     * as this tests the GUI classes directly and no check runs over a file.
     */
    @Test
    public void testDetailNodeSelection() {
        final DetailNode javadoc = (DetailNode) model.getParseTreeTableModel()
                .getChild(tree.getFirstChild().getNextSibling().getFirstChild(), 0);
        final CodeSelectorPresentation selector = new CodeSelectorPresentation(javadoc,
                linesToPosition);
        selector.findSelectionPositions();
        assertWithMessage("Invalid selection start")
                .that(selector.getSelectionStart())
                .isEqualTo(74);
        assertWithMessage("Invalid selection end")
                .that(selector.getSelectionEnd())
                .isEqualTo(91);
    }

    /**
     * Verifies the selection positions for a leaf node of the Javadoc tree. A verify method is not
     * used, as this tests the GUI classes directly and no check runs over a file.
     */
    @Test
    public void testDetailNodeLeafSelection() {
        final DetailNode javadoc = (DetailNode) model.getParseTreeTableModel()
                .getChild(tree.getFirstChild().getNextSibling().getFirstChild(), 0);
        DetailNode javadocLeaf = null;
        DetailNode node = javadoc.getFirstChild();
        for (int index = 0; node != null; index++, node = node.getNextSibling()) {
            if (index == 2) {
                javadocLeaf = node;
                break;
            }
        }
        final CodeSelectorPresentation selector = new CodeSelectorPresentation(javadocLeaf,
                linesToPosition);
        selector.findSelectionPositions();
        assertWithMessage("Invalid selection start")
                .that(selector.getSelectionStart())
                .isEqualTo(76);
        assertWithMessage("Invalid selection end")
                .that(selector.getSelectionEnd())
                .isEqualTo(90);
    }

}
