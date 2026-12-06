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

package com.puppycrawl.tools.checkstyle.utils;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.InappropriateJavadocBlockTagsOnPackageCheck.MSG_INAPPROPRIATE_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_EXPECTED_TAG;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck.MSG_RETURN_EXPECTED;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocVariableCheck.MSG_JAVADOC_MISSING;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.MissingJavadocPackageCheck.MSG_PKG_JAVADOC_MISSING;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.WriteTagCheck.MSG_MISSING_TAG;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.isUtilsClassHasPrivateConstructor;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.api.Comment;
import com.puppycrawl.tools.checkstyle.api.DetailNode;
import com.puppycrawl.tools.checkstyle.api.JavadocCommentsTokenTypes;
import com.puppycrawl.tools.checkstyle.api.LineColumn;
import com.puppycrawl.tools.checkstyle.api.TextBlock;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.javadoc.InappropriateJavadocBlockTagsOnPackageCheck;
import com.puppycrawl.tools.checkstyle.checks.javadoc.InvalidJavadocTag;
import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocMethodCheck;
import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocNodeImpl;
import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocTag;
import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocVariableCheck;
import com.puppycrawl.tools.checkstyle.checks.javadoc.MissingJavadocPackageCheck;
import com.puppycrawl.tools.checkstyle.checks.javadoc.WriteTagCheck;
import com.puppycrawl.tools.checkstyle.checks.javadoc.utils.BlockTagUtil;
import com.puppycrawl.tools.checkstyle.checks.javadoc.utils.InlineTagUtil;
import com.puppycrawl.tools.checkstyle.checks.javadoc.utils.TagInfo;

public class JavadocUtilTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/utils/javadocutil";
    }

    /**
     * Verifies the tags case of {@code JavadocUtil}. A verify method is not used, as the utility
     * method is called directly and no check runs over a file.
     */
    @Test
    public void testTags() {
        final String[] text = {
            "/** @see elsewhere ",
            " * {@link List }, {@link List link text }",
            "   {@link List#add(Object) link text}",
            " * {@link Class link text}",
        };
        final Comment comment = new Comment(text, 1, 4, text[3].length());
        final JavadocTags allTags =
            getJavadocTags(comment, JavadocTagType.ALL);
        assertWithMessage("Invalid valid tags size")
            .that(allTags.validTags())
            .hasSize(5);
    }

    /**
     * Verifies the block tag case of {@code JavadocUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testBlockTag() {
        final String[] text = {
            "/** @see elsewhere ",
            " */",
        };
        final Comment comment = new Comment(text, 1, 4, text[1].length());
        final JavadocTags allTags =
            getJavadocTags(comment, JavadocTagType.ALL);
        assertWithMessage("Invalid valid tags size")
            .that(allTags.validTags())
            .hasSize(1);
    }

    /**
     * Verifies the tag type case of {@code JavadocUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testTagType() {
        final String[] text = {
            "/** @see block",
            " * {@link List inline}, {@link List#add(Object)}",
        };
        final Comment comment = new Comment(text, 1, 2, text[1].length());
        final JavadocTags blockTags =
            getJavadocTags(comment, JavadocTagType.BLOCK);
        final JavadocTags inlineTags =
            getJavadocTags(comment, JavadocTagType.INLINE);
        assertWithMessage("Invalid valid tags size")
            .that(blockTags.validTags())
            .hasSize(1);
        assertWithMessage("Invalid valid tags size")
            .that(inlineTags.validTags())
            .hasSize(2);
    }

    /**
     * Verifies the inline tag link text case of {@code JavadocUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testInlineTagLinkText() {
        final String[] text = {
            "/** {@link List link text }",
        };
        final Comment comment = new Comment(text, 1, 1, text[0].length());
        final List<JavadocTag> tags =
            getJavadocTags(comment, JavadocTagType.ALL).validTags();
        assertWithMessage("Invalid first arg")
            .that(tags.getFirst().getFirstArg())
            .isEqualTo("List link text");
    }

    /**
     * Verifies the inline tag method ref case of {@code JavadocUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testInlineTagMethodRef() {
        final String[] text = {
            "/** {@link List#add(Object)}",
        };
        final Comment comment = new Comment(text, 1, 1, text[0].length());
        final List<JavadocTag> tags =
            getJavadocTags(comment, JavadocTagType.ALL).validTags();
        assertWithMessage("Invalid first arg")
            .that(tags.getFirst().getFirstArg())
            .isEqualTo("List#add(Object)");
    }

    /**
     * Verifies the tag positions case of {@code JavadocUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testTagPositions() {
        final String[] text = {
            "/** @see elsewhere",
            "    also {@link Name value} */",
        };
        final Comment comment = new Comment(text, 1, 2, text[1].length());

        final List<JavadocTag> tags =
            getJavadocTags(comment, JavadocTagType.ALL).validTags();

        assertWithMessage("Invalid tags size")
            .that(tags)
            .hasSize(2);

        final JavadocTag seeTag = tags.getFirst();
        assertWithMessage("Invalid first argument")
            .that(seeTag.getFirstArg())
            .isEqualTo("elsewhere");
        assertWithMessage("Invalid line number")
            .that(seeTag.getLineNo())
            .isEqualTo(1);
        assertWithMessage("Invalid column number")
            .that(seeTag.getColumnNo())
            .isEqualTo(4);

        final JavadocTag linkTag = tags.get(1);
        assertWithMessage("Invalid first argument")
            .that(linkTag.getFirstArg())
            .isEqualTo("Name value");
        assertWithMessage("Invalid line number")
            .that(linkTag.getLineNo())
            .isEqualTo(2);
        assertWithMessage("Invalid column number")
            .that(linkTag.getColumnNo())
            .isEqualTo(10);
    }

    /**
     * Verifies the inline tag positions case of {@code JavadocUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testInlineTagPositions() {
        final String[] text = {"/** Also {@link Name value} */"};
        final Comment comment = new Comment(text, 1, 0, text[0].length());

        final List<JavadocTag> tags =
            getJavadocTags(comment, JavadocTagType.INLINE).validTags();

        assertWithMessage("Invalid tags size")
            .that(tags)
            .hasSize(1);
        final int lineNo = tags.getFirst().getLineNo();
        assertWithMessage("Unexpected line number")
            .that(lineNo)
            .isEqualTo(0);
        final int columnNo = tags.getFirst().getColumnNo();
        assertWithMessage("Unexpected column number")
            .that(columnNo)
            .isEqualTo(10);
    }

    /**
     * Verifies the invalid tags case of {@code JavadocUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testInvalidTags() {
        final String[] text = {
            "/** @fake block",
            " * {@bogus inline}",
            " * {@link List valid}",
        };
        final Comment comment = new Comment(text, 1, 3, text[2].length());
        final JavadocTags allTags =
            getJavadocTags(comment, JavadocTagType.ALL);
        assertWithMessage("Unexpected invalid tags size")
            .that(allTags.invalidTags())
            .hasSize(2);
        assertTag("Unexpected invalid tag", new InvalidJavadocTag(1, 4, "fake"),
                allTags.invalidTags().getFirst());
        assertTag("Unexpected invalid tag", new InvalidJavadocTag(2, 4, "bogus"),
                allTags.invalidTags().get(1));
        assertWithMessage("Unexpected valid tags size")
            .that(allTags.validTags())
            .hasSize(1);
        assertTag("Unexpected valid tag", new JavadocTag(3, 4, "link", "List valid"),
                allTags.validTags().getFirst());
    }

    /**
     * Verifies the empty block comment case of {@code JavadocUtil}. A verify method is not used, as
     * the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testEmptyBlockComment() {
        final String emptyComment = "";
        assertWithMessage("Should return false when empty string is passed")
                .that(JavadocUtil.isJavadocComment(emptyComment))
                .isFalse();
    }

    /**
     * Verifies the empty block comment ast case of {@code JavadocUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testEmptyBlockCommentAst() {
        final DetailAstImpl commentBegin = new DetailAstImpl();
        commentBegin.setType(TokenTypes.BLOCK_COMMENT_BEGIN);
        commentBegin.setText("/*");

        final DetailAstImpl commentContent = new DetailAstImpl();
        commentContent.setType(TokenTypes.COMMENT_CONTENT);
        commentContent.setText("");

        final DetailAstImpl commentEnd = new DetailAstImpl();
        commentEnd.setType(TokenTypes.BLOCK_COMMENT_END);
        commentEnd.setText("*/");

        commentBegin.setFirstChild(commentContent);
        commentContent.setNextSibling(commentEnd);

        assertWithMessage("Should return false when empty block comment is passed")
                .that(JavadocUtil.isJavadocComment(commentBegin))
                .isFalse();
    }

    /**
     * Verifies the empty javadoc comment case of {@code JavadocUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testEmptyJavadocComment() {
        final String emptyJavadocComment = "*";
        assertWithMessage("Should return true when empty javadoc comment is passed")
                .that(JavadocUtil.isJavadocComment(emptyJavadocComment))
                .isTrue();
    }

    /**
     * Verifies the empty javadoc comment ast case of {@code JavadocUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testEmptyJavadocCommentAst() {
        final DetailAstImpl commentBegin = new DetailAstImpl();
        commentBegin.setType(TokenTypes.BLOCK_COMMENT_BEGIN);
        commentBegin.setText("/*");

        final DetailAstImpl javadocCommentContent = new DetailAstImpl();
        javadocCommentContent.setType(TokenTypes.COMMENT_CONTENT);
        javadocCommentContent.setText("*");

        final DetailAstImpl commentEnd = new DetailAstImpl();
        commentEnd.setType(TokenTypes.BLOCK_COMMENT_END);
        commentEnd.setText("*/");

        commentBegin.setFirstChild(javadocCommentContent);
        javadocCommentContent.setNextSibling(commentEnd);

        final DetailAstImpl commentBeginParent = new DetailAstImpl();
        commentBeginParent.setType(TokenTypes.MODIFIERS);
        commentBeginParent.setFirstChild(commentBegin);

        final DetailAstImpl aJavadocPosition = new DetailAstImpl();
        aJavadocPosition.setType(TokenTypes.METHOD_DEF);
        aJavadocPosition.setFirstChild(commentBeginParent);
        assertWithMessage("Should return true when empty javadoc comment ast is passed")
                .that(JavadocUtil.isJavadocComment(commentBegin))
                .isTrue();
    }

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(isUtilsClassHasPrivateConstructor(JavadocUtil.class))
                .isTrue();
    }

    /**
     * Verifies the get token name for id case of {@code JavadocUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetTokenNameForId() {
        assertWithMessage("Invalid token name")
            .that(JavadocUtil.getTokenName(JavadocCommentsTokenTypes.JAVADOC_CONTENT))
            .isEqualTo("JAVADOC_CONTENT");
    }

    /**
     * Verifies the get token name for large id case of {@code JavadocUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetTokenNameForLargeId() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    JavadocUtil.getTokenName(30073);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Unknown javadoc token id. Given id: 30073");
    }

    /**
     * Verifies the get token name for invalid id case of {@code JavadocUtil}. A verify method is
     * not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetTokenNameForInvalidId() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    JavadocUtil.getTokenName(110);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Unknown javadoc token id. Given id: 110");
    }

    /**
     * Verifies the get token name for lower bound invalid id case of {@code JavadocUtil}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetTokenNameForLowerBoundInvalidId() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    JavadocUtil.getTokenName(10095);
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Unknown javadoc token id. Given id: 10095");
    }

    /**
     * Verifies the get token id that is unknown case of {@code JavadocUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetTokenIdThatIsUnknown() {
        final IllegalArgumentException exc =
                getExpectedThrowable(IllegalArgumentException.class, () -> {
                    JavadocUtil.getTokenId("");
                });
        assertWithMessage("Invalid exception message")
            .that(exc.getMessage())
            .isEqualTo("Unknown javadoc token name. Given name ");
    }

    /**
     * Verifies the get token id case of {@code JavadocUtil}. A verify method is not used, as the
     * utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetTokenId() {
        final int tokenId = JavadocUtil.getTokenId("JAVADOC_CONTENT");

        assertWithMessage("Invalid token id")
            .that(tokenId)
            .isEqualTo(JavadocCommentsTokenTypes.JAVADOC_CONTENT);
    }

    /**
     * Verifies the get all nodes of type for no children case of {@code JavadocUtil}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetAllNodesOfTypeForNoChildren() {
        final JavadocNodeImpl parent = new JavadocNodeImpl();

        final List<DetailNode> nodes = JavadocUtil.getAllNodesOfType(parent,
                JavadocCommentsTokenTypes.TEXT);

        assertWithMessage("Invalid nodes")
            .that(nodes)
            .isEmpty();
    }

    /**
     * Verifies the get all nodes of type for no matches case of {@code JavadocUtil}. A verify
     * method is not used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetAllNodesOfTypeForNoMatches() {
        final JavadocNodeImpl parent = new JavadocNodeImpl();
        parent.addChild(createJavadocNode(JavadocCommentsTokenTypes.TAG_NAME));
        parent.addChild(createJavadocNode(JavadocCommentsTokenTypes.EQUALS));

        final List<DetailNode> nodes = JavadocUtil.getAllNodesOfType(parent,
                JavadocCommentsTokenTypes.TEXT);

        assertWithMessage("Invalid nodes")
            .that(nodes)
            .isEmpty();
    }

    /**
     * Verifies the get all nodes of type case of {@code JavadocUtil}. A verify method is not used,
     * as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetAllNodesOfType() {
        final JavadocNodeImpl parent = new JavadocNodeImpl();
        final JavadocNodeImpl firstTextNode = createJavadocNode(JavadocCommentsTokenTypes.TEXT);
        final JavadocNodeImpl tagNameNode = createJavadocNode(JavadocCommentsTokenTypes.TAG_NAME);
        final JavadocNodeImpl secondTextNode = createJavadocNode(JavadocCommentsTokenTypes.TEXT);
        tagNameNode.addChild(createJavadocNode(JavadocCommentsTokenTypes.TEXT));

        parent.addChild(firstTextNode);
        parent.addChild(tagNameNode);
        parent.addChild(secondTextNode);

        final List<DetailNode> nodes = JavadocUtil.getAllNodesOfType(parent,
                JavadocCommentsTokenTypes.TEXT);

        assertWithMessage("Invalid nodes")
            .that(nodes)
            .containsExactly(firstTextNode, secondTextNode)
            .inOrder();
    }

    /**
     * Verifies the get javadoc comment content case of {@code JavadocUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetJavadocCommentContent() {
        final DetailAstImpl detailAST = new DetailAstImpl();
        final DetailAstImpl javadoc = new DetailAstImpl();

        javadoc.setText("1javadoc");
        detailAST.setFirstChild(javadoc);
        final String commentContent = JavadocUtil.getJavadocCommentContent(detailAST);

        assertWithMessage("Invalid comment content")
            .that(commentContent)
            .isEqualTo("javadoc");
    }

    /**
     * Verifies the get last token name case of {@code JavadocUtil}. A verify method is not used, as
     * the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testGetLastTokenName() {
        assertWithMessage("Unexpected token name")
            .that(JavadocUtil.getTokenName(103))
            .isEqualTo("CUSTOM_BLOCK_TAG");
    }

    /**
     * Verifies the escape all control chars case of {@code JavadocUtil}. A verify method is not
     * used, as the utility method is called directly and no check runs over a file.
     */
    @Test
    public void testEscapeAllControlChars() {
        assertWithMessage("invalid result")
            .that(JavadocUtil.escapeAllControlChars("abc"))
            .isEqualTo("abc");
        assertWithMessage("invalid result")
            .that(JavadocUtil.escapeAllControlChars("1\\r2\\n3\\t"))
            .isEqualTo("1\\r2\\n3\\t");
    }

    private static void assertTag(String message, InvalidJavadocTag expected,
            InvalidJavadocTag actual) {
        assertWithMessage("%s line", message)
            .that(actual.getLine())
            .isEqualTo(expected.getLine());
        assertWithMessage("%s column", message)
            .that(actual.getCol())
            .isEqualTo(expected.getCol());
        assertWithMessage("%s name", message)
            .that(actual.getName())
            .isEqualTo(expected.getName());
    }

    private static void assertTag(String message, JavadocTag expected,
            JavadocTag actual) {
        assertWithMessage("%s line", message)
            .that(actual.getLineNo())
            .isEqualTo(expected.getLineNo());
        assertWithMessage("%s column", message)
            .that(actual.getColumnNo())
            .isEqualTo(expected.getColumnNo());
        assertWithMessage("%s first arg", message)
            .that(actual.getFirstArg())
            .isEqualTo(expected.getFirstArg());
        assertWithMessage("%s string", message)
            .that(actual.toString())
            .isEqualTo(expected.toString());
    }

    private static JavadocNodeImpl createJavadocNode(int tokenType) {
        final JavadocNodeImpl result = new JavadocNodeImpl();
        result.setType(tokenType);
        return result;
    }

    @Test
    public void testGetAttachedJavadocCommentForMethodDefinitions() throws Exception {
        final String[] expected = {
            "20: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
            "26:29: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
            "34: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
            "34:6: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "<T>"),
            "34:31: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
            "40: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
            "60: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilMethodDefComments.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForConstructorDefinitions()
            throws Exception {
        final String[] expected = {
            "21:26: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
            "27:39: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
            "36:10: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "<T>"),
            "36:33: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
            "51:26: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilCtorDefComments.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForAnnotationFieldDefinitions()
            throws Exception {
        final String[] expected = {
            "20: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
            "24: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
            "30: " + getCheckMessage(JavadocMethodCheck.class, MSG_RETURN_EXPECTED),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilAnnotationFieldDefComments.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForCompactConstructorDefinitions()
            throws Exception {
        final String[] expected = {
            "22:9: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
            "41:9: " + getCheckMessage(JavadocMethodCheck.class,
                    MSG_EXPECTED_TAG, "@param", "value"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilCompactCtorDefComments.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForVariableDefinitions() throws Exception {
        final String[] expected = {
            "17:5: " + getCheckMessage(JavadocVariableCheck.class,
                    MSG_JAVADOC_MISSING, "modifierPath"),
            "20:5: " + getCheckMessage(JavadocVariableCheck.class,
                    MSG_JAVADOC_MISSING, "annotationPath"),
            "24:5: " + getCheckMessage(JavadocVariableCheck.class,
                    MSG_JAVADOC_MISSING, "noJavadoc"),
            "32:5: " + getCheckMessage(JavadocVariableCheck.class,
                    MSG_JAVADOC_MISSING, "initializerCommentOnly"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilVariableDefComments.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForEnumConstantDefinitions()
            throws Exception {
        final String[] expected = {
            "21:5: " + getCheckMessage(JavadocVariableCheck.class,
                    MSG_JAVADOC_MISSING, "BODY"),
            "28:5: " + getCheckMessage(JavadocVariableCheck.class,
                    MSG_JAVADOC_MISSING, "NO_JAVADOC"),
            "31:5: " + getCheckMessage(JavadocVariableCheck.class,
                    MSG_JAVADOC_MISSING, "REAL"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilEnumConstantDefComments.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForTypeDefinitions() throws Exception {
        final String[] expected = {
            "14:1: " + getCheckMessage(WriteTagCheck.class, MSG_MISSING_TAG, "@author"),
            "19:1: " + getCheckMessage(WriteTagCheck.class, MSG_MISSING_TAG, "@author"),
            "33:1: " + getCheckMessage(WriteTagCheck.class, MSG_MISSING_TAG, "@author"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilTypeDefComments.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForPackageDirectSibling() throws Exception {
        final String[] expected = {
            "12:1: " + getCheckMessage(InappropriateJavadocBlockTagsOnPackageCheck.class,
                    MSG_INAPPROPRIATE_TAG, "return", "package"),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilPackageDirectSibling.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForPackageNoComment() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilPackageNoComment.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForPackageNonJavadocComment() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getPath("InputJavadocUtilPackageNonJavadocComment.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForPackageNonJavadocComment2() throws Exception {
        final String[] expected = {
            "7:1: " + getCheckMessage(MissingJavadocPackageCheck.class, MSG_PKG_JAVADOC_MISSING),
        };
        verifyWithInlineConfigParser(
                getPath("nonjavadoc/package-info.java"), expected);
    }

    @Test
    public void testGetAttachedJavadocCommentForPackageViaAnnotation() throws Exception {
        final String[] expected = {
            "13:1: " + getCheckMessage(InappropriateJavadocBlockTagsOnPackageCheck.class,
                    MSG_INAPPROPRIATE_TAG, "return", "package"),
        };
        verifyWithInlineConfigParser(
                getPath("annotation/package-info.java"), expected);
    }

    @Test
    public void testMissingJavadocPackage() throws Exception {
        final String[] expected = {
            "6:1: " + getCheckMessage(MissingJavadocPackageCheck.class, MSG_PKG_JAVADOC_MISSING),
        };
        verifyWithInlineConfigParser(
                getPath("annotationnojavadoc/package-info.java"), expected);
    }

    private static JavadocTags getJavadocTags(TextBlock textBlock, JavadocTagType tagType) {
        final String[] text = textBlock.getText();
        final List<TagInfo> tags = new ArrayList<>();
        final boolean isBlockTags = tagType == JavadocTagType.ALL
                || tagType == JavadocTagType.BLOCK;
        if (isBlockTags) {
            tags.addAll(BlockTagUtil.extractBlockTags(text));
        }
        final boolean isInlineTags = tagType == JavadocTagType.ALL
                || tagType == JavadocTagType.INLINE;
        if (isInlineTags) {
            tags.addAll(InlineTagUtil.extractInlineTags(text));
        }

        final List<JavadocTag> validTags = new ArrayList<>();
        final List<InvalidJavadocTag> invalidTags = new ArrayList<>();

        for (TagInfo tag : tags) {
            final LineColumn position = tag.getPosition();
            final int col = position.getColumn();
            // Add the starting line of the comment to the line number to get the actual line number
            // in the source.
            // Lines are one-indexed, so need an off-by-one correction.
            final int line = textBlock.getStartLineNo() + position.getLine() - 1;

            final String tagName = tag.getName();
            try {
                validTags.add(new JavadocTag(line, col, tagName, tag.getValue()));
            }
            catch (IllegalArgumentException ignored) {
                invalidTags.add(new InvalidJavadocTag(line, col, tagName));
            }
        }

        return new JavadocTags(List.copyOf(validTags), List.copyOf(invalidTags));
    }

    private record JavadocTags(List<JavadocTag> validTags,
                               List<InvalidJavadocTag> invalidTags) {
    }

    private enum JavadocTagType {

        BLOCK,
        INLINE,
        ALL,

    }

}
