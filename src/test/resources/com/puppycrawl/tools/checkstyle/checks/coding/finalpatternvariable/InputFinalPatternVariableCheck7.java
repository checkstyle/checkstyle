/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="FinalPatternVariable"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.coding.finalpatternvariable;

public class InputFinalPatternVariableCheck7 {

    public void siblingNegatedFlow(Object obj, Object obj2) {
        if (obj instanceof String str) {
            // violation above "Pattern variable 'str' should be declared final."
            System.out.println(str);
        }
        if (!(obj2 instanceof String str)) {
            return;
        }
        str = "new value";
        System.out.println(str);
    }

    public void siblingElseReturnFlow(Object obj, Object obj2) {
        if (obj instanceof String str) {
            // violation above "Pattern variable 'str' should be declared final."
            System.out.println(str);
        }
        if (obj2 instanceof String str) {
            System.out.println(str);
        }
        else {
            return;
        }
        str = "new value";
        System.out.println(str);
    }
}
