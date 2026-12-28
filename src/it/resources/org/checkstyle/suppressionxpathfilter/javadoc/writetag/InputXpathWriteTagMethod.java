/*
WriteTag
tag = @since
tagFormat = (default)null
tokens = METHOD_DEF
violateExecutionOnNonTightHtml = (default)false


*/

package org.checkstyle.suppressionxpathfilter.javadoc.writetag;

public class InputXpathWriteTagMethod {

    /**
     * Javadoc without the required tag.
     */
    void test() { // violation 'Javadoc comment is missing @since tag.'
    }

}
