/*
EqualsAvoidNull
ignoreEqualsIgnoreCase = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.equalsavoidnull;

public interface InputEqualsAvoidNullInterface {
    String S = "x";
    Object OBJ = new Object();

    default boolean methodEquals() {
        return this.S.equals("x"); // violation 'left .* of .* equals'
    }

    default boolean methodEqualsIgnoreCase() {
        return this.S.equalsIgnoreCase("x"); // violation 'left .* of .* equalsIgnoreCase'
    }

    default boolean methodUnqualified() {
        return S.equals("x"); // violation 'left .* of .* equals'
    }

    default boolean methodObject() {
        return this.OBJ.equals("x");
    }

    default boolean methodQualified() {
        return InputEqualsAvoidNullInterface.S.equals("x"); // violation 'left .* of .* equals'
    }

    static boolean methodStaticQualified() {
        return InputEqualsAvoidNullInterface.S.equals("x"); // violation 'left .* of .* equals'
    }

    default boolean methodForwardRef() {
        return LATER.equals("x"); // violation 'left .* of .* equals'
    }

    default boolean methodForwardRefThis() {
        return this.LATER.equals("x"); // violation 'left .* of .* equals'
    }

    String LATER = "y";
}
