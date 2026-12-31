/*
UnusedPrivateField
ignoreAnnotationCanonicalNames = (default)java.io.Serial
ignoredFieldPattern = (default)serialVersionUID

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedprivatefield;

import java.util.function.Function;

public class InputUnusedPrivateFieldLocalDeclarationNameCollision {

    private int lambdaParam; // violation 'Unused private field'

    private String patternVar; // violation 'Unused private field'

    private int component; // violation 'Unused private field'

    private int CONSTANT; // violation 'Unused private field'

    public Function<Integer, Integer> function = lambdaParam -> 1;

    int pattern(Object obj) {
        if (obj instanceof String patternVar) {
            return 1;
        }
        return 0;
    }

    record Holder(int component) { }

    enum Values {
        CONSTANT
    }
}
