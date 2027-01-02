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

package com.puppycrawl.tools.checkstyle.site;

import static com.google.common.truth.Truth.assertWithMessage;

import org.junit.jupiter.api.Test;

public class SearchIndexEntryTest {

    /**
     * Verifies JSON serialization.
     */
    @Test
    public void testAllFields() {
        final SearchIndexEntry entry = new SearchIndexEntry("title", "url", "category",
                "type", "description", "keywords", "since", 5);

        assertWithMessage("Invalid JSON")
                .that(entry.toJson())
                .isEqualTo("{\"title\":\"title\",\"url\":\"url\",\"category\":\"category\","
                        + "\"type\":\"type\",\"description\":\"description\","
                        + "\"since\":\"since\",\"weight\":5,\"keywords\":\"keywords\"}");
    }

    /**
     * Verifies JSON serialization.
     */
    @Test
    public void testNullStrings() {
        final SearchIndexEntry entry = new SearchIndexEntry(null, null, null,
                null, null, null, null, 0);

        assertWithMessage("Invalid JSON")
                .that(entry.toJson())
                .isEqualTo(expectedJson("", 0));
    }

    /**
     * Verifies JSON serialization.
     */
    @Test
    public void testEmptyStringsAndWeights() {
        for (int weight : new int[] {10, 0, -10}) {
            final SearchIndexEntry entry = new SearchIndexEntry("", "", "",
                    "", "", "", "", weight);

            assertWithMessage("Invalid JSON for weight %s", weight)
                    .that(entry.toJson())
                    .isEqualTo(expectedJson("", weight));
        }
    }

    /**
     * Verifies JSON serialization.
     */
    @Test
    public void testQuotesAndSlashes() {
        assertWithMessage("Invalid escaping")
                .that(entryWithTitle("say \"hi\" C:\\temp a/b").toJson())
                .isEqualTo(expectedJson("say \\\"hi\\\" C:\\\\temp a/b", 0));
    }

    /**
     * Verifies JSON serialization.
     */
    @Test
    public void testWhitespaceEscapes() {
        assertWithMessage("Invalid escaping")
                .that(entryWithTitle("a\nb\rc\td").toJson())
                .isEqualTo(expectedJson("a\\nb\\rc\\td", 0));
    }

    /**
     * Verifies JSON serialization.
     */
    @Test
    public void testUnicode() {
        final String text = Character.toString(0x00E9) + " "
                + Character.toString(0x4E2D) + Character.toString(0x6587) + " "
                + Character.toString(0x1_F600);

        assertWithMessage("Unicode should be preserved")
                .that(entryWithTitle(text).toJson())
                .isEqualTo(expectedJson(text, 0));
    }

    private static SearchIndexEntry entryWithTitle(String title) {
        return new SearchIndexEntry(title, "", "", "", "", "", "", 0);
    }

    private static String expectedJson(String title, int weight) {
        return "{\"title\":\"" + title + "\",\"url\":\"\",\"category\":\"\","
                + "\"type\":\"\",\"description\":\"\",\"since\":\"\","
                + "\"weight\":" + weight + ",\"keywords\":\"\"}";
    }

}
