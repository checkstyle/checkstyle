/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="FinalPatternVariable"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.coding.finalpatternvariable;

public class InputFinalPatternVariableCheck3 {

    private int count;

    void postIncrement(Object o) {
        if (o instanceof Integer i) {
            i++;
        }
        if (o instanceof Integer count) {
            count++;
        }
    }

    void preIncrement(Object o) {
        if (o instanceof Integer i) {
            ++i;
        }
    }

    void postDecrement(Object o) {
        if (o instanceof Integer i) {
            i--;
        }
    }

    void preDecrement(Object o) {
        if (o instanceof Integer i) {
            --i;
        }
    }

    void unchanged(Object o) {
        // violation below "Pattern variable 'i' should be declared final."
        if (o instanceof Integer i) {
            System.out.println(i);
        }
    }
}
