/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases15 {

    int nestedTryFinallyInsideTryCatch(boolean c) {
        int x;
        while (c) {
            try {
                try {
                    x = 1;
                    return x;
                }
                finally {
                    System.out.println(c);
                }
            }
            catch (RuntimeException e) {
                System.out.println(e);
            }
            break;
        }
        x = 2;
        return x;
    }
    int nestedTryCatchInsideTryFinally(boolean c) {
        int x;
        while (c) {
            try {
                try {
                    x = 1;
                    return x;
                }
                catch (RuntimeException e) {
                    System.out.println(e);
                }
            }
            finally {
                System.out.println(c);
            }
            break;
        }
        x = 2;
        return x;
    }
    int breakInTryBeforeAssignment(boolean c, boolean d) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            try {
                if (d) {
                    break;
                }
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
    int tryCatchBeforeAssignmentInLoop(boolean c, boolean d) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            if (d) {
                try {
                    System.out.println(d);
                }
                catch (RuntimeException e) {
                    System.out.println(e);
                }
            }
            x = 1;
            return x;
        }
        x = 2;
        return x;
    }
    void initializedVariableReassigned() {
        int x = 1;
        x = 2;
        System.out.println(x);
    }
    void assignmentInSwitchSelectorAndRule(int d) {
        int x;
        switch (x = d) {
            case 1:
                x = 2;
                break;
            default:
                x = 3;
                break;
        }
        System.out.println(x);
    }
    void assignmentAfterSwitch(int d) {
        int x;
        switch (d) {
            case 1:
                x = 1;
                break;
            default:
                x = 2;
                break;
        }
        x = 3;
        System.out.println(x);
    }
}
