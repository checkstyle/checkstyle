/*
FinalClass


*/

package com.puppycrawl.tools.checkstyle.checks.design.finalclass;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

public class InputFinalClassAnonymousInnerClassInExpression {

    static class InTernary { // ok, extended by an anonymous class
        private InTernary() {
        }
    }

    static class InCast { // ok, extended by an anonymous class
        private InCast() {
        }
    }

    static class InParentheses { // ok, extended by an anonymous class
        private InParentheses() {
        }
    }

    static class InConcatenation { // ok, extended by an anonymous class
        private InConcatenation() {
        }
    }

    static class InComparison { // ok, extended by an anonymous class
        private InComparison() {
        }
    }

    static class InMethodCall { // ok, extended by an anonymous class
        private InMethodCall() {
        }

        int size() {
            return 0;
        }
    }

    static class Annotated { // ok, extended by an anonymous class
        private Annotated() {
        }
    }

    static class WithTypeArguments { // ok, extended by an anonymous class
        private <T> WithTypeArguments() {
        }
    }

    @Target(ElementType.TYPE_USE)
    @interface TypeUse {
    }

    class Outer {
        class InQualifiedMethodCall { // ok, extended by an anonymous class
            private InQualifiedMethodCall() {
            }

            int size() {
                return 0;
            }
        }
    }

    boolean flag;

    Object ternary = flag ? null : new InTernary() { };

    Object cast = (Object) new InCast() { };

    Object parentheses = (new InParentheses() { });

    String concatenation = "" + new InConcatenation() { };

    boolean comparison = new Object() == new InComparison() { };

    int methodCall = new InMethodCall() { }.size();

    int qualifiedMethodCall = new Outer().new InQualifiedMethodCall() { }.size();

    Object annotated = new @TypeUse Annotated() { };

    Object withTypeArguments = new <String> @TypeUse WithTypeArguments() { };

    // violation below 'Class NotExtended should be declared as final'
    static class NotExtended {
        private NotExtended() {
        }
    }

    Object notExtended = flag ? null : new NotExtended();

}
