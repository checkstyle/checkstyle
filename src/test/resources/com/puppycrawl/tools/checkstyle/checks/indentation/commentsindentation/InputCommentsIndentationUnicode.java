/*
CommentsIndentation
tokens = (default)SINGLE_LINE_COMMENT, BLOCK_COMMENT_BEGIN


*/

package com.puppycrawl.tools.checkstyle.checks.indentation.commentsindentation;

public class InputCommentsIndentationUnicode {

    public void method() {
        final String s1 = "😀"; // ok, trailing comment after emoji
        final String s2 = "😀"; /* ok, trailing block comment after emoji */
        /* 😀 */   // ok, trailing comment after block comment with emoji
        /* 😀 */ /* ok */
            // violation '.* incorrect .* level 12, expected is 8, .* same .* as line 18.'
        final String s4 = "😀";

        // violation below '.* incorrect .* level 12, expected is 8, .* same .* as line 22.'
            /* block comment */
        final String s5 = "𝒜";
        // ok, comment indented at same level as following statement

        final String s6 = "😀";
    }

}
