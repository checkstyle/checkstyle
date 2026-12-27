/*
JavadocUtilizingTrailingSpace
ignorePattern = (default)href\\s*=\\s*"[^"]*"|http://|https://|ftp://
ignoreTooShortPattern = (default)[.:,]$
lineLimit = (default)80
validateOnlyJoinableLines = false
violateExecutionOnNonTightHtml = (default)false

*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocutilizingtrailingspace;

/**
 * Test file for supplementary Unicode characters.
 */
public class InputJavadocUtilizingTrailingSpaceUnicode {

    // ok, 80 code points (5 supplementary emojis + space + 67 'a's)
    /**
     * 😀😀😀😀😀 aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
     */
    public void exactLimitWithUnicode() { }

    // violation 2 lines below 'Line is longer than 80 characters (found 81).'
    /**
     * 😀😀😀😀😀 aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
     */
    public void overLimitWithUnicode() { }

    // violation 2 lines below 'Line under-utilized (76/80). Words from below could be moved up'
    /**
     * aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
     * 😀😀😀 next
     */
    public void tooShortBeforeUnicodeFirstWord() { }

    // ok, 80 code points ending after inline tag with supplementary emojis
    /**
     * {@code 😀😀😀😀😀} aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
     */
    public void inlineTagWithUnicode() { }

    // ok, 80 code points ending with HTML element containing supplementary emojis
    /**
     * aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa <b>😀😀😀😀😀</b>
     */
    public void htmlTagWithUnicode() { }

    // ok, single inline tag with attached supplementary emoji and no trailing space
    /**
     * {@code aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa}😀
     */
    public void inlineTagWithAttachedUnicode() { }

    // violation 2 lines below 'Line is longer than 80 characters (found 83).'
    /**
     * {@code aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa} 😀
     */
    public void inlineTagWithSpacedUnicode() { }

}
