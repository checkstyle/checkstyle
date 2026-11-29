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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

/**
 * <div>
 * Checks that exception throw statements use context variables.
 * </div>
 *
 * <p>
 * Rationale: When throwing a new exception, it is recommended to include contextual
 * information in the new exception constructor (such as method parameters, local
 * variables, or fields). Failing to include context makes troubleshooting and debugging
 * production issues significantly harder.
 * </p>
 *
 * <p>
 * In catch blocks, every throw of a new exception is checked. Outside catch blocks,
 * only throws in conditional branches ({@code if}, {@code switch}, {@code for},
 * {@code while}, {@code do}) are checked: the branch exists because of a specific
 * value, so the message should say which value caused it. Only a message that is
 * fixed text is checked: a string literal, a concatenation of string literals, or
 * a compile-time constant string. A message that is computed by a method call, or
 * held in a variable, is not checked. A message that names a variable of the
 * branch condition already carries that context and is not reported. A throw in
 * a branch that only tests that a value is null or empty is not reported either:
 * there is no value to report, so the message cannot carry per-invocation
 * context. A throw with no message argument is still reported.
 * </p>
 *
 * @since 14.4.0
 */
@StatelessCheck
public class ExceptionThrowShouldUseContextCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_KEY = "exception.throw.should.use.context";

    /**
     * The name of the length method or field.
     */
    private static final String LENGTH = "length";

    /**
     * The text of the zero literal.
     */
    private static final String ZERO = "0";

    /**
     * A single word in a message: a run of identifier characters.
     */
    private static final Pattern WORD_PATTERN = Pattern.compile("[A-Za-z0-9_$]+");

    /**
     * Token types that declare a type scope: a class, record, interface, or enum.
     */
    private static final Set<Integer> TYPE_SCOPE_TYPES = Set.of(
            TokenTypes.CLASS_DEF, TokenTypes.RECORD_DEF, TokenTypes.INTERFACE_DEF,
            TokenTypes.ENUM_DEF);

    /**
     * Token types that declare a method-like scope: a method, a constructor, a
     * compact constructor, or a lambda.
     */
    private static final Set<Integer> METHOD_SCOPE_TYPES = Set.of(
            TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF, TokenTypes.COMPACT_CTOR_DEF,
            TokenTypes.LAMBDA);

    /**
     * Token types that declare a conditional branch: an if, switch, for, while,
     * or do-while statement.
     */
    private static final Set<Integer> BRANCH_TYPES = Set.of(
            TokenTypes.LITERAL_IF, TokenTypes.LITERAL_SWITCH, TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_WHILE, TokenTypes.LITERAL_DO);

    /**
     * Token types that make up the header of a {@code for} statement: the init,
     * the condition, the iterator, and the for-each clause.
     */
    private static final Set<Integer> FOR_HEADER_TYPES = Set.of(
            TokenTypes.FOR_INIT, TokenTypes.FOR_CONDITION, TokenTypes.FOR_ITERATOR,
            TokenTypes.FOR_EACH_CLAUSE);

    /**
     * Token types that stop the search for an enclosing static initializer: a
     * method or a class boundary. An anonymous class has no class token, so a
     * method boundary is the only stop inside one.
     */
    private static final Set<Integer> STATIC_INIT_BOUNDARY_TYPES = Set.of(
            TokenTypes.METHOD_DEF, TokenTypes.CLASS_DEF);

    /**
     * Creates a new {@code ExceptionThrowShouldUseContextCheck} instance.
     */
    public ExceptionThrowShouldUseContextCheck() {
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
            TokenTypes.LITERAL_THROW,
        };
    }

    @Override
    public void visitToken(DetailAST ast) {
        final DetailAST catchAst = findEnclosingCatch(ast);
        if (catchAst != null) {
            final DetailAST paramDef = catchAst.findFirstToken(TokenTypes.PARAMETER_DEF);
            final DetailAST paramIdent = paramDef.findFirstToken(TokenTypes.IDENT);
            final String catchParamName = paramIdent.getText();
            if (isThrowWithoutContext(ast, catchParamName, catchAst)) {
                log(ast, MSG_KEY);
            }
        }
        else if (isThrowWithoutContextOutsideCatch(ast)) {
            log(ast, MSG_KEY);
        }
    }

    /**
     * Checks if a throw statement throws a new exception without using context variables.
     *
     * @param throwAst throw statement ast
     * @param catchParamName name of the catch parameter
     * @param catchAst enclosing catch ast
     * @return true if the throw statement throws a new exception without using context variables
     */
    private static boolean isThrowWithoutContext(DetailAST throwAst, String catchParamName,
                                                 DetailAST catchAst) {
        boolean result = false;
        final DetailAST expr = throwAst.getFirstChild();
        final DetailAST thrownExpr = expr.getFirstChild();
        if (thrownExpr.getType() == TokenTypes.LITERAL_NEW) {
            final Set<String> contextVars = collectContextVariables(catchAst,
                    catchParamName);
            if (!contextVars.isEmpty()) {
                final DetailAST elist = thrownExpr.findFirstToken(TokenTypes.ELIST);
                result = !containsAnyVariable(elist, contextVars, catchParamName);
            }
        }
        return result;
    }

    /**
     * Finds the catch block directly enclosing a throw statement, if any. A throw
     * inside a nested class, record, interface, enum, method, constructor, or
     * lambda belongs to that nested scope, not to an enclosing catch.
     *
     * @param throwAst throw statement AST node
     * @return the enclosing catch AST node, or null if there is none
     */
    private static DetailAST findEnclosingCatch(DetailAST throwAst) {
        DetailAST result = null;
        DetailAST current = throwAst;
        boolean searching = true;
        while (searching && current != null) {
            current = current.getParent();
            if (current != null) {
                final int type = current.getType();
                if (type == TokenTypes.LITERAL_CATCH) {
                    result = current;
                    searching = false;
                }
                else if (TYPE_SCOPE_TYPES.contains(type)
                        || METHOD_SCOPE_TYPES.contains(type)) {
                    searching = false;
                }
            }
        }
        return result;
    }

    /**
     * Checks if a throw statement outside any catch block throws a new exception
     * without using context variables. Only throws in conditional branches are
     * checked: the branch exists because of a specific value, so the message
     * should say which value caused it.
     *
     * @param throwAst throw statement ast
     * @return true if the throw statement throws a new exception without using context
     */
    private static boolean isThrowWithoutContextOutsideCatch(DetailAST throwAst) {
        boolean result = false;
        final DetailAST expr = throwAst.getFirstChild();
        final DetailAST thrownExpr = expr.getFirstChild();
        if (thrownExpr.getType() == TokenTypes.LITERAL_NEW) {
            final DetailAST branch = findEnclosingBranch(throwAst);
            if (branch != null) {
                final DetailAST forCondition =
                        branch.findFirstToken(TokenTypes.FOR_CONDITION);
                final boolean conditionlessFor = forCondition != null
                        && forCondition.getFirstChild() == null;
                if (!conditionlessFor) {
                    final DetailAST elist = thrownExpr.findFirstToken(TokenTypes.ELIST);
                    final Set<String> constantNames =
                            collectConstantStringFieldNames(throwAst);
                    final DetailAST enclosingClass = findEnclosingClassLike(throwAst);
                    final Set<String> contextVars =
                            collectContextVariablesOutsideCatch(throwAst, constantNames);
                    final boolean staticMessage = isStaticMessageExpression(elist,
                            constantNames, enclosingClass);
                    if (staticMessage
                            && !contextVars.isEmpty()
                            && !isNullOrEmptyBranch(branch, elist)
                            && !containsAnyVariable(elist, contextVars, "")) {
                        final Set<String> branchVars = collectBranchVariables(branch);
                        result = !messageNamesBranchVariable(elist, branchVars);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Finds the nearest conditional branch enclosing a throw statement, if any.
     * A throw inside a nested class, record, interface, enum, method, constructor,
     * or lambda belongs to that nested scope, not to an enclosing branch.
     *
     * @param throwAst throw statement AST node
     * @return the enclosing branch AST node, or null if there is none
     */
    private static DetailAST findEnclosingBranch(DetailAST throwAst) {
        DetailAST result = null;
        DetailAST current = throwAst;
        boolean searching = true;
        while (searching && current != null) {
            current = current.getParent();
            if (current != null) {
                final int type = current.getType();
                if (BRANCH_TYPES.contains(type)) {
                    result = current;
                    searching = false;
                }
                else if (TYPE_SCOPE_TYPES.contains(type)
                        || METHOD_SCOPE_TYPES.contains(type)) {
                    searching = false;
                }
            }
        }
        return result;
    }

    /**
     * Collects the variable names referenced by a branch condition or selector: the
     * condition of an {@code if}, {@code while}, or {@code do} statement, the selector
     * of a {@code switch} statement, or the header of a {@code for} statement.
     *
     * @param branch branch AST node
     * @return set of variable names referenced by the branch condition or selector
     */
    private static Set<String> collectBranchVariables(DetailAST branch) {
        final Set<String> branchVars = new HashSet<>();
        if (branch.getType() == TokenTypes.LITERAL_FOR) {
            for (DetailAST child = branch.getFirstChild(); child != null;
                    child = child.getNextSibling()) {
                final int type = child.getType();
                if (FOR_HEADER_TYPES.contains(type)) {
                    collectIdents(child, branchVars);
                }
            }
        }
        else {
            final DetailAST condition = branch.findFirstToken(TokenTypes.EXPR);
            collectIdents(condition, branchVars);
        }
        return branchVars;
    }

    /**
     * Recursively collects all identifier names in an AST subtree.
     *
     * @param node AST node to search
     * @param variables set to add identifier names to
     */
    private static void collectIdents(DetailAST node, Set<String> variables) {
        for (DetailAST child = node.getFirstChild(); child != null;
                child = child.getNextSibling()) {
            if (child.getType() == TokenTypes.IDENT) {
                variables.add(child.getText());
            }
            else {
                collectIdents(child, variables);
            }
        }
    }

    /**
     * Finds the nearest enclosing method, constructor, or lambda of a throw statement.
     * The search stops at a nested type, so a throw inside a nested type is never
     * attributed to an enclosing method.
     *
     * @param node starting AST node
     * @return the nearest method-like AST node, or null if there is none
     */
    private static DetailAST findNearestMethodScope(DetailAST node) {
        DetailAST result = null;
        DetailAST current = node;
        boolean searching = true;
        while (searching && current != null) {
            current = current.getParent();
            if (current != null) {
                final int type = current.getType();
                if (METHOD_SCOPE_TYPES.contains(type)) {
                    result = current;
                    searching = false;
                }
                else if (TYPE_SCOPE_TYPES.contains(type)) {
                    searching = false;
                }
            }
        }
        return result;
    }

    /**
     * Collects all available context variables in scope for a throw statement outside
     * any catch block: parameters and local variables of the nearest enclosing method,
     * constructor, or lambda, and applicable enclosing class fields. Compile-time
     * constant strings are not context: they never vary per invocation, so a message
     * that is only such a constant does not carry context.
     *
     * @param throwAst throw statement AST node
     * @param constantNames names of compile-time constant string fields in scope
     * @return set of available context variable names
     */
    private static Set<String> collectContextVariablesOutsideCatch(DetailAST throwAst,
            Set<String> constantNames) {
        final Set<String> contextVars = new HashSet<>();
        final DetailAST scope = findNearestMethodScope(throwAst);
        if (scope != null) {
            collectParameters(scope, contextVars);
            collectLocals(scope, throwAst, scope, contextVars);
        }
        final DetailAST enclosingClass = findEnclosingClassLike(throwAst);
        final List<DetailAST> methodScopes = findEnclosingMethodScopes(throwAst);
        final boolean isStaticMethod =
                isInStaticInit(throwAst) || isStaticScope(methodScopes);
        collectFields(enclosingClass, contextVars, isStaticMethod);
        if (!isStaticMethod && isInnerClass(enclosingClass)) {
            final DetailAST outerClass = findEnclosingClassLike(enclosingClass);
            collectFields(outerClass, contextVars, false);
        }
        contextVars.removeAll(constantNames);
        return contextVars;
    }

    /**
     * Checks whether a throw statement sits inside a static initializer block,
     * without crossing a method or class boundary.
     *
     * @param throwAst throw statement AST node
     * @return true if the throw is inside a static initializer block
     */
    private static boolean isInStaticInit(DetailAST throwAst) {
        boolean inStaticInit = false;
        DetailAST initCurrent = throwAst;
        boolean scanning = true;
        while (scanning && initCurrent != null) {
            initCurrent = initCurrent.getParent();
            if (initCurrent != null) {
                final int type = initCurrent.getType();
                if (type == TokenTypes.STATIC_INIT) {
                    inStaticInit = true;
                    scanning = false;
                }
                else if (STATIC_INIT_BOUNDARY_TYPES.contains(type)) {
                    scanning = false;
                }
            }
        }
        return inStaticInit;
    }

    /**
     * Checks if any string literal in an exception constructor names a branch
     * variable as a whole word. A message that names the variable of the
     * enclosing branch condition already carries that context.
     *
     * @param node AST node to search
     * @param branchVars set of branch variable names
     * @return true if a string literal names a branch variable
     */
    private static boolean messageNamesBranchVariable(DetailAST node,
                                                      Set<String> branchVars) {
        final Set<String> lowerVars = branchVars.stream()
                .map(variable -> variable.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
        boolean result = false;
        for (DetailAST child = node.getFirstChild(); child != null && !result;
                child = child.getNextSibling()) {
            if (child.getType() == TokenTypes.STRING_LITERAL) {
                final Matcher matcher = WORD_PATTERN.matcher(child.getText());
                while (!result && matcher.find()) {
                    result = lowerVars.contains(matcher.group().toLowerCase(Locale.ROOT));
                }
            }
            else {
                result = messageNamesBranchVariable(child, branchVars);
            }
        }
        return result;
    }

    /**
     * Checks if an AST node contains any identifier from the variable set, excluding a given name.
     *
     * @param node AST node to search
     * @param variables set of variable names
     * @param excludedName identifier name to exclude
     * @return true if any variable is found
     */
    private static boolean containsAnyVariable(DetailAST node, Set<String> variables,
                                               String excludedName) {
        boolean result = false;
        for (DetailAST child = node.getFirstChild(); child != null && !result;
                child = child.getNextSibling()) {
            if (child.getType() == TokenTypes.IDENT) {
                result = !excludedName.equals(child.getText())
                        && variables.contains(child.getText());
            }
            else {
                result = containsAnyVariable(child, variables, excludedName);
            }
        }
        return result;
    }

    /**
     * Collects all available context variables in scope: parameters, local variables outside
     * the catch block, applicable enclosing class fields, and variables initialized with context
     * inside the catch block.
     *
     * @param catchAst catch AST node
     * @param catchParamName catch parameter name
     * @return set of available context variable names
     */
    private static Set<String> collectContextVariables(DetailAST catchAst,
                                                       String catchParamName) {
        final Set<String> contextVars = new HashSet<>();
        final List<DetailAST> methodScopes = findEnclosingMethodScopes(catchAst);
        for (DetailAST methodScope : methodScopes) {
            collectParameters(methodScope, contextVars);
            collectLocals(methodScope, catchAst, methodScope, contextVars);
        }
        final DetailAST enclosingClass = findEnclosingClassLike(catchAst);
        final boolean isStaticMethod = isStaticScope(methodScopes);
        collectFields(enclosingClass, contextVars, isStaticMethod);
        if (!isStaticMethod && isInnerClass(enclosingClass)) {
            final DetailAST outerClass = findEnclosingClassLike(enclosingClass);
            collectFields(outerClass, contextVars, false);
        }
        final DetailAST slist = catchAst.findFirstToken(TokenTypes.SLIST);
        for (DetailAST child = slist.getFirstChild(); child != null;
             child = child.getNextSibling()) {
            if (child.getType() == TokenTypes.VARIABLE_DEF) {
                final DetailAST assign = child.findFirstToken(TokenTypes.ASSIGN);
                if (assign != null && containsAnyVariable(assign, contextVars,
                        catchParamName)) {
                    final DetailAST ident = child.findFirstToken(TokenTypes.IDENT);
                    contextVars.add(ident.getText());
                }
            }
        }
        return contextVars;
    }

    /**
     * Finds all enclosing method-like scopes (methods, constructors, or lambdas).
     *
     * @param node starting AST node
     * @return list of enclosing method-like AST nodes
     */
    private static List<DetailAST> findEnclosingMethodScopes(DetailAST node) {
        final List<DetailAST> scopes = new ArrayList<>();
        DetailAST current = node;
        boolean methodScopeFound = false;
        while (!methodScopeFound && current.getType() != TokenTypes.OBJBLOCK
                && current.getType() != TokenTypes.COMPACT_COMPILATION_UNIT) {
            final int type = current.getType();
            switch (type) {
                case TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF,
                        TokenTypes.COMPACT_CTOR_DEF -> {
                    scopes.add(current);
                    methodScopeFound = true;
                }
                case TokenTypes.LAMBDA -> {
                    scopes.add(current);
                    current = current.getParent();
                }
                default -> current = current.getParent();
            }
        }
        return scopes;
    }

    /**
     * Checks if any of the enclosing method scopes is declared static.
     *
     * @param methodScopes method-like scopes
     * @return true if any enclosing scope is static
     */
    private static boolean isStaticScope(Iterable<DetailAST> methodScopes) {
        boolean result = false;
        for (DetailAST scope : methodScopes) {
            final DetailAST modifiers = scope.findFirstToken(TokenTypes.MODIFIERS);
            if (modifiers != null && modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null) {
                result = true;
                break;
            }
        }
        return result;
    }

    /**
     * Collects parameters from a method, constructor, or lambda. A compact constructor
     * of a record takes the record components as its parameters.
     *
     * @param methodAst method-like AST node
     * @param contextVars set to add parameter names to
     */
    private static void collectParameters(DetailAST methodAst, Set<String> contextVars) {
        if (methodAst.getType() == TokenTypes.COMPACT_CTOR_DEF) {
            final DetailAST recordDef = methodAst.getParent().getParent();
            final DetailAST recordComponents =
                    recordDef.findFirstToken(TokenTypes.RECORD_COMPONENTS);
            for (DetailAST comp = recordComponents.getFirstChild();
                 comp != null;
                 comp = comp.getNextSibling()) {
                if (comp.getType() == TokenTypes.RECORD_COMPONENT_DEF) {
                    final DetailAST ident = comp.findFirstToken(TokenTypes.IDENT);
                    contextVars.add(ident.getText());
                }
            }
        }
        else {
            final DetailAST parameters = methodAst.findFirstToken(TokenTypes.PARAMETERS);
            if (parameters != null) {
                for (DetailAST param = parameters.getFirstChild();
                     param != null;
                     param = param.getNextSibling()) {
                    final DetailAST ident = param.findFirstToken(TokenTypes.IDENT);
                    // commas and receiver parameter have no identifier
                    if (ident != null) {
                        contextVars.add(ident.getText());
                    }
                }
            }
            else {
                final DetailAST singleParam = methodAst.findFirstToken(TokenTypes.IDENT);
                contextVars.add(singleParam.getText());
            }
        }
    }

    /**
     * Recursively collects local variables within a node, without descending into
     * nested types. Only variables that are in scope at the given point are
     * collected: a variable counts only when it is declared before the point in a
     * block that encloses the point. Variables declared inside the subtree rooted
     * at the point itself, such as the variables of a catch block whose catch node
     * is the point, are declared after the point, so they never pass that test.
     *
     * @param node AST node to search
     * @param point AST node the variables must be in scope at
     * @param scopeRoot root of the scope the search started from; every collected
     *        variable is a descendant of it
     * @param contextVars set to add variable names to
     */
    private static void collectLocals(DetailAST node, DetailAST point,
                                      DetailAST scopeRoot,
                                      Set<String> contextVars) {
        for (DetailAST child = node.getFirstChild(); child != null;
                child = child.getNextSibling()) {
            final int childType = child.getType();
            switch (childType) {
                case TokenTypes.VARIABLE_DEF, TokenTypes.PATTERN_VARIABLE_DEF -> {
                    if (isInScopeAt(child, point, scopeRoot)) {
                        final DetailAST ident = child.findFirstToken(TokenTypes.IDENT);
                        contextVars.add(ident.getText());
                    }
                }
                case TokenTypes.RESOURCE -> {
                    final DetailAST resourceIdent =
                            child.findFirstToken(TokenTypes.IDENT);
                    if (resourceIdent != null && isInScopeAt(child, point, scopeRoot)) {
                        contextVars.add(resourceIdent.getText());
                    }
                }
                default -> {
                    // Ignore other tokens
                }
            }
            if (childType != TokenTypes.CLASS_DEF
                    && childType != TokenTypes.RECORD_DEF
                    && childType != TokenTypes.INTERFACE_DEF) {
                collectLocals(child, point, scopeRoot, contextVars);
            }
        }
    }

    /**
     * Checks if a local variable is in scope at a given point: it must be declared
     * before the point in source order, and every block or {@code for} statement
     * that encloses the declaration up to the scope root must also enclose the
     * point. A declaration in a sibling block, or in a block that has already
     * ended, is out of scope at the point.
     *
     * @param variableDef variable definition AST node
     * @param point AST node to test the scope at
     * @param scopeRoot root of the scope the variable was collected from; the
     *        variable is a descendant of it, so the walk always reaches it
     * @return true if the variable is in scope at the point
     */
    private static boolean isInScopeAt(DetailAST variableDef, DetailAST point,
                                       DetailAST scopeRoot) {
        final int lineComparison =
                Integer.compare(variableDef.getLineNo(), point.getLineNo());
        final int columnComparison =
                Integer.compare(variableDef.getColumnNo(), point.getColumnNo());
        boolean inScope = lineComparison < 0
                || lineComparison == 0
                        && columnComparison == -1;
        DetailAST current = variableDef;
        while (inScope && current != scopeRoot) {
            final int type = current.getType();
            if (type == TokenTypes.SLIST || type == TokenTypes.LITERAL_FOR) {
                boolean enclosesPoint = false;
                DetailAST pointParent = point;
                while (!enclosesPoint && pointParent != null) {
                    enclosesPoint = pointParent == current;
                    pointParent = pointParent.getParent();
                }
                inScope = enclosesPoint;
            }
            current = current.getParent();
        }
        return inScope;
    }

    /**
     * Checks if an enclosing class is a non-static inner class.
     *
     * @param classDef class AST node
     * @return true if the class is a non-static inner class
     */
    private static boolean isInnerClass(DetailAST classDef) {
        final boolean result;
        if (classDef.getType() == TokenTypes.CLASS_DEF) {
            final DetailAST modifiers = classDef.findFirstToken(TokenTypes.MODIFIERS);
            final boolean isStatic =
                    modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null;
            result = !isStatic && classDef.getParent().getType() == TokenTypes.OBJBLOCK;
        }
        else {
            result = false;
        }
        return result;
    }

    /**
     * Finds the nearest enclosing class, record, interface, or enum.
     *
     * @param node starting AST node
     * @return enclosing type AST node, or null if none
     */
    private static DetailAST findEnclosingClassLike(DetailAST node) {
        DetailAST current = node.getParent();
        while (true) {
            final int type = current.getType();
            switch (type) {
                case TokenTypes.CLASS_DEF, TokenTypes.RECORD_DEF, TokenTypes.INTERFACE_DEF,
                        TokenTypes.ENUM_DEF, TokenTypes.COMPACT_COMPILATION_UNIT -> {
                    return current;
                }
                default -> current = current.getParent();
            }
        }
    }

    /**
     * Collects field names from an enclosing type's object block, filtering out instance
     * fields when within a static scope.
     *
     * @param classDef enclosing type AST node
     * @param contextVars set to add field names to
     * @param isStaticMethod true if enclosing method is static
     */
    private static void collectFields(DetailAST classDef, Set<String> contextVars,
                                      boolean isStaticMethod) {
        final DetailAST container;
        if (classDef.getType() == TokenTypes.COMPACT_COMPILATION_UNIT) {
            container = classDef;
        }
        else {
            container = classDef.findFirstToken(TokenTypes.OBJBLOCK);
        }
        for (DetailAST child = container.getFirstChild();
             child != null;
             child = child.getNextSibling()) {
            if (child.getType() == TokenTypes.VARIABLE_DEF) {
                final DetailAST modifiers = child.findFirstToken(TokenTypes.MODIFIERS);
                final boolean isStaticField =
                        modifiers.findFirstToken(TokenTypes.LITERAL_STATIC) != null;
                if (!isStaticMethod || isStaticField) {
                    final DetailAST ident = child.findFirstToken(TokenTypes.IDENT);
                    contextVars.add(ident.getText());
                }
            }
        }
    }

    /**
     * Checks if a field is a compile-time constant string: a {@code final String}
     * field initialized with a string literal, or with a concatenation of string
     * literals. Such a field never varies per invocation, so it is not context.
     *
     * @param variableDef field AST node
     * @return true if the field is a constant string
     */
    private static boolean isStringConstantField(DetailAST variableDef) {
        final DetailAST modifiers = variableDef.findFirstToken(TokenTypes.MODIFIERS);
        final DetailAST assign = variableDef.findFirstToken(TokenTypes.ASSIGN);
        boolean result = assign != null
                && modifiers.findFirstToken(TokenTypes.FINAL) != null;
        if (result) {
            final DetailAST type = variableDef.findFirstToken(TokenTypes.TYPE);
            final DetailAST typeChild = type.getFirstChild();
            result = "String".equals(typeChild.getText());
        }
        if (result) {
            result = true;
            final Deque<DetailAST> stack = new ArrayDeque<>();
            stack.push(assign.getFirstChild().getFirstChild());
            while (!stack.isEmpty()) {
                final DetailAST node = stack.pop();
                final int nodeType = node.getType();
                if (nodeType == TokenTypes.PLUS) {
                    for (DetailAST child = node.getFirstChild();
                            child != null;
                            child = child.getNextSibling()) {
                        stack.push(child);
                    }
                }
                else if (nodeType != TokenTypes.STRING_LITERAL) {
                    result = false;
                }
            }
        }
        return result;
    }

    /**
     * Collects the names of compile-time constant string fields in scope for a throw
     * statement: fields of the enclosing type and, for a non-static inner type, fields
     * of the outer type.
     *
     * @param throwAst throw statement AST node
     * @return set of constant string field names
     */
    private static Set<String> collectConstantStringFieldNames(DetailAST throwAst) {
        final Set<String> constantNames = new HashSet<>();
        final DetailAST enclosingClass = findEnclosingClassLike(throwAst);
        collectConstantStringFieldNames(enclosingClass, constantNames);
        if (isInnerClass(enclosingClass)) {
            final DetailAST outerClass = findEnclosingClassLike(enclosingClass);
            collectConstantStringFieldNames(outerClass, constantNames);
        }
        return constantNames;
    }

    /**
     * Collects the names of compile-time constant string fields declared in a type.
     *
     * @param classDef enclosing type AST node
     * @param constantNames set to add constant string field names to
     */
    private static void collectConstantStringFieldNames(DetailAST classDef,
                                                        Set<String> constantNames) {
        final DetailAST container;
        if (classDef.getType() == TokenTypes.COMPACT_COMPILATION_UNIT) {
            container = classDef;
        }
        else {
            container = classDef.findFirstToken(TokenTypes.OBJBLOCK);
        }
        for (DetailAST child = container.getFirstChild();
             child != null;
             child = child.getNextSibling()) {
            if (isStringConstantField(child)) {
                final DetailAST ident = child.findFirstToken(TokenTypes.IDENT);
                constantNames.add(ident.getText());
            }
        }
    }

    /**
     * Checks if a message expression is fixed text: a string literal, a concatenation
     * of string literals, or a compile-time constant string field of the enclosing
     * class. Any other expression is a computed message.
     *
     * @param node message expression AST node
     * @param constantNames names of compile-time constant string fields in scope
     * @param enclosingClass enclosing type AST node, or null
     * @return true if the expression is fixed text
     */
    private static boolean isStaticMessageExpression(DetailAST node,
            Set<String> constantNames, DetailAST enclosingClass) {
        boolean result = false;
        final int type = node.getType();
        switch (type) {
            case TokenTypes.ELIST -> {
                final DetailAST firstArg = node.getFirstChild();
                result = firstArg == null
                        || isStaticMessageExpression(firstArg.getFirstChild(),
                                constantNames, enclosingClass);
            }
            case TokenTypes.STRING_LITERAL -> result = true;
            case TokenTypes.PLUS -> {
                result = true;
                for (DetailAST child = node.getFirstChild();
                        child != null;
                        child = child.getNextSibling()) {
                    if (!isStaticMessageExpression(child, constantNames,
                            enclosingClass)) {
                        result = false;
                        break;
                    }
                }
            }
            case TokenTypes.IDENT -> result = constantNames.contains(node.getText());
            case TokenTypes.DOT -> {
                final String fieldName = node.getLastChild().getText();
                if (constantNames.contains(fieldName)) {
                    final DetailAST qualifier = node.getFirstChild();
                    if (qualifier.getType() == TokenTypes.LITERAL_THIS) {
                        result = true;
                    }
                    else {
                        final DetailAST classIdent =
                                enclosingClass.findFirstToken(TokenTypes.IDENT);
                        result = classIdent != null
                                && qualifier.getText().equals(classIdent.getText());
                    }
                }
            }
            default -> {
                // Computed message, not fixed text
            }
        }
        return result;
    }

    /**
     * Checks if a branch only tests that a value is null or empty, and the
     * throw has a message argument. There is no value to report in such a
     * branch, so the message cannot carry per-invocation context. A throw
     * with no message argument is never excused by this rule.
     *
     * @param branch branch AST node
     * @param elist argument list of the exception constructor
     * @return true if the branch only tests nullness or emptiness
     */
    private static boolean isNullOrEmptyBranch(DetailAST branch, DetailAST elist) {
        boolean result = false;
        if (elist.getFirstChild() != null) {
            DetailAST condition = null;
            switch (branch.getType()) {
                case TokenTypes.LITERAL_IF, TokenTypes.LITERAL_WHILE,
                        TokenTypes.LITERAL_DO -> {
                    final DetailAST expr = branch.findFirstToken(TokenTypes.EXPR);
                    condition = expr.getFirstChild();
                }
                case TokenTypes.LITERAL_FOR -> {
                    // A for loop with an empty condition is exempt before this
                    // check runs, so a present condition always has a child.
                    final DetailAST forCondition =
                            branch.findFirstToken(TokenTypes.FOR_CONDITION);
                    if (forCondition != null) {
                        condition = forCondition.getFirstChild().getFirstChild();
                    }
                }
                default -> {
                    // Switch and for-each have no condition to test
                }
            }
            result = condition != null && isNullOrEmptyCondition(condition, true);
        }
        return result;
    }

    /**
     * Checks if a condition only tests that a value is null or empty. A null
     * test is only accepted outside a negation: {@code x != null} means the
     * value is present and worth reporting, while {@code !x.isEmpty()} only
     * states that a collection holds something, which is not worth reporting.
     *
     * @param node condition AST node
     * @param allowNull true if a null test is accepted here
     * @return true if the condition only tests nullness or emptiness
     */
    private static boolean isNullOrEmptyCondition(DetailAST node, boolean allowNull) {
        final int type = node.getType();
        final DetailAST first = node.getFirstChild();
        boolean result = false;
        switch (type) {
            case TokenTypes.EQUAL -> result = isNullOrZeroComparison(first, allowNull);
            case TokenTypes.METHOD_CALL -> result = isNullOrEmptyCall(node, first, allowNull);
            case TokenTypes.LNOT -> {
                DetailAST operand = first;
                while (operand.getType() == TokenTypes.LPAREN) {
                    operand = operand.getNextSibling();
                }
                result = isNullOrEmptyCondition(operand, false);
            }
            case TokenTypes.LAND, TokenTypes.LOR -> {
                result = true;
                for (DetailAST child = first; child != null;
                        child = child.getNextSibling()) {
                    if (!isNullOrEmptyCondition(child, allowNull)) {
                        result = false;
                        break;
                    }
                }
            }
            default -> {
                // Not a null or emptiness test
            }
        }
        return result;
    }

    /**
     * Checks if an equality comparison only tests that a value is null, or that
     * a size or length is zero.
     *
     * @param equalFirstChild first child of the equality node
     * @param allowNull true if a null test is accepted here
     * @return true if the comparison only tests nullness or a zero size or length
     */
    private static boolean isNullOrZeroComparison(DetailAST equalFirstChild,
                                                  boolean allowNull) {
        final DetailAST right = equalFirstChild.getNextSibling();
        boolean result = allowNull
                && (equalFirstChild.getType() == TokenTypes.LITERAL_NULL
                        || right.getType() == TokenTypes.LITERAL_NULL);
        if (!result) {
            result = ZERO.equals(equalFirstChild.getText())
                            && isSizeOrLengthAccess(right)
                    || ZERO.equals(right.getText())
                            && isSizeOrLengthAccess(equalFirstChild);
        }
        return result;
    }

    /**
     * Checks if a method call only tests that a value is null or empty: a call
     * to {@code isNull}, {@code isEmpty}, or {@code isBlank}, or a
     * {@code contains(null)} call.
     *
     * @param condition method call node
     * @param first first child of the method call node
     * @param allowNull true if a null test is accepted here
     * @return true if the call only tests nullness or emptiness
     */
    private static boolean isNullOrEmptyCall(DetailAST condition, DetailAST first,
                                             boolean allowNull) {
        DetailAST nameNode = first;
        if (nameNode.getType() == TokenTypes.DOT) {
            nameNode = nameNode.getLastChild();
        }
        final String name = nameNode.getText();
        boolean nullCall = "isNull".equals(name);
        if ("contains".equals(name)) {
            final DetailAST elist = condition.findFirstToken(TokenTypes.ELIST);
            final DetailAST argExpr = elist.getFirstChild();
            nullCall = argExpr != null
                    && argExpr.getFirstChild().getType() == TokenTypes.LITERAL_NULL;
        }
        return allowNull && nullCall
                || "isEmpty".equals(name) || "isBlank".equals(name);
    }

    /**
     * Checks if an expression reads a size or a length: a {@code size()} or
     * {@code length()} call, a {@code length} field, or a {@code length} identifier.
     *
     * @param node expression AST node
     * @return true if the expression reads a size or a length
     */
    private static boolean isSizeOrLengthAccess(DetailAST node) {
        boolean result = false;
        final int type = node.getType();
        switch (type) {
            case TokenTypes.METHOD_CALL -> {
                final DetailAST nameNode = node.getFirstChild();
                final String name;
                if (nameNode.getType() == TokenTypes.DOT) {
                    name = nameNode.getLastChild().getText();
                }
                else {
                    name = nameNode.getText();
                }
                result = "size".equals(name) || LENGTH.equals(name);
            }
            case TokenTypes.DOT -> result = LENGTH.equals(node.getLastChild().getText());
            case TokenTypes.IDENT -> result = LENGTH.equals(node.getText());
            default -> {
                // Not a size or length access
            }
        }
        return result;
    }

}
