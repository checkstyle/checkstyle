/*
UnusedPrivateField
ignoreAnnotationCanonicalNames = (default)java.io.Serial
ignoredFieldPattern = (default)serialVersionUID

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedprivatefield;

public class InputUnusedPrivateFieldMemberNames {

    private int InputUnusedPrivateFieldMemberNames; // violation 'Unused private field'

    private int value; // violation 'Unused private field'

    private int T; // violation 'Unused private field'

    private int Compact; // violation 'Unused private field'

    InputUnusedPrivateFieldMemberNames() { }

    @interface Ann {
        String value();
    }

    <T> void method() { }

    record Compact(int size) {
        Compact { }
    }
}
