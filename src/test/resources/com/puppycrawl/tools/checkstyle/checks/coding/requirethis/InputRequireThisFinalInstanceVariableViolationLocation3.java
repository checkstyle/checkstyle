/*
RequireThis
checkFields = (default)true
checkMethods = (default)true
validateOnlyOverlapping = false


*/

package com.puppycrawl.tools.checkstyle.checks.coding.requirethis;

public class InputRequireThisFinalInstanceVariableViolationLocation3 {
    final int a = 1;
    final int d = 2;
    final int e;
    final int f;
    int other;
    InputRequireThisFinalInstanceVariableViolationLocation3Helper helper =
            new InputRequireThisFinalInstanceVariableViolationLocation3Helper();

    {
        other = 0; // violation 'Reference to instance variable 'other' needs "this.".'
        this.other = 2;
        helper.g = 8; // violation 'Reference to instance variable 'helper' needs "this.".'
        class Local {
            int g;

            Local() {
                g = 5; // violation 'Reference to instance variable 'g' needs "this.".'
            }
        }
        e = 1; // violation 'Reference to instance variable 'e' needs "this.".'
        this.f = 2;
    }

    InputRequireThisFinalInstanceVariableViolationLocation3(int a, int d, int e, int f) {
        a = a; // violation 'Reference to instance variable 'a' needs "this.".'
        {
            d = d; // violation 'Reference to instance variable 'd' needs "this.".'
        }
        e = e; // violation 'Reference to instance variable 'e' needs "this.".'
        f = f; // violation 'Reference to instance variable 'f' needs "this.".'
    }

    void method() {
        other = a;
        // 2 violations above:
        //    'Reference to instance variable 'other' needs "this.".'
        //    'Reference to instance variable 'a' needs "this.".'
    }
}

class InputRequireThisFinalInstanceVariableViolationLocation3Helper {
    int g;
}
