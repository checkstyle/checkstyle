package com.sun.checkstyle.test.chapter7statements.rule77dowhilestatements;

// violation first line 'Header mismatch'

/**
 * Test input for opening brace of do-while, valid close to invalid.
 */
public final class InputLeftCurlyInvalid {

    /**
     * Counts down with the opening brace on and after the do line.
     *
     * @param start dummy start value.
     * @return final count.
     */
    public int countDown(final int start) {
        int count = start;
        do {
            count--;
        } while (count > 0);
        do
        { // violation ''{' at column 9 should be on the previous line.'
            count--;
        } while (count > 0);
        return count;
    }

}
