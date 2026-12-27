/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables3 {

    String p, s, n;

    public void switchRules(Object o) {
        switch (o) {
            case String p -> p = "local";
            case Integer n -> n = 41;
            default -> p = "field";
            // violation above 'Reference to instance variable 'p' needs "this.".'
        }
        p = "after"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void switchCaseGroups(Object o) {
        switch (o) {
            case String p:
                p = "local";
                break;
            case Integer n:
                n = 41;
                break;
            default:
                p = "field";
                // violation above 'Reference to instance variable 'p' needs "this.".'
        }
        p = "after"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void switchRuleNoLeak(Object o) {
        switch (o) {
            case String p -> p = "local";
            case Integer n -> {
                p = "field";
                // violation above 'Reference to instance variable 'p' needs "this.".'
                n = 41;
            }
            default -> p = "field";
            // violation above 'Reference to instance variable 'p' needs "this.".'
        }
    }

    public void switchCaseGroupNoLeak(Object o) {
        switch (o) {
            case String p:
                p = "local";
                break;
            case Integer n:
                p = "field";
                // violation above 'Reference to instance variable 'p' needs "this.".'
                n = 41;
                break;
            default:
                p = "field";
                // violation above 'Reference to instance variable 'p' needs "this.".'
        }
        p = "after"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void guardedRule(Object o) {
        switch (o) {
            case String p when p.length() > 0 -> this.s = p;
            default -> p = "field";
            // violation above 'Reference to instance variable 'p' needs "this.".'
        }
        p = "after"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

    public void guardedGroup(Object o) {
        switch (o) {
            case String p when p.length() > 0:
                this.s = p;
                break;
            default:
                p = "field";
                // violation above 'Reference to instance variable 'p' needs "this.".'
        }
        p = "after"; // violation 'Reference to instance variable 'p' needs "this.".'
    }

}
