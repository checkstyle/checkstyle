/*
WriteTag
tag = @since
tagFormat = (default)null
tokens = CTOR_DEF
violateExecutionOnNonTightHtml = (default)false


*/

package org.checkstyle.suppressionxpathfilter.javadoc.writetag;

public class InputXpathWriteTagCtor {

    /**
     * Javadoc without the required tag.
     */
    InputXpathWriteTagCtor() { // violation 'Javadoc comment is missing @since tag.'
    }

}
