/*
UnnecessaryNullCheckWithInstanceOf

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessarynullcheckwithinstanceof;

public class InputUnnecessaryNullCheckWithInstanceOfThisField {
    private Object str;
    private InputUnnecessaryNullCheckWithInstanceOfThisField nested;
    private Object value;

    public void testThisField(Object str, InputUnnecessaryNullCheckWithInstanceOfThisField other) {
        // violation below 'Unnecessary nullity check'
        if (this.str != null && this.str instanceof String) {
            System.out.println("ok");
        }
        // violation below 'Unnecessary nullity check'
        if (null != this.str && this.str instanceof String) {
            System.out.println("ok");
        }
        // violation below 'Unnecessary nullity check'
        if (this.str instanceof String && this.str != null) {
            System.out.println("ok");
        }
        // violation below 'Unnecessary nullity check'
        if (this.nested.value != null && this.nested.value instanceof String) {
            System.out.println("ok");
        }
        if (this.str != null && this.str.toString().isEmpty() && this.str instanceof String) {
            System.out.println("dereferenced before instanceof");
        }
        if (this.str != null && str instanceof String) {
            System.out.println("different variable shadowing field");
        }
        if (other.str != null && this.str instanceof String) {
            System.out.println("different receiver");
        }
    }
}
