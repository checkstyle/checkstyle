/*
com.puppycrawl.tools.checkstyle.checks.javadoc.AbstractJavadocCheckTest$ParseJavadocOnlyCheck

*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.abstractjavadoc;

public class InputAbstractJavadocSameLineParseErrorCache {
    // violation below 'Javadoc comment at column 4 has parse error.'
    /**@see*/ int first; /** Valid summary. */ int second;
}
