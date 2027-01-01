package com.puppycrawl.tools.checkstyle.grammar.comments;

/** Position of comment end should be the same for letters and emojis. */
public class InputBlockCommentsWithEmoji {

    /* ab */ int a;
    /* 😀😀 */ int b;

    /* ab
       ab */ int c;
    /* 😀😀
       😀😀 */ int d;

}
