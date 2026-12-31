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
import java.util.Deque;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

/**
 * <div>
 * Checks that string literals are not used with {@code ==} or {@code !=}.
 * Since {@code ==} will compare the object references, not the actual value of the strings,
 * {@code String.equals()} should be used.
 * More information can be found
 * <a href="https://stackoverflow.com/questions/513832/how-do-i-compare-strings-in-java/">
 * in this article</a>.
 * </div>
 *
 * <p>
 * Rationale: Novice Java programmers often use code like:
 * </p>
 * {@snippet lang="text" :
 * if (x == "something")
 * }
 *
 * <p>
 * when they mean
 * </p>
 * {@snippet lang="text" :
 * if ("something".equals(x))
 * }
 *
 * @since 3.2
 */
@StatelessCheck
public class StringLiteralEqualityCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_KEY = "string.literal.equality";

    /**
     * Creates a new {@code StringLiteralEqualityCheck} instance.
     */
    public StringLiteralEqualityCheck() {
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
        return new int[] {TokenTypes.EQUAL, TokenTypes.NOT_EQUAL};
    }

    @Override
    public void visitToken(DetailAST ast) {
        final boolean hasStringLiteralChild = hasStringLiteralChild(ast);

        if (hasStringLiteralChild) {
            log(ast, MSG_KEY, ast.getText());
        }
    }

    /**
     * Checks whether string literal or text block literals are concatenated.
     *
     * @param ast ast
     * @return {@code true} if string literal or text block literals are concatenated
     */
    private static boolean hasStringLiteralChild(DetailAST ast) {
        boolean result = false;
        final Deque<DetailAST> nodes = new ArrayDeque<>();
        nodes.push(ast);
        while (!nodes.isEmpty()) {
            final DetailAST currentAst = nodes.pop();
            if (currentAst.findFirstToken(TokenTypes.STRING_LITERAL) != null
                    || currentAst.findFirstToken(TokenTypes.TEXT_BLOCK_LITERAL_BEGIN) != null) {
                result = true;
                break;
            }
            DetailAST child = currentAst.getFirstChild();
            while (child != null) {
                if (child.getType() == TokenTypes.PLUS) {
                    nodes.push(child);
                }
                child = child.getNextSibling();
            }
        }
        return result;
    }

}
