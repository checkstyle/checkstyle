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

import static com.puppycrawl.tools.checkstyle.checks.javadoc.WriteTagCheck.MSG_MISSING_TAG;

import java.util.List;

import org.checkstyle.suppressionxpathfilter.AbstractXpathTestSupport;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.checks.javadoc.WriteTagCheck;

public class XpathRegressionWriteTagTest extends AbstractXpathTestSupport {

    @Override
    protected String getCheckName() {
        return WriteTagCheck.class.getSimpleName();
    }

    @Override
    public String getPackageLocation() {
        return "org/checkstyle/suppressionxpathfilter/javadoc/writetag";
    }

    @Test
    public void testClass() throws Exception {
        final String[] expectedViolation = {
            "16:1: " + getCheckMessage(WriteTagCheck.class, MSG_MISSING_TAG, "@since"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagClass']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagClass']]\
                /MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagClass']]\
                /MODIFIERS/LITERAL_PUBLIC\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathWriteTagClass.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testMethod() throws Exception {
        final String[] expectedViolation = {
            "18:5: " + getCheckMessage(WriteTagCheck.class, MSG_MISSING_TAG, "@since"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]/MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]/TYPE\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]/TYPE/LITERAL_VOID\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathWriteTagMethod.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testConstructor() throws Exception {
        final String[] expectedViolation = {
            "18:5: " + getCheckMessage(WriteTagCheck.class, MSG_MISSING_TAG, "@since"),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagCtor']]\
                /OBJBLOCK/CTOR_DEF[./IDENT[@text='InputXpathWriteTagCtor']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagCtor']]\
                /OBJBLOCK/CTOR_DEF[./IDENT[@text='InputXpathWriteTagCtor']]/MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathWriteTagCtor']]\
                /OBJBLOCK/CTOR_DEF/IDENT[@text='InputXpathWriteTagCtor']\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathWriteTagCtor.java"),
                expectedXpathQueries,
                expectedViolation);
    }

}
