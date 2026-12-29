/*
OverloadMethodsDeclarationOrder
modifierGroups = public, static
orderByIncreasingParameterCount = true

*/

package com.puppycrawl.tools.checkstyle.checks.coding.overloadmethodsdeclarationorder;

public class InputOverloadMethodsDeclarationOrderModifierGroupsOverlapParameterCount {

    public static void baz(int a, int b, int c) {
    }

    void other() {
    }

    // violation 2 lines below 'All overloaded methods should be placed next to each other.'
    // violation below 'Overloaded methods should be ordered by increasing parameter count.'
    public static void baz(int a) {
    }

    static class DisorderInOneGroup {

        public static void qux(int a, int b) {
        }

        // violation below 'Overloaded methods should be ordered by increasing parameter count.'
        public void qux(int a) {
        }

        // violation below 'All overloaded methods should be placed next to each other.'
        static void qux(int a, int b, int c) {
        }

    }

}
