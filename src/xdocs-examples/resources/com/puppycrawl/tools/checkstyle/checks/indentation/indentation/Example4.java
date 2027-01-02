/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="Indentation">
      <property name="basicOffset" value="2"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

// xdoc section - start
class Example4 {
    int a; // violation 'level 4, expected level should be 2'
  int[] values = {              // ok, basicOffset = 2
      1, 2, 3                   // ok, 2 + arrayInitIndent(4) = 6
  };
  int[] valuesTwoSpace = {
      10                        // ok, 6 spaces
  };
  int[] valuesBad = {
  20 // violation 'level 2, expected level should be 6'
  };

  void methodThrows()
      throws Exception {        // ok, 2 + throwsIndent(4) = 6
    switch (a) {
        case 1:                 // ok, 4 + caseIndent(4) = 8
          break;                // ok, 8 + basicOffset(2) = 10
        default:
          break;
    }
  }

  void methodThrowsEight()
      throws Exception {
  }

  void methodWrapped(int p1,
      int p2,
                 int p3) {
    int b = 1; int c = 2;       // ok, 2 + basicOffset(2) = 4
  }

  void methodBrace()
  {                             // ok, 2 + braceAdjustment(0) = 2
  }
}
// xdoc section - end
