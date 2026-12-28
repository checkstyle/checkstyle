/* Config:                                                      //indent:0 exp:0
 * tabWidth = 4                                                 //indent:1 exp:1
 */                                                             //indent:1 exp:1

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation; //indent:0 exp:0

public class InputIndentationAnnotationArrayInitCodePoints {    //indent:0 exp:0
    @interface A { String[] value(); }                          //indent:4 exp:4

    @A(value = {  "a",                                          //indent:4 exp:4
                   "b"})                                        //indent:19 exp:19
    int x;                                                      //indent:4 exp:4

    @interface B { String[] 𝒜(); }                              //indent:4 exp:4

    @B(𝒜 = {  "a",                                              //indent:4 exp:4
              "b"})                                             //indent:14 exp:14
    int y;                                                      //indent:4 exp:4

    @B(𝒜 = {  "a",                                              //indent:4 exp:4
             "b"})                                              //indent:13 exp:8,14,15 warn
    int z;                                                      //indent:4 exp:4

    @B(𝒜 =	{  "a",                                              //indent:4 exp:4
               "b"})                                            //indent:15 exp:15
    int w;                                                      //indent:4 exp:4
}                                                               //indent:0 exp:0
