/*
MissingDeprecated
violateExecutionOnNonTightHtml = (default)false


*/

package org.checkstyle.suppressionxpathfilter.annotation.missingdeprecated;

public class InputXpathMissingDeprecatedField {

    /**
     * Has the tag, but not the annotation.
     *
     * @deprecated use another field
     */
    int value; // violation 'Must include both .*'

}
