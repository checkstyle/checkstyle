/*
JavadocMethod
allowedAnnotations = (default)Override
validateThrows = true
accessModifiers = (default)public, protected, package, private
allowMissingParamTags = (default)false
allowMissingReturnTag = (default)false
allowInlineReturn = (default)false
violateExecutionOnNonTightHtml = (default)false
tokens = (default)METHOD_DEF, CTOR_DEF, ANNOTATION_FIELD_DEF, COMPACT_CTOR_DEF

*/


package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocmethod;


/**
 * Represents a range as a top-level record.
 *
 * @param lo the low end
 * @param hi the high end
 */
public record InputJavadocMethodTopLevelRecordCompactCtor(int lo, int hi)
{
    // violation 6 lines below 'Expected @param tag for 'hi'.'
    /**
     * Creates a range.
     *
     * @param lo the low end
     */
    public InputJavadocMethodTopLevelRecordCompactCtor
    {
    }
}
