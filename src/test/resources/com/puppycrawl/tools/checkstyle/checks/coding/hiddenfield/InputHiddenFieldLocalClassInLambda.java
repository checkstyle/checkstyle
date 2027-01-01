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

public class InputHiddenFieldLocalClassInLambda {
    private int value;

    static {
        Runnable task = () -> {
            class InStaticInitializer {
                void use(int value) { } // ok, local class in static context
            }
        };
    }

    {
        Runnable task = () -> {
            class InInstanceInitializer {
                void use(int value) { } // violation ''value' hides a field'
            }
        };
    }

    static void staticMethod() {
        Runnable task = () -> {
            int value = 0; // ok, static context
            class InStaticMethod {
                void use(int value) { } // ok, local class in static context
            }
        };
    }

    void instanceMethod() {
        Runnable task = () -> {
            class InInstanceMethod {
                void use(int value) { } // violation ''value' hides a field'
            }
        };
    }
}
