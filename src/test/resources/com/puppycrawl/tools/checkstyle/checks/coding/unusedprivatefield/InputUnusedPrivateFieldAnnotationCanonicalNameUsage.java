/*
UnusedPrivateField
ignoreAnnotationCanonicalNames = InputUnusedPrivateFieldAnnotationCanonicalNameUsage.Inject
ignoredFieldPattern = (default)serialVersionUID|serialPersistentFields

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedprivatefield;

public class InputUnusedPrivateFieldAnnotationCanonicalNameUsage {

    @interface Inject {}

    @InputUnusedPrivateFieldAnnotationCanonicalNameUsage.Inject
    private Object service; // ok, as suppressed by property

    private int unused; // violation 'Unused private field'
}
