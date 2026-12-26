/*
VisibilityModifier
packageAllowed = (default)false
protectedAllowed = (default)false
publicMemberPattern = (default)^serialVersionUID$
allowPublicFinalFields = (default)false
allowPublicImmutableFields = true
immutableClassCanonicalNames = java.lang.String
ignoreAnnotationCanonicalNames = (default)com.google.common.annotations.VisibleForTesting, \
                                 org.junit.ClassRule, org.junit.Rule


*/

package com.puppycrawl.tools.checkstyle.checks.design.visibilitymodifier;

public final class InputVisibilityModifierImmutableArrays {
    public final int number = 1;
    public final String text = "";
    public final java.lang.String qualified = "";

    public final int[] numbers = {1};
    // violation above, 'Variable 'numbers' must be private and have accessor methods'
    public final String[] names = {"a"};
    // violation above, 'Variable 'names' must be private and have accessor methods'
    public final java.lang.String[] qualifiedNames = {"a"};
    // violation above, 'Variable 'qualifiedNames' must be private and have accessor methods'
    public final String cStyle[] = {"a"};
    // violation above, 'Variable 'cStyle' must be private and have accessor methods'
    public final long[][] matrix = {{1}};
    // violation above, 'Variable 'matrix' must be private and have accessor methods'

    private final int[] hidden = {1};
}
