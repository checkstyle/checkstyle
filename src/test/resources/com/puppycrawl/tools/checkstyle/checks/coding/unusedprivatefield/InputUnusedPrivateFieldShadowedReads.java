/*
UnusedPrivateField
ignoreAnnotationCanonicalNames = (default)java.io.Serial
ignoredFieldPattern = (default)serialVersionUID

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedprivatefield;

import java.util.function.Function;
import java.util.function.IntUnaryOperator;

public class InputUnusedPrivateFieldShadowedReads {

    private int lambdaParam; // violation 'Unused private field'

    private String lambdaCall; // violation 'Unused private field'

    private String patternVar; // violation 'Unused private field'

    private String second; // violation 'Unused private field'

    private String looped; // violation 'Unused private field'

    private String switched; // violation 'Unused private field'

    private int left; // violation 'Unused private field'

    private static int component; // violation 'Unused private field'

    private static int CONSTANT; // violation 'Unused private field'

    IntUnaryOperator read = lambdaParam -> lambdaParam;

    Function<String, String> call = lambdaCall -> lambdaCall.trim();

    String body(Object obj) {
        if (obj instanceof String patternVar) {
            return patternVar;
        }
        return "";
    }

    int operators(Object obj) {
        final boolean blank = obj instanceof String patternVar && patternVar.isBlank();
        return blank ? 0 : obj instanceof String second ? second.length() : 1;
    }

    void loops(Object obj) {
        while (obj instanceof String looped) {
            obj = looped.isEmpty() ? null : looped;
        }
        for (; obj instanceof String looped; obj = looped.trim()) {
            System.out.println(looped);
        }
    }

    int cases(Object obj) {
        return switch (obj) {
            case String switched when switched.isEmpty() -> switched.length();
            case Pair(int left, int right) -> left + right;
            default -> 0;
        };
    }

    record Pair(int left, int right) { }

    record Holder(int component) {
        int twice() {
            return component + component;
        }
    }

    enum Values {
        CONSTANT;

        Values first() {
            return CONSTANT;
        }
    }
}
