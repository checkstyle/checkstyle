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

package com.puppycrawl.tools.checkstyle.checks.metrics;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.metrics.ClassDataAbstractionCouplingCheck.MSG_KEY;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import org.antlr.v4.runtime.CommonToken;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class ClassDataAbstractionCouplingCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/metrics/classdataabstractioncoupling";
    }

    /**
     * Verifies the token arrays of the check directly. A verify method is not used, as an input
     * file can only show the tokens that produce violations, not the full lists the check declares.
     */
    @Test
    public void testTokens() {
        final ClassDataAbstractionCouplingCheck check = new ClassDataAbstractionCouplingCheck();
        assertWithMessage("Required tokens should not be null")
            .that(check.getRequiredTokens())
            .isNotNull();
        assertWithMessage("Acceptable tokens should not be null")
            .that(check.getAcceptableTokens())
            .isNotNull();
        assertWithMessage("Invalid default tokens")
            .that(check.getAcceptableTokens())
            .isEqualTo(check.getDefaultTokens());
        assertWithMessage("Invalid acceptable tokens")
            .that(check.getRequiredTokens())
            .isEqualTo(check.getDefaultTokens());
    }

    @Test
    public void test() throws Exception {

        final String[] expected = {
            "17:1: " + getCheckMessage(MSG_KEY, 4, 0, "[AnotherInnerClass, HashMap, HashSet, int]"),
            "19:5: " + getCheckMessage(MSG_KEY, 1, 0, "[ArrayList]"),
            "39:1: " + getCheckMessage(MSG_KEY, 2, 0, "[HashMap, HashSet]"),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCoupling.java"), expected);
    }

    @Test
    public void testExcludedPackageDirectPackages() throws Exception {
        final String[] expected = {
            "29:1: " + getCheckMessage(MSG_KEY, 1, 0, "[StrTokenizer]"),
            "33:5: " + getCheckMessage(MSG_KEY, 1, 0, "[BasicThreadFactory.Builder]"),
            "40:1: " + getCheckMessage(MSG_KEY, 1, 0, "[BasicThreadFactory.Builder]"),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCouplingExcludedPackagesDirectPackages.java"),
                expected);
    }

    @Test
    public void testExcludedPackageCommonPackages() throws Exception {
        final String[] expected = {
            "29:1: " + getCheckMessage(MSG_KEY, 2, 0, "[ImmutablePair, StrTokenizer]"),
            "33:5: " + getCheckMessage(MSG_KEY, 2, 0, "[BasicThreadFactory.Builder, MutablePair]"),
            "40:1: " + getCheckMessage(MSG_KEY, 1, 0, "[BasicThreadFactory.Builder]"),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCouplingExcludedPackagesCommonPackage.java"),
                expected);
    }

    /**
     * Verifies that an excluded package ending with a dot fails the configuration. A verify method
     * is not used, as the checker cannot be created for any file.
     */
    @Test
    public void testExcludedPackageWithEndingDot() {
        final DefaultConfiguration checkConfig =
            createModuleConfig(ClassDataAbstractionCouplingCheck.class);

        checkConfig.addProperty("max", "0");
        checkConfig.addProperty("excludedPackages",
            "com.puppycrawl.tools.checkstyle.checks.metrics.inputs.a.");

        final CheckstyleException exc =
                getExpectedThrowable(CheckstyleException.class,
                        () -> createChecker(checkConfig));
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("cannot initialize module com.puppycrawl.tools.checkstyle.TreeWalker");
        assertWithMessage("Invalid exception message")
            .that(exc.getCause().getMessage())
            .isEqualTo("cannot initialize module com.puppycrawl.tools.checkstyle.checks."
                + "metrics.ClassDataAbstractionCouplingCheck");
        assertWithMessage("Invalid exception message,")
            .that(exc.getCause().getCause().getCause().getCause().getMessage())
            .isEqualTo("the following values are not valid identifiers: ["
                + "com.puppycrawl.tools.checkstyle.checks.metrics.inputs.a.]");
    }

    @Test
    public void testExcludedPackageCommonPackagesAllIgnored() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCouplingExcludedPackagesAllIgnored.java"),
                expected);
    }

    @Test
    public void testDefaultConfiguration() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCoupling2.java"), expected);
    }

    /**
     * Verifies that the check rejects a token it does not subscribe to. A verify method is not
     * used, as a parsed file never passes such a token to the check.
     */
    @Test
    public void testWrongToken() {
        final ClassDataAbstractionCouplingCheck classDataAbstractionCouplingCheckObj =
            new ClassDataAbstractionCouplingCheck();
        final DetailAstImpl ast = new DetailAstImpl();
        ast.initialize(new CommonToken(TokenTypes.CTOR_DEF, "ctor"));
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class,
                        () -> classDataAbstractionCouplingCheckObj.visitToken(ast));
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Unknown type: ctor[0x-1]");
    }

    @Test
    public void testRegularExpression() throws Exception {

        final String[] expected = {
            "23:1: " + getCheckMessage(MSG_KEY, 2, 0, "[AnotherInnerClass, int]"),
            "25:5: " + getCheckMessage(MSG_KEY, 1, 0, "[ArrayList]"),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCoupling3.java"), expected);
    }

    @Test
    public void testEmptyRegularExpression() throws Exception {

        final String[] expected = {
            "23:1: " + getCheckMessage(MSG_KEY, 4, 0, "[AnotherInnerClass, HashMap, HashSet, int]"),
            "25:5: " + getCheckMessage(MSG_KEY, 1, 0, "[ArrayList]"),
            "45:1: " + getCheckMessage(MSG_KEY, 2, 0, "[HashMap, HashSet]"),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCoupling4.java"), expected);
    }

    @Test
    public void testClassDataAbstractionCouplingRecords() throws Exception {

        final int maxAbstraction = 1;
        final String[] expected = {
            "32:1: " + getCheckMessage(MSG_KEY, 2, maxAbstraction, "[Date, Time]"),
            "38:1: " + getCheckMessage(MSG_KEY, 2, maxAbstraction, "[Date, Time]"),
            "49:1: " + getCheckMessage(MSG_KEY, 2, maxAbstraction, "[Date, Time]"),
            "58:1: " + getCheckMessage(MSG_KEY, 2, maxAbstraction, "[Date, Time]"),
            "71:5: " + getCheckMessage(MSG_KEY, 3, maxAbstraction, "[Date, Place, Time]"),
        };

        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCouplingRecords.java"),
            expected);
    }

    @Test
    public void testNew() throws Exception {

        final String[] expected = {
            "20:1: " + getCheckMessage(MSG_KEY, 2, 0, "[File, Random]"),
        };
        verifyWithInlineConfigParser(
                getPath("InputClassDataAbstractionCoupling5.java"), expected);
    }

    @Test
    public void testCompactSourceFileDefault() throws Exception {
        final String[] expected = {
            "45:1: " + getCheckMessage(MSG_KEY, 8, 7, "[ArrayDeque, BitSet, Hashtable,"
                + " PriorityQueue, Properties, Random, Stack, Vector]"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputClassDataAbstractionCouplingCompactDefault.java"),
                expected);
    }

    @Test
    public void testCompactSourceFileProperties() throws Exception {
        final String[] expected = {
            "30:1: " + getCheckMessage(MSG_KEY, 2, 1, "[PriorityQueue, Properties]"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath(
                        "compact/InputClassDataAbstractionCouplingCompactProperties.java"),
                expected);
    }

}
