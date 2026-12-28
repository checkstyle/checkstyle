/*
UnusedImports
processJavadoc = (default)true
violateExecutionOnNonTightHtml = (default)false


*/

package com.puppycrawl.tools.checkstyle.checks.imports.unusedimports;

import java.util.List; // violation 'Unused import - java.util.List.'
import java.util.Locale;
import java.util.Map; // violation 'Unused import - java.util.Map.'
import java.util.MissingResourceException;
import java.util.NavigableMap;
import java.util.PriorityQueue; // violation 'Unused import - java.util.PriorityQueue.'
import java.util.Properties; // violation 'Unused import - java.util.Properties.'
import java.util.Random; // violation 'Unused import - java.util.Random.'
import java.util.Scanner; // violation 'Unused import - java.util.Scanner.'
import java.util.Stack; // violation 'Unused import - java.util.Stack.'
import java.util.Set;
import java.util.TreeSet;

public class InputUnusedImportsMarkdownCodeBlocks {

    /// ```java
    /// [PriorityQueue] {@link PriorityQueue}
    /// @see PriorityQueue
    /// ```
    ///
    /// ~~~~
    /// [Properties]
    /// ```
    /// ~~~
    /// ~~~~
    ///
    /// 1. - ``` java
    ///      [Random]
    ///      ```
    ///
    /// > ```
    /// > [Scanner]
    /// > ```
    ///
    /// `[Stack]`
    //// [NavigableMap]
    public void fencedCode() {
    }

    /// An unpaired ` in a paragraph.
    ///
    /// - An unpaired ` in a list item, [MissingResourceException].
    /// - An unpaired ` in another one, \` [TreeSet].
    public void unpairedBackticks() {
    }

    /// ```
    /// [List]
    /// ``` a closing fence can not have a text
    /// [List]
    /// - ``` or be in a list
    /// - ```
    /// ~~~
    /// ``
    /// [List]
    /// `````
    /// [Set]
    public void closingFences() {
    }

    /// ~~~ `tildes` can be followed by backticks
    /// [Map]
    /// ~~~
    /// ``` backticks ` can not
    /// [Locale]
    public void openingFences() {
    }

}
