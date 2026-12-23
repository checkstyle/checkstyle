/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables8 {

    String p, s, n;

    public void unlabeledBreakIf(Object o) {
        while (o != null) {
            if (!(o instanceof String p)) {
                break;
            }
            p = "local";
            o = null;
        }
    }

    public void breakInSwitchDoesNotExitLoop(Object o) {
        while (!(o instanceof String p)) {
            switch (o.hashCode()) {
                case 0:
                    break;
                default:
                    o = "x";
            }
        }
        p = "local";
    }

    public void labeledBreakLoop(Object o) {
        outer: while (!(o instanceof String p)) {
            break outer;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void labeledBreakAroundLoop(Object o) {
        outer: {
            while (!(o instanceof String p)) {
                break outer;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void infiniteForAfterIf(Object o) {
        if (!(o instanceof String p)) {
            for (;;) {
            }
        }
        p = "local";
    }

    public void infiniteWhileParensAfterIf(Object o) {
        if (!(o instanceof String p)) {
            while ((true)) {
            }
        }
        p = "local";
    }

    public void finiteWhileAfterIf(Object o) {
        if (!(o instanceof String p)) {
            while (o != null) {
                o = null;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void infiniteDoAfterIf(Object o) {
        if (!(o instanceof String p)) {
            do {
            }
            while (true);
        }
        p = "local";
    }

    public void infiniteDoBreakAfterIf(Object o) {
        if (!(o instanceof String p)) {
            do {
                break;
            }
            while (true);
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void infiniteWhileContinueAfterIf(Object o) {
        if (!(o instanceof String p)) {
            while (true) {
                continue;
            }
        }
        p = "local";
    }

    public void throwGuard(Object o) {
        if (!(o instanceof String p)) {
            throw new IllegalArgumentException();
        }
        p = "local";
    }

}
