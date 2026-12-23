/*
NeedBraces
allowSingleLineStatement = true
allowEmptyLoopBody = (default)false
tokens = LAMBDA


*/

package com.puppycrawl.tools.checkstyle.checks.blocks.needbraces;

public class InputNeedBracesTestSingleLineLambda {

    static Runnable r1 = ()->String.CASE_INSENSITIVE_ORDER.equals("Hello world one!");
    static Runnable r2 = () -> String.CASE_INSENSITIVE_ORDER.equals("Hello world two!");
    static Runnable r3 = () -> // ok, single statement lambda wrapped over two lines
        String.CASE_INSENSITIVE_ORDER.equals("Hello world two!");
    static Runnable r4 = () -> {String.CASE_INSENSITIVE_ORDER.equals("Hello world two!");};
    Runnable r5 = () -> java.util.Objects.hash(1, 2, // ok, wrapped single statement lambda
        3,4);
    Runnable r6 = () -> {java.util.Objects.hash(1, 2,
        3,4);};
    {
        // ok below, nested single statement lambdas wrapped over several lines
        java.util.concurrent.CompletableFuture.runAsync(() -> System.out.println(
            (Runnable) () -> System.out.println(
                123)));
    }
    java.util.function.Function<Integer, Integer> r7 = value -> value > 0
            ? value
            : -value;
    java.util.function.Function<Integer, String> r8 = value -> switch (value) {
        case 1 -> "one";
        default -> "other";
    };
    java.util.List<String> r9 = java.util.List.of("a").stream()
            .filter(value ->
                    !value.isEmpty())
            .toList();
    Runnable r10 = () -> {
        System.out.println(1);
        System.out.println(2);
    };
    {
        java.util.concurrent.CompletableFuture.runAsync(() -> {System.out.println(
            (Runnable) () -> {System.out.println(
                123);});});
    }
}
