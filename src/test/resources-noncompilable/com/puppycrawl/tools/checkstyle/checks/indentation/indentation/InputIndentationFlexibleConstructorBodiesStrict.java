/*
Indentation
arrayInitIndent = 2
basicOffset = (default)4
braceAdjustment = (default)0
caseIndent = 2
forceStrictCondition = true
lineWrappingIndentation = (default)4
tabWidth = 4
throwsIndent = 2


*/

// non-compiled with javac: Compilable with Java25

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

class InputIndentationFlexibleConstructorBodiesStrict {

    static class Before {
        Before(boolean stop) {
            int local = 1;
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
