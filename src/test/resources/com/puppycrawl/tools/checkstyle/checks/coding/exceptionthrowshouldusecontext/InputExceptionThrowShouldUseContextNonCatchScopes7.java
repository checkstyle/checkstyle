/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchScopes7 {

    static void methodA() {
        int retries = 3;
        System.out.println(retries);
    }

    static void methodB() {
        if (Boolean.getBoolean("d")) {
            // ok, retries is declared in another method, so it is not context here
            throw new IllegalStateException("disabled");
        }
    }

    static void runIt(Runnable runnable) {
        runnable.run();
    }

    static void lambdaLocal() {
        runIt(() -> {
            int inner = 1;
            System.out.println(inner);
        });
        if (Boolean.getBoolean("d")) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("disabled");
        }
    }

    static void anonClassLocal() {
        System.out.println(new Object() {
            void method() {
                int inner = 1;
                System.out.println(inner);
            }
        });
        if (Boolean.getBoolean("d")) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("disabled");
        }
    }

    static void localClassLocal() {
        class Local {
            void method() {
                int inner = 1;
                System.out.println(inner);
            }
        }
        System.out.println(new Local());
        if (Boolean.getBoolean("d")) {
            // ok, the local class body is a nested type, so its variable is not context here
            throw new IllegalStateException("disabled");
        }
    }

    static Object getObject() {
        return "x";
    }

    static void patternAfter() {
        if (Boolean.getBoolean("d")) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("disabled");
        }
        if (getObject() instanceof String text) {
            System.out.println(text);
        }
    }

    static void forEachAfter() {
        if (Boolean.getBoolean("d")) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("disabled");
        }
        for (String item : java.util.List.of("a")) {
            System.out.println(item);
        }
    }

    static void catchAfterLocal() {
        try {
            Integer.parseInt("x");
        }
        catch (NumberFormatException ex) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("parse failed");
        }
        int retries = 3;
        System.out.println(retries);
    }
}
