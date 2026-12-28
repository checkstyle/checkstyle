/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="PatternVariableAssignment"/>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.coding.patternvariableassignment;

public class InputPatternVariableAssignmentLoopScope2 {

    private String s;

    public void testOrNegatedWhile(Object obj, boolean flag) {
        while (flag || !(obj instanceof String s)) {
            s = "in";
            obj = new Object();
        }
        s = s.trim(); // violation 'Assignment of pattern variable 's' is not allowed.'
    }

    public void testNegatedAndWhile(Object obj, boolean flag) {
        while (!(obj instanceof String s) && flag) {
            s = "in";
        }
        s = "after";
    }

    public void testNegatedWhileWithBreak(Object obj, boolean flag) {
        while (!(obj instanceof String s)) {
            if (flag) {
                break;
            }
            obj = new Object();
        }
        s = "after";
    }

    public void testForIteratorReassignment(Object obj) {
        for (; obj instanceof String s; s = s.trim()) {
            // violation above 'Assignment of pattern variable 's' is not allowed.'
            System.out.println(s);
        }
    }

    public void testDoWhilePositive(Object obj) {
        do {
            s = "x";
        } while (obj instanceof String s);
        s = "after";
    }

    public void testDoWhileNegated(Object obj) {
        do {
            s = "x";
        } while (!(obj instanceof String s));
        s = s.trim(); // violation 'Assignment of pattern variable 's' is not allowed.'
    }

    public void testNonFlowScopingLoopCondition(Object obj, boolean flag) {
        while ((obj instanceof String s) == flag) {
            s = "x";
        }
        s = "after";
    }

    public void testNegatedWhileUnbracedBreak(Object obj) {
        while (!(obj instanceof String s)) break;
        s = "after";
    }

    public void testNegatedWhileNestedLoopBreak(Object obj, boolean flag) {
        while (!(obj instanceof String s))
            while (flag) {
                break;
            }
        s = s.trim(); // violation 'Assignment of pattern variable 's' is not allowed.'
    }

    public void testNegatedWhileLabeledBlockBreak(Object obj, boolean flag) {
        while (!(obj instanceof String s)) {
            blk: {
                if (flag) {
                    break blk;
                }
            }
            obj = new Object();
        }
        s = s.trim(); // violation 'Assignment of pattern variable 's' is not allowed.'
    }

    public void testNegatedWhileBracedNestedLoopBreak(Object obj, boolean flag) {
        while (!(obj instanceof String s)) {
            while (flag) {
                break;
            }
            obj = new Object();
        }
        s = s.trim(); // violation 'Assignment of pattern variable 's' is not allowed.'
    }

    public void testNegatedWhileOuterLabeledBreak(Object obj, boolean flag) {
        outer:
        while (!(obj instanceof String s)) {
            if (flag) {
                break outer;
            }
            obj = new Object();
        }
        s = "after";
    }
}
