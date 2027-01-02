/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases7 {

    void assignmentAfterBreakInForLoop(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        for (;;) {
            if (c) {
                x = 1;
                break;
            }
            x = 2;
            break;
        }
        System.out.println(x);
    }

    void assignmentAfterBreakInDoLoop(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        do {
            if (c) {
                x = 1;
                break;
            }
            x = 2;
            break;
        }
        while (false);
        System.out.println(x);
    }

    int assignmentInLoopFollowedByReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            x = 1;
            return x;
        }
        x = 2;
        return x;
    }

    void assignmentInLoopFollowedByThrow(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            x = 1;
            throw new RuntimeException();
        }
        x = 2;
        System.out.println(x);
    }
}
