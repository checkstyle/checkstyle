/*
RequireThis
checkFields = (default)true
checkMethods = false
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables5 {

    String p;

    public void nestedAndFieldBeforePattern(Object o, boolean flag) {
        if (flag && (identity(p) && o instanceof String p)) {
            // violation above 'Reference to instance variable 'p' needs "this.".'
            p.length();
        }
        if (((o instanceof String p ? (Object) "" : 1) instanceof String q)) {
            p.length(); // violation 'Reference to instance variable 'p' needs "this.".'
        }
        if (!(o instanceof String p) && flag) {
            o = "";
        }
        else {
            p.length(); // violation 'Reference to instance variable 'p' needs "this.".'
        }
        if (flag && !(o instanceof String p)) {
            o = "";
        }
        else {
            p.length(); // violation 'Reference to instance variable 'p' needs "this.".'
        }
    }

    public int switchWhenFieldAndParens(Object o) {
        return switch (o) {
            case String q when p.length() > 0 -> 0;
            // violation above 'Reference to instance variable 'p' needs "this.".'
            case Box(Object q) when identity(p) && (q instanceof String p) -> p.length();
            // violation above 'Reference to instance variable 'p' needs "this.".'
            case Box(Object q) when (q instanceof String p) -> p.length();
            default -> p.length(); // violation 'Reference to instance variable 'p' needs "this.".'
        };
    }

    public void ternaryAndIfConditions(Object o) {
        for (String s : java.util.List.of("a")) {
            p.length(); // violation 'Reference to instance variable 'p' needs "this.".'
        }
        final int a = !(o instanceof String p) ? p.length() : 0;
        // violation above 'Reference to instance variable 'p' needs "this.".'
        final int b = (identity(p) || !(o instanceof String p)) ? 1 : 0;
        // violation above 'Reference to instance variable 'p' needs "this.".'
        if (identity(p) || !(o instanceof String p)) {
            // violation above 'Reference to instance variable 'p' needs "this.".'
            o = a + b;
        }
    }

    public void elseTerminatesOutOfScope(Object o) {
        if (!(o instanceof String p)) {
            identity("x");
        }
        else {
            return;
        }
        p.length(); // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void elseTerminatesInScope(Object o) {
        if (o instanceof String p) {
            identity("x");
        }
        else {
            return;
        }
        p.length();
    }

    public void loopsAndNestedBreak(Object o, boolean flag) {
        while (!(o instanceof String p)) {
            if (flag) {
                break;
            }
            o = "";
        }
        p = "out"; // violation 'Reference to instance variable 'p' needs "this.".'
        outer: while (!(o instanceof String p)) {
            for (int i = 0; i < 1; i++) {
                if (i == 0) {
                    break;
                }
            }
            new Runnable() {
                public void run() {
                    outer: while (true) {
                        break outer;
                    }
                }
            }.run();
            o = "";
        }
        p.length();
    }

    private boolean identity(String x) {
        return x != null;
    }

    record Box(Object val) { }
}
