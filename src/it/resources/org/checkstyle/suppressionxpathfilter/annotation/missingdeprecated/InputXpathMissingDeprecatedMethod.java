/*
MissingDeprecated
violateExecutionOnNonTightHtml = (default)false


*/

package org.checkstyle.suppressionxpathfilter.annotation.missingdeprecated;

public class InputXpathMissingDeprecatedMethod {

    // violation 4 lines below 'Must include both .*'
    /**
     * Has the annotation, but not the tag.
     */
    @Deprecated
    public void test() {
    }

}
