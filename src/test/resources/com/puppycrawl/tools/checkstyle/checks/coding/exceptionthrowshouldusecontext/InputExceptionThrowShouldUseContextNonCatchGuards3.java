/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchGuards3 {

    private static String label;

    void nullOrEmptyGuard(String param, java.util.List<String> items) {
        if (param == null || items.isEmpty()) {
            // ok, a null or empty guard has no value to report
            throw new IllegalStateException("missing value");
        }
    }

    void nullOrOtherCondition(String param, boolean flag) {
        if (param == null || flag) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("missing value");
        }
    }

    void nullAndOtherCondition(String param, String name) {
        if (param == null && name.length() > 0) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("missing value");
        }
    }

    void negatedNull(String param) {
        if (!(param == null)) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("value required");
        }
    }

    void negatedSizeZero(java.util.List<String> items) {
        if (!(items.size() == 0)) {
            // ok, a negated emptiness test has no value to report
            throw new IllegalStateException("empty value");
        }
    }

    void equalsNullCall(String value) {
        if (value.equals(null)) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("missing input");
        }
    }

    void otherCallWithNullArg() {
        if (check(null)) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("invalid state");
        }
    }

    void containsNull(java.util.List<String> items) {
        if (items.contains(null)) {
            // ok, a null guard has no value to report
            throw new IllegalStateException("null entry");
        }
    }

    void whileNullGuard(String param) {
        while (param == null) {
            // ok, a null guard has no value to report
            throw new IllegalStateException("value required");
        }
    }

    void doWhileNullGuard(String param) {
        do {
            // ok, a null guard has no value to report
            throw new IllegalStateException("value required");
        } while (param == null);
    }

    void forNullGuard(String param) {
        for (; param == null;) {
            // ok, a null guard has no value to report
            throw new IllegalStateException("value required");
        }
    }

    private static boolean check(Object value) {
        return value != null;
    }
}
