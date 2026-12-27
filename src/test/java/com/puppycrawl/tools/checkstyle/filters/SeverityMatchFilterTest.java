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

package com.puppycrawl.tools.checkstyle.filters;

import static com.puppycrawl.tools.checkstyle.checks.regexp.RegexpSinglelineCheck.MSG_REGEXP_EXCEEDED;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.checks.regexp.RegexpSinglelineCheck;

public class SeverityMatchFilterTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/filters/severitymatchfilter";
    }

    @Test
    public void testDefault() throws Exception {
        final String[] violationMessages = {
            "31: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "33: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "FIXME$"),
        };
        final String[] suppressedMessages = {
            "33: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "FIXME$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSeverityMatchFilterDefault.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testSeverity() throws Exception {
        final String[] violationMessages = {
            "31: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "33: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "FIXME$"),
        };
        final String[] suppressedMessages = {
            "31: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSeverityMatchFilterSeverity.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

    @Test
    public void testAcceptOnMatch() throws Exception {
        final String[] violationMessages = {
            "31: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "TODO$"),
            "33: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "FIXME$"),
        };
        final String[] suppressedMessages = {
            "33: "
                + getCheckMessage(RegexpSinglelineCheck.class,
                    MSG_REGEXP_EXCEEDED, "FIXME$"),
        };

        verifyFilterWithInlineConfigParser(
                getPath("InputSeverityMatchFilterAcceptOnMatch.java"),
                violationMessages, removeSuppressed(violationMessages, suppressedMessages));
    }

}
