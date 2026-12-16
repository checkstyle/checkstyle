package com.sun.checkstyle.test.chapter10programmingpractices.rule103constants;

// violation first line 'Header mismatch'

/**
 * Test input for constants, valid close to invalid.
 */
public final class InputMagicNumberInvalid {

    /** Maximum count, a constant definition may hold a literal. */
    private static final int MAX_COUNT = 10;

    /**
     * Uses a constant and an allowed counter value.
     *
     * @param count upper bound.
     * @return accumulated value.
     */
    public int sum(final int count) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            total += i;
        }
        return total;
    }

    /**
     * Uses 2 outside a loop, allowed by the check but not by Sun.
     *
     * @param value number to double.
     * @return doubled value.
     */
    public int twice(final int value) {
        return value * 2;
    }

    /**
     * Uses a literal directly instead of a constant.
     *
     * @return a magic number.
     */
    public int magicValue() {
        int result = 3;
        // violation above ''3' is a magic number.'
        return result;
    }

    /**
     * Returns the constant value.
     *
     * @return the maximum count.
     */
    public int maxCount() {
        return MAX_COUNT;
    }

    /**
     * Returns another literal directly.
     *
     * @return a magic number.
     */
    public int anotherMagicValue() {
        return 100;
        // violation above ''100' is a magic number.'
    }

}
