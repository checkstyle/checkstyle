/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchGuards {

    void methodNullGuardStaticMessage(String param) {
        if (param == null) {
            // ok, a null guard has no value to report
            throw new IllegalArgumentException("value required");
        }
    }

    void methodEmptyGuard(java.util.List<String> items) {
        if (items.isEmpty()) {
            // ok, an empty guard has no value to report
            throw new IllegalStateException("no items");
        }
    }

    void methodBlankGuard(String name) {
        if (name.isBlank()) {
            // ok, a blank guard has no value to report
            throw new IllegalArgumentException("blank value");
        }
    }

    void methodNullEmptyConjunction(String value, java.util.List<String> items) {
        if (value == null && items.isEmpty()) {
            // ok, a null and empty guard has no value to report
            throw new IllegalStateException("missing");
        }
    }

    void methodNotEmptyGuard(java.util.List<String> items) {
        if (!items.isEmpty()) {
            // ok, an already set guard has no value to report
            throw new IllegalStateException("already set");
        }
    }

    void methodSizeZeroGuard(java.util.List<String> items) {
        if (items.size() == 0) {
            // ok, a zero size guard has no value to report
            throw new IllegalStateException("none");
        }
    }

    void methodLengthZeroGuard(String... args) {
        if (args.length == 0) {
            // ok, a zero length guard has no value to report
            throw new IllegalArgumentException("none");
        }
    }

    void methodContainsNullGuard(java.util.List<String> items) {
        if (items.contains(null)) {
            // ok, a null presence guard has no value to report
            throw new IllegalArgumentException("null entry");
        }
    }

    void methodIsNullGuard(String value) {
        if (java.util.Objects.isNull(value)) {
            // ok, a null guard has no value to report
            throw new IllegalArgumentException("missing");
        }
    }

    void methodNotNullGuard(String param) {
        if (param != null) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("unexpected");
        }
    }

    void methodNotNullPresenceGuard(String value) {
        if (!java.util.Objects.isNull(value)) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("present");
        }
    }

    void methodWordMatchValue(String name) {
        if (name.length() > 5) {
            // ok, message names 'name' ignoring case
            throw new IllegalArgumentException("NAME is too long");
        }
    }
}
