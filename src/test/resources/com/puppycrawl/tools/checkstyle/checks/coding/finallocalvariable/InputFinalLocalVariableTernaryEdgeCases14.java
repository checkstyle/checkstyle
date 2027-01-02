/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases14 {

    int assignmentInLoopReturnAfterPrint(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            x = 1;
            System.out.println(x);
            return x;
        }
        x = 2;
        return x;
    }

    int assignmentInLoopTryFinallyReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            try {
                x = 1;
                return x;
            }
            finally {
                System.out.println(c);
            }
        }
        x = 2;
        return x;
    }

    void assignmentInLoopBreakAfterPrint(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (true) {
            if (c) {
                x = 1;
                System.out.println(x);
                break;
            }
            x = 2;
            break;
        }
        System.out.println(x);
    }

    int assignmentInLoopTryFinallyBreak(boolean c) {
        int x;
        while (c) {
            try {
                x = 1;
                return x;
            }
            finally {
                break;
            }
        }
        x = 2;
        return x;
    }
}
