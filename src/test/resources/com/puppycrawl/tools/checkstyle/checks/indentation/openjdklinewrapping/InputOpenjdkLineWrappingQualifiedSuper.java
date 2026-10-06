/*
OpenjdkLineWrapping


*/

package com.puppycrawl.tools.checkstyle.checks.indentation.openjdklinewrapping;

class InputOpenjdkLineWrappingQualifiedSuper {
    class Inner {
        Inner(int... values) {
        }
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
        outer.super(1,
                2);
    }
}
