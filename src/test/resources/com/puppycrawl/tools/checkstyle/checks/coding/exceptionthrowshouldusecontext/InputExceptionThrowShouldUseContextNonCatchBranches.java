/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchBranches {

    void directForViolation(int limit) {
        for (int index = 0; index < limit; index++) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("too many");
        }
    }

    void directWhileViolation(String name) {
        while (name.length() < 3) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("too short");
        }
    }

    void directDoWhileViolation(String name) {
        do {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("too short");
        } while (name.length() < 3);
    }

    void forEachNamesElement(java.util.List<String> items) {
        for (String item : items) {
            // ok, the message names the element variable 'item'
            throw new IllegalStateException("item missing");
        }
    }

    void forInitNamesVariable(int limit) {
        for (int index = 0, start = 5; index < limit; index++) {
            // ok, the message names the init variable 'start'
            throw new IllegalStateException("start invalid");
        }
    }

    void forConditionNamesVariable(int limit) {
        for (int index = 0; index < limit; index++) {
            // ok, the message names the condition variable 'limit'
            throw new IllegalStateException("limit exceeded");
        }
    }

    void forIteratorNamesVariable(int limit, int step) {
        for (int index = 0; index < limit; index += step) {
            // ok, the message names the iterator variable 'step'
            throw new IllegalStateException("step too large");
        }
    }

    void whileNamesCondition(String name) {
        while (name.length() < 3) {
            // ok, the message names the condition variable 'name'
            throw new IllegalStateException("name too short");
        }
    }

    void doWhileNamesCondition(String name) {
        do {
            // ok, the message names the condition variable 'name'
            throw new IllegalStateException("name too short");
        } while (name.length() < 3);
    }

    void switchNamesSelector(String name) {
        switch (name) {
            case "a" -> {
                // ok, the message names the selector variable 'name'
                throw new IllegalStateException("name not allowed");
            }
            default -> {
            }
        }
    }

    void whileMessageNamesBodyVariable(java.util.List<String> items) {
        while (items.size() > 1) {
            String first = items.get(0);
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("first entry rejected");
        }
    }

    void throwVariableInBranch(IllegalStateException failure, boolean flag) {
        if (flag) {
            // ok, not a new exception
            throw failure;
        }
    }

    void mixedCaseNamesVariable(String userName) {
        if (userName.length() > 3) {
            // ok, the message names the variable 'userName' in a different case
            throw new IllegalStateException("USERNAME too long");
        }
    }

    void secondOperandNamesVariable(boolean flag, String name) {
        if (flag && name.length() > 0) {
            // ok, the message names the second operand variable 'name'
            throw new IllegalStateException("name missing");
        }
    }
}
