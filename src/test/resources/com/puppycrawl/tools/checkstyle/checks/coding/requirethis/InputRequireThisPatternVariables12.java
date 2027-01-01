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

}
