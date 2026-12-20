/*
MissingOverrideOnRecordAccessor

*/

package com.puppycrawl.tools.checkstyle.checks.annotation.missingoverrideonrecordaccessor;

/**
 * Record with accessor having a receiver parameter and no @Override.
 */
public record InputMissingOverrideOnRecordAccessorWithReceiver(String name) {

    public String name(InputMissingOverrideOnRecordAccessorWithReceiver this) {
// violation above 'Record component accessor method must include @java.lang.Override annotation.'
        return name.toUpperCase();
    }

    public int length(InputMissingOverrideOnRecordAccessorWithReceiver this) {
        return name.length();
    }

    @Override
    public String toString(InputMissingOverrideOnRecordAccessorWithReceiver this) {
        return name;
    }

}
