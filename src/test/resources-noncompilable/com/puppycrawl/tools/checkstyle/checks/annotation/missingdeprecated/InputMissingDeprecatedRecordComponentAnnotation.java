/*
MissingDeprecated
violateExecutionOnNonTightHtml = (default)false


*/

// non-compiled with javac: @Deprecated on a record component does not compile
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
            @Deprecated int y, // violation 'Must include.*@java.lang.Deprecated.*'
            /**
             * The z coordinate.
             *
             * @deprecated use y instead
             */
            int z, // violation 'Must include.*@java.lang.Deprecated.*'
            /**
             * The w coordinate.
             *
             * @deprecated use y instead
             */
            @java.lang.Deprecated int w) {
    }
}
