/*
MissingDeprecated
violateExecutionOnNonTightHtml = (default)false


*/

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
