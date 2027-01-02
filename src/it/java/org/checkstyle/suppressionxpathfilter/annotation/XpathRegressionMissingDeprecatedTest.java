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

package org.checkstyle.suppressionxpathfilter.annotation;

import static com.puppycrawl.tools.checkstyle.checks.annotation.MissingDeprecatedCheck.MSG_KEY_ANNOTATION_MISSING_DEPRECATED;

import java.util.List;

import org.checkstyle.suppressionxpathfilter.AbstractXpathTestSupport;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.checks.annotation.MissingDeprecatedCheck;

public class XpathRegressionMissingDeprecatedTest extends AbstractXpathTestSupport {

    @Override
    protected String getCheckName() {
        return MissingDeprecatedCheck.class.getSimpleName();
    }

    @Override
    public String getPackageLocation() {
        return "org/checkstyle/suppressionxpathfilter/annotation/missingdeprecated";
    }

    @Test
    public void testClass() throws Exception {
        final String[] expectedViolation = {
            "15:1: " + getCheckMessage(MissingDeprecatedCheck.class,
                    MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedClass']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedClass']]\
                /MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedClass']]\
                /MODIFIERS/LITERAL_PUBLIC\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathMissingDeprecatedClass.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testMethod() throws Exception {
        final String[] expectedViolation = {
            "16:5: " + getCheckMessage(MissingDeprecatedCheck.class,
                    MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]/MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]/MODIFIERS\
                /ANNOTATION[./IDENT[@text='Deprecated']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedMethod']]\
                /OBJBLOCK/METHOD_DEF[./IDENT[@text='test']]/MODIFIERS\
                /ANNOTATION[./IDENT[@text='Deprecated']]/AT\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathMissingDeprecatedMethod.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testField() throws Exception {
        final String[] expectedViolation = {
            "17:5: " + getCheckMessage(MissingDeprecatedCheck.class,
                    MSG_KEY_ANNOTATION_MISSING_DEPRECATED),
        };

        final List<String> expectedXpathQueries = List.of(
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedField']]\
                /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='value']]\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedField']]\
                /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='value']]/MODIFIERS\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedField']]\
                /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='value']]/TYPE\
                """,
                """
                /COMPILATION_UNIT/CLASS_DEF\
                [./IDENT[@text='InputXpathMissingDeprecatedField']]\
                /OBJBLOCK/VARIABLE_DEF[./IDENT[@text='value']]/TYPE/LITERAL_INT\
                """);

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathMissingDeprecatedField.java"),
                expectedXpathQueries,
                expectedViolation);
    }

}
