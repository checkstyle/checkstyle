/*
SuppressionFilter
file = (file)InputSuppressionFilterUnused.xml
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

public class InputSuppressionFilterUnusedSecondRun {

    public static final int GOOD_NAME = 1;
}
