/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchMessages2 {

    private static final String FIXED = "fixed";

    private static final Object FIXED_OBJECT = "fixed";

    private static String SUFFIX = "suffix";

    private static final String MIXED = "part" + SUFFIX;

    private static final String BLANK;

    static {
        BLANK = "blank";
    }

    private String outerLabel;

    void secondArgumentNamesVariable(String name) {
        if (name.length() > 3) {
            // ok, the second message names the variable 'name'
            throw new TwoMessageException("plain text", "name missing");
        }
    }

    void literalFirstArgument(Throwable cause, String name) {
        if (name.length() > 3) {
            // ok, the cause argument carries the context
            throw new IllegalStateException("literal message", cause);
        }
    }

    void literalSecondArgument(Throwable cause, String name) {
        if (name.length() > 3) {
            // ok, only the first argument can be the message
            throw new ContextException(cause, "literal message", 0);
        }
    }

    void nestedPlusMessage(String name) {
        if (name.length() > 3) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("part" + "one" + "two");
        }
    }

    void plusWithVariableMessage(String name) {
        if (name.length() > 3) {
            // ok, the message is computed from a variable
            throw new IllegalStateException("bad " + name);
        }
    }

    void ownConstantMessage(String name) {
        if (name.length() > 3) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException(FIXED);
        }
    }

    void sameClassConstantMessage(String name) {
        if (name.length() > 3) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException(
                    InputExceptionThrowShouldUseContextNonCatchMessages2.FIXED);
        }
    }

    void thisConstantMessage(String name) {
        if (name.length() > 3) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException(this.FIXED);
        }
    }

    static class ContextException extends RuntimeException {

        ContextException(Throwable cause, String message, int code) {
            super(message, cause);
        }
    }

    static class TwoMessageException extends RuntimeException {

        TwoMessageException(String message, String detail) {
            super(message);
        }
    }

    static class StaticNested {

        void check() {
            if (buildValue().length() > 3) {
                // ok, a static nested class has no outer context
                throw new IllegalStateException("too long");
            }
        }

        private static String buildValue() {
            return "value";
        }
    }

    void plusVariableInMiddleMessage(String name) {
        if (name.length() > 3) {
            // ok, the message is computed from a variable
            throw new IllegalStateException("bad " + name + " here");
        }
    }
}
