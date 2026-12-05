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

package com.puppycrawl.tools.checkstyle.checks.coding;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class MatchXpathCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/coding/matchxpath";
    }

    @Test
    public void testCheckWithEmptyQuery()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputMatchXpath.java"), expected);
    }

    @Test
    public void testNoStackoverflowError()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithLimitedXpathResources(
                getPath("InputMatchXpathNoStackoverflowError.java"), expected);
    }

    @Test
    public void testCheckWithImplicitEmptyQuery()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputMatchXpath2.java"), expected);
    }

    @Test
    public void testCheckWithMatchingMethodNames()
            throws Exception {
        final String[] expected = {
            "11:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "13:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpath3.java"), expected);
    }

    @Test
    public void testCheckWithNoMatchingMethodName()
            throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputMatchXpath4.java"), expected);
    }

    @Test
    public void testCheckWithSingleLineCommentsStartsWithSpace() throws Exception {
        final String[] expected = {
            "14:25: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "16:27: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathSingleLineComments.java"), expected);
    }

    @Test
    public void testCheckWithBlockComments() throws Exception {
        final String[] expected = {
            "13:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "16:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathBlockComments.java"), expected);
    }

    @Test
    public void testCheckWithMultilineComments() throws Exception {
        final String[] expected = {
            "15:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "22:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathMultilineComments.java"), expected);
    }

    @Test
    public void testCheckWithDoubleBraceInitialization()
            throws Exception {
        final String[] expected = {
            "18:35: Do not use double-brace initialization",
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathDoubleBrace.java"), expected);
    }

    @Test
    public void testImitateIllegalThrowsCheck()
            throws Exception {
        final String[] expected = {
            "13:25: Illegal throws statement",
            "15:25: Illegal throws statement",
            "16:25: Illegal throws statement",
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathIllegalThrows.java"), expected);
    }

    @Test
    public void testImitateExecutableStatementCountCheck()
            throws Exception {
        final String[] expected = {
            "25:5: Executable number of statements exceed threshold",
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathExecutableStatementCount.java"), expected);
    }

    @Test
    public void testForbidPrintStackTrace()
            throws Exception {
        final String[] expected = {
            "18:27: printStackTrace() method calls are forbidden",
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathForbidPrintStackTrace.java"), expected);
    }

    @Test
    public void testForbidParameterizedConstructor()
            throws Exception {
        final String[] expected = {
            "14:5: Parameterized constructors are not allowed",
            "17:5: Parameterized constructors are not allowed",
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathForbidParameterizedConstructor.java"),
                expected);
    }

    @Test
    public void testAvoidInstanceCreationWithoutVar()
            throws Exception {
        final String[] expected = {
            "13:9: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getPath("InputMatchXpathAvoidInstanceCreationWithoutVar.java"),
                expected);
    }

    /**
     * Verifies that an invalid query is rejected by the setter. A verify method is not used, as the
     * setter fails before any file could be processed.
     */
    @Test
    public void testInvalidQuery() {
        final MatchXpathCheck matchXpathCheck = new MatchXpathCheck();

        getExpectedThrowable(IllegalStateException.class,
                () -> matchXpathCheck.setQuery("!@#%^"));
    }

    /**
     * Verifies that a query failing during evaluation stops the check. A verify method is not used,
     * as the check runs on a hand-built tree to reach the evaluation error.
     */
    @Test
    public void testEvaluationException() {
        final MatchXpathCheck matchXpathCheck = new MatchXpathCheck();
        matchXpathCheck.setQuery("count(*) div 0");

        final DetailAstImpl detailAST = new DetailAstImpl();
        detailAST.setType(TokenTypes.CLASS_DEF);
        detailAST.setText("Class Def");
        detailAST.setLineNo(0);
        detailAST.setColumnNo(0);

        getExpectedThrowable(IllegalStateException.class,
                () -> matchXpathCheck.beginTree(detailAST));
    }

    /**
     * Verifies the default tokens of the check directly. A verify method is not used, as an input
     * file can only show the default tokens that produce violations, not the full default list.
     */
    @Test
    public void testGetDefaultTokens() {
        final MatchXpathCheck matchXpathCheck = new MatchXpathCheck();
        assertWithMessage("Expected empty array")
                .that(matchXpathCheck.getDefaultTokens())
                .isEmpty();
    }

    /**
     * Verifies the acceptable tokens of the check directly. A verify method is not used, as an
     * input file can only show the tokens that produce violations, not the full list the check
     * accepts.
     */
    @Test
    public void testGetAcceptableTokens() {
        final MatchXpathCheck matchXpathCheck = new MatchXpathCheck();
        assertWithMessage("Expected empty array")
                .that(matchXpathCheck.getAcceptableTokens())
                .isEmpty();
    }

    /**
     * Verifies the required tokens of the check directly. A verify method is not used, as an input
     * file cannot show which tokens are required rather than configured.
     */
    @Test
    public void testGetRequiredTokens() {
        final MatchXpathCheck matchXpathCheck = new MatchXpathCheck();
        assertWithMessage("Expected empty array")
                .that(matchXpathCheck.getRequiredTokens())
                .isEmpty();
    }

    @Test
    public void testMatchXpathWithFailedEvaluation() {
        final CheckstyleException ex = getExpectedThrowable(CheckstyleException.class,
                () -> verifyWithInlineConfigParser(getPath("InputMatchXpath5.java")));
        assertThat(ex.getCause().getMessage())
                .isEqualTo("Evaluation of Xpath query failed: count(*) div 0");
    }

    @Test
    public void testCompactSourceFileDefault() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputMatchXpathCompactDefault.java"), expected);
    }

    @Test
    public void testCompactSourceFileQuery() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "14:1: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "18:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "23:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
            "31:5: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputMatchXpathCompactQuery.java"), expected);
    }

    @Test
    public void testCompactSourceFileRootQuery() throws Exception {
        final String[] expected = {
            "11:1: " + getCheckMessage(MatchXpathCheck.MSG_KEY),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputMatchXpathCompactRoot.java"), expected);
    }

}
