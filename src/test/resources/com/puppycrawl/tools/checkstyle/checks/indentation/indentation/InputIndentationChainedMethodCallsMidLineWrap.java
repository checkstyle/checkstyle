package com.puppycrawl.tools.checkstyle.checks.indentation.indentation; //indent:0 exp:0

/**                                                                           //indent:0 exp:0
 * This test-input is intended to be checked using following configuration:   //indent:1 exp:1
 *                                                                            //indent:1 exp:1
 * forceStrictCondition = false                                               //indent:1 exp:1
 * lineWrappingIndentation = 8                                                //indent:1 exp:1
 * tabWidth = 4                                                               //indent:1 exp:1
 */                                                                           //indent:1 exp:1
public class InputIndentationChainedMethodCallsMidLineWrap {                  //indent:0 exp:0

    private final InputIndentationChainedMethodCallsMidLineWrap field = this; //indent:4 exp:4

    void validCases() {                                                       //indent:4 exp:4
        wrapCheck(inner(1,                                                    //indent:8 exp:8
                2)).chained(3,                                                //indent:16 exp:16
                4);                                                           //indent:16 exp:16
        new Outer.Inner(                                                      //indent:8 exp:8
                1).chained(2,                                                 //indent:16 exp:16
                3);                                                           //indent:16 exp:16
        new Outer.                                                            //indent:8 exp:8
                Inner(1).chained(2,                                           //indent:16 exp:16
                3);                                                           //indent:16 exp:16
        this                                                                  //indent:8 exp:8
                .field.chained(1,                                             //indent:16 exp:16
                        2)                                                    //indent:24 exp:24
                .chained(3, 4);                                               //indent:16 exp:16
    }                                                                         //indent:4 exp:4

    void invalidCases() {                                                     //indent:4 exp:4
        wrapCheck(inner(1,                                                    //indent:8 exp:8
                2)).chained(3,                                                //indent:16 exp:16
            4);                                                               //indent:12 exp:16 warn
        this                                                                  //indent:8 exp:8
                .field.chained(1,                                             //indent:16 exp:16
                2)                                                            //indent:16 exp:24 warn
                .chained(3, 4);                                               //indent:16 exp:16
        wrapCheck(1).                                                         //indent:8 exp:8
                        chained(2,                                            //indent:24 exp:24
                        3);                                                   //indent:24 exp:32 warn
    }                                                                         //indent:4 exp:4

    InputIndentationChainedMethodCallsMidLineWrap wrapCheck(int a) {          //indent:4 exp:4
        return this;                                                          //indent:8 exp:8
    }                                                                         //indent:4 exp:4

    InputIndentationChainedMethodCallsMidLineWrap chained(int a, int b) {     //indent:4 exp:4
        return this;                                                          //indent:8 exp:8
    }                                                                         //indent:4 exp:4

    int inner(int a, int b) {                                                 //indent:4 exp:4
        return a + b;                                                         //indent:8 exp:8
    }                                                                         //indent:4 exp:4

    static class Outer {                                                      //indent:4 exp:4
        static class Inner {                                                  //indent:8 exp:8
            Inner(int a) {                                                    //indent:12 exp:12
            }                                                                 //indent:12 exp:12

            Inner chained(int a, int b) {                                     //indent:12 exp:12
                return this;                                                  //indent:16 exp:16
            }                                                                 //indent:12 exp:12
        }                                                                     //indent:8 exp:8
    }                                                                         //indent:4 exp:4

}                                                                             //indent:0 exp:0
