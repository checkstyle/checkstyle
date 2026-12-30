/*
UnusedImports
processJavadoc = (default)true
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unusedimports;

import java.util.ArrayList; // violation 'Unused import - java.util.ArrayList.'
import java.util.BitSet;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.Deque; // violation 'Unused import - java.util.Deque.'
import java.util.EnumMap;
import java.util.EnumSet; // violation 'Unused import - java.util.EnumSet.'
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Queue; // violation 'Unused import - java.util.Queue.'
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

public class InputUnusedImportsMarkdownReferences {

    /// Line breaks in links: [Map
    /// #containsKey(Object)], [the text][BitSet
    /// #get(int)], [HashMap#putAll(
    /// Map)] and [Set <Locale>].
    public void whitespace() {
    }

    /// Links to arrays: [List\[\]], [text][Calendar\[\]], [Date\[\]\[\]#clone()] and
    /// [HashSet#toArray(Iterator\[\])]. The brackets are not escaped in tags:
    /// {@link LinkedList[]#equals(Object)}.
    public void arrays() {
    }

    /// Not types, because they are followed by parameters: [ArrayList(Collection)] and
    /// {@link Deque(Comparator)}. Not links: [EnumSet#1], [0..65535] and [Queue <b>x</b>].
    public void notTypes() {
    }

    /// Escaped tags: \{@link ArrayList}, \\{@link ArrayList}, \*{@link ArrayList}.
    ///
    /// Tags after three backslashes are not escaped: \\\{@link TreeMap}. A link in an escaped
    /// tag: \\{@code [EnumMap]}. A code span after an escaped backtick: \``[ArrayList]`.
    /// A link after an escaped backslash: \\[Objects]. An anchor: [the anchor][Vector##a\_b].
    public void escapes() {
    }

}
