/*
RedundantThis
checkMethods=(default)false
allowAdjacentToRequiredThis=(default)true

*/

package com.puppycrawl.tools.checkstyle.checks.coding.redundantthis;

import java.util.function.IntSupplier;

public class InputRedundantThisForwardReference {

    private int first = this.second + 1;

    private int second = 2;

    private int self = this.self + 1;

    private final int[] values = {this.size, this.size * 2};

    private final IntSupplier supplier = () -> this.size;

    private int size = 3;

    private int afterDeclaration = this.second;
    // violation above 'Redundant "this", field 'second' can be accessed directly.'

    private String copy;

    {
        System.out.println(this.later);
    }

    {
        this.later = "plain assignment";
        // violation above 'Redundant "this", field 'later' can be accessed directly.'
    }

    {
        this.counter += 1;
    }

    {
        this.counter++;
    }

    {
        copy = this.later;
    }

    {
        System.out.println(this.LATER_STATIC);
        // violation above 'Redundant "this", field 'LATER_STATIC' can be accessed directly.'
    }

    private final Object anonymous = new Object() {
        private int inner = this.innerLater;

        private int innerLater = 1;

        @Override
        public String toString() {
            return String.valueOf(this.inner);
            // violation above 'Redundant "this", field 'inner' can be accessed directly.'
        }
    };

    {
        class Local {
            private int local = this.localLater;

            private int localLater = 1;
        }
    }

    String readLater() {
        return this.later;
        // violation above 'Redundant "this", field 'later' can be accessed directly.'
    }

    private String later = "x";

    private int counter;

    private static final String LATER_STATIC = "s";

    static class Parent {
        int inherited = 1;
    }

    static class Child extends Parent {
        private int fromParent = this.inherited;
        // violation above 'Redundant "this", field 'inherited' can be accessed directly.'
    }

    private int multi = this.next, next = 3;
}
