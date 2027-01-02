/*
UnusedLocalVariable
allowUnnamedVariables = false
jdkVersion = (default)22

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedlocalvariable;

public class InputUnusedLocalVariableMultipleDeclarators {
    void sameLine() { // violation below 'Unused local variable 'a'.'
        int a, b; // violation 'Unused local variable 'b'.'
    }

    void separateLines() {
        StringBuilder
            first, // violation 'Unused local variable 'first'.'
            second; // violation 'Unused local variable 'second'.'
    }
}
