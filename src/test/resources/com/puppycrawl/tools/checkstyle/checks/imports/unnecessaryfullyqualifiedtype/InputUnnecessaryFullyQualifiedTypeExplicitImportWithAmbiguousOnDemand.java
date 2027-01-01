/*
UnnecessaryFullyQualifiedType


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unnecessaryfullyqualifiedtype;

import java.awt.*;
import java.util.*;
import java.util.List;

public class InputUnnecessaryFullyQualifiedTypeExplicitImportWithAmbiguousOnDemand {

    // fully qualified type is unnecessary here: the single-type import of
    // 'java.util.List' decides the simple name, the two on-demand imports
    // above never come into play
    // violation below 'Unnecessary fully qualified type - java.util.List.'
    private java.util.List items;

}
