/*
SuperFinalize

*/

package com.puppycrawl.tools.checkstyle.checks.coding.superfinalize;

public class InputSuperFinalizeLambdaAndCompactCtor {

    @SuppressWarnings("deprecation")
    private final Runnable fieldLambda = () -> {
        try {
            super.finalize();
        }
        catch (Throwable e) {
        }
    };

    @Override
    @SuppressWarnings("deprecation")
    protected void finalize() throws Throwable {
        final Runnable lambdaInOverride = () -> {
            try {
                super.finalize();
            }
            catch (Throwable e) {
            }
        };
        lambdaInOverride.run();
    }

    static class OuterWithLocalRecord {
        // violation 3 lines below 'Method 'finalize' should call 'super.finalize'.'
        @Override
        @SuppressWarnings("deprecation")
        protected void finalize() throws Throwable {
            record LocalRecord(int x) {
                LocalRecord {
                    final Runnable r = () -> {
                        try {
                            super.finalize();
                        }
                        catch (Throwable e) {
                        }
                    };
                }
            }
        }
    }

    public record MyRecord(int x) {
        @SuppressWarnings("deprecation")
        public MyRecord {
            final Runnable r = () -> {
                try {
                    super.finalize();
                }
                catch (Throwable e) {
                }
            };
        }
    }

    static class OuterWithInstanceInit {
        // violation 3 lines below 'Method 'finalize' should call 'super.finalize'.'
        @Override
        @SuppressWarnings("deprecation")
        protected void finalize() throws Throwable {
            new Object() {
                {
                    try {
                        super.finalize();
                    }
                    catch (Throwable e) {
                    }
                }
            };
        }
    }

    static class OuterWithLocalClassCtor {
        // violation 3 lines below 'Method 'finalize' should call 'super.finalize'.'
        @Override
        @SuppressWarnings("deprecation")
        protected void finalize() throws Throwable {
            class Local {
                Local() throws Throwable {
                    super.finalize();
                }
            }
            new Local();
        }
    }
}

