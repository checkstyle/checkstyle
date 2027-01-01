/*
FinalClass


*/

package com.puppycrawl.tools.checkstyle.checks.design.finalclass;

public class InputFinalClassAnonymousInnerClassWithOuterObject {

    class OnThis { // ok, extended by an anonymous class
        private OnThis() {
        }
    }

    class OnQualifiedThis { // ok, extended by an anonymous class
        private OnQualifiedThis() {
        }
    }

    class OnField { // ok, extended by an anonymous class
        private OnField() {
        }
    }

    class OnFieldOfNew { // ok, extended by an anonymous class
        private OnFieldOfNew() {
        }
    }

    class OnMethodCall { // ok, extended by an anonymous class
        private OnMethodCall() {
        }
    }

    class OnParentheses { // ok, extended by an anonymous class
        private OnParentheses() {
        }
    }

    class OnNew { // ok, extended by an anonymous class
        private OnNew() {
        }

        class OnNewOfField { // ok, extended by an anonymous class
            private OnNewOfField() {
            }
        }

        class SameName { // ok, extended by an anonymous class
            private SameName() {
            }
        }
    }

    // violation below 'Class SameName should be declared as final'
    class SameName {
        private SameName() {
        }
    }

    InputFinalClassAnonymousInnerClassWithOuterObject other;

    InputFinalClassAnonymousInnerClassWithOuterObject self() {
        return this;
    }

    Object onThis = this.new OnThis() { };

    Object onQualifiedThis =
        InputFinalClassAnonymousInnerClassWithOuterObject.this.new OnQualifiedThis() { };

    Object onField = other.new OnField() { };

    Object onFieldOfNew =
        new InputFinalClassAnonymousInnerClassWithOuterObject().other.new OnFieldOfNew() { };

    Object onMethodCall = self().new OnMethodCall() { };

    Object onParentheses = (other == null ? this : other).new OnParentheses() { };

    Object onNew = new InputFinalClassAnonymousInnerClassWithOuterObject().new OnNew() { };

    Object onNewOfField = other.new OnNew().new OnNewOfField() { };

    Object sameName = new InputFinalClassAnonymousInnerClassWithOuterObject()
        .new OnNew().new SameName() { };

}
