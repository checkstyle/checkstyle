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
