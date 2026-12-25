/*
UnusedLocalVariable
allowUnnamedVariables = false
jdkVersion = (default)22


*/

package com.puppycrawl.tools.checkstyle.checks.coding.unusedlocalvariable;

public class InputUnusedLocalVariableSwitchCaseGroup {

    void declaredInOneCaseGroupUsedInLater(int x) {
        switch (x) {
            case 1:
                int a = 1;
                System.out.println(a);
                break;
            case 2:
                int b;
                break;
            case 3:
                b = 3;
                System.out.println(b);
                break;
            default:
                break;
        }
    }

    void usedInLastCaseGroupWithoutStatements(int x) {
        switch (x) {
            case 1:
                int c;
                break;
            case 2:
                c = 2;
                System.out.println(c);
            case 3:
            default:
        }
    }

    void onlyAssignedInLaterCaseGroup(int x) {
        switch (x) {
            case 1:
                int d; // violation 'Unused local variable 'd'.'
                break;
            case 2:
                d = 2;
                break;
            default:
                break;
        }
    }

    void unusedInLastCaseGroup(int x) {
        switch (x) {
            case 1:
                break;
            default:
                int e = 5; // violation 'Unused local variable 'e'.'
                break;
        }
    }

    void nestedSwitch(int x, int y) {
        switch (x) {
            case 1:
                int f = 1; // violation 'Unused local variable 'f'.'
                switch (y) {
                    case 1:
                        int g;
                        break;
                    default:
                        g = 2;
                        System.out.println(g);
                        break;
                }
                break;
            default:
                break;
        }
    }

    int switchExpression(int x) {
        return switch (x) {
            case 1:
                int h = 1;
                yield 0;
            default:
                h = 2;
                yield h;
        };
    }

    void blockInsideCaseGroup(int x) {
        switch (x) {
            case 1: {
                int i = 1; // violation 'Unused local variable 'i'.'
                break;
            }
            default:
                break;
        }
    }
}
