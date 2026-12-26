/*
IllegalInstantiation
classes = java.lang.ArrayList, java.lang.Integer, java.util.HashMap, \
          com.puppycrawl.tools.checkstyle.checks.coding.illegalinstantiation.HashSet
tokens = (default)IMPORT,LITERAL_NEW,PACKAGE_DEF,CLASS_DEF,RECORD_DEF


*/

package com.puppycrawl.tools.checkstyle.checks.coding.illegalinstantiation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class InputIllegalInstantiationImportedClassName {
    // ok, it is java.util.ArrayList, not a class from java.lang
    Object list = new ArrayList<String>();
    // ok, it is java.util.HashSet, not a class from the same package
    Object set = new HashSet<String>();
    // violation below 'Instantiation of java.util.HashMap should be avoided'
    Object map = new HashMap<String, String>();
    // violation below 'Instantiation of java.lang.Integer should be avoided'
    Object number = new Integer(1);
}
