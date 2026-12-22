/*
BeforeExecutionExclusionFileFilter
fileNamePattern = (default)null


com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck
validateEnhancedForLoopVariable = (default)false
validateUnnamedVariables = (default)false
tokens = (default)IDENT,CTOR_DEF,METHOD_DEF,SLIST,OBJBLOCK,COMPACT_COMPILATION_UNIT,LITERAL_BREAK, \
          LITERAL_FOR,VARIABLE_DEF,EXPR

*/
package com.puppycrawl.tools.checkstyle.filefilters.beforeexecutionexclusionfilefilter;

public class InputBeforeExecutionExclusionFileFilterNullPattern {
    void foo() {
        int i = 0; // violation ''i' should be declared final.'
    }
}
