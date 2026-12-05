/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="ExceptionThrowShouldUseContext"/>
  </module>
</module>
*/
package com.puppycrawl.tools.checkstyle.checks.coding.exceptionthrowshouldusecontext;

import java.io.IOException;

// xdoc section - start
class Example1 {
  void method1(String someParameter) {
    try {
      riskyOperation();
    }
    catch (IOException ex1) {
      // violation below 'Exception throw should always use context variables.'
      throw new IllegalStateException("unable to process ", ex1);
    }
    catch (Exception ex2) {
      // ok, uses 'someParameter' in the exception constructor
      throw new IllegalStateException("unable to process " + someParameter, ex2);
    }
  }

  void method2(String someParameter) {
    if (someParameter.length() > 5) {
      // violation below 'Exception throw should always use context variables.'
      throw new IllegalStateException("too long");
    }
  }

  void method3(String someParameter) {
    if (someParameter == null) {
      // ok, uses 'someParameter' in the exception constructor
      throw new IllegalStateException("missing: " + someParameter);
    }
  }

  private void riskyOperation() throws IOException {
  }
}
// xdoc section - end
