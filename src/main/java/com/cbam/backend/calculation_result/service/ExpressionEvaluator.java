package com.cbam.backend.calculation_result.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Simple arithmetic expression evaluator.
 * Supports: +, -, *, /, parentheses, and {VAR} placeholders.
 */
public final class ExpressionEvaluator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

    private ExpressionEvaluator() {}

    /**
     * Replaces {VAR} placeholders with values from the map, then evaluates the arithmetic expression.
     *
     * @return the computed result, or null if any variable is missing
     */
    public static BigDecimal evaluate(String expression, Map<String, BigDecimal> variables) {
        String resolved = expression;
        for (Map.Entry<String, BigDecimal> entry : variables.entrySet()) {
            resolved = resolved.replace("{" + entry.getKey() + "}", entry.getValue().toPlainString());
        }
        if (resolved.contains("{")) {
            return null;
        }
        return new Parser(resolved).parse();
    }

    private static class Parser {
        private final String input;
        private int pos;

        Parser(String input) {
            this.input = input.replaceAll("\\s+", "");
            this.pos = 0;
        }

        BigDecimal parse() {
            BigDecimal result = parseExpression();
            if (pos < input.length()) {
                throw new IllegalArgumentException("Unexpected character at position " + pos + ": " + input.charAt(pos));
            }
            return result;
        }

        private BigDecimal parseExpression() {
            BigDecimal left = parseTerm();
            while (pos < input.length()) {
                char op = input.charAt(pos);
                if (op != '+' && op != '-') break;
                pos++;
                BigDecimal right = parseTerm();
                left = (op == '+') ? left.add(right, MC) : left.subtract(right, MC);
            }
            return left;
        }

        private BigDecimal parseTerm() {
            BigDecimal left = parseFactor();
            while (pos < input.length()) {
                char op = input.charAt(pos);
                if (op != '*' && op != '/') break;
                pos++;
                BigDecimal right = parseFactor();
                left = (op == '*') ? left.multiply(right, MC) : left.divide(right, MC);
            }
            return left;
        }

        private BigDecimal parseFactor() {
            if (pos < input.length() && input.charAt(pos) == '(') {
                pos++;
                BigDecimal result = parseExpression();
                if (pos < input.length() && input.charAt(pos) == ')') {
                    pos++;
                }
                return result;
            }
            return parseNumber();
        }

        private BigDecimal parseNumber() {
            boolean negative = false;
            if (pos < input.length() && input.charAt(pos) == '-') {
                negative = true;
                pos++;
            }
            int start = pos;
            while (pos < input.length() && (Character.isDigit(input.charAt(pos)) || input.charAt(pos) == '.')) {
                pos++;
            }
            if (start == pos) {
                throw new IllegalArgumentException("Expected number at position " + pos + " in: " + input);
            }
            BigDecimal num = new BigDecimal(input.substring(start, pos));
            return negative ? num.negate() : num;
        }
    }
}
