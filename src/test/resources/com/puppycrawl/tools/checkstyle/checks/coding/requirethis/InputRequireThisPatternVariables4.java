/*
RequireThis
checkFields = (default)true
checkMethods = false
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables4 {

    String p;

    public void parenthesizedOperands(Object o) {
        if ((o instanceof String p) && (p.length() > 0)) {
            p.length();
        }
        if (!(o instanceof String p) || (p.length() > 0)) {
            p = "out"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
        if ((o instanceof String p) || (p.length() > 0)) {
            // violation above 'Reference to instance variable 'p' needs "this.".'
            p = "out"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
        if (identity(p) && (o instanceof String p)) {
            // violation above 'Reference to instance variable 'p' needs "this.".'
            p.length();
        }
    }

    public int switchWhenGuardRule(Object o) {
        return switch (o) {
            case String p when p.length() > 0 -> p.length();
            case Box(Object q) when q instanceof String p -> p.length();
            case Box(Object q) when !(q instanceof String p) -> p.length();
            // violation above 'Reference to instance variable 'p' needs "this.".'
            default -> 0;
        };
    }

    public int switchWhenGuardGroup(Object o) {
        switch (o) {
            case String p when p.length() > 0:
                return p.length();
            default:
                return 0;
        }
    }

    public void forLoopWithoutBreak(Object o) {
        for (; !(o instanceof String p); ) {
            o = "";
        }
        p.length();
    }

    public void forLoopWithBreak(Object o, boolean flag) {
        for (; !(o instanceof String p); ) {
            if (flag) break;
            o = "";
        }
        p = "out"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void doWhileWithoutBreak(Object o) {
        do { o = ""; } while (!(o instanceof String p));
        p.length();
    }

    public void doWhileWithBreak(Object o, boolean flag) {
        do {
            if (flag) break;
            o = "";
        } while (!(o instanceof String p));
        p = "out"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void labeledLoopInnerBreak(Object o) {
        outer: while (!(o instanceof String p)) {
            for (int i = 0; i < 1; i++) break;
            o = "";
        }
        p.length();
    }

    public void labeledLoopOuterBreak(Object o) {
        outer: while (!(o instanceof String p)) {
            for (int i = 0; i < 1; i++) break outer;
            o = "";
        }
        p = "out"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void unbracedAndComments(Object o) {
        if (o instanceof String p) /* then */ { p.length(); }
        else /* else */ { return; }
        p.length();
    }

    public void unbracedSingleStmt(Object o) {
        if (!(o instanceof String p)) return;
        p.length();
    }

    private boolean identity(String x) {
        return x != null;
    }

    record Box(Object val) { }
}
