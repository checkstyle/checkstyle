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
        final DetailAST target = dot.getFirstChild();

        final DetailAST dot1 = target.getFirstChild();
        DetailAST target1 = dot1;
        while (target1.getFirstChild() != null
                && target1.getType() != TokenTypes.METHOD_CALL) {
            target1 = target1.getFirstChild();
        }

        return dot1.getType() == TokenTypes.DOT
                && target1.getType() == TokenTypes.METHOD_CALL;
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
            if (exprNode.getParent().getType() == TokenTypes.SLIST) {
                checkExpressionSubtree(getMainAst().getFirstChild(), getIndent(), false, false);
                lparen = getMainAst();
            }
        }
        else {
            // TokenTypes.CTOR_CALL|TokenTypes.SUPER_CTOR_CALL
            lparen = getMainAst().getFirstChild();
        }

        if (lparen != null) {
            final DetailAST rparen = getMainAst().findFirstToken(TokenTypes.RPAREN);
            checkLeftParen(lparen);

            if (TokenUtil.areOnSameLine(rparen, lparen)) {
                if (isChainedMethodCall()) {
                    checkChainedCallWrappingIndentation();
                }
            }
            else {
                checkExpressionSubtree(
                    getMainAst().findFirstToken(TokenTypes.ELIST),
                    new IndentLevel(getIndent(), getBasicOffset()),
                    false, true);

                checkRparenIndent(lparen, rparen);
                if (isChainedMethodCall()) {
                    checkChainedCallWrappingIndentation();
                }
                else {
                    checkWrappingIndentation(getMainAst(), getCallLastNode(getMainAst()));
                }
            }
        }
        else if (isSimpleReturnMethodCall()) {
            checkReturnStatementCallArguments();
        }
    }

    /**
     * Validates line wrapping across a chained method call statement segment by segment:
     * receiver dots against the chain root baseline, and wrapped arguments inside each
     * chained call against that call segment's own line start.
     */
    private void checkChainedCallWrappingIndentation() {
        final int chainRootIndent = getLineStart(getFirstAstNode(getMainAst()));
        DetailAST callAst = getMainAst();
        while (callAst.getType() == TokenTypes.METHOD_CALL) {
            final DetailAST firstChild = callAst.getFirstChild();
            checkChainedCallArgumentsWrapping(callAst, firstChild, chainRootIndent);

            if (firstChild.getType() != TokenTypes.DOT) {
                break;
            }
            if (callAst != getMainAst()) {
                checkChainedReceiverDotIndent(firstChild, chainRootIndent);
            }
            callAst = firstChild.getFirstChild();
        }
    }

    /**
     * Checks indentation of a wrapped dot operator in a chained method call against
     * the chain root line indentation.
     *
     * @param dotAst the dot child AST of a chained call segment
     * @param chainRootIndent the indentation level of the chain root line
     */
    private void checkChainedReceiverDotIndent(DetailAST dotAst, int chainRootIndent) {
        if (isOnStartOfLine(dotAst)) {
            final int actualDotIndent = expandedTabsColumnNo(dotAst);
            final int expectedDotIndent =
                    chainRootIndent + getContext().getLineWrappingIndentation();
            final boolean isForceStrict = getContext().isForceStrictCondition();
            final boolean isStrictMismatch = isForceStrict
                    && actualDotIndent != expectedDotIndent;
            final boolean isBelowExpected = !isForceStrict
                    && actualDotIndent < expectedDotIndent;
            if (isStrictMismatch || isBelowExpected) {
                getContext().indentationLog(dotAst, IndentationContext.MSG_ERROR,
                        dotAst.getText(), actualDotIndent, expectedDotIndent);
            }
        }
    }

    /**
     * Checks wrapped continuation arguments of a single call segment in a chain
     * against that segment's own method line indentation, while permitting closing
     * parentheses aligned at {@code chainRootIndent}.
     *
     * @param callAst the method call AST node
     * @param firstChild the first child of {@code callAst}
     * @param chainRootIndent the indentation level of the chain root line
     */
    private void checkChainedCallArgumentsWrapping(
            DetailAST callAst, DetailAST firstChild, int chainRootIndent) {
        final DetailAST callElist = firstChild.getNextSibling();
        final DetailAST callRparen = getCallLastNode(callAst);
        if (callElist.getFirstChild() != null
                && !TokenUtil.areOnSameLine(callAst, callRparen)) {
            final int baseIndent = getCallSegmentBaseIndent(callAst);
            if (TokenUtil.areOnSameLine(getFirstAstNode(callElist), callAst)) {
                getContext().getLineWrappingHandler().checkChainedCallWrapping(
                        callElist,
                        callRparen,
                        getContext().getLineWrappingIndentation(),
                        baseIndent,
                        chainRootIndent);
            }
            else if (callAst != getMainAst()) {
                // The outer call already checks its own argument subtree in checkIndentation.
                checkExpressionSubtree(callElist, new IndentLevel(baseIndent + getBasicOffset()),
                        false, true);
            }
        }
    }

    /**
     * Resolves the baseline indentation column for wrapped arguments of a chained call segment.
     * When the segment's dot and method name appear mid-line (for example, chained on a wrapped
     * argument continuation line of an earlier call), this walks back along the receiver chain
     * to find the segment that begins its line.
     *
     * @param callAst the {@code METHOD_CALL} AST node whose baseline indentation is resolved
     * @return the line start column of the owning call segment
     */
    private int getCallSegmentBaseIndent(DetailAST callAst) {
        DetailAST baseNode = null;
        DetailAST segment = callAst;
        while (baseNode == null) {
            final DetailAST target;
            if (segment.getType() == TokenTypes.METHOD_CALL) {
                target = segment.getFirstChild();
            }
            else {
                target = segment;
            }
            if (target.getType() == TokenTypes.DOT) {
                final DetailAST callIdent = target.getLastChild();
                if (isOnStartOfLine(target) || isOnStartOfLine(callIdent)) {
                    baseNode = callIdent;
                }
                else {
                    segment = target.getFirstChild();
                }
            }
            else {
                baseNode = getFirstAstNode(segment);
            }
        }
        return getLineStart(baseNode);
    }

    /**
     * Checks if this method call is chained.
     *
     * @return true if method call is chained.
     */
    private boolean isChainedMethodCall() {
        boolean chained = false;
        if (getMainAst().getType() == TokenTypes.METHOD_CALL
                && getMainAst().getFirstChild().getType() == TokenTypes.DOT) {
            final DetailAST target = getMainAst().getFirstChild().getFirstChild();
            chained = target.getType() == TokenTypes.METHOD_CALL
                    || target.getType() == TokenTypes.LITERAL_NEW;
        }
        return chained;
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
