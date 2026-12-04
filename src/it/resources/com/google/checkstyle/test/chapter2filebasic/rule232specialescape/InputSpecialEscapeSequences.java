package com.google.checkstyle.test.chapter2filebasic.rule232specialescape;

/** Test for illegal tokens. */
public class InputSpecialEscapeSequences {

  /** Some javadoc. */
  public void methodWithLiterals() {
    final String ref = "<a href=\"";
    final String refCase = "<A hReF=\"";
  }

  /** Some javadoc. */
  public String wrongEscapeSequences() {
    final String r1 = "\u0008"; // violation 'Consider using special escape sequence'
    final String r2 = "\u0009"; // violation 'Consider using special escape sequence .*'
    final String r3 = "\u000csssdfsd"; // violation 'Consider using special escape sequence .*'
    final char r5 = '\012'; // violation 'Consider using special escape sequence .*'
    final char r6 = '\u0022'; // violation 'Consider using special escape sequence .*'
    final char r7 = '\b';
    return "\u000csssdfsd"; // violation 'Consider using special escape sequence .*'
  }

  /** Some javadoc. */
  public void specialCharsWithoutWarn() {
    String r1 = "\b";
    String r2 = "\t";
    String r3 = "\n";
    String r4 = "\f";
    String r5 = "\r";
    String r6 = "\"";
    String r7 = "\'";
    String r8 = "\\";
    String r9 = "\s";
  }

  /** Some javadoc. */
  public void specialCharsWithWarn() {
    // 9 false-positives below, "\\u" is not a unicode escape, ok until #19954
    String r1 = "\\u0008"; // violation 'Consider using special escape sequence'
    String r2 = "\\u0009"; // violation 'Consider using special escape sequence .*'
    String r3 = "\\u000a"; // violation 'Consider using special escape sequence .*'
    String r4 = "\\u000c"; // violation 'Consider using special escape sequence .*'
    String r5 = "\\u000d"; // violation 'Consider using special escape sequence .*'
    String r6 = "\\u0020"; // violation 'Consider using special escape sequence'
    String r7 = "\\u0022"; // violation 'Consider using special escape sequence'
    String r8 = "\\u0027"; // violation 'Consider using special escape sequence'
    String r9 = "\\u005c"; // violation 'Consider using special escape sequence'
  }

  /** Some javadoc. */
  public void specialCharsWithWarn2() {
    // 9 false-positives below, "\\" is not an escape start, ok until #19954
    String r1 = "\\010"; // violation 'Consider using special escape sequence .*'
    String r2 = "\\011"; // violation 'Consider using special escape sequence .*'
    String r3 = "\\012"; // violation 'Consider using special escape sequence .*'
    String r4 = "\\014"; // violation 'Consider using special escape sequence .*'
    String r5 = "\\015"; // violation 'Consider using special escape sequence .*'
    String r6 = "\\040"; // violation 'Consider using special escape sequence'
    String r7 = "\\042"; // violation 'Consider using special escape sequence .*'
    String r8 = "\\047"; // violation 'Consider using special escape sequence .*'
    String r9 = "\\134"; // violation 'Consider using special escape sequence .*'
  }

  /** Some javadoc. */
  public void twoDigitOctal() {
    // 9 false-negatives below, two digit octal escapes are not detected, ok until #19548
    String r1 = "\10";
    String r2 = "\11";
    String r3 = "\12";
    String r4 = "\14";
    String r5 = "\15";
    String r6 = "\40";
    String r7 = "\42";
    String r8 = "\47";
    char r9 = '\12';
  }

  /** Some javadoc. */
  public void octalEscapeFollowedByNonOctalDigit() {
    // 2 false-negatives below, "\12" and "\40" are complete escapes, ok until #19548
    String r1 = "\128";
    String r2 = "\409";
    String r3 = "\0121"; // violation 'Consider using special escape sequence .*'
    String r4 = "\1345"; // violation 'Consider using special escape sequence .*'
  }

  /** Octal escapes of ordinary characters have no special escape sequence to suggest. */
  public void octalEscapeOfOrdinaryCharWithoutWarn() {
    String r1 = "\101";
    String r2 = "\110";
    String r3 = "\127";
    String r4 = "\147";
    String r5 = "\157";
    String r6 = "\0447";
    String r7 = "\1234";
  }

  /** Some javadoc. */
  public void threeDigitOctalEscapeWithoutWarn() {
    // from openjdk test/jdk/com/sun/jndi/dns/Parser.java, "\100" is a single escape for '@',
    // its "\10" prefix is not a two digit octal escape and must stay unreported
    String r1 = "\100Y" + "\000\000\002\000\001";
    // same line with the octal escape replaced by the character it denotes
    String r2 = "@Y" + "\000\000\002\000\001";
  }

  /** Some javadoc. */
  public void escapedBackslashFollowedByOctalDigitsWithoutWarn() {
    // from guava ClassPathTest.java, "\\" is a complete escape and the digits after it are
    // ordinary characters of a windows path, so there is no octal escape to report
    String r1 = "file:///c:\\Documents ~ Settings, or not\\11-12 12:05";
    String r2 = "\\11";
    String r3 = "\\47";
  }

  /** Some javadoc. */
  public void twoDigitOctalInByteString() {
    // from openjdk src/java.management.rmi/.../RMIConnector.java, "\12", "\15" and "\11" are
    // two digit octal escapes, 3 false-negatives below, ok until #19548
    String r1 = "\312\376\272\276\0\0\0\65\0\27\12\0\5\0\15\11\0\4\0\16\13\0\17";
    // same string with those three escapes replaced by special escape sequences
    String r2 = "\312\376\272\276\0\0\0\65\0\27\n\0\5\0\r\t\0\4\0\16\13\0\17";
  }

  /** Some javadoc. */
  public void twoDigitOctalInTextLiterals() {
    // from lombok-ast test/resources/idempotency/C002_TextLiterals.java
    // 3 false-negatives below, ok until #19548
    char r1 = '\10';
    String r2 = "With escapes \\ \" \n \t \0 \7 \10 \11 \f \r ";
  }

  class Inner {
    public String wrongEscapeSequences() {
      final String r1 = "\u0008"; // violation 'Consider using special escape sequence'
      final String r2 = "\u0009"; // violation 'Consider using special escape sequence .*'
      final String r3 = "\u000csssdfsd";
      // violation above 'Consider using special escape sequence .*'
      final char r5 = '\012'; // violation 'Consider using special escape sequence .*'
      final char r6 = '\u0022'; // violation 'Consider using special escape sequence .*'
      final char r7 = '\b';
      return "\u000csssdfsd"; // violation 'Consider using special escape sequence .*'
    }

    public void specialCharsWithoutWarn() {
      String r1 = "\b";
      String r2 = "\t";
      String r3 = "\n";
      String r4 = "\f";
      String r5 = "\r";
      String r6 = "\"";
      String r7 = "\'";
      String r8 = "\\";
      String r9 = "\s";
    }

    public void specialCharsWithWarn() {
      // 9 false-positives below, "\\u" is not a unicode escape, ok until #19954
      String r1 = "\\u0008"; // violation 'Consider using special escape sequence'
      String r2 = "\\u0009"; // violation 'Consider using special escape sequence .*'
      String r3 = "\\u000a"; // violation 'Consider using special escape sequence .*'
      String r4 = "\\u000c"; // violation 'Consider using special escape sequence .*'
      String r5 = "\\u000d"; // violation 'Consider using special escape sequence .*'
      String r6 = "\\u0020"; // violation 'Consider using special escape sequence .*'
      String r7 = "\\u0022"; // violation 'Consider using special escape sequence'
      String r8 = "\\u0027"; // violation 'Consider using special escape sequence .*'
      String r9 = "\\u005c"; // violation 'Consider using special escape sequence .*'
    }

    public void specialCharsWithWarn2() {
      // 9 false-positives below, "\\" is not an escape start, ok until #19954
      String r1 = "\\010"; // violation 'Consider using special escape sequence .*'
      String r2 = "\\011"; // violation 'Consider using special escape sequence .*'
      String r3 = "\\012"; // violation 'Consider using special escape sequence .*'
      String r4 = "\\014"; // violation 'Consider using special escape sequence .*'
      String r5 = "\\015"; // violation 'Consider using special escape sequence .*'
      String r6 = "\\040"; // violation 'Consider using special escape sequence'
      String r7 = "\\042"; // violation 'Consider using special escape sequence .*'
      String r8 = "\\047"; // violation 'Consider using special escape sequence .*'
      String r9 = "\\134"; // violation 'Consider using special escape sequence .*'
    }

    Inner anoInner =
        new Inner() {
          public String wrongEscapeSequences() {
            final String r1 = "\u0008"; // violation 'Consider using special escape sequence'
            final String r2 = "\u0009"; // violation 'Consider using special escape sequence .*'
            final String r3 = "\u000csssdfsd";
            // violation above 'Consider using special escape sequence .*'
            final char r5 = '\012'; // violation 'Consider using special escape sequence .*'
            final char r6 = '\u0022'; // violation 'Consider using special escape sequence .*'
            final char r7 = '\b';
            return "\u000csssdfsd"; // violation 'Consider using special escape sequence .*'
          }

          public void specialCharsWithoutWarn() {
            String r1 = "\b";
            String r2 = "\t";
            String r3 = "\n";
            String r4 = "\f";
            String r5 = "\r";
            String r6 = "\"";
            String r7 = "\'";
            String r8 = "\\";
            String r9 = "\s";
          }

          public void specialCharsWithWarn() {
            // 9 false-positives below, "\\u" is not a unicode escape, ok until #19954
            String r1 = "\\u0008"; // violation 'Consider using special escape sequence'
            String r2 = "\\u0009"; // violation 'Consider using special escape sequence .*'
            String r3 = "\\u000a"; // violation 'Consider using special escape sequence .*'
            String r4 = "\\u000c"; // violation 'Consider using special escape sequence .*'
            String r5 = "\\u000d"; // violation 'Consider using special escape sequence .*'
            String r6 = "\\u0020"; // violation 'Consider using special escape sequence'
            String r7 = "\\u0022"; // violation 'Consider using special escape sequence .*'
            String r8 = "\\u0027"; // violation 'Consider using special escape sequence .*'
            String r9 = "\\u005c"; // violation 'Consider using special escape sequence .*'
          }

          public void specialCharsWithWarn2() {
            // 9 false-positives below, "\\" is not an escape start, ok until #19954
            String r1 = "\\010"; // violation 'Consider using special escape sequence .*'
            String r2 = "\\011"; // violation 'Consider using special escape sequence .*'
            String r3 = "\\012"; // violation 'Consider using special escape sequence .*'
            String r4 = "\\014"; // violation 'Consider using special escape sequence .*'
            String r5 = "\\015"; // violation 'Consider using special escape sequence .*'
            String r6 = "\\040"; // violation 'Consider using special escape sequence'
            String r7 = "\\042"; // violation 'Consider using special escape sequence .*'
            String r8 = "\\047"; // violation 'Consider using special escape sequence .*'
            String r9 = "\\134"; // violation 'Consider using special escape sequence .*'
          }
        };
  }
}
