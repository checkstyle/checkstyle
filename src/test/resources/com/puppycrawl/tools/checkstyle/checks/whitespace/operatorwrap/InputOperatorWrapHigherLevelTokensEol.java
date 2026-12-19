/*
OperatorWrap
option = eol
tokens = STAR
shouldWrapAtHigherLevel = true


*/
package com.puppycrawl.tools.checkstyle.checks.whitespace.operatorwrap;

public class InputOperatorWrapHigherLevelTokensEol {

    void m(int a, int b, int c) {
        // '+' is a higher level than '*', but it is not a configured token
        int x = a + b *
                c;
    }
}
