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

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Finds the types that are referenced by a Markdown documentation comment.
 *
 * <p>This is a lightweight scanner, not a CommonMark parser. It skips code spans, fenced code
 * blocks and inline links, but does not recognize indented code blocks, HTML blocks or link
 * reference definitions. Those are scanned as text, so an import that is only mentioned there
 * is considered to be used.
 *
 * @see <a href="https://openjdk.org/jeps/467">JEP 467</a>
 */
final class MarkdownReferences {

    /** Name of the group that captures a reference. */
    private static final String REFERENCE_GROUP = "reference";

    /** Characters of a possibly qualified name. */
    private static final String NAME = "[.\\p{javaJavaIdentifierPart}]*+";

    /** Type arguments up to the next closing angle bracket, array brackets may be escaped. */
    private static final String TYPE_ARGUMENT =
        "[^#()\\[\\]\\\\>]*+(?:\\\\?\\[\\\\?\\][^#()\\[\\]\\\\>]*+)*+";

    /**
     * A reference to a program element, for example {@code java.base/java.util.List#of(Object)}.
     * Square brackets of array types are escaped in Markdown links.
     */
    private static final String REFERENCE = NAME
        // name after the module prefix
        + "(?:/" + NAME + ")?+"
        // type arguments
        + "(?:(?<=\\p{javaJavaIdentifierPart})<(?:" + TYPE_ARGUMENT + ">)++)?+"
        // member or anchor
        + "(?:#[^\\s()\\[\\]{}]*+)?+"
        // parameter types
        + "(?:\\([^()]*+\\))?+";

    /** Text in square brackets. */
    private static final String LABEL = "\\[[^\\[\\]\\\\]*+(?:\\\\.[^\\[\\]\\\\]*+)*+\\]";

    /** Destination and optional title of an inline link. */
    private static final String DESTINATION = "\\(\\s*+"
        + "(?:<[^<>\\n]*+>|[^\\s()]*+(?:\\([^\\s()]*+\\)[^\\s()]*+)*+)"
        + "(?:\\s++(?:\"[^\"]*+\"|'[^']*+'|\\([^()]*+\\)))?+"
        + "\\s*+\\)";

    /** Elements that either have to be skipped as a whole, or contain a reference. */
    private static final Pattern ELEMENT = Pattern.compile(
        // escaped character
        "\\\\."
        // code span
        + "|(?<!`)(?<ticks>`++).*?(?<!`)\\k<ticks>(?!`)"
        // inline tag without references
        + "|\\{@(?:code|literal|snippet)\\b[^{}]*+(?:\\{[^{}]*+\\}[^{}]*+)*+\\}"
        // inline link
        + "|" + LABEL + DESTINATION
        // block tag with a reference
        + "|(?:\\A\\s*+@(?:see|throws|exception)\\s++"
        // inline tag with a reference
        + "|\\{@(?:link(?:plain)?|value|inheritDoc)\\s++(?:%\\S*+\\s++)?+"
        // reference link, optionally with a separate text
        + "|(?:" + LABEL + "(?=\\[[^\\]]))?+\\[\\s*+(?=" + REFERENCE + "\\s*+\\])"
        + ")(?<" + REFERENCE_GROUP + ">" + REFERENCE + ")",
        Pattern.DOTALL);

    /** Fenced code block, possibly inside of a list item or a block quote. */
    private static final Pattern FENCED_CODE = Pattern.compile(
        "^[ \\t>]*+(?:(?:[-+*]|\\d{1,9}[.)])[ \\t]++)*+(?<fence>`{3,}+(?=[^`\\n]*+$)|~{3,}+)"
        + "[^\\n]*+\\n.*?^[ \\t>]*+\\k<fence>[`~]*+[ \\t]*+$",
        Pattern.DOTALL | Pattern.MULTILINE);

    /** Line break that is followed by an empty line, a block tag, a heading or a list item. */
    private static final Pattern BLOCK_BREAK = Pattern.compile(
        "\\n(?=[ \\t]*+(?:\\n|@\\p{Alpha}|#|(?:[-+*]|\\d{1,9}[.)])[ \\t]))");

    /** Parts of a reference that do not name a type, i.e. the module and the member name. */
    private static final Pattern MODULE_OR_MEMBER = Pattern.compile("^[^(/]*+/|#[^(]*+");

    /** A type name, the group captures its first segment, i.e. what has to be imported. */
    private static final Pattern TYPE_NAME = Pattern.compile(
        "(\\p{javaJavaIdentifierPart}++)" + NAME);

    /** Prevent instantiation. */
    private MarkdownReferences() {
    }

    /**
     * Finds the types that are referenced by the given comment. For qualified names, only the
     * first segment is returned.
     *
     * @param comment the text of the comment without the leading slashes
     * @return the names of the referenced types
     */
    /* package */ static Set<String> findReferencedTypes(String comment) {
        final Set<String> result = new HashSet<>();
        final String text = FENCED_CODE.matcher(comment).replaceAll("\n");
        for (String block : BLOCK_BREAK.split(text)) {
            ELEMENT.matcher(block).results()
                .map(element -> element.group(REFERENCE_GROUP))
                .filter(Objects::nonNull)
                .map(reference -> MODULE_OR_MEMBER.matcher(reference).replaceAll(" "))
                .flatMap(types -> TYPE_NAME.matcher(types).results())
                .map(type -> type.group(1))
                .forEach(result::add);
        }
        return result;
    }

}
