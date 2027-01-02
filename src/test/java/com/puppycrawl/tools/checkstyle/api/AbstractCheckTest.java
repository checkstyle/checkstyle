///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2027 the original author or authors.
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

import java.io.File;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class AbstractCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/api/abstractcheck";
    }

    @Test
    public void testGetAcceptable() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(DummyAbstractCheck.class);
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testCommentNodes() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(DummyAbstractCheck.class);
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testTokenNames() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(DummyAbstractCheck.class);
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testVisitToken() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(VisitCounterCheck.class);
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testGetLine() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(DummyAbstractCheck.class);
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testGetLineCodePoints() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(DummyAbstractCheck.class);
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testGetTabWidth() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(DummyAbstractCheck.class);
        checkConfig.addProperty("tabWidth", "4");
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testFileContents() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(DummyAbstractCheck.class);
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testClearViolations() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(ViolationAstCheck.class);
        final String[] expected = {
            "6:1: Violation.",
        };
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"), expected);
    }

    @Test
    public void testLineColumnLog() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(ViolationAstCheck.class);
        final String[] expected = {
            "6:1: Violation.",
        };
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"), expected);
    }

    @Test
    public void testAstLog() throws Exception {
        final DefaultConfiguration checkConfig = createModuleConfig(ViolationAstCheck.class);
        final String[] expected = {
            "6:1: Violation.",
        };
        verify(checkConfig, getPath("InputAbstractCheckTestFileContents.java"), expected);
    }

    @Test
    public void testCheck() throws Exception {
        final String[] expected = {
            "6:1: Violation.",
        };
        verifyWithInlineConfigParser(getPath("InputAbstractCheckTestFileContents.java"), expected);
    }

    /**
     * S2384 - Mutable members should not be stored or returned directly.
     * Sonarqube rule is valid, a pure unit test is required as this condition can't be recreated in
     * a test with checks and input file as none of the checks try to modify the tokens.
     */
    @Test
    public void testTokensAreUnmodifiable() {
        final DummyAbstractCheck check = new DummyAbstractCheck();
        final Set<String> tokenNameSet = check.getTokenNames();
        final Exception ex = getExpectedThrowable(UnsupportedOperationException.class,
                () -> tokenNameSet.add(""));
        assertWithMessage("Exception class is not expected")
                .that(ex.getClass())
                .isEqualTo(UnsupportedOperationException.class);
    }

    public static final class DummyAbstractCheck extends AbstractCheck {

        private static final int[] DUMMY_ARRAY = {6};

        @Override
        public int[] getDefaultTokens() {
            return Arrays.copyOf(DUMMY_ARRAY, 1);
        }

        @Override
        public int[] getAcceptableTokens() {
            return Arrays.copyOf(DUMMY_ARRAY, 1);
        }

        @Override
        public int[] getRequiredTokens() {
            return Arrays.copyOf(DUMMY_ARRAY, 1);
        }

        @Override
        protected Map<String, String> getCustomMessages() {
            final Map<String, String> messages = new HashMap<>();
            messages.put("key", "value");
            return messages;
        }

    }

    public static final class VisitCounterCheck extends AbstractCheck {

        private int count;

        @Override
        public int[] getDefaultTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public int[] getAcceptableTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public int[] getRequiredTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public void visitToken(DetailAST ast) {
            super.visitToken(ast);
            count++;
        }

    }

    public static class ViolationCheck extends AbstractCheck {

        private static final String MSG_KEY = "Violation.";

        @Override
        public int[] getDefaultTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public int[] getAcceptableTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public int[] getRequiredTokens() {
            return CommonUtil.EMPTY_INT_ARRAY;
        }

        @Override
        public void visitToken(DetailAST ast) {
            log(1, 5, MSG_KEY);
            log(1, MSG_KEY);
        }

    }

    public static class ViolationAstCheck extends AbstractCheck {

        private static final String MSG_KEY = "Violation.";

        @Override
        public int[] getDefaultTokens() {
            return getRequiredTokens();
        }

        @Override
        public int[] getAcceptableTokens() {
            return getRequiredTokens();
        }

        @Override
        public int[] getRequiredTokens() {
            return new int[] {
                TokenTypes.PACKAGE_DEF,
            };
        }

        @Override
        public void visitToken(DetailAST ast) {
            log(ast, MSG_KEY);
        }

    }

}
