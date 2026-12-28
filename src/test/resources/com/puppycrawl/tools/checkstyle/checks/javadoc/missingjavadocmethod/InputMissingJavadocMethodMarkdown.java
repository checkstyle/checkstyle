/*
MissingJavadocMethod
minLineCount = (default)-1
allowedAnnotations = (default)Override
scope = private
excludeScope = (default)null
allowMissingPropertyJavadoc = (default)false
ignoreMethodNamesRegex = (default)null
tokens = (default)METHOD_DEF , CTOR_DEF , ANNOTATION_FIELD_DEF , COMPACT_CTOR_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.missingjavadocmethod;

public class InputMissingJavadocMethodMarkdown {

    /// Markdown documentation.
    InputMissingJavadocMethodMarkdown() {
    }

    /// Markdown documentation
    /// with two lines.
    public void withModifier() {
    }

    /// Markdown documentation.
    @Deprecated
    public void withAnnotation() {
    }

    /// Markdown documentation.
    void withoutModifier() {
    }

    /// Markdown documentation.
    <T> void withTypeParameter() {
    }

    /// Markdown documentation.
    // regular comment
    void withRegularComment() {
    }

    //// Markdown documentation with an extra slash.
    void withFourSlashes() {
    }

    // violation 2 lines below 'Missing a Javadoc comment.'
    // Regular comment.
    void regularComment() {
    }

    // violation below 'Missing a Javadoc comment.'
    @Deprecated
    /// Not a documentation comment, because it is after the annotation.
    void afterAnnotation() {
    }

    // violation below 'Missing a Javadoc comment.'
    void inBody() {
        /// Not a documentation comment.
        int a;
    }

}
