/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="com.puppycrawl.tools.checkstyle.checks.coding.EmptyStatementCheck">
      <property name="id" value="ModuleId"/>
      <property name="severity" value="warning"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.auditeventdefaultformatter;

public class InputAuditEventDefaultFormatterModuleId {
    void foo() {
        ; // violation 'Empty statement.'
    }
}
