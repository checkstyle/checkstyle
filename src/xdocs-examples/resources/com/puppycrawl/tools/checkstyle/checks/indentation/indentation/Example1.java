/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="Indentation"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

// xdoc section - start
class Example1 {
    int a;                      // ok, basicOffset = 4
    int[] values = {
        1, 2, 3                 // ok, arrayInitIndent = 4
    };
    int[] valuesTwoSpace = {
      10 // violation 'level 6, expected level should be 8'
    };
    int[] valuesBad = {
  20 // violation 'level 2, expected level should be 8'
    };

    void methodThrows()
        throws Exception {      // ok, throwsIndent = 4
        switch (a) {
            case 1:             // ok, caseIndent = 4
                break;
            default:
                break;
        }
    }

    void methodThrowsEight()
            throws Exception {  // ok, >= throwsIndent (4)
    }

    void methodWrapped(int p1,
        int p2,                 // ok, lineWrappingIndentation = 4
                 int p3) {      // ok, forceStrictCondition = false
        int b = 1; int c = 2;   // ok, only 'int b' start checked
    }

    void methodBrace()
    {                           // ok, braceAdjustment = 0
    }
}
// xdoc section - end
