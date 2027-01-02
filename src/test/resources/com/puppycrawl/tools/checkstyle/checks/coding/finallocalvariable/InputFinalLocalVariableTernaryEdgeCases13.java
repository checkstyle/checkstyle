/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases13 {

    int assignmentInDoLoopReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        do {
            x = 1;
            return x;
        }
        while (c);
    }

    int assignmentInForLoopReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        for (; c;) {
            x = 1;
            return x;
        }
        x = 2;
        return x;
    }

    int assignmentInEnhancedForReturn(int[] values) {
        int x; // violation "Variable 'x' should be declared final"
        for (int value : values) {
            x = value;
            return x;
        }
        x = 2;
        return x;
    }
}
