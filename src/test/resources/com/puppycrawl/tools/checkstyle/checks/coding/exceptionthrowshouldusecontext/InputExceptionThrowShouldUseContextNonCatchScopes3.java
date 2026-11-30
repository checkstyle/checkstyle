/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchScopes3 {

    static void laterLocal() {
        if (Boolean.getBoolean("app.disabled")) {
            // ok, retries is declared after the throw, so it is out of scope here
            throw new IllegalStateException("Application disabled");
        }
        int retries = Integer.getInteger("app.retries", 3);
        System.out.println(retries);
    }

    static void siblingElseLocal() {
        if (Boolean.getBoolean("app.disabled")) {
            // ok, retries is declared in the sibling else block
            throw new IllegalStateException("Application disabled");
        }
        else {
            int retries = Integer.getInteger("app.retries", 3);
            System.out.println(retries);
        }
    }

    static void localBeforeThrow() {
        int retries = Integer.getInteger("app.retries", 3);
        if (Boolean.getBoolean("app.disabled")) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("Application disabled");
        }
        System.out.println(retries);
    }

    static void localBeforeThrowInSameBlock() {
        if (Boolean.getBoolean("app.disabled")) {
            int retries = Integer.getInteger("app.retries", 3);
            if (retries > 0) {
                // violation below 'Exception throw should always use context variables.'
                throw new IllegalStateException("Application disabled");
            }
        }
    }

    static void forInitLocal() {
        for (int index = 0; index < 3; index++) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("Application disabled");
        }
    }

    static void localInCompletedForLoop() {
        for (int index = 0; index < 3; index++) {
            System.out.println(index);
        }
        if (Boolean.getBoolean("app.disabled")) {
            // ok, index is out of scope after the loop
            throw new IllegalStateException("Application disabled");
        }
    }

    static void localAfterThrowSameLine() {
        if (Boolean.getBoolean("d")) { throw new IllegalStateException("x"); } int retries = 3;
        System.out.println(retries);
    }

    static void localBeforeThrowSameLine() {
        // violation below 'Exception throw should always use context variables.'
        int retries = 3; if (retries > 0) { throw new IllegalStateException("disabled"); }
        System.out.println(retries);
    }

    static void catchThrowWithLaterLocal() {
        try {
            Integer.parseInt("x");
        }
        catch (NumberFormatException ex) {
            // ok, retries is declared after the catch block, so it is out of scope here
            throw new IllegalStateException("parse failed");
        }
        int retries = 3;
        System.out.println(retries);
    }

    static void resourceAfterThrow() {
        if (Boolean.getBoolean("app.disabled")) {
            // ok, the resource is declared after the throw, so it is out of scope here
            throw new IllegalStateException("Application disabled");
        }
        try (java.util.Scanner scanner = new java.util.Scanner("x")) {
            System.out.println(scanner);
        }
    }

    static void siblingBlockLocal() {
        if (Boolean.getBoolean("app.disabled")) {
            int retries = Integer.getInteger("app.retries", 3);
            System.out.println(retries);
        }
        else {
            // ok, retries is declared in the sibling if block
            throw new IllegalStateException("Application disabled");
        }
    }
}
