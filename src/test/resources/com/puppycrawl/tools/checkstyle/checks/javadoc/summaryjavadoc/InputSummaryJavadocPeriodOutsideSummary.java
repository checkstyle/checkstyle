/*
SummaryJavadoc
violateExecutionOnNonTightHtml = (default)false
forbiddenSummaryFragments = (default)^$
period = (default).


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.summaryjavadoc;

/**
 * Input for testing that a period after the first sentence does not end it.
 */
public class InputSummaryJavadocPeriodOutsideSummary {

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar for details
     *
     * @param value the value.
     */
    void periodInParamTag(int value) {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Uses version 1.2 of the format
     *
     * @return the value.
     */
    int periodInReturnTag() { return 0; }

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar with {@code a. b} as input
     */
    void periodInCodeTag() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar with {@link String#trim() trim. See also} as input
     */
    void periodInLinkLabel() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar for details
     *
     * <p>This paragraph has a period.</p>
     */
    void periodInLaterParagraph() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar for details
     *
     * <p>This paragraph has a <b>bold</b> period.
     */
    void periodAfterHtmlInUnclosedParagraph() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar for details
     * <p>Paragraph.</p> Text after the paragraph.
     */
    void periodAfterClosedParagraph() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar for details
     * <pre>code.</pre>
     * Text after the code.
     */
    void periodAfterPre() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar for details
     * <H3>Heading.</H3>
     */
    void periodInUpperCaseHeading() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar <!-- see foo. bar --> for details
     */
    void periodInHtmlComment() {}

    /**
     * Delegates to foo.bar for details.
     *
     * @param value the value.
     */
    void periodInSummary(int value) {}
}
