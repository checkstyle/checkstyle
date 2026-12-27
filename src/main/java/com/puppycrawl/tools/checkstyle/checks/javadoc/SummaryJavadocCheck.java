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

package com.puppycrawl.tools.checkstyle.checks.javadoc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.puppycrawl.tools.checkstyle.FileStatefulCheck;
import com.puppycrawl.tools.checkstyle.api.DetailNode;
import com.puppycrawl.tools.checkstyle.api.JavadocCommentsTokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import com.puppycrawl.tools.checkstyle.utils.JavadocUtil;

/**
 * <div>
 * Checks that
 * <a href="https://www.oracle.com/technical-resources/articles/java/javadoc-tool.html#firstsentence">
 * Javadoc summary sentence</a> does not contain phrases that are not recommended to use.
 * Summaries that contain only the {@code {@inheritDoc}} tag are skipped.
 * Summaries that contain a non-empty {@code {@return}} are allowed.
 * Check also violate Javadoc that does not contain first sentence, though with {@code {@return}} a
 * period is not required as the Javadoc tool adds it.
 * </div>
 *
 * <p>
 * Note: For defining a summary, both the first sentence and the @summary tag approaches
 * are supported.
 * </p>
 *
 * <p>
 * The first sentence is the summary text up to the first period that is followed by
 * whitespace. A period that is directly followed by a tag only counts when nothing visible
 * follows it in the summary. A period inside an inline tag such as {@code {@code}} or
 * {@code {@link}}, or inside an HTML comment, does not count. The summary ends at the first
 * block tag, or at the first {@code <p>}, {@code <pre>} or heading tag after some text.
 * </p>
 *
 * @since 6.0
 */
@FileStatefulCheck
public class SummaryJavadocCheck extends AbstractJavadocCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_SUMMARY_FIRST_SENTENCE = "summary.first.sentence";

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_SUMMARY_JAVADOC = "summary.javaDoc";

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_SUMMARY_JAVADOC_MISSING = "summary.javaDoc.missing";

    /**
     * A key is pointing to the warning message text in "messages.properties" file.
     */
    public static final String MSG_SUMMARY_MISSING_PERIOD = "summary.javaDoc.missing.period";

    /**
     * This regexp is used to convert multiline javadoc to single-line without stars.
     */
    private static final Pattern JAVADOC_MULTILINE_TO_SINGLELINE_PATTERN =
            Pattern.compile("\n[ \\t]*(\\*)|^[ \\t]*(\\*)");

    /**
     * This regexp is used to remove html tags, whitespace, and asterisks from a string.
     */
    private static final Pattern HTML_ELEMENTS =
            Pattern.compile("<[^>]*>");

    /**
     * Names of the HTML tags that end the summary when they come after some summary text, like
     * in the javadoc tool.
     */
    private static final Pattern SENTENCE_BREAK_TAGS =
            Pattern.compile("p|pre|h[1-6]", Pattern.CASE_INSENSITIVE);

    /** Default period literal. */
    private static final String DEFAULT_PERIOD = ".";

    /**
     * Specify the regexp for forbidden summary fragments.
     */
    private Pattern forbiddenSummaryFragments = CommonUtil.createPattern("^$");

    /**
     * Specify the period symbol. Used to check the first sentence ends with a period. Periods that
     * are not followed by a whitespace character are ignored (e.g. the period in v1.0). Because
     * some periods include whitespace built into the character, if this is set to a non-default
     * value any period will end the sentence, whether it is followed by whitespace or not.
     */
    private String period = DEFAULT_PERIOD;

    /**
     * Whether to validate untagged summary text in Javadoc.
     */
    private boolean shouldValidateUntaggedSummary = true;

    /**
     * Creates a new {@code SummaryJavadocCheck} instance.
     */
    public SummaryJavadocCheck() {
        // no code by default
    }

    /**
     * Setter to specify the regexp for forbidden summary fragments.
     *
     * @param pattern a pattern.
     * @since 6.0
     */
    public void setForbiddenSummaryFragments(Pattern pattern) {
        forbiddenSummaryFragments = pattern;
    }

    /**
     * Setter to specify the period symbol. Used to check the first sentence ends with a period.
     * Periods that are not followed by a whitespace character are ignored (e.g. the period in
     * v1.0). Because some periods include whitespace built into the character, if this is set
     * to a non-default value any period will end the sentence, whether it is followed by
     * whitespace or not.
     *
     * @param period period's value.
     * @since 6.2
     */
    public void setPeriod(String period) {
        this.period = period;
    }

    @Override
    public int[] getDefaultJavadocTokens() {
        return new int[] {
            JavadocCommentsTokenTypes.JAVADOC_CONTENT,
            JavadocCommentsTokenTypes.SUMMARY_INLINE_TAG,
            JavadocCommentsTokenTypes.RETURN_INLINE_TAG,
        };
    }

    @Override
    public int[] getRequiredJavadocTokens() {
        return getAcceptableJavadocTokens();
    }

    @Override
    public void visitJavadocToken(DetailNode ast) {
        if (isSummaryTag(ast) && isDefinedFirst(ast.getParent())) {
            shouldValidateUntaggedSummary = false;
            validateSummaryTag(ast);
        }
        else if (isInlineReturnTag(ast)) {
            shouldValidateUntaggedSummary = false;
            validateInlineReturnTag(ast);
        }
    }

    @Override
    public void leaveJavadocToken(DetailNode ast) {
        if (ast.getType() == JavadocCommentsTokenTypes.JAVADOC_CONTENT) {
            if (shouldValidateUntaggedSummary && !startsWithInheritDoc(ast)) {
                validateUntaggedSummary(ast);
            }
            shouldValidateUntaggedSummary = true;
        }
    }

    /**
     * Checks the javadoc text for {@code period} at end and forbidden fragments.
     *
     * @param ast the javadoc text node
     */
    private void validateUntaggedSummary(DetailNode ast) {
        final List<DetailNode> summaryNodes = getSummaryNodes(ast);
        if (isSummaryMissing(summaryNodes)) {
            log(ast, MSG_SUMMARY_JAVADOC_MISSING);
        }
        else if (!period.isEmpty()) {
            final Optional<String> firstSentence = getFirstSentence(summaryNodes, period);

            if (firstSentence.isPresent()) {
                if (containsForbiddenFragment(firstSentence.get())) {
                    log(ast, MSG_SUMMARY_JAVADOC);
                }
            }
            else {
                log(ast, MSG_SUMMARY_FIRST_SENTENCE);
            }
        }
    }

    /**
     * Whether the {@code {@summary}} tag is defined first in the javadoc.
     *
     * @param inlineTagNode node of type {@link JavadocCommentsTokenTypes#JAVADOC_INLINE_TAG}
     * @return {@code true} if the {@code {@summary}} tag is defined first in the Javadoc
     */
    private static boolean isDefinedFirst(DetailNode inlineTagNode) {
        boolean isDefinedFirst = true;
        DetailNode currentAst = inlineTagNode.getPreviousSibling();
        while (currentAst != null && isDefinedFirst) {
            switch (currentAst.getType()) {
                case JavadocCommentsTokenTypes.TEXT ->
                    isDefinedFirst = currentAst.getText().isBlank();
                case JavadocCommentsTokenTypes.HTML_ELEMENT ->
                    isDefinedFirst = isHtmlTagWithoutText(currentAst);
                case JavadocCommentsTokenTypes.LEADING_ASTERISK,
                     JavadocCommentsTokenTypes.LEADING_ASTERISKS,
                     JavadocCommentsTokenTypes.NEWLINE -> {
                    // Ignore formatting tokens
                }
                default -> isDefinedFirst = false;
            }
            currentAst = currentAst.getPreviousSibling();
        }
        return isDefinedFirst;
    }

    /**
     * Whether some text is present inside the HTML element or tag.
     *
     * @param node DetailNode of type {@link JavadocCommentsTokenTypes#HTML_ELEMENT}
     * @return {@code true} if some text is present inside the HTML element
     */
    public static boolean isHtmlTagWithoutText(DetailNode node) {
        boolean isEmpty = true;
        final DetailNode htmlContentToken =
             JavadocUtil.findFirstToken(node, JavadocCommentsTokenTypes.HTML_CONTENT);

        if (htmlContentToken != null) {
            final DetailNode child = htmlContentToken.getFirstChild();
            isEmpty = child.getType() == JavadocCommentsTokenTypes.HTML_ELEMENT
                        && isHtmlTagWithoutText(child);
        }
        return isEmpty;
    }

    /**
     * Checks if the given node is an inline summary tag.
     *
     * @param javadocInlineTag node
     * @return {@code true} if inline tag is of
     *       type {@link JavadocCommentsTokenTypes#SUMMARY_INLINE_TAG}
     */
    private static boolean isSummaryTag(DetailNode javadocInlineTag) {
        return javadocInlineTag.getType() == JavadocCommentsTokenTypes.SUMMARY_INLINE_TAG;
    }

    /**
     * Checks if the given node is an inline return node.
     *
     * @param javadocInlineTag node
     * @return {@code true} if inline tag is of
     *       type {@link JavadocCommentsTokenTypes#RETURN_INLINE_TAG}
     */
    private static boolean isInlineReturnTag(DetailNode javadocInlineTag) {
        return javadocInlineTag.getType() == JavadocCommentsTokenTypes.RETURN_INLINE_TAG;
    }

    /**
     * Checks the inline summary (if present) for {@code period} at end and forbidden fragments.
     *
     * @param inlineSummaryTag node of type {@link JavadocCommentsTokenTypes#SUMMARY_INLINE_TAG}
     */
    private void validateSummaryTag(DetailNode inlineSummaryTag) {
        final DetailNode descriptionNode = JavadocUtil.findFirstToken(
                inlineSummaryTag, JavadocCommentsTokenTypes.DESCRIPTION);
        final String inlineSummary = getContentOfInlineCustomTag(descriptionNode);
        final String summaryVisible = getVisibleContent(inlineSummary);
        if (summaryVisible.isEmpty()) {
            log(inlineSummaryTag, MSG_SUMMARY_JAVADOC_MISSING);
        }
        else if (!period.isEmpty()) {
            final boolean isPeriodNotAtEnd =
                    summaryVisible.lastIndexOf(period) != summaryVisible.length() - 1;
            if (isPeriodNotAtEnd) {
                log(inlineSummaryTag, MSG_SUMMARY_MISSING_PERIOD);
            }
            else if (containsForbiddenFragment(inlineSummary)) {
                log(inlineSummaryTag, MSG_SUMMARY_JAVADOC);
            }
        }
    }

    /**
     * Checks the inline return for forbidden fragments.
     *
     * @param inlineReturnTag node of type {@link JavadocCommentsTokenTypes#RETURN_INLINE_TAG}
     */
    private void validateInlineReturnTag(DetailNode inlineReturnTag) {
        final DetailNode descriptionNode = JavadocUtil.findFirstToken(
                inlineReturnTag, JavadocCommentsTokenTypes.DESCRIPTION);
        final String inlineReturn = getContentOfInlineCustomTag(descriptionNode);
        final String returnVisible = getVisibleContent(inlineReturn);
        if (returnVisible.isEmpty()) {
            log(inlineReturnTag, MSG_SUMMARY_JAVADOC_MISSING);
        }
        else if (containsForbiddenFragment(prependJavadocToolWord(inlineReturn))) {
            log(inlineReturnTag, MSG_SUMMARY_JAVADOC);
        }
    }

    /**
     * Gets the content of inline custom tag.
     *
     * @param descriptionNode node of type {@link JavadocCommentsTokenTypes#DESCRIPTION}
     * @return String consisting of the content of inline custom tag.
     */
    public static String getContentOfInlineCustomTag(DetailNode descriptionNode) {
        final StringBuilder customTagContent = new StringBuilder(256);
        DetailNode curNode = descriptionNode;
        while (curNode != null) {
            if (curNode.getFirstChild() == null
                && !isLeadingAsterisk(curNode)) {
                customTagContent.append(curNode.getText());
            }

            DetailNode toVisit = curNode.getFirstChild();
            while (curNode != descriptionNode && toVisit == null) {
                toVisit = curNode.getNextSibling();
                curNode = curNode.getParent();
            }

            curNode = toVisit;
        }
        return customTagContent.toString();
    }

    /**
     * Checks whether the given node is a leading asterisk.
     *
     * @param node the node to check
     * @return true if the node is a leading asterisk
     */
    private static boolean isLeadingAsterisk(DetailNode node) {
        return node.getType() == JavadocCommentsTokenTypes.LEADING_ASTERISK
                || node.getType() == JavadocCommentsTokenTypes.LEADING_ASTERISKS;
    }

    /**
     * Gets the string that is visible to user in javadoc.
     *
     * @param summary entire content of summary Javadoc.
     * @return string that is visible to user in Javadoc.
     */
    private static String getVisibleContent(String summary) {
        final String visibleSummary = HTML_ELEMENTS.matcher(summary).replaceAll("");
        return visibleSummary.trim();
    }

    /**
     * Tests if first sentence contains forbidden summary fragment.
     *
     * @param firstSentence string with first sentence.
     * @return {@code true} if first sentence contains forbidden summary fragment.
     */
    private boolean containsForbiddenFragment(String firstSentence) {
        final String javadocText = JAVADOC_MULTILINE_TO_SINGLELINE_PATTERN
                .matcher(firstSentence).replaceAll(" ");
        return forbiddenSummaryFragments.matcher(trimExcessWhitespaces(javadocText)).find();
    }

    /**
     * Prepends the word "Returns" to the given inline {@code {@return}} tag content,
     * since Javadoc renders {@code {@return ...}} as "Returns ..." in the method summary.
     *
     * @param inlineReturn String consisting of the content of inline {@code {@return}} tag
     * @return the inline return content prefixed with "Returns "
     */
    private static String prependJavadocToolWord(String inlineReturn) {
        return "Returns " + inlineReturn;
    }

    /**
     * Trims the given {@code text} of duplicate whitespaces.
     *
     * @param text the text to transform.
     * @return the finalized form of the text.
     */
    private static String trimExcessWhitespaces(String text) {
        final StringBuilder result = new StringBuilder(256);
        boolean previousWhitespace = true;

        for (int index = 0; index < text.length(); index++) {
            final char letter = text.charAt(index);
            final char print;
            if (Character.isWhitespace(letter)) {
                if (previousWhitespace) {
                    continue;
                }

                previousWhitespace = true;
                print = ' ';
            }
            else {
                previousWhitespace = false;
                print = letter;
            }

            result.append(print);
        }

        return result.toString();
    }

    /**
     * Checks if the node starts with an {&#64;inheritDoc}.
     *
     * @param root the root node to examine.
     * @return {@code true} if the Javadoc starts with an {&#64;inheritDoc}.
     */
    private static boolean startsWithInheritDoc(DetailNode root) {
        boolean found = false;
        DetailNode node = root.getFirstChild();

        while (node != null) {
            if (node.getType() == JavadocCommentsTokenTypes.JAVADOC_INLINE_TAG
                    && node.getFirstChild().getType()
                            == JavadocCommentsTokenTypes.INHERIT_DOC_INLINE_TAG) {
                found = true;
            }
            if ((node.getType() == JavadocCommentsTokenTypes.TEXT
                    || node.getType() == JavadocCommentsTokenTypes.HTML_ELEMENT)
                    && !CommonUtil.isBlank(node.getText())) {
                break;
            }
            node = node.getNextSibling();
        }

        return found;
    }

    /**
     * Gets the nodes of the summary in document order. HTML elements are opened, so the text
     * inside them belongs to the summary. The summary ends at the first {@code <p>},
     * {@code <pre>} or heading tag that comes after some summary text. Inline tags, HTML
     * comments and block tags are not opened, so the text inside them never ends the sentence.
     *
     * @param ast Javadoc root node.
     * @return the nodes of the summary.
     */
    private static List<DetailNode> getSummaryNodes(DetailNode ast) {
        final List<DetailNode> summaryNodes = new ArrayList<>();
        boolean hasText = false;
        DetailNode node = ast.getFirstChild();
        while (node != null && !(hasText && isSentenceBreakTag(node))) {
            if (node.getType() == JavadocCommentsTokenTypes.HTML_ELEMENT
                    || node.getType() == JavadocCommentsTokenTypes.HTML_CONTENT) {
                node = node.getFirstChild();
            }
            else {
                summaryNodes.add(node);
                hasText = hasText || isVisibleText(node);
                node = getNextNode(node, ast);
            }
        }
        return summaryNodes;
    }

    /**
     * Checks whether the node is a start or end tag that the javadoc tool treats as the end
     * of the first sentence.
     *
     * @param node the node to check.
     * @return {@code true} if the node is a {@code p}, {@code pre} or heading tag.
     */
    private static boolean isSentenceBreakTag(DetailNode node) {
        boolean result = false;
        if (node.getType() == JavadocCommentsTokenTypes.HTML_TAG_START
                || node.getType() == JavadocCommentsTokenTypes.HTML_TAG_END) {
            final String tagName = JavadocUtil.findFirstToken(node,
                    JavadocCommentsTokenTypes.TAG_NAME).getText();
            result = SENTENCE_BREAK_TAGS.matcher(tagName).matches();
        }
        return result;
    }

    /**
     * Gets the node that follows the given node in document order, without opening it.
     *
     * @param node the current node.
     * @param root the Javadoc root node.
     * @return the next node, or {@code null} at the end of the Javadoc.
     */
    private static DetailNode getNextNode(DetailNode node, DetailNode root) {
        DetailNode current = node;
        while (current != root && current.getNextSibling() == null) {
            current = current.getParent();
        }
        return current.getNextSibling();
    }

    /**
     * Checks whether the summary nodes contain no non-blank text.
     *
     * @param summaryNodes the nodes of the summary.
     * @return {@code true} if there is no summary text.
     */
    private static boolean isSummaryMissing(Collection<DetailNode> summaryNodes) {
        return summaryNodes.stream().noneMatch(SummaryJavadocCheck::isVisibleText);
    }

    /**
     * Checks whether the node is non-blank text.
     *
     * @param node the node to check.
     * @return {@code true} if the node is text that is not blank.
     */
    private static boolean isVisibleText(DetailNode node) {
        return node.getType() == JavadocCommentsTokenTypes.TEXT
                && !CommonUtil.isBlank(node.getText());
    }

    /**
     * Checks whether the node is shown as content in the generated documentation.
     *
     * @param node the node to check.
     * @return {@code true} if the node is non-blank text or an inline tag.
     */
    private static boolean isVisibleContent(DetailNode node) {
        return isVisibleText(node)
                || node.getType() == JavadocCommentsTokenTypes.JAVADOC_INLINE_TAG;
    }

    /**
     * Finds the first sentence. Like the javadoc tool, only a period in the summary text can
     * end it. A period inside an inline tag, an HTML tag or an HTML comment does not count.
     *
     * @param summaryNodes The nodes of the summary.
     * @param period The configured period symbol.
     * @return An Optional containing the first sentence up to and excluding the period, or an empty
     *     Optional if no ending was found.
     */
    private static Optional<String> getFirstSentence(List<DetailNode> summaryNodes,
                                                     String period) {
        final List<String> sentenceParts = new ArrayList<>();
        Optional<String> result = Optional.empty();
        for (int index = 0; index < summaryNodes.size(); index++) {
            final DetailNode node = summaryNodes.get(index);
            Optional<String> sentenceEnding = Optional.empty();
            if (node.getType() == JavadocCommentsTokenTypes.TEXT) {
                sentenceEnding = findSentenceEnding(summaryNodes, index, period);
            }

            if (sentenceEnding.isPresent()) {
                sentenceParts.add(sentenceEnding.get());
                result = Optional.of(String.join("", sentenceParts));
                break;
            }
            streamTextParts(node).forEach(sentenceParts::add);
        }
        return result;
    }

    /**
     * Streams through all the text under the given node.
     *
     * @param node The Javadoc node to examine.
     * @return All the text in all nodes that have no child nodes.
     */
    private static Stream<String> streamTextParts(DetailNode node) {
        final Stream<String> result;
        if (node.getFirstChild() == null) {
            result = Stream.of(node.getText());
        }
        else {
            final List<Stream<String>> childStreams = new ArrayList<>();
            DetailNode child = node.getFirstChild();
            while (child != null) {
                childStreams.add(streamTextParts(child));
                child = child.getNextSibling();
            }
            result = childStreams.stream().flatMap(Function.identity());
        }
        return result;
    }

    /**
     * Finds the end of a sentence in a text node of the summary.
     *
     * @param summaryNodes The nodes of the summary.
     * @param index The index of the text node to search.
     * @param period The period character to find.
     * @return An Optional containing the text up to and excluding the period,
     *     or empty Optional if no ending was found.
     */
    private static Optional<String> findSentenceEnding(List<DetailNode> summaryNodes, int index,
                                                       String period) {
        final String text = summaryNodes.get(index).getText();
        int periodIndex = text.indexOf(period);
        Optional<String> result = Optional.empty();
        while (periodIndex >= 0) {
            final int afterPeriodIndex = periodIndex + period.length();

            // Handle western period separately as it is only the end of a sentence if followed
            // by whitespace. Other period characters often include whitespace in the character.
            if (!DEFAULT_PERIOD.equals(period)
                || isSentenceBreak(summaryNodes, index, afterPeriodIndex)) {
                final String resultStr = text.substring(0, periodIndex);
                result = Optional.of(resultStr);
                break;
            }
            periodIndex = text.indexOf(period, afterPeriodIndex);
        }
        return result;
    }

    /**
     * Checks whether a period that ends at the given position in a text node of the summary
     * ends the sentence. This is the case when whitespace or a line break follows it, or when
     * nothing visible follows it until the end of the summary. The javadoc tool does not end
     * a sentence at a period that is directly followed by a tag.
     *
     * @param summaryNodes The nodes of the summary.
     * @param index The index of the text node.
     * @param position The position in the text.
     * @return {@code true} if the period ends the sentence.
     */
    private static boolean isSentenceBreak(List<DetailNode> summaryNodes, int index,
                                           int position) {
        final String text = summaryNodes.get(index).getText();
        final boolean result;
        if (position < text.length()) {
            result = Character.isWhitespace(text.charAt(position));
        }
        else {
            final int nextIndex = index + 1;
            result = nextIndex == summaryNodes.size()
                    || summaryNodes.get(nextIndex).getType() == JavadocCommentsTokenTypes.NEWLINE
                    || summaryNodes.subList(nextIndex, summaryNodes.size()).stream()
                        .noneMatch(SummaryJavadocCheck::isVisibleContent);
        }
        return result;
    }

}
