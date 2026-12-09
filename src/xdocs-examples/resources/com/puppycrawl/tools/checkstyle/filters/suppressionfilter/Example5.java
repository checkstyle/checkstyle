/*xml
<module name="Checker">
  <module name="SuppressionFilter">
    <property name="file" value="suppressionexample3.xml"/>
    <property name="reportUnused" value="true"/>
    <property name="severity" value="warning"/>
  </module>
  <module name="TreeWalker">
    <module name="MemberName"/>
    <module name="MagicNumber"/>
    <module name="com.puppycrawl.tools.checkstyle.checks.blocks.EmptyBlockCheck"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.filters.suppressionfilter;
// xdoc section - start
public class Example5 {

  // filtered violation below 'Name 'MyVariable' must match pattern'
  int MyVariable;

  int a = 10; // filtered violation ''10' is a magic number.'

  public void exampleMethod() {

    int num = 100; // filtered violation ''100' is a magic number.'

    if (true) {
      // violation above 'Must have at least one statement.'
    }
  }
}
// xdoc section - end
