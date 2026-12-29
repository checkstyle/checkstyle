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

package org.checkstyle.suppressionxpathfilter.javadoc;

import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocRegexpCheck.MSG_JAVADOC_REGEXP;

import java.util.List;

import org.checkstyle.suppressionxpathfilter.AbstractXpathTestSupport;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocRegexpCheck;

public class XpathRegressionJavadocRegexpTest extends AbstractXpathTestSupport {

    @Override
    protected String getCheckName() {
        return JavadocRegexpCheck.class.getSimpleName();
    }

    @Override
    public String getPackageLocation() {
        return "org/checkstyle/suppressionxpathfilter/javadoc/javadocregexp";
    }

    @Test
    public void testClass() throws Exception {
        final String[] expectedViolation = {
            "13:1: " + getCheckMessage(JavadocRegexpCheck.class,
                    MSG_JAVADOC_REGEXP, "forbidden"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocRegexpClass']]\
                /MODIFIERS\
                /BLOCK_COMMENT_BEGIN[./COMMENT_CONTENT[@text='* Some forbidden text. ']]\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocRegexpClass.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testMethod() throws Exception {
        final String[] expectedViolation = {
            "19:5: " + getCheckMessage(JavadocRegexpCheck.class,
                    MSG_JAVADOC_REGEXP, "forbidden"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocRegexpMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]/TYPE\
                /BLOCK_COMMENT_BEGIN[./COMMENT_CONTENT[@text='* Some forbidden text. ']]\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocRegexpMethod.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testField() throws Exception {
        final String[] expectedViolation = {
            "15:5: " + getCheckMessage(JavadocRegexpCheck.class,
                    MSG_JAVADOC_REGEXP, "forbidden"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocRegexpField']]\
                /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='field']]/MODIFIERS\
                /BLOCK_COMMENT_BEGIN[./COMMENT_CONTENT[@text='* Some forbidden text. ']]\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocRegexpField.java"),
                expectedXpathQueries,
                expectedViolation);
    }

}
