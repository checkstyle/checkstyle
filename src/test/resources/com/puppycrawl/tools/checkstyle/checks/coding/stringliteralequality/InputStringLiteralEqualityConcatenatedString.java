/*
StringLiteralEquality


*/

package com.puppycrawl.tools.checkstyle.checks.coding.stringliteralequality;

public class InputStringLiteralEqualityConcatenatedString {

    public void testMethod() {
        String s = "abc";
        String p = "asd";
        if (s == "a" + "bc") {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

        if ("a" + "bc" == s) {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

        if ("a" + ("b" + "c") != s) {
        } // violation above 'Literal Strings should be compared using equals(), not '!='.'

        if (s == "a" + "b" + "c") {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'
        if ((s += "asd") != p) { // ok, can't be detected as check in not type aware.
        }

        if ((s += "asd") == s + (p + "asd")) {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

        if ((s += "asd") != s + "p" + p) {
        } // violation above 'Literal Strings should be compared using equals(), not '!='.'

        if (s != s + "p" + p) {
        } // violation above 'Literal Strings should be compared using equals(), not '!='.'

        String a = (s + "asd") == null ? "asd" : s;
        // violation above 'Literal Strings should be compared using equals(), not '=='.'

        String b = s + "ab" + p != null ? s : p;
        // violation above 'Literal Strings should be compared using equals(), not '!='.'

        // violation 2 lines below 'Literal Strings should be compared using equals(), not '!='.'
        // violation 2 lines below 'Literal Strings should be compared using equals(), not '=='.'
        String c = ("ab" + s) != null ?
                (p + "ab" == null ? p : s) : p;

        if ((s + p) + (p + "asd") == s) {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

        if (s == (s + p) + (p + "asd")) {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

        if ((s + p) == (p + "asd")) {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

        if ((s + "x") == (s + p)) {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

        if ((s + p) != (p + "asd")) {
        } // violation above 'Literal Strings should be compared using equals(), not '!='.'

        if ((1 + 2) + (s + "x") == p) {
        } // violation above 'Literal Strings should be compared using equals(), not '=='.'

    }

}
