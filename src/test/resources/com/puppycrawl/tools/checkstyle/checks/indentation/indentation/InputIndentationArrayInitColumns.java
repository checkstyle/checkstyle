/* Config:                                                               //indent:0 exp:0
 *                                                                       //indent:1 exp:1
 * tabWidth = 8                                                          //indent:1 exp:1
 * forceStrictCondition = true                                           //indent:1 exp:1
 */                                                                      //indent:1 exp:1

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;  //indent:0 exp:0

public class InputIndentationArrayInitColumns {                          //indent:0 exp:0
    @interface Labels {                                                  //indent:4 exp:4
        String label();                                                  //indent:8 exp:8
        String[] values();                                               //indent:8 exp:8
    }                                                                    //indent:4 exp:4

    @Labels(label = "A", values = { "first",                             //indent:4 exp:4
                                    "second"})                           //indent:36 exp:36
    static class Ascii {}                                                //indent:4 exp:4

    @Labels(label = "🚀", values = { "first",                             //indent:4 exp:4
                                    "second"})                           //indent:36 exp:36
    static class Supplementary {}                                        //indent:4 exp:4

    @Labels(label = "🚀", values = { "first",                             //indent:4 exp:4
                                   "second"})                            //indent:35 exp:8,36,38 warn
    static class Misaligned {}                                           //indent:4 exp:4

    @Labels(label = "🚀",	values = {	"first",                          //indent:4 exp:4
                                                "second"})               //indent:48 exp:48
    static class WithTabs {}                                             //indent:4 exp:4

    //below indent:4 exp:4
    int[] numbers	= {	1,
                                2};                                      //indent:32 exp:32

    //below indent:4 exp:4
    int[] invalid	= {	1,
                           2};                                           //indent:27 exp:8,30,32 warn

    @Labels(label = "A", values =                                        //indent:4 exp:4
    //below indent:8 exp:8
        {
            "first"                                                      //indent:12 exp:12
        }                                                                //indent:8 exp:8
    )                                                                    //indent:4 exp:4
    static class AnnotationBraceOnOwnLine {}                             //indent:4 exp:4

    //below indent:4 exp:4
    @Labels(label = "A", values = {
                                      "first"                            //indent:38 exp:8 warn
    })                                                                   //indent:4 exp:4
    static class AnnotationBraceAtEndOfLine {}                           //indent:4 exp:4

    int[] arrayBraceOnOwnLine =                                          //indent:4 exp:4
    //below indent:8 exp:8
        {
            1                                                            //indent:12 exp:8 warn
        };                                                               //indent:8 exp:8
}                                                                        //indent:0 exp:0
