/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables11 {

    String p, s;

    public void elseNotTerminated(Object o) {
        if (o instanceof String p) {
            p = "local";
        }
        else {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void labeledReturnGuard(Object o) {
        if (!(o instanceof String p)) {
            label: return;
        }
        p = "local";
    }

    public void finiteIfInGuard(Object o) {
        if (!(o instanceof String p)) {
            if (true) {
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void infiniteWhileWithBreakGuard(Object o) {
        if (!(o instanceof String p)) {
            while (true) {
                int x = 0;
                break;
            }
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void infiniteWhileGuard(Object o) {
        if (!(o instanceof String p)) {
            while (true) {
            }
        }
        p = "local";
    }

    public void infiniteDoParensGuard(Object o) {
        if (!(o instanceof String p)) {
            do {
            }
            while ((true));
        }
        p = "local";
    }

    public void ternaryPatternField(Object o) {
        // violation below 'Reference to instance variable 'p' needs'
        if ((o instanceof String p ? o : o) instanceof Object && p != null) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
    }

    public void fieldInSwitchGuardLabel(Object o) {
        switch (o) {
            // violation below 'Reference to instance variable 'p' needs'
            case String s when p != null -> this.s = s;
            default -> { }
        }
    }

    public void nestedAndFieldBeforePattern(Object o, boolean flag) {
        // violation below 'Reference to instance variable 'p' needs'
        if ((p != null && o instanceof String p) && flag) {
        }
        // violation below 'Reference to instance variable 'p' needs'
        if (flag && (p != null && o instanceof String p)) {
        }
    }

    public void whileConditionField(Object o) {
        // violation below 'Reference to instance variable 'p' needs'
        while (p != null && o instanceof String p) {
            break;
        }
    }

    public void whileBodyNegated(Object o) {
        while (!(o instanceof String p)) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
            o = null;
        }
    }

    public void forHeaderField(Object o) {
        // violation below 'Reference to instance variable 'p' needs'
        for (; p != null && o instanceof String p; ) {
            break;
        }
    }

    public void forBodyAndIteratorPositive(Object o) {
        for (; o instanceof String p; p = "local") {
            p = "local";
        }
    }

}
