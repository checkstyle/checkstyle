/*
WhitespaceAround
allowEmptyConstructors = true
allowEmptyMethods = (default)false
allowEmptyTypes = (default)false
allowEmptyLoops = (default)false
allowEmptyLambdas = (default)false
allowEmptyCatches = (default)false
allowEmptySwitchBlockStatements = (default)false
ignoreEnhancedForColon = (default)true
tokens = (default)ASSIGN, ARRAY_INIT, ANNOTATION_ARRAY_INIT, BAND, BAND_ASSIGN, BOR, \
         BOR_ASSIGN, BSR, BSR_ASSIGN, BXOR, BXOR_ASSIGN, COLON, DIV, DIV_ASSIGN, \
         DO_WHILE, EQUAL, GE, GT, LAMBDA, LAND, LCURLY, LE, LITERAL_CATCH, \
         LITERAL_DO, LITERAL_ELSE, LITERAL_FINALLY, LITERAL_FOR, LITERAL_IF, \
         LITERAL_RETURN, LITERAL_SWITCH, LITERAL_SYNCHRONIZED, LITERAL_TRY, \
         LITERAL_WHILE, LOR, LT, MINUS, MINUS_ASSIGN, MOD, MOD_ASSIGN, NOT_EQUAL, \
         PLUS, PLUS_ASSIGN, QUESTION, RCURLY, SL, SLIST, SL_ASSIGN, SR, SR_ASSIGN, \
         STAR, STAR_ASSIGN, LITERAL_ASSERT, TYPE_EXTENSION_AND, LITERAL_WHEN
enforceWhitespaceAroundArrayInit = (default)false

*/


package com.puppycrawl.tools.checkstyle.checks.whitespace.whitespacearound;

public class InputWhitespaceAroundAfterPermitsList {
    sealed interface Shape permits Circle, Rectangle{}
    // 3 violations above:
    // ''{' is not followed by whitespace.'
    // ''{' is not preceded with whitespace.'
    // ''}' is not preceded with whitespace.'
    final class Circle implements Shape{}
    // 3 violations above:
    // ''{' is not followed by whitespace.'
    // ''{' is not preceded with whitespace.'
    // ''}' is not preceded with whitespace.'
    non-sealed class Rectangle implements Shape{}
    // 3 violations above:
    // ''{' is not followed by whitespace.'
    // ''{' is not preceded with whitespace.'
    // ''}' is not preceded with whitespace.'
}
