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

package com.puppycrawl.tools.checkstyle.checks.indentation;

import java.util.Arrays;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CheckUtil;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * <div>
 * Checks continuation-line alignment in expressions according to the
 * <a href="https://checkstyle.org/styleguides/openjdk-java-style-v6/openjdk-styleguide.html#wrapping-lines">
 * OpenJDK Java Style Guide</a>.
 * </div>
 *
 * <p>
 * A continuation may use eight additional columns relative to the expression's first line,
 * the previous code line, or the start of the wrapped expression. It may also align with a
 * preceding argument or method call in a chain. Sibling alignment must stand out from the
 * indentation of the surrounding block. Tabs are expanded using {@code tabWidth}.
 * </p>
 *
 * <p>
 * This check complements {@code Indentation}; it does not check block indentation, declaration
 * wrapping, or closing delimiters. The guide's exception for logical argument grouping is
 * subjective, so this check validates columns without inferring semantic groups.
 * </p>
 *
 * @since 14.7.0
 */
@StatelessCheck
public class OpenjdkLineWrappingCheck extends AbstractCheck {

    /** Message key for a continuation with an incorrect column. */
    public static final String MSG_ERROR_MULTI = "indentation.error.multi";

    /** OpenJDK continuation indentation. */
    private static final int WRAPPING_OFFSET = 8;

    /** OpenJDK block indentation. */
    private static final int BLOCK_OFFSET = 4;

    /** Binary and ternary operators whose left operand can anchor a continuation. */
    private static final Set<Integer> OPERATORS = Set.of(
        TokenTypes.PLUS, TokenTypes.MINUS, TokenTypes.STAR, TokenTypes.DIV, TokenTypes.MOD,
        TokenTypes.LAND, TokenTypes.LOR, TokenTypes.BAND, TokenTypes.BOR, TokenTypes.BXOR,
        TokenTypes.EQUAL, TokenTypes.NOT_EQUAL, TokenTypes.LT, TokenTypes.LE,
        TokenTypes.GT, TokenTypes.GE, TokenTypes.SL, TokenTypes.SR, TokenTypes.BSR,
        TokenTypes.QUESTION, TokenTypes.LITERAL_INSTANCEOF);

    /** Creates a new {@code OpenjdkLineWrappingCheck} instance. */
    public OpenjdkLineWrappingCheck() {
        // no code by default
    }

    @Override
    public int[] getDefaultTokens() {
        return getRequiredTokens();
    }

    @Override
    public int[] getAcceptableTokens() {
        return getRequiredTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return new int[] {
            TokenTypes.ASSIGN, TokenTypes.EXPR,
            TokenTypes.CTOR_CALL, TokenTypes.SUPER_CTOR_CALL,
        };
    }

    @Override
    public void visitToken(DetailAST ast) {
        if (!isInsideWrappedExpression(ast)) {
            final NavigableMap<Integer, DetailAST> sites = new TreeMap<>();
            collectSites(ast, sites);
            int previousLine = sites.firstKey();
            for (DetailAST token : sites.tailMap(previousLine, false).values()) {
                final int actual = column(token);
                final Set<Integer> expected = validColumns(token, ast, previousLine);
                if (isContinuation(token) && !expected.contains(actual)) {
                    final String expectedColumns = expected.toString();
                    log(token, MSG_ERROR_MULTI, token.getText(), actual,
                            expectedColumns.substring(1, expectedColumns.length() - 1));
                }
                previousLine = token.getLineNo();
            }
        }
    }

    /**
     * Checks whether an enclosing initializer or expression already covers the node.
     *
     * @param ast node to inspect
     * @return true if the node is checked as part of an enclosing node
     */
    private static boolean isInsideWrappedExpression(DetailAST ast) {
        DetailAST parent = ast.getParent();
        while (parent != null && !isBoundary(parent)
                && parent.getType() != TokenTypes.ASSIGN && !isExpression(parent)) {
            parent = parent.getParent();
        }
        return parent != null && !isBoundary(parent);
    }

    /**
     * Checks whether the node starts an expression with its own operators and arguments.
     *
     * @param ast node to inspect
     * @return true for an expression, an array initializer, a lambda or a constructor call
     */
    private static boolean isExpression(DetailAST ast) {
        return TokenUtil.isOfType(ast, TokenTypes.EXPR, TokenTypes.ARRAY_INIT, TokenTypes.LAMBDA,
                TokenTypes.CTOR_CALL, TokenTypes.SUPER_CTOR_CALL);
    }

    /**
     * Checks whether the children of the node are not part of the expression around it.
     *
     * @param ast node to inspect
     * @return true for a block, a class body or a switch
     */
    private static boolean isBoundary(DetailAST ast) {
        return TokenUtil.isOfType(ast, TokenTypes.SLIST, TokenTypes.OBJBLOCK,
                TokenTypes.LITERAL_SWITCH);
    }

    /**
     * Walks an initializer or expression once, recording the first token of each line as a
     * wrapping site.
     *
     * @param ast node to inspect
     * @param sites leftmost wrapping site by line number
     */
    private static void collectSites(DetailAST ast, NavigableMap<Integer, DetailAST> sites) {
        if (!TokenUtil.isOfType(ast, TokenTypes.EXPR, TokenTypes.ELIST,
                TokenTypes.SLIST, TokenTypes.OBJBLOCK)) {
            final DetailAST current = sites.get(ast.getLineNo());
            if (current == null || ast.getColumnNo() < current.getColumnNo()) {
                sites.put(ast.getLineNo(), ast);
            }
        }
        if (!isBoundary(ast)) {
            for (DetailAST child = ast.getFirstChild(); child != null;
                    child = child.getNextSibling()) {
                collectSites(child, sites);
            }
        }
    }

    /**
     * Checks whether the token starts its line and is not a closing delimiter.
     *
     * @param token first token on the line
     * @return true if the column of the token is checked
     */
    private boolean isContinuation(DetailAST token) {
        return column(token) == indent(token.getLineNo())
                && !TokenUtil.isOfType(token, TokenTypes.RPAREN, TokenTypes.RBRACK,
                        TokenTypes.RCURLY, TokenTypes.TEXT_BLOCK_LITERAL_END);
    }

    /**
     * Builds the columns allowed by the four wrapping variants of the style guide.
     *
     * @param token first token on the line
     * @param root initializer or expression being checked
     * @param previousLine preceding code line of the root
     * @return valid columns
     */
    private Set<Integer> validColumns(DetailAST token, DetailAST root, int previousLine) {
        final int blockColumn = indent(firstToken(root).getLineNo()) + BLOCK_OFFSET;
        final Set<Integer> columns = new TreeSet<>();
        columns.add(indent(previousLine) + WRAPPING_OFFSET);
        if (root.getType() == TokenTypes.ASSIGN && root.getLineNo() == previousLine) {
            // a declaration can start in the middle of a line, such as a resource
            columns.add(column(firstToken(root.getParent())) + WRAPPING_OFFSET);
        }
        addEnclosingColumns(token, root, blockColumn, columns);
        addCallChainColumn(token, columns);
        return columns;
    }

    /**
     * Adds the columns allowed by the nodes around a wrapping site, from the site up to the root.
     * Operators and arguments count only within the nearest expression.
     *
     * @param token first token on the line
     * @param root initializer or expression being checked
     * @param blockColumn indentation of a block body, which sibling alignment must exceed
     * @param columns valid columns
     */
    private void addEnclosingColumns(DetailAST token, DetailAST root, int blockColumn,
                                     Set<Integer> columns) {
        boolean nearest = true;
        for (DetailAST node = token; !node.equals(root.getParent());
                node = node.getParent()) {
            if (isExpression(node)) {
                final DetailAST start = expressionStart(node);
                if (start.getLineNo() < token.getLineNo()) {
                    columns.add(indent(start.getLineNo()) + WRAPPING_OFFSET);
                    columns.add(column(start) + WRAPPING_OFFSET);
                }
                if (nearest) {
                    addPreviousArgumentColumn(node, blockColumn, columns);
                }
                nearest = false;
            }
            else if (nearest && OPERATORS.contains(node.getType())) {
                final DetailAST start = firstToken(node.getFirstChild());
                if (start.getLineNo() < token.getLineNo()) {
                    columns.add(column(start) + WRAPPING_OFFSET);
                    addAlignment(start, blockColumn, columns);
                }
            }
        }
    }

    /**
     * Adds alignment with the preceding argument or array element.
     *
     * @param ast expression, initializer or lambda
     * @param blockColumn indentation of a block body
     * @param columns valid columns
     */
    private void addPreviousArgumentColumn(DetailAST ast, int blockColumn, Set<Integer> columns) {
        if (TokenUtil.isOfType(ast.getParent(), TokenTypes.ELIST, TokenTypes.ARRAY_INIT)
                && ast.getPreviousSibling() != null) {
            addAlignment(firstToken(ast.getPreviousSibling().getPreviousSibling()),
                    blockColumn, columns);
        }
    }

    /**
     * Adds alignment with the preceding method call in a chain. When several calls share a line,
     * only the first of them is an anchor.
     *
     * @param token first token on the line
     * @param columns valid columns
     */
    private void addCallChainColumn(DetailAST token, Set<Integer> columns) {
        if (token.getType() == TokenTypes.DOT) {
            DetailAST receiver = token.getFirstChild();
            if (receiver == null) {
                // the dot of a qualified super() call follows its qualifier as a sibling
                receiver = token.getPreviousSibling();
            }
            if (isChainedCall(receiver)) {
                columns.add(column(firstCallOnLine(receiver.getFirstChild())));
            }
        }
    }

    /**
     * Finds the dot of the first method call of a chain which is on the same line.
     *
     * @param dot dot of a method call
     * @return leftmost dot of the chain on that line
     */
    private static DetailAST firstCallOnLine(DetailAST dot) {
        DetailAST result = dot;
        final DetailAST receiver = dot.getFirstChild();
        if (isChainedCall(receiver) && TokenUtil.areOnSameLine(receiver.getFirstChild(), dot)) {
            result = firstCallOnLine(receiver.getFirstChild());
        }
        return result;
    }

    /**
     * Checks whether the node is a method call on another expression.
     *
     * @param ast node to inspect
     * @return true if a dot precedes the method name
     */
    private static boolean isChainedCall(DetailAST ast) {
        return ast.getType() == TokenTypes.METHOD_CALL
                && ast.getFirstChild().getType() == TokenTypes.DOT;
    }

    /**
     * Adds alignment with a sibling expression when it cannot be confused with a block body.
     *
     * @param sibling first token of the sibling expression
     * @param blockColumn indentation of a block body
     * @param columns valid columns
     */
    private void addAlignment(DetailAST sibling, int blockColumn, Set<Integer> columns) {
        final int siblingColumn = column(sibling);
        if (siblingColumn > blockColumn) {
            columns.add(siblingColumn);
        }
    }

    /**
     * Finds the start of the wrapped expression, using the right-hand side of an assignment.
     *
     * @param expression expression, initializer, lambda or constructor call
     * @return first token of the wrapped expression
     */
    private static DetailAST expressionStart(DetailAST expression) {
        DetailAST start = expression;
        if (start.getType() == TokenTypes.EXPR) {
            start = start.getFirstChild();
        }
        if (start.getType() == TokenTypes.ASSIGN) {
            start = start.getLastChild();
        }
        return firstToken(start);
    }

    /**
     * Finds the first syntax token by following the left edge, not the whole subtree.
     *
     * @param ast expression to inspect
     * @return earliest syntax token
     */
    private static DetailAST firstToken(DetailAST ast) {
        DetailAST result = ast;
        if (ast.getType() == TokenTypes.EXPR) {
            result = ast.getFirstChild();
        }
        final DetailAST child = result.getFirstChild();
        if (child != null) {
            final DetailAST candidate = firstToken(child);
            if (CheckUtil.isBeforeInSource(candidate, result)) {
                result = candidate;
            }
        }
        return result;
    }

    /**
     * Gets a token's column after expanding tabs.
     *
     * @param token token to inspect
     * @return expanded column
     */
    private int column(DetailAST token) {
        final int[] line = getLineCodePoints(token.getLineNo() - 1);
        return expandedLength(Arrays.copyOf(line, token.getColumnNo()));
    }

    /**
     * Gets a code line's indentation after expanding tabs.
     *
     * @param lineNo one-based line number
     * @return expanded indentation
     */
    private int indent(int lineNo) {
        return expandedLength(Arrays.stream(getLineCodePoints(lineNo - 1))
                .takeWhile(Character::isWhitespace)
                .toArray());
    }

    /**
     * Gets the length of the beginning of a line after expanding tabs.
     *
     * @param codePoints code points of the beginning of the line
     * @return expanded length
     */
    private int expandedLength(int... codePoints) {
        final int tabWidth = getTabWidth();
        int length = 0;
        for (int codePoint : codePoints) {
            if (codePoint == '\t') {
                length = (length / tabWidth + 1) * tabWidth;
            }
            else {
                length++;
            }
        }
        return length;
    }

}
