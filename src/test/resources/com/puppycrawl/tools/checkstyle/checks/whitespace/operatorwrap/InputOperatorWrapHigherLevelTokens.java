/*
OperatorWrap
option = (default)nl
tokens = STAR, ASSIGN
shouldWrapAtHigherLevel = true


*/
package com.puppycrawl.tools.checkstyle.checks.whitespace.operatorwrap;

public class InputOperatorWrapHigherLevelTokens {

    void m(int a, int b, int c) {
        // '+' is a higher level than '*', but it is not a configured token
        int x = a + b
                * c;

        // assignment is never treated as a higher level to wrap at
        int y = a
                * b;
    }
}
