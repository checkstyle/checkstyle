/*
ExceptionThrowShouldUseContext

*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextLocalEnums {

    static void enumInsideCatch(String name) {
        try {
            System.out.println(name);
        }
        catch (IllegalStateException ex) {
            enum Nested {
                INSTANCE;

                void fail() {
                    throw new IllegalArgumentException("unrelated");
                }
            }

            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("failed", ex);
        }
    }

    static void enumOutsideCatch() {
        enum Nested {
            INSTANCE;

            private final String label = "nested";
        }

        try {
            System.out.println("work");
        }
        catch (IllegalStateException ex) {
            throw new IllegalArgumentException("no context in scope", ex);
        }
    }
}
