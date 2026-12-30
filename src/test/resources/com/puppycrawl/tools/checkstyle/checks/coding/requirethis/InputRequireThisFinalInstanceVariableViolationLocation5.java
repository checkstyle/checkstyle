/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisFinalInstanceVariableViolationLocation5 {
    final int a;
    int other;
    InputRequireThisFinalInstanceVariableViolationLocation5Helper helper =
            new InputRequireThisFinalInstanceVariableViolationLocation5Helper();

    {
        other = 1; // violation 'Reference to instance variable 'other' needs "this.".'
        this.other = 2;
        helper.a = 3; // violation 'Reference to instance variable 'helper' needs "this.".'
        Runnable runnable = () -> {
            int a = 1;
            a = 2;
        };
        class Local {
            int a;

            Local() {
                a = 1; // violation 'Reference to instance variable 'a' needs "this.".'
            }
        }
        for (int a : new int[] {1}) {
            other = Math.abs(a);
            // violation above 'Reference to instance variable 'other' needs "this.".'
        }
    }

    InputRequireThisFinalInstanceVariableViolationLocation5(int a) {
        this();
        a = a; // violation 'Reference to instance variable 'a' needs "this.".'
    }

    InputRequireThisFinalInstanceVariableViolationLocation5() {
        this.a = 5;
    }
}

class InputRequireThisFinalInstanceVariableViolationLocation5Helper {
    int a;
}
