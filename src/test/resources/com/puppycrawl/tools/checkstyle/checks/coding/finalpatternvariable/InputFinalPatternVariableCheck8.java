/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="FinalPatternVariable"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.coding.finalpatternvariable;

public class InputFinalPatternVariableCheck8 {

    public int annotatedLocalVariable(Object obj) {
        if (obj instanceof String s) {
            // violation above "Pattern variable 's' should be declared final."
            @SuppressWarnings(value = "unused")
            int length = s.length();
            return length;
        }
        return 0;
    }

    public int annotatedFinalPatternVariable(Object obj) {
        if (obj instanceof final String str) {
            @SuppressWarnings(value = "unused")
            int length = str.length();
            return length;
        }
        return 0;
    }

    public int annotatedDeclarationOnly(Object obj) {
        int result = 0;
        if (obj instanceof final String str) {
            @SuppressWarnings(value = "unused")
            int length = str.length();
            result = length;
        }
        return result;
    }

    public int reassignedAfterAnnotatedDeclaration(Object obj) {
        if (obj instanceof String s) {
            @SuppressWarnings(value = "unused")
            int length = s.length();
            s = "x" + length;
            return s.length();
        }
        return 0;
    }
}
