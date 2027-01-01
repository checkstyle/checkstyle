/*
SuppressWithNearbyCommentFilter
commentFormat = (default)SUPPRESS CHECKSTYLE (\\w+)
checkFormat = a[l
messageFormat = (default)(null)
idFormat = (default)(null)
influenceFormat = (default)0
checkCPP = (default)true
checkC = (default)true


com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck
format = (default)^[a-z][a-zA-Z0-9]*$
applyToPublic = (default)true
applyToProtected = (default)true
applyToPackage = (default)true
applyToPrivate = (default)true


*/

package com.puppycrawl.tools.checkstyle.filters.suppresswithnearbycommentfilter;

public class InputSuppressWithNearbyCommentFilterInvalidCheckFormat {

    // filtered violation below 'Name 'NUM1' must match pattern'
    public int NUM1; /* SUPPRESS CHECKSTYLE MemberNameCheck */
    private int num4;
}
