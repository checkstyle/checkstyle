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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.NullUtil;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * <div>
 * Checks for assignment of pattern variables.
 * </div>
 *
 * <p>
 * Pattern variable assignment is considered bad programming practice. The pattern variable
 * is meant to be a direct reference to the object being matched. Reassigning it can break this
 * connection and mislead readers.
 * </p>
 *
 * @since 10.26.0
 */
@StatelessCheck
public class PatternVariableAssignmentCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message in "messages.properties" file.
     */
    public static final String MSG_KEY = "pattern.variable.assignment";

    /**
     * The set of all valid types of ASSIGN token for this check.
     */
    private static final Set<Integer> ASSIGN_TOKEN_TYPES = Set.of(
        TokenTypes.ASSIGN, TokenTypes.PLUS_ASSIGN, TokenTypes.MINUS_ASSIGN, TokenTypes.STAR_ASSIGN,
        TokenTypes.DIV_ASSIGN, TokenTypes.MOD_ASSIGN, TokenTypes.SR_ASSIGN, TokenTypes.BSR_ASSIGN,
        TokenTypes.SL_ASSIGN, TokenTypes.BAND_ASSIGN, TokenTypes.BXOR_ASSIGN,
        TokenTypes.BOR_ASSIGN, TokenTypes.INC, TokenTypes.POST_INC, TokenTypes.DEC,
        TokenTypes.POST_DEC);

    /** Nested control-flow token types that scope an inner {@code break}. */
    private static final Set<Integer> NESTED_CONTROL_FLOW_TOKENS = Set.of(
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_DO,
            TokenTypes.LITERAL_SWITCH,
            TokenTypes.LAMBDA,
            TokenTypes.CLASS_DEF,
            TokenTypes.METHOD_DEF
    );

    /**
     * Creates a new {@code PatternVariableAssignmentCheck} instance.
     */
    public PatternVariableAssignmentCheck() {
        // no code by default
    }

    @Override
    public int[] getRequiredTokens() {
        return new int[] {TokenTypes.LITERAL_INSTANCEOF};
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
    public void visitToken(DetailAST ast) {

        final List<DetailAST> patternVariableIdents = getPatternVariableIdents(ast);
        final List<DetailAST> reassignedVariableIdents = getReassignedVariableIdents(ast);

        for (DetailAST patternVariableIdent : patternVariableIdents) {
            checkForReassignment(patternVariableIdent, reassignedVariableIdents);
        }
    }

    /**
     * Gets the list of all pattern variable idents in instanceof expression.
     *
     * @param ast ast tree of instanceof to get the list from.
     * @return list of pattern variables.
     */
    private static List<DetailAST> getPatternVariableIdents(DetailAST ast) {

        final DetailAST outermostPatternVariable =
            ast.findFirstToken(TokenTypes.PATTERN_VARIABLE_DEF);

        final DetailAST recordPatternDef;
        if (ast.getType() == TokenTypes.LITERAL_INSTANCEOF) {
            recordPatternDef = ast.findFirstToken(TokenTypes.RECORD_PATTERN_DEF);
        }
        else {
            recordPatternDef = ast;
        }

        final List<DetailAST> patternVariableIdentsArray = new ArrayList<>();

        if (outermostPatternVariable != null) {
            patternVariableIdentsArray.add(
                outermostPatternVariable.findFirstToken(TokenTypes.IDENT));
        }
        else if (recordPatternDef != null) {
            final DetailAST recordPatternComponents = recordPatternDef
                .findFirstToken(TokenTypes.RECORD_PATTERN_COMPONENTS);

            if (recordPatternComponents != null) {
                for (DetailAST innerPatternVariable = recordPatternComponents.getFirstChild();
                     innerPatternVariable != null;
                     innerPatternVariable = innerPatternVariable.getNextSibling()) {

                    if (innerPatternVariable.getType() == TokenTypes.PATTERN_VARIABLE_DEF) {
                        patternVariableIdentsArray.add(
                            innerPatternVariable.findFirstToken(TokenTypes.IDENT));
                    }
                    else {
                        patternVariableIdentsArray.addAll(
                            getPatternVariableIdents(innerPatternVariable));
                    }

                }
            }

        }
        return patternVariableIdentsArray;
    }

    /**
     * Gets the list of AST branches of reassigned variable identifiers.
     *
     * @param ast ast tree of checked instanceof statement
     * @return list of AST identifiers that represent reassigned variables
     */
    private static List<DetailAST> getReassignedVariableIdents(DetailAST ast) {

        final List<DetailAST> reassignedVariableIdents = new ArrayList<>();
        final DetailAST scopeRoot = findReassignmentScopeRoot(ast);

        if (scopeRoot != null) {

            final List<DetailAST> branches =
                    expandReassignmentScopes(ast, scopeRoot);

            for (DetailAST branch : branches) {
                for (DetailAST expressionBranch = branch;
                     expressionBranch != null;
                     expressionBranch = shiftToNextTraversedBranch(
                             expressionBranch, branch)) {

                    final DetailAST assignToken =
                            getMatchedAssignToken(expressionBranch);

                    if (assignToken != null) {
                        reassignedVariableIdents.add(assignToken.getFirstChild());
                    }
                }
            }
        }

        return reassignedVariableIdents;
    }

    /**
     * Gets statements that follow the conditional where pattern variable scope extends.
     * Only returns top-level statements that are siblings of the conditional, excluding
     * statements nested in control structures like while loops.
     *
     * @param conditionalStatement The if statement.
     * @return List of statement nodes in the extended scope.
     */
    private static List<DetailAST> getStatementsInExtendedScope(DetailAST conditionalStatement) {
        final List<DetailAST> statements = new ArrayList<>();

        DetailAST nextSibling = conditionalStatement.getNextSibling();

        while (nextSibling != null) {
            final int type = nextSibling.getType();
            if (type == TokenTypes.EXPR || type == TokenTypes.LITERAL_RETURN
                    || type == TokenTypes.LITERAL_IF) {
                statements.add(nextSibling);
            }
            else if (type != TokenTypes.SEMI) {
                break;
            }
            nextSibling = nextSibling.getNextSibling();
        }

        return statements;
    }

    /**
     * Shifts once to the next possible branch within traverse trajectory.
     *
     * @param ast AST branch to shift from.
     * @param boundAst AST Branch that the traverse cannot further extend to.
     * @return the AST tree of next possible branch within traverse trajectory.
     */
    private static @Nullable DetailAST shiftToNextTraversedBranch(DetailAST ast,
            DetailAST boundAst) {
        DetailAST newAst = ast;

        if (ast.getFirstChild() != null) {
            newAst = ast.getFirstChild();
        }
        else {
            while (newAst.getNextSibling() == null && !newAst.equals(boundAst)) {
                newAst = newAst.getParent();
            }
            if (newAst.equals(boundAst)) {
                newAst = null;
            }
            else {
                newAst = newAst.getNextSibling();
            }
        }

        return newAst;
    }

    /**
     * Gets the type of ASSIGN tokens that particularly matches with what follows the preceding
     * branch.
     *
     * @param preAssignBranch branch that precedes the branch of ASSIGN token types.
     * @return type of ASSIGN token.
     */
    private static @Nullable DetailAST getMatchedAssignToken(DetailAST preAssignBranch) {
        DetailAST matchedAssignToken = null;

        for (int assignType : ASSIGN_TOKEN_TYPES) {
            matchedAssignToken = preAssignBranch.findFirstToken(assignType);
            if (matchedAssignToken != null) {
                break;
            }
        }

        return matchedAssignToken;
    }

    /**
     * Checks whether a pattern variable is reassigned and logs a violation if so.
     *
     * @param patternVariableIdent AST ident of the pattern variable
     * @param reassignedVariableIdents list of AST idents that represent reassigned variables
     */
    private void checkForReassignment(
            DetailAST patternVariableIdent,
            Iterable<DetailAST> reassignedVariableIdents) {

        for (DetailAST assignTokenIdent : reassignedVariableIdents) {
            if (patternVariableIdent.getText().equals(assignTokenIdent.getText())) {
                log(assignTokenIdent, MSG_KEY, assignTokenIdent.getText());
            }
        }
    }

    /**
     * Finds the nearest AST node that defines the scope in which reassignment
     * of a pattern variable may occur.
     *
     * <p>
     * The scope is determined by locating the closest enclosing conditional
     * structure such as {@code if}, {@code else}, ternary operator, or loop
     * whose condition declares the pattern variable.
     * </p>
     *
     * @param ast the AST node to start searching from
     * @return the AST node representing the reassignment scope root,
     *         or {@code null} if none is found
     */
    private static @Nullable DetailAST findReassignmentScopeRoot(DetailAST ast) {

        DetailAST result = null;

        for (DetailAST node = ast; node != null && result == null;
             node = node.getParent()) {

            final int type = node.getType();

            if (type == TokenTypes.LITERAL_FOR && !isInForCondition(ast, node)) {
                // Pattern variables introduced in FOR_INIT or FOR_ITERATOR are
                // not governed by the loop condition's flow scope.
                break;
            }
            else if (isConditionalScopeRoot(type)) {
                result = node;
            }
        }

        return result;
    }

    /**
     * Checks whether the given token type is a conditional or loop construct
     * that may declare a pattern variable in its condition.
     *
     * @param type token type
     * @return {@code true} if the token introduces a conditional scope
     */
    private static boolean isConditionalScopeRoot(int type) {
        return type == TokenTypes.LITERAL_IF
                || type == TokenTypes.LITERAL_ELSE
                || type == TokenTypes.QUESTION
                || type == TokenTypes.LITERAL_WHILE
                || type == TokenTypes.LITERAL_FOR
                || type == TokenTypes.LITERAL_DO;
    }

    /**
     * Checks whether the instanceof expression is inside the condition of a
     * for loop, rather than its initializer or iterator.
     *
     * @param ast the AST node of the instanceof expression
     * @param forNode the enclosing for loop AST node
     * @return {@code true} if the instanceof expression is in FOR_CONDITION
     */
    private static boolean isInForCondition(DetailAST ast, DetailAST forNode) {
        DetailAST child = ast;
        while (child.getParent() != forNode) {
            child = child.getParent();
        }
        return child.getType() == TokenTypes.FOR_CONDITION;
    }

    /**
     * Evaluates JLS flow-scoping for a pattern variable declared inside a loop's
     * condition expression.
     *
     * @param instanceofAst the {@code LITERAL_INSTANCEOF} AST node
     * @param loopNode the enclosing {@code while}, {@code for}, or {@code do} AST node
     * @return a two-element boolean array {@code [inScopeWhenTrue, inScopeWhenFalse]}
     */
    private static boolean[] evaluateLoopConditionScope(
            DetailAST instanceofAst, DetailAST loopNode) {
        final DetailAST conditionExpr = getLoopConditionExpr(loopNode);
        boolean inWhenTrue = true;
        boolean inWhenFalse = false;

        for (DetailAST node = instanceofAst.getParent();
             node != conditionExpr;
             node = node.getParent()) {
            final int type = node.getType();
            if (type == TokenTypes.LNOT) {
                final boolean previousTrue = inWhenTrue;
                inWhenTrue = inWhenFalse;
                inWhenFalse = previousTrue;
            }
            else if (type == TokenTypes.LAND) {
                inWhenFalse = false;
            }
            else if (type == TokenTypes.LOR) {
                inWhenTrue = false;
            }
            else {
                inWhenTrue = false;
                inWhenFalse = false;
                break;
            }
        }

        return new boolean[] {inWhenTrue, inWhenFalse};
    }

    /**
     * Returns the condition {@code EXPR} node of a {@code while}, {@code for},
     * or {@code do} loop.
     *
     * @param loopNode the loop AST node
     * @return the condition expression AST node
     */
    private static DetailAST getLoopConditionExpr(DetailAST loopNode) {
        final DetailAST condition;
        if (loopNode.getType() == TokenTypes.LITERAL_FOR) {
            final DetailAST forCondition =
                    NullUtil.notNull(loopNode.findFirstToken(TokenTypes.FOR_CONDITION));
            condition = NullUtil.notNull(forCondition.findFirstToken(TokenTypes.EXPR));
        }
        else {
            condition = NullUtil.notNull(loopNode.findFirstToken(TokenTypes.EXPR));
        }
        return condition;
    }

    /**
     * Returns {@code true} if the given loop body contains a {@code break}
     * statement that can exit the loop without falling through the condition.
     *
     * @param loopNode the loop AST node
     * @return {@code true} if a break targets or exits the loop
     */
    private static boolean hasBreakTargetingLoop(DetailAST loopNode) {
        final DetailAST body = getLoopBody(loopNode);
        return body.getType() == TokenTypes.LITERAL_BREAK
                || !NESTED_CONTROL_FLOW_TOKENS.contains(body.getType())
                && containsBreak(body, Set.of());
    }

    /**
     * Recursively checks whether an AST subtree contains a {@code break}
     * statement that exits the enclosing loop, before hitting a nested
     * control-flow boundary. A {@code break} carrying a label that targets
     * an inner labeled statement (for example, a labeled block) does not
     * exit the loop and is ignored.
     *
     * @param node the AST node to inspect
     * @param ignoredLabels labels of inner labeled statements in scope
     * @return {@code true} if a loop-exiting break is found
     */
    private static boolean containsBreak(DetailAST node, Set<String> ignoredLabels) {
        boolean found = false;
        for (DetailAST child = node.getFirstChild();
             child != null && !found;
             child = child.getNextSibling()) {
            final int type = child.getType();
            if (type == TokenTypes.LITERAL_BREAK) {
                found = isLoopExitingBreak(child, ignoredLabels);
            }
            else if (type == TokenTypes.LABELED_STAT) {
                final Set<String> labels = new HashSet<>(ignoredLabels);
                labels.add(NullUtil.notNull(child.findFirstToken(TokenTypes.IDENT)).getText());
                found = containsBreak(child, labels);
            }
            else if (!NESTED_CONTROL_FLOW_TOKENS.contains(type)) {
                found = containsBreak(child, ignoredLabels);
            }
        }
        return found;
    }

    /**
     * Checks whether a {@code break} statement exits the enclosing loop,
     * as opposed to targeting an inner labeled statement.
     *
     * @param breakNode the {@code LITERAL_BREAK} AST node
     * @param ignoredLabels labels of inner labeled statements in scope
     * @return {@code true} if the break is unlabeled or targets another label
     */
    private static boolean isLoopExitingBreak(DetailAST breakNode, Set<String> ignoredLabels) {
        final DetailAST labelIdent = breakNode.findFirstToken(TokenTypes.IDENT);
        return labelIdent == null || !ignoredLabels.contains(labelIdent.getText());
    }

    /**
     * Returns the body AST node of a {@code while}, {@code for}, or {@code do} loop.
     *
     * @param loopNode the loop AST node
     * @return the loop body AST node
     */
    private static DetailAST getLoopBody(DetailAST loopNode) {
        final DetailAST body;
        if (loopNode.getType() == TokenTypes.LITERAL_DO) {
            body = NullUtil.notNull(loopNode.getFirstChild());
        }
        else {
            body = TokenUtil.findFirstTokenByPredicate(loopNode,
                    node -> node.getType() == TokenTypes.RPAREN)
                    .map(DetailAST::getNextSibling)
                    .orElse(loopNode);
        }
        return body;
    }

    /**
     * Expands the reassignment scope root into concrete AST branches
     * that may contain reassigned pattern variables.
     *
     * <p>
     * For ternary expressions, the conditional expression itself is
     * treated as the reassignment scope. For {@code if} / {@code else}
     * statements, the method includes the statement list and any
     * subsequent statements where the pattern variable remains in scope.
     * For loops, the body (and {@code for} iterator) is included when the
     * condition introduces the pattern variable when true (excluding
     * {@code do-while}), and statements after the loop are included when the
     * condition introduces it when false and the loop has no {@code break}.
     * </p>
     *
     * @param instanceofAst the {@code LITERAL_INSTANCEOF} AST node
     * @param scopeRoot the root AST node of the reassignment scope
     * @return list of AST branches that may contain reassignments
     */
    private static List<DetailAST> expandReassignmentScopes(
            DetailAST instanceofAst, DetailAST scopeRoot) {

        final List<DetailAST> branches = new ArrayList<>();
        final int type = scopeRoot.getType();

        if (isLoopToken(type)) {
            addLoopBranches(branches, instanceofAst, scopeRoot);
        }
        else {
            addBodyBranch(branches, scopeRoot);
            if (type == TokenTypes.LITERAL_IF || type == TokenTypes.LITERAL_ELSE) {
                branches.addAll(getStatementsInExtendedScope(scopeRoot));
            }
        }

        return branches;
    }

    /**
     * Checks whether the given token type is a loop construct.
     *
     * @param type token type
     * @return {@code true} if the token is {@code while}, {@code for}, or {@code do}
     */
    private static boolean isLoopToken(int type) {
        return type == TokenTypes.LITERAL_WHILE
                || type == TokenTypes.LITERAL_FOR
                || type == TokenTypes.LITERAL_DO;
    }

    /**
     * Adds the loop branches (body and/or post-loop statements) in which the
     * pattern variable is in flow scope, based on the loop condition.
     *
     * @param branches collection to add the branches to
     * @param instanceofAst the {@code LITERAL_INSTANCEOF} AST node
     * @param scopeRoot the loop AST node
     */
    private static void addLoopBranches(Collection<DetailAST> branches,
            DetailAST instanceofAst, DetailAST scopeRoot) {
        final int type = scopeRoot.getType();
        final boolean[] scope = evaluateLoopConditionScope(instanceofAst, scopeRoot);
        final boolean inBody = type != TokenTypes.LITERAL_DO && scope[0];
        final boolean afterLoop = scope[1] && !hasBreakTargetingLoop(scopeRoot);
        if (inBody) {
            branches.add(getLoopBody(scopeRoot));
            if (type == TokenTypes.LITERAL_FOR) {
                branches.add(NullUtil.notNull(
                        scopeRoot.findFirstToken(TokenTypes.FOR_ITERATOR)));
            }
        }
        if (afterLoop) {
            branches.addAll(getStatementsInExtendedScope(scopeRoot));
        }
    }

    /**
     * Adds the body branch of a conditional (if/else/ternary) to the list.
     * For braced blocks, adds the SLIST. For unbraced statements,
     * adds the single statement directly.
     *
     * @param branches collection to add the body branch to
     * @param scopeRoot the if/else/ternary AST node
     */
    private static void addBodyBranch(Collection<DetailAST> branches,
            DetailAST scopeRoot) {
        final int type = scopeRoot.getType();
        if (type == TokenTypes.LITERAL_IF) {
            final DetailAST body = TokenUtil.findFirstTokenByPredicate(scopeRoot,
                    node -> node.getType() == TokenTypes.RPAREN)
                    .map(DetailAST::getNextSibling)
                    .orElse(scopeRoot);
            branches.add(body);
        }
        else {
            branches.add(scopeRoot);
        }
    }

}
