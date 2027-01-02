/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases11 {

    int assignmentInSwitchRuleYield(int d) {
        int x; // violation "Variable 'x' should be declared final"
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

    void assignmentInCaseGroupThrow(int d) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1:
                x = 1;
                throw new RuntimeException();
            default:
                x = 2;
                break;
        }
        System.out.println(x);
    }

    void assignmentAfterLabeledContinue(boolean c, boolean d) {
        int x;
        label:
        while (true) {
            x = 1;
            if (d) {
                continue label;
            }
            break;
        }
        System.out.println(x);
    }

    void assignmentAfterLabeledBreakInLoop(boolean c, boolean d) {
        int x;
        label:
        while (true) {
            if (d) {
                x = 1;
                break label;
            }
            x = 2;
            break;
        }
        System.out.println(x);
    }
}
