/*
JavadocMethod
allowedAnnotations = (default)Override
validateThrows = (default)false
accessModifiers = (default)public, protected, package, private
allowMissingParamTags = (default)false
allowMissingReturnTag = (default)false
allowInlineReturn = (default)false
violateExecutionOnNonTightHtml = (default)false
tokens = (default)METHOD_DEF, CTOR_DEF, ANNOTATION_FIELD_DEF, COMPACT_CTOR_DEF

*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.abstractjavadoc;

public class InputAbstractJavadocSameLineParseErrorCache {
    // 2 violations 3 lines below:
    // 'Javadoc comment at column 4 has parse error.'
    // 'Expected @param tag for 'value'.'
    /**@see*/ public void first() {} /** Valid. */ public void second(int value) {}
}
