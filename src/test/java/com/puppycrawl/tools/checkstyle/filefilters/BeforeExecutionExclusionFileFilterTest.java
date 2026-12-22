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

package com.puppycrawl.tools.checkstyle.filefilters;

import static com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck.MSG_KEY;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.checks.coding.FinalLocalVariableCheck;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class BeforeExecutionExclusionFileFilterTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filefilters/beforeexecutionexclusionfilefilter";
    }

    @Test
    public void testAccept() throws Exception {
        final String[] expected = {
            "17:13: " + getCheckMessage(FinalLocalVariableCheck.class, MSG_KEY, "i"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputBeforeExecutionExclusionFileFilterAccept.java"),
                expected, expected
        );
    }

    @Test
    public void testAcceptOnNullPattern() throws Exception {
        final String[] expected = {
            "17:13: " + getCheckMessage(FinalLocalVariableCheck.class, MSG_KEY, "i"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputBeforeExecutionExclusionFileFilterNullPattern.java"),
                expected, expected
        );
    }

    @Test
    public void testFileExclusion() throws Exception {
        final String[] filteredViolations = CommonUtil.EMPTY_STRING_ARRAY;

        final String[] unfilteredViolations = {
            "17:13: " + getCheckMessage(FinalLocalVariableCheck.class, MSG_KEY, "i"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputBeforeExecutionExclusionFileFilter.java"),
                unfilteredViolations, filteredViolations
        );
    }

}
