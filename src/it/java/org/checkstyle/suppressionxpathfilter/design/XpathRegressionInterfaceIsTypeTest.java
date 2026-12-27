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

package org.checkstyle.suppressionxpathfilter.design;

import java.util.List;

import org.checkstyle.suppressionxpathfilter.AbstractXpathTestSupport;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.checks.design.InterfaceIsTypeCheck;

public class XpathRegressionInterfaceIsTypeTest extends AbstractXpathTestSupport {

    private final String checkName = InterfaceIsTypeCheck.class.getSimpleName();

    @Override
    protected String getCheckName() {
        return checkName;
    }

    @Override
    public String getPackageLocation() {
        return "org/checkstyle/suppressionxpathfilter/design/interfaceistype";
    }

    @Test
    public void testAllowMarker() throws Exception {
        final String[] expectedViolation = {
            "11:1: " + getCheckMessage(InterfaceIsTypeCheck.class,
                    InterfaceIsTypeCheck.MSG_KEY),
        };

        final List<String> expectedXpathQueries = List.of(
            """
            /COMPILATION_UNIT/INTERFACE_DEF[./IDENT[\
            @text='InputXpathInterfaceIsTypeAllowMarker']]\
            """,
            """
            /COMPILATION_UNIT/INTERFACE_DEF[./IDENT[\
            @text='InputXpathInterfaceIsTypeAllowMarker']]/MODIFIERS\
            """,
            """
            /COMPILATION_UNIT/INTERFACE_DEF[./IDENT[\
            @text='InputXpathInterfaceIsTypeAllowMarker']]\
            /MODIFIERS/LITERAL_PUBLIC\
            """
        );

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathInterfaceIsTypeAllowMarker.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testAllowMarkerFalse() throws Exception {
        final String[] expectedViolation = {
            "11:1: " + getCheckMessage(InterfaceIsTypeCheck.class,
                    InterfaceIsTypeCheck.MSG_KEY),
        };

        final List<String> expectedXpathQueries = List.of(
            """
            /COMPILATION_UNIT/INTERFACE_DEF[./IDENT[\
            @text='InputXpathInterfaceIsType']]\
            """,
            """
            /COMPILATION_UNIT/INTERFACE_DEF[./IDENT[\
            @text='InputXpathInterfaceIsType']]/MODIFIERS\
            """,
            """
            /COMPILATION_UNIT/INTERFACE_DEF[./IDENT[\
            @text='InputXpathInterfaceIsType']]\
            /MODIFIERS/LITERAL_PUBLIC\
            """
        );

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathInterfaceIsType.java"),
                expectedXpathQueries,
                expectedViolation);
    }

    @Test
    public void testNested() throws Exception {
        final String[] expectedViolation = {
            "12:5: " + getCheckMessage(InterfaceIsTypeCheck.class,
                    InterfaceIsTypeCheck.MSG_KEY),
        };

        final List<String> expectedXpathQueries = List.of(
            """
            /COMPILATION_UNIT/CLASS_DEF[./IDENT[\
            @text='InputXpathInterfaceIsTypeNested']]\
            /OBJBLOCK/INTERFACE_DEF[./IDENT[@text='Foo']]\
            """,
            """
            /COMPILATION_UNIT/CLASS_DEF[./IDENT[\
            @text='InputXpathInterfaceIsTypeNested']]\
            /OBJBLOCK/INTERFACE_DEF[./IDENT[@text='Foo']]/MODIFIERS\
            """,
            """
            /COMPILATION_UNIT/CLASS_DEF[./IDENT[\
            @text='InputXpathInterfaceIsTypeNested']]\
            /OBJBLOCK/INTERFACE_DEF[./IDENT[@text='Foo']]\
            /MODIFIERS/LITERAL_PUBLIC\
            """
        );

        verifyXpathWithInlineConfigParser(
                getPath("InputXpathInterfaceIsTypeNested.java"),
                expectedXpathQueries,
                expectedViolation);
    }

}
