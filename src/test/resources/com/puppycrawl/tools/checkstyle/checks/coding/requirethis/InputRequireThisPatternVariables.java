/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables {

    String p, s, n;

    public void issueExample(Object o) {
        this.p = null;
        this.s = null;
        this.n = null;
        if (!(o instanceof String p && p.equals("sd")) || !p.equals("wq")) {
            p = "a"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
        else if (!(o instanceof Integer s && o instanceof String n)) {
            p = "b";
            s = "b"; // violation 'Reference to instance variable 's' needs "this.".'
            n = "b"; // violation 'Reference to instance variable 'n' needs "this.".'
        }
        else {
            p = "c";
            s = 41;
            n = "c";
        }
        System.out.println(this.p + ":" + this.s + ":" + this.n);
    }

    public void simpleIf(Object o) {
        if (o instanceof String p) {
            p = "local";
        }
        if (!(o instanceof String p)) {
            p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
        else {
            p = "local";
        }
    }

    public void andOr(Object o) {
        if (o instanceof String p && p.length() > 0) {
            p = "local";
        }
        if (o instanceof String p
                || p.length() > 0) { // violation 'Reference to instance variable 'p' needs'
            p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
        if (!(o instanceof String p && p.length() > 0) || !(p.length() == 0)) {
            p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
        else {
            p = "local";
        }
        if (!(o instanceof String p) || p.length() > 0) {
            p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
    }

    public void guard(Object o) {
        if (!(o instanceof String p)) {
            return;
        }
        p = "local";
    }

    public void guardReversed(Object o) {
        if (o instanceof String p) {
            return;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void elseGuardMatched(Object o) {
        if (o instanceof String p) {
            p = "local";
        }
        else {
            return;
        }
        p = "local";
    }

    public void elseGuardNotMatched(Object o) {
        if (!(o instanceof String p)) {
            p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
        else {
            return;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void guardWithInterveningStatement(Object o) {
        if (!(o instanceof String p)) {
            return;
        }
        int x = 1;
        p = "local";
    }

    public void labeledGuard(Object o) {
        label: if (!(o instanceof String p)) {
            return;
        }
        p = "local";
    }

    public void labeledIfBreak(Object o) {
        label: if (!(o instanceof Integer p)) {
            break label;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void elseBreak(Object o) {
        outer: {
            if (!(o instanceof String p)) {
                break outer;
            }
            else {
                break outer;
            }
            p = "local";
        }
    }

    public void innerBlockBreak(Object o) {
        label: {
            if (!(o instanceof String p)) {
                inner: {
                    break inner;
                }
                break label;
            }
            p = "local";
        }
    }

    public void innerBlockBreakNotExiting(Object o) {
        label: {
            if (!(o instanceof String p)) {
                inner: {
                    break inner;
                }
            }
            p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
    }

    public void infiniteLoop(Object o) {
        if (!(o instanceof String p)) {
            while (true) {
                if (o == null) {
                    break;
                }
            }
            return;
        }
        p = "local";
    }

    public void infiniteLoopWithReturn(Object o) {
        if (!(o instanceof String p)) {
            while (true) {
                if (o == null) {
                    return;
                }
            }
        }
        p = "local";
    }

}
