package com.puppycrawl.tools.checkstyle.checks.indentation.indentation;       //indent:0 exp:0

/**                                                                           //indent:0 exp:0
 * This test-input is intended to be checked using following configuration:   //indent:1 exp:1
 *                                                                            //indent:1 exp:1
 * arrayInitIndent = 4                                                        //indent:1 exp:1
 * basicOffset = 4                                                            //indent:1 exp:1
 * braceAdjustment = 0                                                        //indent:1 exp:1
 * caseIndent = 4                                                             //indent:1 exp:1
 * forceStrictCondition = false                                               //indent:1 exp:1
 * lineWrappingIndentation = 4                                                //indent:1 exp:1
 * tabWidth = 4                                                               //indent:1 exp:1
 * throwsIndent = 4                                                           //indent:1 exp:1
 */                                                                           //indent:1 exp:1
@MemberOverride(name = "id",                                                  //indent:0 exp:0
  column = @MemberColumn(name = "tenant_id"))                                 //indent:2 exp:4 warn
class InputIndentationAnnotationArrayWrappedMember {                          //indent:0 exp:0
}                                                                             //indent:0 exp:0

@MemberOverrides({                                                            //indent:0 exp:0
    @MemberOverride(name = "id",                                              //indent:4 exp:4
      column = @MemberColumn(name = "tenant_id"))})                           //indent:6 exp:8 warn
class InputIndentationAnnotationArrayWrappedMemberNested {                    //indent:0 exp:0
}                                                                             //indent:0 exp:0

@MemberOverrides({                                                            //indent:0 exp:0
    @MemberOverride(name = "id",                                              //indent:4 exp:4
        column = @MemberColumn(name = "tenant_id")),                          //indent:8 exp:8
    @MemberOverride(name = "inner",                                           //indent:4 exp:4
        column = @MemberColumn(                                               //indent:8 exp:8
            name = "inner_id"                                                 //indent:12 exp:12
        )),                                                                   //indent:8 exp:8
    @MemberOverride(                                                          //indent:4 exp:4
        name = "other"                                                        //indent:8 exp:8
    )                                                                         //indent:4 exp:4
})                                                                            //indent:0 exp:0
class InputIndentationAnnotationArrayWrappedMemberNestedValid {               //indent:0 exp:0
}                                                                             //indent:0 exp:0

@MemberOverrides({                                                            //indent:0 exp:0
    @MemberOverride(                                                          //indent:4 exp:4
        name = "closing"                                                      //indent:8 exp:8
  )                                                                           //indent:2 exp:4,21,78 warn
})                                                                            //indent:0 exp:0
class InputIndentationAnnotationArrayWrappedMemberEndUnderIndented {          //indent:0 exp:0
}                                                                             //indent:0 exp:0

@interface MemberOverrides {                                                  //indent:0 exp:0
    MemberOverride[] value();                                                 //indent:4 exp:4
}                                                                             //indent:0 exp:0

@interface MemberOverride {                                                   //indent:0 exp:0
    String name();                                                            //indent:4 exp:4

    MemberColumn column() default @MemberColumn(name = "");                   //indent:4 exp:4
}                                                                             //indent:0 exp:0

@interface MemberColumn {                                                     //indent:0 exp:0
    String name();                                                            //indent:4 exp:4
}                                                                             //indent:0 exp:0
