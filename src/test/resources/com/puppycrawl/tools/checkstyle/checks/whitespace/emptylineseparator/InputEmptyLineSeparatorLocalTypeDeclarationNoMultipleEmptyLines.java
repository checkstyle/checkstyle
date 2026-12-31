/*
EmptyLineSeparator
allowNoEmptyLineBetweenFields = (default)false
allowMultipleEmptyLines = false
allowMultipleEmptyLinesInsideClassMembers = (default)true
tokens = (default)PACKAGE_DEF, IMPORT, STATIC_IMPORT, MODULE_IMPORT, CLASS_DEF, \
         INTERFACE_DEF, ENUM_DEF, ENUM_CONSTANT_DEF, STATIC_INIT, INSTANCE_INIT, \
         METHOD_DEF, CTOR_DEF, VARIABLE_DEF, RECORD_DEF, COMPACT_CTOR_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.emptylineseparator;

public class InputEmptyLineSeparatorLocalTypeDeclarationNoMultipleEmptyLines {

    void localTypeBeforeClosingBrace() {
        int before = 1;
        class Helper { }


    }

    void localVariableBeforeClosingBrace() {
        int before = 1;
        int after = 2;


    }

    void localClassAfterBlankLines() {
        int before = 1;


        class AfterBlankLines { }
    }

    void localRecordAfterBlankLines() {
        int before = 1;


        record AfterBlankLines(int x) { }
    }

    void localClassAfterCommentAndBlankLines() {
        int before = 1;


        // comment
        class AfterComment { }
    }

    int before;


    class MemberAfterBlankLines { // violation ''CLASS_DEF' has more than 1 empty lines before.'
    }

    int afterComment;


    // comment
    class MemberAfterComment { // violation above ''//' has more than 1 empty lines before.'
    }
}
