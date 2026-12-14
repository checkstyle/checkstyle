/*
WhitespaceAround
allowEmptyConstructors = (default)false
allowEmptyMethods = (default)false
allowEmptyTypes = (default)false
allowEmptyLoops = (default)false
allowEmptyLambdas = (default)false
allowEmptyCatches = (default)false
allowEmptySwitchBlockStatements = (default)false
allowMultipleWhitespaces = false
ignoreEnhancedForColon = (default)true
tokens = ASSIGN


*/

package com.puppycrawl.tools.checkstyle.checks.whitespace.whitespacearound;

class InputWhitespaceAroundSingleSeparator {
    int value  = 1; // violation 'Use a single space'
    int other =  2; // violation 'Use a single space'
    int wrapped
        =  3; // violation 'Use a single space'
}
