/*
Indentation
arrayInitIndent = (default)4
basicOffset = 8
braceAdjustment = (default)0
caseIndent = (default)4
forceStrictCondition = (default)false
lineWrappingIndentation = (default)4
tabWidth = 4
throwsIndent = (default)4


*/

// non-compiled with javac: Compilable with Java25

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

class InputIndentationFlexibleConstructorBodiesCustom {

        static class Before {
                Before(boolean stop) {
                        int local = 1;
                    int other = 2;
                    // violation above """'ctor def' child has incorrect indentation
                    // level 20, expected level should be 24."""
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
