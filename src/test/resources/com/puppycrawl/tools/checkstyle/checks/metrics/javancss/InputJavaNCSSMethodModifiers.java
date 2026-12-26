/*
JavaNCSS
methodMaximum = 0
classMaximum = (default)1500
fileMaximum = (default)2000
recordMaximum = (default)150


*/

package com.puppycrawl.tools.checkstyle.checks.metrics.javancss;

public interface InputJavaNCSSMethodModifiers {

    static int staticMethod(int x) { // violation 'NCSS for this method is 4 (max allowed is 0).'
        if (x > 0) {
            return 1;
        }
        return 0;
    }

    default int defaultMethod(int x) { // violation 'NCSS for this method is 4 (max allowed is 0).'
        if (x > 0) {
            return 1;
        }
        return 0;
    }

    default int switchDefault(int x) { // violation 'NCSS for this method is 4 (max allowed is 0).'
        switch (x) {
            default:
                return -1;
        }
    }

    // violation below 'NCSS for this method is 3 (max allowed is 0).'
    default void synchronizedStatement(Object lock) {
        synchronized (lock) {
            lock.notify();
        }
    }

    class Nested {
        // violation below 'NCSS for this method is 1 (max allowed is 0).'
        synchronized void synchronizedMethod() {
        }
    }
}
