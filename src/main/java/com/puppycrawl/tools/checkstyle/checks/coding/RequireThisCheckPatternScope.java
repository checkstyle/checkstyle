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

import org.jspecify.annotations.Nullable;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CheckUtil;

/**
 * Resolves the flow scope of pattern variables according to JLS 6.3.1.
 */
final class RequireThisCheckPatternScope {

    /**
     * Prevents instantiation of this utility class.
     */
    private RequireThisCheckPatternScope() {
    }

    /**
     * Checks whether the identifier refers to a pattern variable in scope.
     *
     * @param ident identifier to check.
     * @param classBoundary type declaration containing the accessed field.
     * @return true if the identifier refers to a pattern variable in scope.
     */
    /* package */ static boolean isPatternVariableInScope(DetailAST ident,
            DetailAST classBoundary) {
        final String name = ident.getText();
        boolean result = false;
        DetailAST child = ident;
        DetailAST parent = ident.getParent();
        while (!result && parent != null && parent != classBoundary) {
            result = isPatternVariableInScopeForParent(child, parent, name);
            child = parent;
            parent = parent.getParent();
        }
        return result;
    }

    /**
     * Checks whether the parent node introduces the pattern variable into scope
     * at the position of the child.
     *
     * @param child child node on the path from the identifier.
     * @param parent parent of the child node.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isPatternVariableInScopeForParent(
            DetailAST child, DetailAST parent, String name) {
        return switch (parent.getType()) {
            case TokenTypes.LAND, TokenTypes.LOR ->
                CheckUtil.isBeforeInSource(parent, child)
                    && isPatternMatchedWhen(parent.getFirstChild(), name,
                            parent.getType() == TokenTypes.LAND);
            case TokenTypes.QUESTION -> isInScopeForQuestion(child, parent, name);
            case TokenTypes.LITERAL_IF -> isInScopeForIf(child, parent, name);
            case TokenTypes.LITERAL_WHILE ->
                Objects.equals(child, getBodyAfterRparen(parent))
                    && isPatternMatchedWhen(parent.findFirstToken(TokenTypes.EXPR),
                            name, true);
            case TokenTypes.LITERAL_DO ->
                Objects.equals(child, getLoopBody(parent))
                    && isPatternMatchedWhen(getLoopCondition(parent), name, true);
            case TokenTypes.LITERAL_FOR -> isInScopeForFor(child, parent, name);
            case TokenTypes.SLIST -> isInScopeAfterPreviousStatement(child, name);
            case TokenTypes.CASE_GROUP, TokenTypes.SWITCH_RULE ->
                isInScopeForSwitchLabel(child, parent, name);
            case TokenTypes.LITERAL_WHEN -> isInScopeForGuard(child, parent, name);
            default -> false;
        };
    }

    /**
     * Checks whether a pattern variable introduced by a switch label is in scope
     * in the rule or case group containing the child.
     *
     * @param child child node on the path from the identifier.
     * @param parent case group or switch rule node.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isInScopeForSwitchLabel(
            DetailAST child, DetailAST parent, String name) {
        final boolean result;
        if (child.getType() == TokenTypes.LITERAL_CASE) {
            result = false;
        }
        else {
            result = hasPatternVariableInSwitchLabels(parent, name);
        }
        return result;
    }

    /**
     * Checks whether a switch label in the case containing the child introduces
     * the pattern variable.
     *
     * @param parent case group or switch rule node.
     * @param name pattern variable name.
     * @return true if the pattern variable is introduced by a case label.
     */
    private static boolean hasPatternVariableInSwitchLabels(DetailAST parent, String name) {
        boolean result = false;
        DetailAST label = parent.findFirstToken(TokenTypes.LITERAL_CASE);
        while (label != null && !result && label.getType() == TokenTypes.LITERAL_CASE) {
            result = hasPatternVariableInCaseLabel(label, name);
            label = label.getNextSibling();
        }
        return result;
    }

    /**
     * Checks whether a case label introduces the pattern variable.
     *
     * @param label case label node.
     * @param name pattern variable name.
     * @return true if the pattern variable is introduced by the case label.
     */
    private static boolean hasPatternVariableInCaseLabel(DetailAST label, String name) {
        boolean result = false;
        for (DetailAST child = label.getFirstChild(); child != null && !result;
                child = child.getNextSibling()) {
            if (child.getType() == TokenTypes.PATTERN_DEF) {
                final DetailAST when = child.findFirstToken(TokenTypes.LITERAL_WHEN);
                if (when == null) {
                    result = hasPatternVariable(child, name);
                }
                else {
                    result = hasPatternVariable(when.getFirstChild(), name)
                            || isPatternMatchedWhen(when.getLastChild(), name, true);
                }
            }
            else {
                result = hasPatternVariable(child, name);
            }
        }
        return result;
    }

    /**
     * Checks whether a pattern variable declared by a guarded pattern is in scope
     * in the guard expression.
     *
     * @param child child node on the path from the identifier.
     * @param parent guard node.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isInScopeForGuard(
            DetailAST child, DetailAST parent, String name) {
        final boolean result;
        if (child == parent.getLastChild()) {
            result = hasPatternVariable(parent.getFirstChild(), name);
        }
        else {
            result = false;
        }
        return result;
    }

    /**
     * Checks whether a pattern variable from a ternary condition is in scope
     * in the branch containing the child.
     *
     * @param child child node on the path from the identifier.
     * @param parent ternary expression node.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isInScopeForQuestion(DetailAST child, DetailAST parent, String name) {
        final boolean result;
        if (CheckUtil.isBeforeInSource(child, parent)) {
            result = false;
        }
        else {
            final DetailAST colon = parent.findFirstToken(TokenTypes.COLON);
            final boolean whenTrue = colon != null && CheckUtil.isBeforeInSource(child, colon);
            result = isPatternMatchedWhen(parent.getFirstChild(), name, whenTrue);
        }
        return result;
    }

    /**
     * Checks whether a pattern variable from an if condition is in scope
     * in the branch containing the child.
     *
     * @param child child node on the path from the identifier.
     * @param parent if statement node.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isInScopeForIf(DetailAST child, DetailAST parent, String name) {
        final DetailAST thenStatement = getBodyAfterRparen(parent);
        final DetailAST elseLiteral = parent.findFirstToken(TokenTypes.LITERAL_ELSE);
        final boolean result;
        if (Objects.equals(child, thenStatement)) {
            result = isPatternMatchedWhen(parent.findFirstToken(TokenTypes.EXPR), name, true);
        }
        else if (Objects.equals(child, elseLiteral)) {
            result = isPatternMatchedWhen(parent.findFirstToken(TokenTypes.EXPR), name, false);
        }
        else {
            result = false;
        }
        return result;
    }

    /**
     * Checks whether a pattern variable from a for condition is in scope
     * in the body or update of the loop.
     *
     * @param child child node on the path from the identifier.
     * @param parent for statement node.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isInScopeForFor(DetailAST child, DetailAST parent, String name) {
        final DetailAST forCondition = parent.findFirstToken(TokenTypes.FOR_CONDITION);
        final boolean result;
        if (forCondition == null) {
            result = false;
        }
        else {
            final DetailAST body = getBodyAfterRparen(parent);
            final DetailAST iterator = parent.findFirstToken(TokenTypes.FOR_ITERATOR);
            result = (Objects.equals(child, body) || Objects.equals(child, iterator))
                    && isPatternMatchedWhen(forCondition.findFirstToken(TokenTypes.EXPR),
                            name, true);
        }
        return result;
    }

    /**
     * Checks whether a pattern variable is in scope after a previous statement in the same block.
     *
     * @param statement statement containing the identifier.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope.
     */
    private static boolean isInScopeAfterPreviousStatement(DetailAST statement, String name) {
        boolean result = false;
        for (DetailAST previous = statement.getPreviousSibling(); previous != null && !result;
                previous = previous.getPreviousSibling()) {
            result = isIntroducedByPreviousStatement(previous, name);
        }
        return result;
    }

    /**
     * Checks whether a previous statement introduces the pattern variable
     * into the scope of the following statement.
     *
     * @param statement previous statement to check.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope after the statement.
     */
    private static boolean isIntroducedByPreviousStatement(DetailAST statement, String name) {
        final boolean result;
        if (statement.getType() == TokenTypes.LITERAL_IF) {
            result = isInScopeAfterIf(statement, name);
        }
        else if (statement.getType() == TokenTypes.LABELED_STAT) {
            final DetailAST labeled = statement.getLastChild();
            if (labeled.getType() == TokenTypes.LITERAL_IF) {
                result = isInScopeAfterIf(labeled, name);
            }
            else if (isLoop(labeled)) {
                result = isInScopeAfterLoop(labeled, name);
            }
            else {
                result = false;
            }
        }
        else if (isLoop(statement)) {
            result = isInScopeAfterLoop(statement, name);
        }
        else {
            result = false;
        }
        return result;
    }

    /**
     * Checks whether a loop statement introduces the pattern variable into the
     * scope of the statements that follow it.
     *
     * @param loop loop statement to check.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope after the loop.
     */
    private static boolean isInScopeAfterLoop(DetailAST loop, String name) {
        final DetailAST condition = getLoopCondition(loop);
        final DetailAST body = getLoopBody(loop);
        return condition != null && body != null
                && isPatternMatchedWhen(condition, name, false)
                && !hasBreakExiting(body, loop);
    }

    /**
     * Checks whether an if statement introduces the pattern variable into the
     * scope of the statements that follow it.
     *
     * @param ifStatement if statement to check.
     * @param name pattern variable name.
     * @return true if the pattern variable is in scope after the if statement.
     */
    private static boolean isInScopeAfterIf(DetailAST ifStatement, String name) {
        final DetailAST condition = ifStatement.findFirstToken(TokenTypes.EXPR);
        final DetailAST thenStatement = getBodyAfterRparen(ifStatement);
        final DetailAST elseLiteral = ifStatement.findFirstToken(TokenTypes.LITERAL_ELSE);
        boolean result = false;
        if (thenStatement != null && isTerminated(thenStatement, ifStatement)) {
            result = isPatternMatchedWhen(condition, name, false);
        }
        if (!result && elseLiteral != null
                && isTerminated(elseLiteral.getFirstChild(), ifStatement)) {
            result = isPatternMatchedWhen(condition, name, true);
        }
        return result;
    }

    /**
     * Checks whether a statement cannot reach the statement after the enclosing if.
     *
     * @param statement statement to check.
     * @param ifStatement enclosing if statement.
     * @return true if the statement cannot reach the statement after the if.
     */
    private static boolean isTerminated(DetailAST statement, DetailAST ifStatement) {
        final int type = statement.getType();
        final boolean result;
        if (type == TokenTypes.SLIST) {
            result = isBlockTerminated(statement, ifStatement);
        }
        else if (type == TokenTypes.LITERAL_RETURN || type == TokenTypes.LITERAL_THROW
                || type == TokenTypes.LITERAL_YIELD) {
            result = true;
        }
        else if (type == TokenTypes.LITERAL_BREAK) {
            result = isBreakExitingIf(statement, ifStatement);
        }
        else if (type == TokenTypes.LABELED_STAT) {
            result = isTerminated(statement.getLastChild(), ifStatement);
        }
        else if (isLoop(statement)) {
            result = isInfiniteLoopTerminated(statement);
        }
        else {
            result = false;
        }
        return result;
    }

    /**
     * Checks whether a block cannot reach the statement after the enclosing if.
     *
     * @param block block statement to check.
     * @param ifStatement enclosing if statement.
     * @return true if the block cannot reach the statement after the if.
     */
    private static boolean isBlockTerminated(DetailAST block, DetailAST ifStatement) {
        boolean result = false;
        for (DetailAST child = block.getFirstChild(); child != null && !result;
                child = child.getNextSibling()) {
            result = isTerminated(child, ifStatement);
        }
        return result;
    }

    /**
     * Checks whether a break statement exits past the enclosing if statement.
     *
     * @param breakAst break statement to check.
     * @param ifStatement enclosing if statement.
     * @return true if the break exits past the statement after the if.
     */
    private static boolean isBreakExitingIf(DetailAST breakAst, DetailAST ifStatement) {
        final DetailAST labelIdent = breakAst.findFirstToken(TokenTypes.IDENT);
        final boolean result;
        if (labelIdent == null) {
            final DetailAST target = findEnclosingBreakable(breakAst);
            result = target != null && isAncestorOf(target, ifStatement);
        }
        else {
            final DetailAST target = findEnclosingLabel(breakAst, labelIdent.getText());
            result = target != null && isAncestorOf(target, ifStatement)
                    && !isLabeledStatementOf(target, ifStatement);
        }
        return result;
    }

    /**
     * Checks whether a loop cannot complete normally.
     *
     * @param loop loop statement to check.
     * @return true if the loop is infinite and has no break exiting it.
     */
    private static boolean isInfiniteLoopTerminated(DetailAST loop) {
        final DetailAST condition = getLoopCondition(loop);
        final DetailAST body = getLoopBody(loop);
        final boolean infinite;
        if (loop.getType() == TokenTypes.LITERAL_FOR) {
            infinite = condition == null;
        }
        else {
            infinite = isTrueLiteral(condition);
        }
        return infinite && body != null && !hasBreakExiting(body, loop);
    }

    /**
     * Checks whether a loop condition is the true literal.
     *
     * @param expression condition expression, may be {@code null}.
     * @return true if the condition is the true literal.
     */
    private static boolean isTrueLiteral(@Nullable DetailAST expression) {
        DetailAST node = unwrapParens(expression);
        if (node != null && node.getType() == TokenTypes.EXPR) {
            node = unwrapParens(node.getFirstChild());
        }
        return node != null && node.getType() == TokenTypes.LITERAL_TRUE;
    }

    /**
     * Checks whether a subtree contains a break that exits the loop.
     *
     * @param ast subtree to inspect.
     * @param loop loop statement.
     * @return true if a break exits the loop.
     */
    private static boolean hasBreakExiting(DetailAST ast, DetailAST loop) {
        boolean result = false;
        if (ast.getType() == TokenTypes.LITERAL_BREAK) {
            result = isBreakExitingLoop(ast, loop);
        }
        else {
            for (DetailAST child = ast.getFirstChild(); child != null && !result;
                    child = child.getNextSibling()) {
                result = hasBreakExiting(child, loop);
            }
        }
        return result;
    }

    /**
     * Checks whether a break statement exits the given loop.
     *
     * @param breakAst break statement to check.
     * @param loop loop statement.
     * @return true if the break exits the loop.
     */
    private static boolean isBreakExitingLoop(DetailAST breakAst, DetailAST loop) {
        final DetailAST labelIdent = breakAst.findFirstToken(TokenTypes.IDENT);
        final boolean result;
        if (labelIdent == null) {
            result = findEnclosingBreakable(breakAst) == loop;
        }
        else {
            final DetailAST target = findEnclosingLabel(breakAst, labelIdent.getText());
            result = target != null && isAncestorOf(target, loop);
        }
        return result;
    }

    /**
     * Finds the nearest enclosing statement targeted by an unlabeled break.
     *
     * @param ast node to start from.
     * @return enclosing breakable statement, or {@code null} if none.
     */
    private static @Nullable DetailAST findEnclosingBreakable(DetailAST ast) {
        DetailAST result = ast.getParent();
        while (result != null && !isLoop(result)
                && result.getType() != TokenTypes.LITERAL_SWITCH) {
            result = result.getParent();
        }
        return result;
    }

    /**
     * Finds the enclosing labeled statement with the given label.
     *
     * @param ast node to start from.
     * @param label label name.
     * @return enclosing labeled statement, or {@code null} if none.
     */
    private static @Nullable DetailAST findEnclosingLabel(DetailAST ast, String label) {
        DetailAST result = ast.getParent();
        while (result != null
                && (result.getType() != TokenTypes.LABELED_STAT
                    || !label.equals(result.getFirstChild().getText()))) {
            result = result.getParent();
        }
        return result;
    }

    /**
     * Checks whether the first node is an ancestor of the second node.
     *
     * @param ancestor candidate ancestor.
     * @param ast node to inspect.
     * @return true if ancestor contains ast.
     */
    private static boolean isAncestorOf(DetailAST ancestor, DetailAST ast) {
        boolean result = false;
        for (DetailAST parent = ast.getParent(); parent != null && !result;
                parent = parent.getParent()) {
            result = parent == ancestor;
        }
        return result;
    }

    /**
     * Checks whether a labeled statement wraps the given if statement.
     *
     * @param labeled labeled statement.
     * @param ifStatement if statement.
     * @return true if the labeled statement wraps the if statement.
     */
    private static boolean isLabeledStatementOf(DetailAST labeled, DetailAST ifStatement) {
        DetailAST current = labeled.getLastChild();
        while (current != null && current.getType() == TokenTypes.LABELED_STAT) {
            current = current.getLastChild();
        }
        return current == ifStatement;
    }

    /**
     * Returns the condition of a loop statement.
     *
     * @param loop loop statement.
     * @return loop condition expression, or {@code null} if none.
     */
    private static @Nullable DetailAST getLoopCondition(DetailAST loop) {
        final DetailAST result;
        if (loop.getType() == TokenTypes.LITERAL_FOR) {
            final DetailAST forCondition = loop.findFirstToken(TokenTypes.FOR_CONDITION);
            result = forCondition == null ? null : forCondition.findFirstToken(TokenTypes.EXPR);
        }
        else {
            result = loop.findFirstToken(TokenTypes.EXPR);
        }
        return result;
    }

    /**
     * Returns the body of a loop statement.
     *
     * @param loop loop statement.
     * @return loop body, or {@code null} if none.
     */
    private static @Nullable DetailAST getLoopBody(DetailAST loop) {
        final DetailAST result;
        if (loop.getType() == TokenTypes.LITERAL_DO) {
            result = loop.getFirstChild();
        }
        else {
            result = getBodyAfterRparen(loop);
        }
        return result;
    }

    /**
     * Checks whether a statement is a loop.
     *
     * @param ast statement to check.
     * @return true if the statement is a loop.
     */
    private static boolean isLoop(DetailAST ast) {
        return ast.getType() == TokenTypes.LITERAL_WHILE
                || ast.getType() == TokenTypes.LITERAL_DO
                || ast.getType() == TokenTypes.LITERAL_FOR;
    }

    /**
     * Checks whether the expression definitely matches the pattern variable
     * when it evaluates to the given value.
     *
     * @param expression expression to inspect.
     * @param name pattern variable name.
     * @param whenTrue whether the expression evaluates to true.
     * @return true if the pattern variable is matched when the expression has the value.
     */
    private static boolean isPatternMatchedWhen(@Nullable DetailAST expression,
            String name, boolean whenTrue) {
        final DetailAST node = unwrapParens(expression);
        boolean result = false;
        if (node != null) {
            switch (node.getType()) {
                case TokenTypes.EXPR ->
                    result = isPatternMatchedWhen(node.getFirstChild(), name, whenTrue);
                case TokenTypes.LNOT ->
                    result = isPatternMatchedWhen(node.getFirstChild(), name, !whenTrue);
                case TokenTypes.LAND, TokenTypes.LOR -> {
                    final DetailAST left = unwrapParens(node.getFirstChild());
                    final DetailAST right = unwrapParensBackward(node.getLastChild());
                    final boolean leftMatched = isPatternMatchedWhen(left, name, whenTrue);
                    final boolean rightMatched = isPatternMatchedWhen(right, name, whenTrue);
                    if (whenTrue == (node.getType() == TokenTypes.LAND)) {
                        result = leftMatched || rightMatched;
                    }
                    else {
                        result = leftMatched && rightMatched;
                    }
                }
                case TokenTypes.LITERAL_INSTANCEOF ->
                    result = whenTrue && hasPatternVariable(node.getLastChild(), name);
                default -> result = false;
            }
        }
        return result;
    }

    /**
     * Checks whether a pattern variable with the given name is declared in the subtree.
     *
     * @param ast root of the subtree, may be {@code null}.
     * @param name pattern variable name.
     * @return true if a matching pattern variable is declared.
     */
    private static boolean hasPatternVariable(@Nullable DetailAST ast, String name) {
        boolean result = false;
        if (ast != null) {
            if (ast.getType() == TokenTypes.PATTERN_VARIABLE_DEF) {
                final DetailAST ident = ast.findFirstToken(TokenTypes.IDENT);
                result = ident != null && name.equals(ident.getText());
            }
            else {
                for (DetailAST child = ast.getFirstChild(); child != null && !result;
                        child = child.getNextSibling()) {
                    result = hasPatternVariable(child, name);
                }
            }
        }
        return result;
    }

    /**
     * Returns the statement after the right parenthesis of a control statement.
     *
     * @param parent control statement node.
     * @return body statement, or {@code null} if none.
     */
    private static @Nullable DetailAST getBodyAfterRparen(DetailAST parent) {
        final DetailAST result;
        final DetailAST rightParen = parent.findFirstToken(TokenTypes.RPAREN);
        if (rightParen == null) {
            result = null;
        }
        else {
            result = CheckUtil.getNextNonCommentAst(rightParen);
        }
        return result;
    }

    /**
     * Skips parenthesis tokens in the forward direction.
     *
     * @param ast node to start from, may be {@code null}.
     * @return first node that is not a parenthesis, or {@code null}.
     */
    private static @Nullable DetailAST unwrapParens(@Nullable DetailAST ast) {
        DetailAST result = ast;
        while (result != null
                && (result.getType() == TokenTypes.LPAREN
                    || result.getType() == TokenTypes.RPAREN)) {
            result = result.getNextSibling();
        }
        return result;
    }

    /**
     * Skips parenthesis tokens in the backward direction.
     *
     * @param ast node to start from, may be {@code null}.
     * @return first node that is not a parenthesis, or {@code null}.
     */
    private static @Nullable DetailAST unwrapParensBackward(@Nullable DetailAST ast) {
        DetailAST result = ast;
        while (result != null
                && (result.getType() == TokenTypes.LPAREN
                    || result.getType() == TokenTypes.RPAREN)) {
            result = result.getPreviousSibling();
        }
        return result;
    }

}
