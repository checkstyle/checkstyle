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

package com.puppycrawl.tools.checkstyle.checks;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.checks.coding.UnusedLocalVariableCheck.MSG_UNUSED_LOCAL_VARIABLE;
import static com.puppycrawl.tools.checkstyle.checks.sizes.LineLengthCheck.MSG_KEY;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.DetailAstImpl;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.api.Violation;
import com.puppycrawl.tools.checkstyle.checks.coding.HiddenFieldCheck;
import com.puppycrawl.tools.checkstyle.checks.coding.UnusedLocalVariableCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.ConstantNameCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck;
import com.puppycrawl.tools.checkstyle.checks.naming.MethodNameCheck;
import com.puppycrawl.tools.checkstyle.checks.sizes.LineLengthCheck;
import com.puppycrawl.tools.checkstyle.checks.sizes.ParameterNumberCheck;
import com.puppycrawl.tools.checkstyle.checks.whitespace.TypecastParenPadCheck;
import com.puppycrawl.tools.checkstyle.filters.SuppressWarningsFilter;
import com.puppycrawl.tools.checkstyle.internal.utils.TestUtil;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class SuppressWarningsHolderTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/checks/suppresswarningsholder";
    }

    @AfterEach
    public void cleanUp() {
        // clear cache that may have been set by tests

        new SuppressWarningsHolder().destroy();

        final Map<String, String> map = TestUtil.getInternalStaticStateMap(
                SuppressWarningsHolder.class, "CHECK_ALIAS_MAP");
        map.clear();
    }

    @Test
    public void testGet() {
        final SuppressWarningsHolder checkObj = new SuppressWarningsHolder();
        final int[] expected = {TokenTypes.ANNOTATION};
        assertWithMessage("Required token array differs from expected")
            .that(checkObj.getRequiredTokens())
            .isEqualTo(expected);
        assertWithMessage("Required token array differs from expected")
            .that(checkObj.getAcceptableTokens())
            .isEqualTo(expected);
    }

    @Test
    public void testOnComplexAnnotations() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(getPath("InputSuppressWarningsHolder.java"), expected);
    }

    @Test
    public void testOnComplexAnnotationsNonConstant() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(
                getNonCompilablePath("InputSuppressWarningsHolderNonConstant.java"), expected);
    }

    @Test
    public void testCustomAnnotation() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(getPath("InputSuppressWarningsHolder5.java"), expected);
    }

    @Test
    public void testAll() throws Exception {
        final String[] expected = {
            "21:23: "
                    + getCheckMessage(TypecastParenPadCheck.class,
                            TypecastParenPadCheck.MSG_WS_NOT_PRECEDED, ")"),
        };

        verifyWithInlineConfigParser(getPath("InputSuppressWarningsHolder6.java"), expected);
    }

    @Test
    public void testGetDefaultAlias() {
        assertWithMessage("Default alias differs from expected")
            .that(SuppressWarningsHolder.getDefaultAlias("TestName"))
            .isEqualTo("testname");
        assertWithMessage("Default alias differs from expected")
            .that(SuppressWarningsHolder.getDefaultAlias("TestNameCheck"))
            .isEqualTo("testname");
    }

    @Test
    public void testSetAliasListEmpty() {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();
        holder.setAliasList("");
        assertWithMessage("Empty alias list should not be set")
            .that(SuppressWarningsHolder.getAlias(""))
            .isEqualTo("");
    }

    @Test
    public void testSetAliasListCorrect() {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();
        holder.setAliasList("alias=value");
        assertWithMessage("Alias differs from expected")
            .that(SuppressWarningsHolder.getAlias("alias"))
            .isEqualTo("value");
    }

    @Test
    public void testSetAliasListWrong() {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();

        final IllegalArgumentException exc = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> holder.setAliasList("=SomeAlias"));
        assertWithMessage("Error message is unexpected")
            .that(exc.getMessage())
            .isEqualTo("'=' expected in alias list item: =SomeAlias");
    }

    @Test
    public void testAliasCombo() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineXmlConfig(getPath("InputSuppressWarningsHolderAlias3.java"), expected);
    }

    @Test
    public void testIsSuppressed() throws Exception {
        populateHolder("MockEntry", 100, 100, 350, 350);
        final AuditEvent event = createAuditEvent("check", 100, 10);

        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isFalse();
    }

    @Test
    public void testIsSuppressedByName() throws Exception {
        populateHolder("check", 100, 100, 350, 350);
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();
        final AuditEvent event = createAuditEvent("id", 110, 10);
        holder.setAliasList(MemberNameCheck.class.getName() + "=check");

        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isTrue();
    }

    @Test
    public void testIsSuppressedByModuleId() throws Exception {
        populateHolder("check", 100, 100, 350, 350);
        final AuditEvent event = createAuditEvent("check", 350, 350);

        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isTrue();
    }

    @Test
    public void testIsSuppressedAfterEventEnd() throws Exception {
        populateHolder("check", 100, 100, 350, 350);
        final AuditEvent event = createAuditEvent("check", 350, 352);

        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isFalse();
    }

    @Test
    public void testIsSuppressedAfterEventEnd2() throws Exception {
        populateHolder("check", 100, 100, 350, 350);
        final AuditEvent event = createAuditEvent("check", 400, 10);

        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isFalse();
    }

    @Test
    public void testIsSuppressedAfterEventStart() throws Exception {
        populateHolder("check", 100, 100, 350, 350);
        final AuditEvent event = createAuditEvent("check", 100, 100);

        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isTrue();
    }

    @Test
    public void testIsSuppressedAfterEventStart2() throws Exception {
        populateHolder("check", 100, 100, 350, 350);
        final AuditEvent event = createAuditEvent("check", 100, 0);

        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isTrue();
    }

    @Test
    public void testIsSuppressedWithAllArgument() throws Exception {
        setLastParsedFile("fileName");
        addEntry("all", 100, 100, 350, 350);

        final Checker source = new Checker();
        final Violation firstViolationForTest =
            new Violation(100, 10, null, null, null, "id", MemberNameCheck.class, "msg");
        final AuditEvent firstEventForTest =
            new AuditEvent(source, "fileName", firstViolationForTest);
        assertWithMessage("Event is suppressed")
                .that(SuppressWarningsHolder.isSuppressed(firstEventForTest))
                .isFalse();

        final Violation secondViolationForTest =
            new Violation(100, 150, null, null, null, "id", MemberNameCheck.class, "msg");
        final AuditEvent secondEventForTest =
            new AuditEvent(source, "fileName", secondViolationForTest);
        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(secondEventForTest))
                .isTrue();

        final Violation thirdViolationForTest =
            new Violation(200, 1, null, null, null, "id", MemberNameCheck.class, "msg");
        final AuditEvent thirdEventForTest =
            new AuditEvent(source, "fileName", thirdViolationForTest);
        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(thirdEventForTest))
                .isTrue();
    }

    /**
     * Reason of non-Input based testing:
     * the file name of an audit event depends on the base directory of the Checker,
     * so this test populates the holder directly and checks the file name forms
     * relative to the base directory, including a file outside of it.
     *
     * @throws Exception if an error occurs while populating the holder.
     */
    @Test
    public void testIsSuppressedWithFileNameRelativeToBasedir() throws Exception {
        final String parsedFile = Path.of("base", "dir", "File.java").toAbsolutePath().toString();
        setLastParsedFile(parsedFile);
        addEntry("check", 100, 100, 350, 350);

        final AuditEvent insideBasedir =
                createAuditEvent(Path.of("dir", "File.java").toString(), "check", 110, 10);
        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(insideBasedir))
                .isTrue();

        final AuditEvent outsideBasedir =
                createAuditEvent(Path.of("..", "dir", "File.java").toString(), "check", 110, 10);
        assertWithMessage("Event is not suppressed")
                .that(SuppressWarningsHolder.isSuppressed(outsideBasedir))
                .isTrue();

        final AuditEvent otherFile = createAuditEvent(
                Path.of("..", "dir", "File.properties").toString(), "check", 110, 10);
        assertWithMessage("Event is suppressed")
                .that(SuppressWarningsHolder.isSuppressed(otherFile))
                .isFalse();
    }

    /**
     * Reason of non-Input based testing:
     * two input files with the same name in different directories can not be
     * audited with an inline configuration, so this test populates the holder
     * directly with an absolute file name and checks an event of the other file.
     *
     * @throws Exception if an error occurs while populating the holder.
     */
    @Test
    public void testIsSuppressedInOtherFileWithSameName() throws Exception {
        final Path parsedFile = Path.of("base", "dir", "File.java").toAbsolutePath();
        setLastParsedFile(parsedFile.toString());
        addEntry("check", 100, 100, 350, 350);

        final String otherFile = parsedFile.getRoot().resolve(Path.of("dir", "File.java"))
                .toString();
        final AuditEvent event = createAuditEvent(otherFile, "check", 110, 10);
        assertWithMessage("Event is suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isFalse();
    }

    /**
     * Reason of non-Input based testing:
     * every audit of an input file parses that file first, so the state of the
     * holder before any file is parsed can only be checked directly.
     */
    @Test
    public void testIsSuppressedWithoutParsedFile() {
        final AuditEvent event = createAuditEvent("check", 110, 10);

        assertWithMessage("Event is suppressed")
                .that(SuppressWarningsHolder.isSuppressed(event))
                .isFalse();
    }

    @Test
    public void testSuppressionsInFileOutsideOfBasedir() throws Exception {
        final DefaultConfiguration treeWalkerConfig = createModuleConfig(TreeWalker.class);
        treeWalkerConfig.addChild(createModuleConfig(SuppressWarningsHolder.class));

        final DefaultConfiguration checkerConfig = createRootConfig(treeWalkerConfig);
        checkerConfig.addChild(createModuleConfig(SuppressWarningsFilter.class));
        checkerConfig.addChild(createModuleConfig(LineLengthCheck.class));

        final Path javaFile = Path.of(getPath("InputSuppressWarningsHolderNextFile.java"));
        // -@cs[CheckstyleTestMakeup] base directory is needed for a file outside of it
        checkerConfig.addProperty("basedir",
                javaFile.toAbsolutePath().resolveSibling("basedir").toString());

        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verify(createChecker(checkerConfig), javaFile.toString(),
                Path.of("..", javaFile.getFileName().toString()).toString(), expected);
    }

    @Test
    public void testSuppressionsDoNotApplyToNextFile() throws Exception {
        final List<String> expectedFromJavaFile = List.of();
        final List<String> expectedFromPropertiesFile = List.of(
            "19: " + getCheckMessage(LineLengthCheck.class, MSG_KEY, 80, 91));

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderNextFile.java"),
                getPath("InputSuppressWarningsHolderNextFile.properties"),
                expectedFromJavaFile, expectedFromPropertiesFile);
    }

    @Test
    public void testAnnotationInTry() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(getPath("InputSuppressWarningsHolder2.java"), expected);
    }

    @Test
    public void testEmptyAnnotation() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(getPath("InputSuppressWarningsHolder3.java"), expected);
    }

    @Test
    public void testGetAllAnnotationValuesWrongArg() {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();

        final DetailAstImpl methodDef = new DetailAstImpl();
        methodDef.setType(TokenTypes.METHOD_DEF);
        methodDef.setText("Method Def");
        methodDef.setLineNo(0);
        methodDef.setColumnNo(0);

        final DetailAstImpl lparen = new DetailAstImpl();
        lparen.setType(TokenTypes.LPAREN);

        final DetailAstImpl parent = new DetailAstImpl();
        parent.addChild(lparen);
        parent.addChild(methodDef);

        final ReflectiveOperationException exc1 = getExpectedThrowable(
                ReflectiveOperationException.class,
                () -> TestUtil.invokeVoidMethod(holder, "getAllAnnotationValues", parent));
        assertWithMessage("Error type is unexpected")
                .that(exc1)
                .hasCauseThat()
                .isInstanceOf(IllegalArgumentException.class);
        assertWithMessage("Error message is unexpected")
            .that(exc1)
            .hasCauseThat()
            .hasMessageThat()
            .isEqualTo("Unexpected AST: Method Def[0x0]");
    }

    @Test
    public void testGetAnnotationValuesWrongArg() {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();

        final DetailAstImpl methodDef = new DetailAstImpl();
        methodDef.setType(TokenTypes.METHOD_DEF);
        methodDef.setText("Method Def");
        methodDef.setLineNo(0);
        methodDef.setColumnNo(0);

        final ReflectiveOperationException exc2 = getExpectedThrowable(
                ReflectiveOperationException.class,
                () -> TestUtil.invokeVoidMethod(holder, "getAnnotationValues", methodDef));
        assertWithMessage("Error type is unexpected")
                .that(exc2)
                .hasCauseThat()
                .isInstanceOf(IllegalArgumentException.class);
        assertWithMessage("Error message is unexpected")
            .that(exc2)
            .hasCauseThat()
            .hasMessageThat()
            .isEqualTo("Expression or annotation array initializer AST expected: "
                    + "Method Def[0x0]");
    }

    @Test
    public void testGetAnnotationTargetWrongArg() {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();

        final DetailAstImpl methodDef = new DetailAstImpl();
        methodDef.setType(TokenTypes.METHOD_DEF);
        methodDef.setText("Method Def");

        final DetailAstImpl parent = new DetailAstImpl();
        parent.setType(TokenTypes.ASSIGN);
        parent.setText("Parent ast");
        parent.addChild(methodDef);
        parent.setLineNo(0);
        parent.setColumnNo(0);

        final ReflectiveOperationException exc3 = getExpectedThrowable(
                ReflectiveOperationException.class,
                () -> TestUtil.invokeVoidMethod(holder, "getAnnotationTarget", methodDef));
        assertWithMessage("Error type is unexpected")
                .that(exc3)
                .hasCauseThat()
                .isInstanceOf(IllegalArgumentException.class);
        assertWithMessage("Error message is unexpected")
            .that(exc3)
            .hasCauseThat()
            .hasMessageThat()
            .isEqualTo("Unexpected container AST: Parent ast[0x0]");
    }

    @Test
    public void testAstWithoutChildren() {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();
        final DetailAstImpl methodDef = new DetailAstImpl();
        methodDef.setType(TokenTypes.METHOD_DEF);

        final IllegalArgumentException exc4 = getExpectedThrowable(
                IllegalArgumentException.class,
                () -> holder.visitToken(methodDef));
        assertWithMessage("Error message is unexpected")
            .that(exc4.getMessage())
            .isEqualTo("Expected an identifier AST under " + methodDef);
    }

    @Test
    public void testAnnotationWithFullName() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(getPath("InputSuppressWarningsHolder4.java"), expected);
    }

    @Test
    public void testSuppressWarningsAsAnnotationProperty() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verifyWithInlineConfigParser(getPath("InputSuppressWarningsHolder7.java"), expected);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testClearState() throws Exception {
        final SuppressWarningsHolder check = new SuppressWarningsHolder();
        final File inputFile = Path.of(getPath("InputSuppressWarningsHolder.java")).toFile();
        check.setFileContents(new FileContents(new FileText(inputFile, List.of())));

        final Optional<DetailAST> annotationDef = TestUtil.findTokenInAstByPredicate(
                JavaParser.parseFile(
                    inputFile,
                    JavaParser.Options.WITHOUT_COMMENTS),
            ast -> ast.getType() == TokenTypes.ANNOTATION);

        assertWithMessage("Ast should contain ANNOTATION")
                .that(annotationDef.isPresent())
                .isTrue();
        assertWithMessage("State is not cleared on beginTree")
                .that(TestUtil.isStatefulFieldClearedDuringBeginTree(check,
                        annotationDef.orElseThrow(), "ENTRIES",
                        entries -> ((ThreadLocal<List<Object>>) entries).get().isEmpty()))
                .isTrue();
    }

    private static void populateHolder(String checkName, int firstLine,
                                                         int firstColumn, int lastLine,
                                                         int lastColumn)
            throws Exception {
        setLastParsedFile("filename");
        addEntry(checkName, firstLine, firstColumn, lastLine, lastColumn);
    }

    private static void setLastParsedFile(String fileName) {
        final SuppressWarningsHolder holder = new SuppressWarningsHolder();
        holder.setFileContents(
                new FileContents(new FileText(Path.of(fileName).toFile(), List.of())));
        holder.beginTree(null);
    }

    private static void addEntry(String checkName, int firstLine, int firstColumn,
                                 int lastLine, int lastColumn)
            throws Exception {
        final Class<?> entry = Class
                .forName("com.puppycrawl.tools.checkstyle.checks.SuppressWarningsHolder$Entry");

        final Object entryInstance = TestUtil.instantiate(entry, checkName, firstLine,
                firstColumn, lastLine, lastColumn);

        final ThreadLocal<List<Object>> entries = TestUtil
                .getInternalStaticStateThreadLocal(SuppressWarningsHolder.class,
                        "ENTRIES");
        entries.get().add(entryInstance);
    }

    private static AuditEvent createAuditEvent(String moduleId, int line, int column) {
        return createAuditEvent("filename", moduleId, line, column);
    }

    private static AuditEvent createAuditEvent(String fileName, String moduleId, int line,
                                               int column) {
        final Checker source = new Checker();
        final Violation violation = new Violation(line, column, null, null, null,
                moduleId, MemberNameCheck.class, "violation");
        return new AuditEvent(source, fileName, violation);
    }

    @Test
    public void testSuppressWarningsTextBlocks() throws Exception {
        final String pattern = "^[a-z][a-zA-Z0-9]*$";

        final String[] expected = {
            "31:12: " + getCheckMessage(MemberNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "STRING3", pattern),
            "33:12: " + getCheckMessage(MemberNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "STRING4", pattern),
            "61:12: " + getCheckMessage(MemberNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "STRING8", pattern),
            };

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderTextBlocks.java"), expected);

    }

    @Test
    public void testWithAndWithoutCheckSuffixDifferentCases() throws Exception {
        final String pattern = "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$";
        final String[] expected = {
            "20:30: " + getCheckMessage(ConstantNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "a", pattern),
        };

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderWithAndWithoutCheckSuffixDifferentCases.java"),
                expected);
    }

    @Test
    public void testAliasList() throws Exception {
        final String[] expected = {
            "19:17: " + getCheckMessage(ParameterNumberCheck.class,
                    ParameterNumberCheck.MSG_KEY, 7, 8),
            "31:17: " + getCheckMessage(ParameterNumberCheck.class,
                    ParameterNumberCheck.MSG_KEY, 7, 8),
        };
        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderAlias.java"),
                expected);
    }

    @Test
    public void testAliasList2() throws Exception {
        final String pattern = "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$";
        final String[] expected = {
            "20:29: " + getCheckMessage(ConstantNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "a", pattern),
            "23:30: " + getCheckMessage(ConstantNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "b", pattern),
        };

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderAlias2.java"),
                expected);
    }

    @Test
    public void testAliasList3() throws Exception {
        final String[] expected = {
            "18:17: " + getCheckMessage(ParameterNumberCheck.class,
                    ParameterNumberCheck.MSG_KEY, 7, 8),
            "30:17: " + getCheckMessage(ParameterNumberCheck.class,
                    ParameterNumberCheck.MSG_KEY, 7, 8),
        };

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderAlias5.java"),
                expected);
    }

    @Test
    public void testAliasList4() throws Exception {
        final String pattern = "^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$";
        final String[] expected = {
            "20:30: " + getCheckMessage(ConstantNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "a", pattern),
            "23:30: " + getCheckMessage(ConstantNameCheck.class,
                MemberNameCheck.MSG_INVALID_PATTERN, "b", pattern),
        };

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderAlias4.java"),
                expected);
    }

    @Test
    public void testAliasList5() throws Exception {
        final String[] expected = {
            "23: " + getCheckMessage(LineLengthCheck.class, MSG_KEY, 80, 83),
            "33: " + getCheckMessage(LineLengthCheck.class, MSG_KEY, 75, 96),
            "33: " + getCheckMessage(LineLengthCheck.class, MSG_KEY, 80, 96),
            "62: " + getCheckMessage(LineLengthCheck.class, MSG_KEY, 75, 76),
            "69: " + getCheckMessage(LineLengthCheck.class, MSG_KEY, 75, 87),
        };

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderAlias6.java"),
                expected);
    }

    @Test
    public void testAliasList6() throws Exception {
        final String pattern1 = "^[a-z][a-zA-Z0-9]*$";
        final String pattern2 = "^[A-Z][a-zA-Z0-9]*$";

        final String[] expected = {
            "35:18: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "Method3", pattern1),
            "40:20: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "Method5", pattern1),
            "45:17: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "method7", pattern2),
            "50:18: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "method9", pattern2),
            "55:20: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "method11", pattern2),
            "57:17: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "_methodCheck1", pattern2),
            "63:18: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "_methodCheck3", pattern2),
            "63:18: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "_methodCheck3", pattern1),
            "71:20: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "_methodCheck5", pattern2),
            "71:20: " + getCheckMessage(MethodNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "_methodCheck5", pattern1),
        };

        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolderAlias7.java"),
                expected);
    }

    @Test
    public void testIdent() throws Exception {
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputSuppressWarningsHolder1.java"),
                expected);
    }

    @Test
    public void testIdent2() throws Exception {
        final String[] expected = {
            "41:9: " + getCheckMessage(UnusedLocalVariableCheck.class,
                    MSG_UNUSED_LOCAL_VARIABLE, "a"),
            "46:9: " + getCheckMessage(UnusedLocalVariableCheck.class,
                    MSG_UNUSED_LOCAL_VARIABLE, "a"),
        };
        verifyWithInlineConfigParser(
                getNonCompilablePath("InputSuppressWarningsHolder2.java"),
                expected);
    }

    @Test
    public void test3() throws Exception {
        final String pattern = "^[a-z][a-zA-Z0-9]*$";

        final String[] expected = {
            "22:16: " + getCheckMessage(MemberNameCheck.class,
                    MemberNameCheck.MSG_INVALID_PATTERN, "K", pattern),
        };
        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolder8.java"),
                expected);
    }

    @Test
    public void testCompactSourceDefault() throws Exception {
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputSuppressWarningsHolderCompactDefault.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testCompactSourceProperties() throws Exception {
        verifyWithInlineConfigParser(
                getNonCompilablePath("compact/InputSuppressWarningsHolderCompactProperties.java"),
                CommonUtil.EMPTY_STRING_ARRAY);
    }

    @Test
    public void testLastParameterSuppressionRange() throws Exception {
        final String[] expected = {
            "21:13: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "size"),
            "25:29: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "size"),
            "34:37: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "count"),
            "40:17: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "size"),
            "41:17: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "other"),
            "48:17: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "count"),
            "50:17: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "other"),
            "57:17: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "count"),
            "58:17: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "size"),
            "65:13: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "extra"),
            "72:35: " + getCheckMessage(HiddenFieldCheck.class,
                    HiddenFieldCheck.MSG_KEY, "count"),
        };
        verifyWithInlineConfigParser(
                getPath("InputSuppressWarningsHolder9.java"),
                expected);
    }

}
