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

package com.puppycrawl.tools.checkstyle.checks.coding;

import java.util.BitSet;
import java.util.Optional;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * <div>
 * Checks for redundant null checks with the instanceof operator.
 * </div>
 *
 * <p>
 * The instanceof operator inherently returns false when the left operand is null,
 * making explicit null checks redundant in boolean expressions with instanceof.
 * </p>
 *
 * @since 10.25.0
 */
@StatelessCheck
public class UnnecessaryNullCheckWithInstanceOfCheck extends AbstractCheck {

    /**
     * The error message key for reporting unnecessary null checks.
     */
    public static final String MSG_UNNECESSARY_NULLCHECK = "unnecessary.nullcheck.with.instanceof";

    /**
     * Operators that can implicitly unbox their operands.
     */
    private static final BitSet UNBOXING_OPERATORS = TokenUtil.asBitSet(
        TokenTypes.PLUS, TokenTypes.MINUS, TokenTypes.STAR, TokenTypes.DIV, TokenTypes.MOD,
        TokenTypes.GT, TokenTypes.LT, TokenTypes.GE, TokenTypes.LE,
        TokenTypes.LAND, TokenTypes.LOR, TokenTypes.LNOT,
        TokenTypes.UNARY_MINUS, TokenTypes.UNARY_PLUS, TokenTypes.BNOT,
        TokenTypes.BAND, TokenTypes.BOR, TokenTypes.BXOR,
        TokenTypes.SL, TokenTypes.SR, TokenTypes.BSR,
        TokenTypes.INC, TokenTypes.DEC, TokenTypes.POST_INC, TokenTypes.POST_DEC
    );

    /**
     * Creates a new {@code UnnecessaryNullCheckWithInstanceOfCheck} instance.
     */
    public UnnecessaryNullCheckWithInstanceOfCheck() {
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
        return new int[] {TokenTypes.LITERAL_INSTANCEOF};
    }

    @Override
    public void visitToken(DetailAST instanceofNode) {
        findUnnecessaryNullCheck(instanceofNode)
                .ifPresent(violationNode -> log(violationNode, MSG_UNNECESSARY_NULLCHECK));
    }

    /**
     * Checks for an unnecessary null check within a logical expression.
     *
     * @param instanceOfNode the AST node representing the instanceof expression
     * @return the identifier if the check is redundant, otherwise {@code null}
     */
    private static Optional<DetailAST> findUnnecessaryNullCheck(DetailAST instanceOfNode) {
        Optional<DetailAST> result = Optional.empty();
        final DetailAST ident = instanceOfNode.findFirstToken(TokenTypes.IDENT);
        if (ident != null) {
            final DetailAST topLevelExpr = findTopLevelLogicalExpression(instanceOfNode, ident);
            final Optional<DetailAST> nullCheck = searchForNullCheck(topLevelExpr, ident);
            if (nullCheck.isPresent()) {
                result = Optional.ofNullable(nullCheck.orElseThrow().getFirstChild());
            }
        }
        return result;
    }

    /**
     * Traverses logical operators while every OR branch requires the same non-null value.
     *
     * @param node the starting node
     * @param ident the identifier from the instanceof expression
     * @return the top-level logical expression node
     */
    private static DetailAST findTopLevelLogicalExpression(DetailAST node, DetailAST ident) {
        DetailAST currentParent = node;
        while (requiresNonNullValue(currentParent.getParent(), ident)) {
            currentParent = currentParent.getParent();
        }
        return currentParent;
    }

    /**
     * Checks whether an expression establishes a non-null value before dereferencing it.
     *
     * @param node the logical expression to inspect
     * @param instanceOfIdent the identifier from the instanceof expression
     * @return true if evaluating the expression safely establishes a non-null value
     */
    private static boolean requiresNonNullValue(DetailAST node, DetailAST instanceOfIdent) {
        final int type = node.getType();
        boolean result = false;
        if (type == TokenTypes.LITERAL_INSTANCEOF) {
            final DetailAST ident = node.findFirstToken(TokenTypes.IDENT);
            result = ident != null && instanceOfIdent.getText().equals(ident.getText());
        }
        else if (type == TokenTypes.LAND) {
            result = requiresNonNullConjunction(node, instanceOfIdent);
        }
        else if (type == TokenTypes.LOR) {
            result = true;
            for (DetailAST child = node.getFirstChild(); child != null && result;
                    child = child.getNextSibling()) {
                if (child.getType() != TokenTypes.LPAREN
                        && child.getType() != TokenTypes.RPAREN) {
                    result = requiresNonNullValue(child, instanceOfIdent);
                }
            }
        }
        return result;
    }

    /**
     * Checks that a conjunction establishes a non-null value before any dereference.
     *
     * @param node the conjunction to inspect
     * @param instanceOfIdent the identifier from the instanceof expression
     * @return true if an operand safely establishes a non-null value
     */
    private static boolean requiresNonNullConjunction(DetailAST node, DetailAST instanceOfIdent) {
        boolean result = false;
        for (DetailAST child = node.getFirstChild(); child != null;
                child = child.getNextSibling()) {
            result = requiresNonNullValue(child, instanceOfIdent);
            if (result || containsVariableDereference(child, instanceOfIdent)) {
                break;
            }
        }
        return result;
    }

    /**
     * Searches for a redundant null check in the children of a logical expression.
     *
     * @param logicalNode the logical expression to search
     * @param instanceOfIdent the identifier from the instanceof expression
     * @return the null check node if found, null otherwise
     */
    private static Optional<DetailAST> searchForNullCheck(DetailAST logicalNode,
        DetailAST instanceOfIdent) {

        Optional<DetailAST> nullCheckNode = Optional.empty();

        DetailAST currentChild = logicalNode.getFirstChild();
        while (currentChild != null) {
            if (nullCheckNode.isEmpty()) {
                nullCheckNode = checkChildForNullCheck(
                        currentChild, instanceOfIdent);
            }

            currentChild = currentChild.getNextSibling();
        }

        return nullCheckNode;
    }

    /**
     * Checks a child node for a redundant null check.
     *
     * @param currentChild the child node to check
     * @param instanceOfIdent the identifier from the instanceof expression
     * @return the null check node if found, otherwise empty
     */
    private static Optional<DetailAST> checkChildForNullCheck(DetailAST currentChild,
        DetailAST instanceOfIdent) {

        Optional<DetailAST> result = Optional.empty();

        if (isNotEqual(currentChild)
                && isNullCheckRedundant(instanceOfIdent, currentChild)) {
            result = Optional.of(currentChild);
        }
        else if (currentChild.getType() == TokenTypes.LAND) {
            result = searchForNullCheck(currentChild, instanceOfIdent);
        }

        return result;
    }

    /**
     * Checks for member access, array access, or implicit unboxing of the instanceof operand.
     *
     * @param node the AST node to check
     * @param instanceOfIdent the identifier from the instanceof expression
     * @return true if the variable is dereferenced in the expression
     */
    private static boolean containsVariableDereference(DetailAST node,
        DetailAST instanceOfIdent) {

        final DetailAST receiver = node.getFirstChild();
        boolean found = switch (node.getType()) {
            case TokenTypes.DOT, TokenTypes.INDEX_OP ->
                instanceOfIdent.getText().equals(receiver.getText());
            case TokenTypes.IDENT -> instanceOfIdent.getText().equals(node.getText())
                    && isImplicitlyUnboxed(node);
            default -> false;
        };
        for (DetailAST child = receiver; child != null && !found; child = child.getNextSibling()) {
            found = containsVariableDereference(child, instanceOfIdent);
        }
        return found;
    }

    /**
     * Checks whether the identifier is used in a context that can implicitly unbox it.
     *
     * @param ident the identifier to check
     * @return true if the identifier can be implicitly unboxed
     */
    private static boolean isImplicitlyUnboxed(DetailAST ident) {
        final DetailAST parent = ident.getParent();
        final int type = parent.getType();
        return switch (type) {
            case TokenTypes.QUESTION -> ident.equals(TokenUtil.findFirstTokenByPredicate(parent,
                    child -> child.getType() != TokenTypes.LPAREN).orElseThrow());
            case TokenTypes.EXPR -> TokenUtil.isOfType(parent.getParent(),
                    TokenTypes.LITERAL_IF, TokenTypes.LITERAL_WHILE);
            default -> UNBOXING_OPERATORS.get(type);
        };
    }

    /**
     * Checks if the given AST node represents a {@code !=} (not equal) operator.
     *
     * @param node the AST node to check
     * @return {@code true} if the node is a not equal operator, otherwise {@code false}
     */
    private static boolean isNotEqual(DetailAST node) {
        return node.getType() == TokenTypes.NOT_EQUAL;
    }

    /**
     * Checks if the given AST node is a null literal.
     *
     * @param node AST node to check
     * @return true if the node is a null literal, false otherwise
     */
    private static boolean isNullLiteral(DetailAST node) {
        return node.getType() == TokenTypes.LITERAL_NULL;
    }

    /**
     * Determines if the null check is redundant with the instanceof check.
     *
     * @param instanceOfIdent the identifier from the instanceof check
     * @param nullCheckNode the node representing the null check
     * @return true if the null check is unnecessary, false otherwise
     */
    private static boolean isNullCheckRedundant(DetailAST instanceOfIdent,
        final DetailAST nullCheckNode) {

        final DetailAST nullCheckIdent = nullCheckNode.findFirstToken(TokenTypes.IDENT);
        return nullCheckIdent != null
                && (isNullLiteral(nullCheckNode.getFirstChild().getNextSibling())
                    || isNullLiteral(nullCheckNode.getFirstChild()))
                && instanceOfIdent.getText().equals(nullCheckIdent.getText());
    }

}
