/*
UnusedImports
processJavadoc = (default)true
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unusedimports;

import java.util.ArrayList; // violation 'Unused import - java.util.ArrayList.'
import java.util.BitSet;
import java.util.Calendar; // violation 'Unused import - java.util.Calendar.'
import java.util.Date; // violation 'Unused import - java.util.Date.'
import java.util.Deque; // violation 'Unused import - java.util.Deque.'
import java.util.EnumMap;
import java.util.HashMap; // violation 'Unused import - java.util.HashMap.'
import java.util.HashSet;
import java.util.LinkedList; // violation 'Unused import - java.util.LinkedList.'
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/// Images: ![icon][ArrayList], ![ArrayList], ![ArrayList][] and ![icon](a.png).
/// Not images: \![BitSet], ![icon][ArrayList] [EnumMap], [![icon][ArrayList]][HashSet].
public class InputUnusedImportsMarkdownBrackets {

    /// Brackets of arrays have to be escaped in links: [Calendar#add(Calendar[])].
    /// That is not necessary in tags: {@link List#toArray(Object[])}.
    /// A link before invalid brackets: [Map][Calendar[]].
    public void arrays() {
    }

    /// Nested braces: {@code { { [Date] } }}, {@literal { { { [Date] } } }}, {@code { { } }} [Set].
    ///
    /// {@snippet :
    /// class Example { void method() { String[] array = {}; /* [Deque] */ } }
    /// }
    ///
    /// {@snippet lang="java" :
    /// class Example { void method() { if (true) { /* [HashMap] */ } } }
    /// }
    public void nestedBraces() {
    }

    /// {@code {{{{{{{{ [LinkedList] }}}}}}}}} and [TreeMap].
    public void deeplyNestedBraces() {
    }

}
