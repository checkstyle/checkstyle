/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchScopes {

    private String label;

    void fieldOnlyContext() {
        if (label.length() > 3) {
            // violation below 'Exception throw should always use context variables.'
            throw new IllegalStateException("too long");
        }
    }

    static void staticMethodWithoutContext() {
        if (buildText().length() > 3) {
            // ok, instance fields are not available in a static method
            throw new IllegalStateException("too long");
        }
    }

    private static String buildText() {
        return "text";
    }

    void anonymousClassInBranch(String name) {
        if (name.length() > 3) {
            Object helper = new Object() {
                void check() {
                    // ok, the throw belongs to the anonymous class method
                    throw new IllegalStateException("helper failed");
                }
            };
        }
    }

    void lambdaInBranch(String name) {
        if (name.length() > 3) {
            Runnable action = () -> {
                // ok, the throw belongs to the lambda
                throw new IllegalStateException("action failed");
            };
        }
    }

    void localClassInBranch(String name) {
        if (name.length() > 3) {
            class LocalHelper {
                String text = "x";

                {
                    try {
                        // ok, the throw belongs to the local class init block
                        throw new IllegalStateException("init failed");
                    }
                    catch (IllegalStateException ignored) {
                    }
                }
            }
        }
    }

    void localEnumInBranch(String name) {
        if (name.length() > 3) {
            enum LocalEnum {
                INSTANCE;

                static String label = "x";

                static {
                    try {
                        // ok, the throw belongs to the local enum init block
                        throw new IllegalStateException("init failed");
                    }
                    catch (IllegalStateException ignored) {
                    }
                }
            }
        }
    }

    void localRecordInBranch(String name) {
        if (name.length() > 3) {
            record LocalRecord(String value) {

                static String label = "x";

                static {
                    try {
                        // ok, the throw belongs to the local record init block
                        throw new IllegalStateException("init failed");
                    }
                    catch (IllegalStateException ignored) {
                    }
                }
            }
        }
    }

    void outerMethodLocalClass(String outerName) {
        class LocalCheck {

            {
                if (outerName.length() > 3) {
                    // ok, the local class has no context of its own
                    throw new IllegalStateException("too long");
                }
            }
        }
    }
}
