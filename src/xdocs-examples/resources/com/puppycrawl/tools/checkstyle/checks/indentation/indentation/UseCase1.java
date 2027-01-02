/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="Indentation"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;

// xdoc section - start
class UseCase1 {
  // Comment indentation is not checked by Indentation.
    int a = 1; int b = 2;       // ok, only 'int a' start is checked

    void method() {
        if (a == 1
                && b == 2) {    // ok, wrapped expression not forced to join
          int c = 3; // violation 'level 10, expected level should be 12'
        }
    }
}
// xdoc section - end
