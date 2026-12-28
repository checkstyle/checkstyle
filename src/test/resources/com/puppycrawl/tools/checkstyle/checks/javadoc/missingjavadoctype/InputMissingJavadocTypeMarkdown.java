/*
MissingJavadocType
excludeScope = (default)null
scope = PRIVATE
skipAnnotations = (default)Generated
violateExecutionOnNonTightHtml = (default)false
tokens = (default)INTERFACE_DEF, CLASS_DEF, ENUM_DEF, ANNOTATION_DEF, RECORD_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.missingjavadoctype;

/// Markdown documentation
/// with two lines.
public class InputMissingJavadocTypeMarkdown {

    /// Markdown documentation.
    @Deprecated
    private interface WithAnnotation {
    }

    /// Markdown documentation.
    enum WithoutModifier {
    }

    /// Markdown documentation.
    // regular comment
    record WithRegularComment() {
    }

    // violation 2 lines below 'Missing a Javadoc comment.'
    // Regular comment.
    @interface RegularComment {
    }

    // violation below 'Missing a Javadoc comment.'
    @Deprecated
    /// Not a documentation comment, because it is after the annotation.
    class AfterAnnotation {
    }

}
