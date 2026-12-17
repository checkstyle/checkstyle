/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="Indentation">
      <property name="forceStrictCondition" value="true"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

// xdoc section - start
class Example3 {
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
        throws Exception {
        switch (a) {
            case 1:
                break;
            default:
                break;
        }
    }

    void methodThrowsEight()
            throws Exception { // violation 'level 12, expected level should be 8'
    }

    void methodWrapped(int p1,
        int p2,                 // ok, exact +4 (8 spaces)
                 int p3) { // violation 'level 17, expected level should be 8'
        int b = 1; int c = 2;
    }

    void methodBrace()
    {
    }
}
// xdoc section - end
