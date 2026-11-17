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

import java.util.Objects;

import javax.annotation.Nullable;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CheckUtil;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * Helper for resolving JLS 6.3.1 flow scoping of pattern variables in {@link RequireThisCheck}.
 */
final class RequireThisCheckPatternScopeHelper {

    /**
     * Prevents instantiation of this utility class.
     */
    private RequireThisCheckPatternScopeHelper() {
    }

    /**
     * Checks whether the given IDENT refers to a pattern variable that is in scope
     * according to JLS 6.3.1 flow scoping rules before reaching {@code boundary}.
     *
     * @param ast IDENT token.
     * @param boundary enclosing class frame boundary AST node, or null.
     * @return true if the IDENT refers to a pattern variable in scope.
     */
    /* package */ static boolean isPatternVariableInScope(
            DetailAST ast, @Nullable DetailAST boundary) {
        final String name = ast.getText();
        boolean inScope = false;
        DetailAST child = ast;
        DetailAST parent = child.getParent();

        while (parent != null && !Objects.equals(parent, boundary) && !inScope) {
            inScope = isPatternVariableInScopeForParent(child, parent, name);
            child = parent;
            parent = child.getParent();
        }

        return inScope;
    }

    /**
     * Checks whether a pattern variable is introduced into scope by the given parent node.
     *
     * @param child child AST node under parent.
     * @param parent parent AST node.
     * @param name name of the variable to check.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVariableInScopeForParent(
            DetailAST child, DetailAST parent, String name) {
        return switch (parent.getType()) {
            case TokenTypes.LAND, TokenTypes.LOR ->
                CheckUtil.isBeforeInSource(parent, child)
                        && isPatternVarInBranch(unwrapParens(parent.getFirstChild(), true),
                                name, parent.getType() == TokenTypes.LAND);
            case TokenTypes.QUESTION ->
                isPatternVarInScopeForQuestion(child, parent, name);
            case TokenTypes.LITERAL_IF ->
                isPatternVarInScopeForIf(child, parent, name);
            case TokenTypes.LITERAL_WHILE ->
                Objects.equals(child, getBodyAfterRparen(parent))
                        && isPatternVarInBranch(
                                parent.findFirstToken(TokenTypes.EXPR), name, true);
            case TokenTypes.LITERAL_FOR ->
                isPatternVarInScopeForFor(child, parent, name);
            case TokenTypes.LITERAL_WHEN ->
                !Objects.equals(child, parent.getFirstChild())
                        && hasPatternVar(parent.getFirstChild(), name);
            case TokenTypes.SWITCH_RULE, TokenTypes.CASE_GROUP ->
                isPatternVarInScopeForSwitch(child, parent, name);
            case TokenTypes.SLIST ->
                isPatternVariableInScopeFromPreviousStatements(child, name);
            default -> false;
        };
    }

    /**
     * Checks whether a pattern variable is in scope in a for loop iterator or body.
     *
     * @param child child AST node.
     * @param parent LITERAL_FOR AST node.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVarInScopeForFor(
            DetailAST child, DetailAST parent, String name) {
        final DetailAST forCond = parent.findFirstToken(TokenTypes.FOR_CONDITION);
        return forCond != null
                && CheckUtil.isBeforeInSource(forCond, child)
                && isPatternVarInBranch(forCond.findFirstToken(TokenTypes.EXPR), name, true);
    }

    /**
     * Checks whether a pattern variable is in scope in a branch of a ternary expression.
     *
     * @param child child AST node.
     * @param parent QUESTION AST node.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVarInScopeForQuestion(
            DetailAST child, DetailAST parent, String name) {
        final DetailAST colon = parent.findFirstToken(TokenTypes.COLON);
        final DetailAST cond = unwrapParens(parent.getFirstChild(), true);
        boolean inScope = false;
        if (colon != null) {
            if (CheckUtil.isBeforeInSource(parent, child)
                    && CheckUtil.isBeforeInSource(child, colon)) {
                inScope = isPatternVarInBranch(cond, name, true);
            }
            else if (CheckUtil.isBeforeInSource(colon, child)) {
                inScope = isPatternVarInBranch(cond, name, false);
            }
        }
        return inScope;
    }

    /**
     * Checks whether a pattern variable is in scope in an if statement's branch.
     *
     * @param child child AST node.
     * @param parent LITERAL_IF AST node.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVarInScopeForIf(
            DetailAST child, DetailAST parent, String name) {
        final DetailAST cond = parent.findFirstToken(TokenTypes.EXPR);
        final DetailAST thenStmt = getBodyAfterRparen(parent);
        final DetailAST elseLiteral = parent.findFirstToken(TokenTypes.LITERAL_ELSE);
        final boolean inScope;
        if (Objects.equals(child, thenStmt)) {
            inScope = isPatternVarInBranch(cond, name, true);
        }
        else if (Objects.equals(child, elseLiteral)) {
            inScope = isPatternVarInBranch(cond, name, false);
        }
        else {
            inScope = false;
        }
        return inScope;
    }

    /**
     * Checks whether a pattern variable is in scope in a switch rule or case group.
     *
     * @param child child AST node.
     * @param parent SWITCH_RULE or CASE_GROUP AST node.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVarInScopeForSwitch(
            DetailAST child, DetailAST parent, String name) {
        boolean inScope = false;
        if (child.getType() != TokenTypes.LITERAL_CASE
                && child.getType() != TokenTypes.LITERAL_DEFAULT) {
            for (DetailAST sibling = parent.getFirstChild();
                    sibling != null && !inScope;
                    sibling = sibling.getNextSibling()) {
                if (sibling.getType() == TokenTypes.LITERAL_CASE) {
                    inScope = isPatternVarInCaseLabel(sibling, name);
                }
            }
        }
        return inScope;
    }

    /**
     * Checks whether a switch case label introduces the pattern variable for its body.
     *
     * @param caseNode LITERAL_CASE AST node.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope in the case body.
     */
    private static boolean isPatternVarInCaseLabel(DetailAST caseNode, String name) {
        final DetailAST patternDef = caseNode.findFirstToken(TokenTypes.PATTERN_DEF);
        final DetailAST when;
        if (patternDef == null) {
            when = null;
        }
        else {
            when = patternDef.findFirstToken(TokenTypes.LITERAL_WHEN);
        }
        final boolean inScope;
        if (when == null) {
            inScope = hasPatternVar(caseNode, name);
        }
        else {
            inScope = hasPatternVar(when.getFirstChild(), name)
                    || isPatternVarInBranch(unwrapParens(when.getLastChild(), false), name, true);
        }
        return inScope;
    }

    /**
     * Checks whether a pattern variable is in scope in a block from previous statements.
     *
     * @param stmt statement AST node in a block.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVariableInScopeFromPreviousStatements(
            DetailAST stmt, String name) {
        boolean inScope = false;
        for (DetailAST prev = stmt.getPreviousSibling(); prev != null && !inScope;
                prev = prev.getPreviousSibling()) {
            inScope = isPatternVarFromPrevStatement(prev, name);
        }
        return inScope;
    }

    /**
     * Checks whether a single preceding statement introduces the pattern variable after it.
     *
     * @param prev preceding sibling statement AST node.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope after the statement.
     */
    private static boolean isPatternVarFromPrevStatement(DetailAST prev, String name) {
        String label = null;
        DetailAST stmt = prev;
        if (stmt.getType() == TokenTypes.LABELED_STAT) {
            final DetailAST labelAst = stmt.getFirstChild();
            if (labelAst != null) {
                label = labelAst.getText();
            }
            stmt = stmt.getLastChild();
        }
        final boolean inScope;
        if (stmt == null) {
            inScope = false;
        }
        else if (stmt.getType() == TokenTypes.LITERAL_IF) {
            inScope = isPatternVarFromIf(stmt, name);
        }
        else {
            inScope = isPatternVarFromLoop(stmt, name, label);
        }
        return inScope;
    }

    /**
     * Checks whether a pattern variable is in scope after a terminating if statement.
     *
     * @param ifStmt LITERAL_IF AST node.
     * @param name name of the variable.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVarFromIf(DetailAST ifStmt, String name) {
        final DetailAST cond = ifStmt.findFirstToken(TokenTypes.EXPR);
        final DetailAST thenStmt = getBodyAfterRparen(ifStmt);
        final DetailAST elseStmt = getNonCommentChild(
                ifStmt.findFirstToken(TokenTypes.LITERAL_ELSE));
        final boolean thenTerminated = thenStmt != null && CheckUtil.isTerminated(thenStmt);
        final boolean elseTerminated = elseStmt != null && CheckUtil.isTerminated(elseStmt);
        final boolean inScope;
        if (thenTerminated && !elseTerminated) {
            inScope = isPatternVarInBranch(cond, name, false);
        }
        else if (elseTerminated && !thenTerminated) {
            inScope = isPatternVarInBranch(cond, name, true);
        }
        else {
            inScope = false;
        }
        return inScope;
    }

    /**
     * Checks whether a loop introduces the pattern variable when it exits normally.
     *
     * @param stmt loop AST node.
     * @param name name of the variable.
     * @param label enclosing loop label, or null.
     * @return true if the pattern variable is in scope after the loop.
     */
    private static boolean isPatternVarFromLoop(
            DetailAST stmt, String name, @Nullable String label) {
        final DetailAST cond;
        final DetailAST body;
        switch (stmt.getType()) {
            case TokenTypes.LITERAL_WHILE -> {
                cond = stmt.findFirstToken(TokenTypes.EXPR);
                body = getBodyAfterRparen(stmt);
            }
            case TokenTypes.LITERAL_FOR -> {
                final DetailAST forCond = stmt.findFirstToken(TokenTypes.FOR_CONDITION);
                if (forCond == null) {
                    cond = null;
                }
                else {
                    cond = forCond.findFirstToken(TokenTypes.EXPR);
                }
                body = getBodyAfterRparen(stmt);
            }
            case TokenTypes.LITERAL_DO -> {
                cond = stmt.findFirstToken(TokenTypes.EXPR);
                body = getNonCommentChild(stmt);
            }
            default -> {
                cond = null;
                body = null;
            }
        }
        return cond != null && body != null
                && !hasBreakTargetingLoop(body, label, false)
                && isPatternVarInBranch(cond, name, false);
    }

    /**
     * Checks whether a loop body contains a reachable break targeting that loop.
     *
     * @param node current AST node inside the loop body.
     * @param label enclosing loop label, or null.
     * @param nestedTarget whether inside a nested loop or switch.
     * @return true if a matching break exists.
     */
    private static boolean hasBreakTargetingLoop(
            DetailAST node, @Nullable String label, boolean nestedTarget) {
        boolean hasBreak = false;
        if (node.getType() == TokenTypes.LITERAL_BREAK) {
            final DetailAST target = node.findFirstToken(TokenTypes.IDENT);
            if (target == null) {
                hasBreak = !nestedTarget;
            }
            else {
                hasBreak = target.getText().equals(label);
            }
        }
        else if (node.getType() != TokenTypes.OBJBLOCK && node.getType() != TokenTypes.LAMBDA) {
            final boolean nextNested = nestedTarget || TokenUtil.isOfType(node,
                    TokenTypes.LITERAL_WHILE, TokenTypes.LITERAL_FOR,
                    TokenTypes.LITERAL_DO, TokenTypes.LITERAL_SWITCH);
            for (DetailAST child = node.getFirstChild(); child != null && !hasBreak;
                    child = child.getNextSibling()) {
                hasBreak = hasBreakTargetingLoop(child, label, nextNested);
            }
        }
        return hasBreak;
    }

    /**
     * Checks whether the given boolean expression introduces a pattern variable
     * when it evaluates to the given boolean value (JLS 6.3.1).
     *
     * @param expr the expression AST node.
     * @param name name of the variable.
     * @param whenTrue whether checking bindings introduced when true.
     * @return true if the pattern variable is introduced.
     */
    private static boolean isPatternVarInBranch(
            @Nullable DetailAST expr, String name, boolean whenTrue) {
        final DetailAST node = unwrapParens(expr, true);
        final boolean inScope;
        if (node == null) {
            inScope = false;
        }
        else {
            inScope = switch (node.getType()) {
                case TokenTypes.LITERAL_INSTANCEOF ->
                    whenTrue && hasPatternVar(node.getLastChild(), name);
                case TokenTypes.EXPR ->
                    isPatternVarInBranch(node.getFirstChild(), name, whenTrue);
                case TokenTypes.LNOT ->
                    isPatternVarInBranch(node.getFirstChild(), name, !whenTrue);
                case TokenTypes.LAND, TokenTypes.LOR -> {
                    final DetailAST left = unwrapParens(node.getFirstChild(), true);
                    final DetailAST right = unwrapParens(node.getLastChild(), false);
                    final boolean needBoth = whenTrue != (node.getType() == TokenTypes.LAND);
                    if (needBoth) {
                        yield isPatternVarInBranch(left, name, whenTrue)
                                && isPatternVarInBranch(right, name, whenTrue);
                    }
                    yield isPatternVarInBranch(left, name, whenTrue)
                            || isPatternVarInBranch(right, name, whenTrue);
                }
                default -> false;
            };
        }
        return inScope;
    }

    /**
     * Checks whether a pattern variable with the given name is declared in the subtree.
     *
     * @param ast the root of the subtree.
     * @param name the pattern variable name.
     * @return true if a matching pattern variable declaration exists.
     */
    private static boolean hasPatternVar(@Nullable DetailAST ast, String name) {
        boolean found = false;
        if (ast != null) {
            if (ast.getType() == TokenTypes.PATTERN_VARIABLE_DEF) {
                final DetailAST ident = ast.findFirstToken(TokenTypes.IDENT);
                found = ident != null && name.equals(ident.getText());
            }
            else {
                for (DetailAST child = ast.getFirstChild(); child != null && !found;
                        child = child.getNextSibling()) {
                    found = hasPatternVar(child, name);
                }
            }
        }
        return found;
    }

    /**
     * Returns the non-comment statement following RPAREN, or null.
     *
     * @param parent parent AST node containing RPAREN.
     * @return the body statement AST node, or null.
     */
    @Nullable
    private static DetailAST getBodyAfterRparen(DetailAST parent) {
        final DetailAST rparen = parent.findFirstToken(TokenTypes.RPAREN);
        final DetailAST body;
        if (rparen == null) {
            body = null;
        }
        else {
            body = CheckUtil.getNextNonCommentAst(rparen);
        }
        return body;
    }

    /**
     * Returns the first non-comment child of the given parent node, or null.
     *
     * @param parent parent AST node, or null.
     * @return first non-comment child AST node, or null.
     */
    @Nullable
    private static DetailAST getNonCommentChild(@Nullable DetailAST parent) {
        DetailAST child;
        if (parent == null) {
            child = null;
        }
        else {
            child = parent.getFirstChild();
        }
        while (child != null && TokenUtil.isOfType(child,
                TokenTypes.SINGLE_LINE_COMMENT, TokenTypes.BLOCK_COMMENT_BEGIN)) {
            child = child.getNextSibling();
        }
        return child;
    }

    /**
     * Skips parentheses tokens in the specified traversal direction.
     *
     * @param ast the node to start from.
     * @param forward true to advance via next sibling, false for previous sibling.
     * @return the unwrapped AST node, or null.
     */
    @Nullable
    private static DetailAST unwrapParens(@Nullable DetailAST ast, boolean forward) {
        DetailAST result = ast;
        while (result != null && TokenUtil.isOfType(result, TokenTypes.LPAREN, TokenTypes.RPAREN)) {
            if (forward) {
                result = result.getNextSibling();
            }
            else {
                result = result.getPreviousSibling();
            }
        }
        return result;
    }

}
