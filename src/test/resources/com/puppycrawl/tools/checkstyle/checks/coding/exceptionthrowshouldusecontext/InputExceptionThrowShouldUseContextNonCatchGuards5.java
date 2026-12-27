/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchGuards5 {

    void allNullOrGuard(String first, String second) {
        if (first == null || second == null) {
            // ok, a null guard has no value to report
            throw new IllegalArgumentException("missing");
        }
    }

    void bothLengthsGuard(String first, String second) {
        if (first.length() > 0 && second.length() > 0) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("too short");
        }
    }

    void countEqualsSize(int count, java.util.List<String> items) {
        if (count == items.size()) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("mismatch");
        }
    }

    void sizeEqualsCount(java.util.List<String> items, int count) {
        if (items.size() == count) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("mismatch");
        }
    }
}
