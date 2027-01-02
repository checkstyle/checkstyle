/*
SuperClone

*/

package com.puppycrawl.tools.checkstyle.checks.coding.superclone;

public class InputSuperCloneInnerStatic {

    static class Parent {
        int clone;
        int finalize;
    }

    static class Child extends Parent {
        int f1() {
            return super.clone;
        }
        int f2() {
            return super.finalize;
        }
    }
}
