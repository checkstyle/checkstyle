/*
ExceptionThrowShouldUseContext


*/

package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

public class InputExceptionThrowShouldUseContextNonCatchNestedCatch {

    void nestedScopesInCatch(String input) {
        try {
            input.length();
        }
        catch (IllegalStateException exception) {
            String detail = "detail";
            Runnable action = new Runnable() {
                @Override
                public void run() {
                    // ok, the throw belongs to the anonymous class method
                    throw new IllegalStateException("action failed");
                }
            };
            class LocalInit {

                {
                    try {
                        // ok, the throw belongs to the local class init block
                        throw new IllegalStateException("init failed");
                    }
                    catch (IllegalStateException ignored) {
                    }
                }
            }
            record LocalRecord(String name) {

                static {
                    try {
                        // ok, the throw belongs to the local record init block
                        throw new IllegalStateException("record init failed");
                    }
                    catch (IllegalStateException ignored) {
                    }
                }
            }
            enum LocalEnum {
                INSTANCE;

                static {
                    try {
                        // ok, the throw belongs to the local enum init block
                        throw new IllegalStateException("enum init failed");
                    }
                    catch (IllegalStateException ignored) {
                    }
                }
            }
            interface LocalInterface {

                String OTHER = "other";

                String VALUE = switch (OTHER) {
                    case "other" -> throw new IllegalStateException("other failed");
                    default -> "value";
                };
            }
            record CompactRecord(String name) {

                CompactRecord {
                    if (name.length() > 3) {
                        // ok, the message uses the record component 'name'
                        throw new IllegalStateException("bad " + name);
                    }
                }
            }
            class LocalCtor {

                LocalCtor(String name) {
                    if (name.length() > 3) {
                        // ok, the message uses the constructor parameter 'name'
                        throw new IllegalStateException("bad " + name);
                    }
                }
            }
        }
    }
}
