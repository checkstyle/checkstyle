/*
BlockCommentEndPosition
strategy = (default)alone_or_singleline


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.blockcommentendposition;

public class InputBlockCommentEndPositionUnicode {

    /**
     * 😀 valid alone end.
     */
    int a;

    /** 😀 single-line javadoc. */
    int b;

    /**
     * 😀 end after supplementary char. */
    int c;
    // violation 2 lines above 'Block comment end must be on new line.'

    /**
     * Summary with 😀.
     */
    int d;

    /**
     * 😀😀😀 end. */
    int e;
    // violation 2 lines above 'Block comment end must be on new line.'

    /**
     * Doc with EM SPACE before end.
 */
    int f;
}
