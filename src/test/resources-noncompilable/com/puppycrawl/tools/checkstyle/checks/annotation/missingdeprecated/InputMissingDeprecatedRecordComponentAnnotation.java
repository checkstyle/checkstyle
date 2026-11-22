/*
MissingDeprecated
violateExecutionOnNonTightHtml = (default)false


*/

// non-compiled with javac: @Deprecated on record component with @deprecated tag does not compile

package com.puppycrawl.tools.checkstyle.checks.annotation.missingdeprecated;

public class InputMissingDeprecatedRecordComponentAnnotation {

    /** A record with components in different deprecation forms. */
    public record Point(
            /**
             * The x coordinate.
             *
             * @deprecated use y instead
             */
            @Deprecated int x,
            /** The y coordinate. */
            int y) {
    }
}
