/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="com.puppycrawl.tools.checkstyle.checks.blocks.LeftCurlyCheck">
      <property name="option" value="nl"/>
    </module>
    <module name="com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocVariableCheck">
      <property name="id" value="JavadocModuleId"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checksandfilessuppressionfilegeneratorauditlistener;

public class InputChecksAndFilesSuppressionFileGeneratorAuditListener {

    private boolean isValid = true;

    private int count;

    public String sayHello(String name) {
        return "Hello, " + name + isValid + count;
    }
}
