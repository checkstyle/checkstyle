/*
SuppressionFilter
file = (file)InputSuppressionFilterNone.xml
optional = (default)false

com.puppycrawl.tools.checkstyle.checks.TodoCommentCheck
format = T[O]DO

com.puppycrawl.tools.checkstyle.checks.UpperEllCheck


*/

package com.puppycrawl.tools.checkstyle.filters.suppressionfilter;

public class InputSuppressionFilterAccept {
    // violation below 'Comment matches to-do format'
    // TODO
    // violation below 'Should use uppercase 'L'.'
    long value = 1l;
    // violation below 'Comment matches to-do format'
    // TODO
}
