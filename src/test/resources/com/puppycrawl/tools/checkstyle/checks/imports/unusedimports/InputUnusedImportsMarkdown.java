/*
UnusedImports
processJavadoc = (default)true
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unusedimports;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64; // violation 'Unused import - java.util.Base64.'
import java.util.BitSet;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Currency;
import java.util.Date;
import java.util.Deque;
import java.util.Dictionary;
import java.util.EmptyStackException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Enumeration; // violation 'Unused import - java.util.Enumeration.'
import java.util.Formatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable; // violation 'Unused import - java.util.Hashtable.'
import java.util.IdentityHashMap; // violation 'Unused import - java.util.IdentityHashMap.'
import java.util.InputMismatchException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet; // violation 'Unused import - java.util.LinkedHashSet.'
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TimeZone;
import java.util.Timer; // violation 'Unused import - java.util.Timer.'
import java.util.TreeMap;
import java.util.UUID; // violation 'Unused import - java.util.UUID.'
import java.util.Vector; // violation 'Unused import - java.util.Vector.'

/// Links: [ArrayList], [the text][BitSet], [Calendar][], [ Date ] and [Map.Entry].
/// Text that spans [multiple
/// lines][Deque], [`code`][List], [first][second][Set], [Locale] (in parentheses).
///
/// Members: [Collections#sort(Collection, Comparator)], [#other(EnumMap<String, EnumSet>)],
/// [Arrays#sort(Formatter\[\])], [the anchor][Objects##anchor], [Iterator#Vector],
/// [LinkedHashMap<byte\[\], Dictionary>] and [java.base/Currency].
public class InputUnusedImportsMarkdown {

    /// Inline tags: {@link HashMap#put(HashSet)}, {@linkplain LinkedList list},
    /// {@value Optional#EMPTY}, {@value %s Queue#SIZE}.
    ///
    /// @see StringJoiner#add(TimeZone) the label
    /// @throws EmptyStackException if [ArrayDeque]
    /// @exception InputMismatchException never
    ///     @see TreeMap
    public void references() {
        // [Timer] is a regular comment
        /// [UUID] is not in a position of a Javadoc comment
    }

    /// Code spans: `[Base64]`, ``[Base64] ` [Base64]``, `spans
    /// two [Base64] lines`, `{@link Base64}`.
    ///
    /// Inline tags without references: {@code [Enumeration]}, {@literal { [Enumeration] }}.
    ///
    /// Inline links: [Hashtable](https://example.com/a_(b)), [Hashtable](<a b> "title").
    ///
    /// Escaped: \[IdentityHashMap], [some \[ text](https://example.com).
    ///
    /// Not references: [LinkedHashSet and text], [LinkedHashSet, LinkedHashSet].
    /// @see <a href="https://example.com">LinkedHashSet</a>
    public void notReferences() {
    }

}
