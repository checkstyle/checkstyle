/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables10 {

    String p, s;

    public void forLoops(Object o) {
        for (;;) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
            break;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
        for (; !(o instanceof String p); ) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
            break;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
        // violation below 'Reference to instance variable 's' needs'
        for (; !(o instanceof String s); s = "field") {
            o = null;
        }
        // violation below 'Reference to instance variable 'p' needs'
        for (; p != null && o instanceof String q; ) {
            break;
        }
        for (; o != null; ) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
            break;
        }
    }

    public void finiteForGuard(Object o) {
        if (!(o instanceof String p)) {
            for (; o != null; ) {
                o = null;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void infiniteForWithBreak(Object o) {
        if (!(o instanceof String p)) {
            for (;;) {
                int x = 0;
                break;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void infiniteForGuard(Object o) {
        if (!(o instanceof String p)) {
            for (;;) {
            }
        }
        p = "local";
    }

    public void whileInnerLabelBreak(Object o) {
        while (!(o instanceof String p)) {
            inner: {
                break inner;
            }
            o = null;
        }
        p = "local";
    }

    public void finiteWhileAfterGuard(Object o) {
        while (o != null) {
            o = null;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void doWhileAfterGuard(Object o) {
        do {
            o = null;
        }
        while ((o != null));
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void doBodyNotConditionScope(Object o) {
        do {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
        while (!(o instanceof String p));
        p = "local";
    }

    public void nestedLabeledOuterBreak(Object o) {
        outer: {
            if (!(o instanceof String p)) {
                inner: {
                    break outer;
                }
            }
            p = "local";
        }
    }

}
