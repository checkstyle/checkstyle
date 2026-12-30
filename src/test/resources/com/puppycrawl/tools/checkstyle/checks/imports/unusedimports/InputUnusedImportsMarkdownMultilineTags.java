/*
UnusedImports
processJavadoc = (default)true
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unusedimports;

import java.util.ArrayList; // violation 'Unused import - java.util.ArrayList.'
import java.util.BitSet; // violation 'Unused import - java.util.BitSet.'
import java.util.Calendar; // violation 'Unused import - java.util.Calendar.'
import java.util.Date; // violation 'Unused import - java.util.Date.'
import java.util.Deque; // violation 'Unused import - java.util.Deque.'
import java.util.EnumMap; // violation 'Unused import - java.util.EnumMap.'
import java.util.HashMap; // violation 'Unused import - java.util.HashMap.'
import java.util.List;
import java.util.Map;
import java.util.Set;

public class InputUnusedImportsMarkdownMultilineTags {

    /// {@snippet :
    /// class Example {
    ///
    ///     // [ArrayList]
    ///     @Override
    ///     public String toString() { return "[ArrayList]"; }
    /// }
    /// }
    ///
    /// [List]
    public void snippetWithBlocks() {
    }

    /// {@snippet lang="text:plain" :
    /// [BitSet]
    /// }
    /// {@snippet lang='a}b' id="c" :
    ///
    /// [Calendar]
    /// }
    ///
    /// [Map]
    public void snippetWithAttributes() {
    }

    /// {@code
    /// # [Date]
    ///
    /// - [Deque]
    /// @see EnumMap
    /// } and {@literal
    ///
    /// [HashMap] } and [Set].
    public void otherTags() {
    }

}
