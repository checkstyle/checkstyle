///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle.api;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.DefaultLocale;

/**
 * Test cases for {@link Scope} enumeration.
 */
public class ScopeTest {

    /**
     * Verifies {@code valueOf} of the {@code Scope} enum. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testScopeValueOf() {
        final Scope scope = Scope.valueOf("PRIVATE");
        assertWithMessage("Invalid scope")
            .that(scope)
            .isEqualTo(Scope.PRIVATE);
    }

    /**
     * Verifies the lookup, name and errors of a scope. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     */
    @Test
    public void testMisc() {
        final Scope scope = Scope.getInstance("public");
        assertWithMessage("Scope must not be null")
            .that(scope)
            .isNotNull();
        assertWithMessage("Invalid scope toString")
            .that(scope.toString())
            .isEqualTo("public");
        assertWithMessage("Invalid scope name")
            .that(scope.getName())
            .isEqualTo("public");

        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    Scope.getInstance("unknown");
                }, "exception expected");
        assertWithMessage("Invalid error message")
                .that(exc.getMessage())
                .isEqualTo("No enum constant com.puppycrawl.tools.checkstyle.api.Scope.UNKNOWN");
    }

    /**
     * Verifies that scope names are read in mixed case with spaces. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     */
    @Test
    public void testMixedCaseSpaces() {
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("nOtHiNg "))
            .isEqualTo(Scope.NOTHING);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance(" pUbLiC"))
            .isEqualTo(Scope.PUBLIC);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance(" ProteCted"))
            .isEqualTo(Scope.PROTECTED);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("    PackAge "))
            .isEqualTo(Scope.PACKAGE);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("pRiVaTe   "))
            .isEqualTo(Scope.PRIVATE);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("AnonInner"))
            .isEqualTo(Scope.ANONINNER);
    }

    /**
     * Verifies scope names in mixed case with another default locale. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     */
    @DefaultLocale(language = "tr", country = "TR")
    @Test
    public void testMixedCaseSpacesWithDifferentLocale() {
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("nOtHiNg "))
            .isEqualTo(Scope.NOTHING);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance(" pUbLiC"))
            .isEqualTo(Scope.PUBLIC);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance(" ProteCted"))
            .isEqualTo(Scope.PROTECTED);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("    PackAge "))
            .isEqualTo(Scope.PACKAGE);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("pRiVaTe   "))
            .isEqualTo(Scope.PRIVATE);
        assertWithMessage("Invalid scope")
            .that(Scope.getInstance("AnonInner"))
            .isEqualTo(Scope.ANONINNER);
    }

    /**
     * Verifies which scopes are inside the anonymous inner scope. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     */
    @Test
    public void testIsInAnonInner() {
        assertWithMessage("Invalid subscope")
                .that(Scope.NOTHING.isIn(Scope.ANONINNER))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PUBLIC.isIn(Scope.ANONINNER))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PROTECTED.isIn(Scope.ANONINNER))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PACKAGE.isIn(Scope.ANONINNER))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PRIVATE.isIn(Scope.ANONINNER))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.ANONINNER.isIn(Scope.ANONINNER))
                .isTrue();
    }

    /**
     * Verifies which scopes are inside the private scope. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testIsInPrivate() {
        assertWithMessage("Invalid subscope")
                .that(Scope.NOTHING.isIn(Scope.PRIVATE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PUBLIC.isIn(Scope.PRIVATE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PROTECTED.isIn(Scope.PRIVATE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PACKAGE.isIn(Scope.PRIVATE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PRIVATE.isIn(Scope.PRIVATE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.ANONINNER.isIn(Scope.PRIVATE))
                .isFalse();
    }

    /**
     * Verifies which scopes are inside the package scope. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testIsInPackage() {
        assertWithMessage("Invalid subscope")
                .that(Scope.NOTHING.isIn(Scope.PACKAGE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PUBLIC.isIn(Scope.PACKAGE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PROTECTED.isIn(Scope.PACKAGE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PACKAGE.isIn(Scope.PACKAGE))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PRIVATE.isIn(Scope.PACKAGE))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.ANONINNER.isIn(Scope.PACKAGE))
                .isFalse();
    }

    /**
     * Verifies which scopes are inside the protected scope. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testIsInProtected() {
        assertWithMessage("Invalid subscope")
                .that(Scope.NOTHING.isIn(Scope.PROTECTED))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PUBLIC.isIn(Scope.PROTECTED))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PROTECTED.isIn(Scope.PROTECTED))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PACKAGE.isIn(Scope.PROTECTED))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.PRIVATE.isIn(Scope.PROTECTED))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.ANONINNER.isIn(Scope.PROTECTED))
                .isFalse();
    }

    /**
     * Verifies which scopes are inside the public scope. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testIsInPublic() {
        assertWithMessage("Invalid subscope")
                .that(Scope.NOTHING.isIn(Scope.PUBLIC))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PUBLIC.isIn(Scope.PUBLIC))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PROTECTED.isIn(Scope.PUBLIC))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.PACKAGE.isIn(Scope.PUBLIC))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.PRIVATE.isIn(Scope.PUBLIC))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.ANONINNER.isIn(Scope.PUBLIC))
                .isFalse();
    }

    /**
     * Verifies which scopes are inside the nothing scope. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testIsInNothing() {
        assertWithMessage("Invalid subscope")
                .that(Scope.NOTHING.isIn(Scope.NOTHING))
                .isTrue();
        assertWithMessage("Invalid subscope")
                .that(Scope.PUBLIC.isIn(Scope.NOTHING))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.PROTECTED.isIn(Scope.NOTHING))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.PACKAGE.isIn(Scope.NOTHING))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.PRIVATE.isIn(Scope.NOTHING))
                .isFalse();
        assertWithMessage("Invalid subscope")
                .that(Scope.ANONINNER.isIn(Scope.NOTHING))
                .isFalse();
    }

}
