/*
UnnecessaryFullyQualifiedType


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unnecessaryfullyqualifiedtype;

import java.awt.*;
import java.util.*;

public class InputUnnecessaryFullyQualifiedTypeAmbiguousOnDemandImports {

    // fully qualified type is required here: unqualified 'List'
    // would be ambiguous with the two on-demand imports above
    private java.awt.List items;

}
