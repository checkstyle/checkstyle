/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchScopes4 {

    private String label = "label";

    static {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                if (Boolean.getBoolean("app.disabled")) {
                    // violation below 'Exception throw should always use context variables.'
                    throw new IllegalStateException("disabled");
                }
            }
        };
        task.run();
    }

    class Inner {

        static void staticInInner() {
            if (Boolean.getBoolean("app.disabled")) {
                // ok, a static method cannot use the outer instance field
                throw new IllegalStateException("disabled");
            }
        }
    }
}
