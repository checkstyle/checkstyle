/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchScopes6 {

    static void sameLineDeclaredAfter() {
        // violation below 'Exception throw should always use context variables.'
        if (Boolean.getBoolean("x")) { throw new IllegalStateException("off"); } String later = "y";
    }

    static void sameLineDeclaredBefore() {
        // violation below 'Exception throw should always use context variables.'
        String earlier = "y"; if (Boolean.getBoolean("x")) { throw new IllegalStateException("x"); }
    }
}
