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

package com.puppycrawl.tools.checkstyle.site;

import static com.google.common.truth.Truth.assertWithMessage;

import org.junit.jupiter.api.Test;

public class SearchIndexEntryTest {

    /**
     * Tests the site code directly because no Checkstyle module generates this JSON.
     */
    @Test
    public void testControlCharacters() {
        final StringBuilder title = new StringBuilder();
        for (char code = 0; code < ' '; code++) {
            title.append(code);
        }
        final SearchIndexEntry entry = new SearchIndexEntry(title.toString(), "", "", "",
                "", "", "", 1);
        final String expected =
                """
                {"title":"\\u0000\\u0001\\u0002\\u0003\\u0004\\u0005\\u0006\\u0007\
                \\b\\t\\n\\u000b\\f\\r\\u000e\\u000f\
                \\u0010\\u0011\\u0012\\u0013\\u0014\\u0015\\u0016\\u0017\
                \\u0018\\u0019\\u001a\\u001b\\u001c\\u001d\\u001e\\u001f"\
                """;
        assertWithMessage("Control characters in the title must be escaped")
                .that(entry.toJson())
                .startsWith(expected);
    }

}
