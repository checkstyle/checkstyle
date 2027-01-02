/*
UnusedPrivateField
ignoreAnnotationCanonicalNames = (default)java.io.Serial
ignoredFieldPattern = (default)serialVersionUID

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedprivatefield;

import java.util.function.IntUnaryOperator;

public class InputUnusedPrivateFieldReadsOutsideScope {

    private int lambdaParam;

    private String afterIf;

    private String inElse;

    private String inOr;

    private String inColon;

    private String afterTernary;

    private String negated;

    private static int component;

    private static int CONSTANT;

    private int block;

    private int shadowed; // violation 'Unused private field'

    IntUnaryOperator read = lambdaParam -> 1;

    int lambdaRead = lambdaParam;

    String afterIf(Object obj) {
        if (obj instanceof String afterIf) {
            return "";
        }
        return afterIf;
    }

    String inElse(Object obj) {
        if (obj instanceof String inElse) {
            return "";
        }
        else {
            return inElse;
        }
    }

    boolean inOr(Object obj) {
        return obj instanceof String inOr || inOr == null;
    }

    String inColon(Object obj) {
        return obj instanceof String inColon ? "" : inColon;
    }

    String afterTernary(Object obj) {
        if (obj instanceof String afterTernary ? true : false) {
            return afterTernary;
        }
        return "";
    }

    String negated(Object obj) {
        if (!(obj instanceof String negated)) {
            return this.negated;
        }
        return "";
    }

    record Holder(int component) { }

    enum Values {
        CONSTANT
    }

    int members() {
        return component + CONSTANT;
    }

    int afterNestedClass(int shadowed) {
        {
            final int block = 1;
            new Object() { };
        }
        return block + shadowed;
    }
}
