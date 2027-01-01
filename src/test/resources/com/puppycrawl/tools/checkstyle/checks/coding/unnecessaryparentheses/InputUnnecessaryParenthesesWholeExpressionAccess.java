/*
UnnecessaryParentheses
tokens = (default)EXPR, IDENT, NUM_DOUBLE, NUM_FLOAT, NUM_INT, NUM_LONG, \
         STRING_LITERAL, LITERAL_NULL, LITERAL_FALSE, LITERAL_TRUE, ASSIGN, \
         BAND_ASSIGN, BOR_ASSIGN, BSR_ASSIGN, BXOR_ASSIGN, DIV_ASSIGN, \
         MINUS_ASSIGN, MOD_ASSIGN, PLUS_ASSIGN, SL_ASSIGN, SR_ASSIGN, STAR_ASSIGN, \
         LAMBDA, TEXT_BLOCK_LITERAL_BEGIN, LAND, LITERAL_INSTANCEOF, GT, LT, GE, \
         LE, EQUAL, NOT_EQUAL, UNARY_MINUS, UNARY_PLUS, INC, DEC, LNOT, BNOT, \
         POST_INC, POST_DEC, INDEX_OP, DOT, LOR, TYPECAST


*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessaryparentheses;

public class InputUnnecessaryParenthesesWholeExpressionAccess {
    private int count;
    private String text;
    private final int[] values = {1};

    void call(Object value) {
    }

    boolean test(String s) {
        // violation below 'Unnecessary parentheses around assignment right-hand side'
        boolean empty = (s.isEmpty());
        // violation below 'Unnecessary parentheses around expression'
        if ((s.isEmpty())) {
            // violation below 'Unnecessary parentheses around assignment right-hand side'
            text = (s.trim());
        }
        // violation below 'Unnecessary parentheses around expression'
        call((s.trim()));
        // violation below 'Unnecessary parentheses around assignment right-hand side'
        count += (s.length());
        // violation below 'Unnecessary parentheses around assignment right-hand side'
        text = (this.text);
        // violation below 'Unnecessary parentheses around assignment right-hand side'
        count = (values[0]);
        // 2 violations 3 lines below:
        //  'Unnecessary parentheses around assignment right-hand side'
        //  'Unnecessary parentheses around expression'
        text = ((s.trim()));
        // violation below 'Unnecessary parentheses around expression'
        text = (s.trim()).strip();
        // violation below 'Unnecessary parentheses around expression'
        (this.text) = s;
        // violation below 'Unnecessary parentheses around expression'
        (values[0]) += 1;
        // 2 violations 3 lines below:
        //  'Unnecessary parentheses around expression'
        //  'Unnecessary parentheses around assignment right-hand side'
        (this.text) = (s.trim());
        // violation below 'Unnecessary parentheses around return value'
        return (s.isEmpty());
    }

    String guard(Object o) {
        return switch (o) {
            // violation below 'Unnecessary parentheses around expression'
            case String s when (s.isEmpty()) -> "empty";
            default -> "other";
        };
    }
}
