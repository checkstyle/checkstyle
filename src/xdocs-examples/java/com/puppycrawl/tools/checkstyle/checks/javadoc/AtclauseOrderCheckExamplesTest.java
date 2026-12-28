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

package com.puppycrawl.tools.checkstyle.checks.javadoc;

import static com.puppycrawl.tools.checkstyle.checks.javadoc.AtclauseOrderCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractExamplesModuleTestSupport;

public class AtclauseOrderCheckExamplesTest extends AbstractExamplesModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/javadoc/atclauseorder";
    }

    @Test
    public void testExample1() throws Exception {
        final String tagOrder = "[@author, @version, @param, @return"
            + ", @throws, @exception,"
            + " @see, @since, @serial, @serialField, @serialData, @deprecated]";

        final String[] expected = {
            "48:6: " + getCheckMessage(MSG_KEY, tagOrder),
        };

        verifyWithInlineConfigParser(getPath("Example1.java"), expected);
    }

    @Test
    public void testExample2() throws Exception {
        final String tagOrder = "[@author, @since, @version, @param, @return"
            + ", @throws, @exception,"
            + " @deprecated, @see, @serial, @serialField, @serialData]";

        final String[] expected = {
            "29:3: " + getCheckMessage(MSG_KEY, tagOrder),
            "44:6: " + getCheckMessage(MSG_KEY, tagOrder),
            "45:6: " + getCheckMessage(MSG_KEY, tagOrder),
            "52:6: " + getCheckMessage(MSG_KEY, tagOrder),
        };

        verifyWithInlineConfigParser(getPath("Example2.java"), expected);
    }

    @Test
    public void testExample3() throws Exception {
        final String tagOrder = "[@author, @since, @version, @param, @return"
            + ", @throws, @exception,"
            + " @deprecated, @see, @serial, @serialField, @serialData]";

        final String[] expected = {
            "44:6: " + getCheckMessage(MSG_KEY, tagOrder),
            "45:6: " + getCheckMessage(MSG_KEY, tagOrder),
        };

        verifyWithInlineConfigParser(getPath("Example3.java"), expected);
    }

    @Test
    public void testUseCase1() throws Exception {
        final String tagOrder = "[@version, @author, @param, @return"
            + ", @throws, @exception,"
            + " @see, @since, @serial, @serialField, @serialData]";

        final String[] expected = {
            "23:3: " + getCheckMessage(MSG_KEY, tagOrder),
        };

        verifyWithInlineConfigParser(getPath("UseCase1.java"), expected);
    }

}
