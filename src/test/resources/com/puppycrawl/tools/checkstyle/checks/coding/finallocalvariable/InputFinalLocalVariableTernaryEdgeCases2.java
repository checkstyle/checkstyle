/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases2 {

    int field;

    void parameterAssignedInBothBranches(int x, boolean c) {
        int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void initializedAssignedInBothBranches(boolean c) {
        int x = 0;
        int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void compoundAssignedInBothBranches(boolean c) {
        int x = 0;
        int r = c ? (x += 1) : (x += 2); // violation "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void ternaryInSwitchSelector(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        switch (c ? (x = 1) : (x = 2)) {
            case 1 -> System.out.println(x);
            default -> System.out.println(x);
        }
    }

    void nestedTernaryInConditionOuterBranches(boolean c, boolean d) {
        int x;
        int r = (c ? (x = 1) : (x = 2)) == 1 ? (x = 3) : (x = 4);
        // violation above "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void thenAssignmentElseIfCondition(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        if (c) {
            x = 1;
        } else if ((x = 2) == 2) {
            System.out.println(x);
        }
        System.out.println(x);
    }

    void switchPlainThenTernaryRule(boolean c, int d) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1 -> x = 1;
            default -> {
                int r = c ? (x = 2) : (x = 3); // violation "Variable 'r' should be declared final"
                System.out.println(r);
            }
        }
        System.out.println(x);
    }

    void switchTernaryThenPlainRule(boolean c, int d) {
        int x; // violation "Variable 'x' should be declared final"
        switch (d) {
            case 1 -> {
                int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
                System.out.println(r);
            }
            default -> x = 3;
        }
        System.out.println(x);
    }

    void ternaryInBothIfElseBranches(boolean c, boolean d) {
        int x; // violation "Variable 'x' should be declared final"
        if (c) {
            int r = d ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
            System.out.println(r);
        } else {
            int r = d ? (x = 3) : (x = 4); // violation "Variable 'r' should be declared final"
            System.out.println(r);
        }
        System.out.println(x);
    }

    void localShadowsField(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
        this.field = 3;
        System.out.println(x + r + field);
    }

    void ternaryInLambdaBody(boolean c) {
        Runnable f = () -> { // violation "Variable 'f' should be declared final"
            int x; // violation "Variable 'x' should be declared final"
            int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
            System.out.println(x + r);
        };
        f.run();
    }
}
