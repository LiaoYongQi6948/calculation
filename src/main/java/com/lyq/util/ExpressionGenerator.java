package com.lyq.util;


import com.lyq.Expression.Expression;
import com.lyq.Expression.MathProblem;
import com.lyq.Fraction;

import java.util.*;

/**
 * 算术表达式生成器
 */
public class ExpressionGenerator {
    private int range;
    private Random random = new Random();
    private Set<String> generatedExpressions = new HashSet<>();

    public ExpressionGenerator(int range) {
        this.range = range;
    }

    public Expression generateExpression(int maxOperators) {
        if (maxOperators == 0 || (maxOperators > 0 && random.nextDouble() < 0.1)) {
            // 生成基本表达式（数字或分数）
            return generateBasicExpression();
        } else {
            // 生成复合表达式
            int operators = random.nextInt(maxOperators) + 1;
            return generateCompoundExpression(operators);
        }
    }

    private Expression generateBasicExpression() {
        if (random.nextDouble() < 0.5) {
            // 生成自然数
            int number = random.nextInt(range);
            Fraction fraction = new Fraction(number,1);
            return new Expression(fraction.toString(), fraction);
        } else {
            // 生成真分数
            int denominator = random.nextInt(range - 1) + 2; // 分母范围 [2, range)
            int numerator = random.nextInt(denominator - 1) + 1; // 分子范围 [1, denominator-1]

            // 50%概率生成带分数
            if (random.nextDouble() < 0.5) {
                int integerPart = random.nextInt(range - 1) + 1; // 整数部分范围 [1, range-1]
                int newNumerator = integerPart * denominator + numerator;
                Fraction fraction = new Fraction(newNumerator, denominator);
                return new Expression(fraction.toString(), fraction);
            } else {
                Fraction fraction = new Fraction(numerator, denominator);
                return new Expression(fraction.toString(), fraction);
            }
        }
    }

    private Expression generateCompoundExpression(int operators) {
        if (operators == 1) {
            char operator = getRandomOperator(); // 先确定运算符
            Expression left, right;
            // 循环生成操作数，直到满足运算符要求（避免异常）
            do {
                left = generateBasicExpression();
                right = generateBasicExpression();
                try {
                    // 预检查是否满足条件（如减法 left >= right，除法结果为真分数）
                    calculateResult(left.getResult(), right.getResult(), operator);
                    break;
                } catch (ArithmeticException ignored) {}
            } while (true);

            // 生成表达式
            Fraction result = calculateResult(left.getResult(), right.getResult(), operator);
            String exprStr = "(" + left.getExpressionStr() + " " + operator + " " + right.getExpressionStr() + ")";
            return new Expression(exprStr, result);
        } else {
            // 生成包含多个运算符的表达式
            int leftOperators = random.nextInt(operators - 1) + 1; // 1 ≤ leftOperators < operators
            int rightOperators = operators - leftOperators - 1; // 确保 rightOperators ≥ 0

            Expression left = generateExpression(leftOperators);
            Expression right = generateExpression(rightOperators);
            char operator = getRandomOperator();

            try {
                Fraction result = calculateResult(left.getResult(), right.getResult(), operator);
                String exprStr = "(" + left.getExpressionStr() + " " + operator + " " + right.getExpressionStr() + ")";
                return new Expression(exprStr, result);

            } catch (ArithmeticException e) {
                // 如果计算出错，递归生成
                return generateCompoundExpression(operators);
            }
        }
    }

    private char getRandomOperator() {
        char[] operators = {'+', '-', '×', '÷'};
        return operators[random.nextInt(operators.length)];
    }

    private Fraction calculateResult(Fraction left, Fraction right, char operator) {
        switch (operator) {
            case '+':
                return left.add(right);
            case '-':
                if (left.isGreaterOrEqual(right)) {
                    return left.subtract(right);
                } else {
                    throw new ArithmeticException("减法结果不能为负数");
                }
            case '×':
                return left.multiply(right);
            case '÷':
                Fraction result = left.divide(right);
                if (result.isProperFraction()) {
                    return result;
                } else {
                    throw new ArithmeticException("除法结果必须是真分数");
                }
            default:
                throw new IllegalArgumentException("无效的运算符");
        }
    }

    private String normalizeExpression(String expr) {
        // 简化表达式，考虑交换律
        if (expr.startsWith("(") && expr.endsWith(")")) {
            expr = expr.substring(1, expr.length() - 1);
        }

        // 查找顶层运算符（不在括号内的运算符）
        int bracketCount = 0;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') bracketCount++;
            else if (c == ')') bracketCount--;
            else if (bracketCount == 0 && (c == '+' || c == '×')) {
                // 对于加法和乘法，交换左右操作数并取较小的表达式作为标准形式
                String left = expr.substring(0, i).trim();
                String right = expr.substring(i + 1).trim();
                String normalizedLeft = normalizeExpression(left);
                String normalizedRight = normalizeExpression(right);

                if (normalizedLeft.compareTo(normalizedRight) > 0) {
                    return "(" + normalizedRight + " " + c + " " + normalizedLeft + ")";
                } else {
                    return "(" + normalizedLeft + " " + c + " " + normalizedRight + ")";
                }
            }
        }

        return expr;
    }

    public MathProblem generateUniqueProblem() {
        while (true) {
            Expression expr = generateExpression(3); // 最多3个运算符
            if (expr.getExpressionStr().contains("+") || expr.getExpressionStr().contains("-") ||
                    expr.getExpressionStr().contains("×") || expr.getExpressionStr().contains("÷")) {

                String normalizedExpr = normalizeExpression(expr.getExpressionStr());
                if (!generatedExpressions.contains(normalizedExpr)) {
                    generatedExpressions.add(normalizedExpr); // 统一在此添加唯一性标记
                    String expressionStr=expr.getExpressionStr().substring(1,expr.getExpressionStr().length()-1);
                    return new MathProblem(expressionStr + " =", expr.getResult());
                }
            }
        }
    }
}