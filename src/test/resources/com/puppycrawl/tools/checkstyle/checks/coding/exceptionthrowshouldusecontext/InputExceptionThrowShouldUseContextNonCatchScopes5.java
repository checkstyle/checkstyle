/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchScopes5 {

    private String label = "label";

    static {
        class Local {

            private final Runnable action = () -> {
                if (Boolean.getBoolean("app.disabled")) {
                    // violation below 'Exception throw should always use context variables.'
                    throw new IllegalStateException("disabled");
                }
            };
        }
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
}
