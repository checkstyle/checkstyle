/*
UnnecessaryNullCheckWithInstanceOf

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessarynullcheckwithinstanceof;

import java.util.stream.Stream;

public class InputUnnecessaryNullCheckWithInstanceOfMethodReference {

    boolean methodReferenceBeforeInstanceof(Object key) {
        return key != null
                && Stream.of("a").anyMatch(key::equals)
                && key instanceof String;
    }

    boolean methodReferenceAfterInstanceof(Object key) {
        // violation below 'Unnecessary nullity check with instanceof.*'
        return key != null && key instanceof String
                && Stream.of("a").anyMatch(key::equals);
    }

    boolean methodReferenceOnOtherVariable(Object key, Object other) {
        // violation below 'Unnecessary nullity check with instanceof.*'
        return key != null
                && Stream.of("a").anyMatch(other::equals)
                && key instanceof String;
    }
}
