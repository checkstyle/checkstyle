/*
WhitespaceAfter
allowMultipleWhitespaces = false
tokens = COMMA, TYPECAST, SINGLE_LINE_COMMENT


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.whitespaceafter;

class InputWhitespaceAfterSingleSeparator {
    void accept(Object first, Object second) {}

    void check(Object value) {
        accept(1,  2); // violation 'Use a single space'
        accept(1, 2);
        accept(1,
                2);
        accept((String)  value, 2); // violation 'Use a single space'
        accept((String) value, 2);
        //  comment with multiple spaces
        // violation above 'Use a single space'
    }
}
