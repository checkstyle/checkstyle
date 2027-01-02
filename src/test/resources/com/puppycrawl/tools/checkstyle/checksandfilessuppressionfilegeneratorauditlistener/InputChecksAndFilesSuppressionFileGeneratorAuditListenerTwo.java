/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="com.puppycrawl.tools.checkstyle.checks.javadoc.JavadocVariableCheck"/>
    <module name="com.puppycrawl.tools.checkstyle.checks.whitespace.MethodParamPadCheck">
      <property name="id" value="MyModule"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checksandfilessuppressionfilegeneratorauditlistener;

public class InputChecksAndFilesSuppressionFileGeneratorAuditListenerTwo {

    private boolean isValid = true;

    private int count;

    public String sayHello (String name) {
        return "Hello, " + name + isValid + count;
    }

    public int getCount () {
        return count;
    }
}
