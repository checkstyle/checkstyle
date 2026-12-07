package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;        //indent:0 exp:0

import java.nio.file.Path;                                                     //indent:0 exp:0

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
public class InputIndentationSubMethodCall {                                   //indent:0 exp:0

    void testAssignmentWrapping(Path destinationPath, Path sourcePath) {       //indent:4 exp:4
        Path destPath;                                                         //indent:8 exp:8
        destPath = destinationPath                                             //indent:8 exp:8
.resolve(sourcePath.subpath(0, 1));                                            //indent:0 exp:12 warn
        destPath = destinationPath                                             //indent:8 exp:8
        .resolve(sourcePath.subpath(0, 1));                                    //indent:8 exp:12 warn
        destPath = destinationPath                                             //indent:8 exp:8
            .resolve(sourcePath.subpath(0, 1));                                //indent:12 exp:12

        destPath =                                                             //indent:8 exp:8
            destinationPath                                                    //indent:12 exp:12
.resolve(sourcePath.subpath(0, 1));                                            //indent:0 exp:12 warn

        destPath = destinationPath                                             //indent:8 exp:8
.resolve(sourcePath.subpath(0, 1))                                             //indent:0 exp:12 warn
.normalize();                                                                  //indent:0 exp:12 warn
    }                                                                          //indent:4 exp:4

    void testCompoundAndBinaryExpressions() {                                  //indent:4 exp:4
        int b = 1;                                                             //indent:8 exp:8
        int c = 2;                                                             //indent:8 exp:8
        b = Integer                                                            //indent:8 exp:8
.parseInt("1") + c;                                                            //indent:0 exp:12 warn
        b += Integer                                                           //indent:8 exp:8
.parseInt("1") + c;                                                            //indent:0 exp:12 warn
        b += Integer                                                           //indent:8 exp:8
            .parseInt("1") + c;                                                //indent:12 exp:12

        String text = "";                                                      //indent:8 exp:8
        text = ""                                                              //indent:8 exp:8
.substring(0);                                                                 //indent:0 exp:12 warn
        text = ""                                                              //indent:8 exp:8
            .substring(0);                                                     //indent:12 exp:12
    }                                                                          //indent:4 exp:4

    void testChainedSubMethodCalls() {                                         //indent:4 exp:4
        "str".concat("1").concat("2")                                          //indent:8 exp:8
        .concat("3")                                                           //indent:8 exp:8
        .concat("4")                                                           //indent:8 exp:8
        .concat("5");                                                          //indent:8 exp:8

        "str"                                                                  //indent:8 exp:8
.concat("1")                                                                   //indent:0 exp:12 warn
.concat("2")                                                                   //indent:0 exp:12 warn
            .concat("3");                                                      //indent:12 exp:12

        "str"                                                                  //indent:8 exp:8
            .concat("1")                                                       //indent:12 exp:12
            .concat("2")                                                       //indent:12 exp:12
            .concat("3");                                                      //indent:12 exp:12

        String castValue = "";                                                 //indent:8 exp:8
        castValue = ((String) castValue.trim().toLowerCase())                  //indent:8 exp:8
            .concat("a").concat("b");                                          //indent:12 exp:12
    }                                                                          //indent:4 exp:4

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
    }                                                                          //indent:4 exp:4

    private static String f() {                                                //indent:4 exp:4
        return "";                                                             //indent:8 exp:8
    }                                                                          //indent:4 exp:4

}                                                                              //indent:0 exp:0
