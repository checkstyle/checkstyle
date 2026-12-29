/*
SuperClone

*/

package com.puppycrawl.tools.checkstyle.checks.coding.superclone;

public class InputSuperCloneMutants {

    class Parent {
        protected Object clone(int depth) {
            return null;
        }
    }

    class OtherSuperMethod {
        @Override
        protected Object clone() { // violation 'Method 'clone' should call 'super.clone'.'
            super.hashCode();
            return null;
        }
    }

    class SameNameWithArguments extends Parent {
        @Override
        protected Object clone() { // violation 'Method 'clone' should call 'super.clone'.'
            return super.clone(1);
        }
    }

    class QualifiedSuper { // violation 2 lines below 'Method 'clone' should call 'super.clone'.'
        @Override
        protected Object clone() throws CloneNotSupportedException {
            return InputSuperCloneMutants.super.clone();
        }
    }
}
