/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases8 {

    void parameterAssignmentInLoop(int x, boolean c) {
        while (c) {
            x = 1;
            break;
        }
        System.out.println(x);
    }

    void initializedAssignmentInLoop(boolean c) {
        int x = 0;
        while (c) {
            x = 1;
            break;
        }
        System.out.println(x);
    }

    void assignmentInNestedSwitchSelector(int d, int e) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1 -> {
                switch ((x = 1) == 1 ? e : e) {
                    case 1 -> System.out.println(x);
                    default -> System.out.println(x);
                }
            }
            default -> x = 2;
        }
        System.out.println(x);
    }

    int assignmentAfterReturnInCatch(boolean c) {
        int x;
        try {
            if (c) {
                x = 1;
                return x;
            }
            x = 2;
        }
        catch (RuntimeException e) {
            x = 3;
        }
        return x;
    }

    void assignmentInCaseGroupReturn(int d) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1:
                x = 1;
                return;
            default:
                x = 2;
                break;
        }
        System.out.println(x);
    }
}
