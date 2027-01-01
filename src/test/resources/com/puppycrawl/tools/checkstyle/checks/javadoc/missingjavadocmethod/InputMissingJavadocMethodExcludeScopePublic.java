/*
MissingJavadocMethod
minLineCount = (default)-1
allowedAnnotations = (default)Override
scope = private
excludeScope = public
allowMissingPropertyJavadoc = (default)false
ignoreMethodNamesRegex = (default)null
tokens = (default)METHOD_DEF , CTOR_DEF , ANNOTATION_FIELD_DEF , COMPACT_CTOR_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.missingjavadocmethod;

public class InputMissingJavadocMethodExcludeScopePublic {

    public void publicMethod() {}

    protected void protectedMethod() {} // violation 'Missing a Javadoc comment.'

    void packageMethod() {} // violation 'Missing a Javadoc comment.'

    private void privateMethod() {} // violation 'Missing a Javadoc comment.'
}
