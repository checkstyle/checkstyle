/*
JavadocUtilizingTrailingSpace
ignorePattern = (default)href\\s*=\\s*"[^"]*"|http://|https://|ftp://
ignoreTooShortPattern = (default)[.:,]$
lineLimit = (default)80
validateOnlyJoinableLines = (default)true
violateExecutionOnNonTightHtml = (default)false

*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocutilizingtrailingspace;

/**
 * Test file for Unicode with joinable lines enabled.
 */
public class InputJavadocUtilizingTrailingSpaceUnicodeJoinableLines {

    // violation 2 lines below 'Line under-utilized (75/80). Words from below could be moved up'
    /**
     * aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
     * 😀😀😀
     */
    public void joinableLineWithUnicode() { }

}
