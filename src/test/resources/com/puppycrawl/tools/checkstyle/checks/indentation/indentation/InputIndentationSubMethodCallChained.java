package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;        //indent:0 exp:0

/**                                                                            //indent:0 exp:0
 * This test-input is intended to be checked using following configuration:    //indent:1 exp:1
 *                                                                             //indent:1 exp:1
 * arrayInitIndent = 4                                                         //indent:1 exp:1
 * basicOffset = 4                                                             //indent:1 exp:1
 * braceAdjustment = 0                                                         //indent:1 exp:1
 * caseIndent = 4                                                              //indent:1 exp:1
 * forceStrictCondition = false                                                //indent:1 exp:1
 * lineWrappingIndentation = 4                                                 //indent:1 exp:1
 * tabWidth = 4                                                                //indent:1 exp:1
 * throwsIndent = 4                                                            //indent:1 exp:1
 *                                                                             //indent:1 exp:1
 */                                                                            //indent:1 exp:1
class InputIndentationSubMethodCallChained {                                   //indent:0 exp:0

    void testDotAlignedAndWrappedEdgeCases(StringBuilder sb) {                 //indent:4 exp:4
        String chain = "";                                                     //indent:8 exp:8
        if (!chain.isEmpty()) {                                                //indent:8 exp:8
            sb.append("x")                                                     //indent:12 exp:12
              .append("y")                                                     //indent:14 exp:14
              .append("z")                                                     //indent:14 exp:14
                .append("w");                                                  //indent:16 exp:16
        }                                                                      //indent:8 exp:8
        sb.append("a")                                                         //indent:8 exp:8
         .append("b")                                                          //indent:9 exp:12 warn
        .append("c")                                                           //indent:8 exp:12 warn
            .append("d");                                                      //indent:12 exp:12
        chain = sb.append("a")                                                 //indent:8 exp:8
                  .append("b")                                                 //indent:18 exp:18
                  .append("c")                                                 //indent:18 exp:18
            .toString();                                                       //indent:12 exp:12
        chain = sb.append("a")                                                 //indent:8 exp:8
        .toString();                                                           //indent:8 exp:12 warn
        f().concat("a")                                                        //indent:8 exp:8
           .concat("b")                                                        //indent:11 exp:11
            .concat("c");                                                      //indent:12 exp:12
        f()                                                                    //indent:8 exp:8
        .concat("a")                                                           //indent:8 exp:12 warn
        .concat("b")                                                           //indent:8 exp:12 warn
            .concat("c");                                                      //indent:12 exp:12
        sb.append("a")                                                         //indent:8 exp:8
          .                                                                    //indent:10 exp:12 warn
        append("b")                                                            //indent:8 exp:12 warn
            .append("c");                                                      //indent:12 exp:12
sb.append("a")                                                                 //indent:0 exp:8 warn
  .append("b")                                                                 //indent:2 exp:12 warn
            .append("c");                                                      //indent:12 exp:12
        chain = "val"                                                          //indent:8 exp:8
                // comment inside wrapped receiver                             //indent:16 exp:16
                .trim();                                                       //indent:16 exp:16
        chain = ((String) f())                                                 //indent:8 exp:8
                .trim();                                                       //indent:16 exp:16
        chain = ((String)                                                      //indent:8 exp:8
        f())                                                                   //indent:8 exp:12 warn
                .trim();                                                       //indent:16 exp:16
    }                                                                          //indent:4 exp:4

    private static String f() {                                                //indent:4 exp:4
        return "";                                                             //indent:8 exp:8
    }                                                                          //indent:4 exp:4

    String testReturnDotWrappedCall(String s) {                                //indent:4 exp:4
        return s.trim()                                                        //indent:8 exp:8
            .concat(                                                           //indent:12 exp:12
            "a");                                                              //indent:12 exp:12
    }                                                                          //indent:4 exp:4

}                                                                              //indent:0 exp:0
