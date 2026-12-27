/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatch {

    private static final String UNKNOWN_COLUMN_MSG = "Unknown column";
    private static final String CONCAT_MSG = "Unknown " + "column";
    private static final String COMPUTED_MSG = buildMessage();
    private String message = "error";

    private static String buildMessage() {
        return "computed";
    }

    String methodResolveName(String name, int checkerThreadsNumber) {
        if (checkerThreadsNumber > 1) {
            if ("Checker".equals(name)) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalArgumentException(
                        "Multi thread mode for Checker module is not implemented");
            }
        }
        return name;
    }

    void methodSwitchDefault(int code) {
        switch (code) {
            case 1 -> System.out.println("one");
            // violation below 'Exception throw should always use context variables.'
            default -> throw new IllegalStateException("Incorrect token type");
        }
    }

    static void methodForLoop(String... lines) {
        for (int index = 0; index < lines.length; index++) {
            final String line = lines[index];
            if (line.indexOf('\n') != -1) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalArgumentException("comment lines cannot contain newlines");
            }
        }
    }

    Object methodConstantMessage(int column) {
        return switch (column) {
            case 0 -> "zero";
            // violation below 'Exception throw should always use context variables.'
            default -> throw new IllegalStateException(UNKNOWN_COLUMN_MSG);
        };
    }

    Object methodConcatConstant(int column) {
        return switch (column) {
            case 0 -> "zero";
            // violation below 'Exception throw should always use context variables.'
            default -> throw new IllegalStateException(CONCAT_MSG);
        };
    }

    void methodUsageMessage(String... args) {
        if (args.length < 2) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException(
                    "Usage: SearchIndexGenerator <xdocsDir> <outputFilePath>");
        }
    }

    void methodWhileLoop(String name) {
        int count = 0;
        while (count < 3) {
            count++;
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("too many attempts");
        }
    }

    void methodDoWhile(String input) {
        int attempts = 0;
        do {
            attempts++;
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("failed");
        } while (attempts < 3);
    }
}
