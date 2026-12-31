/*
HideUtilityClassConstructor
ignoreAnnotatedBy = (default)

*/

package com.puppycrawl.tools.checkstyle.checks.design.hideutilityclassconstructor;

public sealed class InputHideUtilityClassConstructorSealed // violation 'Utility classes should not have a public or default constructor.'
        permits InputHideUtilityClassConstructorSealed.Circle {
    static int count;

    static InputHideUtilityClassConstructorSealed of() {
        return new Circle();
    }

    public static final class Circle extends InputHideUtilityClassConstructorSealed {
    }
}

sealed class InputHideUtilityClassConstructorSealedWithProtectedCtor permits Sub {
    protected InputHideUtilityClassConstructorSealedWithProtectedCtor() {
    }

    public static void foo() {
    }
}

final class Sub extends InputHideUtilityClassConstructorSealedWithProtectedCtor {
}

sealed class InputHideUtilityClassConstructorSealedPublicCtor // violation 'Utility classes should not have a public or default constructor.'
        permits Sub2 {
    public InputHideUtilityClassConstructorSealedPublicCtor() {
    }

    public static void bar() {
    }
}

final class Sub2 extends InputHideUtilityClassConstructorSealedPublicCtor {
}
