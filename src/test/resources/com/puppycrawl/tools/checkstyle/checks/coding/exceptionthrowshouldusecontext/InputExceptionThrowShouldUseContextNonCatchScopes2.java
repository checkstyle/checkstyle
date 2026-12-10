/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchScopes2 {

    static class LocalContext {

        void localOnlyContext() {
            String region = "eu";
            if (region.length() > 1) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException("unsupported");
            }
        }
    }

    static class CtorContext {

        CtorContext(String name) {
            if (name.length() > 3) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException("too long");
            }
        }
    }

    static class LambdaContext {

        void lambdaParamContext() {
            java.util.function.Consumer<String> consumer = item -> {
                if (item.length() > 3) {
                    // violation below 'Exception throw should always use context variables.'
                    throw new IllegalStateException("too long");
                }
            };
        }
    }

    static class StaticInitContext {

        private String name;

        static {
            if (buildText().length() > 3) {
                // ok, instance fields are not available in a static initializer
                throw new IllegalStateException("too long");
            }
        }

        private static String buildText() {
            return "text";
        }
    }

    static class StaticInitViolation {

        private static String code = "x";

        static {
            if (code.length() > 3) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException("too long");
            }
        }
    }
}
