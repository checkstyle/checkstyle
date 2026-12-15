/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="OneStatementPerLine">
      <property name="treatTryResourcesAsStatement" value="true"/>
    </module>
  </module>
</module>
*/

// non-compiled with javac: Compilable with Java25

package com.puppycrawl.tools.checkstyle.checks.coding.onestatementperline;

class InputOneStatementPerLineFlexibleConstructorBodiesCustom {

    static class Before {
        Before(boolean stop) throws Exception {
            try (AutoCloseable first = () -> { }; AutoCloseable second = () -> { }) {
                // violation above 'Only one statement per line allowed.'
            }
            int local = 1; super();
            // violation above 'Only one statement per line allowed.'
            if (stop) {
                return;
            }
        }
    }

    static class After {
        After(boolean stop) throws Exception {
            super();
            try (AutoCloseable first = () -> { };
                 AutoCloseable second = () -> { }) {
            }
            int local = 1; int other = 2;
            // violation above 'Only one statement per line allowed.'
        }
    }

    static class Delegating {
        Delegating() {
            int local = 1; this(true);
            // violation above 'Only one statement per line allowed.'
        }

        Delegating(boolean stop) {
            int local = 1;
            super();
            int other = 2;
        }
    }
}
