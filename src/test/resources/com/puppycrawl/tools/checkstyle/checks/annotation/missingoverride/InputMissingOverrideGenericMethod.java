/*
MissingOverride
javaFiveCompatibility = (default)false


*/
package com.puppycrawl.tools.checkstyle.checks.annotation.missingoverride;

class Parent {
    void first() {}
    <T> void second(T value) {}
    public <T> void third(T value) {}
}

public class InputMissingOverrideGenericMethod extends Parent {
    /** {@inheritDoc} */
    void first() {} // violation 'Must include @java.lang.Override annotation'

    /** {@inheritDoc} */
    <T> void second(T value) {} // violation 'Must include @java.lang.Override annotation'

    /** {@inheritDoc} */
    public <T> void third(T value) {} // violation 'Must include @java.lang.Override annotation'
}
