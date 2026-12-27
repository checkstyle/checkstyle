/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchMoreBranches {

    private static final String UNKNOWN_COLUMN_MSG = "Unknown column";
    private static final String CONCAT_MSG = "Unknown " + "column";
    private static final String COMPUTED_MSG = buildMessage();
    private String message = "error";

    private static String buildMessage() {
        return "computed";
    }

    void methodForEach(java.util.List<String> items) {
        for (String item : items) {
            if (item.length() > 5) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalArgumentException("bad entry");
            }
        }
    }

    void methodElseBranch(String name) {
        if (name != null) {
            System.out.println(name);
        }
        else {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("missing value");
        }
    }

    void methodNoArgs(String param) {
        if (param == null) {
            // violation below 'Exception throw should always use context variables.'
            throw new RuntimeException();
        }
    }

    void methodUsesContext(String name) {
        if (name == null) {
            // ok, uses 'name'
            throw new IllegalArgumentException("missing name: " + name);
        }
    }

    void methodNamesParam(String config) {
        if (config == null) {
            // ok, message names 'config'
            throw new IllegalArgumentException("config can not be null");
        }
    }

    void methodNamesParamCase(String outputStreamOptions) {
        if (outputStreamOptions == null) {
            // ok, message names 'outputStreamOptions' ignoring case
            throw new IllegalArgumentException(
                    "Parameter outputstreamoptions can not be null");
        }
    }

    static class NoContext {
        void method() {
            if (Math.random() > 0.5) {
                // ok, no context variables exist in scope
                throw new IllegalStateException("unlucky");
            }
        }
    }

    private InputExceptionThrowShouldUseContextNonCatchMoreBranches() {
        // ok, straight-line throw with no enclosing branch
        throw new UnsupportedOperationException("do not instantiate.");
    }

    Object methodConstantPlusVar(int column) {
        return switch (column) {
            case 0 -> "zero";
            // ok, uses 'column'
            default -> throw new IllegalStateException(UNKNOWN_COLUMN_MSG + column);
        };
    }

    void methodNestedLambda(String param) {
        if (param != null) {
            Runnable task = () -> {
                // ok, throw inside a lambda belongs to the lambda scope
                throw new RuntimeException("from lambda");
            };
            task.run();
        }
    }

    void methodNonFinalField(String param) {
        if (param == null) {
            // ok, uses non-final field 'message'
            throw new IllegalArgumentException(message);
        }
    }

    void methodComputedConstant(int code) {
        switch (code) {
            case 0 -> System.out.println("zero");
            // ok, uses 'COMPUTED_MSG', not a literal constant
            default -> throw new IllegalStateException(COMPUTED_MSG);
        }
    }
}
