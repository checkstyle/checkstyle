/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

import java.io.IOException;

public class InputExceptionThrowShouldUseContextConstantField {
    private static final String PREFIX = "unable to parse";

    void method() {
        try {
            riskyOperation();
        }
        catch (IOException exc) {
            final String message = PREFIX + " (" + exc.getClass().getSimpleName() + ")";
            // violation below 'Exception throw should always use context variables.'
            throw new RuntimeException(message, exc);
        }
    }

    void methodWithParam(String param) {
        try {
            riskyOperation();
        }
        catch (IOException exc) {
            // ok, uses param
            final String message = PREFIX + ": " + param;
            throw new RuntimeException(message, exc);
        }
    }

    private void riskyOperation() throws IOException {
    }
}
