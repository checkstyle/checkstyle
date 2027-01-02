/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryEdgeCases10 {

    int assignmentInLoopNestedBlockReturn(boolean c) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            {
                x = 1;
            }
            return x;
        }
        x = 2;
        return x;
    }

    int assignmentInLoopIfReturn(boolean c, boolean d) {
        int x; // violation "Variable 'x' should be declared final"
        while (c) {
            if (d) {
                x = 1;
                return x;
            }
            break;
        }
        x = 2;
        return x;
    }

    void assignmentInLoopTryThrow(boolean c) {
        int x;
        while (c) {
            try {
                x = 1;
                throw new RuntimeException();
            }
            catch (RuntimeException e) {
                System.out.println(e);
            }
            break;
        }
        x = 2;
        System.out.println(x);
    }

    void assignmentInLoopSiblingContinue(boolean c, boolean d) {
        int x;
        while (true) {
            x = 1;
            if (d) {
                continue;
            }
            break;
        }
        System.out.println(x);
    }
}
