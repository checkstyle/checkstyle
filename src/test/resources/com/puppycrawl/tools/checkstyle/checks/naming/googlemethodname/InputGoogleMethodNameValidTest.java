/*
GoogleMethodName

*/
package com.puppycrawl.tools.checkstyle.checks.naming.googlemethodname;

import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.RepeatedTest;

/** Test valid test method names. */
public class InputGoogleMethodNameValidTest {

    @Test
    void transferMoney_deductsFromSource() {
    }

    @Test
    void test1_3(){
    }

    @Test
    void methodFallThruC() {
    }

    @Test
    void testGeneral_logicWorks() {
    }

    @Test
    void openMenu_deletePreviousView() {
    }

    @Test
    void testingFoo() {
    }

    @Test
    void testingFoo1_1() {
    }

    @Test
    void testingFoo_fooBar() {
    }

    @ParameterizedTest
    @ValueSource(strings = { "a", "b" })
    void testingParam_fooWorks(String str) {
    }

    @RepeatedTest(2)
    void testingRepeated_fooWorks() {
    }

    @TestFactory
    Stream<DynamicTest> testingTest_factory() {
        return Stream.empty();
    }

    @Test
    void test_foo() {
    }

}
