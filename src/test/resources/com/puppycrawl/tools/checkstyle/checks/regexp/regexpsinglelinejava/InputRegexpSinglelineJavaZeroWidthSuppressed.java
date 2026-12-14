/*
RegexpSinglelineJava
format = (?=TODO)
message = (default)(null)
ignoreCase = (default)false
minimum = (default)0
maximum = (default)0
ignoreComments = true


*/

package com.puppycrawl.tools.checkstyle.checks.regexp.regexpsinglelinejava;

class InputRegexpSinglelineJavaZeroWidthSuppressed {
    // TODO remove this
    String marker = "😀😀😀😀😀😀😀😀"; /*TODO*/
    // violation below 'Line matches the illegal pattern'
    String symbol = "😀😀😀😀😀😀😀😀"; int TODO; // code match before the comment
}
