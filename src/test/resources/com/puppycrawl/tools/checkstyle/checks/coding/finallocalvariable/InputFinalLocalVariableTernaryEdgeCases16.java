/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases16 {

    void tryFinallyReturnWithCatchSiblingInLoop(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            if (c) {
                try {
                    x = 1;
                    return;
                }
                finally {
                    System.out.println();
                }
            }
            try {
                System.out.println();
            }
            catch (RuntimeException ex) {
                System.out.println();
            }
        }
        x = 2;
        System.out.println(x);
    }

    void assignmentInThrowInLoop(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            throw new RuntimeException(String.valueOf(x = 1));
        }
        x = 2;
        System.out.println(x);
    }

    void assignmentThenBreakInIfThenReturn(boolean c) {
        int x;
        while (c) {
            x = 1;
            if (c) {
                break;
            }
            return;
        }
        x = 2;
        System.out.println(x);
    }

    void returnInBlockThenBreakInLoop(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            if (c) {
                x = 1;
                return;
            }
            break;
        }
        x = 2;
        System.out.println(x);
    }
}
