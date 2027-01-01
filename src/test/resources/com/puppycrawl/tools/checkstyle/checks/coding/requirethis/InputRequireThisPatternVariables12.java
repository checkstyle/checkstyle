/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables12 {

    String p, s;

    public void assertBeforeField(Object o) {
        assert !(o instanceof String p);
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void finiteWhileInGuard(Object o) {
        if (!(o instanceof String p)) {
            while (o != null) {
                o = null;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void guardFieldBeforePattern(Object o) {
        switch (o) {
            // violation below 'Reference to instance variable 'p' needs'
            case Object v when p != null && o instanceof String p -> this.s = p;
            default -> { }
        }
    }

    public void enhancedFor(String[] values) {
        for (String value : values) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void breakPastLoop(Object o) {
        outer: {
            while (!(o instanceof Integer p)) {
                if (o == null) {
                    break outer;
                }
                o = 0;
            }
            p = 1;
        }
    }

    public void conditionalBreakToIf(Object o) {
        label: if (!(o instanceof Integer p)) {
            if (o == null) {
                break label;
            }
            return;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void breakFromElse(Object o) {
        label: if (o instanceof Integer p) {
            p = 1;
        }
        else {
            break label;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void nestedLoopBreak(Object o) {
        while (!(o instanceof Integer p)) {
            for (;;) {
                break;
            }
            o = 0;
        }
        p = 1;
    }

    public void breakToLoopLabel(Object o) {
        outer: while (!(o instanceof Integer p)) {
            for (;;) {
                break outer;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void forTrueGuard(Object o) {
        if (!(o instanceof Integer p)) {
            for (; true; ) {
            }
        }
        p = 1;
    }

    public void enhancedForGuard(Object o, String[] values) {
        if (!(o instanceof Integer p)) {
            for (String value : values) {
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void continueGuard(Object[] values) {
        for (Object o : values) {
            if (!(o instanceof Integer p)) {
                continue;
            }
            p = 1;
        }
    }
}
