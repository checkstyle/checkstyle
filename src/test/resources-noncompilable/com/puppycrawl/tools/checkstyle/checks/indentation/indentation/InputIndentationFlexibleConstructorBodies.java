/*
Indentation
arrayInitIndent = (default)4
basicOffset = (default)4
braceAdjustment = (default)0
caseIndent = (default)4
forceStrictCondition = (default)false
lineWrappingIndentation = (default)4
tabWidth = 4
throwsIndent = (default)4


*/

// non-compiled with javac: Compilable with Java25

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

class InputIndentationFlexibleConstructorBodies {

    static class Before {
        Before(boolean stop) {
            int local = 1;
        int other = 2;
        // violation above """'ctor def' child has incorrect indentation
        // level 8, expected level should be 12."""
            super();
            if (stop) {
                return;
            }
        }
    }

    static class After {
        After(boolean stop) {
            super();
            int local = 1;
            if (stop) {
                return;
            }
        }
    }
}
