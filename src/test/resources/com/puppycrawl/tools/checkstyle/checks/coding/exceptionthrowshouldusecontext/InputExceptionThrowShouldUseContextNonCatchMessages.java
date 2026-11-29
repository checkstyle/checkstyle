/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchMessages {

    private static final String UNKNOWN_COLUMN_MSG = "Unknown column";

    private static String buildMessage() {
        return "computed";
    }

    void methodComputedMessage(int code) {
        if (code > 0) {
            // ok, the message is computed by a method call
            throw new IllegalStateException(buildMessage());
        }
    }

    void methodLiteralPlusCall(int code) {
        if (code > 0) {
            // ok, the message is computed by a method call
            throw new IllegalStateException("error: " + buildMessage());
        }
    }

    Object methodQualifiedConstant(int column) {
        return switch (column) {
            case 0 -> "zero";
            // violation below 'Exception throw should always use context variables.'
            default -> throw new IllegalStateException(
                    InputExceptionThrowShouldUseContextNonCatchMessages.UNKNOWN_COLUMN_MSG);
        };
    }

    void methodInfiniteFor(String param) {
        for (;;) {
            // ok, an infinite loop tests no value
            throw new IllegalStateException("stuck");
        }
    }

    static class OtherConstants {
        static final String CONSTANT = "other";
    }

    Object methodOtherClassConstant(int column) {
        return switch (column) {
            case 0 -> "zero";
            // ok, a constant from another class is not resolved
            default -> throw new IllegalStateException(OtherConstants.CONSTANT);
        };
    }

    void methodLiteralConcatMessage(int code) {
        switch (code) {
            case 0 -> System.out.println("zero");
            // violation below 'Exception throw should always use context variables.'
            default -> throw new IllegalStateException("part1 " + "part2");
        }
    }

    Object methodThisConstant(int column) {
        return switch (column) {
            case 0 -> "zero";
            // violation below 'Exception throw should always use context variables.'
            default -> throw new IllegalStateException(this.UNKNOWN_COLUMN_MSG);
        };
    }

    void methodTryBlock(String param) {
        try {
            // ok, throw in a try block has no enclosing branch
            throw new IllegalStateException("in try");
        }
        catch (Exception ex) {
            System.out.println("caught");
        }
    }
}
