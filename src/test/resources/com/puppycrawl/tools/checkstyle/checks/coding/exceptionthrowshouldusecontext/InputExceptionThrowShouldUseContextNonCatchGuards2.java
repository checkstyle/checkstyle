/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchGuards2 {

    private static String label;

    void nullOnLeft(String param) {
        if (null == param) {
            // ok, a null guard has no value to report
            throw new IllegalArgumentException("value required");
        }
    }

    void parenthesisedNull(String param) {
        if ((param) == null) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("value required");
        }
    }

    void zeroEqualsSize(java.util.List<String> items) {
        if (0 == items.size()) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("no items");
        }
    }

    void zeroEqualsLength(String name) {
        if (0 == name.length()) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("empty value");
        }
    }

    void sizeEqualsZero(java.util.List<String> items) {
        if (items.size() == 0) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("empty list");
        }
    }

    void lengthCallEqualsZero(String name) {
        if (name.length() == 0) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("empty value");
        }
    }

    void lengthFieldEqualsZero(String[] names) {
        if (names.length == 0) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("empty value");
        }
    }

    void lengthVariableEqualsZero(int length) {
        if (length == 0) {
            // ok, a length of zero has no value to report
            throw new IllegalStateException("empty value");
        }
    }

    void countEqualsZero(int count) {
        if (count == 0) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("nothing processed");
        }
    }

    void bareIsNullHelper(String value) {
        if (isNull(value)) {
            // ok, a null guard has no value to report
            throw new IllegalStateException("value required");
        }
    }

    void bareIsEmptyHelper(String value) {
        if (isEmpty(value)) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("value required");
        }
    }

    void bareSizeCall() {
        if (size() == 0) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("empty value");
        }
    }

    private static boolean isNull(Object value) {
        return value == null;
    }

    private static boolean isEmpty(Object value) {
        return value == null;
    }

    private static int size() {
        return 0;
    }
}
