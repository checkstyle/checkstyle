/*xml
<module name="Checker">
  <module name="TreeWalker">
    <module name="JavadocType">
      <property name="authorFormat"
        value="^(First\s+Second|\{@code a\}\s+\{@code b\}|&lt;b&gt;A&lt;/b&gt;\s+&lt;i&gt;B&lt;/i&gt;)$"/>
      <property name="versionFormat" value="^1\.0$"/>
    </module>
  </module>
</module>
*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadoctype;

/**
 * 1. Multiline author preserves newline/whitespace - valid.
 *
 * @author First
 *         Second
 * @version 1.0
 */
class InputJavadocTypeTagFormatWhitespace {}

/**
 * 2. Inline Javadoc tags separated by space preserve whitespace - valid.
 *
 * @author {@code a} {@code b}
 * @version 1.0
 */
class InputJavadocTypeTagFormatInlineTagsValid {}

/**
 * 3. HTML elements separated by space preserve whitespace - valid.
 *
 * @author <b>A</b> <i>B</i>
 * @version 1.0
 */
class InputJavadocTypeTagFormatHtmlWhitespaceValid {}

/**
 * 4. Adjacent nodes separated by multiple Javadoc spaces - valid.
 *
 * @author First   Second
 * @version 1.0
 */
class InputJavadocTypeTagFormatAdjacentWhitespaceValid {}

// violation 7 lines below 'tag @author must match pattern'
/**
 * 5. Adjacent HTML elements without separating space are not concatenated - invalid.
 *
 * @author <b>A</b><i>B</i>
 * @version 1.0
 */
class InputJavadocTypeTagFormatHtmlNoSpaceInvalid {}

// violation 7 lines below 'tag @author must match pattern'
/**
 * 6. Adjacent inline tags without separating space do not match \s+ - invalid.
 *
 * @author {@code a}{@code b}
 * @version 1.0
 */
class InputJavadocTypeTagFormatInlineTagsNoSpaceInvalid {}

// violation 7 lines below 'tag @author must match pattern'
/**
 * 7. Missing tag description (empty string) fails non-empty format - invalid.
 *
 * @author
 * @version 1.0
 */
class InputJavadocTypeTagFormatEmptyDescriptionInvalid {}
