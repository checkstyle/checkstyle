/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases9 {

    int assignmentInLoopElseReturn(boolean c, boolean d) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            if (d) {
                System.out.println(d);
            }
            else {
                x = 1;
                return x;
            }
            break;
        }
        x = 2;
        return x;
    }

    int assignmentInLoopTryReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            try {
                x = 1;
                return x;
            }
            catch (RuntimeException e) {
                System.out.println(e);
            }
            break;
        }
        x = 2;
        return x;
    }

    void assignmentInLoopSwitchBreak(boolean c, int d) {
        int x;
        while (true) {
            switch (d) {
                case 1:
                    x = 1;
                    break;
                default:
                    x = 2;
                    break;
            }
            break;
        }
        System.out.println(x);
    }

    void assignmentInLoopContinueBeforeReturn(boolean c, boolean d) {
        int x;
        while (true) {
            x = 1;
            if (d) {
                continue;
            }
            return;
        }
    }
}
