/*
HiddenField
ignoreFormat = (default)null
ignoreConstructorParameter = (default)false
ignoreSetter = (default)false
setterCanReturnItsClass = (default)false
ignoreAbstractMethods = (default)false
tokens = (default)VARIABLE_DEF,PARAMETER_DEF,CLASS_DEF,ENUM_DEF,ENUM_CONSTANT_DEF, \
          PATTERN_VARIABLE_DEF,LAMBDA,RECORD_DEF,RECORD_COMPONENT_DEF,COMPACT_COMPILATION_UNIT


*/

package com.puppycrawl.tools.checkstyle.checks.coding.hiddenfield;

public class InputHiddenFieldStaticMemberInAnonymous {
    private int value;

    void instanceMethod() {
        new Object() {
            static Runnable task = () -> {
                int value = 0; // ok, static field of anonymous class
            };

            static void helper() {
                int value = 0; // ok, static method of anonymous class
                class InStaticHelper {
                    void use(int value) { } // ok, local class in static context
                }
            }

            void method() {
                int value = 0; // violation ''value' hides a field'
                class InMethod {
                    void use(int value) { } // violation ''value' hides a field'
                }
            }
        };
    }

    static void staticMethod() {
        new Object() {
            Runnable task = () -> {
                int value = 0; // ok, anonymous class in static context
            };
        };
    }
}
