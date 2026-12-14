/*
EqualsAvoidNull
ignoreEqualsIgnoreCase = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.equalsavoidnull;

public class InputEqualsAvoidNullUnknownType {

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
