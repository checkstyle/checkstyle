/*
FinalClass


*/

package com.puppycrawl.tools.checkstyle.checks.design.finalclass;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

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

    class OnMethodCall { // ok, extended by an anonymous class
        private OnMethodCall() {
        }
    }

    class OnParentheses { // ok, extended by an anonymous class
        private OnParentheses() {
        }
    }

    class OnNew { // ok, extended by an anonymous class
        private <T> OnNew() {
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

    @Target(ElementType.TYPE_USE)
    @interface TypeUse {
    }

    InputFinalClassAnonymousInnerClassWithOuterObject other;

    InputFinalClassAnonymousInnerClassWithOuterObject self() {
        return this;
    }

    Object onThis = this.new OnThis() { };

    Object onQualifiedThis =
        InputFinalClassAnonymousInnerClassWithOuterObject.this.new OnQualifiedThis() { };

    Object onField = other.new OnField() { };

    Object onMethodCall = self().new OnMethodCall() { };

    Object onParentheses = (other == null ? this : other).new OnParentheses() { };

    Object onNew = new @TypeUse InputFinalClassAnonymousInnerClassWithOuterObject()
        .new <String> @TypeUse OnNew() { };

    Object sameName = new InputFinalClassAnonymousInnerClassWithOuterObject()
        .new OnNew().new SameName() { };

}
