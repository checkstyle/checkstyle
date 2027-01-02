/*
OverloadMethodsDeclarationOrder
modifierGroups = static
orderByIncreasingParameterCount = true

*/

package com.puppycrawl.tools.checkstyle.checks.coding.overloadmethodsdeclarationorder;

public class InputOverloadMethodsDeclarationOrderModifierGroupsParameterCount {

    public static void of(int a, int b) {
    }

    public static void of(int a, int b, int c) {
    }

    void other() {
    }

    public void of(int a) {
    }

    public void of(int a, int b, long c, long d) {
    }

    static class DisorderInOneGroup {

        static void foo(int a, int b, int c) {
        }

        // violation below 'Overloaded methods should be ordered by increasing parameter count.'
        static void foo(int a, int b) {
        }

        void bar() {
        }

        public void foo(int a) {
        }

        public void foo(int a, long b) {
        }

        // violation below 'Overloaded methods should be ordered by increasing parameter count.'
        public void foo(String a) {
        }

        // violation 2 lines below 'All overloaded methods should be placed next to each other.'
        // violation below 'Overloaded methods should be ordered by increasing parameter count.'
        static void foo(int a, int b, int c, int d) {
        }

    }

}
