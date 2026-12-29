/*
JavadocRegexp
format = TODO
ignoreCase = (default)false
ignoreMarkup = (default)false
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocregexp;

public class InputJavadocRegexpSameLine {

    // 2 violations 3 lines below:
    //                            'Javadoc content matches the illegal pattern'
    //                            'Javadoc content matches the illegal pattern'
    /** TODO first */ int first; /** TODO second */ int second;

    /** TODO third */ int third; /** Fourth. */ int fourth; // violation 'Javadoc content matches'
}
