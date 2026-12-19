/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchMessages3 {

    private static final String FIXED = "fixed";

    private static final Object FIXED_OBJECT = "fixed";

    private static String SUFFIX = "suffix";

    private static final String MIXED = "part" + SUFFIX;

    private static final String BLANK;

    static {
        BLANK = "blank";
    }

    private String outerLabel;

    private static String mutable = "mutable";

    void mutableFieldMessage(String name) {
        if (name.length() > 3) {
            // ok, the field is not a constant
            throw new IllegalStateException(mutable);
        }
    }

    void otherClassConstantMessage(String name) {
        if (name.length() > 3) {
            // ok, the constant belongs to another class
            throw new IllegalStateException(Other.FIXED);
        }
    }

    void newQualifierConstantMessage(String name) {
        if (name.length() > 3) {
            // ok, the constant is read through an instance of another class
            throw new IllegalStateException(new Other().FIXED);
        }
    }

    void objectConstantMessage(String name) {
        if (name.length() > 3) {
            // ok, the field is not a String constant
            throw new ObjectMessageException(FIXED_OBJECT);
        }
    }

    void blankConstantMessage(String name) {
        if (name.length() > 3) {
            // ok, a field assigned in a static block is not a compile-time constant
            throw new IllegalStateException(BLANK);
        }
    }

    void mixedConstantMessage(String name) {
        if (name.length() > 3) {
            // ok, the field is not a compile-time constant
            throw new IllegalStateException(MIXED);
        }
    }

    static class Other {

        static final String FIXED = "fixed";
    }

    class Inner {

        void innerThrowUsesOuterConstant(String name) {
            if (name.length() > 3) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException(FIXED);
            }
        }
    }

    class InnerContext {

        void check() {
            if (outerLabel.length() > 3) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException("too long");
            }
        }
    }

    static class DetailedException extends RuntimeException {

        DetailedException(String message, String detail, int code) {
            super(message);
        }
    }

    void secondOfThreeNamesVariable(String name) {
        if (name.length() > 3) {
            // ok, the second message names the variable 'name'
            throw new DetailedException(FIXED, "name missing", 0);
        }
    }

    static class ObjectMessageException extends RuntimeException {

        ObjectMessageException(Object message) {
            super(String.valueOf(message));
        }
    }
}
