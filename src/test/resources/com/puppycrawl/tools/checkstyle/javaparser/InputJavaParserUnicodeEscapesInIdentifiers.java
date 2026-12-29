package com.puppycrawl.tools.checkstyle.javaparser;

public class InputJavaParserUnicodeEscapesInIdentifiers {

    int \u0061bc = 1;

    int \uu0062cd = 2;

    int multiple\u0045sc\u0061pes = 3;

    int \uD801\uDC00abc = 4;

    int def\uD801\uDC00 = 5;

    int \uD801\uDC00\uD834\uDD7B = 6;

    int a\u0031b = 7;

    int a\uD834\uDD7BB = 8;

    int \u0024abc = 9;

    \u0046oo foo = new \u0046oo();

    void m\u0065thod(int p\u0061ram) {
        int local\u0048older = \u0061bc + p\u0061ram;
        method(1);
    }

    static class \u0046oo {
    }
}
