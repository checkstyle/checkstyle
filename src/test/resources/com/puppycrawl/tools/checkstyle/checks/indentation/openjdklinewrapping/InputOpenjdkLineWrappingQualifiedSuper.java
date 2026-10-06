/*
OpenjdkLineWrapping


*/

package com.puppycrawl.tools.checkstyle.checks.indentation.openjdklinewrapping;

class InputOpenjdkLineWrappingQualifiedSuper {
    class Inner {
        Inner(int... values) {
        }
    }

    InputOpenjdkLineWrappingQualifiedSuper self() {
        return this;
    }
}

class InputOpenjdkLineWrappingQualifiedSuperInner
        extends InputOpenjdkLineWrappingQualifiedSuper.Inner {

    InputOpenjdkLineWrappingQualifiedSuperInner(InputOpenjdkLineWrappingQualifiedSuper outer) {
        outer
                .super();
    }

    InputOpenjdkLineWrappingQualifiedSuperInner(
            InputOpenjdkLineWrappingQualifiedSuper outer, int first) {
        outer
            .super(first); // violation 'incorrect indentation level 12'
    }

    InputOpenjdkLineWrappingQualifiedSuperInner(
            InputOpenjdkLineWrappingQualifiedSuper outer, long first) {
        outer.self()
             .self()
             .super(1,
                     2);
    }

    InputOpenjdkLineWrappingQualifiedSuperInner(
            InputOpenjdkLineWrappingQualifiedSuper outer, char first) {
        outer.self()
            .super(1); // violation 'incorrect indentation level 12'
    }
}
