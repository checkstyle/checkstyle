/*
JavadocParagraph
allowNewlineParagraph = (default)true
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocparagraph;

/**
 *
 * First paragraph of a class.
 */
public class InputJavadocParagraphFirstEmptyLine {

    /**
     *
     *
     * First paragraph after two empty lines.
     */
    void twoEmptyLines() {
    }

    // violation 3 lines below 'Redundant <p> tag.'
    /**
     *
     * <p>First paragraph with a tag.
     */
    void redundantTag() {
    }

    // violation 4 lines below 'Empty line should be followed by <p> tag on the next line.'
    /**
     *
     * First paragraph.
     *
     * Second paragraph.
     */
    void secondParagraph() {
    }

    // violation 3 lines below 'Empty line should be followed by <p> tag on the next line.'
    /**
     * {@code InputJavadocParagraphFirstEmptyLine}
     *
     * Second paragraph.
     */
    void inlineTagAsFirstParagraph() {
    }

    /**
     * <!-- comment -->
     *
     * First paragraph after a comment.
     */
    void commentBeforeFirstParagraph() {
    }

    // violation 4 lines below 'Redundant <p> tag.'
    /**
     * <!-- comment -->
     *
     * <p>First paragraph with a tag after a comment.
     */
    void redundantTagAfterComment() {
    }

    // violation 5 lines below 'Empty line should be followed by <p> tag on the next line.'
    /**
     * First paragraph.
     *
     * <!-- comment -->
     *
     * Second paragraph after a comment.
     */
    void commentBeforeSecondParagraph() {
    }

}
