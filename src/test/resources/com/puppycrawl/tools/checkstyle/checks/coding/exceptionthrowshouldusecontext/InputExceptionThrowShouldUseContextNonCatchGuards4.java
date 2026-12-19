/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchGuards4 {

    private static String label;

    void sizeNotZero(java.util.List<String> items) {
        if (items.size() != 0) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("empty value");
        }
    }

    void oneEqualsSize(java.util.List<String> items) {
        if (1 == items.size()) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("bad entry");
        }
    }

    void zeroEqualsCount(int count) {
        if (0 == count) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("bad value");
        }
    }

    void sizeEqualsOne(java.util.List<String> items) {
        if (items.size() == 1) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("bad entry");
        }
    }

    void containsValue(java.util.List<String> items) {
        if (items.contains("x")) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("bad entry");
        }
    }

    void hashCodeEqualsZero(java.util.List<String> items) {
        if (items.hashCode() == 0) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("bad entry");
        }
    }

    void zeroEqualsSizeMinusOne(java.util.List<String> items) {
        if (0 == items.size() - 1) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("bad index");
        }
    }
}
