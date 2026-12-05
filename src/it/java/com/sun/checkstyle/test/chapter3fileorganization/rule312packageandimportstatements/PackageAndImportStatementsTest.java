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

package com.sun.checkstyle.test.chapter3fileorganization.rule312packageandimportstatements;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.sun.checkstyle.test.base.AbstractSunModuleTestSupport;

public class PackageAndImportStatementsTest extends AbstractSunModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/sun/checkstyle/test/chapter3fileorganization";
    }

    @Test
    public void testPackageAndImportStatementsGood() throws Exception {
        verifyWithWholeConfig(getRulePath("rule312packageandimportstatements",
                "InputPackageAndImportStatementsGood.java"));
    }

    @Test
    public void testPackageAndImportStatementsBad() throws Exception {
        verifyWithWholeConfig(getNonCompilablePath("rule312packageAndImportStatementsBad"
                + File.separator + "InputPackageAndImportStatementsBad.java"));
    }

    private String getRulePath(String ruleFolder, String fileName) throws IOException {
        return getPath(ruleFolder + File.separator + fileName);
    }

}
