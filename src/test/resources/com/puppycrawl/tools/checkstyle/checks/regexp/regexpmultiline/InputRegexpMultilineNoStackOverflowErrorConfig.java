/*
RegexpMultiline
format = (x|y)*
message = (default)(null)
ignoreCase = (default)false
minimum = (default)0
maximum = (default)0
matchAcrossLines = (default)false
reportGroup = (default)0
fileExtensions = (default)""

*/

package com.puppycrawl.tools.checkstyle.checks.regexp.regexpmultiline;

// Config-only sidecar for testNoStackOverflowError. The target is generated
// at runtime by the test: a single 100,000 character line of x and y, which
// is needed to provoke the StackOverflowError.
public class InputRegexpMultilineNoStackOverflowErrorConfig {
}
