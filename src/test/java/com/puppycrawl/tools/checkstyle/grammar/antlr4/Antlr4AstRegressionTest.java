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

package com.puppycrawl.tools.checkstyle.grammar.antlr4;

import static com.google.common.truth.Truth.assertWithMessage;
import static com.puppycrawl.tools.checkstyle.internal.utils.TestUtil.getExpectedThrowable;

import java.io.File;
import java.nio.file.Path;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.atn.DecisionInfo;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractTreeTestSupport;
import com.puppycrawl.tools.checkstyle.JavaParser;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import com.puppycrawl.tools.checkstyle.grammar.java.JavaLanguageLexer;
import com.puppycrawl.tools.checkstyle.grammar.java.JavaLanguageParser;

public class Antlr4AstRegressionTest extends AbstractTreeTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/puppycrawl/tools/checkstyle/grammar/antlr4";
    }

    @Test
    public void testPackage() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionPackage.txt"),
                getPath("InputAntlr4AstRegressionPackage.java"));
    }

    @Test
    public void testSimple() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionSimple.txt"),
                getPath("InputAntlr4AstRegressionSimple.java"));
    }

    @Test
    public void testAnno() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionSimpleWithAnno.txt"),
                getPath("InputAntlr4AstRegressionSimpleWithAnno.java"));
    }

    @Test
    public void testImports() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionImports.txt"),
                getPath("InputAntlr4AstRegressionImports.java"));
    }

    @Test
    public void testConstructorCall() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionConstructorCall.txt"),
                getPath("InputAntlr4AstRegressionConstructorCall.java"));
    }

    @Test
    public void testMethodCall() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionMethodCall.txt"),
                getPath("InputAntlr4AstRegressionMethodCall.java"));
    }

    @Test
    public void testRegressionJavaClass1() throws Exception {
        verifyAst(getPath("ExpectedRegressionJavaClass1Ast.txt"),
                getPath("InputRegressionJavaClass1.java"));
    }

    @Test
    public void testRegressionJavaClass1Operators() throws Exception {
        verifyAst(getPath("ExpectedRegressionJavaClass1OperatorsAst.txt"),
                getPath("InputRegressionJavaClass1Operators.java"));
    }

    @Test
    public void testRegressionJavaClass1Literals() throws Exception {
        verifyAst(getPath("ExpectedRegressionJavaClass1LiteralsAst.txt"),
                getPath("InputRegressionJavaClass1Literals.java"));
    }

    @Test
    public void testRegressionJavaClass1Statements() throws Exception {
        verifyAst(getPath("ExpectedRegressionJavaClass1StatementsAst.txt"),
                getPath("InputRegressionJavaClass1Statements.java"));
    }

    @Test
    public void testRegressionAnnotationLocation() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionAnnotationLocation.txt"),
                getPath("InputAntlr4AstRegressionAnnotationLocation.java"));
    }

    @Test
    public void testRegressionKeywordsAndOperators() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionKeywordsAndOperators.txt"),
                getPath("InputAntlr4AstRegressionKeywordsAndOperators.java"));
    }

    @Test
    public void testRegressionKeywordsAndOperators2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionKeywordsAndOperators2.txt"),
                getPath("InputAntlr4AstRegressionKeywordsAndOperators2.java"));
    }

    @Test
    public void testRegressionKeywordsAndOperators3() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionKeywordsAndOperators3.txt"),
                getPath("InputAntlr4AstRegressionKeywordsAndOperators3.java"));
    }

    @Test
    public void testRegressionDiamondOperators() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionKeywordsAndOperators.txt"),
                getPath("InputAntlr4AstRegressionKeywordsAndOperators.java"));
    }

    @Test
    public void testSingleLineBlocks() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionSingleLineBlocks.txt"),
                getPath("InputAntlr4AstRegressionSingleLineBlocks.java"));
    }

    @Test
    public void testExpressionList() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionExpressionList.txt"),
                getPath("InputAntlr4AstRegressionExpressionList.java"));
    }

    @Test
    public void testNewTypeTree() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionNewTypeTree.txt"),
                getPath("InputAntlr4AstRegressionNewTypeTree.java"));
    }

    @Test
    public void testNewTypeTree2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionNewTypeTree2.txt"),
                getPath("InputAntlr4AstRegressionNewTypeTree2.java"));
    }

    @Test
    public void testNewTypeTree3() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionNewTypeTree3.txt"),
                getPath("InputAntlr4AstRegressionNewTypeTree3.java"));
    }

    @Test
    public void testFallThroughDefault() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionFallThroughDefault.txt"),
                getPath("InputAntlr4AstRegressionFallThroughDefault.java"));
    }

    @Test
    public void testFallThroughDefault2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionFallThroughDefault2.txt"),
                getPath("InputAntlr4AstRegressionFallThroughDefault2.java"));
    }

    @Test
    public void testFallThroughDefault3() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionFallThroughDefault3.txt"),
                getPath("InputAntlr4AstRegressionFallThroughDefault3.java"));
    }

    @Test
    public void testFallThroughDefault4() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionFallThroughDefault4.txt"),
                getPath("InputAntlr4AstRegressionFallThroughDefault4.java"));
    }

    @Test
    public void testFallThroughDefault5() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionFallThroughDefault5.txt"),
                getPath("InputAntlr4AstRegressionFallThroughDefault5.java"));
    }

    @Test
    public void testPackageAnnotation() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionPackageAnnotation.txt"),
                getPath("package-info.java"));
    }

    @Test
    public void testAnnotationOnSameLine1() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionAnnotationOnSameLine.txt"),
                getPath("InputAntlr4AstRegressionAnnotationOnSameLine.java"));
    }

    @Test
    public void testAnnotationOnSameLine2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionAnnotationOnSameLine2.txt"),
                getPath("InputAntlr4AstRegressionAnnotationOnSameLine2.java"));
    }

    @Test
    public void testSuppressWarnings() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionSuppressWarnings.txt"),
                getPath("InputAntlr4AstRegressionSuppressWarnings.java"));
    }

    @Test
    public void testBadOverride() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionBadOverride.txt"),
                getPath("InputAntlr4AstRegressionBadOverride.java"));
    }

    @Test
    public void testTrickySwitch() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTrickySwitch.txt"),
                getPath("InputAntlr4AstRegressionTrickySwitch.java"));
    }

    @Test
    public void testTrickySwitch2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTrickySwitch2.txt"),
                getPath("InputAntlr4AstRegressionTrickySwitch2.java"));
    }

    @Test
    public void testTrickySwitch3() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTrickySwitch3.txt"),
                getPath("InputAntlr4AstRegressionTrickySwitch3.java"));
    }

    @Test
    public void testExplicitInitialization() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionExplicitInitialization.txt"),
                getPath("InputAntlr4AstRegressionExplicitInitialization.java"));
    }

    @Test
    public void testTypeParams() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTypeParams.txt"),
                getPath("InputAntlr4AstRegressionTypeParams.java"));
    }

    @Test
    public void testForLoops() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionForLoops.txt"),
                getPath("InputAntlr4AstRegressionForLoops.java"));
    }

    @Test
    public void testIllegalCatch() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionIllegalCatch.txt"),
                getPath("InputAntlr4AstRegressionIllegalCatch.java"));
    }

    @Test
    public void testNestedTypeParametersAndArrayDeclarators() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionNestedTypeParametersAndArrayDeclarators.txt"),
                getPath("InputAntlr4AstRegressionNestedTypeParametersAndArrayDeclarators.java"));
    }

    @Test
    public void testNewLineAtEndOfFileCr() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionNewLineAtEndOfFileCr.txt"),
                getPath("InputAntlr4AstRegressionNewLineAtEndOfFileCr.java"));
    }

    @Test
    public void testWeirdCtor() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionWeirdCtor.txt"),
                getPath("InputAntlr4AstRegressionWeirdCtor.java"));
    }

    @Test
    public void testAnnotationOnQualifiedTypes() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionAnnotationOnQualifiedTypes.txt"),
                getPath("InputAntlr4AstRegressionAnnotationOnQualifiedTypes.java"));
    }

    @Test
    public void testAnnotationOnArrays() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionAnnotationOnArrays.txt"),
                getPath("InputAntlr4AstRegressionAnnotationOnArrays.java"));
    }

    @Test
    public void testMethodRefs() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionMethodRefs.txt"),
                getPath("InputAntlr4AstRegressionMethodRefs.java"));
    }

    @Test
    public void testEmbeddedBlockComments() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionEmbeddedBlockComments.txt"),
                getPath("InputAntlr4AstRegressionEmbeddedBlockComments.java"));
    }

    @Test
    public void testJava16LocalEnumAndInterface() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionJava16LocalEnumAndInterface.txt"),
                getPath("InputAntlr4AstRegressionJava16LocalEnumAndInterface.java"));
    }

    @Test
    public void testTrickySwitchWithComments() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTrickySwitchWithComments.txt"),
                getPath("InputAntlr4AstRegressionTrickySwitchWithComments.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testTrickySwitchWithComments2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTrickySwitchWithComments2.txt"),
                getPath("InputAntlr4AstRegressionTrickySwitchWithComments2.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testTrickySwitchWithComments3() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTrickySwitchWithComments3.txt"),
                getPath("InputAntlr4AstRegressionTrickySwitchWithComments3.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCassandraInputWithComments() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCassandraInputWithComments.txt"),
                getPath("InputAntlr4AstRegressionCassandraInputWithComments.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCassandraInputWithComments2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCassandraInputWithComments2.txt"),
                getPath("InputAntlr4AstRegressionCassandraInputWithComments2.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCassandraInputWithComments3() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCassandraInputWithComments3.txt"),
                getPath("InputAntlr4AstRegressionCassandraInputWithComments3.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCassandraInputWithComments4() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCassandraInputWithComments4.txt"),
                getPath("InputAntlr4AstRegressionCassandraInputWithComments4.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCassandraInputWithComments5() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCassandraInputWithComments5.txt"),
                getPath("InputAntlr4AstRegressionCassandraInputWithComments5.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCassandraInputWithComments6() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCassandraInputWithComments6.txt"),
                getPath("InputAntlr4AstRegressionCassandraInputWithComments6.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCommentsOnAnnotationsAndEnums() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCommentsOnAnnotationsAndEnums.txt"),
                getPath("InputAntlr4AstRegressionCommentsOnAnnotationsAndEnums.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testCommentsOnAnnotationsAndEnums2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionCommentsOnAnnotationsAndEnums2.txt"),
                getPath("InputAntlr4AstRegressionCommentsOnAnnotationsAndEnums2.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testUncommon() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionUncommon.txt"),
                getNonCompilablePath("InputAntlr4AstRegressionUncommon.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testUncommon2() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionUncommon2.txt"),
                getNonCompilablePath("InputAntlr4AstRegressionUncommon2.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testTrickyYield() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionTrickyYield.txt"),
                getPath("InputAntlr4AstRegressionTrickyYield.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testSingleCommaInArrayInit() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionSingleCommaInArrayInit.txt"),
                getPath("InputAntlr4AstRegressionSingleCommaInArrayInit.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testUncommon3() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionUncommon3.txt"),
                getNonCompilablePath("InputAntlr4AstRegressionUncommon3.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testUncommon4() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionUncommon4.txt"),
                getPath("InputAntlr4AstRegressionUncommon4.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testUncommon5() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionUncommon5.txt"),
                getPath("InputAntlr4AstRegressionUncommon5.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testUncommon6() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionUncommon6.txt"),
                getPath("InputAntlr4AstRegressionUncommon6.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testQualifiedConstructorParameter() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionQualifiedConstructorParameter.txt"),
                getNonCompilablePath("InputAntlr4AstRegressionQualifiedConstructorParameter.java"));
    }

    @Test
    public void testJava15FinalLocalRecord() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionJava15FinalLocalRecord.txt"),
                getPath("InputAntlr4AstRegressionJava15FinalLocalRecord.java"),
                JavaParser.Options.WITH_COMMENTS);
    }

    @Test
    public void testUnusualAnnotation() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionUnusualAnnotation.txt"),
                getPath("InputAntlr4AstRegressionUnusualAnnotation.java"));
    }

    @Test
    public void testLambda() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionLambda.txt"),
                getPath("InputAntlr4AstRegressionLambda.java"));
    }

    @Test
    public void testExpressions() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionExpressions.txt"),
                getPath("InputAntlr4AstRegressionExpressions.java"));
    }

    @Test
    public void testInterfaceMemberAlternativePrecedence() throws Exception {
        verifyAst(getPath("ExpectedAntlr4AstRegressionInterfaceRecordDef.txt"),
                getPath("InputAntlr4AstRegressionInterfaceRecordDef.java"));
    }

    /**
     * A verify method is not possible, because the file has a {@code case} without a colon.
     * It must be rejected, so there is no tree to compare.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testSwitchLabelWithoutColon() throws Exception {
        final File file = new File(
                getPath("InputAntlr4AstRegressionSwitchLabelWithoutColon.java.fail"));

        final CheckstyleException exception = getExpectedThrowable(CheckstyleException.class,
                () -> JavaParser.parseFile(file, JavaParser.Options.WITHOUT_COMMENTS),
                "Exception should be thrown due to parsing failure.");

        assertWithMessage("Cause should contain the position of the missing colon")
                .that(exception.getCause().getMessage())
                .contains("8:16: no viable alternative at input 'switch(value){case1System'");
    }

    /**
     * A verify method is not possible, because the tree does not show how many tokens the parser
     * reads ahead. If it reads to the end of the method at every call, parsing gets very slow.
     *
     * @throws Exception if an error occurs
     */
    @Test
    public void testLookaheadAtMethodCalls() throws Exception {
        final CharStream input = CharStreams.fromPath(
                Path.of(getPath("InputAntlr4AstRegressionMethodCalls.java")));
        final JavaLanguageParser parser = new JavaLanguageParser(
                new CommonTokenStream(new JavaLanguageLexer(input, true)));
        parser.setProfile(true);
        parser.compilationUnit();

        long maxLookahead = 0;
        for (DecisionInfo decision : parser.getParseInfo().getDecisionInfo()) {
            final long lookahead = Math.max(decision.SLL_MaxLook, decision.LL_MaxLook);
            maxLookahead = Math.max(maxLookahead, lookahead);
        }

        assertWithMessage("Parser should not read ahead beyond a method call")
                .that(maxLookahead)
                .isAtMost(5);
    }

}
