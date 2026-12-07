package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;       //indent:0 exp:0

import java.util.function.Supplier;                                           //indent:0 exp:0

/**                                                                           //indent:0 exp:0
 * This test-input is intended to be checked using following configuration:   //indent:1 exp:1
 *                                                                            //indent:1 exp:1
 * arrayInitIndent = 2                                                        //indent:1 exp:1
 * basicOffset = 2                                                            //indent:1 exp:1
 * braceAdjustment = 0                                                        //indent:1 exp:1
 * caseIndent = 2                                                             //indent:1 exp:1
 * forceStrictCondition = false                                               //indent:1 exp:1
 * lineWrappingIndentation = 4                                                //indent:1 exp:1
 * tabWidth = 4                                                               //indent:1 exp:1
 * throwsIndent = 4                                                           //indent:1 exp:1
 */                                                                           //indent:1 exp:1
public class InputIndentationMultipleLambdaArguments {                        //indent:0 exp:0
  public static void main(String[] args) {                                    //indent:2 exp:2
    foo(() -> {                                                               //indent:4 exp:4
      return null;                                                            //indent:6 exp:6
    }, () -> {                                                                //indent:4 exp:4
      return null;                                                            //indent:6 exp:6
    });                                                                       //indent:4 exp:4
    foo(() -> {                                                               //indent:4 exp:4
      return null;                                                            //indent:6 exp:6
    }, () -> {                                                                //indent:4 exp:4
    return null;                                                              //indent:4 exp:6,8,10 warn
    });                                                                       //indent:4 exp:4
  }                                                                           //indent:2 exp:2

  public static void foo(Supplier<Object> x, Supplier<Object> y) {}           //indent:2 exp:2
}                                                                             //indent:0 exp:0
