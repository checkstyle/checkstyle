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
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CheckUtil;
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

        final DetailAST scopeRoot = findReassignmentScopeRoot(ast);

        if (scopeRoot != null) {
            final List<DetailAST> patternVariableIdents = getPatternVariableIdents(ast);
            final List<DetailAST> reassignedVariableIdents =
                    getReassignedVariableIdents(scopeRoot);

            for (DetailAST patternVariableIdent : patternVariableIdents) {
                checkForReassignment(patternVariableIdent, reassignedVariableIdents, scopeRoot);
            }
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
     * @param scopeRoot the root AST node of the reassignment scope
     * @return list of AST identifiers that represent reassigned variables
     */
    private static List<DetailAST> getReassignedVariableIdents(DetailAST scopeRoot) {

        final List<DetailAST> reassignedVariableIdents = new ArrayList<>();

        final List<DetailAST> branches =
                expandReassignmentScopes(scopeRoot);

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
     * Checks whether a pattern variable is reassigned and logs a violation.
     *
     * @param patternVariableIdent AST ident of the pattern variable
     * @param reassignedVariableIdents list of AST idents for reassigned variables
     * @param scopeRoot the root AST node of the reassignment scope
     */
    private void checkForReassignment(
            final DetailAST patternVariableIdent,
            final Iterable<DetailAST> reassignedVariableIdents,
            final DetailAST scopeRoot) {

        for (DetailAST assignTokenIdent : reassignedVariableIdents) {
            if (patternVariableIdent.getText().equals(assignTokenIdent.getText())
                    && !isShadowed(assignTokenIdent,
                            patternVariableIdent.getText(), scopeRoot)) {
                log(assignTokenIdent, MSG_KEY, assignTokenIdent.getText());
            }
        }
    }

    /**
     * Checks whether an identifier being assigned to is shadowed by a
     * variable, parameter, or field in an enclosing scope.
     *
     * @param assignTokenIdent the identifier AST being assigned to
     * @param varName name of the pattern variable
     * @param scopeRoot the root AST node of the reassignment scope
     * @return true if the identifier is shadowed in an enclosing scope
     */
    private static boolean isShadowed(final DetailAST assignTokenIdent,
                                      final String varName,
                                      final DetailAST scopeRoot) {
        boolean shadowed = false;
        final DetailAST boundary = scopeRoot.getParent();

        DetailAST current = assignTokenIdent;
        while (!current.equals(boundary)) {
            if (isScopeShadowing(current, varName, assignTokenIdent)) {
                shadowed = true;
                break;
            }
            current = current.getParent();
        }

        return shadowed;
    }

    /**
     * Checks whether an AST node defines a scope that shadows the given variable name.
     *
     * @param current the AST node of the current scope
     * @param varName the name to look for
     * @param assignTokenIdent the identifier AST being assigned to
     * @return true if the scope shadows the variable name
     */
    private static boolean isScopeShadowing(final DetailAST current,
                                            final String varName,
                                            final DetailAST assignTokenIdent) {
        final boolean shadowing;
        final int type = current.getType();
        if (type == TokenTypes.OBJBLOCK || type == TokenTypes.SLIST) {
            shadowing = hasDeclaration(current, TokenTypes.VARIABLE_DEF,
                    varName, assignTokenIdent);
        }
        else if (type == TokenTypes.LITERAL_CATCH) {
            shadowing = hasDeclaration(current, TokenTypes.PARAMETER_DEF,
                    varName, assignTokenIdent);
        }
        else if (type == TokenTypes.LITERAL_FOR) {
            final DetailAST forClause = getForClause(current);
            shadowing = forClause != null
                    && hasDeclaration(forClause, TokenTypes.VARIABLE_DEF,
                            varName, assignTokenIdent);
        }
        else {
            shadowing = hasParameter(current, varName, assignTokenIdent);
        }
        return shadowing;
    }

    /**
     * Returns the {@code FOR_EACH_CLAUSE} or {@code FOR_INIT} child of a {@code LITERAL_FOR} node.
     *
     * @param forAst the {@code LITERAL_FOR} AST node
     * @return the clause node, or {@code null} if neither is present
     */
    @Nullable
    private static DetailAST getForClause(final DetailAST forAst) {
        DetailAST clause = forAst.findFirstToken(TokenTypes.FOR_EACH_CLAUSE);
        if (clause == null) {
            clause = forAst.findFirstToken(TokenTypes.FOR_INIT);
        }
        return clause;
    }

    /**
     * Checks whether a method, constructor, or lambda has a parameter with the given name.
     *
     * @param current the AST node to check
     * @param varName the name to look for
     * @param assignTokenIdent the identifier AST being assigned to
     * @return true if a matching parameter is found
     */
    private static boolean hasParameter(final DetailAST current,
                                        final String varName,
                                        final DetailAST assignTokenIdent) {
        final boolean hasParam;
        final DetailAST parameters = current.findFirstToken(TokenTypes.PARAMETERS);
        if (parameters != null) {
            hasParam = hasDeclaration(parameters, TokenTypes.PARAMETER_DEF,
                    varName, assignTokenIdent);
        }
        else if (current.getType() == TokenTypes.LAMBDA) {
            hasParam = varName.equals(current.getFirstChild().getText());
        }
        else {
            hasParam = false;
        }
        return hasParam;
    }

    /**
     * Checks whether a parent AST node has a child of the given type with the matching identifier.
     *
     * @param parent the parent AST node
     * @param childType the token type of the child node
     * @param varName the name to look for
     * @param assignTokenIdent the identifier AST being assigned to
     * @return true if a child with the matching identifier is found
     */
    private static boolean hasDeclaration(final DetailAST parent,
                                          final int childType,
                                          final String varName,
                                          final DetailAST assignTokenIdent) {
        boolean match = false;
        for (DetailAST child = parent.getFirstChild(); child != null;
             child = child.getNextSibling()) {
            if (child.getType() == childType
                    && (parent.getType() != TokenTypes.SLIST
                        || CheckUtil.isBeforeInSource(child, assignTokenIdent))) {
                final DetailAST ident = NullUtil.notNull(child.findFirstToken(TokenTypes.IDENT));
                if (varName.equals(ident.getText())) {
                    match = true;
                    break;
                }
            }
        }
        return match;
    }

    /**
     * Finds the nearest AST node that defines the scope in which reassignment
     * of a pattern variable may occur.
     *
     * <p>
     * The scope is determined by locating the closest enclosing conditional
     * structure such as {@code if}, {@code else}, or ternary operator.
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

            if (type == TokenTypes.LITERAL_IF
                    || type == TokenTypes.LITERAL_ELSE
                    || type == TokenTypes.QUESTION) {
                result = node;
            }
        }

        return result;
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
     * </p>
     *
     * @param scopeRoot the root AST node of the reassignment scope
     * @return list of AST branches that may contain reassignments
     */
    private static List<DetailAST> expandReassignmentScopes(
            DetailAST scopeRoot) {

        final List<DetailAST> branches = new ArrayList<>();

        addBodyBranch(branches, scopeRoot);
        branches.addAll(getStatementsInExtendedScope(scopeRoot));

        return branches;
    }

    /**
     * Adds the body branch of a conditional (if/else) to the list.
     * For braced blocks, adds the SLIST. For unbraced statements,
     * adds the single statement directly.
     *
     * @param branches collection to add the body branch to
     * @param scopeRoot the if/else AST node
     */
    private static void addBodyBranch(Collection<DetailAST> branches,
            DetailAST scopeRoot) {
        if (scopeRoot.getType() == TokenTypes.LITERAL_IF) {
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
