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

package com.puppycrawl.tools.checkstyle.grammar.java28;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractTreeTestSupport;

public class Java28AstRegressionTest extends AbstractTreeTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/grammar/java28";
    }

    @Test
    public void testValueClass() throws Exception {
        verifyAst(
                getNonCompilablePath("ExpectedValueClass.txt"),
                getNonCompilablePath("InputValueClass.java"));
    }

    @Test
    public void testValueClassNested() throws Exception {
        verifyAst(
                getNonCompilablePath("ExpectedValueClassNested.txt"),
                getNonCompilablePath("InputValueClassNested.java"));
    }

    @Test
    public void testValueAsIdentifier() throws Exception {
        verifyAst(
                getNonCompilablePath("ExpectedValueAsIdentifier.txt"),
                getNonCompilablePath("InputValueAsIdentifier.java"));
    }

    @Test
    public void testValueAsTypeName() throws Exception {
        verifyAst(
                getNonCompilablePath("ExpectedValueAsTypeName.txt"),
                getNonCompilablePath("InputValueAsTypeName.java"));
    }

}
