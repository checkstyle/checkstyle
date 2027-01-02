/*
EqualsAvoidNull
ignoreEqualsIgnoreCase = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.equalsavoidnull;

public class InputEqualsAvoidNullNestedInterface {
    static Object outerObjInnerStr = new Object();
    static String outerStrInnerObj = "x";

    interface Nested {
        String S = "x";
        String outerObjInnerStr = "x";
        Object outerStrInnerObj = new Object();

        default boolean methodEquals() {
            return this.S.equals("x"); // violation 'left .* of .* equals'
        }

        default boolean methodEqualsIgnoreCase() {
            return this.S.equalsIgnoreCase("x"); // violation 'left .* of .* equalsIgnoreCase'
        }

        default boolean methodInnerStringWins() {
            return this.outerObjInnerStr.equals("x"); // violation 'left .* of .* equals'
        }

        default boolean methodInnerObjectWins() {
            return this.outerStrInnerObj.equals("x");
        }

        default boolean methodQualified() {
            return Nested.S.equals("x"); // violation 'left .* of .* equals'
        }

        default boolean methodQualifiedInnerString() {
            return Nested.outerObjInnerStr.equals("x"); // violation 'left .* of .* equals'
        }

        default boolean methodQualifiedInnerObject() {
            return Nested.outerStrInnerObj.equals("x");
        }

        default boolean methodQualifiedOuter() {
            return InputEqualsAvoidNullNestedInterface.outerStrInnerObj
                    .equals("x"); // violation 'left .* of .* equals'
        }
    }

    void methodAnonymousClass() {
        new Object() {
            Object outerStrInnerObj = new Object();

            void method() {
                this.outerStrInnerObj.equals("x");
            }
        };
    }

    enum NestedEnum {
        CONST {
            Object s = new Object();
            String t = "b";

            void method() {
                this.s.equals("a");
                this.t.equals("b"); // violation 'left .* of .* equals'
            }
        },
        A {
            boolean m() {
                return this.s.equals("a"); // violation 'left .* of .* equals'
            }

            boolean n() {
                return s.equals("a"); // violation 'left .* of .* equals'
            }
        };

        String s = "y";
    }

    @interface NestedAnno {
        String S = "x";
        boolean B = NestedAnno.S.equals("x"); // violation 'left .* of .* equals'
    }
}
