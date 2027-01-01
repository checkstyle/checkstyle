/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables4 {

    String p, s, n;

    public void localClassField(Object o) {
        if (o instanceof String p) {
            class Local {
                String p = "local";

                int length() {
                    return p.length(); // violation 'Reference to instance variable 'p' needs'
                }
            }
            this.s = new Local().toString();
        }
    }

    public void localClassCapture(Object o) {
        if (o instanceof String p) {
            class Local {
                int length() {
                    return p.length();
                }
            }
            this.s = new Local().toString();
        }
    }

    public void labeledLoopScope(Object o) {
        label: while (!(o instanceof String p)) {
            o = null;
        }
        p = "local";
    }

    public void nestedLabeledLoopScope(Object o) {
        outer: inner: while (!(o instanceof String p)) {
            o = null;
        }
        p = "local";
    }

    public void nestedLabeledGuard(Object o) {
        outer: inner: if (!(o instanceof String p)) {
            return;
        }
        p = "local";
    }

    public void labeledBlockScope(Object o) {
        label: {
            if (!(o instanceof String p)) {
                return;
            }
            p = "local";
        }
    }

    public void labeledBlockAfter(Object o) {
        outer: inner: {
            if (!(o instanceof String p)) {
                return;
            }
            p = "local";
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void nestedLabeledBreakOuter(Object o) {
        outer: inner: if (!(o instanceof String p)) {
            break outer;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void nestedLabeledBreakInner(Object o) {
        outer: inner: if (!(o instanceof String p)) {
            break inner;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void innerLabelNotExiting(Object o) {
        if (!(o instanceof String p)) {
            inner: {
                break inner;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void labeledBlockBreakScope(Object o) {
        outer: inner: {
            if (!(o instanceof String p)) {
                break outer;
            }
            p = "local";
        }
    }

}
