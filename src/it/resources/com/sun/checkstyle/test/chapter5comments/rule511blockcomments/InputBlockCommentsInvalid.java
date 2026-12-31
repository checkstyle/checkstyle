/*
 * InputBlockCommentsInvalid
 *
 * Version 1.0
 *
 * 31/12/2026
 *
 * Copyright (c) 2026 Some Company. All rights reserved.
 */

package com.sun.checkstyle.test.chapter5comments.rule511blockcomments;

/**
 * Invalid examples of block comments.
 */
public final class InputBlockCommentsInvalid {

      /*
       * Misaligned block comment before a field.
       */
    // violation 3 lines above 'Block comment has incorrect.*level 6.*is 4.*'
    /** Sample constant. */
    private static final int INITIAL_VALUE = 1;

    /**
     * Demonstrates invalid block comment indentation inside a method.
     *
     * @param input value to transform.
     * @return transformed value.
     */
    public int compute(final int input) {

          /*
           * Over-indented block comment before a statement.
           */
        // violation 3 lines above 'Block comment has incorrect.*10.*8.*'
        int result = input + INITIAL_VALUE;

    /*
     * Under-indented block comment before a statement.
     */
        // violation 3 lines above 'Block comment has incorrect.*4.*8.*'
        return result;
    }

    /**
     * Demonstrates a misaligned block comment at the end of a block.
     *
     * @param flag condition to check.
     */
    public void run(final boolean flag) {
        if (flag) {
            compute(INITIAL_VALUE);
        }

            /*
             * Misaligned block comment at the end of the block.
             */
        // violation 3 lines above 'Block comment has incorrect.*12.*8.*'
    }

}
