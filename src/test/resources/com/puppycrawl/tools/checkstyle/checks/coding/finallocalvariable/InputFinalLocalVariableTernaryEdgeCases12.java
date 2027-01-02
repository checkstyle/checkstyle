/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases12 {

    int assignmentInLoopSynchronizedReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            synchronized (this) {
                x = 1;
                return x;
            }
        }
        x = 2;
        return x;
    }

    int assignmentInLoopSwitchYield(boolean c, int d) {
        int x;
        while (c) {
            int r = switch (d) { // violation "Variable 'r' should be declared final"
                case 1 -> {
                    x = 1;
                    yield x;
                }
                default -> {
                    x = 2;
                    yield x;
                }
            };
            return r;
        }
        x = 3;
        return x;
    }

    int assignmentInLoopLabeledBlockReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            label: {
                x = 1;
                return x;
            }
        }
        x = 2;
        return x;
    }
}
