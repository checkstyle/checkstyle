/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchBranches2 {

    void forBodyVariableMessage(java.util.List<String> items) {
        for (int index = 0; index < items.size(); index++) {
            int retries = index;
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("retries exhausted");
        }
    }
}
