/*
NPathComplexity
max = 0


*/

package com.puppycrawl.tools.checkstyle.checks.metrics.npathcomplexity;

public class InputNPathComplexityNestedTypes {

    // violation below 'NPath Complexity is 4 (max allowed is 0).'
    void anonymousClassAtTheEnd(boolean a, boolean b) {
        if (a) { }
        if (b) { }
        Object o = new Object() {
            void empty() { }
        };
    }

    // violation below 'NPath Complexity is 4 (max allowed is 0).'
    void anonymousClassInTheMiddle(boolean a, boolean b) {
        if (a) { }
        Object o = new Object() {
            // violation below 'NPath Complexity is 2 (max allowed is 0).'
            void method() {
                if (a) { }
            }
        };
        if (b) { }
    }

    // violation below 'NPath Complexity is 4 (max allowed is 0).'
    void localTypes(boolean a, boolean b) {
        if (a) { }
        class LocalClass {
            LocalClass() { }
        }
        if (b) { }
        record LocalRecord(int x) {
            LocalRecord { }
        }
    }

    // violation below 'NPath Complexity is 3 (max allowed is 0).'
    void caseGroup(int a) {
        switch (a) {
            case 1:
                Object o = new Object() {
                    // violation below 'NPath Complexity is 2 (max allowed is 0).'
                    void method() {
                        if (a == 1) { } else { }
                    }
                };
                break;
            case 2:
                break;
            default:
        }
    }

    // violation below 'NPath Complexity is 3 (max allowed is 0).'
    void elseBranch(boolean a, boolean b) {
        if (a) { }
        else {
            if (b) { }
            Object o = new Object() {
                // violation below 'NPath Complexity is 2 (max allowed is 0).'
                void method() {
                    if (a) { } else { }
                }
            };
        }
    }

    // violation below 'NPath Complexity is 2 (max allowed is 0).'
    void defaultMethod(int a) {
        switch (a) {
            case 1:
                interface LocalInterface {
                    default void empty() { }
                }
                break;
            default:
        }
    }

    // violation below 'NPath Complexity is 4 (max allowed is 0).'
    void fieldInitializers(boolean a, boolean b) {
        if (a) { }
        Object o = new Object() {
            int x = a ? 1 : 2;
            int y = switch (x) {
                case 1 -> 1;
                default -> 2;
            };
        };
        if (b) { }
    }
}
