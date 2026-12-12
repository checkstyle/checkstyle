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

    void nestedMethodArg(Object o) {
        if (o instanceof Integer i) {
            System.out.println(i++);
        }
    }

    void nestedArrayIndex(Object o) {
        if (o instanceof Integer i) {
            int[] arr = new int[1];
            arr[0] = i++;
        }
    }

    void nestedBinaryExpr(Object o) {
        if (o instanceof Integer i) {
            int x = i++ + 1;
        }
    }

    void unchanged(Object o) {
        // violation below "Pattern variable 'i' should be declared final."
        if (o instanceof Integer i) {
            System.out.println(i);
        }
    }
}
