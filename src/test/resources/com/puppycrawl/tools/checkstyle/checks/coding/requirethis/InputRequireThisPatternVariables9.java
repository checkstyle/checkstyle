/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables9 {

    String p, s, n;

    public int yieldGuard(Object o) {
        return switch (o) {
            default -> {
                if (!(o instanceof String p)) {
                    yield 1;
                }
                yield p.length();
            }
        };
    }

    public void defaultCondition(Object o) {
        if (o == null) {
            return;
        }
        p = "field"; // violation 'Reference to instance variable 'p' needs'
    }

    public void fieldInTernaryCondition(Object o) {
        String value = p.isEmpty() && o instanceof String p ? this.p : this.p;
        // violation above 'Reference to instance variable 'p' needs'
    }

    public void nestedParentheses(Object o) {
        if (((o instanceof String p)) && ((p.length() > 0))) {
            p = "local";
        }
    }

    public void compoundAnd(Object o) {
        if (o != null && o instanceof String p) {
            p = "local";
        }
        if (o != null && o instanceof String q) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
    }

    private record Point(String q) { }

    public void switchRecord(Object o) {
        switch (o) {
            case Point(String q) -> q = "local";
            default -> p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
    }

    public void switchGuardIntroduces(Object o) {
        switch (o) {
            case Object value when value instanceof String p -> p = "local";
            case Object value when o instanceof Integer n ->
                p = "field"; // violation 'Reference to instance variable 'p' needs'
            default -> p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
    }

}
