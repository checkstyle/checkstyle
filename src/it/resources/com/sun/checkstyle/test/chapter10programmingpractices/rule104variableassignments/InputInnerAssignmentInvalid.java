package com.sun.checkstyle.test.chapter10programmingpractices.rule104variableassignments;

// violation first line 'Header mismatch'

/**
 * Test input for variable assignments, valid close to invalid.
 */
public final class InputInnerAssignmentInvalid {

    /**
     * Assigns the same value to two variables.
     *
     * @return sum of both values.
     */
    public int reset() {
        int first = 1;
        int second = 1;
        first = 0;
        second = 0;
        first = second = 0;
        // violation above 'Inner assignments should be avoided.'
        return first + second;
    }

    /**
     * Computes a result with an embedded assignment.
     *
     * @param base first value.
     * @param offset second value.
     * @return computed result.
     */
    public int compute(final int base, final int offset) {
        int total = base + offset;
        int result = total + 1;
        result = (total = base + offset) + 1;
        // violation above 'Inner assignments should be avoided.'
        return result + total;
    }

    /**
     * Checks a value assigned inside a condition.
     *
     * @return the value when it is not zero.
     */
    public int check() {
        int count = next();
        if (count != 0) {
            return count;
        }
        if ((count = next()) != 0) {
            // violation above 'Inner assignments should be avoided.'
            return count;
        }
        return 0;
    }

    /**
     * Returns the next value.
     *
     * @return the next value.
     */
    private int next() {
        return 1;
    }

}
