/*
JavadocRegexp
format = forbidden
ignoreCase = (default)false
ignoreMarkup = (default)false
violateExecutionOnNonTightHtml = (default)false

*/

package org.checkstyle.suppressionxpathfilter.javadoc.javadocregexp;

public class InputXpathJavadocRegexpField {

    // violation below 'Javadoc content matches the illegal pattern'
    /** Some forbidden text. */
    private int field;
}
