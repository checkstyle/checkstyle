/*
AbbreviationAsWordInName
allowedAbbreviationLength = 1
allowedAbbreviations = JC,SC,SLF4J,GUI,IO,TPS,XML,3D,UTF8
ignoreFinal = false
ignoreStatic = (default)true
ignoreStaticFinal = (default)true
ignoreOverriddenMethods = (default)true
tokens = (default)CLASS_DEF, INTERFACE_DEF, ENUM_DEF, ANNOTATION_DEF, ANNOTATION_FIELD_DEF, \
         PARAMETER_DEF, VARIABLE_DEF, METHOD_DEF, PATTERN_VARIABLE_DEF, RECORD_DEF, \
         RECORD_COMPONENT_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.naming.abbreviationaswordinname;

class InputAbbreviationAsWordInNameDigitsInsideWords {

    public String getXUTF8YValue() {
        return null;
    }

    public String getUTF80Value() {
        return null;
    }

    public String getUTF8Value() {
        return null;
    }

    public String getUTF8_Codec() {
        return null;
    }

    public String getUTF8XValue() {
        return null;
    }

    // violation below 'Abbreviation in name 'getUTF8XYZValue''
    public String getUTF8XYZValue() {
        return null;
    }

    // violation below 'Abbreviation in name 'getABC3D_Value''
    public String getABC3D_Value() {
        return null;
    }

    public String getUTF8Y() {
        return null;
    }

}
