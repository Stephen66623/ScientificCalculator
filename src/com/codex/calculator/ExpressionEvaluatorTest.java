package com.codex.calculator;

import com.codex.calculator.ExpressionEvaluator.AngleUnit;

public final class ExpressionEvaluatorTest {
    private static int passed;

    public static void main(String[] args) {
        check("1+2*3", 7);
        check("(1+2)*3", 9);
        check("2^3^2", 512);
        check("-2^2", -4);
        check("2^-2", 0.25);
        check("10%3", 1);
        check("5!", 120);
        check("sin(30)", 0.5);
        check("cos(60)", 0.5);
        check("asin(0.5)", 30);
        check("sqrt(9)+ln(e)", 4);
        check("log(100)", 2);
        check("log2(8)", 3);
        check("abs(-5)+cbrt(27)", 8);
        check("1e3/4", 250);
        expectFailure("1/0");
        expectFailure("sqrt(-1)");
        expectFailure("(-1)!");
        System.out.println("All " + passed + " checks passed.");
    }

    private static void check(String expression, double expected) {
        double actual = ExpressionEvaluator.evaluate(expression, AngleUnit.DEGREES);
        if (Math.abs(actual - expected) > 1e-9) {
            throw new AssertionError(expression + ": expected " + expected + ", got " + actual);
        }
        passed++;
    }

    private static void expectFailure(String expression) {
        try {
            ExpressionEvaluator.evaluate(expression, AngleUnit.DEGREES);
            throw new AssertionError(expression + ": expected an error");
        } catch (ArithmeticException | IllegalArgumentException expected) {
            passed++;
        }
    }
}
