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

package com.puppycrawl.tools.checkstyle.api;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;

public class FileContentsTest {

    /**
     * Verifies the file name of the text. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testTextFileName() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Arrays.asList("123", "456")));

        assertWithMessage("Invalid file name")
                .that(fileContents.getText().getFile().getName())
                .isEqualTo("filename");
        assertWithMessage("Invalid array")
                .that(fileContents.getLines())
                .isEqualTo(new String[] {"123", "456"});
        assertWithMessage("Invalid file name")
                .that(fileContents.getFileName())
                .isEqualTo("filename");
    }

    /**
     * Verifies the blank line detection. A verify method is not used, as the class is used directly
     * and no check runs over a file.
     */
    @Test
    public void testIsLineBlank() {
        assertWithMessage("Invalid result")
                .that(new FileContents(
                        new FileText(new File("filename"), Collections.singletonList("123")))
                                .lineIsBlank(0))
                .isFalse();
        assertWithMessage("Invalid result")
                .that(new FileContents(new FileText(new File("filename"),
                        Collections.singletonList("")))
                        .lineIsBlank(0))
                .isTrue();
    }

    /**
     * Verifies the comment line detection. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testLineIsComment() {
        assertWithMessage("Invalid result")
                .that(new FileContents(
                        new FileText(new File("filename"), Collections.singletonList("123")))
                                .lineIsComment(0))
                .isFalse();
        assertWithMessage("Invalid result")
                .that(new FileContents(
                        new FileText(new File("filename"), Collections.singletonList(" // abc")))
                                .lineIsComment(0))
                .isTrue();
    }

    /**
     * Verifies the deprecated line accessor. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testDeprecatedAbbreviatedMethod() {
        // just to make UT coverage 100%
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Arrays.asList("123", "456")));
        fileContents.reportSingleLineComment(1, 1);
        fileContents.reportBlockComment(1, 1, 1, 1);

        final Comment cppComment = new Comment(new String[] {"23"}, 1, 1, 2);
        final Comment cComment = new Comment(new String[] {"2"}, 1, 1, 1);
        final String lineComment = fileContents.getSingleLineComments().get(1).toString();
        assertWithMessage("Invalid cpp comment")
                .that(lineComment)
                .isEqualTo(cppComment.toString());
        final String blockComment = fileContents.getBlockComments().get(1).getFirst().toString();
        assertWithMessage("Invalid c comment")
                .that(blockComment)
                .isEqualTo(cComment.toString());
    }

    /**
     * Verifies a range that does not intersect a single line comment. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     */
    @Test
    public void testSinglelineCommentNotIntersect() {
        // just to make UT coverage 100%
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("  //  ")));
        fileContents.reportSingleLineComment(1, 2);
        assertWithMessage("Should return false when there is no intersection")
                .that(fileContents.hasIntersectionWithComment(1, 0, 1, 1))
                .isFalse();
    }

    /**
     * Verifies the intersection with a single line comment. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testSinglelineCommentIntersect() {
        // just to make UT coverage 100%
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("  //   ")));
        fileContents.reportSingleLineComment("type", 1, 2);
        assertWithMessage("Should return true when comments intersect")
                .that(fileContents.hasIntersectionWithComment(1, 5, 1, 6))
                .isTrue();
    }

    /**
     * Verifies how a single line comment after spaces is reported. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     */
    @Test
    public void testReportCppComment() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("   //  ")));
        fileContents.reportSingleLineComment(1, 2);
        final Map<Integer, TextBlock> cppComments = fileContents.getSingleLineComments();

        assertWithMessage("Invalid comment")
                .that(cppComments.get(1).toString())
                .isEqualTo(new Comment(new String[] {" //  "}, 2, 1, 6).toString());
    }

    /**
     * Verifies the intersection with a single line comment. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testHasIntersectionWithSingleLineComment() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Arrays.asList("     ", "  //test   ",
                        "  //test   ", "  //test   ")));
        fileContents.reportSingleLineComment(4, 4);

        assertWithMessage("Should return true when comments intersect")
                .that(fileContents.hasIntersectionWithComment(1, 3, 4, 6))
                .isTrue();
    }

    /**
     * Verifies how a single line comment is reported. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     */
    @Test
    public void testReportComment() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("  //   ")));
        fileContents.reportBlockComment("type", 1, 2, 1, 2);
        final Map<Integer, List<TextBlock>> comments = fileContents.getBlockComments();

        assertWithMessage("Invalid comment")
                .that(comments.get(1).getFirst().toString())
                .isEqualTo(new Comment(new String[] {"/"}, 2, 1, 2).toString());
    }

    /**
     * Verifies how a block comment on one line is reported. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testReportBlockCommentSameLine() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("/* a */ /* b */ ")));
        fileContents.reportBlockComment("type", 1, 0, 1, 6);
        fileContents.reportBlockComment("type", 1, 8, 1, 14);
        final Map<Integer, List<TextBlock>> comments = fileContents.getBlockComments();

        assertWithMessage("Invalid comment")
                .that(comments.get(1).toString())
                .isEqualTo(Arrays.asList(
                    new Comment(new String[] {"/* a */"}, 0, 1, 6),
                    new Comment(new String[] {"/* b */"}, 8, 1, 14)
                ).toString());
    }

    /**
     * Verifies how a block comment spanning lines is reported. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testReportBlockCommentMultiLine() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Arrays.asList("/*", "c", "*/")));
        fileContents.reportBlockComment("type", 1, 0, 3, 1);
        final Map<Integer, List<TextBlock>> comments = fileContents.getBlockComments();

        assertWithMessage("Invalid comment")
                .that(comments.get(1).toString())
                .isEqualTo(Collections.singletonList(
                    new Comment(new String[] {"/*", "c", "*/"}, 0, 3, 1)).toString()
            );
    }

    /**
     * Verifies how a javadoc block comment is reported. A verify method is not used, as the class
     * is used directly and no check runs over a file.
     */
    @Test
    public void testReportBlockCommentJavadoc() {
        final FileContents fileContents = new FileContents(new FileText(new File("filename"),
                Arrays.asList("/** A */", "", "//", "/**/", "/* B */")));
        fileContents.reportBlockComment("type", 1, 0, 1, 7);
        fileContents.reportBlockComment("type", 4, 0, 4, 3);
        fileContents.reportBlockComment("type", 5, 0, 5, 6);

        assertWithMessage("Invalid comment")
                .that(fileContents.getJavadocBefore(1))
                .isNull();
        assertWithMessage("Invalid comment")
                .that(fileContents.getJavadocBefore(4).toString())
                .isEqualTo(new Comment(new String[] {"/** A */"}, 0, 1, 7).toString());
        assertWithMessage("Invalid comment")
                .that(fileContents.getJavadocBefore(5).toString())
                .isEqualTo(new Comment(new String[] {"/** A */"}, 0, 1, 7).toString());
        assertWithMessage("Invalid comment")
                .that(fileContents.getJavadocBefore(6).toString())
                .isEqualTo(new Comment(new String[] {"/** A */"}, 0, 1, 7).toString());
    }

    /**
     * Verifies the intersection with a block comment. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     */
    @Test
    public void testHasIntersectionWithBlockComment() {
        final FileContents fileContents = new FileContents(new FileText(new File("filename"),
                        Arrays.asList("  /* */    ", "    ", "  /* test   ", "  */  ", "   ")));
        fileContents.reportBlockComment(1, 2, 1, 5);
        fileContents.reportBlockComment(3, 2, 4, 2);

        assertWithMessage("Should return true when comments intersect")
                .that(fileContents.hasIntersectionWithComment(2, 2, 3, 6))
                .isTrue();
    }

    /**
     * Verifies the intersection with a block comment on another line. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     */
    @Test
    public void testHasIntersectionWithBlockComment2() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Arrays.asList("  /* */    ", "    ", " ")));
        fileContents.reportBlockComment(1, 2, 1, 5);

        assertWithMessage("Should return false when there is no intersection")
                .that(fileContents.hasIntersectionWithComment(2, 2, 3, 6))
                .isFalse();
    }

    /**
     * Verifies how a javadoc comment is reported. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testReportJavadocComment() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("  /** */   ")));
        fileContents.reportBlockComment(1, 2, 1, 6);
        final TextBlock comment = fileContents.getJavadocBefore(2);

        assertWithMessage("Invalid comment")
                .that(comment.toString())
                .isEqualTo(new Comment(new String[] {"/** *"}, 2, 1, 6).toString());
    }

    /**
     * Verifies how a javadoc comment after spaces is reported. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testReportJavadocComment2() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("  /** */   ")));
        fileContents.reportBlockComment(1, 2, 1, 6);
        final TextBlock comment = fileContents.getJavadocBefore(2);

        assertWithMessage("Invalid comment")
                .that(comment.toString())
                .isEqualTo(new Comment(new String[] {"/** *"}, 2, 1, 6).toString());
    }

    /**
     * Verifies that a package info file is recognized. A verify method is not used, as the class is
     * used directly and no check runs over a file.
     *
     * @deprecated this test covers deprecated API.
     */
    @Deprecated(since = "10.2")
    @Test
    public void testInPackageInfo() {
        final FileContents fileContents = new FileContents(new FileText(
                new File("package-info.java"),
                Collections.singletonList("  //   ")));

        assertWithMessage("Should return true when in package info")
                .that(fileContents.inPackageInfo())
                .isTrue();
    }

    /**
     * Verifies that a file only ending like package info is not one. A verify method is not used,
     * as the class is used directly and no check runs over a file.
     *
     * @deprecated this test covers deprecated API.
     */
    @Deprecated(since = "10.2")
    @Test
    public void testNotInPackageInfo() {
        final FileContents fileContents = new FileContents(new FileText(
                new File("some-package-info.java"),
                Collections.singletonList("  //   ")));

        assertWithMessage("Should return false when not in package info")
                .that(fileContents.inPackageInfo())
                .isFalse();
    }

    /**
     * Verifies that no javadoc is found before a blank line. A verify method is not used, as the
     * class is used directly and no check runs over a file.
     */
    @Test
    public void testGetJavadocBefore() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.singletonList("    ")));
        final Map<Integer, TextBlock> javadoc = new HashMap<>();
        javadoc.put(0, new Comment(new String[] {"// "}, 2, 1, 2));
        TestUtil.setInternalState(fileContents, "javadocComments", javadoc);
        final TextBlock javadocBefore = fileContents.getJavadocBefore(2);

        assertWithMessage("Invalid before javadoc")
                .that(javadocBefore.toString())
                .isEqualTo(new Comment(new String[] {"// "}, 2, 1, 2).toString());
    }

    /**
     * Pure unit test is used because this deprecated API is not covered by input-based checks.
     */
    @Test
    public void testGetJavadocBeforeSkipsIndentedBlockComment() {
        final List<String> lines = Arrays.asList(
                "final class Holder {",
                "  /** Javadoc. */",
                "  /* Block.",
                "   */   ",
                "  void method() {}",
                "}");
        final FileContents fileContents = createFileContents(lines);
        reportBlockComment(fileContents, lines, 2, 2);
        reportBlockComment(fileContents, lines, 3, 4);

        assertWithMessage("Should skip full-line block comment before declaration")
                .that(fileContents.getJavadocBefore(5).toString())
                .isEqualTo(new Comment(new String[] {"/** Javadoc. */"}, 2, 2, 16)
                        .toString());
    }

    /**
     * Pure unit test is used because this deprecated API is not covered by input-based checks.
     */
    @Test
    public void testGetJavadocBeforeSkipsBlockCommentButNotCodeBeforeIt() {
        final List<String> lines = Arrays.asList(
                "final class Holder {",
                "  /** Javadoc. */",
                "  int field;",
                "  /* Block. */",
                "  void method() {}",
                "}");
        final FileContents fileContents = createFileContents(lines);
        reportBlockComment(fileContents, lines, 2, 2);
        reportBlockComment(fileContents, lines, 4, 4);

        assertWithMessage("Should stop searching on code before block comment")
                .that(fileContents.getJavadocBefore(5))
                .isNull();
    }

    /**
     * Pure unit test is used because this deprecated API is not covered by input-based checks.
     */
    @Test
    public void testGetJavadocBeforeDoesNotSkipCodeAfterBlockComment() {
        final List<String> lines = Arrays.asList(
                "final class Holder {",
                "  /** Javadoc. */",
                "  /* Block. */",
                "  int field;",
                "  void method() {}",
                "}");
        final FileContents fileContents = createFileContents(lines);
        reportBlockComment(fileContents, lines, 2, 2);
        reportBlockComment(fileContents, lines, 3, 3);

        assertWithMessage("Should stop searching on code after block comment")
                .that(fileContents.getJavadocBefore(5))
                .isNull();
    }

    /**
     * Pure unit test is used because this deprecated API is not covered by input-based checks.
     */
    @Test
    public void testGetJavadocBeforeDoesNotSkipBlockCommentWithCodeBeforeIt() {
        final List<String> lines = Arrays.asList(
                "final class Holder {",
                "  /** Javadoc. */",
                "  int field; /* Block.",
                "   */",
                "  void method() {}",
                "}");
        final FileContents fileContents = createFileContents(lines);
        reportBlockComment(fileContents, lines, 2, 2);
        reportBlockComment(fileContents, lines, 3, 4);

        assertWithMessage("Should stop searching on block comment with code before it")
                .that(fileContents.getJavadocBefore(5))
                .isNull();
    }

    /**
     * Pure unit test is used because this deprecated API is not covered by input-based checks.
     */
    @Test
    public void testGetJavadocBeforeDoesNotSkipBlockCommentWithCodeAfterIt() {
        final List<String> lines = Arrays.asList(
                "final class Holder {",
                "  /** Javadoc. */",
                "  /* Block.",
                "   */ int field;",
                "  void method() {}",
                "}");
        final FileContents fileContents = createFileContents(lines);
        reportBlockComment(fileContents, lines, 2, 2);
        reportBlockComment(fileContents, lines, 3, 4);

        assertWithMessage("Should stop searching on block comment with code after it")
                .that(fileContents.getJavadocBefore(5))
                .isNull();
    }

    /**
     * Pure unit test is used because this deprecated API is not covered by input-based checks.
     */
    @Test
    public void testGetJavadocBeforeDoesNotTreatJavadocAsBlockComment() {
        final List<String> lines = Arrays.asList(
                "final class Holder {",
                "  int field;",
                "  /** Javadoc. */",
                "  /* Block. */",
                "  void method() {}",
                "}");
        final FileContents fileContents = createFileContents(lines);
        reportBlockComment(fileContents, lines, 3, 3);
        reportBlockComment(fileContents, lines, 4, 4);

        assertWithMessage("Should stop searching at the closest Javadoc comment")
                .that(fileContents.getJavadocBefore(5).toString())
                .isEqualTo(new Comment(new String[] {"/** Javadoc. */"}, 2, 3, 16)
                        .toString());
    }

    /**
     * Verifies that a block comment is extracted. A verify method is not used, as the class is used
     * directly and no check runs over a file.
     */
    @Test
    public void testExtractBlockComment() {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Arrays.asList("   ", "    ", "  /* test   ",
                        "  */  ", "   ")));
        fileContents.reportBlockComment(3, 2, 4, 2);
        final Map<Integer, List<TextBlock>> blockComments =
            fileContents.getBlockComments();
        final String[] text = blockComments.get(3).getFirst().getText();

        assertWithMessage("Invalid comment text")
                .that(text)
                .isEqualTo(new String[] {"/* test   ", "  *"});
    }

    /**
     * Verifies that empty contents have no intersecting comment. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testHasIntersectionEarlyOut() throws Exception {
        final FileContents fileContents = new FileContents(
                new FileText(new File("filename"), Collections.emptyList()));
        final Map<Integer, List<TextBlock>> clangComments = TestUtil.getInternalStateMapIntegerList(
                fileContents, "clangComments");
        final TextBlock textBlock = new Comment(new String[] {""}, 1, 1, 1);
        clangComments.put(1, Collections.singletonList(textBlock));
        clangComments.put(2, Collections.emptyList());

        assertWithMessage("Invalid results")
                .that(TestUtil.invokeMethod(fileContents,
                        "hasIntersectionWithBlockComment", Boolean.class, 1, 1, 1, 1))
                .isTrue();
    }

    /**
     * Verifies that the returned single line comments cannot be changed. A verify method is not
     * used, as the class is used directly and no check runs over a file.
     */
    @Test
    public void testUnmodifiableGetSingleLineComment() {
        final FileContents cppComments = new FileContents(new FileText(new File("filename"),
                Arrays.asList("// comment ", " A + B ", " ")));
        cppComments.reportSingleLineComment(1, 0);
        final Map<Integer, TextBlock> comments = cppComments.getSingleLineComments();
        final Exception ex = getExpectedThrowable(UnsupportedOperationException.class,
                () -> comments.remove(0));
        assertWithMessage("Exception message not expected")
                .that(ex.getClass())
                .isEqualTo(UnsupportedOperationException.class);
    }

    /**
     * Verifies that the returned block comments cannot be changed. A verify method is not used, as
     * the class is used directly and no check runs over a file.
     */
    @Test
    public void testUnmodifiableGetBlockComments() {
        final FileContents clangComments = new FileContents(new FileText(new File("filename"),
                Arrays.asList("/* comment ", " ", " comment */")));
        clangComments.reportBlockComment(1, 0, 3, 9);
        final Map<Integer, List<TextBlock>> comments = clangComments.getBlockComments();
        final Exception ex = getExpectedThrowable(UnsupportedOperationException.class,
                () -> comments.remove(0));
        assertWithMessage("Exception message not expected")
                .that(ex.getClass())
                .isEqualTo(UnsupportedOperationException.class);
    }

    private static FileContents createFileContents(List<String> lines) {
        return new FileContents(new FileText(new File("filename"), lines));
    }

    private static void reportBlockComment(FileContents fileContents, List<String> lines,
            int startLineNo, int endLineNo) {
        final int startColNo = lines.get(startLineNo - 1).indexOf("/*");
        final int endColNo = lines.get(endLineNo - 1).indexOf("*/") + 1;
        fileContents.reportBlockComment(startLineNo, startColNo, endLineNo, endColNo);
    }

}
