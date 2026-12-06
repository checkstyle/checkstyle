/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryNested {

    void nestedTernaryOuterScopeCandidate(boolean c1, boolean c2, boolean c3) {
        int x; // violation "Variable 'x' should be declared final"
        if (c1) {
            int r = c2 ? (c3 ? (x = 1) : (x = 2)) : (x = 3);
            // violation above "Variable 'r' should be declared final"
            System.out.println(x + r);
        }
        else {
            x = 4;
        }
        System.out.println(x);
    }

    void nestedTernaryAssignmentInCondition(boolean c1, boolean c2) {
        int x;
        int r = (x = 1) == 1 ? (c2 ? (x = 2) : (x = 3)) : (x = 4);
        // violation above "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void nestedTernaryAssignmentOnlyInInnerCondition(boolean c1, boolean c2) {
        int x; // violation "Variable 'x' should be declared final"
        int r = c1 ? ((x = 1) == 1 ? 2 : 3) : 4;
        // violation above "Variable 'r' should be declared final"
        System.out.println(r);
    }

    void nestedTernaryAssignedTwiceInSameInnerBranch(boolean c1, boolean c2) {
        int x;
        int r = c1 ? (c2 ? (x = 1) + (x = 2) : 0) : (x = 3);
        // violation above "Variable 'r' should be declared final"
        System.out.println(r);
    }

    void nestedTernaryOuterScopeTwoBlocksDeep(boolean c1, boolean c2, boolean c3, boolean c4) {
        int x; // violation "Variable 'x' should be declared final"
        if (c1) {
            if (c2) {
                int r = c3 ? (c4 ? (x = 1) : (x = 2)) : (x = 3);
                // violation above "Variable 'r' should be declared final"
                System.out.println(x + r);
            }
            else {
                x = 4;
            }
        }
        else {
            x = 5;
        }
        System.out.println(x);
    }
}
