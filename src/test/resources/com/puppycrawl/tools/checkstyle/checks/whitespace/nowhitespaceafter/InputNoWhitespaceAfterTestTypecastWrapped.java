/*
NoWhitespaceAfter
allowLineBreaks = (default)true
tokens = TYPECAST


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.nowhitespaceafter;

import java.io.Serializable;

public class InputNoWhitespaceAfterTestTypecastWrapped {
    void method() {
        // violation below '')' is followed by whitespace.'
        Runnable a = (Runnable & Serializable) () -> { };
        Runnable b = (Runnable & Serializable)() -> { };
        // violation below '')' is followed by whitespace.'
        Runnable c = (Runnable
                & Serializable) () -> { };
        Runnable d = (Runnable
                & Serializable)() -> { };
        // violation below '')' is followed by whitespace.'
        Runnable e = (Runnable & Serializable
                ) () -> { };
        Runnable f = (Runnable & Serializable
                )() -> { };
        // violation below '')' is followed by whitespace.'
        Runnable g = (Runnable & Serializable) /* 😀 */ () -> { };
        Runnable h = (Runnable
                & Serializable)/* 😀 */() -> { };
    }
}
