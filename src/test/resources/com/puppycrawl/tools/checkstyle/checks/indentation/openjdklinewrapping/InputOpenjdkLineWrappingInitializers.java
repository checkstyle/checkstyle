/*
OpenjdkLineWrapping


*/

package com.puppycrawl.tools.checkstyle.checks.indentation.openjdklinewrapping;

import java.io.StringReader;
import java.util.function.IntSupplier;

class InputOpenjdkLineWrappingInitializers {
    int field =
            10;
    int wrongField =
        10; // violation 'incorrect indentation level 8'

    void assignments(boolean first, boolean second) throws Exception {
        int x =
            10; // violation 'incorrect indentation level 12'
        int y =
                10;
        x =
            10; // violation 'incorrect indentation level 12'
        x =
                10;
        x = y =
                10;
        IntSupplier supplier =
                () -> 1;
        IntSupplier wrongSupplier =
            () -> 1; // violation 'incorrect indentation level 12'
        int[] array =
                {1, 2};
        int[] wrongArray =
            {1, 2}; // violation 'incorrect indentation level 12'
        boolean aligned =
                first
                || second;
        int nested =
                sum(
                        1, 2);
        int wrongNested =
                sum(
                1, 2); // violation 'incorrect indentation level 16'
        try (StringReader reader =
                new StringReader("")) {
            reader.read();
        }
        try (StringReader reader =
                     new StringReader("")) {
            reader.read();
        }
        try (StringReader reader =
                 new StringReader("")) { // violation 'incorrect indentation level 17'
            reader.read();
        }
    }

    int sum(int first, int second) {
        return first + second;
    }
}
