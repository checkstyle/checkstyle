/*
InnerTypeLast


*/

package com.puppycrawl.tools.checkstyle.checks.design.innertypelast;

public class InputInnerTypeLastClass {
        public int test1 = 100;

        public void methodTestInner1() {
                double test2 = 200;

                class InnerInMethod1 {
                        void methodTest1() {
                                System.identityHashCode("test1");
                        }
                }

                int test3 = 300;
        }

        public void methodTestInner2() {
                int test5 = 500;

                class InnerInMethod2 {
                        int test6 = 500;
                }

                int test6 = 600;
                int test8 = 800;
        }

        class Inner1 {
                int test4 = 400;

                public void methodTestInner3() {
                        int test9 = 500;

                        class InnerInMethod3 {
                                int test10 = 500;
                        }

                        int test11 = 600;
                        int test12 = 800;
                }
        }

        // violation below 'fields and methods should be before inner types.'
        void methodTest2() {
                System.identityHashCode("test2");
        }
}

class Temp2 {
        class Inner1 {
                int test4 = 400;

                public void methodTestInner3() {
                        int test9 = 500;

                        class InnerInMethod3 {
                                int test10 = 500;
                        }

                        int test11 = 600;
                        int test12 = 800;
                }
        }

        // violation below 'fields and methods should be before inner types.'
        void methodTest2() {
                System.identityHashCode("test2");
        }

        // violation below 'fields and methods should be before inner types.'
        private int i = 0;
}

class Temp3 {

    class InnerCheck {
        private int I = 0;
    }

        // violation below 'fields and methods should be before inner types.'
        public int[] getDefaultTokens()
    {
        return new int[]{1, };
    }
}

class Temp4 {

    class InnerCheck {
        class InnerInnerCheck {
            private int a = 0;
        }

        class InnerInnerCheck2 {
            private int a = 0;
        }

                // violation below 'fields and methods should be before inner types.'
                private int I = 0;
    }
}
