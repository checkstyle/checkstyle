/*
GoogleRightCurly

*/

package com.puppycrawl.tools.checkstyle.checks.blocks.googlerightcurly;

public class InputGoogleRightCurlySwitchExpressionField {

    static final int K = 1;

    String field = switch (K) {
        case 1 -> "one";
        default -> "other";
    };

    static final String STATIC_FIELD = switch (K) {
        case 1 -> "one";
        default -> "other";
    };

    String first = switch (K) {
        case 1 -> "one";
        default -> "other";
    }, second = "second";

    String concatenated = switch (K) {
        case 1 -> "one";
        default -> "other";
    } + "suffix";
    // violation above ''}' at column 5 should be alone on a line'

    String leftContent = switch (K) {
        case 1 -> "one";
        default -> "other"; };
    // violation above ''}' at column 29 should be alone on a line'

    interface Constants {
        String CONSTANT = switch (K) {
            case 1 -> "one";
            default -> "other";
        };
    }

    void method() {
        String local = switch (K) {
            case 1 -> "one";
            default -> "other";
        };
    }
}
