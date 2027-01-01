/*
UnusedLocalVariable
allowUnnamedVariables = false
jdkVersion = (default)22

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedlocalvariable;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

public class InputUnusedLocalVariableAnonInnerClassInExpression {

    static class Base {
        int value = 1;

        int get() {
            return 0;
        }
    }

    class Inner {
        int value = 1;

        int get() {
            return 0;
        }
    }

    @Target(ElementType.TYPE_USE)
    @interface TypeUse {
    }

    Object ternary(boolean flag) {
        int value = 13; // violation 'Unused local variable'
        return flag ? null : new Base() {
            @Override
            int get() {
                return value; // field of Base
            }
        };
    }

    Object cast() {
        int value = 13; // violation 'Unused local variable'
        return (Object) new Base() {
            @Override
            int get() {
                return value; // field of Base
            }
        };
    }

    int methodCall() {
        int value = 13; // violation 'Unused local variable'
        return new Base() {
            @Override
            int get() {
                return value; // field of Base
            }
        }.get();
    }

    Object annotated() {
        int value = 13; // violation 'Unused local variable'
        return new @TypeUse Base() {
            @Override
            int get() {
                return value; // field of Base
            }
        };
    }

    Object outerObject(InputUnusedLocalVariableAnonInnerClassInExpression other) {
        int value = 13; // violation 'Unused local variable'
        return other.new Inner() {
            @Override
            int get() {
                return value; // field of Inner
            }
        };
    }

}
