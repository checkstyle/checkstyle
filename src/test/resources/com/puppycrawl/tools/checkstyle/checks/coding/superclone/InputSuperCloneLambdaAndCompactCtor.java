/*
SuperClone

*/

package com.puppycrawl.tools.checkstyle.checks.coding.superclone;

public class InputSuperCloneLambdaAndCompactCtor {

    private final Runnable fieldLambda = () -> {
        try {
            super.clone();
        }
        catch (CloneNotSupportedException e) {
        }
    };

    private final CloneSupplier fieldRef = super::clone;

    @Override
    protected Object clone() throws CloneNotSupportedException {
        final CloneSupplier lambdaInOverride = () -> super.clone();
        return lambdaInOverride.get();
    }

    static class OuterWithLocalRecord {
        // violation 2 lines below 'Method 'clone' should call 'super.clone'.'
        @Override
        protected Object clone() throws CloneNotSupportedException {
            record LocalRecord(int x) {
                LocalRecord {
                    final CloneSupplier r = () -> {
                        try {
                            return super.clone();
                        }
                        catch (CloneNotSupportedException e) {
                            return null;
                        }
                    };
                }
            }
            return new Object();
        }
    }

    public record MyRecord(int x) {
        public MyRecord {
            final Runnable r = () -> {
                try {
                    super.clone();
                }
                catch (CloneNotSupportedException e) {
                }
            };
        }
    }

    @FunctionalInterface
    interface CloneSupplier {
        Object get() throws CloneNotSupportedException;
    }
}

