package com.google.checkstyle.test.chapter4formatting.rule412nonemptyblocks;

/** Some javadoc. */
public class InputRightCurlySwitchExpressionField {

  static final int K = 1;

  String field =
      switch (K) {
        case 1 -> "one";
        default -> "other";
      };

  static final String STATIC_FIELD =
      switch (K) {
        case 1 -> "one";
        default -> "other";
      };

  String ordinal =
      switch (K) {
        case 1 -> "first";
        default -> "other"; }; // violation ''}' at column 29 should be alone on a line.'

  static final String ROMAN_NUMERAL =
      switch (K)
        { // violation ''{' at column 9 should be on the previous line.'
        case 1 -> "I";
        default -> "other";
        };

  interface Constants {
    String CONSTANT =
        switch (K) {
          case 1 -> "one";
          default -> "other";
        };
  }

  /** Some javadoc. */
  public void method() {
    String local =
        switch (K) {
          case 1 -> "one";
          default -> "other";
        };
  }
}
