/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables5 {

    String p, s;

    public void fieldBeforePattern(Object o, boolean flag) {
        // violation below 'Reference to instance variable 'p' needs'
        if (p.isEmpty() && o instanceof String p) {
        }
        // violation below 'Reference to instance variable 'p' needs'
        if (p.isEmpty() || o instanceof String p) {
        }
        // violation below 'Reference to instance variable 'p' needs'
        if (!(p.isEmpty() && o instanceof String p)) {
        }
        // violation below 'Reference to instance variable 'p' needs'
        if (!(p != null && o instanceof String p)) {
            return;
        }
    }

    public void parenthesizedPatterns(Object o, boolean flag) {
        if (flag && (o instanceof String p)) {
            p = "local";
        }
        if (flag && ((o instanceof String p))) {
            p = "local";
        }
        if (flag || (o instanceof String p)) {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
        if (!(o instanceof String p) && flag) {
            flag = true;
        }
        else {
            p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
    }

    public void guardFieldReference(Object o) {
        switch (o) {
            // violation below 'Reference to instance variable 'p' needs'
            case String s when p != null -> this.s = s;
            default -> { }
        }
    }

    public void guardOrPattern(Object o, boolean flag) {
        switch (o) {
            // violation below 'Reference to instance variable 'p' needs'
            case String s when flag || o instanceof String p -> p = "field";
            default -> { }
        }
    }

    public void guardAndPattern(Object o, boolean flag) {
        switch (o) {
            case String s when flag && o instanceof String p -> p = "local";
            default -> { }
        }
    }

    public void guardNegatedPattern(Object o) {
        switch (o) {
            // violation below 'Reference to instance variable 'p' needs'
            case Object v when !(o instanceof String p) -> p = "field";
            default -> { }
        }
    }

    public void guardParenthesizedAnd(Object o, boolean flag) {
        switch (o) {
            case Object v when flag && (o instanceof String p) -> p = "local";
            default -> { }
        }
    }

    public void defaultOnlySwitch(Object o) {
        switch (o) {
            default -> p = "field"; // violation 'Reference to instance variable 'p' needs'
        }
    }

    public void caseBodyNestedPattern(Object o) {
        switch (o) {
            case Integer i:
                if (o instanceof String p) {
                    p = "local";
                }
                p = "field"; // violation 'Reference to instance variable 'p' needs'
                break;
            default:
                break;
        }
    }

}
