/*
JavadocRegexp
format = forbidden
ignoreCase = (default)false
ignoreMarkup = (default)false
violateExecutionOnNonTightHtml = (default)false

*/

package org.checkstyle.suppressionxpathfilter.javadoc.javadocregexp;

public class InputXpathJavadocRegexpMethod {

    /** Some allowed text. */
    void allowed() {
    }

    // violation below 'Javadoc content matches the illegal pattern'
    /** Some forbidden text. */
    void test() {
    }
}
