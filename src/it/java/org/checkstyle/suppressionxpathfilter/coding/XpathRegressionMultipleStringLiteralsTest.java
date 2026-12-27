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

package org.checkstyle.suppressionxpathfilter.coding;

import static com.puppycrawl.tools.checkstyle.checks.coding.MultipleStringLiteralsCheck.MSG_KEY;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.checkstyle.suppressionxpathfilter.AbstractXpathTestSupport;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.checks.coding.MultipleStringLiteralsCheck;

public class XpathRegressionMultipleStringLiteralsTest extends AbstractXpathTestSupport {

    @Override
    protected String getCheckName() {

        return MultipleStringLiteralsCheck.class.getSimpleName();
    }

    @Override
    public String getPackageLocation() {
        return "org/checkstyle/suppressionxpathfilter/coding/multiplestringliterals";
    }

    @Test
    public void testDefault() throws Exception {
        final String fileToProcess =
                getPath("InputXpathMultipleStringLiteralsDefault.java");

        final String[] expectedViolations = {
            "14:16: " + getCheckMessage(MultipleStringLiteralsCheck.class,
                    MSG_KEY, "\"StringContents\"", 2),
        };

        final List<String> expectedXpathQueries = Arrays.asList(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMultipleStringLiteralsDefault']]\
                /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='a']]\
                /ASSIGN/EXPR[./STRING_LITERAL[@text='StringContents']]\
                """,
                 """
                 /COMPILATION_UNIT/CLASS_DEF\
                 [./IDENT[@text='InputXpathMultipleStringLiteralsDefault']]\
                 /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='a']]\
                 /ASSIGN/EXPR/STRING_LITERAL[@text='StringContents']\
                 """
        );

        verifyXpathWithInlineConfigParser(fileToProcess, expectedXpathQueries, expectedViolations);
    }

    @Test
    public void testAllowDuplicates() throws Exception {
        final String fileToProcess =
                getPath("InputXpathMultipleStringLiteralsAllowDuplicates.java");

        final String[] expectedViolations = {
            "18:19: " + getCheckMessage(MultipleStringLiteralsCheck.class,
                    MSG_KEY, "\", \"", 3),
        };

        final List<String> expectedXpathQueries = Collections.singletonList(
                """
                /COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputXpathMultipleStringLiteralsAllowDuplicates']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='myTest']]/SLIST/VARIABLE_DEF\
                [./IDENT[@text='a5']]/ASSIGN/EXPR/PLUS[./STRING_LITERAL[@text=', ']]\
                /PLUS/STRING_LITERAL[@text=', ']\
                """
        );

        verifyXpathWithInlineConfigParser(fileToProcess, expectedXpathQueries, expectedViolations);
    }

    @Test
    public void testIgnoreRegexp() throws Exception {
        final String fileToProcess =
                getPath("InputXpathMultipleStringLiteralsIgnoreRegexp.java");

        final String[] expectedViolations = {
            "17:19: " + getCheckMessage(MultipleStringLiteralsCheck.class,
                    MSG_KEY, "\"DoubleString\"", 2),
        };

        final List<String> expectedXpathQueries = Collections.singletonList(
                """
                /COMPILATION_UNIT/CLASS_DEF[./IDENT\
                [@text='InputXpathMultipleStringLiteralsIgnoreRegexp']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='myTest']]/SLIST/VARIABLE_DEF\
                [./IDENT[@text='a3']]/ASSIGN/EXPR/PLUS/STRING_LITERAL[@text='DoubleString']\
                """
        );

        verifyXpathWithInlineConfigParser(fileToProcess, expectedXpathQueries, expectedViolations);
    }

    @Test
    public void testIgnoreOccurrenceContext() throws Exception {
        final String fileToProcess =
                getPath("InputXpathMultipleStringLiteralsIgnoreOccurrenceContext.java");

        final String[] expectedViolations = {
            "15:17: " + getCheckMessage(MultipleStringLiteralsCheck.class,
                    MSG_KEY, "\"unchecked\"", 3),
        };

        final List<String> expectedXpathQueries = Arrays.asList(
               """
               /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text=\
               'InputXpathMultipleStringLiteralsIgnoreOccurrenceContext']]\
               /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='a1']]\
               /ASSIGN/EXPR[./STRING_LITERAL[@text='unchecked']]\
               """,
               """
               /COMPILATION_UNIT/CLASS_DEF[./IDENT[@text=\
               'InputXpathMultipleStringLiteralsIgnoreOccurrenceContext']]\
               /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='a1']]\
               /ASSIGN/EXPR/STRING_LITERAL[@text='unchecked']\
               """
        );

        verifyXpathWithInlineConfigParser(fileToProcess, expectedXpathQueries, expectedViolations);
    }

}
