/*
com.puppycrawl.tools.checkstyle.checks.SuppressWarningsHolder
aliasList = com.puppycrawl.tools.checkstyle.checks.naming.ConstantNameCheck=constant

com.puppycrawl.tools.checkstyle.filters.SuppressWarningsFilter

com.puppycrawl.tools.checkstyle.checks.naming.ConstantNameCheck
format = (default)^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$
applyToPublic = (default)true
applyToProtected = (default)true
applyToPackage = (default)true
applyToPrivate = (default)true


*/

package com.puppycrawl.tools.checkstyle.checks.suppresswarningsholder;

public class InputSuppressWarningsHolderAlias2 {
   private static final int a = 0; // violation 'Name 'a' must match pattern'

    @SuppressWarnings("Notconstant")
    private static final int b = 0; // violation 'Name 'b' must match pattern'

    // filtered violation 2 lines below 'invalid pattern'
    @SuppressWarnings("CONSTANT")
    private static final int c = 0;

    // filtered violation 2 lines below 'invalid pattern'
    @SuppressWarnings("CONstant")
    private static final int d = 0;

    // filtered violation 2 lines below 'invalid pattern'
    @SuppressWarnings("consTant")
    private static final int e = 0;

    // filtered violation 2 lines below 'invalid pattern'
    @SuppressWarnings("cOnStAnT")
    private static final int f = 0;

    // filtered violation 2 lines below 'invalid pattern'
    @SuppressWarnings("cOnStAnT")
    private static final int g = 0;
}
