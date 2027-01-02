/*
AbbreviationAsWordInName
allowedAbbreviationLength = (default)3
allowedAbbreviations = (default)
ignoreFinal = (default)true
ignoreStatic = (default)true
ignoreStaticFinal = (default)true
ignoreOverriddenMethods = (default)true
tokens = CLASS_DEF, METHOD_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.naming.abbreviationaswordinname;

import org.junit.Before;

abstract class InputAbbreviationAsWordInNameOverridableMethod extends Class1 {
        public int serialNUMBER = 6;
        public final int serial1NUMBER = 6;
        private static int serial2NUMBER = 6;
        private static final int serial3NUMBER = 6;

        @Override
        @SuppressWarnings(value = { "" })
        @Before
        protected void overRIDDENMethod(){
            int a = 0;
            // blah-blah
        }
}

class Class1 {
    // violation 2 lines below 'Abbreviation in name 'overRIDDENMethod''
    @SuppressWarnings(value = { "" })
    protected void overRIDDENMethod(){
        int a = 0;
        // blah-blah
    }

}

class Class2 extends Class1 {

    @Override
    @SuppressWarnings(value = { "" })
    @Before
        protected void overRIDDENMethod(){
        int a = 0;
        // blah-blah
    }

}
