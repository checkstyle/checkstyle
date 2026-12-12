/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="PatternVariableAssignment"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.coding.patternvariableassignment;

public class InputPatternVariableAssignmentCheck5 {

    void testWhile(Object o) {
        while (o instanceof String s) {
            s = s.trim(); // violation "Assignment of pattern variable 's' is not allowed."
        }
    }

    void testFor(Object o) {
        for (; o instanceof String s; ) {
            s = s.trim(); // violation "Assignment of pattern variable 's' is not allowed."
        }
    }

    void testForUpdate(Object o) {
        for (; o instanceof String s; s = s.trim()) { // violation "Assignment of pattern variable 's' is not allowed."
            System.out.println(s);
        }
    }

    void testWhileUnbraced(Object o) {
        while (o instanceof String s)
            s = s.trim(); // violation "Assignment of pattern variable 's' is not allowed."
    }

    void testAfterLoop(Object o) {
        while (o instanceof String s) {
            System.out.println(s);
        }
        String s = "local";
        s = s.trim();
    }
}
