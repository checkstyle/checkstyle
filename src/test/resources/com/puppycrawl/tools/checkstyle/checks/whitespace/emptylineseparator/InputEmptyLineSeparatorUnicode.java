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

public class InputEmptyLineSeparatorUnicode {

    // 😀 comment at start of line
    int a;

    /* 😀 */ // comment after block comment is not at start of line
    static {
    }


    // 😀 comment after multiple empty lines
    int c; // violation ''VARIABLE_DEF' has more than 1 empty lines before.'

    /* 😀😀😀 */ // comment after multiple supplementary chars
    static {
    }


    // initializer // violation ''//' has more than 1 empty lines before.'
    /* setup */ // details
    static {
    }


    /* setup */ // details // violation ''/\*' has more than 1 empty lines before.'
    static {
    }
}
