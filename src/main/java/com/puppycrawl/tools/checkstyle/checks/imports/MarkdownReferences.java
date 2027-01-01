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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Finds the types that are referenced by a Markdown documentation comment.
 *
 * <p>This is a lightweight scanner, not a CommonMark parser. It skips code spans, fenced code
 * blocks, images and inline links, but does not recognize indented code blocks, unclosed fenced
 * code blocks, HTML blocks or link reference definitions. Those are scanned as text, so an
 * import that is only mentioned there is considered to be used.
 *
 * @see <a href="https://openjdk.org/jeps/467">JEP 467</a>
 */
final class MarkdownReferences {

    /** Maximum depth of nested braces in an inline tag. */
    private static final int MAX_BRACE_DEPTH = 8;

    /** Maximum number of other groups of backticks in a code span, limits the time to scan it. */
    private static final int MAX_CODE_SPAN_PARTS = 100;

    /** Name of the group that captures the reference of a tag. */
    private static final String TAG_GROUP = "tag";

    /** Name of the group that captures the reference of a link. */
    private static final String LINK_GROUP = "link";

    /** Separates blocks, e.g. paragraphs. Code spans and links can not contain it. */
    private static final String BLOCK_SEPARATOR = "\u2029";

    /** Java identifier. */
    private static final String IDENTIFIER =
        "\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*+";

    /** Remaining segments of a qualified name. */
    private static final String QUALIFIED_PART = "(?:\\s*+\\.\\s*+" + IDENTIFIER + ")*+";

    /** Type arguments up to the next closing angle bracket, array brackets may be escaped. */
    private static final String TYPE_ARGUMENT = "[^#(){}\\[\\]\\\\/>\\x{2029}]*+"
        + "(?:\\\\?\\[\\\\?\\][^#(){}\\[\\]\\\\/>\\x{2029}]*+)*+";

    /** Name of an anchor, can contain escaped characters. */
    private static final String ANCHOR =
        "[^\\s\\[\\]{}\\\\]*+(?:\\\\\\S[^\\s\\[\\]{}\\\\]*+)*+";

    /** Text in square brackets. */
    private static final String LABEL =
        "\\[[^\\[\\]\\\\\\x{2029}]*+(?:\\\\.[^\\[\\]\\\\\\x{2029}]*+)*+\\]";

    /** Title of an inline link. */
    private static final String TITLE =
        "(?:\"[^\"\\x{2029}]*+\"|'[^'\\x{2029}]*+'|\\([^()\\x{2029}]*+\\))";

    /** Destination and optional title of an inline link. */
    private static final String DESTINATION = "\\(\\s*+(?:<[^<>\\n\\x{2029}]*+>"
        + "|[^\\s()\\x{2029}]*+(?:\\([^\\s()\\x{2029}]*+\\)[^\\s()\\x{2029}]*+)*+)"
        + "(?:\\s++" + TITLE + ")?+\\s*+\\)";

    /** Remaining content and closing brace of an inline tag, can contain balanced braces. */
    private static final String TAG_CONTENT = "[^{}]*+(?:\\{".repeat(MAX_BRACE_DEPTH)
        + "[^{}]*+"
        + "\\}[^{}]*+)*+".repeat(MAX_BRACE_DEPTH)
        + "\\}";

    /** Attributes of a snippet, quoted values can contain any character. */
    private static final String SNIPPET_ATTRIBUTES =
        "[^{}\\[:\"']*+(?:(?:\"[^\"]*+\"|'[^']*+')[^{}\\[:\"']*+)*+";

    /** Elements that either have to be skipped as a whole, or contain a reference. */
    private static final Pattern ELEMENT = Pattern.compile(
        // escaped characters, a backslash escapes an inline tag that starts within 2 characters
        "(?:\\\\{3})++[^\\\\]?(?=\\{@)|(?:\\\\{3})*+\\\\.?\\{@|(?:\\\\{2})++|\\\\."
        // code span or unpaired backticks
        + "|(?<ticks>`++)(?:(?:[^`\\x{2029}]*+(?!\\k<ticks>(?!`))`++){0," + MAX_CODE_SPAN_PARTS
        + "}+[^`\\x{2029}]*+\\k<ticks>(?!`))?+"
        // inline tag without references, content of a snippet has to start on a new line
        + "|\\{@(?:(?:code|literal)[\\s\\x{2029}]|snippet\\s" + SNIPPET_ATTRIBUTES
        + "(?:(?=\\})|:[ \\t]*+[\\n\\x{2029}]))" + TAG_CONTENT
        // inline link or image
        + "|!?" + LABEL + DESTINATION
        // image, optionally with a separate label
        + "|!(?:" + LABEL + "){1,2}+"
        // block tag with a reference
        + "|(?:(?<![^\\x{2029}])\\s*+@(?:see|throws|exception)\\s++"
        // inline tag with a reference
        + "|\\{@(?:link(?:plain)?|value|inheritDoc)\\s++(?:%\\S*+\\s++)?+)"
        + getReferenceRegexp(TAG_GROUP, "", "\\[\\]")
        // reference link, optionally with a separate text, brackets of arrays have to be escaped
        + "|(?:" + LABEL + "(?!\\[\\])(?=" + LABEL + "))?+(?=" + LABEL + ")\\[\\s*+"
        + getReferenceRegexp(LINK_GROUP, "\\s*+", "\\\\\\[\\\\\\]") + "\\s*+\\]",
        Pattern.DOTALL);

    /** Line that can open or close a fenced code block, possibly inside of a list or a quote. */
    private static final Pattern FENCE_LINE = Pattern.compile(
        "^[ \\t>]*+(?<marker>(?:(?:[-+*]|\\d{1,9}[.)])[ \\t]++)*+)"
        + "(?<fence>`{3,}+(?=[^`\\n]*+$)|~{3,}+)(?<info>.*+)$",
        Pattern.MULTILINE);

    /** Line break before an empty line, a block tag, a heading, a list item or a code fence. */
    private static final Pattern BLOCK_BREAK = Pattern.compile(
        "\\n(?=[ \\t]*+(?:\\n|@\\p{Alpha}|#{1,6}+\\s|(?:[-+*]|\\d{1,9}[.)])[ \\t]|`{3}|~{3}))");

    /**
     * Parts of a reference that do not name a type, i.e. the module and the member name.
     * A name that is followed by parameters is a member, even if there is no hash sign.
     */
    private static final Pattern MODULE_OR_MEMBER = Pattern.compile(
        "^[^(/]*+/|#[^(]*+|^[^(#]*+(?=\\()");

    /** A type name, the group captures its first segment, i.e. what has to be imported. */
    private static final Pattern TYPE_NAME = Pattern.compile(
        "(" + IDENTIFIER + ")" + QUALIFIED_PART);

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
        final String text = BLOCK_BREAK.matcher(removeFencedCode(comment))
            .replaceAll(BLOCK_SEPARATOR);
        ELEMENT.matcher(text).results()
            .flatMap(element -> Stream.of(element.group(TAG_GROUP), element.group(LINK_GROUP)))
            .filter(Objects::nonNull)
            .map(reference -> MODULE_OR_MEMBER.matcher(reference).replaceAll(" "))
            .flatMap(types -> TYPE_NAME.matcher(types).results())
            .map(type -> type.group(1))
            .forEach(result::add);
        return result;
    }

    /**
     * Removes fenced code blocks. Everything after an unclosed code fence is kept.
     *
     * @param comment the text of the comment
     * @return the text without fenced code blocks
     */
    private static String removeFencedCode(String comment) {
        final StringBuilder result = new StringBuilder(256);
        final Matcher line = FENCE_LINE.matcher(comment);
        String openingFence = null;
        int textStart = 0;
        int codeStart = 0;
        while (line.find()) {
            final String fence = line.group("fence");
            if (openingFence == null) {
                openingFence = fence;
                codeStart = line.start();
            }
            else if (fence.startsWith(openingFence)
                    && line.group("info").isBlank()
                    && line.group("marker").isEmpty()) {
                result.append(comment, textStart, codeStart);
                textStart = line.end();
                openingFence = null;
            }
        }
        return result.append(comment, textStart, comment.length()).toString();
    }

    /**
     * Creates the regular expression for a reference to a program element,
     * for example {@code java.base/java.util.List#of(Object)}.
     *
     * @param group the name of the group that captures the reference
     * @param space the regular expression for whitespace between the parts of the reference
     * @param array the regular expression for the brackets of an array type
     * @return the regular expression
     */
    private static String getReferenceRegexp(String group, String space, String array) {
        // The lines match: module and type with type arguments and array brackets,
        // anchor or member, parameter types.
        return
            """
            (?<GROUP>
            (?:(?:NAME~/~)?+NAME(?:~<(?:TYPE_ARGUMENT>)++)?+(?:~ARRAY)*+)?+
            (?:~#(?:#~ANCHOR|~IDENTIFIER))?+
            (?:~\\([^()]*+\\))?+
            )
            """
            .replace("\n", "")
            .replace("GROUP", group)
            .replace("NAME", IDENTIFIER + QUALIFIED_PART)
            .replace("TYPE_ARGUMENT", TYPE_ARGUMENT)
            .replace("ARRAY", array)
            .replace("ANCHOR", ANCHOR)
            .replace("IDENTIFIER", IDENTIFIER)
            .replace("~", space);
    }

}
