/*
JavadocVariable
accessModifiers = (default)public,protected,package,private
ignoreNamePattern = (default)null
tokens = (default)VARIABLE_DEF,ENUM_CONSTANT_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocvariable;

public class InputJavadocVariableMarkdown {

    /// Markdown documentation
    /// with two lines.
    public int withModifier;

    /// Markdown documentation.
    @Deprecated
    int withAnnotation;

    /// Markdown documentation.
    int withoutModifier;

    // Regular comment.
    int regularComment; // violation 'Missing a Javadoc comment.'

    enum Constants {

        /// Markdown documentation.
        DOCUMENTED,

        REGULAR_COMMENT, // violation 'Missing a Javadoc comment.'

    }

}
