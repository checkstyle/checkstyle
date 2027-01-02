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

package com.puppycrawl.tools.checkstyle.utils;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;

import org.junit.jupiter.api.Test;

public class CodePointUtilTest {

    /**
     * This test does not use a verify method because it checks the utility
     * method directly instead of running a check on an input file.
     */
    @Test
    public void testLengthExpandedTabs() {
        final String supplementary = new String(Character.toChars(0x1_D49C)) + "\tb";
        assertWithMessage("Length with tab expanded to next tab stop")
                .that(CodePointUtil.lengthExpandedTabs(
                        "a\tb".codePoints().toArray(), 3, 4))
                .isEqualTo(5);
        assertWithMessage("Supplementary character counts as one code point")
                .that(CodePointUtil.lengthExpandedTabs(
                        supplementary.codePoints().toArray(), 3, 4))
                .isEqualTo(5);
        assertWithMessage("Prefix length stops at given index")
                .that(CodePointUtil.lengthExpandedTabs(
                        supplementary.codePoints().toArray(), 1, 4))
                .isEqualTo(1);
    }

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(CodePointUtil.class))
                .isTrue();
    }

}
