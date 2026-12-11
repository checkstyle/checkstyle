/*
UnnecessaryNullCheckWithInstanceOf

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessarynullcheckwithinstanceof;

public class InputUnnecessaryNullCheckWithInstanceOfThisField {
    private Object str;
    private Object otherField;
    private InputUnnecessaryNullCheckWithInstanceOfThisField nested;
    private Object value;

    public void testThisField(Object str, Object obj,
                              InputUnnecessaryNullCheckWithInstanceOfThisField other) {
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
        // violation below 'Unnecessary nullity check'
        if (obj != null && (obj) instanceof String) {
            System.out.println("parenthesized ident");
        }
        // violation below 'Unnecessary nullity check'
        if (this.str != null && (this.str) instanceof String) {
            System.out.println("parenthesized this.field");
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
        if (this.str != null && this.otherField instanceof String) {
            System.out.println("same receiver, different field");
        }
        if (InputUnnecessaryNullCheckWithInstanceOfThisField.this.str != null
                && InputUnnecessaryNullCheckWithInstanceOfThisField.this.str instanceof String) {
            System.out.println("qualified this");
        }
    }
}
