/*
JavadocNoErrorInThrowsTag
violateExecutionOnNonTightHtml = true


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocnoerrorinthrowstag;

public class InputJavadocNoErrorInThrowsTagNonTightHtml {

    // violation 4 lines below 'Unclosed HTML tag found: p'
    // violation 5 lines below """Error type 'AssertionError' should not be documented in
    // '@throws' tag."""
    /**
     * <p>Paragraph with an omitted end tag.
     *
     * @throws AssertionError if the operation fails.
     */
    void documentsError() {
    }

}
