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

}                                                                              //indent:0 exp:0
