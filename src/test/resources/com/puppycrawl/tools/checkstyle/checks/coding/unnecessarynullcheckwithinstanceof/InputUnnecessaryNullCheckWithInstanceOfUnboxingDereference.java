/*
UnnecessaryNullCheckWithInstanceOf

*/

package com.puppycrawl.tools.checkstyle.checks.coding.unnecessarynullcheckwithinstanceof;

public class InputUnnecessaryNullCheckWithInstanceOfUnboxingDereference {

    boolean greaterThan(Integer value) {
        return value != null && value > 0 && value instanceof Integer;
    }

    boolean lessThan(Integer value) {
        return value != null && value < 0 && value instanceof Integer;
    }

    boolean greaterThanOrEqual(Integer value) {
        return value != null && value >= 0 && value instanceof Integer;
    }

    boolean lessThanOrEqual(Integer value) {
        return value != null && value <= 0 && value instanceof Integer;
    }

    boolean logicalNot(Boolean value) {
        return value != null && !value && value instanceof Boolean;
    }

    boolean addition(Integer value) {
        return value != null && value + 1 > 0 && value instanceof Integer;
    }

    boolean subtraction(Integer value) {
        return value != null && 1 - value > 0 && value instanceof Integer;
    }

    boolean multiplication(Integer value) {
        return value != null && value * 2 > 0 && value instanceof Integer;
    }

    boolean division(Integer value) {
        return value != null && value / 2 > 0 && value instanceof Integer;
    }

    boolean remainder(Integer value) {
        return value != null && value % 2 == 0 && value instanceof Integer;
    }

    boolean unaryMinus(Integer value) {
        return value != null && -value > 0 && value instanceof Integer;
    }

    boolean unaryPlus(Integer value) {
        return value != null && +value > 0 && value instanceof Integer;
    }

    boolean bitwiseComplement(Integer value) {
        return value != null && ~value > 0 && value instanceof Integer;
    }

    boolean bitwiseAnd(Integer value) {
        return value != null && (value & 1) == 0 && value instanceof Integer;
    }

    boolean bitwiseOr(Integer value) {
        return value != null && (value | 1) > 0 && value instanceof Integer;
    }

    boolean bitwiseXor(Integer value) {
        return value != null && (value ^ 1) > 0 && value instanceof Integer;
    }

    boolean leftShift(Integer value) {
        return value != null && (value << 1) > 0 && value instanceof Integer;
    }

    boolean rightShift(Integer value) {
        return value != null && (value >> 1) > 0 && value instanceof Integer;
    }

    boolean unsignedRightShift(Integer value) {
        return value != null && (value >>> 1) > 0 && value instanceof Integer;
    }

    boolean preIncrement(Integer value) {
        return value != null && ++value > 0 && value instanceof Integer;
    }

    boolean preDecrement(Integer value) {
        return value != null && --value > 0 && value instanceof Integer;
    }

    boolean postIncrement(Integer value) {
        return value != null && value++ > 0 && value instanceof Integer;
    }

    boolean postDecrement(Integer value) {
        return value != null && value-- > 0 && value instanceof Integer;
    }

    boolean redundantNullCheck(Integer value) {
        // violation below 'Unnecessary nullity check with instanceof.*'
        return value != null && value instanceof Integer;
    }

    boolean referenceEquality(Integer value, Integer other) {
        // violation below 'Unnecessary nullity check with instanceof.*'
        return value != null && value == other && value instanceof Integer;
    }

    boolean differentOperand(Integer value, int other) {
        // violation below 'Unnecessary nullity check with instanceof.*'
        return value != null && other > 0 && value instanceof Integer;
    }

    boolean unboxingAfterInstanceOf(Integer value) {
        // violation below 'Unnecessary nullity check with instanceof.*'
        return value != null && value instanceof Integer && value > 0;
    }
}
