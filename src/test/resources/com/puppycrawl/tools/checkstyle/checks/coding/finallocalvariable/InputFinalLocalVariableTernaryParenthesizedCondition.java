/*
FinalLocalVariable
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.checks.coding.finallocalvariable;

public class InputFinalLocalVariableTernaryParenthesizedCondition {

    void assignedInParenthesizedConditionAndElseBranch(boolean b) {
        boolean x;
        boolean r = ((x = b)) ? true : (x = true);
        // violation above "Variable 'r' should be declared final"
        System.out.println(x);
        System.out.println(r);
    }

    void assignedInParenthesizedConditionAndThenBranch(boolean b) {
        boolean x;
        boolean r = (x = b)
                ? (x = true)
                : true;
        // violation 3 lines above "Variable 'r' should be declared final"
        System.out.println(x);
        System.out.println(r);
    }

    void assignedOnlyInParenthesizedCondition(boolean b) {
        boolean x; // violation "Variable 'x' should be declared final"
        boolean r = (x = b) ? true : false;
        // violation above "Variable 'r' should be declared final"
        System.out.println(x);
        System.out.println(r);
    }
}
