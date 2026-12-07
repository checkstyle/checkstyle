/*
NoWhitespaceAfter
allowLineBreaks = (default)true
tokens = INDEX_OP


*/

// non-compiled with javac: supplementary letter in identifier
package com.puppycrawl.tools.checkstyle.checks.whitespace.nowhitespaceafter;

public class InputNoWhitespaceAfterSupplementaryIndex {
    void method() {
        int[] 😀arr = new int[1];
        // violation below '😀arr' is followed by whitespace.'
        int a = 😀arr [0];
        int b = 😀arr[0];
    }
}
