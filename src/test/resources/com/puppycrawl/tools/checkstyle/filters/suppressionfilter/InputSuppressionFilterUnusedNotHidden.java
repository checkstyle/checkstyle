/*
SuppressionFilter
file = (file)InputSuppressionFilterUnusedNotHidden.xml
optional = (default)false
reportUnused = true
severity = (default)error

com.puppycrawl.tools.checkstyle.checks.naming.ConstantNameCheck
format = (default)^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$
applyToPublic = (default)true
applyToProtected = (default)true
applyToPackage = (default)true
applyToPrivate = (default)true

*/
package com.puppycrawl.tools.checkstyle.filters.suppressionfilter;

public class InputSuppressionFilterUnusedNotHidden {

    // filtered violation below ''bad_name' must match pattern'
    public static final int bad_name = 1;
}
