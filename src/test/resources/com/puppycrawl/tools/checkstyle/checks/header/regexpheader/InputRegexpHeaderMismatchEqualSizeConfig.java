/*
com.puppycrawl.tools.checkstyle.checks.header.MultiFileRegexpHeaderCheck
headerFiles = (file)InputRegexpHeaderMismatchEqualSize.header
fileExtensions = (default)""


*/

package com.puppycrawl.tools.checkstyle.checks.header.regexpheader;

// Config-only sidecar for testMismatchWhenFileSizeEqualsHeaderPatternSize.
// The target has as many lines as the header pattern and its second line
// does not match, so the check reports MSG_HEADER_MISMATCH on line 2.
public class InputRegexpHeaderMismatchEqualSizeConfig {
}
