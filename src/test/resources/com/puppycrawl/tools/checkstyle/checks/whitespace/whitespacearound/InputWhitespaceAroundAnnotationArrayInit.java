/*
WhitespaceAround
allowEmptyConstructors = (default)false
allowEmptyMethods = (default)false
allowEmptyTypes = (default)false
allowEmptyLoops = (default)false
allowEmptyLambdas = (default)false
allowEmptyCatches = (default)false
allowEmptySwitchBlockStatements = (default)false
enforceWhitespaceAroundArrayInit = true
ignoreEnhancedForColon = (default)true
tokens = ARRAY_INIT, ANNOTATION_ARRAY_INIT, RCURLY


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.whitespacearound;

public class InputWhitespaceAroundAnnotationArrayInit {

    @interface MyAnnotation {
        String[] value() default {"a", "b"};
        // 2 violations above:
        // ''{' is not followed by whitespace'
        // ''}' is not preceded with whitespace'
    }

    // 2 violations 3 lines below:
    // ''{' is not followed by whitespace'
    // ''}' is not preceded with whitespace'
    @SuppressWarnings({"unchecked"}/* comment */)
    public void method1() {
        int x = 0;
    }

    @SuppressWarnings({ "unchecked" })
    public void method2() {
        int x = 0;
    }

    @SuppressWarnings({})
    public void method3() {
        int x = 0;
    }
}
