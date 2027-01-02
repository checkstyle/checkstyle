/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="Indentation">
      <property name="lineWrappingIndentation" value="8"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

// xdoc section - start
class Example5 {
    int a;
    int[] values = {
        1, 2, 3
    };
    int[] valuesTwoSpace = {
      10 // violation 'level 6, expected level should be one of the following: 8, 12'
    };
    int[] valuesBad = {
  20 // violation 'level 2, expected level should be one of the following: 8, 12'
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
            throws Exception {
    }

    void methodWrapped(int p1,
        int p2, // violation 'level 8, expected level should be 12'
                 int p3) {      // ok, 17 >= 4 + 8 (12)
        int b = 1; int c = 2;
    }

    void methodBrace()
    {
    }
}
// xdoc section - end
