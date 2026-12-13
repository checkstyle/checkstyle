/*
EmptyLineWrappingInBlock
tokens = CLASS_DEF
topSeparator = (default)empty_line
bottomSeparator = (default)empty_line

*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.emptylinewrappinginblock;

// ok, class has exactly one empty line after '{' and before '}' around supplementary Unicode
public class InputEmptyLineWrappingInBlockUnicode {

    private String emoji = "😀";

    // violation below ''{' must have exactly one empty line after.'
    class Inner {
        private String innerEmoji = "𝒜";
    } // violation ''}' must have exactly one empty line before.'

}
