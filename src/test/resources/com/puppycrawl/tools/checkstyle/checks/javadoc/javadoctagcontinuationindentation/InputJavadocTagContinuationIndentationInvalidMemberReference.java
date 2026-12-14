/*
JavadocTagContinuationIndentation
violateExecutionOnNonTightHtml = (default)false
offset = (default)4


*/

package com.puppycrawl.tools.checkstyle.checks.javadoc.javadoctagcontinuationindentation;

// violation 2 lines below 'Javadoc comment at column 52 has parse error.'
// Details: no viable alternative at input '}' while parsing REFERENCE
/** <ul><li>a' {@link EntityEntry} (by way of {@link #;}</li></ul> */
class InputJavadocTagContinuationIndentationInvalidMemberReference{}
