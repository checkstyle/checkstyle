/*
JavadocParamOrder
violateExecutionOnNonTightHtml = true

*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadocparamorder;

class InputJavadocParamOrderNonTightHtml {

    // violation 3 lines below 'Unclosed HTML tag found: p'
    // violation 5 lines below '@param tag for .* should be in declaration order.'
    /**
     * <p>The parameters appear in the wrong order.
     *
     * @param second the second parameter
     * @param first the first parameter
     */
    void methodWithOutOfOrderParameters(int first, int second) {
    }
}
