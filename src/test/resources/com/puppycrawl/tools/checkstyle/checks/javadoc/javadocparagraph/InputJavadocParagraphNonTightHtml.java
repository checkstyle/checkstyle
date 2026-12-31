/*
JavadocParagraph
allowNewlineParagraph = (default)true
violateExecutionOnNonTightHtml = true


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocparagraph;

// violation 5 lines below 'Unclosed HTML tag found: p'
// violation 5 lines below 'tag should be preceded with an empty line.'
/**
 * Summary.
 *
 * <p>First paragraph.
 * <p>Second paragraph.
 */
public class InputJavadocParagraphNonTightHtml {

    // violation 3 lines below 'tag should be preceded with an empty line.'
    /**
     * Summary.
     * <p>Closed paragraph.</p>
     */
    public void closedParagraph() {}
}
