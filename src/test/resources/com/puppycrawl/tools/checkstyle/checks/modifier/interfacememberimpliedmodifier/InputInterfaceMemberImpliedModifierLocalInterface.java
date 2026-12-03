/*
InterfaceMemberImpliedModifier
violateImpliedPublicField = (default)true
violateImpliedStaticField = (default)true
violateImpliedFinalField = (default)true
violateImpliedPublicMethod = (default)true
violateImpliedAbstractMethod = (default)true
violateImpliedPublicNested = (default)true
violateImpliedStaticNested = (default)true


*/

package com.puppycrawl.tools.checkstyle.checks.modifier.interfacememberimpliedmodifier;

public class InputInterfaceMemberImpliedModifierLocalInterface {

    interface Member {
        int CONST = 1;
        // 3 violations above:
        //     'Implied modifier 'final' should be explicit.'
        //     'Implied modifier 'public' should be explicit.'
        //     'Implied modifier 'static' should be explicit.'

        public default void defaultMethod() {
            interface InDefaultMethod {
                void method();
                // 2 violations above:
                //     'Implied modifier 'abstract' should be explicit.'
                //     'Implied modifier 'public' should be explicit.'
            }
        }

        public static void staticMethod() {
            interface InStaticMethod {
                int CONST = 1;
                // 3 violations above:
                //     'Implied modifier 'final' should be explicit.'
                //     'Implied modifier 'public' should be explicit.'
                //     'Implied modifier 'static' should be explicit.'
            }
        }

        private void privateMethod() {
            interface InPrivateMethod {
                class NestedClass {}
                // 2 violations above:
                //     'Implied modifier 'public' should be explicit.'
                //     'Implied modifier 'static' should be explicit.'
            }
        }
    }

    void method() {
        interface Local {
            int CONST = 1;
            // 3 violations above:
            //     'Implied modifier 'final' should be explicit.'
            //     'Implied modifier 'public' should be explicit.'
            //     'Implied modifier 'static' should be explicit.'

            void abstractMethod();
            // 2 violations above:
            //     'Implied modifier 'abstract' should be explicit.'
            //     'Implied modifier 'public' should be explicit.'

            // violation below 'Implied modifier 'public' should be explicit.'
            default void defaultMethod() {
                class LocalClass {}
                LocalClass local = new LocalClass();
            }

            public static void staticMethod() {
                class LocalClass {}
                LocalClass local = new LocalClass();
            }

            private void privateMethod() {
                class LocalClass {}
                LocalClass local = new LocalClass();
            }

            class NestedClass {}
            // 2 violations above:
            //     'Implied modifier 'public' should be explicit.'
            //     'Implied modifier 'static' should be explicit.'

            interface NestedInterface {}
            // 2 violations above:
            //     'Implied modifier 'public' should be explicit.'
            //     'Implied modifier 'static' should be explicit.'

            enum NestedEnum { VALUE }
            // 2 violations above:
            //     'Implied modifier 'public' should be explicit.'
            //     'Implied modifier 'static' should be explicit.'
        }
    }

}
