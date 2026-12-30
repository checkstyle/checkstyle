/*
OperatorWrap
option (default)nl
tokens = LAMBDA, ASSIGN


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.operatorwrap;

import java.util.function.Supplier;

public class InputOperatorWrap7 {
    class Temp {
        String s;
    }
    public void noViolations() {
        Supplier<String> ctor = () -> new
                String();
        Runnable r = () -> {
            int a = 1;
        };
        Temp temp = new
                Temp();
        int k = 10;
        int v = -
            k;
        boolean n = !
            true;
    }

    public void violations() {
        Supplier<String> ctor = () -> // violation ''->' should be on a new line.'
            new String();
        Runnable r = () -> // violation ''->' should be on a new line.'
            {
                int a = 1;
            };
        Temp temp = // violation ''=' should be on a new line.'
                new Temp();
    }
}
