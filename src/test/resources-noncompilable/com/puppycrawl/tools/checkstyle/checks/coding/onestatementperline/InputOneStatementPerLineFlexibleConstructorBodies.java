/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="OneStatementPerLine"/>
  </module>
</module>
*/

// non-compiled with javac: Compilable with Java25

package com.puppycrawl.tools.checkstyle.checks.coding.onestatementperline;

class InputOneStatementPerLineFlexibleConstructorBodies {

    static class Before {
        Before(boolean stop) {
            int local = 1; super();
            // violation above 'Only one statement per line allowed.'
            int other = 2; int after = 3;
            // violation above 'Only one statement per line allowed.'
            if (stop) {
                return;
            }
        }
    }

    static class After {
        After(boolean stop) {
            super(); int local = 1;
            // violation above 'Only one statement per line allowed.'
            int other = 2;
            if (stop) {
                return;
            }
        }
    }

    static class Delegating {
        Delegating() throws Exception {
            int local = 1; this(true);
            // violation above 'Only one statement per line allowed.'
            int other = 2;
        }

        Delegating(boolean stop) throws Exception {
            try (AutoCloseable first = () -> { }; AutoCloseable second = () -> { }) {
            }
            int local = 1;
            super();
            int other = 2;
        }
    }
}
