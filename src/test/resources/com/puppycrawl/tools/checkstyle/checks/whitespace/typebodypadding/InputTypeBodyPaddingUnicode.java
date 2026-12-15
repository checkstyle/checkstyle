/*
TypeBodyPadding
atStartOfBody = (default)true
atEndOfBody = (default)true
allowEmpty = (default)true
skipLocal = (default)true
skipInner = (default)true
tokens = (default)CLASS_DEF, INTERFACE_DEF, ENUM_DEF, RECORD_DEF, ANNOTATION_DEF


*/
package com.puppycrawl.tools.checkstyle.checks.whitespace.typebodypadding;

public class InputTypeBodyPaddingUnicode {

    private String emoji = "😀";

}

class UnicodeMissingPadding { // violation 'Blank line required after the opening brace.'
    private String supplementary = "𝒜";
} // violation 'Blank line required before the closing brace of type definition.'
