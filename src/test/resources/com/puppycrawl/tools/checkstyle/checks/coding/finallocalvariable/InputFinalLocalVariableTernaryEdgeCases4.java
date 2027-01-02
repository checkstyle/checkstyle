/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases4 {

    void ifConditionAssignmentElseAssignment(boolean c) {
        int x;
        if ((x = 1) == 1) {
            System.out.println(x);
        } else {
            x = 2;
        }
        System.out.println(x);
    }

    void switchSelectorThenRuleAssignment(boolean c) {
        int x;
        switch (c ? (x = 1) : (x = 2)) {
            case 1 -> x = 3;
            default -> System.out.println(x);
        }
        System.out.println(x);
    }

    void elseAssignmentThenAfter(boolean c) {
        int x;
        if (c) {
            x = 1;
        } else {
            x = 2;
        }
        x = 3;
        System.out.println(x);
    }

    void caseGroupTernaryThenPlainDefault(boolean c, int d) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1:
                int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
                System.out.println(r);
                break;
            default:
                x = 3;
                break;
        }
        System.out.println(x);
    }

    void nestedSwitchRuleOuterDefault(int d, int e) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1 -> {
                switch (e) {
                    case 1 -> x = 1;
                    default -> x = 2;
                }
            }
            default -> x = 3;
        }
        System.out.println(x);
    }

    void assignmentInFinallyAfterTernary(boolean c) {
        int x;
        int r = 0;
        try {
            r = c ? (x = 1) : (x = 2);
        } finally {
            x = 3;
        }
        System.out.println(x + r);
    }

    void ternaryInPrintArgument(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        System.out.println(c ? (x = 1) : (x = 2));
        System.out.println(x);
    }

    void assignmentInArrayIndexBranches(boolean c) {
        int[] arr = new int[3]; // violation "Variable 'arr' should be declared final"
        int x; // violation "Variable 'x' should be declared final"
        int r = c ? arr[x = 1] : arr[x = 2]; // violation "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void nestedSwitchThenAssignmentInSameOuterRule(int d, int e) {
        int x;
        switch (d) {
            case 1 -> {
                switch (e) {
                    case 1 -> x = 1;
                    default -> x = 2;
                }
                x = 3;
            }
            default -> x = 4;
        }
        System.out.println(x);
    }
}
