/*
ExceptionThrowShouldUseContext


*/

// non-compiled with javac: reference to non existent method, List.contains
// is called with an empty argument list to exercise that call shape
package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchGuardsNonCompilable {

    String label = "label";

    void containsNoArgument(java.util.List<String> items) {
        if (items.contains()) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("bad entry");
        }
    }
}
