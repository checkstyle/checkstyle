/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables2 {

    String p, s, n;

    public void ternary(Object o) {
        String first = o instanceof String p ? p : this.p;
        String second = !(o instanceof String p) ? this.p : p;
        String third = o instanceof String p ? this.p : p;
        // violation above 'Reference to instance variable 'p' needs'
        String fourth = !(o instanceof String p) ? p : this.p;
        // violation above 'Reference to instance variable 'p' needs'
        String condition = o instanceof String p || p.length() > 0 ? this.p : this.p;
        // violation above 'Reference to instance variable 'p' needs'
    }

    public void parenthesized(Object o) {
        if ((o instanceof String p)) {
            p = "local";
        }
        String value = (o instanceof String p) ? (p) : this.p;
    }

    public void loops(Object o) {
        while (o instanceof String p) {
            p = "local";
            o = null;
        }
        for (; o instanceof String p; p = "local") {
            p = "local";
        }
    }

    public void loopScope(Object o) {
        while (!(o instanceof String p)) {
            o = null;
        }
        p = "local";
        do {
            o = null;
        }
        while (!(o instanceof String p));
        p = "local";
        for (; !(o instanceof String p); ) {
            o = null;
        }
        p = "local";
    }

    public void loopScopeBreak(Object o) {
        while (!(o instanceof String p)) {
            break;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        do {
            break;
        }
        while (!(o instanceof String p));
        p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        for (; !(o instanceof String p); ) {
            break;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    private record Box(String p) { }

    public void recordPattern(Object o) {
        if (o instanceof Box(String p)) {
            p = "local";
        }
    }

    public void parenthesizedOperands(Object o) {
        if ((o instanceof String p) && (p.length() > 0)) {
            p = "local";
        }
    }

    public void noGuard(Object o) {
        if (o instanceof String p) {
            p = "local";
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void otherPatternName(Object o) {
        if (o instanceof String other) {
            p = "field"; // violation 'Reference to instance variable 'p' needs "this.".'
        }
    }

    public Object anonymousClassField(Object o) {
        if (o instanceof String p) {
            return new Object() {
                String p = "anonymous";

                int length() {
                    return p.length(); // violation 'Reference to instance variable 'p' needs'
                }
            };
        }
        return null;
    }

    public Object anonymousClassCapturesPattern(Object o) {
        if (o instanceof String p) {
            return new Object() {
                int length() {
                    return p.length();
                }
            };
        }
        return null;
    }

}
