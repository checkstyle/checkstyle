//                                                                        //indent:0 exp:0

package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;   //indent:0 exp:0

/* Config:                                                                //indent:0 exp:0
 *                                                                        //indent:1 exp:1
 * forceStrictCondition = true                                            //indent:1 exp:1
 */                                                                       //indent:1 exp:1

class InputIndentationSubMethodCallForceStrict {                          //indent:0 exp:0

    void testDotAlignedChainWithForceStrict() {                           //indent:4 exp:4
        final StringBuilder sb = new StringBuilder();                     //indent:8 exp:8
        sb.append("a")                                                    //indent:8 exp:8
          .append("b")                                                    //indent:10 exp:12 warn
          .append("c")                                                    //indent:10 exp:12 warn
            .append("d");                                                 //indent:12 exp:12

        sb.append("x")                                                    //indent:8 exp:8
            .append("y")                                                  //indent:12 exp:12
            .append("z");                                                 //indent:12 exp:12
    }                                                                     //indent:4 exp:4

}                                                                         //indent:0 exp:0
