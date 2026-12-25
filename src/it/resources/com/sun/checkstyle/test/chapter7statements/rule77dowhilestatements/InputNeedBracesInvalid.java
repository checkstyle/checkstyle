package com.sun.checkstyle.test.chapter7statements.rule77dowhilestatements;

// violation first line 'Header mismatch'

/**
 * Test input for braces of do-while, valid close to invalid.
 */
public final class InputNeedBracesInvalid {

    /**
     * Counts down with and without braces.
     *
     * @param start dummy start value.
     * @return final count.
     */
    public int countDown(final int start) {
        int count = start;
        do {
            count--;
        } while (count > 0);
        do count--; while (count > 0);
        // violation above ''do' construct must use '{}'s.'
        return count;
    }

}
