/*
ExecutableStatementCount
max = 0
tokens = (default)CTOR_DEF,METHOD_DEF,INSTANCE_INIT,STATIC_INIT,SLIST,COMPACT_CTOR_DEF,LAMBDA


*/

package com.puppycrawl.tools.checkstyle.checks.sizes.executablestatementcount;

public class InputExecutableStatementCountSwitchCaseGroups {

    // violation below 'Executable statement count is 4 (max allowed is 0).'
    int b(int k) {
        switch (k) {
            case 1:
                return 1;
            case 2:
                return 2;
            default:
                return 3;
        }
    }

    // violation below 'Executable statement count is 4 (max allowed is 0).'
    int c(int k) {
        switch (k) {
            case 1: {
                return 1;
            }
            case 2: {
                return 2;
            }
            default: {
                return 3;
            }
        }
    }

    // violation below 'Executable statement count is 6 (max allowed is 0).'
    void d(int k) {
        switch (k) {
            case 1:
                k++;
                break;
            case 2:
                k--;
                k--;
                break;
        }
    }

    // violation below 'Executable statement count is 8 (max allowed is 0).'
    void bracedPlus(int k) {
        switch (k) {
            case 1: { k++; } k++; break;
            case 2: { k++; } k++; break;
            default: break;
        }
    }

    // violation below 'Executable statement count is 9 (max allowed is 0).'
    void multipleVariables(int k) {
        switch (k) {
            case 1:
                int a = 1, b = 2;
                break;
            case 2:
                int c = 1, d = 2, e = 3;
                break;
            default:
                break;
        }
    }

    // violation below 'Executable statement count is 9 (max allowed is 0).'
    void bracedMultipleVariables(int k) {
        switch (k) {
            case 1: {
                int a = 1, b = 2;
                break;
            }
            case 2: {
                int c = 1, d = 2, e = 3;
                break;
            }
            default:
                break;
        }
    }

    // violation below 'Executable statement count is 5 (max allowed is 0).'
    void localTypesUnbraced(int k) {
        switch (k) {
            case 1:
                class LocalClass { }
                break;
            case 2:
                enum LocalEnum { }
                break;
            case 3:
                interface LocalInterface { }
                break;
            default:
                record LocalRecord() { }
                break;
        }
    }

    // violation below 'Executable statement count is 5 (max allowed is 0).'
    void localTypesBraced(int k) {
        switch (k) {
            case 1: {
                class LocalClass { }
                break;
            }
            case 2: {
                enum LocalEnum { }
                break;
            }
            case 3: {
                interface LocalInterface { }
                break;
            }
            default: {
                record LocalRecord() { }
                break;
            }
        }
    }
}
