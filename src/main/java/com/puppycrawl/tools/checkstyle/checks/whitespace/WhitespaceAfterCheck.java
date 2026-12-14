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

package com.puppycrawl.tools.checkstyle.checks.whitespace;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import com.puppycrawl.tools.checkstyle.utils.NullUtil;

/**
 * <div>
 * Checks that a token is followed by whitespace, with the exception that it
 * does not check for whitespace after the semicolon of an empty for iterator.
 * Use Check
 * <a href="https://checkstyle.org/checks/whitespace/emptyforiteratorpad.html">
 * EmptyForIteratorPad</a> to validate empty for iterators.
 * </div>
 *
 * @since 3.0
 */
@StatelessCheck
public class WhitespaceAfterCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_WS_NOT_FOLLOWED = "ws.notFollowed";

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_WS_TYPECAST = "ws.typeCast";

    /** Message key for adjacent tokens separated by multiple whitespace characters. */
    public static final String MSG_SINGLE_SPACE = "single.space.separator";

    /** Allow multiple whitespace characters between a configured token and its neighbors. */
    private boolean allowMultipleWhitespaces = true;

    /**
     * Creates a new {@code WhitespaceAfterCheck} instance.
     */
    public WhitespaceAfterCheck() {
        // no code by default
    }

    /**
     * Setter to allow multiple whitespace characters between tokens on one line.
     *
     * @param allow whether multiple whitespace characters are permitted
     * @since 14.6.0
     */
    public void setAllowMultipleWhitespaces(boolean allow) {
        allowMultipleWhitespaces = allow;
    }

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.COMMA,
            TokenTypes.SEMI,
            TokenTypes.TYPECAST,
            TokenTypes.LITERAL_IF,
            TokenTypes.LITERAL_ELSE,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_FINALLY,
            TokenTypes.LITERAL_RETURN,
            TokenTypes.LITERAL_YIELD,
            TokenTypes.LITERAL_CATCH,
            TokenTypes.DO_WHILE,
            TokenTypes.ELLIPSIS,
            TokenTypes.LITERAL_SWITCH,
            TokenTypes.LITERAL_SYNCHRONIZED,
            TokenTypes.LITERAL_TRY,
            TokenTypes.LITERAL_CASE,
            TokenTypes.LAMBDA,
            TokenTypes.LITERAL_WHEN,
        };
    }

    @Override
    public int[] getAcceptableTokens() {
        return new int[] {
            TokenTypes.COMMA,
            TokenTypes.SEMI,
            TokenTypes.TYPECAST,
            TokenTypes.LITERAL_IF,
            TokenTypes.LITERAL_ELSE,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO,
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_FINALLY,
            TokenTypes.LITERAL_RETURN,
            TokenTypes.LITERAL_YIELD,
            TokenTypes.LITERAL_CATCH,
            TokenTypes.DO_WHILE,
            TokenTypes.ELLIPSIS,
            TokenTypes.LITERAL_SWITCH,
            TokenTypes.LITERAL_SYNCHRONIZED,
            TokenTypes.LITERAL_TRY,
            TokenTypes.LITERAL_CASE,
            TokenTypes.LAMBDA,
            TokenTypes.LITERAL_WHEN,
            TokenTypes.ANNOTATIONS,
            TokenTypes.SINGLE_LINE_COMMENT,
        };
    }

    @Override
    public int[] getRequiredTokens() {
        return CommonUtil.EMPTY_INT_ARRAY;
    }

    @Override
    public boolean isCommentNodesRequired() {
        return true;
    }

    @Override
    public void visitToken(DetailAST ast) {
        final int type = ast.getType();
        if (type == TokenTypes.TYPECAST) {
            checkWhitespaceAfter(ast.findFirstToken(TokenTypes.RPAREN), MSG_WS_TYPECAST);
        }
        else if (type == TokenTypes.ANNOTATIONS) {
            if (ast.getFirstChild() != null) {
                DetailAST target = ast.getFirstChild().getLastChild();
                if (target.getType() == TokenTypes.DOT) {
                    target = target.getLastChild();
                }
                checkWhitespaceAfter(target, MSG_WS_NOT_FOLLOWED, target.getText());
            }
        }
        else if (type == TokenTypes.SINGLE_LINE_COMMENT) {
            checkCommentWhitespace(ast);
        }
        else {
            checkWhitespaceAfter(ast, MSG_WS_NOT_FOLLOWED, ast.getText());
        }
    }

    /**
     * Checks whitespace after any leading slashes in a single-line comment.
     *
     * @param ast single-line comment token
     */
    private void checkCommentWhitespace(DetailAST ast) {
        final DetailAST commentContent = NullUtil.notNull(
                ast.findFirstToken(TokenTypes.COMMENT_CONTENT));
        final String commentText = commentContent.getText();
        int index = 0;
        while (commentText.charAt(index) == '/') {
            index++;
        }
        if (Character.isWhitespace(commentText.codePointAt(index))) {
            if (!allowMultipleWhitespaces && CommonUtil.hasMultipleSeparatingWhitespaces(
                    commentText.codePoints().toArray(), index, true)) {
                log(ast, MSG_SINGLE_SPACE);
            }
        }
        else {
            log(ast, MSG_WS_NOT_FOLLOWED, ast.getText());
        }
    }

    /**
     * Checks the separator after a code token.
     *
     * @param ast token after which to check the separator
     * @param missingWhitespaceKey message to log when whitespace is absent
     * @param args arguments to the missing whitespace message
     */
    private void checkWhitespaceAfter(DetailAST ast, String missingWhitespaceKey, Object... args) {
        final int[] line = getLineCodePoints(ast.getLineNo() - 1);
        final int after = ast.getColumnNo() + ast.getText().length();
        if (after < line.length) {
            final int next = line[after];
            if (Character.isWhitespace(next)) {
                if (!allowMultipleWhitespaces
                        && CommonUtil.hasMultipleSeparatingWhitespaces(line, after, true)) {
                    log(ast, MSG_SINGLE_SPACE);
                }
            }
            else if (next != ';' && next != ')') {
                log(ast, missingWhitespaceKey, args);
            }
        }
    }

}
