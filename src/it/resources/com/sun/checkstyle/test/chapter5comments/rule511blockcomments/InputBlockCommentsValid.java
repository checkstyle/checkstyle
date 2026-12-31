/*
 * InputBlockCommentsValid
 *
 * Version 1.0
 *
 * 31/12/2026
 *
 * Copyright (c) 2026 Some Company. All rights reserved.
 */

package com.sun.checkstyle.test.chapter5comments.rule511blockcomments;

/**
 * Valid examples of block comments.
 */
public final class InputBlockCommentsValid {

    /*
     * Describes the field below.
     */
    /** Constant used by sample methods. */
    private static final int INITIAL_VALUE = 1;

    /**
     * Demonstrates valid block comment indentation.
     *
     * @param input value to transform.
     * @return transformed value.
     */
    public int compute(final int input) {

        /*
         * Here is a block comment aligned with the statement below.
         */
        int result = input + INITIAL_VALUE;

        /*-
         * Here is a block comment with some very special
         * formatting that indent(1) should ignore.
         *
         *    one
         *        two
         *            three
         */
        if (result > 0) {
            result++;
        }

        /*
         * Block comment aligned with the return statement below.
         */
        return result;
    }

    /**
     * Demonstrates a block comment at the end of a method block.
     *
     * @param flag condition to check.
     */
    public void run(final boolean flag) {
        if (flag) {
            compute(INITIAL_VALUE);
        }

        /*
         * Aligned with the preceding statement at the end of the block.
         */
    }

}
