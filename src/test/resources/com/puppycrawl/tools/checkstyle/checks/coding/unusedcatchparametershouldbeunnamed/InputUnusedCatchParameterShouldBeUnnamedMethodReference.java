/*
UnusedCatchParameterShouldBeUnnamed

*/


package com.puppycrawl.tools.checkstyle.checks.coding.unusedcatchparametershouldbeunnamed;

import java.util.function.Supplier;

public class InputUnusedCatchParameterShouldBeUnnamedMethodReference {

    void e() {
    }

    static <T> void ex() {
    }

    void testMethodNameSameAsParameter() {
        try {
            int x = 1 / 0;
        } catch (Exception e) {  // violation 'Unused catch parameter 'e' should be unnamed.'
            Runnable runnable = this::e;
            runnable.run();
        }
    }

    void testGenericMethodNameSameAsParameter() {
        try {
            int x = 1 / 0;
        } catch (Exception ex) {  // violation 'Unused catch parameter 'ex' should be unnamed.'
            Runnable runnable =
                InputUnusedCatchParameterShouldBeUnnamedMethodReference::<String>ex;
            runnable.run();
        }
    }

    void testParameterAsMethodReferenceTarget() {
        try {
            int x = 1 / 0;
        } catch (Exception e) {
            Runnable runnable = e::printStackTrace;
            runnable.run();
        }
    }

    void testParameterInMethodReferenceQualifier() {
        try {
            int x = 1 / 0;
        } catch (Exception e) {
            Supplier<String> supplier = e.getMessage()::trim;
            supplier.get();
        }
    }

    void testConstructorReference() {
        try {
            int x = 1 / 0;
        } catch (Exception e) {  // violation 'Unused catch parameter 'e' should be unnamed.'
            Supplier<Object> supplier = Object::new;
            supplier.get();
        }
    }

    interface WithDefaultMethod {
        default void e() {
        }
    }

    static class Child extends InputUnusedCatchParameterShouldBeUnnamedMethodReference
            implements WithDefaultMethod {

        @Override
        public void e() {
        }

        void testSuperMethodReference() {
            try {
                int x = 1 / 0;
            } catch (Exception e) {  // violation 'Unused catch parameter 'e' should be unnamed.'
                Runnable runnable = super::e;
                runnable.run();
            }
        }

        void testInterfaceSuperMethodReference() {
            try {
                int x = 1 / 0;
            } catch (Exception e) {  // violation 'Unused catch parameter 'e' should be unnamed.'
                Runnable runnable = WithDefaultMethod.super::e;
                runnable.run();
            }
        }
    }
}
