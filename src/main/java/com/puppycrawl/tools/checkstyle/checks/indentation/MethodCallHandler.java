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

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * Handler for method calls.
 *
 */
public class MethodCallHandler extends AbstractExpressionHandler {

    /**
     * The indentation context used by this class.
     */
    private final IndentationContext context;

    /**
     * Construct an instance of this handler with the given indentation context,
     * abstract syntax tree, and parent handler.
     *
     * @param context        the indentation check
     * @param ast           the abstract syntax tree
     * @param parent        the parent handler
     */
    public MethodCallHandler(IndentationContext context,
        DetailAST ast, AbstractExpressionHandler parent) {
        super(context, "method call", ast, parent);
        this.context = context;
    }

    @Override
    protected IndentLevel getIndentImpl() {
        final IndentLevel indentLevel;
        // if inside a method call's params, this could be part of
        // an expression, so get the previous line's start
        if (getParent() instanceof final MethodCallHandler container) {
            if (TokenUtil.areOnSameLine(container.getMainAst(), getMainAst())
                    || isChainedMethodCallWrapped()
                    || areMethodsChained(container.getMainAst(), getMainAst())) {
                indentLevel = container.getIndent();
            }
            // we should increase indentation only if this is the first
            // chained method call which was moved to the next line
            else {
                indentLevel = new IndentLevel(container.getIndent(),
                    getContext().getLineWrappingIndentation());
            }
        }
        else if (getMainAst().getFirstChild().getType() == TokenTypes.LITERAL_NEW) {
            indentLevel = super.getIndentImpl();
        }
        else {
            // if our expression isn't first on the line, just use the start
            // of the line
            final DetailAstSet astSet = new DetailAstSet(context);
            findSubtreeAst(astSet, getMainAst().getFirstChild(), true);
            final int firstCol = expandedTabsColumnNo(astSet.firstLine());
            final int lineStart = getLineStart(getFirstAst(getMainAst()));
            if (lineStart == firstCol) {
                indentLevel = super.getIndentImpl();
            }
            else {
                indentLevel = new IndentLevel(lineStart);
            }
        }
        return indentLevel;
    }

    /**
     * Checks if ast2 is a chained method call that starts on the same level as ast1 ends.
     * In other words, if the right paren of ast1 is on the same level as the lparen of ast2:
     * {@code
     *     value.methodOne(
     *         argument1
     *     ).methodTwo(
     *         argument2
     *     );
     * }
     *
     * @param ast1 Ast1
     * @param ast2 Ast2
     * @return True if ast2 begins on the same level that ast1 ends
     */
    private static boolean areMethodsChained(DetailAST ast1, DetailAST ast2) {
        final DetailAST rparen = ast1.findFirstToken(TokenTypes.RPAREN);
        return TokenUtil.areOnSameLine(rparen, ast2);
    }

    /**
     * If this is the first chained method call which was moved to the next line.
     *
     * @return true if chained class are wrapped
     */
    private boolean isChainedMethodCallWrapped() {
        final DetailAST main = getMainAst();
        final DetailAST dot = main.getFirstChild();
        boolean result = false;
        if (dot.getType() == TokenTypes.DOT) {
            final DetailAST target = dot.getFirstChild();
            final DetailAST dot1 = target.getFirstChild();
            DetailAST target1 = dot1;
            while (target1 != null
                    && target1.getFirstChild() != null
                    && target1.getType() != TokenTypes.METHOD_CALL) {
                target1 = target1.getFirstChild();
            }
            result = dot1 != null
                    && dot1.getType() == TokenTypes.DOT
                    && target1.getType() == TokenTypes.METHOD_CALL;
        }
        return result;
    }

    /**
     * Get the first AST of the specified method call.
     *
     * @param ast
     *            the method call
     *
     * @return the first AST of the specified method call
     */
    private static DetailAST getFirstAst(DetailAST ast) {
        // walk down the first child part of the dots that make up a method
        // call name

        DetailAST astNode = ast.getFirstChild();
        while (astNode.getType() == TokenTypes.DOT) {
            astNode = astNode.getFirstChild();
        }
        return astNode;
    }

    /**
     * Returns method or constructor name. For {@code foo(arg)} it is `foo`, for
     *     {@code foo.bar(arg)} it is `bar` for {@code super(arg)} it is 'super'.
     *
     * @return TokenTypes.IDENT node for a method call, TokenTypes.SUPER_CTOR_CALL otherwise.
     */
    private DetailAST getMethodIdentAst() {
        DetailAST ast = getMainAst();
        if (ast.getType() != TokenTypes.SUPER_CTOR_CALL) {
            ast = ast.getFirstChild();
            if (ast.getType() == TokenTypes.DOT) {
                ast = ast.getLastChild();
            }
        }
        return ast;
    }

    @Override
    public IndentLevel getSuggestedChildIndent(AbstractExpressionHandler child) {
        // for whatever reason a method that crosses lines, like asList
        // here:
        //            System.out.println("methods are: " + Arrays.asList(
        //                new String[] {"method"}).toString());
        // will not have the right line num, so just get the child name

        final DetailAST ident = getMethodIdentAst();
        final DetailAST rparen = getMainAst().findFirstToken(TokenTypes.RPAREN);
        IndentLevel suggestedLevel = new IndentLevel(getLineStart(ident));
        if (!TokenUtil.areOnSameLine(child.getMainAst().getFirstChild(), ident)
                && !isInvocationTarget(child)) {
            suggestedLevel = new IndentLevel(suggestedLevel,
                    getBasicOffset(),
                    getContext().getLineWrappingIndentation());
        }

        // If the right parenthesis is at the start of a line;
        // include line wrapping in suggested indent level.
        if (getLineStart(rparen) == rparen.getColumnNo()) {
            suggestedLevel = IndentLevel.addAcceptable(suggestedLevel, new IndentLevel(
                    getParent().getSuggestedChildIndent(this),
                    getContext().getLineWrappingIndentation()
            ));
        }

        return suggestedLevel;
    }

    /**
     * Returns true if the given child handler represents the invocation target
     * of this method call (the expression before the dot), rather than one of the call's arguments.
     *
     * @param child the child handler to classify
     * @return true if the child is the invocation target, not an argument
     */
    private boolean isInvocationTarget(AbstractExpressionHandler child) {
        boolean crossedElist = false;
        DetailAST node = child.getMainAst().getParent();
        while (node != null && node != getMainAst()) {
            if (node.getType() == TokenTypes.ELIST) {
                crossedElist = true;
                break;
            }
            node = node.getParent();
        }
        return !crossedElist;
    }

    @Override
    public void checkIndentation() {
        DetailAST lparen = null;
        if (getMainAst().getType() == TokenTypes.METHOD_CALL) {
            final DetailAST exprNode = getMainAst().getParent();
            final DetailAST slistExpr = findEnclosingSlistExpr();
            if (exprNode.getParent().getType() == TokenTypes.SLIST) {
                checkExpressionSubtree(getMainAst().getFirstChild(), getIndent(), false, false);
                lparen = getMainAst();
            }
            else if (slistExpr != null) {
                checkWrappedMethodCallInSlistExpression(slistExpr);
            }
        }
        else {
            // TokenTypes.CTOR_CALL|TokenTypes.SUPER_CTOR_CALL
            lparen = getMainAst().getFirstChild();
        }

        if (lparen != null) {
            final DetailAST rparen = getMainAst().findFirstToken(TokenTypes.RPAREN);
            checkLeftParen(lparen);

            if (!TokenUtil.areOnSameLine(rparen, lparen)) {
                checkExpressionSubtree(
                    getMainAst().findFirstToken(TokenTypes.ELIST),
                    new IndentLevel(getIndent(), getBasicOffset()),
                    false, true);

                checkRparenIndent(lparen, rparen);
                checkWrappingIndentation(getMainAst(), getCallLastNode(getMainAst()));
            }
        }
        else if (isSimpleReturnMethodCall()) {
            checkReturnStatementCallArguments();
        }
    }

    /**
     * Checks the indentation of arguments of a method call that appears as the
     * expression of a {@code return} statement. This complements the SLIST-parent
     * flow above and covers cases where args are on continuation lines but were
     * previously not validated because the enclosing statement is not a direct
     * SLIST child. Arguments whose leftmost token is a self-checking construct
     * (currently {@code new}) are skipped so that dedicated handler owns the
     * diagnostic instead of shadowing it with a generic {@code method call} message.
     */
    private void checkReturnStatementCallArguments() {
        final DetailAST rparen = getMainAst().findFirstToken(TokenTypes.RPAREN);
        if (!TokenUtil.areOnSameLine(rparen, getMainAst())) {
            final DetailAST elist = getMainAst().findFirstToken(TokenTypes.ELIST);
            final IndentLevel argIndent = new IndentLevel(getIndent(), getBasicOffset());
            for (DetailAST arg = elist.getFirstChild(); arg != null;
                    arg = arg.getNextSibling()) {
                if (arg.getType() == TokenTypes.EXPR) {
                    final DetailAST firstToken = getFirstAstNode(arg);
                    // Let NewHandler own diagnostics for `new` expressions so
                    // the message is attributed to the more specific construct.
                    if (firstToken.getType() != TokenTypes.LITERAL_NEW
                            && isOnStartOfLine(firstToken)) {
                        final int actualColumn = expandedTabsColumnNo(firstToken);
                        if (argIndent.isGreaterThan(actualColumn)) {
                            logChildError(firstToken, actualColumn, argIndent);
                        }
                    }
                }
            }
        }
    }

    /**
     * Finds the enclosing {@code EXPR} node inside a {@code SLIST} if this method call is
     * nested inside a statement expression (such as an assignment, binary expression, or
     * chained call) and not inside another block or argument list.
     *
     * @return the enclosing {@code EXPR} node, or {@code null} if not applicable.
     */
    private DetailAST findEnclosingSlistExpr() {
        DetailAST result = null;
        DetailAST node = getMainAst().getParent();
        while (!isExpressionBoundary(node.getType())) {
            if (node.getType() == TokenTypes.EXPR) {
                if (node.getParent().getType() == TokenTypes.SLIST) {
                    result = node;
                }
                break;
            }
            node = node.getParent();
        }
        return result;
    }

    /**
     * Checks whether the given token type is a statement or expression boundary that stops
     * traversal when looking for an enclosing {@code SLIST} expression.
     *
     * @param type token type from {@link TokenTypes}.
     * @return {@code true} if traversal should stop at this token type.
     */
    private static boolean isExpressionBoundary(int type) {
        return TokenUtil.isOfType(type, TokenTypes.SLIST, TokenTypes.VARIABLE_DEF,
                TokenTypes.ELIST, TokenTypes.LAMBDA, TokenTypes.LITERAL_NEW,
                TokenTypes.CTOR_CALL, TokenTypes.SUPER_CTOR_CALL, TokenTypes.INDEX_OP,
                TokenTypes.ARRAY_INIT, TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF);
    }

    /**
     * Checks the receiver expression indentation for a method call nested inside a
     * {@code SLIST} expression statement.
     *
     * @param slistExpr the enclosing {@code EXPR} node of the statement.
     */
    private void checkWrappedMethodCallInSlistExpression(DetailAST slistExpr) {
        final DetailAST receiver = getMainAst().getFirstChild();
        if (shouldCheckWrappedReceiver(receiver)) {
            checkReceiverWrappedLines(receiver, slistExpr);
        }
        else if (!isAlignedToChainedDot(receiver)) {
            checkExpressionSubtree(receiver, getIndent(), false, false);
        }
    }

    /**
     * Checks whether a wrapped chained sub-method call is aligned to the first
     * dot of the enclosing method-call chain.
     *
     * @param receiver the receiver subtree (DOT) of the current method call
     * @return true if the wrapped call is dot-aligned with the chain root
     */
    private boolean isAlignedToChainedDot(DetailAST receiver) {
        boolean result = false;
        if (!getContext().isForceStrictCondition()
                && getParent() instanceof MethodCallHandler
                && TokenUtil.areOnSameLine(receiver, getMethodIdentAst())) {
            AbstractExpressionHandler root = this;
            AbstractExpressionHandler childOfRoot = this;
            while (root.getParent() instanceof final MethodCallHandler outerParent) {
                childOfRoot = root;
                root = outerParent;
            }
            DetailAST firstLineDot = root.getMainAst().getFirstChild();
            if (firstLineDot.getType() != TokenTypes.DOT) {
                firstLineDot = childOfRoot.getMainAst().getFirstChild();
            }
            if (TokenUtil.areOnSameLine(getFirstAst(root.getMainAst()), firstLineDot)) {
                final int dotColumn = expandedTabsColumnNo(firstLineDot);
                result = !root.getIndent().isGreaterThan(dotColumn)
                        && expandedTabsColumnNo(receiver) == dotColumn;
            }
        }
        return result;
    }

    /**
     * Checks whether the given receiver is a dot-qualified expression on the initial method call
     * in a chain that wraps its receiver across lines.
     *
     * @param receiver first child AST of the method call.
     * @return {@code true} if continuation lines of the receiver need line-wrapping validation.
     */
    private boolean shouldCheckWrappedReceiver(DetailAST receiver) {
        return !(getParent() instanceof MethodCallHandler)
                && receiver.getType() == TokenTypes.DOT
                && !TokenUtil.areOnSameLine(getFirstAst(getMainAst()), getMethodIdentAst());
    }

    /**
     * Checks continuation lines of a wrapped dot receiver inside a {@code SLIST} expression.
     *
     * @param receiver first child AST of the method call.
     * @param slistExpr enclosing {@code EXPR} node of the statement.
     */
    private void checkReceiverWrappedLines(DetailAST receiver, DetailAST slistExpr) {
        final DetailAstSet astSet = new DetailAstSet(context);
        findSubtreeAst(astSet, receiver, false);
        final int stmtFirstLine = getFirstLine(slistExpr);
        IndentLevel continuationIndent = getIndent();
        if (getParent() instanceof BlockParentHandler
                || getFirstAst(getMainAst()).getLineNo() == stmtFirstLine) {
            continuationIndent = new IndentLevel(
                continuationIndent, getContext().getLineWrappingIndentation());
        }
        final int startLine = astSet.firstLine().getLineNo();
        for (int lineNo = startLine; lineNo <= astSet.lastLine(); lineNo++) {
            checkReceiverLineIndent(
                astSet.getAst(lineNo), lineNo, stmtFirstLine, continuationIndent);
        }
    }

    /**
     * Checks a single line start token of a wrapped receiver expression.
     *
     * @param ast first AST node on the line, or {@code null}.
     * @param lineNo line number being checked.
     * @param stmtFirstLine first line number of the enclosing statement.
     * @param continuationIndent expected indent level for wrapped continuation lines.
     */
    private void checkReceiverLineIndent(DetailAST ast, int lineNo,
            int stmtFirstLine, IndentLevel continuationIndent) {
        if (ast != null && isOnStartOfLine(ast)) {
            final IndentLevel expected;
            if (lineNo > stmtFirstLine) {
                expected = continuationIndent;
            }
            else {
                expected = getIndent();
            }
            final int actualIndent = expandedTabsColumnNo(ast);
            if (expected.isGreaterThan(actualIndent)) {
                logChildError(ast, actualIndent, expected);
            }
        }
    }

    /**
     * Returns whether this method call is a simple (non-chained) call that is the
     * expression of a {@code return} statement.
     *
     * @return {@code true} if this method call is directly returned.
     */
    private boolean isSimpleReturnMethodCall() {
        final DetailAST exprNode = getMainAst().getParent();
        return getMainAst().getFirstChild().getType() != TokenTypes.DOT
                && exprNode.getParent().getType() == TokenTypes.LITERAL_RETURN;
    }

    /**
     * Checks the indentation of the right parenthesis for method calls.
     *
     * @param lparen left parenthesis associated with rparen
     * @param rparen parenthesis to check
     */
    private void checkRparenIndent(DetailAST lparen, DetailAST rparen) {
        final int rparenLevel = expandedTabsColumnNo(rparen);
        final int lparenLevel = expandedTabsColumnNo(lparen);

        final IndentLevel standardIndent = getIndent();

        // For chained method calls, also allow rparen at the line start position
        IndentLevel enhancedIndent = standardIndent;
        if (getParent() instanceof MethodCallHandler) {
            final int lineStart = getLineStart(getFirstAst(getMainAst()));
            if (lineStart != standardIndent.getFirstIndentLevel()) {
                enhancedIndent = IndentLevel.addAcceptable(standardIndent,
                        new IndentLevel(lineStart));
            }
        }

        if (rparenLevel != lparenLevel + 1
                && !enhancedIndent.isAcceptable(rparenLevel)
                && isOnStartOfLine(rparen)) {
            logError(rparen, "rparen", rparenLevel);
        }
    }

    @Override
    protected boolean shouldIncreaseIndent() {
        return false;
    }

    /**
     * Returns method or constructor call right paren.
     *
     * @param firstNode
     *          call ast(TokenTypes.METHOD_CALL|TokenTypes.CTOR_CALL|TokenTypes.SUPER_CTOR_CALL)
     * @return ast node containing right paren for specified method or constructor call. If
     *     method calls are chained returns right paren for last call.
     */
    private static DetailAST getCallLastNode(DetailAST firstNode) {
        return firstNode.getLastChild();
    }

}
