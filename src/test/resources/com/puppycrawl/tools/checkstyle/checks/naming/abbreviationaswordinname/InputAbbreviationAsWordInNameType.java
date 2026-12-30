/*
AbbreviationAsWordInName
allowedAbbreviationLength = (default)3
allowedAbbreviations = (default)
ignoreFinal = (default)true
ignoreStatic = (default)true
ignoreStaticFinal = (default)true
ignoreOverriddenMethods = (default)true
tokens = (default)CLASS_DEF, INTERFACE_DEF, ENUM_DEF, ANNOTATION_DEF, ANNOTATION_FIELD_DEF, \
         PARAMETER_DEF, VARIABLE_DEF, METHOD_DEF, PATTERN_VARIABLE_DEF, RECORD_DEF, \
         RECORD_COMPONENT_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.naming.abbreviationaswordinname;

abstract class InputAbbreviationAsWordInNameType {
}

abstract class NonAAAAbstractClassName {
}

// violation below 'Abbreviation in name 'FactoryWithHARDName''
abstract class FactoryWithHARDName {
}

// violation below 'Abbreviation in name 'AbstractCLASSName1''
abstract class AbstractCLASSName1 {
    abstract class NonAbstractInnerClass {
    }
}

abstract class ClassFactory1 {
    abstract class WellNamedFactory {
    }
}

class NonAbstractClass1 {
}

class AbstractClass1 {
}

class Class1Factory1 {
}

abstract class AbstractClassName31 {
    // violation below 'Abbreviation in name 'AbstractINNERSClass''
    class AbstractINNERSClass {
    }
}

abstract class Class3Factory {
    // violation below 'Abbreviation in name 'WellNamedFACTORY''
    class WellNamedFACTORY {
        // violation below 'Abbreviation in name 'systematicMETHODName''
        public void systematicMETHODName() {
                // violation below 'Abbreviation in name 'systematicVARIABLEName''
                int systematicVARIABLEName = 2;
                // violation below 'Abbreviation in name 'SYSTEMATICVariableName''
                int SYSTEMATICVariableName = 1;
        }
    }
}

interface Directions {
  int RIGHT=1;
  int LEFT=2;
  int UP=3;
  int DOWN=4;
}

interface BadNameForInterface
{
   void interfaceMethod();
}

abstract class NonAAAAbstractClassName21 {
        // violation below 'Abbreviation in name 'serialNUMBER''
        public int serialNUMBER = 6;
        public final int serial1NUMBER = 6;
        private static int serial2NUMBER = 6;
        private static final int serial3NUMBER = 6;
}

interface Interface1 {

        String PARAMETER = "value"; // in interface this is final/static

}

interface Interface2 {

        static String PARAMETER = "value"; // in interface this is final/static

}

interface Interface3 {

        final String PARAMETER = "value"; // in interface this is final/static

}

interface Interface4 {

        final static String PARAMETER = "value"; // in interface this is final/static

}

class FIleNameFormatException extends Exception {

    private static final long serialVersionUID = 1L;

    public FIleNameFormatException(Exception e) {
        super(e);
    }
}
