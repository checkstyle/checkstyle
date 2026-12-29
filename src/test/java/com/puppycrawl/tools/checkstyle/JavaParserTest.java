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

package com.puppycrawl.tools.checkstyle;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocContentLocationCheck.MSG_JAVADOC_CONTENT_SECOND_LINE;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.itsallcode.io.Capturable;
import org.itsallcode.junit.sysextensions.SystemErrGuard;
import org.itsallcode.junit.sysextensions.SystemErrGuard.SysErr;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocContentLocationCheck;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

@ExtendWith(SystemErrGuard.class)
public class JavaParserTest extends AbstractModuleTestSupport {

    @TempDir
    public File temporaryFolder;

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/javaparser";
    }

    @Test
    public void testIsProperUtilsClass() throws ReflectiveOperationException {
        assertWithMessage("Constructor is not private")
                .that(TestUtil.isUtilsClassHasPrivateConstructor(JavaParser.class))
                .isTrue();
    }

    @Test
    public void testNullRootWithComments() {
        assertWithMessage("Invalid return root")
            .that(JavaParser.appendHiddenCommentNodes(null))
            .isNull();
    }

    @Test
    public void testAppendHiddenBlockCommentNodes() throws Exception {
        final DetailAST root =
            JavaParser.parseFile(new File(getPath("InputJavaParserHiddenComments.java")),
                JavaParser.Options.WITH_COMMENTS);

        final Optional<DetailAST> blockComment = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.BLOCK_COMMENT_BEGIN);

        assertWithMessage("Block comment should be present")
                .that(blockComment.isPresent())
                .isTrue();

        final DetailAST comment = blockComment.orElseThrow();

        assertWithMessage("Unexpected line number")
            .that(comment.getLineNo())
            .isEqualTo(3);
        assertWithMessage("Unexpected column number")
            .that(comment.getColumnNo())
            .isEqualTo(0);
        assertWithMessage("Unexpected comment content")
            .that(comment.getText())
            .isEqualTo("/*");

        final DetailAST commentContent = comment.getFirstChild();
        final DetailAST commentEnd = comment.getLastChild();

        assertWithMessage("Unexpected line number")
            .that(commentContent.getLineNo())
            .isEqualTo(3);
        assertWithMessage("Unexpected column number")
            .that(commentContent.getColumnNo())
            .isEqualTo(2);
        assertWithMessage("Unexpected line number")
            .that(commentEnd.getLineNo())
            .isEqualTo(9);
        assertWithMessage("Unexpected column number")
            .that(commentEnd.getColumnNo())
            .isEqualTo(1);
    }

    @Test
    public void testAppendHiddenSingleLineCommentNodes() throws Exception {
        final DetailAST root =
            JavaParser.parseFile(new File(getPath("InputJavaParserHiddenComments.java")),
                JavaParser.Options.WITH_COMMENTS);

        final Optional<DetailAST> singleLineComment = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.SINGLE_LINE_COMMENT);
        assertWithMessage("Single line comment should be present")
            .that(singleLineComment.isPresent())
            .isTrue();

        final DetailAST comment = singleLineComment.orElseThrow();

        assertWithMessage("Unexpected line number")
            .that(comment.getLineNo())
            .isEqualTo(13);
        assertWithMessage("Unexpected column number")
            .that(comment.getColumnNo())
            .isEqualTo(0);
        assertWithMessage("Unexpected comment content")
            .that(comment.getText())
            .isEqualTo("//");

        final DetailAST commentContent = comment.getFirstChild();

        assertWithMessage("Unexpected token type")
            .that(commentContent.getType())
            .isEqualTo(TokenTypes.COMMENT_CONTENT);
        assertWithMessage("Unexpected line number")
            .that(commentContent.getLineNo())
            .isEqualTo(13);
        assertWithMessage("Unexpected column number")
            .that(commentContent.getColumnNo())
            .isEqualTo(2);
        assertWithMessage("Unexpected comment content")
                .that(commentContent.getText())
                .startsWith(" inline comment");
    }

    @Test
    public void testAppendHiddenSingleLineCommentNodes2() throws Exception {
        final DetailAST root =
            JavaParser.parseFile(new File(getPath("InputJavaParserHiddenComments2.java")),
                JavaParser.Options.WITH_COMMENTS);

        final Optional<DetailAST> singleLineComment = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.SINGLE_LINE_COMMENT);
        assertWithMessage("Single line comment should be present")
                .that(singleLineComment.isPresent())
                .isTrue();

        final DetailAST comment = singleLineComment.orElseThrow();

        assertWithMessage("Unexpected line number")
            .that(comment.getLineNo())
            .isEqualTo(1);
        assertWithMessage("Unexpected column number")
            .that(comment.getColumnNo())
            .isEqualTo(4);
        assertWithMessage("Unexpected comment content")
            .that(comment.getText())
            .isEqualTo("//");

        final DetailAST commentContent = comment.getFirstChild();

        assertWithMessage("Unexpected token type")
            .that(commentContent.getType())
            .isEqualTo(TokenTypes.COMMENT_CONTENT);
        assertWithMessage("Unexpected line number")
            .that(commentContent.getLineNo())
            .isEqualTo(1);
        assertWithMessage("Unexpected column number")
            .that(commentContent.getColumnNo())
            .isEqualTo(6);
        assertWithMessage("Unexpected comment content")
                .that(commentContent.getText())
                .startsWith(" indented comment");
    }

    @Test
    public void testDontAppendCommentNodes() throws Exception {
        final DetailAST root =
            JavaParser.parseFile(new File(getPath("InputJavaParserHiddenComments.java")),
                JavaParser.Options.WITHOUT_COMMENTS);

        final Optional<DetailAST> singleLineComment = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.SINGLE_LINE_COMMENT);
        assertWithMessage("Single line comment should be present")
                .that(singleLineComment.isPresent())
                .isFalse();
    }

    @Test
    public void testParseException() throws Exception {
        final File input = new File(getNonCompilablePath("InputJavaParser.java"));
        try {
            JavaParser.parseFile(input, JavaParser.Options.WITH_COMMENTS);
            assertWithMessage("exception expected").fail();
        }
        catch (CheckstyleException exc) {
            assertWithMessage("Invalid exception message")
                .that(exc.toString())
                .isEqualTo(CheckstyleException.class.getName()
                            + ": IllegalStateException occurred while parsing file "
                            + input.getAbsolutePath() + ".");
            assertWithMessage("Invalid class")
                .that(exc.getCause())
                .isInstanceOf(IllegalStateException.class);
            assertWithMessage("Invalid exception message")
                .that(exc.getCause().toString())
                .isEqualTo(IllegalStateException.class.getName()
                            + ": 2:9: no viable alternative at input 'classDa{'");
        }
    }

    @Test
    public void testComments() throws Exception {
        final DetailAST root =
            JavaParser.parseFile(new File(getPath("InputJavaParserHiddenComments3.java")),
                JavaParser.Options.WITH_COMMENTS);
        final CountComments counter = new CountComments(root);

        assertWithMessage("Invalid line comments")
            .that(counter.lineComments)
            .isEqualTo(Arrays.asList("1,4", "6,4", "9,0"));
        assertWithMessage("Invalid block comments")
            .that(counter.blockComments)
            .isEqualTo(Arrays.asList("5,4", "8,0"));
    }

    @Test
    public void testJava14TextBlocks() throws Exception {
        final DetailAST root =
            JavaParser.parseFile(new File(
                    getPath("InputJavaParserTextBlocks.java")),
                JavaParser.Options.WITHOUT_COMMENTS);

        final Optional<DetailAST> textBlockContent = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.TEXT_BLOCK_CONTENT);

        assertWithMessage("Text block content should be present")
                .that(textBlockContent.isPresent())
                .isTrue();

        final DetailAST content = textBlockContent.orElseThrow();
        final String expectedContents = "\n                 string";

        assertWithMessage("Unexpected line number")
            .that(content.getLineNo())
            .isEqualTo(5);
        assertWithMessage("Unexpected column number")
            .that(content.getColumnNo())
            .isEqualTo(32);
        assertWithMessage("Unexpected text block content")
            .that(content.getText())
            .isEqualTo(expectedContents);
    }

    @Test
    public void testNoFreezeOnDeeplyNestedLambdas() throws Exception {
        final File file =
                new File(getNonCompilablePath("InputJavaParserNoFreezeOnDeeplyNestedLambdas.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport1() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport1.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport2() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport2.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport3() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport3.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport4() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport4.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport5() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport5.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport6() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport6.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport7() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport7.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport8() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport8.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport9() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport9.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport10() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport10.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport11() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport11.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport12() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport12.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport13() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport13.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport14() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport14.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport15() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport15.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    @Test
    public void testFullJavaIdentifierSupport16() throws Exception {
        final File file =
                new File(getPath("InputJavaParserFullJavaIdentifierSupport16.java"));
        assertWithMessage("File parsing should complete successfully.")
                .that(JavaParser.parseFile(file, JavaParser.Options.WITH_COMMENTS))
                .isNotNull();
    }

    /**
     * Tests that unicode escapes in identifiers are decoded to the characters
     * they denote, so the AST carries the real identifier names.
     */
    @Test
    public void testUnicodeEscapesInIdentifiers() throws Exception {
        final DetailAST root = JavaParser.parseFile(
                new File(getPath("InputJavaParserUnicodeEscapesInIdentifiers.java")),
                JavaParser.Options.WITHOUT_COMMENTS);

        final List<String> declaredNames = new ArrayList<>();
        final List<String> identifierTexts = new ArrayList<>();
        collectIdentifierData(root, declaredNames, identifierTexts);

        final String supplementaryLetter = Character.toString(0x1_0400);
        final String combiningAccent = Character.toString(0x1_D17B);
        assertWithMessage("Unexpected names decoded from unicode escapes")
            .that(declaredNames)
            .containsExactly("abc", "bcd", "multipleEscapes", supplementaryLetter + "abc",
                    "def" + supplementaryLetter, supplementaryLetter + combiningAccent,
                    "a1b", "a" + combiningAccent + "B", "$abc",
                    "foo", "param", "localHolder");
        assertWithMessage("No identifier should keep a raw unicode escape")
            .that(identifierTexts.stream().anyMatch(text -> text.indexOf('\\') >= 0))
            .isFalse();

        final Optional<DetailAST> firstVariable = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.VARIABLE_DEF);
        final DetailAST name = findFirstIdentChild(firstVariable.orElseThrow());
        assertWithMessage("Unexpected name of first variable")
            .that(name.getText())
            .isEqualTo("abc");
        assertWithMessage("Identifier should point at the start of the raw escape")
            .that(name.getLineNo())
            .isEqualTo(5);
        assertWithMessage("Identifier should point at the start of the raw escape")
            .that(name.getColumnNo())
            .isEqualTo(8);
    }

    /**
     * Tests that unicode escapes inside literals and comments are left as they
     * are, only identifiers are decoded.
     */
    @Test
    public void testUnicodeEscapesInLiteralsAndCommentsAreNotDecoded() throws Exception {
        final DetailAST root = JavaParser.parseFile(
                new File(getPath("InputJavaParserUnicodeEscapesInLiteralsAndComments.java")),
                JavaParser.Options.WITH_COMMENTS);

        final Optional<DetailAST> stringLiteral = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.STRING_LITERAL);
        assertWithMessage("String literal should keep its raw escaped text")
            .that(stringLiteral.orElseThrow().getText())
            .isEqualTo("\"a\\u0061b\"");

        final Optional<DetailAST> charLiteral = TestUtil.findTokenInAstByPredicate(root,
            ast -> ast.getType() == TokenTypes.CHAR_LITERAL);
        assertWithMessage("Char literal should keep its raw escaped text")
            .that(charLiteral.orElseThrow().getText())
            .isEqualTo("'\\u0061'");
    }

    /**
     * Tests that a malformed unicode escape in an identifier makes parsing
     * fail with a {@code CheckstyleException} instead of being silently accepted,
     * including a malformed escape at the end of an identifier.
     */
    @Test
    public void testUnicodeEscapesBrokenIdentifier(@SysErr Capturable systemErr)
            throws Exception {
        systemErr.captureMuted();
        final List<String> brokenDeclarations = Arrays.asList(
                "void m\\u006xylophone() { }",
                "int a\\u006x = 1;",
                "void m\\u006x() { }",
                "int a\\u006 = 1;",
                "int a\\u0061\\u006x = 1;",
                "int i = \\u;",
                "int `a = 1;");
        for (int index = 0; index < brokenDeclarations.size(); index++) {
            final File input = new File(temporaryFolder,
                    "InputJavaParserUnicodeEscapesBroken" + index + ".java");
            final String content =
                    "// non-compiled syntax: bad file for testing\n"
                            + "public class InputJavaParserUnicodeEscapesBroken" + index
                            + " {\n    " + brokenDeclarations.get(index) + "\n}\n";
            Files.writeString(input.toPath(), content);
            try {
                JavaParser.parseFile(input, JavaParser.Options.WITHOUT_COMMENTS);
                assertWithMessage("exception expected for " + brokenDeclarations.get(index))
                        .fail();
            }
            catch (CheckstyleException exc) {
                assertWithMessage("Invalid exception message")
                    .that(exc.toString())
                    .isEqualTo(CheckstyleException.class.getName()
                                + ": IllegalStateException occurred while parsing file "
                                + input.getAbsolutePath() + ".");
            }
        }
        assertWithMessage("Lexer errors should not be printed to the console")
            .that(systemErr.getCapturedData())
            .isEmpty();
    }

    /**
     * Tests that a unicode escape decoding to a character that may not appear
     * in an identifier at that position makes parsing fail, like javac.
     */
    @Test
    public void testUnicodeEscapesInvalidIdentifierCharacters() throws Exception {
        final List<String> invalidDeclarations = Arrays.asList(
                "int \\u0031abc;",
                "int a\\u002eB;",
                "int \\uD834\\uDD7Bark;",
                "int \\uD801abc;",
                "int \\uD801;",
                "int \\uDC00abc;",
                "int \\uD801\\u0061lone;",
                "int a\\u0020b;",
                "int \\u002eAbc;",
                "int \\u0069f;",
                "int tr\\u0075e;",
                "int n\\u0075ll;",
                "int cl\\u0061ss;",
                "int \\u005f;");
        final String invalidCharacter = "decodes to a character that is not valid there";
        final String loneSurrogate = "decodes to a lone surrogate";
        final String reservedWord = "decodes to the reserved word";
        final List<String> expectedReasons = Arrays.asList(
                invalidCharacter, invalidCharacter, invalidCharacter, loneSurrogate,
                loneSurrogate, invalidCharacter, loneSurrogate, invalidCharacter,
                invalidCharacter, reservedWord, reservedWord, reservedWord, reservedWord,
                reservedWord);
        for (int index = 0; index < invalidDeclarations.size(); index++) {
            final File input = new File(temporaryFolder,
                    "InputJavaParserUnicodeEscapesInvalid" + index + ".java");
            final String content =
                    "// non-compiled syntax: bad file for testing\n"
                            + "public class InputJavaParserUnicodeEscapesInvalid" + index
                            + " {\n    " + invalidDeclarations.get(index) + "\n}\n";
            Files.writeString(input.toPath(), content);
            try {
                JavaParser.parseFile(input, JavaParser.Options.WITHOUT_COMMENTS);
                assertWithMessage("exception expected for " + invalidDeclarations.get(index))
                        .fail();
            }
            catch (CheckstyleException exc) {
                assertWithMessage("Invalid exception message")
                    .that(exc.toString())
                    .isEqualTo(CheckstyleException.class.getName()
                                + ": IllegalStateException occurred while parsing file "
                                + input.getAbsolutePath() + ".");
                assertWithMessage("Cause should carry line and column")
                    .that(exc.getCause().getMessage())
                    .contains("3:8");
                assertWithMessage("Cause should name the rejection reason")
                    .that(exc.getCause().getMessage())
                    .contains(expectedReasons.get(index));
            }
        }
        final File contextual = new File(temporaryFolder,
                "InputJavaParserUnicodeEscapesContextual.java");
        Files.writeString(contextual.toPath(),
                """
                public class InputJavaParserUnicodeEscapesContextual {
                    int v\\u0061r;
                    int re\\u0063ord;
                }
                """);
        JavaParser.parseFile(contextual, JavaParser.Options.WITHOUT_COMMENTS);
    }

    private static void collectIdentifierData(DetailAST ast, List<String> declaredNames,
                                              List<String> identifierTexts) {
        DetailAST current = ast;
        while (current != null) {
            if (current.getType() == TokenTypes.IDENT) {
                identifierTexts.add(current.getText());
            }
            if (current.getType() == TokenTypes.VARIABLE_DEF
                    || current.getType() == TokenTypes.PARAMETER_DEF) {
                declaredNames.add(findFirstIdentChild(current).getText());
            }
            DetailAST child = current.getFirstChild();
            while (current != null && child == null) {
                child = current.getNextSibling();
                current = current.getParent();
            }
            current = child;
        }
    }

    private static DetailAST findFirstIdentChild(DetailAST ast) {
        DetailAST result = null;
        DetailAST child = ast.getFirstChild();
        while (child != null && result == null) {
            if (child.getType() == TokenTypes.IDENT) {
                result = child;
            }
            child = child.getNextSibling();
        }
        return result;
    }

    @Test
    public void testReturnValueOfAppendHiddenCommentNodes()
            throws Exception {
        final String[] expected = {
            "9:1: " + getCheckMessage(JavadocContentLocationCheck.class,
                    MSG_JAVADOC_CONTENT_SECOND_LINE),
        };
        verifyWithInlineConfigParser(
                getPath("InputJavaParserHiddenComments4.java"), expected);
    }

    private static final class CountComments {

        private final List<String> lineComments = new ArrayList<>();
        private final List<String> blockComments = new ArrayList<>();

        private CountComments(DetailAST root) {
            forEachChild(root);
        }

        private void forEachChild(DetailAST root) {
            for (DetailAST ast = root; ast != null; ast = ast.getNextSibling()) {
                if (ast.getType() == TokenTypes.SINGLE_LINE_COMMENT) {
                    lineComments.add(ast.getLineNo() + "," + ast.getColumnNo());
                }
                else if (ast.getType() == TokenTypes.BLOCK_COMMENT_BEGIN) {
                    blockComments.add(ast.getLineNo() + "," + ast.getColumnNo());
                }

                forEachChild(ast.getFirstChild());
            }
        }

    }

}
