/*
com.puppycrawl.tools.checkstyle.checks.TodoCommentCheck
id = MyModule
format = T[O]DO


com.puppycrawl.tools.checkstyle.checks.UpperEllCheck


com.puppycrawl.tools.checkstyle.filters.SuppressionSingleFilter
files = (default)(null)
checks = (default)(null)
message = (default)(null)
id = MyModule
lines = (default)(null)
columns = (default)(null)


*/

package com.puppycrawl.tools.checkstyle.filters.suppressfilterelement;

public class InputSuppressFilterElementModuleIdOnlyConfigured {
    // filtered violation below 'Comment matches to-do format'
    // TODO
    // violation below 'Should use uppercase 'L'.'
    long value = 1l;
    // filtered violation below 'Comment matches to-do format'
    // TODO
}
