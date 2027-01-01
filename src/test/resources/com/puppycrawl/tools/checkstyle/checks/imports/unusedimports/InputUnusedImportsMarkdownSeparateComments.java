/*
UnusedImports
processJavadoc = (default)true
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unusedimports;

import java.util.ArrayList; // violation 'Unused import - java.util.ArrayList.'
import java.util.BitSet;
import java.util.Calendar;
import java.util.Date;
import java.util.Deque; // violation 'Unused import - java.util.Deque.'
import java.util.EnumMap;
import java.util.List;

public class InputUnusedImportsMarkdownSeparateComments {

    /// An unpaired ` in a comment that is not attached.

    /// Another unpaired ` and [BitSet].
    public void emptyLineAfterBacktick() {
    }

    /// ```
    /// An unclosed code block in a comment that is not attached.

    /// [Calendar]
    /// ```
    /// [ArrayList]
    /// ```
    public void emptyLineAfterCodeBlock() {
    }

    // An unpaired ` in a regular comment.
    /// [Date] and another unpaired `.
    public void afterRegularComment() {
    }

    /// Markdown documentation.
    // [Deque]
    public void beforeRegularComment() {
    }

    /// An unpaired ` in the first part.
    // Regular comment.
    /// Another unpaired ` and [EnumMap].
    public void aroundRegularComment() {
    }

    /// The first line.
    ///
    /// [List]
    public void emptyCommentLine() {
    }

}
