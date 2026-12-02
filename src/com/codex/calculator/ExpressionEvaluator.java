package com.codex.calculator;

import java.util.Locale;

/** A small recursive-descent expression parser used by the calculator UI. */
public final class ExpressionEvaluator {
    public enum AngleUnit { DEGREES, RADIANS }

    private final String input;
    private final AngleUnit angleUnit;
    private int position;

    private ExpressionEvaluator(String input, AngleUnit angleUnit) {
        this.input = input;
        this.angleUnit = angleUnit;
    }

    public static double evaluate(String expression, AngleUnit angleUnit) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("请输入表达式");
        }
        ExpressionEvaluator parser = new ExpressionEvaluator(expression, angleUnit);
        double result = parser.parseExpression();
        parser.skipWhitespace();
        if (parser.position != expression.length()) {
            throw new IllegalArgumentException("无法识别位置 " + (parser.position + 1) + " 附近的内容");
        }
        if (!Double.isFinite(result)) {
            throw new ArithmeticException("结果未定义或超出数值范围");
        }
        return result;
    }

    private double parseExpression() {
        double value = parseMultiplicative();
        while (true) {
            if (match('+')) value += parseMultiplicative();
            else if (match('-')) value -= parseMultiplicative();
            else return value;
        }
    }

    private double parseMultiplicative() {
        double value = parseUnary();
        while (true) {
            if (match('*')) {
                value *= parseUnary();
            } else if (match('/')) {
                double divisor = parseUnary();
                if (divisor == 0.0) throw new ArithmeticException("除数不能为零");
                value /= divisor;
            } else if (match('%')) {
                double divisor = parseUnary();
                if (divisor == 0.0) throw new ArithmeticException("取余的除数不能为零");
                value %= divisor;
            } else {
                return value;
            }
        }
    }

    private double parseUnary() {
        if (match('+')) return parseUnary();
        if (match('-')) return -parseUnary();
        return parsePower();
    }

    private double parsePower() {
        double base = parsePostfix();
        if (match('^')) return Math.pow(base, parseUnary());
        return base;
    }

    private double parsePostfix() {
        double value = parsePrimary();
        while (match('!')) value = factorial(value);
        return value;
    }

    private double parsePrimary() {
        skipWhitespace();
        if (match('(')) {
            double value = parseExpression();
            expect(')');
            return value;
        }
        if (match('π')) return Math.PI;

        skipWhitespace();
        if (position >= input.length()) throw new IllegalArgumentException("表达式不完整");
        char ch = input.charAt(position);
        if (Character.isDigit(ch) || ch == '.') return parseNumber();
        if (Character.isLetter(ch)) return parseIdentifier();
        throw new IllegalArgumentException("无法识别字符：" + ch);
    }

    private double parseNumber() {
        skipWhitespace();
        int start = position;
        boolean hasDigits = false;
        while (position < input.length() && Character.isDigit(input.charAt(position))) {
            position++;
            hasDigits = true;
        }
        if (position < input.length() && input.charAt(position) == '.') {
            position++;
            while (position < input.length() && Character.isDigit(input.charAt(position))) {
                position++;
                hasDigits = true;
            }
        }
        if (!hasDigits) throw new IllegalArgumentException("数字格式不正确");
        if (position < input.length() && (input.charAt(position) == 'e' || input.charAt(position) == 'E')) {
            int exponentStart = position++;
            if (position < input.length() && (input.charAt(position) == '+' || input.charAt(position) == '-')) position++;
            int digitsStart = position;
            while (position < input.length() && Character.isDigit(input.charAt(position))) position++;
            if (digitsStart == position) position = exponentStart;
        }
        try {
            return Double.parseDouble(input.substring(start, position));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("数字格式不正确", ex);
        }
    }

    private double parseIdentifier() {
        int start = position;
        while (position < input.length() && Character.isLetter(input.charAt(position))) position++;
        while (position < input.length() && Character.isDigit(input.charAt(position))) position++;
        String name = input.substring(start, position).toLowerCase(Locale.ROOT);
        if (name.equals("pi")) return Math.PI;
        if (name.equals("e")) return Math.E;

        expect('(');
        double argument = parseExpression();
        expect(')');
        return switch (name) {
            case "sin" -> Math.sin(toRadians(argument));
            case "cos" -> Math.cos(toRadians(argument));
            case "tan" -> {
                double radians = toRadians(argument);
                if (Math.abs(Math.cos(radians)) < 1e-12) throw new ArithmeticException("该角度的正切值不存在");
                yield Math.tan(radians);
            }
            case "asin" -> fromRadians(Math.asin(argument));
            case "acos" -> fromRadians(Math.acos(argument));
            case "atan" -> fromRadians(Math.atan(argument));
            case "ln" -> Math.log(argument);
            case "log", "log10" -> Math.log10(argument);
            case "log2" -> Math.log(argument) / Math.log(2);
            case "exp" -> Math.exp(argument);
            case "sqrt" -> Math.sqrt(argument);
            case "cbrt" -> Math.cbrt(argument);
            case "abs" -> Math.abs(argument);
            default -> throw new IllegalArgumentException("未知函数或常量：" + name);
        };
    }

    private double toRadians(double value) {
        return angleUnit == AngleUnit.DEGREES ? Math.toRadians(value) : value;
    }

    private double fromRadians(double value) {
        return angleUnit == AngleUnit.DEGREES ? Math.toDegrees(value) : value;
    }

    private static double factorial(double value) {
        if (value < 0 || value > 170 || value != Math.rint(value)) {
            throw new ArithmeticException("阶乘仅支持 0 到 170 的非负整数");
        }
        double result = 1;
        for (int i = 2; i <= (int) value; i++) result *= i;
        return result;
    }

    private boolean match(char expected) {
        skipWhitespace();
        if (position < input.length() && input.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!match(expected)) throw new IllegalArgumentException("此处应为 '" + expected + "'");
    }

    private void skipWhitespace() {
        while (position < input.length() && Character.isWhitespace(input.charAt(position))) position++;
    }
}
