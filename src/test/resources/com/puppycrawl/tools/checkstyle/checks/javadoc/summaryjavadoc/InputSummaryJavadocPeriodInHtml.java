/*
SummaryJavadoc
violateExecutionOnNonTightHtml = (default)false
forbiddenSummaryFragments = (default)^$
period = (default).


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.summaryjavadoc;

/**
 * Input for testing periods inside inline HTML, which end the first sentence like in javadoc.
 */
public class InputSummaryJavadocPeriodInHtml {

    /**
     * Delegates to foo.bar <b>right here.</b>
     */
    void periodAtEndOfBold() {}

    /**
     * Delegates to foo.bar <b>first. Second</b> part
     */
    void periodInsideBold() {}

    /**
     * Delegates to foo.bar, see <a href="docs.html">the docs.</a>
     */
    void periodInsideLink() {}

    /**
     * Delegates to foo.bar for:
     * <ul><li>one item. Two.</li></ul>
     */
    void periodInsideListItem() {}

    /**
     * <p>Delegates to foo.bar <b>here.</b>
     */
    void periodInsideBoldInUnclosedParagraph() {}

    /**
     * Delegates to foo.bar <b>here.</b><p>Next paragraph
     */
    void periodBeforeEndTagAndParagraph() {}

    /** Delegates to foo.bar.*/
    void periodAtEndOfJavadoc() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar <i>here.</i> More text
     */
    void periodBeforeEndTagAndMoreText() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.<b>bar</b> for details
     */
    void periodBeforeStartTag() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.{@code bar}
     */
    void periodBeforeInlineTag() {}

    // violation below 'First sentence .* missing an ending period.'
    /**
     * Delegates to foo.bar <b>here</b>
     */
    void noPeriodInBold() {}

    /**
     * <br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br>
     * <br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br>
     * Text after many line breaks.
     */
    void manyLeadingLineBreaks() {}
}
