/*
SuppressWarnings
format = ^all$
tokens = METHOD_DEF

com.puppycrawl.tools.checkstyle.checks.SuppressWarningsHolder
aliasList = (default)(null)

com.puppycrawl.tools.checkstyle.filters.SuppressWarningsFilter

com.puppycrawl.tools.checkstyle.checks.coding.EmptyStatementCheck

*/

package com.puppycrawl.tools.checkstyle.checks.annotation.suppresswarnings;

public class InputSuppressWarningsTextBlocks {
    @SuppressWarnings("""
            checkstyle:EmptyStatement""")
    void allowed() {
        ;
    }

    @Deprecated
    // violation below 'The warning 'all' cannot be suppressed at this location'
    @SuppressWarnings("""
            all""")
    void forbidden() {
        ;
    }

    // violation below 'The warning 'all' cannot be suppressed at this location'
    @SuppressWarnings(true ? "unchecked" : """
            all""")
    void conditional() {
    }

    // violation below 'The warning 'all' cannot be suppressed at this location'
    @SuppressWarnings(value = {"""
            all"""})
    void array() {
    }

    @SuppressWarnings("""
            a ll""")
    void textBlockWithSpace() {
    }

    @SuppressWarnings("a ll")
    void stringWithSpace() {
    }

    @SuppressWarnings("all")
    void ordinaryString() {
        ;
    }
}
