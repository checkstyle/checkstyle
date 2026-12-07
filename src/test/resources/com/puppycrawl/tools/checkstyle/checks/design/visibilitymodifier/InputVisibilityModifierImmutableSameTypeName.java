/*
VisibilityModifier
packageAllowed = (default)false
protectedAllowed = (default)false
publicMemberPattern = (default)^serialVersionUID$
allowPublicFinalFields = (default)false
allowPublicImmutableFields = true
immutableClassCanonicalNames = com.puppycrawl.tools.checkstyle.checks.design.visibilitymodifier.\
                               inputs.VisibilityModifierGregorianCalendar, com.puppycrawl.tools.\
                               checkstyle.checks.design.visibilitymodifier.inputs.InetSocketAddress
ignoreAnnotationCanonicalNames = (default)com.google.common.annotations.VisibleForTesting, \
                                 org.junit.ClassRule, org.junit.Rule


*/

package com.puppycrawl.tools.checkstyle.checks.design.visibilitymodifier;

import java.net.InetSocketAddress;

import com.puppycrawl.tools.checkstyle.checks.design.visibilitymodifier.inputs.VisibilityModifierGregorianCalendar;

public final class InputVisibilityModifierImmutableSameTypeName
{
    public final java.util.GregorianCalendar calendar = null;
    // violation above 'Variable 'calendar' must be private and have accessor methods.'
    public final VisibilityModifierGregorianCalendar calendar2 = null;
    public final VisibilityModifierGregorianCalendar calendar3 = null;
    public final InetSocketAddress address = null;
    // violation above 'Variable 'address' must be private and have accessor methods.'
    public final InetSocketAddress socketAddress = null;
    // violation above 'Variable 'socketAddress' must be private and have accessor methods.'
}
