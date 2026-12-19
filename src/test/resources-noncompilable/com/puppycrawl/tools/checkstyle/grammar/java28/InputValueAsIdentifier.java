// non-compiled with javac: compilable with Java28 --enable-preview

package com.puppycrawl.tools.checkstyle.grammar.java28;

class InputValueAsIdentifier {
    int value = 1;

    int value() {
        return value;
    }
}
