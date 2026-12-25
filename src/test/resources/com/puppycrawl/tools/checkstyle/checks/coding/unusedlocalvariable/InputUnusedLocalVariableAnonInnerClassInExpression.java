/*
UnusedLocalVariable
allowUnnamedVariables = false
jdkVersion = (default)22

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedlocalvariable;

public class InputUnusedLocalVariableAnonInnerClassInExpression {

    static class Base {
        int value = 1;

        int get() {
            return 0;
        }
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

}
