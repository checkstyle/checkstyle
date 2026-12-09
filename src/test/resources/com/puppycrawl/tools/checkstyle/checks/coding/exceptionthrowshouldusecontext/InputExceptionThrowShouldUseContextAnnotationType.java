/*
ExceptionThrowShouldUseContext

*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public @interface InputExceptionThrowShouldUseContextAnnotationType {
    String TASK_NAME = "work";

    Runnable TASK = () -> {
        try {
            System.out.println("work");
        }
        catch (IllegalStateException ex) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("failed", ex);
        }
    };

    Runnable TASK_WITH_CONTEXT = () -> {
        try {
            System.out.println(TASK_NAME);
        }
        catch (IllegalStateException ex) {
            throw new IllegalArgumentException(TASK_NAME, ex);
        }
    };

    class Nested {
        void run(String name) {
            try {
                System.out.println(name);
            }
            catch (IllegalStateException ex) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalArgumentException("failed", ex);
            }
        }
    }
}
