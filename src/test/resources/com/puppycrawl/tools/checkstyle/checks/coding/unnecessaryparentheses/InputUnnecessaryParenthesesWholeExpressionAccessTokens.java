/*
UnnecessaryParentheses
tokens = ASSIGN, INDEX_OP, DOT


*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessaryparentheses;

public class InputUnnecessaryParenthesesWholeExpressionAccessTokens {
    private int count;
    private String text;
    private final int[] values = {1};

    void call(Object value) {
    }

    int test(String s) {
        // violation below 'Unnecessary parentheses around expression'
        String trimmed = (s.trim());
        // violation below 'Unnecessary parentheses around assignment right-hand side'
        text = (s.trim());
        // violation below 'Unnecessary parentheses around expression'
        count += (s.length());
        // violation below 'Unnecessary parentheses around expression'
        call((s.trim()));
        // violation below 'Unnecessary parentheses around expression'
        return (values[0]);
    }
}
