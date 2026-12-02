/*
SummaryJavadoc
violateExecutionOnNonTightHtml = (default)false
forbiddenSummaryFragments = when creating|<b>bold</b>|later text
period = (default).


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.summaryjavadoc;

/**
 * Input for testing which text is searched for forbidden fragments.
 */
public class InputSummaryJavadocForbiddenFragmentFirstSentence {

    // violation below 'Forbidden summary fragment.'
    /**
     * Calls {@link String#format(String, Object...)} when creating the message.
     */
    void fragmentAfterLinkWithPeriods() {}

    // violation below 'Forbidden summary fragment.'
    /**
     * Uses <b>bold</b> text.
     */
    void fragmentInHtml() {}

    /**
     * Uses plain text. Then later text.
     */
    void fragmentAfterFirstSentence() {}

    /**
     * Uses plain text.
     *
     * <p>Some later text.
     */
    void fragmentInLaterParagraph() {}
}
