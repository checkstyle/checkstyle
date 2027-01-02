/*
UnnecessaryNullCheckWithInstanceOf

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessarynullcheckwithinstanceof;

public class InputUnnecessaryNullCheckWithInstanceOfParentheses {
    public void testParentheses(Object obj, Object other) {
        if ((obj) != null && obj instanceof String) { // violation 'Unnecessary nullity check'
        }
        if ((obj) != null && (obj) instanceof String) { // violation 'Unnecessary nullity check'
        }
        if (null != ((obj)) && ((obj)) instanceof String) { // violation 'Unnecessary nullity check'
        }
        if (((obj)) != (null) && obj instanceof String) { // violation 'Unnecessary nullity check'
        }
        if ((null) != (obj) && obj instanceof String) { // violation 'Unnecessary nullity check'
        }
        if ((obj) != null && other instanceof String) {
        }
        if ((obj) != other && obj instanceof String) {
        }
    }
}
