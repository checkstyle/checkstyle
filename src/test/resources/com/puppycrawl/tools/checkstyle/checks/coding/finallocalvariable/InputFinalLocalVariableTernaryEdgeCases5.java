/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases5 {

    void assignmentAfterBreakBranchInSameCase(boolean c, int d) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1 -> {
                if (c) {
                    x = 1;
                    break;
                }
                x = 2;
            }
            default -> x = 3;
        }
        System.out.println(x);
    }

    int assignmentAfterReturnBranch(boolean c, boolean d) {
        int x; // violation "Variable 'x' should be declared final"
        if (c) {
            x = 1;
        }
        else {
            if (d) {
                x = 2;
                return x;
            }
            x = 3;
        }
        return x;
    }
}
