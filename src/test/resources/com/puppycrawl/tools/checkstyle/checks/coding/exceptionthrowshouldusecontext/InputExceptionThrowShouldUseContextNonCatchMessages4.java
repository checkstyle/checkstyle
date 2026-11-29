/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchMessages4 {

    static class Base {

        String inherited = "inherited";
    }

    static class Derived extends Base {

        void concatLiteralMessage(String name) {
            if (name.length() > 3) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException("input is" + " too long");
            }
        }

        void concatInheritedMessage(String name) {
            if (name.length() > 3) {
                // ok, the message is computed from the inherited field
                throw new IllegalStateException("name: " + inherited);
            }
        }

        void inheritedFieldMessage(String name) {
            if (name.length() > 3) {
                // ok, the message uses the inherited field, so it is not fixed text
                throw new IllegalStateException(this.inherited);
            }
        }
    }

    void value() {
        System.out.println("value");
    }

    void methodNameShadowsParam(String value) {
        if (value.length() > 3) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("too long");
        }
    }
}
