/*
JavaNCSS
methodMaximum = 0
classMaximum = (default)1500
fileMaximum = (default)2000
recordMaximum = (default)150


*/

package com.puppycrawl.tools.checkstyle.checks.metrics.javancss;

import java.util.function.Function;
import java.util.function.Supplier;

public class InputJavaNCSSSwitch {

    void arrowStatement(String s) { // violation 'NCSS for this method is 6 (max allowed is 0).'
        switch (s) {
            case "a" -> System.out.println(s);
            default -> System.out.println(s);
        }
    }
    void blockArrow(String s) { // violation 'NCSS for this method is 6 (max allowed is 0).'
        switch (s) {
            case "a" -> { System.out.println(s); }
            default -> { System.out.println(s); }
        }
    }
    void colonStatement(String s) { // violation 'NCSS for this method is 6 (max allowed is 0).'
        switch (s) {
            case "a": System.out.println(s);
            default: System.out.println(s);
        }
    }
    int arrowExpression(String s) { // violation 'NCSS for this method is 8 (max allowed is 0).'
        int x = switch (s) {
            case "a" -> 1;
            default -> 2;
        };
        return x;
    }
    int colonExpression(String s) { // violation 'NCSS for this method is 8 (max allowed is 0).'
        int x = switch (s) {
            case "a": yield 1;
            default: yield 2;
        };
        return x;
    }
    int blockArrowYield(String s) { // violation 'NCSS for this method is 8 (max allowed is 0).'
        int x = switch (s) {
            case "a" -> { yield 1; }
            default -> { yield 2; }
        };
        return x;
    }
    void arrowThrow(String s) { // violation 'NCSS for this method is 6 (max allowed is 0).'
        switch (s) {
            case "a" -> throw new IllegalStateException(s);
            default -> System.out.println(s);
        }
    }
    void arrowBlockMulti(String s) { // violation 'NCSS for this method is 7 (max allowed is 0).'
        switch (s) {
            case "a" -> {
                System.out.println(s);
                System.out.println(s);
            }
            default -> System.out.println(s);
        }
    }
    void colonMulti(String s) { // violation 'NCSS for this method is 7 (max allowed is 0).'
        switch (s) {
            case "a": System.out.println(s);
                System.out.println(s);
            default: System.out.println(s);
        }
    }
    void multiLabelArrow(String s) { // violation 'NCSS for this method is 6 (max allowed is 0).'
        switch (s) {
            case "a", "b" -> System.out.println(s);
            default -> System.out.println(s);
        }
    }
    void fallthroughColon(String s) { // violation 'NCSS for this method is 8 (max allowed is 0).'
        switch (s) {
            case "a":
            case "b": System.out.println(s);
                break;
            default: System.out.println(s);
        }
    }
    void nestedArrow(String s) { // violation 'NCSS for this method is 10 (max allowed is 0).'
        switch (s) {
            case "a" -> {
                switch (s) {
                    case "b" -> System.out.println(s);
                    default -> System.out.println(s);
                }
            }
            default -> System.out.println(s);
        }
    }
    void patternArrow(Object o) { // violation 'NCSS for this method is 8 (max allowed is 0).'
        switch (o) {
            case String str -> System.out.println(str);
            case null -> System.out.println("null");
            default -> System.out.println(o);
        }
    }
    void guardArrow(Object o) { // violation 'NCSS for this method is 6 (max allowed is 0).'
        switch (o) {
            case String str when str.isEmpty() -> System.out.println(str);
            default -> System.out.println(o);
        }
    }
    Runnable arrowLambda(String s) { // violation 'NCSS for this method is 7 (max allowed is 0).'
        return switch (s) {
            case "a" -> () -> System.out.println(s);
            default -> () -> System.out.println(s);
        };
    }
    Runnable colonLambda(String s) { // violation 'NCSS for this method is 7 (max allowed is 0).'
        return switch (s) {
            case "a": yield () -> System.out.println(s);
            default: yield () -> System.out.println(s);
        };
    }
    Supplier<String> arrowMethodRef(String s) {
        // violation above 'NCSS for this method is 7 (max allowed is 0).'
        return switch (s) {
            case "a" -> s::toString;
            default -> s::trim;
        };
    }
    Runnable arrowLambdaBlock(String s) {
        // violation above 'NCSS for this method is 9 (max allowed is 0).'
        return switch (s) {
            case "a" -> () -> { System.out.println(s); };
            default -> () -> { System.out.println(s); };
        };
    }
    Function<String, Function<String, String>>
            arrowNestedLambda(String s) {
        // violation 2 lines above 'NCSS for this method is 7 (max allowed is 0).'
        return switch (s) {
            case "a" -> x -> y -> x;
            default -> x -> y -> y;
        };
    }
    void lambdaAssignment() { // violation 'NCSS for this method is 2 (max allowed is 0).'
        Runnable r = () -> System.out.println("x");
    }
    Runnable returnLambda() { // violation 'NCSS for this method is 2 (max allowed is 0).'
        return () -> System.out.println("x");
    }
}
