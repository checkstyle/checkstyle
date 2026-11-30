/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchEdgeCases {

    private String message = "error";

    static class StaticInitNoContext {
        private String instanceField = "instance";

        static {
            if (Boolean.getBoolean("test")) {
                // ok, no static context variables exist in scope
                throw new IllegalStateException("static init failed");
            }
        }
    }

    static class StaticInitWithContext {
        static String configFile = "checkstyle.xml";

        static {
            if (configFile.length() > 10) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException("bad config");
            }
        }
    }

    static class StaticMethodCase {
        static String staticField = "static";

        static void check(int code) {
            switch (code) {
                case 0 -> System.out.println("zero");
                // ok, uses static field 'staticField'
                default -> throw new IllegalStateException(staticField);
            }
        }
    }

    void methodFieldCondition(String param) {
        if (message.isEmpty()) {
            // ok, message names field 'message' of the branch condition
            throw new IllegalArgumentException("empty message");
        }
    }

    void methodLambdaParam(String outer) {
        java.util.function.Consumer<String> consumer = item -> {
            if (item.length() > 5) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalArgumentException("too long");
            }
        };
        consumer.accept(outer);
    }

    void methodNestedClass(String outerParam) {
        class Inner {
            void innerMethod(int code) {
                switch (code) {
                    case 0 -> System.out.println("zero");
                    // violation below 'Exception throw should always use context variables.'
                    default -> throw new IllegalStateException("bad value");
                }
            }
        }
        new Inner().innerMethod(1);
    }

    record MyRecord(String name) {
        public MyRecord {
            if (name.length() > 10) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalArgumentException("too long");
            }
        }
    }

    void methodCallOnParam(String param) {
        if (param.length() > 10) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalArgumentException("too long");
        }
    }
}
