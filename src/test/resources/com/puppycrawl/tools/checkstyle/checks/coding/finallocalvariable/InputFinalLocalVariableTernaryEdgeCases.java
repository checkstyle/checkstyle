/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

import java.util.function.IntConsumer;

public class InputFinalLocalVariableTernaryEdgeCases {

    void ternaryBeforeIfElse(boolean c, boolean d) {
        int x;
        int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
        if (d) {
            System.out.println(r);
        } else {
            x = 3;
        }
        System.out.println(x + r);
    }

    void ternaryBeforeSwitch(boolean c, int d) {
        int x;
        int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
        switch (d) {
            case 1 -> x = 3;
            default -> x = 4;
        }
        System.out.println(x + r);
    }

    void ternaryInOuterThenInnerElse(boolean c, boolean d, boolean e) {
        int x;
        int r = 0;
        if (c) {
            r = d ? (x = 1) : (x = 2);
            if (e) {
                System.out.println(r);
            } else {
                x = 3;
            }
        } else {
            x = 4;
        }
        System.out.println(x + r);
    }

    void lambdaParameterSameName(boolean c) {
        IntConsumer f = x -> { // violation "Variable 'f' should be declared final"
            x = 1;
            System.out.println(x);
        };
        int x; // violation "Variable 'x' should be declared final"
        int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
        System.out.println(x + r);
        f.accept(1);
    }

    void innerConditionAssignmentOuterElse(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        int r = c ? ((x = 1) == 1 ? 2 : 3) : (x = 2);
        // violation above "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void chainedAssignmentInBothBranches(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        int y; // violation "Variable 'y' should be declared final"
        int r = c ? (x = y = 1) : (x = y = 2); // violation "Variable 'r' should be declared final"
        System.out.println(x + y + r);
    }

    void castAssignmentInMethodCall(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        int r = c ? foo((int) (x = 1)) : foo(x = 2);
        // violation above "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void assignmentAfterTernary(boolean c) {
        int x;
        int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
        x = 3;
        System.out.println(x + r);
    }

    void ternaryInTryCatchAssignment(boolean c) {
        int x;
        int r = 0;
        try {
            r = c ? (x = 1) : (x = 2);
        } catch (RuntimeException e) { // violation "Variable 'e' should be declared final"
            x = 3;
        }
        System.out.println(x + r);
    }

    void ternaryInLoopBodyLocal(boolean c, boolean d) {
        while (c) {
            int x; // violation "Variable 'x' should be declared final"
            int r = d ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
            System.out.println(x + r);
            break;
        }
    }

    static int foo(int value) {
        return value;
    }
}
