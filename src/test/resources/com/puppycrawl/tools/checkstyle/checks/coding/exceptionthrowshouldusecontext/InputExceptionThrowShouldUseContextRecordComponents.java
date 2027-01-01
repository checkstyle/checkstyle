/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

import java.io.IOException;

public record InputExceptionThrowShouldUseContextRecordComponents(String name) {

    // Uses the record component in a catch block.
    void reproCatch(String id) {
        try {
            risky();
        }
        catch (IOException ex) {
            // ok - uses 'name' through this
            throw new RuntimeException("failed: " + this.name, ex);
        }
    }

    // Missing context outside catch; only the record component is in scope.
    void missingOutsideCatch() {
        if (true) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("failed");
        }
    }

    void missingContext() {
        try {
            risky();
        }
        catch (IOException ex) {
            // violation below 'Exception throw should always use context variables.'
            throw new RuntimeException("failed", ex);
        }
    }

    static void staticMethod() {
        try {
            risky();
        }
        catch (IOException ex) {
            // ok - static method has no record components as context
            throw new RuntimeException("failed", ex);
        }
    }

    static {
        try {
            risky();
        }
        catch (IOException ex) {
            // ok - static initializer has no record components as context
            throw new RuntimeException("failed", ex);
        }
    }

    private static void risky() throws IOException {
    }

    record Empty() {

        void run() {
            try {
                risky();
            }
            catch (IOException ex) {
                // ok - no components available
                throw new RuntimeException("failed", ex);
            }
        }
    }

    record EmptyWithLocal() {
        EmptyWithLocal {
            final int local = 1;
            try {
                risky();
            }
            catch (IOException ex) {
                // violation below 'Exception throw should always use context variables.'
                throw new RuntimeException("failed", ex);
            }
        }
    }
}

interface InterfaceOuter {
    Object CONTEXT = new Object();

    static Runnable factory() {
        return new Runnable() {
            class Member {
                void check() {
                    try {
                        Integer.parseInt("1");
                    }
                    catch (NumberFormatException ex) {
                        // violation below 'Exception throw should always use context variables.'
                        throw new RuntimeException("failed", ex);
                    }
                    if (true) {
                        // violation below 'Exception throw should always use context variables.'
                        throw new IllegalStateException("failed");
                    }
                }
            }

            @Override
            public void run() {
            }
        };
    }
}
