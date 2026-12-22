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

    public void otherVariableReassigned(Object obj) {
        int count = 0;
        if (obj instanceof String str) {
            // violation above "Pattern variable 'str' should be declared final."
            System.out.println(str);
        }
        count = 1;
        System.out.println(count);
    }

    public void nestedIfBodySiblingFlow(Object obj, Object obj2, Object obj3) {
        if (obj instanceof String str) {
            // violation above "Pattern variable 'str' should be declared final."
            System.out.println(str);
        }
        if (obj2 != null) {
            if (!(obj3 instanceof String str)) {
                return;
            }
            str = "new value";
            System.out.println(str);
        }
    }

    public void siblingNegatedFlowThenPlainIf(Object obj, Object obj2) {
        if (obj instanceof String str) {
            // violation above "Pattern variable 'str' should be declared final."
            System.out.println(str);
        }
        if (!(obj2 instanceof String str)) {
            return;
        }
        if (obj != null) {
            System.out.println(obj);
        }
        str = "new value";
        System.out.println(str);
    }
}
