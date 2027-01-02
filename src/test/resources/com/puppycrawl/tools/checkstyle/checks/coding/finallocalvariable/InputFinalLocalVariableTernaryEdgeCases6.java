/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases6 {

    void assignmentAfterLabeledBreak(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        label: {
            if (c) {
                x = 1;
                break label;
            }
            x = 2;
        }
        System.out.println(x);
    }

    void assignmentAfterBreakInLoop(boolean c, boolean d) {
        int x; // violation "Variable 'x' should be declared final"
        while (true) {
            if (d) {
                x = 1;
                System.out.println(x);
                break;
            }
            x = 2;
            break;
        }
        System.out.println(x);
    }

    int assignmentInFinallyAfterReturn(boolean c) {
        int x;
        try {
            if (c) {
                x = 1;
                return x;
            }
            x = 2;
        }
        finally {
            x = 3;
        }
        return x;
    }

    void assignmentInCatchAfterThrow(boolean c) {
        int x;
        try {
            if (c) {
                x = 1;
                throw new RuntimeException();
            }
            x = 2;
        }
        catch (RuntimeException e) {
            x = 3;
        }
        System.out.println(x);
    }

    void assignmentInSwitchSelectorAfterAssignment(int d) {
        int x;
        x = 1;
        switch ((x = 2) == 2 ? d : d) {
            case 1 -> System.out.println(x);
            default -> System.out.println(x);
        }
    }

    void assignmentInFallthroughCaseGroups(int d) {
        int x;
        switch (d) {
            case 1:
                x = 1;
            case 2:
                x = 2;
                break;
            default:
                x = 3;
                break;
        }
        System.out.println(x);
    }
}
