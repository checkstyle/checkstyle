/*
EmptyLineSeparator
allowNoEmptyLineBetweenFields = (default)false
allowMultipleEmptyLines = (default)true
allowMultipleEmptyLinesInsideClassMembers = (default)true
tokens = (default)PACKAGE_DEF, IMPORT, STATIC_IMPORT, MODULE_IMPORT, CLASS_DEF, \
         INTERFACE_DEF, ENUM_DEF, ENUM_CONSTANT_DEF, STATIC_INIT, INSTANCE_INIT, \
         METHOD_DEF, CTOR_DEF, VARIABLE_DEF, RECORD_DEF, COMPACT_CTOR_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.emptylineseparator;


public class InputEmptyLineSeparatorLocalTypeDeclaration {

    void method() {
        int before = 1;
        class Helper { }
        System.out.println(before);
        record Point(int x) { }
        if (before > 0) {
            return;
        }
        enum Color { RED }
        int after = 2;
        interface Shape { }
        System.out.println(after);
    }

    void lambdaCase() {
        Runnable r = () -> {
            class Inner { }
            System.out.println("x");
        };
    }

    void switchColonCase(int x) {
        switch (x) {
            case 1: {
                class CaseLocal { }
                System.out.println("y");
                break;
            }
            default:
                break;
        }
    }

    void switchArrowCase(int x) {
        switch (x) {
            case 1 -> {
                class ArrowLocal { }
                System.out.println("z");
            }
            default -> {
            }
        }
    }

    class Member {
    }
    int field; // violation ''VARIABLE_DEF' should be separated from previous line.'

    void methodOne() {
    }
    void methodTwo() { // violation ''METHOD_DEF' should be separated from previous line.'
    }
}
