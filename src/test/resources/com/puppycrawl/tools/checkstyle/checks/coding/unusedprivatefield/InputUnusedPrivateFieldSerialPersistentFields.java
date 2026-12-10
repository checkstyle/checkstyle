/*
UnusedPrivateField
ignoreAnnotationCanonicalNames = (default)java.io.Serial
ignoredFieldPattern = (default)serialVersionUID|serialPersistentFields

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedprivatefield;

import java.io.ObjectStreamField;
import java.io.Serializable;

public class InputUnusedPrivateFieldSerialPersistentFields implements Serializable {

    private static final long serialVersionUID = 1L;

    // ok, read by serialization to choose the serialized fields
    private static final ObjectStreamField[] serialPersistentFields = {
        new ObjectStreamField("name", String.class),
    };

    private static final int serialPersistentFieldsCount = 1; // violation 'Unused private field'

    String name;

    String password;
}
