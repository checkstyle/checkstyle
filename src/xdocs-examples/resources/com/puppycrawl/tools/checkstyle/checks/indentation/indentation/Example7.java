/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="Indentation">
      <property name="arrayInitIndent" value="2"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

// xdoc section - start
class Example7 {
    int a;
    int[] values = {
        1, 2, 3
    };
    int[] valuesTwoSpace = {
      10                        // ok, 4 + arrayInitIndent(2) = 6
    };
    int[] valuesBad = {
  20 // violation 'level 2, expected level should be one of the following: 6, 8'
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
        int p2,
                 int p3) {
        int b = 1; int c = 2;
    }

    void methodBrace()
    {
    }
}
// xdoc section - end
