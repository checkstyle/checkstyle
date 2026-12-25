/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

import java.io.IOException;

public record InputExceptionThrowShouldUseContextRecordComponents2(String name) {

    InputExceptionThrowShouldUseContextRecordComponents2() {
        this(switch (System.getProperty("mode", "")) {
            case "invalid" -> throw new IllegalArgumentException("failed");
            default -> "";
        });
    }

    static Runnable staticFactory() {
        return new Runnable() {
            class Member {
                void check() {
                    try {
                        risky();
                    }
                    catch (IOException ex) {
                        throw new RuntimeException("failed", ex);
                    }
                    if (true) {
                        throw new IllegalStateException("failed");
                    }
                }
            }

            @Override
            public void run() {
                try {
                    risky();
                }
                catch (IOException ex) {
                    // No enclosing record instance is available in the static factory.
                    throw new RuntimeException("failed", ex);
                }
                if (true) {
                    throw new IllegalStateException("failed");
                }
            }
        };
    }

    Runnable instanceFactory() {
        return new Runnable() {
            class Member {
                void check() {
                    try {
                        risky();
                    }
                    catch (IOException ex) {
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
                if (true) {
                    // violation below 'Exception throw should always use context variables.'
                    throw new IllegalStateException("failed");
                }
            }
        };
    }

    static {
        record Local(String value) {
            Local {
                try {
                    risky();
                }
                catch (IOException ex) {
                    // violation below 'Exception throw should always use context variables.'
                    throw new RuntimeException("failed", ex);
                }
                if (true) {
                    // violation below 'Exception throw should always use context variables.'
                    throw new IllegalStateException("failed");
                }
            }
        }
    }

    private static void risky() throws IOException {
    }
}
