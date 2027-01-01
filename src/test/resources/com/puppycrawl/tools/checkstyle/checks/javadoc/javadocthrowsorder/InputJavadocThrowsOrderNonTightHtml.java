/*
JavadocThrowsOrder
violateExecutionOnNonTightHtml = true


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocthrowsorder;

public class InputJavadocThrowsOrderNonTightHtml {

    // violation 4 lines below 'Unclosed HTML tag found: p'
    // violation 6 lines below """@throws tag for 'IllegalArgumentException'
    // should be placed alphabetically before 'NullPointerException'."""
    /**
     * <p>Paragraph with an omitted end tag.
     *
     * @throws NullPointerException if input is null.
     * @throws IllegalArgumentException if input is invalid.
     */
    void invalidThrows() {
    }

}
