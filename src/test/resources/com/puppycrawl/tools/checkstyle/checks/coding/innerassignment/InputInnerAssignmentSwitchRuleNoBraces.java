/*
InnerAssignment

*/

package com.puppycrawl.tools.checkstyle.checks.coding.innerassignment;

public class InputInnerAssignmentSwitchRuleNoBraces {

    void test(boolean cond, int x) {
        int a = 0;
        int b = 0;

        if (cond)
            switch (x) {
                case 1 -> a = 1;
                case 2 -> b = (a = 2); // violation 'Inner assignments should be avoided'
            }
        else
            switch (x) {
                case 1 -> a = 3;
                case 2 -> b = (a = 4); // violation 'Inner assignments should be avoided'
            }

        while (cond)
            switch (x) {
                case 1 -> a = 5;
                case 2 -> b = (a = 6); // violation 'Inner assignments should be avoided'
            }

        for (int i = 0; i < 1; i++)
            switch (x) {
                case 1 -> a = 7;
                case 2 -> b = (a = 8); // violation 'Inner assignments should be avoided'
            }

        do
            switch (x) {
                case 1 -> a = 9;
                case 2 -> b = (a = 10); // violation 'Inner assignments should be avoided'
            }
        while (cond);

        label:
            switch (x) {
                case 1 -> a = 11;
                case 2 -> b = (a = 12); // violation 'Inner assignments should be avoided'
            }

        // Inner assignment should still be reported
        b = (a = 13); // violation 'Inner assignments should be avoided'

        // Switch expression assignment should still be reported
        b = switch (x) {
            case 1 -> a = 14; // violation 'Inner assignments should be avoided'
            default -> 0;
        };
    }
}

