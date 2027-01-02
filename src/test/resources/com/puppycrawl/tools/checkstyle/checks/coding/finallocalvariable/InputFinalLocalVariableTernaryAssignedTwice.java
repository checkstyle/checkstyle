/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryAssignedTwice {

    void assignedTwiceInElseBranchAfterThenBranch(boolean c) {
        int x;
        int r = c ? (x = 1) : (x = 2) + (x = 3);
        // violation above "Variable 'r' should be declared final"
        System.out.println(x + r);
    }

    void assignedTwiceInThenBranchBeforeElseBranch(boolean c) {
        int x;
        int r = c ? (x = 1) + (x = 2) : (x = 3);
        // violation above "Variable 'r' should be declared final"
        System.out.println(x + r);
    }
}
