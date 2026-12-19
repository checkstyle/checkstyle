package com.sun.checkstyle.test.chapter7statements.rule77dowhilestatements;

// violation first line 'Header mismatch'

/**
 * Test input for spaces around while of do-while, valid close to invalid.
 */
public final class InputWhitespaceAroundInvalid {

    /**
     * Counts down with and without spaces around while.
     *
     * @param start dummy start value.
     * @return final count.
     */
    public int countDown(final int start) {
        int count = start;
        do {
            count--;
        } while (count > 0);
        do {
            count--;
        } while(count > 0);
        // violation above ''while' is not followed by whitespace.'
        do {
            count--;
        }while (count > 0);
        // 2 violations above:
        //  ''}' is not followed by whitespace.'
        //  ''while' is not preceded with whitespace.'
        return count;
    }

}
