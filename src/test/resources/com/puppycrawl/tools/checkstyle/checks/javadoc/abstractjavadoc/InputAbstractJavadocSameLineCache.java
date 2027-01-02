/*
SummaryJavadoc
violateExecutionOnNonTightHtml = (default)false
forbiddenSummaryFragments = (default)^$
period = (default).


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.abstractjavadoc;

public class InputAbstractJavadocSameLineCache {
    // violation below 'First sentence of Javadoc is missing an ending period.'
    /** Valid summary. */ int first; /** Invalid summary */ int second;
    // violation below 'First sentence of Javadoc is missing an ending period.'
    /** Invalid summary */ int third; /** Valid summary. */ int fourth;
}
