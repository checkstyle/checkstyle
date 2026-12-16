package com.sun.checkstyle.test.chapter10programmingpractices.rule101access;

// violation first line 'Header mismatch'

/**
 * Test input for providing access to instance and class variables.
 */
public final class InputProvidingAccessInvalid {

    /** Maximum count, which is allowed as a class constant. */
    public static final int MAX_COUNT = 10;

    /** Shared counter that is not private. */
    public static int sharedCount;
    // violation above 'Variable 'sharedCount' must be private'

    /** Public final instance field without accessor methods. */
    public final int finalCount = 0;
    // violation above 'Variable 'finalCount' must be private'

    /** Protected instance field without accessor methods. */
    protected int protectedCount;
    // violation above 'Variable 'protectedCount' must be private'

    /** Package-private instance field without accessor methods. */
    int packageCount;
    // violation above 'Variable 'packageCount' must be private'

    /** Private instance field with accessor methods. */
    private int count;

    /**
     * Returns the count.
     *
     * @return the count.
     */
    public int getCount() {
        return count;
    }

    /**
     * Sets the count.
     *
     * @param value new count.
     */
    public void setCount(final int value) {
        this.count = value;
    }

}
