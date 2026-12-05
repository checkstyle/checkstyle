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

package com.puppycrawl.tools.checkstyle.checks.imports;

import static com.google.common.truth.Truth.assertWithMessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PkgImportControlTest {

    private final PkgImportControl icRoot = new PkgImportControl(
            "com.example.project", false, MismatchStrategy.DISALLOWED);
    private final PkgImportControl icCommon = new PkgImportControl(icRoot,
            "common", false, MismatchStrategy.DELEGATE_TO_PARENT);
    private final PkgImportControl icUncommon = new PkgImportControl(icRoot,
            "uncommon", true, MismatchStrategy.DELEGATE_TO_PARENT);

    private final PkgImportControl icRootRegexpChild = new PkgImportControl(
            "com.example.project", false, MismatchStrategy.DELEGATE_TO_PARENT);
    private final PkgImportControl icCommonRegexpChild = new PkgImportControl(icRootRegexpChild,
            "common", false, MismatchStrategy.DELEGATE_TO_PARENT);

    private final PkgImportControl icRootRegexpParent = new PkgImportControl(
            "com\\.[^.]+\\.project", true, MismatchStrategy.DELEGATE_TO_PARENT);
    private final PkgImportControl icBootRegexpParen = new PkgImportControl(icRootRegexpParent,
            "bo+t", true, MismatchStrategy.DELEGATE_TO_PARENT);

    @BeforeEach
    public void setUp() {
        icRoot.addChild(icCommon);
        icRoot.addImportRule(
            new PkgImportRule(false, false, "org.springframework", false, false));
        icRoot.addImportRule(
            new PkgImportRule(false, false, "org.hibernate", false, false));
        icRoot.addImportRule(
            new PkgImportRule(true, false, "org.apache.commons", false, false));

        icRootRegexpChild.addChild(icCommonRegexpChild);
        icRootRegexpChild.addImportRule(
            new PkgImportRule(false, false, ".*\\.(spring|checker)framework", false, true));
        icRootRegexpChild.addImportRule(
            new PkgImportRule(false, false, "org\\.hibernate", false, true));
        icRootRegexpChild.addImportRule(
            new PkgImportRule(true, false, "org\\.(apache|test)\\.commons", false, true));

        icCommon.addImportRule(
            new PkgImportRule(true, false, "org.hibernate", false, false));

        icCommonRegexpChild.addImportRule(
            new PkgImportRule(true, false, "org\\.h.*", false, true));

        icRootRegexpParent.addChild(icBootRegexpParen);
    }

    private static void assertAccess(PkgImportControl control, String forPkg, String forClass,
            String forImport, AccessResult expected) {
        assertWithMessage("Unexpected access result for %s", forImport)
            .that(control.checkAccess(forPkg, forClass, forImport))
            .isEqualTo(expected);
    }

    /**
     * Verifies that a dot in a package name matches only a dot. A verify method is not used, as the
     * import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testDotMetaCharacter() {
        assertWithMessage("Unexpected response")
            .that(icUncommon.locateFinest("com-example.project.uncommon.regexp", "MyClass"))
            .isNull();
    }

    /**
     * Verifies how the finest matching control is found. A verify method is not used, as the import
     * control tree is built directly and no check runs over a file.
     */
    @Test
    public void testLocateFinest() {
        assertWithMessage("Unexpected response")
            .that(icRoot.locateFinest("com.example.project.domain", "MyClass"))
            .isEqualTo(icRoot);
        assertWithMessage("Unexpected response")
            .that(icRoot.locateFinest("com.example.project.common.api", "MyClass"))
            .isEqualTo(icCommon);
        assertWithMessage("Unexpected response")
            .that(icRoot.locateFinest("com", "MyClass"))
            .isNull();
    }

    /**
     * Verifies that package names match only at package boundaries. A verify method is not used, as
     * the import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testEnsureTrailingDot() {
        assertWithMessage("Unexpected response")
            .that(icRoot.locateFinest("com.example.projects", "MyClass"))
            .isNull();
        assertWithMessage("Unexpected response")
            .that(icRoot.locateFinest("com.example.project/common.api", "MyClass"))
            .isNull();
    }

    /**
     * Verifies the access results of the import control tree. A verify method is not used, as the
     * import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testCheckAccess() {
        assertAccess(icCommon, "com.example.project.common", "MyClass",
                "org.springframework.something", AccessResult.DISALLOWED);
        assertAccess(icCommon, "com.example.project.common", "MyClass",
                "org.apache.commons.something", AccessResult.ALLOWED);
        assertAccess(icCommon, "com.example.project.common", "MyClass",
                "org.apache.commons", AccessResult.DISALLOWED);
        assertAccess(icCommon, "com.example.project.common", "MyClass",
                "org.hibernate.something", AccessResult.ALLOWED);
        assertAccess(icCommon, "com.example.project.common", "MyClass",
                "com.invalid.something", AccessResult.DISALLOWED);
        assertAccess(icRoot, "com.example.project", "MyClass",
                "org.hibernate.something", AccessResult.DISALLOWED);
    }

    /**
     * Verifies that no control is found for an unknown package. A verify method is not used, as the
     * import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testUnknownPkg() {
        assertWithMessage("Unexpected response")
            .that(icRoot.locateFinest("net.another", "MyClass"))
            .isNull();
    }

    /**
     * Verifies how the finest control is found with a regular expression child. A verify method is
     * not used, as the import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpChildLocateFinest() {
        assertWithMessage("Unexpected response")
            .that(icRootRegexpChild.locateFinest("com.example.project.domain", "MyClass"))
            .isEqualTo(icRootRegexpChild);
        assertWithMessage("Unexpected response")
            .that(icRootRegexpChild.locateFinest("com.example.project.common.api", "MyClass"))
            .isEqualTo(icCommonRegexpChild);
        assertWithMessage("Unexpected response")
            .that(icRootRegexpChild.locateFinest("com", "MyClass"))
            .isNull();
    }

    /**
     * Verifies the access results of a tree with a regular expression child. A verify method is not
     * used, as the import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpChildCheckAccess() {
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "org.springframework.something", AccessResult.DISALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "org.checkerframework.something", AccessResult.DISALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "de.springframework.something", AccessResult.DISALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "de.checkerframework.something", AccessResult.DISALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "org.apache.commons.something", AccessResult.ALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "org.test.commons.something", AccessResult.ALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "org.apache.commons", AccessResult.DISALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "org.test.commons", AccessResult.DISALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "org.hibernate.something", AccessResult.ALLOWED);
        assertAccess(icCommonRegexpChild, "com.example.project.common", "MyClass",
                "com.invalid.something", AccessResult.DISALLOWED);
        assertAccess(icRootRegexpChild, "com.example.project", "MyClass",
                "org.hibernate.something", AccessResult.DISALLOWED);
    }

    /**
     * Verifies that no control is found for an unknown package with a regular expression child. A
     * verify method is not used, as the import control tree is built directly and no check runs
     * over a file.
     */
    @Test
    public void testRegExpChildUnknownPkg() {
        assertWithMessage("Unexpected response")
            .that(icRootRegexpChild.locateFinest("net.another", "MyClass"))
            .isNull();
    }

    /**
     * Verifies that a regular expression in the root package is applied. A verify method is not
     * used, as the import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpParentInRootIsConsidered() {
        assertWithMessage("Package should not be null")
            .that(icRootRegexpParent.locateFinest("com", "MyClass"))
            .isNull();
        assertWithMessage("Package should not be null")
            .that(icRootRegexpParent.locateFinest("com/test/project", "MyClass"))
            .isNull();
        assertWithMessage("Package should not be null")
            .that(icRootRegexpParent.locateFinest("com.test.test.project", "MyClass"))
            .isNull();
        assertWithMessage("Invalid package")
            .that(icRootRegexpParent.locateFinest("com.test.project.domain", "MyClass"))
            .isEqualTo(icRootRegexpParent);
        assertWithMessage("Invalid package")
            .that(icRootRegexpParent.locateFinest("com.example.project.domain", "MyClass"))
            .isEqualTo(icRootRegexpParent);
    }

    /**
     * Verifies that a regular expression in a subpackage is applied. A verify method is not used,
     * as the import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpParentInSubpackageIsConsidered() {
        assertWithMessage("Invalid package")
            .that(icRootRegexpParent
                .locateFinest("com.example.project.boot.api", "MyClass"))
            .isEqualTo(icBootRegexpParen);
        assertWithMessage("Invalid package")
            .that(icRootRegexpParent
                .locateFinest("com.example.project.bot.api", "MyClass"))
            .isEqualTo(icBootRegexpParen);
    }

    /**
     * Verifies that a parent pattern matches only at package boundaries. A verify method is not
     * used, as the import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpParentEnsureTrailingDot() {
        assertWithMessage("Invalid package")
            .that(icRootRegexpParent.locateFinest("com.example.projects", "MyClass"))
            .isNull();
        assertWithMessage("Invalid package")
            .that(icRootRegexpParent.locateFinest("com.example.project/common.api", "MyClass"))
            .isNull();
    }

    /**
     * Verifies a parent pattern with ungrouped alternatives. A verify method is not used, as the
     * import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpParentAlternationInParentIsHandledCorrectly() {
        // the regular expression has to be adjusted to (com\.foo|com\.bar)
        final PkgImportControl root = new PkgImportControl("com\\.foo|com\\.bar", true,
                MismatchStrategy.DISALLOWED);
        final PkgImportControl common = new PkgImportControl(root, "common", false,
                MismatchStrategy.DELEGATE_TO_PARENT);
        root.addChild(common);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.foo", "MyClass"))
            .isEqualTo(root);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.foo.common", "MyClass"))
            .isEqualTo(common);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.bar", "MyClass"))
            .isEqualTo(root);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.bar.common", "MyClass"))
            .isEqualTo(common);
    }

    /**
     * Verifies a parent pattern with grouped alternatives. A verify method is not used, as the
     * import control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpParentAlternationInParentIfUserCaresForIt() {
        // the regular expression has to be adjusted to (com\.foo|com\.bar)
        final PkgImportControl root = new PkgImportControl("(com\\.foo|com\\.bar)", true,
                MismatchStrategy.DISALLOWED);
        final PkgImportControl common = new PkgImportControl(root, "common", false,
                MismatchStrategy.DELEGATE_TO_PARENT);
        root.addChild(common);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.foo", "MyClass"))
            .isEqualTo(root);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.foo.common", "MyClass"))
            .isEqualTo(common);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.bar", "MyClass"))
            .isEqualTo(root);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("com.bar.common", "MyClass"))
            .isEqualTo(common);
    }

    /**
     * Verifies a subpackage pattern with alternatives. A verify method is not used, as the import
     * control tree is built directly and no check runs over a file.
     */
    @Test
    public void testRegExpParentAlternationInSubpackageIsHandledCorrectly() {
        final PkgImportControl root = new PkgImportControl("org.somewhere", false,
                MismatchStrategy.DISALLOWED);
        // the regular expression has to be adjusted to (foo|bar)
        final PkgImportControl subpackages = new PkgImportControl(root, "foo|bar", true,
                MismatchStrategy.DELEGATE_TO_PARENT);
        root.addChild(subpackages);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("org.somewhere", "MyClass"))
            .isEqualTo(root);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("org.somewhere.foo", "MyClass"))
            .isEqualTo(subpackages);
        assertWithMessage("Invalid package")
            .that(root.locateFinest("org.somewhere.bar", "MyClass"))
            .isEqualTo(subpackages);
    }

    /**
     * Verifies that no control is found for an unknown package with a regular expression parent. A
     * verify method is not used, as the import control tree is built directly and no check runs
     * over a file.
     */
    @Test
    public void testRegExpParentUnknownPkg() {
        assertWithMessage("Package should not be null")
            .that(icRootRegexpParent.locateFinest("net.another", "MyClass"))
            .isNull();
    }

}
