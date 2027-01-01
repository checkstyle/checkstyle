/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables6 {

    String p, s, n;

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
            if (o instanceof String p) {
                this.s = p;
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

    public void labeledBlockCompletesNormally(Object o) {
        if (!(o instanceof Integer p)) {
            label: {
                o = 0;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void nestedLoopBreaks(Object o) {
        outer: while (!(o instanceof Integer p)) {
            while (o != null) {
                break;
            }
            do {
                break;
            }
            while (true);
            o = 0;
        }
        p = 1;
    }

}
