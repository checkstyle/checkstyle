/*
SuppressionCommentFilter
offCommentFormat = (default)CHECKSTYLE:OFF
onCommentFormat = (default)CHECKSTYLE:ON
checkFormat = (default).*
messageFormat = (default)(null)
idFormat = (default)(null)
checkCPP = (default)true
checkC = (default)true


com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck
format = (default)^[a-z][a-zA-Z0-9]*$
applyToPublic = (default)true
applyToProtected = (default)true
applyToPackage = (default)true
applyToPrivate = (default)true


*/

package com.puppycrawl.tools.checkstyle.filters.suppressioncommentfilter;

class InputSuppressionCommentFilterTabsSupplementary {
		String s1 = "😀"; int A; // CHECKSTYLE:OFF // violation
		String s2 = "😀"; int B; // CHECKSTYLE:ON // filtered violation
		/* 😀 CHECKSTYLE:OFF */ int C; // filtered violation
		/* 😀 CHECKSTYLE:ON */ int D; // violation
}
