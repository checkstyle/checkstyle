/*
UnnecessaryNullCheckWithInstanceOf

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessarynullcheckwithinstanceof;

public class InputUnnecessaryNullCheckWithInstanceOfBooleanCondition {

    public void testBooleanCondition(Boolean a, Boolean b) {
        if (a != null && a && a instanceof Boolean) {
            System.out.println("ok");
        }
        if (a != null && (b || a) && a instanceof Boolean) {
            System.out.println("ok");
        }
        if (a != null && !a && a instanceof Boolean) {
            System.out.println("ok");
        }
        if (a instanceof Boolean && a) {
            System.out.println("ok");
        }
    }

    boolean ternaryCondition(Boolean a, boolean b) {
        return a != null && (a ? b : !b) && a instanceof Boolean;
    }

    boolean parenthesizedCondition(Boolean a, boolean b) {
        return a != null && ((a) ? b : !b) && a instanceof Boolean;
    }

    boolean nestedIf(Boolean a, int value) {
        return a != null && switch (value) {
            default -> {
                if (a) {
                    yield true;
                }
                yield value > 0;
            }
        } && a instanceof Boolean;
    }

    boolean nestedWhile(Boolean a, int value) {
        return a != null && switch (value) {
            default -> {
                while (a) {
                    yield true;
                }
                yield value > 0;
            }
        } && a instanceof Boolean;
    }

    boolean differentOperand(Boolean a, boolean b) {
        // violation below 'Unnecessary nullity check'
        return a != null && b && a instanceof Boolean;
    }

    boolean unboxingAfterInstanceOf(Boolean a) {
        // violation below 'Unnecessary nullity check'
        return a != null && a instanceof Boolean && a;
    }

    boolean ternaryResult(Boolean a, Boolean b, boolean flag) {
        // violation below 'Unnecessary nullity check'
        return a != null && (flag ? a : b) == b && a instanceof Boolean;
    }

    boolean methodArgument(Boolean a) {
        // violation below 'Unnecessary nullity check'
        return a != null && Boolean.TRUE.equals(a) && a instanceof Boolean;
    }
}
