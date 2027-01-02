/*
FinalLocalVariable
validateEnhancedForLoopVariable = true
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases3 {

    void enhancedForAssignedInTernaryBranches(boolean c, int[] values) {
        for (int x : values) {
            int r = c ? (x = 1) : (x = 2); // violation "Variable 'r' should be declared final"
            System.out.println(x + r);
        }
        for (int y : values) { // violation "Variable 'y' should be declared final"
            System.out.println(y);
        }
    }
}
