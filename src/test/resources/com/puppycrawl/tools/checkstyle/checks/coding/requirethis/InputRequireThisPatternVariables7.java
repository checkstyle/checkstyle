/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisPatternVariables7 {

    String p, s, n;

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
