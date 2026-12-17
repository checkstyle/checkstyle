/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="Indentation">
      <property name="throwsIndent" value="8"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

// xdoc section - start
class Example6 {
    int a;
    int[] values = {
        1, 2, 3
    };
    int[] valuesTwoSpace = {
      10 // violation 'level 6, expected level should be 8'
    };
    int[] valuesBad = {
  20 // violation 'level 2, expected level should be 8'
    };

    void methodThrows()
        throws Exception { // violation 'level 8, expected level should be 12'
        switch (a) {
            case 1:
                break;
            default:
                break;
        }
    }

    void methodThrowsEight()
            throws Exception {  // ok, 4 + throwsIndent(8) = 12
    }

    void methodWrapped(int p1,
        int p2,
                 int p3) {
        int b = 1; int c = 2;
    }

    void methodBrace()
    {
    }
}
// xdoc section - end
