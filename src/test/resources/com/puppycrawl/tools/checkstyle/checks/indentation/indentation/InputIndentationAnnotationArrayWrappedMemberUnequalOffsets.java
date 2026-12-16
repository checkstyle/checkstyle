package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;       //indent:0 exp:0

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
@OffsetOverride(name = "id",                                                  //indent:0 exp:0
  column = @OffsetColumn(name = "tenant_id"))                                 //indent:2 exp:4 warn
class InputIndentationAnnotationArrayWrappedMemberUnequalOffsets {            //indent:0 exp:0
}                                                                             //indent:0 exp:0

@OffsetOverrides({                                                            //indent:0 exp:0
  @OffsetOverride(name = "id",                                                //indent:2 exp:2
    column = @OffsetColumn(name = "tenant_id")),                              //indent:4 exp:4
  @OffsetOverride(name = "shallow",                                           //indent:2 exp:2
   column = @OffsetColumn(name = "shallow_id")),                              //indent:3 exp:4 warn
  @OffsetOverride(name = "deep",                                              //indent:2 exp:2
      column = @OffsetColumn(name = "deep_id"))                               //indent:6 exp:6
})                                                                            //indent:0 exp:0
class InputIndentationAnnotationArrayWrappedMemberUnequalOffsetsNested {      //indent:0 exp:0
}                                                                             //indent:0 exp:0

@interface OffsetOverrides {                                                  //indent:0 exp:0
  OffsetOverride[] value();                                                   //indent:2 exp:2
}                                                                             //indent:0 exp:0

@interface OffsetOverride {                                                   //indent:0 exp:0
  String name();                                                              //indent:2 exp:2

  OffsetColumn column();                                                      //indent:2 exp:2
}                                                                             //indent:0 exp:0

@interface OffsetColumn {                                                     //indent:0 exp:0
  String name();                                                              //indent:2 exp:2
}                                                                             //indent:0 exp:0
