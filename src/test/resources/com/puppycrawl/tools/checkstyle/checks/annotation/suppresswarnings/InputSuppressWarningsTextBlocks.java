/*
SuppressWarnings
format = ^all$
tokens = METHOD_DEF

com.puppycrawl.tools.checkstyle.checks.SuppressWarningsHolder
aliasList = SuppressWarnings=WarningsCheck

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

    // violation 2 lines below 'The warning 'all' cannot be suppressed at this location'
    // violation 2 lines below 'The warning 'all' cannot be suppressed at this location'
    @SuppressWarnings(value = {"""
            all""", """
            all"""})
    void array() {
    }

    @SuppressWarnings("""
            a ll""")
    void textBlockWithSpace() {
        ; // violation 'Empty statement'
    }

    @SuppressWarnings("a ll")
    void stringWithSpace() {
        ; // violation 'Empty statement'
    }

    // violation below 'The warning 'all' cannot be suppressed at this location'
    @SuppressWarnings("all")
    void ordinaryString() {
        ;
    }

    // violation below 'The warning 'all' cannot be suppressed at this location'
    @SuppressWarnings({"checkstyle:all", true ? ("""
            all""") : "unused"})
    void mixed() {
        ;
    }

    // violation below 'The warning 'all' cannot be suppressed at this location'
    @SuppressWarnings(("""
            a\
            ll"""))
    void continued() {
        ;
    }

    @SuppressWarnings({"all\n", """
checkstyle:all
""", """
            all
            """})
    void trailingNewline() {
        ; // violation 'Empty statement'
    }

    private static final String all = "unused";

    @SuppressWarnings({(all), true ? "unused" : all, " EmptyStatement ", "\u0075nused"})
    void unrelatedWarnings() {
        ; // violation 'Empty statement'
    }

    @SuppressWarnings({"checkstyle:WarningsCheck", "all"})
    void explicitSuppression() {
    }

    void lastParameter(@SuppressWarnings(("EmptyStatement")) int value) {
        ; // violation 'Empty statement'
    }

    @SuppressWarnings({"EmptyStatement ", """
            EmptyStatement\s""", """
            EmptyStatement\n"""})
    void escapedWhitespace() {
        ; // violation 'Empty statement'
    }
}
