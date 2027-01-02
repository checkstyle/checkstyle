/*
EqualsAvoidNull
ignoreEqualsIgnoreCase = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.equalsavoidnull;

public class InputEqualsAvoidNullUnknownType {

    private static String label;

    private String name;

    private InputEqualsAvoidNullUnknownType other;

    InputEqualsAvoidNullUnknownType getOther() {
        return other;
    }

    String getName() {
        return name;
    }

    void stringField() {
        name.equals("text"); // violation 'left.*of.*equals'
        this.name.equalsIgnoreCase("TEXT"); // violation 'left.*of.*equalsIgnoreCase'
    }

    void localVariable() {
        String text = getName();
        text.equals("text"); // violation 'left.*of.*equals'
        text.equalsIgnoreCase("TEXT"); // violation 'left.*of.*equalsIgnoreCase'
    }

    void fieldThroughClassName() {
        InputEqualsAvoidNullUnknownType.label.equals("text"); // violation 'left.*of.*equals'
    }

    void methodCallResult() {
        getName().equals("text");
        getName().equalsIgnoreCase("TEXT");
        other.getOther().getName().equals("text");
    }

    void fieldOfAnotherObject() {
        other.name.equals("text");
        other.name.equalsIgnoreCase("TEXT");
    }
}
