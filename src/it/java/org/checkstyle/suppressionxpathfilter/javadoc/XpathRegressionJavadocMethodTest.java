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

import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_EXPECTED_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_INVALID_INHERIT_DOC;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_RETURN_EXPECTED;

import java.util.Collections;
import java.util.List;

import org.checkstyle.suppressionxpathfilter.AbstractXpathTestSupport;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck;

public class XpathRegressionJavadocMethodTest extends AbstractXpathTestSupport {

    private final String checkName = JavadocMethodCheck.class.getSimpleName();

    @Override
    protected String getCheckName() {
        return checkName;
    }

    @Override
    public String getPackageLocation() {
        return "org/checkstyle/suppressionxpathfilter/javadoc/javadocmethod";
    }

    @Test
    public void testOne() throws Exception {
        final String[] expectedViolation = {
            "28:5: " + getCheckMessage(JavadocMethodCheck.class, MSG_INVALID_INHERIT_DOC),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodOne']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='uninheritableMethod']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodOne']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='uninheritableMethod']]/MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodOne']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='uninheritableMethod']]/MODIFIERS\
                /LITERAL_PRIVATE\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocMethodOne.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testTwo() throws Exception {
        final String[] expectedViolation = {
            "27:31: " + getCheckMessage(JavadocMethodCheck.class, MSG_EXPECTED_TAG,
                    "@param", "x"),
        };

        final List<String> expectedXpathQueries = Collections.singletonList(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodTwo']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='checkParam']]/PARAMETERS\
                /PARAMETER_DEF/IDENT[@text='x']\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocMethodTwo.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testThree() throws Exception {
        final String[] expectedViolation = {
            "28:13: " + getCheckMessage(JavadocMethodCheck.class, MSG_EXPECTED_TAG,
                    "@param", "<T>"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodThree']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='checkTypeParam']]/TYPE_PARAMETERS\
                /TYPE_PARAMETER[./IDENT[@text='T']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodThree']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='checkTypeParam']]/TYPE_PARAMETERS\
                /TYPE_PARAMETER/IDENT[@text='T']\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocMethodThree.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testFour() throws Exception {
        final String[] expectedViolation = {
            "26:30: " + getCheckMessage(JavadocMethodCheck.class, MSG_EXPECTED_TAG,
                    "@throws", "Exception"),
        };

        final List<String> expectedXpathQueries = Collections.singletonList(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodFour']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='foo']]\
                /LITERAL_THROWS/IDENT[@text='Exception']\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocMethodFour.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testFive() throws Exception {
        final String[] expectedViolation = {
            "27:19: " + getCheckMessage(JavadocMethodCheck.class, MSG_EXPECTED_TAG,
                    "@throws", "org.apache.tools.ant.BuildException"),
        };

        final List<String> expectedXpathQueries = Collections.singletonList(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodFive']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='bar']]/SLIST\
                /LITERAL_THROW/EXPR/LITERAL_NEW\
                /DOT[./IDENT[@text='BuildException']]\
                /DOT[./IDENT[@text='ant']]\
                /DOT[./IDENT[@text='tools']]\
                /DOT/IDENT[@text='org']\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocMethodFive.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testReturn() throws Exception {
        final String[] expectedViolation = {
            "22:5: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodReturn']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='checkReturn']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodReturn']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='checkReturn']]/MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodReturn']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='checkReturn']]/MODIFIERS/LITERAL_PUBLIC\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocMethodReturn.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testCompactConstructor() throws Exception {
        final String[] expectedViolation = {
            "23:9: " + getCheckMessage(JavadocMethodCheck.class, MSG_EXPECTED_TAG,
                    "@param", "x"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodCompactConstructor']]\
                /OBJBLOCK/RECORD_DEF[./IDENT[@text='Point']]\
                /OBJBLOCK/COMPACT_CTOR_DEF[./IDENT[@text='Point']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodCompactConstructor']]\
                /OBJBLOCK/RECORD_DEF[./IDENT[@text='Point']]\
                /OBJBLOCK/COMPACT_CTOR_DEF[./IDENT[@text='Point']]/MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathJavadocMethodCompactConstructor']]\
                /OBJBLOCK/RECORD_DEF[./IDENT[@text='Point']]\
                /OBJBLOCK/COMPACT_CTOR_DEF/IDENT[@text='Point']\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathJavadocMethodCompactConstructor.java"),
                expectedXpathQueries,
                expectedViolation);
    }

}
