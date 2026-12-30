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

package com.puppycrawl.tools.checkstyle.checks.imports;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class MarkdownReferencesTest {

    /**
     * Checks the private constructor, which has no input file to verify.
     * The behavior of the class is covered by {@link UnusedImportsCheckTest}.
     */
    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(MarkdownReferences.class))
                .isTrue();
    }

    /**
     * Checks a snippet with content on its first line, {@code javac} does not recognize it as
     * a snippet. The javadoc tool rejects such comments, so they can not be in an input file.
     */
    @Test
    public void testSnippetWithContentOnFirstLine() {
        assertWithMessage("Reference in an invalid snippet should be found")
                .that(MarkdownReferences.findReferencedTypes("{@snippet : { [List] } }"))
                .containsExactly("List");
    }

    /**
     * Checks that the time to scan malformed comments does not grow quadratically with their
     * length. The comments are too long for an input file.
     *
     * @param malformedText the text that is repeated in the comment
     */
    @ParameterizedTest
    @ValueSource(strings = {
        "```java\n", "~~~java\n", "- ```\n", "{@link Foo<", "\n@see Foo<", "{@code {", "[Foo<",
        "\\", "`", "\\``", "{@link ##\\[", "\\\\\\[{@link "
    })
    @Timeout(30)
    public void testLongMalformedComment(String malformedText) {
        final String comment = malformedText.repeat(50_000) + "\n\n[List]";
        assertWithMessage("Reference after malformed text should be found")
                .that(MarkdownReferences.findReferencedTypes(comment))
                .contains("List");
    }

}
