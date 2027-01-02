///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2027 the original author or authors.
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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.puppycrawl.tools.checkstyle.FileStatefulCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CheckUtil;
import com.puppycrawl.tools.checkstyle.utils.NullUtil;
import com.puppycrawl.tools.checkstyle.utils.ScopeUtil;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * <div>
 * Checks that local variables that never have their values changed are declared final.
 * The check can be configured to also check that unchanged parameters are declared final.
 * </div>
 *
 * <p>
 * Notes:
 * When configured to check parameters, the check ignores parameters of interface
 * methods and abstract methods.
 * </p>
 *
 * @since 3.2
 */
@FileStatefulCheck
public class FinalLocalVariableCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_KEY = "final.variable";

    /**
     * Assign operator types.
     */
    private static final BitSet ASSIGN_OPERATOR_TYPES = TokenUtil.asBitSet(
        TokenTypes.POST_INC,
        TokenTypes.POST_DEC,
        TokenTypes.ASSIGN,
        TokenTypes.PLUS_ASSIGN,
        TokenTypes.MINUS_ASSIGN,
        TokenTypes.STAR_ASSIGN,
        TokenTypes.DIV_ASSIGN,
        TokenTypes.MOD_ASSIGN,
        TokenTypes.SR_ASSIGN,
        TokenTypes.BSR_ASSIGN,
        TokenTypes.SL_ASSIGN,
        TokenTypes.BAND_ASSIGN,
        TokenTypes.BXOR_ASSIGN,
        TokenTypes.BOR_ASSIGN,
        TokenTypes.INC,
        TokenTypes.DEC
    );

    /**
     * Loop types.
     */
    private static final BitSet LOOP_TYPES = TokenUtil.asBitSet(
        TokenTypes.LITERAL_FOR,
        TokenTypes.LITERAL_WHILE,
        TokenTypes.LITERAL_DO
    );

    /**
     * Try types.
     */
    private static final BitSet TRY_TYPES = TokenUtil.asBitSet(TokenTypes.LITERAL_TRY);

    /** Branch of a conditional expression: the condition itself. */
    private static final int QUESTION_CONDITION_BRANCH = 0;

    /** Branch of a conditional expression: the branch taken when the condition is true. */
    private static final int QUESTION_THEN_BRANCH = 1;

    /** Branch of a conditional expression: the branch taken when the condition is false. */
    private static final int QUESTION_ELSE_BRANCH = 2;

    /** Branch of an if statement: the branch taken when the condition is true. */
    private static final int IF_THEN_BRANCH = 1;

    /** Branch of an if statement: the branch taken when the condition is false. */
    private static final int IF_ELSE_BRANCH = 2;

    /** Scope Deque. */
    private final Deque<ScopeData> scopeStack = new ArrayDeque<>();

    /**
     * Control whether to check
     * <a href="https://docs.oracle.com/javase/specs/jls/se11/html/jls-14.html#jls-14.14.2">
     * enhanced for-loop</a> variable.
     */
    private boolean validateEnhancedForLoopVariable;

    /**
     * Control whether to check
     * <a href="https://docs.oracle.com/javase/specs/jls/se21/preview/specs/unnamed-jls.html">
     * unnamed variables</a>.
     */
    private boolean validateUnnamedVariables;

    /**
     * Creates a new {@code FinalLocalVariableCheck} instance.
     */
    public FinalLocalVariableCheck() {
        // no code by default
    }

    /**
     * Setter to control whether to check
     * <a href="https://docs.oracle.com/javase/specs/jls/se11/html/jls-14.html#jls-14.14.2">
     * enhanced for-loop</a> variable.
     *
     * @param validateEnhancedForLoopVariable whether to check for-loop variable
     * @since 6.5
     */
    public final void setValidateEnhancedForLoopVariable(boolean validateEnhancedForLoopVariable) {
        this.validateEnhancedForLoopVariable = validateEnhancedForLoopVariable;
    }

    /**
     * Setter to control whether to check
     * <a href="https://docs.oracle.com/javase/specs/jls/se21/preview/specs/unnamed-jls.html">
     * unnamed variables</a>.
     *
     * @param validateUnnamedVariables whether to check unnamed variables
     * @since 10.18.0
     */
    public final void setValidateUnnamedVariables(boolean validateUnnamedVariables) {
        this.validateUnnamedVariables = validateUnnamedVariables;
    }

    @Override
    public int[] getRequiredTokens() {
        return new int[] {
            TokenTypes.IDENT,
            TokenTypes.CTOR_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.SLIST,
            TokenTypes.OBJBLOCK,
            TokenTypes.COMPACT_COMPILATION_UNIT,
            TokenTypes.LITERAL_BREAK,
            TokenTypes.LITERAL_FOR,
            TokenTypes.EXPR,
        };
    }

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.IDENT,
            TokenTypes.CTOR_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.SLIST,
            TokenTypes.OBJBLOCK,
            TokenTypes.COMPACT_COMPILATION_UNIT,
            TokenTypes.LITERAL_BREAK,
            TokenTypes.LITERAL_FOR,
            TokenTypes.VARIABLE_DEF,
            TokenTypes.EXPR,
        };
    }

    @Override
    public int[] getAcceptableTokens() {
        return new int[] {
            TokenTypes.IDENT,
            TokenTypes.CTOR_DEF,
            TokenTypes.METHOD_DEF,
            TokenTypes.SLIST,
            TokenTypes.OBJBLOCK,
            TokenTypes.COMPACT_COMPILATION_UNIT,
            TokenTypes.LITERAL_BREAK,
            TokenTypes.LITERAL_FOR,
            TokenTypes.VARIABLE_DEF,
            TokenTypes.PARAMETER_DEF,
            TokenTypes.EXPR,
        };
    }

    @Override
    public void beginTree(DetailAST rootAST) {
        scopeStack.clear();
    }

    // -@cs[CyclomaticComplexity] The only optimization which can be done here is moving CASE-block
    // expressions to separate methods, but that will not increase readability.
    @Override
    public void visitToken(DetailAST ast) {
        switch (ast.getType()) {
            case TokenTypes.COMPACT_COMPILATION_UNIT, TokenTypes.OBJBLOCK,
                 TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF, TokenTypes.LITERAL_FOR ->
                scopeStack.push(new ScopeData());

            case TokenTypes.SLIST -> {
                if (ast.getParent().getType() != TokenTypes.CASE_GROUP
                    || ast.getParent().getParent()
                    .findFirstToken(TokenTypes.CASE_GROUP) == ast.getParent()) {
                    scopeStack.push(new ScopeData());
                }
            }

            case TokenTypes.PARAMETER_DEF -> {
                if (!isInLambda(ast)
                        && ast.findFirstToken(TokenTypes.MODIFIERS)
                            .findFirstToken(TokenTypes.FINAL) == null
                        && !isInMethodWithoutBody(ast)
                        && !isMultipleTypeCatch(ast)
                        && !CheckUtil.isReceiverParameter(ast)) {
                    insertParameter(ast);
                }
            }

            case TokenTypes.VARIABLE_DEF -> {
                if (ast.getParent().getType() != TokenTypes.OBJBLOCK
                        && ast.findFirstToken(TokenTypes.MODIFIERS)
                            .findFirstToken(TokenTypes.FINAL) == null
                        && !isVariableInForInit(ast)
                        && shouldCheckEnhancedForLoopVariable(ast)
                        && shouldCheckUnnamedVariable(ast)) {
                    insertVariable(ast);
                }
            }

            case TokenTypes.IDENT -> {
                final int parentType = ast.getParent().getType();
                if (isAssignOperator(parentType) && ast.getPreviousSibling() == null) {
                    final Optional<FinalVariableCandidate> candidate = getFinalCandidate(ast);
                    if (candidate.isPresent()) {
                        determineAssignmentConditions(ast, candidate.orElseThrow());
                    }
                    removeFinalVariableCandidateFromStack(ast);
                }
            }

            case TokenTypes.LITERAL_BREAK, TokenTypes.EXPR -> {
                // no code by default
            }

            default -> throw new IllegalStateException("Incorrect token type: " + ast.getType());
        }
    }

    @Override
    public void leaveToken(DetailAST ast) {
        Map<String, FinalVariableCandidate> scope = null;
        final DetailAST parentAst = ast.getParent();
        switch (ast.getType()) {
            case TokenTypes.OBJBLOCK, TokenTypes.CTOR_DEF, TokenTypes.METHOD_DEF,
                 TokenTypes.LITERAL_FOR ->
                scope = scopeStack.pop().scope;

            case TokenTypes.SLIST -> {
                if (parentAst.getType() != TokenTypes.CASE_GROUP
                    || findLastCaseGroupWhichContainsSlist(parentAst.getParent())
                    == parentAst) {
                    scope = scopeStack.pop().scope;
                }
            }

            default -> {
                // do nothing
            }
        }

        if (scope != null) {
            for (FinalVariableCandidate candidate : scope.values()) {
                final DetailAST ident = candidate.variableIdent;
                log(ident, MSG_KEY, ident.getText());
            }
        }
    }

    /**
     * Determines identifier assignment conditions (assigned or already assigned).
     *
     * @param ident identifier.
     * @param candidate final local variable candidate.
     */
    private static void determineAssignmentConditions(DetailAST ident,
                                               FinalVariableCandidate candidate) {
        if (candidate.assigned
                && !isMutuallyExclusiveWithPreviousAssignments(ident, candidate)) {
            candidate.alreadyAssigned = true;
        }
        candidate.assigned = true;
        candidate.assignments.add(ident);
    }

    /**
     * Checks whether every previous assignment of the same variable is mutually
     * exclusive with this assignment, so the variable is still assigned only once
     * on every execution path. Assignments in opposite branches of the same
     * conditional expression, in the then and else branches of the same if
     * statement, or in different rules of the same switch are
     * mutually exclusive. A previous assignment anywhere else, for example before
     * the if statement or switch, runs on the same path as this assignment and
     * is not excused by an assignment in an opposite branch.
     *
     * @param ident identifier.
     * @param candidate final local variable candidate.
     * @return true if there is at least one previous assignment and every
     *     previous assignment is mutually exclusive with this assignment.
     */
    private static boolean isMutuallyExclusiveWithPreviousAssignments(DetailAST ident,
            FinalVariableCandidate candidate) {
        return candidate.assignments.stream()
            .allMatch(previous -> isMutuallyExclusive(ident, previous));
    }

    /**
     * Checks whether two assignments of the same variable cannot both run on
     * the same execution path.
     *
     * @param ident identifier of the current assignment.
     * @param previous identifier of a previous assignment.
     * @return true if the assignments are mutually exclusive.
     */
    private static boolean isMutuallyExclusive(DetailAST ident, DetailAST previous) {
        return isInOppositeQuestionBranches(ident, previous)
            || isInOppositeIfBranches(ident, previous)
            || isInDifferentSwitchBranches(ident, previous)
            || isPreviousAssignmentBeforeAbruptExit(ident, previous);
    }

    /**
     * Checks whether two assignments sit in opposite branches of one conditional expression.
     *
     * @param ident identifier of the current assignment.
     * @param previous identifier of a previous assignment.
     * @return true if both assignments are in opposite branches of one conditional expression.
     */
    private static boolean isInOppositeQuestionBranches(DetailAST ident, DetailAST previous) {
        final Map<DetailAST, Integer> branches = new HashMap<>();
        for (DetailAST token = ident; token != null; token = token.getParent()) {
            if (token.getType() == TokenTypes.QUESTION) {
                branches.put(token, getQuestionBranch(token, ident));
            }
        }
        boolean result = false;
        for (DetailAST token = previous; token != null && !result;
                token = token.getParent()) {
            final Integer branch = branches.get(token);
            if (branch != null) {
                final int otherBranch = getQuestionBranch(token, previous);
                // The branches are opposite exactly when one of them is the then
                // branch and the other one is the else branch, which is when the
                // two branch constants add up to the sum of both of them.
                result = branch + otherBranch == QUESTION_THEN_BRANCH + QUESTION_ELSE_BRANCH;
            }
        }
        return result;
    }

    /**
     * Checks whether two assignments sit in the then and else branches of one if statement.
     * An assignment in the condition of the if statement runs before either branch, so it is
     * not mutually exclusive with an assignment in a branch.
     *
     * @param ident identifier of the current assignment.
     * @param previous identifier of a previous assignment.
     * @return true if both assignments are in opposite branches of one if statement.
     */
    private static boolean isInOppositeIfBranches(DetailAST ident, DetailAST previous) {
        final Map<DetailAST, Integer> branches = new HashMap<>();
        for (DetailAST token = ident; token != null; token = token.getParent()) {
            if (token.getType() == TokenTypes.LITERAL_IF) {
                branches.put(token, getIfBranch(token, ident));
            }
        }
        boolean result = false;
        for (DetailAST token = previous; token != null && !result;
                token = token.getParent()) {
            final Integer branch = branches.get(token);
            if (branch != null) {
                final int otherBranch = getIfBranch(token, previous);
                result = branch + otherBranch == IF_THEN_BRANCH + IF_ELSE_BRANCH;
            }
        }
        return result;
    }

    /**
     * Determines the branch of an if statement a node sits in. A node inside
     * the else part is in the else branch, a node inside the then block is in
     * the then branch, and any other node is in the condition.
     *
     * @param ifAst LITERAL_IF token.
     * @param node node inside the if statement.
     * @return the branch constant for the node.
     */
    private static int getIfBranch(DetailAST ifAst, DetailAST node) {
        DetailAST child = node;
        while (child.getParent() != ifAst) {
            child = child.getParent();
        }
        int branch = QUESTION_CONDITION_BRANCH;
        if (child.getType() == TokenTypes.LITERAL_ELSE) {
            branch = IF_ELSE_BRANCH;
        }
        else if (child.getType() == TokenTypes.SLIST) {
            branch = IF_THEN_BRANCH;
        }
        return branch;
    }

    /**
     * Checks whether two assignments sit in different rules of one switch.
     * An assignment in the selector of the switch runs before any rule, so it
     * is not mutually exclusive with an assignment inside one of them.
     *
     * @param ident identifier of the current assignment.
     * @param previous identifier of a previous assignment.
     * @return true if both assignments are in different branches of one switch.
     */
    private static boolean isInDifferentSwitchBranches(DetailAST ident, DetailAST previous) {
        final Map<DetailAST, DetailAST> branches = new LinkedHashMap<>();
        for (DetailAST token = ident; token != null; token = token.getParent()) {
            branches.put(token, getSwitchBranch(token, ident));
        }
        boolean result = false;
        for (Map.Entry<DetailAST, DetailAST> entry : branches.entrySet()) {
            if (!result && isInside(previous, entry.getKey())) {
                final DetailAST otherBranch = getSwitchBranch(entry.getKey(), previous);
                result = otherBranch != entry.getKey() && entry.getValue() != otherBranch;
            }
        }
        return result;
    }

    /**
     * Checks whether a previous assignment sits in a block that exits with a
     * break, return or throw after the assignment, so the previous assignment
     * cannot reach this assignment. A break only excuses an assignment that
     * is still inside the switch or loop the break exits, as an assignment
     * after that switch or loop runs on the same path as the previous one.
     * A return or throw does not excuse an assignment in a catch or finally
     * block, as those blocks still run after it.
     *
     * @param ident identifier of the current assignment.
     * @param previous identifier of a previous assignment.
     * @return true if the previous assignment cannot reach this assignment.
     */
    private static boolean isPreviousAssignmentBeforeAbruptExit(DetailAST ident,
            DetailAST previous) {
        boolean result = false;
        for (DetailAST token = previous; token != null; token = token.getParent()) {
            if (result) {
                break;
            }
            if (token.getType() == TokenTypes.SLIST && !isInside(ident, token)) {
                DetailAST child = previous;
                while (child.getParent() != token) {
                    child = child.getParent();
                }
                for (DetailAST sibling = child.getNextSibling(); sibling != null;
                        sibling = sibling.getNextSibling()) {
                    if (result) {
                        break;
                    }
                    if (sibling.getType() == TokenTypes.LITERAL_BREAK) {
                        result = isInside(ident, getBreakTarget(sibling));
                    }
                    else if (TokenUtil.isOfType(sibling, TokenTypes.LITERAL_RETURN,
                            TokenTypes.LITERAL_THROW)) {
                        result = !isInSpecificCodeBlocks(ident, TokenTypes.LITERAL_CATCH,
                                TokenTypes.LITERAL_FINALLY);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Determines the switch or loop a break statement exits.
     *
     * @param breakAst LITERAL_BREAK token.
     * @return the switch or loop token the break exits, or null if there is none.
     */
    private static DetailAST getBreakTarget(DetailAST breakAst) {
        DetailAST result = null;
        DetailAST token = breakAst;
        while (result == null) {
            token = token.getParent();
            if (TokenUtil.isOfType(token, TokenTypes.LITERAL_SWITCH, TokenTypes.LITERAL_FOR,
                    TokenTypes.LITERAL_WHILE, TokenTypes.LITERAL_DO,
                    TokenTypes.LABELED_STAT)) {
                result = token;
            }
        }
        return result;
    }

    /**
     * Checks whether a node sits inside an ancestor token.
     *
     * @param node node to check.
     * @param ancestor ancestor token, or null.
     * @return true if the node sits inside the ancestor token.
     */
    private static boolean isInside(DetailAST node, DetailAST ancestor) {
        boolean result = false;
        for (DetailAST token = node; token != null && !result; token = token.getParent()) {
            result = token == ancestor;
        }
        return result;
    }

    /**
     * Determines the rule of a switch a node sits in. Case groups are not
     * returned, as assignments in different case groups can both run when
     * execution falls through from one case group to the next.
     *
     * @param switchAst LITERAL_SWITCH token.
     * @param node node inside the switch.
     * @return the SWITCH_RULE token containing the node, or the switch token
     *     itself if the node is not inside a rule of this switch.
     */
    private static DetailAST getSwitchBranch(DetailAST switchAst, DetailAST node) {
        DetailAST result = switchAst;
        for (DetailAST token = node; token != switchAst;
                token = token.getParent()) {
            if (token.getType() == TokenTypes.SWITCH_RULE
                    && token.getParent() == switchAst) {
                result = token;
                break;
            }
        }
        return result;
    }

    /**
     * Determines the branch of a conditional expression a node sits in. A node before the QUESTION
     * token in the source is in the condition, a node after the COLON token in the source is in the
     * else branch, and any other node is in the then branch. The source positions decide, as
     * wrapping parentheses around an assignment in the condition sit as siblings of the assignment,
     * so the assignment is not the first child of the QUESTION token there.
     *
     * @param question QUESTION token.
     * @param node node inside the conditional expression.
     * @return the branch constant for the node.
     */
    private static int getQuestionBranch(DetailAST question, DetailAST node) {
        final DetailAST colon = NullUtil.notNull(question.findFirstToken(TokenTypes.COLON));
        int result = 0;
        if (CheckUtil.isBeforeInSource(question, node)) {
            result++;
        }
        if (CheckUtil.isBeforeInSource(colon, node)) {
            result++;
        }
        return result;
    }

    /**
     * Checks whether the scope of a node is restricted to a specific code blocks.
     *
     * @param node node.
     * @param blockTypes int array of all block types to check.
     * @return true if the scope of a node is restricted to specific code block types.
     */
    private static boolean isInSpecificCodeBlocks(DetailAST node, int... blockTypes) {
        boolean returnValue = false;
        for (int blockType : blockTypes) {
            for (DetailAST token = node; token != null; token = token.getParent()) {
                final int type = token.getType();
                if (type == blockType) {
                    returnValue = true;
                    break;
                }
            }
        }
        return returnValue;
    }

    /**
     * Gets final variable candidate for ast.
     *
     * @param ast ast.
     * @return Optional of {@link FinalVariableCandidate} for ast from scopeStack.
     */
    private Optional<FinalVariableCandidate> getFinalCandidate(DetailAST ast) {
        Optional<FinalVariableCandidate> result = Optional.empty();
        final Iterator<ScopeData> iterator = scopeStack.descendingIterator();
        while (iterator.hasNext() && result.isEmpty()) {
            final ScopeData scopeData = iterator.next();
            result = scopeData.findFinalVariableCandidateForAst(ast);
        }
        return result;
    }

    /**
     * Returns the last token of type {@link TokenTypes#CASE_GROUP} which contains
     * {@link TokenTypes#SLIST}.
     *
     * @param literalSwitchAst ast node of type {@link TokenTypes#LITERAL_SWITCH}
     * @return the matching token, or null if no match
     */
    private static DetailAST findLastCaseGroupWhichContainsSlist(DetailAST literalSwitchAst) {
        DetailAST returnValue = null;
        for (DetailAST astIterator = literalSwitchAst.getFirstChild(); astIterator != null;
             astIterator = astIterator.getNextSibling()) {
            if (astIterator.findFirstToken(TokenTypes.SLIST) != null) {
                returnValue = astIterator;
            }
        }
        return returnValue;
    }

    /**
     * Determines whether enhanced for-loop variable should be checked or not.
     *
     * @param ast The ast to compare.
     * @return true if enhanced for-loop variable should be checked.
     */
    private boolean shouldCheckEnhancedForLoopVariable(DetailAST ast) {
        return validateEnhancedForLoopVariable
                || ast.getParent().getType() != TokenTypes.FOR_EACH_CLAUSE;
    }

    /**
     * Determines whether unnamed variable should be checked or not.
     *
     * @param ast The ast to compare.
     * @return true if unnamed variable should be checked.
     */
    private boolean shouldCheckUnnamedVariable(DetailAST ast) {
        return validateUnnamedVariables
                 || !"_".equals(TokenUtil.getIdent(ast).getText());
    }

    /**
     * Insert a parameter at the topmost scope stack.
     *
     * @param ast parameter definition AST, but not receiver parameter.
     */
    private void insertParameter(DetailAST ast) {
        final Map<String, FinalVariableCandidate> scope = scopeStack.peek().scope;
        final DetailAST astNode = TokenUtil.getIdent(ast);
        final FinalVariableCandidate candidate = new FinalVariableCandidate(astNode);
        candidate.initialized = true;
        scope.put(astNode.getText(), candidate);
    }

    /**
     * Insert a variable at the topmost scope stack.
     *
     * @param variableAst the variable to insert.
     */
    private void insertVariable(DetailAST variableAst) {
        final Map<String, FinalVariableCandidate> scope = scopeStack.peek().scope;
        final DetailAST astNode = TokenUtil.getIdent(variableAst);
        final FinalVariableCandidate candidate = new FinalVariableCandidate(astNode);
        // for-each variables are implicitly assigned
        candidate.assigned = variableAst.getParent().getType() == TokenTypes.FOR_EACH_CLAUSE;
        candidate.initialized = candidate.assigned;
        if (!candidate.initialized) {
            candidate.initialized = isInitialized(variableAst);
        }
        scope.put(astNode.getText(), candidate);
    }

    /**
     * Check if VARIABLE_DEF is initialized or not.
     *
     * @param ast VARIABLE_DEF to be checked
     * @return true if initialized
     */
    private static boolean isInitialized(DetailAST ast) {
        return ast.getLastChild().getType() == TokenTypes.ASSIGN;
    }

    /**
     * Removes the final variable candidate from the Stack.
     *
     * @param ast variable to remove.
     */
    private void removeFinalVariableCandidateFromStack(DetailAST ast) {
        final Iterator<ScopeData> iterator = scopeStack.descendingIterator();
        while (iterator.hasNext()) {
            final ScopeData scopeData = iterator.next();
            final Map<String, FinalVariableCandidate> scope = scopeData.scope;
            final FinalVariableCandidate candidate = scope.get(ast.getText());
            DetailAST storedVariable = null;
            if (candidate != null) {
                storedVariable = candidate.variableIdent;
            }
            if (storedVariable != null && isSameVariables(storedVariable, ast)) {
                if (shouldRemoveFinalVariableCandidate(candidate, ast)) {
                    scope.remove(ast.getText());
                }
                break;
            }
        }
    }

    /**
     * Check if given parameter definition is a multiple type catch.
     *
     * @param parameterDefAst parameter definition
     * @return true if it is a multiple type catch, false otherwise
     */
    private static boolean isMultipleTypeCatch(DetailAST parameterDefAst) {
        final DetailAST typeAst = parameterDefAst.findFirstToken(TokenTypes.TYPE);
        return typeAst.findFirstToken(TokenTypes.BOR) != null;
    }

    /**
     * Whether the final variable candidate should be removed from the list of final local variable
     * candidates. A candidate that is already assigned on the same execution path, or that was
     * initialized at declaration like a parameter, cannot be declared final. A candidate declared
     * outside a loop and assigned inside the loop also cannot be declared final, as the assignment
     * can run more than once, unless the loop is exited after the assignment or a return or throw
     * statement right after the assignment leaves the method before the loop can iterate again.
     *
     * @param candidate the final variable candidate.
     * @param ast the variable ast.
     * @return true, if the variable should be removed.
     */
    private static boolean shouldRemoveFinalVariableCandidate(FinalVariableCandidate candidate,
            DetailAST ast) {
        final DetailAST currAstLoopAstParent = getParentOfType(ast, LOOP_TYPES);
        final DetailAST currVarLoopAstParent =
                getParentOfType(candidate.variableIdent, LOOP_TYPES);
        return candidate.alreadyAssigned || candidate.initialized
            || currAstLoopAstParent != currVarLoopAstParent
                && !isAssignmentFollowedByLoopExit(ast, currVarLoopAstParent)
                && !isAssignmentFollowedByAbruptCompletion(ast, currAstLoopAstParent);
    }

    /**
     * Whether the assignment statement is followed in the same block, after only expression
     * statements and variable definitions, by an unlabeled {@code break} which exits the loop
     * directly nested in the loop of the variable declaration and is not inside a try statement
     * within the exited loop, so the assignment cannot be executed more than once.
     *
     * @param ast the assigned variable ast.
     * @param variableLoop the loop containing the variable declaration, or null.
     * @return true, if the loop is exited after the assignment.
     */
    private static boolean isAssignmentFollowedByLoopExit(DetailAST ast, DetailAST variableLoop) {
        DetailAST nextStatement = ast.getParent().getParent();
        while (TokenUtil.isOfType(nextStatement,
                TokenTypes.EXPR, TokenTypes.SEMI, TokenTypes.VARIABLE_DEF)) {
            nextStatement = nextStatement.getNextSibling();
        }
        return TokenUtil.isOfType(nextStatement, TokenTypes.LITERAL_BREAK)
            && nextStatement.findFirstToken(TokenTypes.IDENT) == null
            && !isInSpecificCodeBlocks(nextStatement, TokenTypes.LITERAL_SWITCH)
            && getParentOfType(getParentOfType(nextStatement, TRY_TYPES), LOOP_TYPES)
                != getParentOfType(nextStatement, LOOP_TYPES)
            && getParentOfType(getParentOfType(nextStatement, LOOP_TYPES).getParent(), LOOP_TYPES)
                == variableLoop;
    }

    /**
     * Get the ast node of one of the given types that is the ancestor of the current ast node,
     * or the node itself, if there is no such node, null is returned.
     *
     * @param ast ast node, or null
     * @param types token types to look for
     * @return ast node of one of the given types that is the ancestor of the current ast node,
     *         null if no such node exists
     */
    private static DetailAST getParentOfType(DetailAST ast, BitSet types) {
        DetailAST parent = ast;
        while (parent != null
            && !types.get(parent.getType())) {
            parent = parent.getParent();
        }
        return parent;
    }

    /**
     * Checks whether the assignment is followed by a return or throw statement before
     * the enclosing loop can iterate again, so the assignment cannot be executed more
     * than once. Only statements in the same block flow are considered: the search
     * climbs out of nested blocks, if statements and try statements, but it stops
     * at the enclosing loop.
     *
     * @param ident identifier of the assignment.
     * @param loopAst the enclosing loop of the assignment.
     * @return true if a return or throw statement follows the assignment.
     */
    private static boolean isAssignmentFollowedByAbruptCompletion(DetailAST ident,
                                                                  DetailAST loopAst) {
        DetailAST statement = ident;
        while (statement != loopAst
            && statement.getParent().getType() != TokenTypes.SLIST) {
            statement = statement.getParent();
        }
        boolean result = false;
        while (!result && statement != loopAst) {
            final DetailAST slist = statement.getParent();
            DetailAST nextStatement = null;
            if (slist.getType() == TokenTypes.SLIST) {
                result = hasAbruptCompletionAfter(statement, loopAst);
                DetailAST container = slist.getParent();
                if (container.getType() == TokenTypes.LITERAL_ELSE) {
                    container = container.getParent();
                }
                if (TokenUtil.isOfType(container.getType(),
                        TokenTypes.LITERAL_IF, TokenTypes.LITERAL_TRY)) {
                    nextStatement = container;
                }
            }
            if (nextStatement == null) {
                break;
            }
            statement = nextStatement;
        }
        return result;
    }

    /**
     * Checks whether a return or throw statement follows the given statement in the same block,
     * with no break or continue statement in between. A break or continue between the
     * assignment and the return or throw can transfer control out of the enclosing loop
     * or back to its start, so the assignment can be executed again.
     *
     * @param statement statement to start from.
     * @param loopAst the enclosing loop of the statement.
     * @return true if a return or throw statement follows the statement.
     */
    private static boolean hasAbruptCompletionAfter(DetailAST statement, DetailAST loopAst) {
        boolean result = false;
        boolean done = false;
        DetailAST sibling = statement;
        while (!done && sibling.getNextSibling() != null) {
            sibling = sibling.getNextSibling();
            if (containsBreakOrContinue(sibling)) {
                done = true;
            }
            else if (sibling.getType() == TokenTypes.LITERAL_RETURN
                    || sibling.getType() == TokenTypes.LITERAL_THROW) {
                result = !canResumeAfterAbruptCompletion(sibling, loopAst);
                done = true;
            }
        }
        return result;
    }

    /**
     * Checks whether the ast contains a break or continue statement.
     *
     * @param ast ast to check.
     * @return true if a break or continue statement is found.
     */
    private static boolean containsBreakOrContinue(DetailAST ast) {
        boolean result = ast.getType() == TokenTypes.LITERAL_BREAK
                || ast.getType() == TokenTypes.LITERAL_CONTINUE;
        DetailAST child = ast.getFirstChild();
        while (!result && child != null) {
            result = containsBreakOrContinue(child);
            child = child.getNextSibling();
        }
        return result;
    }

    /**
     * Checks whether execution can resume in the enclosing loop after a return
     * or throw statement inside a try statement. A catch block can resume
     * execution in the loop, and a break or continue statement in a finally
     * block can resume execution after either statement. A return statement
     * in a try statement with only a finally block still leaves the loop, as
     * the finally block runs and then the return completes.
     *
     * @param ast return or throw statement to check.
     * @param loopAst the enclosing loop of the ast.
     * @return true if execution can resume in the enclosing loop.
     */
    private static boolean canResumeAfterAbruptCompletion(DetailAST ast, DetailAST loopAst) {
        boolean result = false;
        for (DetailAST parent = ast; parent != loopAst; parent = parent.getParent()) {
            if (parent.getType() == TokenTypes.LITERAL_TRY) {
                final DetailAST finallyAst = parent.findFirstToken(TokenTypes.LITERAL_FINALLY);
                final boolean finallyBreak = finallyAst != null
                    && containsBreakOrContinue(finallyAst);
                result = finallyBreak || parent.findFirstToken(TokenTypes.LITERAL_CATCH) != null;
                if (result) {
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Is Arithmetic operator.
     *
     * @param parentType token AST
     * @return true is token type is in arithmetic operator
     */
    private static boolean isAssignOperator(int parentType) {
        return ASSIGN_OPERATOR_TYPES.get(parentType);
    }

    /**
     * Checks if current variable is defined in
     *  {@link TokenTypes#FOR_INIT for-loop init}. For example:
     *
     * <p>
     * {@code
     * for (int i = 0, j = 0; i < j; i++) { . . . }
     * }
     * </p>
     * {@code i, j} are defined in {@code TokenTypes#FOR_INIT for-loop init}
     *
     * @param variableDef variable definition node.
     * @return true if variable is defined in {@code TokenTypes#FOR_INIT for-loop init}
     */
    private static boolean isVariableInForInit(DetailAST variableDef) {
        return variableDef.getParent().getType() == TokenTypes.FOR_INIT;
    }

    /**
     * Checks if a parameter is within a method that has no implementation body.
     *
     * @param parameterDefAst the AST node representing the parameter definition
     * @return true if the parameter is in a method without a body
     */
    private static boolean isInMethodWithoutBody(DetailAST parameterDefAst) {
        final DetailAST methodDefAst = parameterDefAst.getParent().getParent();
        return methodDefAst.findFirstToken(TokenTypes.SLIST) == null;
    }

    /**
     * Check if current param is lambda's param.
     *
     * @param paramDef {@link TokenTypes#PARAMETER_DEF parameter def}.
     * @return true if current param is lambda's param.
     */
    private static boolean isInLambda(DetailAST paramDef) {
        return paramDef.getParent().getParent().getType() == TokenTypes.LAMBDA;
    }

    /**
     * Find the Class, Constructor, Enum, Method, Record, or Field in which it is defined.
     *
     * @param ast Variable for which we want to find the scope in which it is defined
     * @return ast The Class or Constructor or Method or Record in which it is defined.
     */
    private static DetailAST findFirstUpperNamedBlock(DetailAST ast) {
        DetailAST astTraverse = ast;
        while (!TokenUtil.isOfType(astTraverse, TokenTypes.METHOD_DEF, TokenTypes.CLASS_DEF,
                TokenTypes.ENUM_DEF, TokenTypes.CTOR_DEF, TokenTypes.COMPACT_CTOR_DEF,
                TokenTypes.RECORD_DEF)
                && !ScopeUtil.isClassFieldDef(astTraverse)) {
            astTraverse = astTraverse.getParent();
        }
        return astTraverse;
    }

    /**
     * Check if both the Variables are same.
     *
     * @param ast1 Variable to compare
     * @param ast2 Variable to compare
     * @return true if both the variables are same, otherwise false
     */
    private static boolean isSameVariables(DetailAST ast1, DetailAST ast2) {
        final DetailAST classOrMethodOfAst1 =
            findFirstUpperNamedBlock(ast1);
        final DetailAST classOrMethodOfAst2 =
            findFirstUpperNamedBlock(ast2);
        return classOrMethodOfAst1 == classOrMethodOfAst2;
    }

    /**
     * Holder for the scope data.
     */
    private static final class ScopeData {

        /** Contains variable definitions. */
        private final Map<String, FinalVariableCandidate> scope = new HashMap<>();

        /**
         * Creates a new {@code ScopeData} instance.
         */
        private ScopeData() {
            // no code by default
        }

        /**
         * Searches for final local variable candidate for ast in the scope.
         *
         * @param ast ast.
         * @return Optional of {@link FinalVariableCandidate}.
         */
        /* package */ Optional<FinalVariableCandidate>
            findFinalVariableCandidateForAst(DetailAST ast) {
            Optional<FinalVariableCandidate> result = Optional.empty();
            DetailAST storedVariable = null;
            final Optional<FinalVariableCandidate> candidate =
                Optional.ofNullable(scope.get(ast.getText()));
            if (candidate.isPresent()) {
                storedVariable = candidate.orElseThrow().variableIdent;
            }
            if (storedVariable != null && isSameVariables(storedVariable, ast)) {
                result = candidate;
            }
            return result;
        }

    }

    /** Represents information about final local variable candidate. */
    private static final class FinalVariableCandidate {

        /** Identifier token. */
        private final DetailAST variableIdent;
        /** Identifiers of assignments of the variable, in source order. */
        private final List<DetailAST> assignments = new ArrayList<>();
        /** Whether the variable is assigned. */
        private boolean assigned;
        /** Whether the variable is already assigned. */
        private boolean alreadyAssigned;
        /** Whether the variable was initialized at declaration. */
        private boolean initialized;

        /**
         * Creates new instance.
         *
         * @param variableIdent variable identifier.
         */
        private FinalVariableCandidate(DetailAST variableIdent) {
            this.variableIdent = variableIdent;
        }

    }

}
