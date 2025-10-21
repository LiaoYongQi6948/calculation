package com.lyq.util;

import com.lyq.Fraction;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * 解析学生答案
 */
public class AnswerValidator {

    public static void validateAnswers(String exerciseFile, String answerFile) {
        List<String> exercises = FileHandler.readFileLines(exerciseFile);
        List<String> answers = FileHandler.readFileLines(answerFile);

        // 校验题目与答案数量是否匹配
        if (exercises == null || answers == null || exercises.size() != answers.size()) {
            System.err.println("错误：题目数量与答案数量不匹配或文件读取失败");
            return;
        }

        // 初始化验证器实例和结果容器
        AnswerValidator validator = new AnswerValidator();
        List<Integer> correctIndices = new ArrayList<>(); // 正确题目编号从1开始
        List<Integer> wrongIndices = new ArrayList<>();   // 错误题目编号

        // 解析并验证答案
        for (int i = 0; i < exercises.size(); i++) {
            String exercise = exercises.get(i).trim(); //
            String userAnswer = answers.get(i).trim(); // 用户答案
            int questionNumber = i + 1;                // 题目编号1开始

            try {
                // 解析题目得到正确答案
                Fraction correctAnswer = validator.parseExercise(exercise);
                // 解析用户答案（复用修改后的分数解析逻辑）
                Fraction userAnswerFraction = validator.parseFraction(userAnswer);

                if (correctAnswer.equals(userAnswerFraction)) {
                    correctIndices.add(questionNumber);
                } else {
                    wrongIndices.add(questionNumber);
                }

            } catch (Exception e) {
                // 解析失败时记录错误（如表达式格式错误、括号不匹配等）
                System.err.printf("题目 %d 解析失败：%s%n", questionNumber, e.getMessage());
                wrongIndices.add(questionNumber);
            }
        }


        FileHandler.writeGradeToFile(
                correctIndices.size(), correctIndices,
                wrongIndices.size(), wrongIndices,
                "Grade.txt"
        );

    }
    // 解析题目表达式并计算结果
    public Fraction parseExercise(String exercise) throws Exception {
        // 移除等号和空格，保留纯表达式
        String expr = exercise.replace(" =", "").replaceAll(" ", "");
        return parseExpression(expr);
    }

    // 解析带括号的表达式
    private Fraction parseExpression(String expr) throws Exception {
        if (expr.isEmpty()) {
            throw new IllegalArgumentException("表达式为空");
        }

        //处理以'('开头的括号
        if (expr.charAt(0) == '(') {
            int bracketStart = 0; // 明确左括号起始位置为0
            int bracketEnd = findMatchingBracket(expr, bracketStart);
            if (bracketEnd == -1) {
                throw new IllegalArgumentException("括号不匹配：缺少右括号"); // 提前判断括号是否匹配
            }
            //最外层括号（右括号在表达式末尾，如"(a+b)"）
            if (bracketEnd == expr.length() - 1) {
                // 递归解析括号内内容（移除括号）
                return parseExpression(expr.substring(bracketStart + 1, bracketEnd));
            }
            //非最外层括号（右括号不在末尾，如"(a+b)×c"）
            else {
                //解析括号内子表达式
                String innerExpr = expr.substring(bracketStart + 1, bracketEnd);
                Fraction innerResult = parseExpression(innerExpr);
                //生成新表达式：括号前内容 + 结果 + 括号后内容（完整移除括号对，否则报错）
                String newExpr = expr.substring(0, bracketStart) // 括号前内容（空字符串，因bracketStart==0）
                        + innerResult.toString()          // 括号内计算结果
                        + expr.substring(bracketEnd + 1);  // 括号后内容（如" ÷ 8'1/7) + 1/3"）
                return parseExpression(newExpr);
            }
        }

        // 处理表达式中其他位置的括号（非开头）
        int bracketStart = expr.indexOf('(');
        if (bracketStart != -1) {
            int bracketEnd = findMatchingBracket(expr, bracketStart);
            if (bracketEnd == -1) {
                throw new IllegalArgumentException("括号不匹配：缺少右括号");
            }
            String innerExpr = expr.substring(bracketStart + 1, bracketEnd);
            Fraction innerResult = parseExpression(innerExpr);
            // 生成新表达式
            String newExpr = expr.substring(0, bracketStart) + innerResult.toString() + expr.substring(bracketEnd + 1);
            return parseExpression(newExpr);
        }

        // 无括号时解析运算符
        return parseWithoutBrackets(expr);
    }

    // 查找与左括号匹配的右括号（嵌套）
    private int findMatchingBracket(String expr, int start) {
        // 输入参数校验
        if (expr == null || expr.isEmpty() || start < 0 || start >= expr.length() || expr.charAt(start) != '(') {
            return -1;
        }

        int bracketCount = 1;
        int len = expr.length();

        // 遍历字符串，匹配右括号
        for (int i = start + 1; i < len; i++) {
            char c = expr.charAt(i);
            if (c == '(') {
                bracketCount++; // 嵌套左括号，计数+1

            } else if (c == ')') {
                bracketCount--; // 右括号，计数-1
                if (bracketCount == 0) {
                    return i; // 找到匹配的右括号，返回索引
                }
            } else if (c == '\'') { // 处理带分数（如"1'1/3"）
                i++; // 跳过单引号
                // 仅跳过分数部分的数字和'/'，避免跳过括号否则触发无法找到右的
                while (i < len && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '/')) {
                    i++;
                }
                i--; // 回退到非分数字符的前一位（避免多跳）
            }
        }

        return -1;
    }

    // 解析无括号的表达式（仅含运算符）
    private Fraction parseWithoutBrackets(String expr) throws Exception {
        // 按运算符优先级解析：先乘除，后加减
        List<Character> operators = new ArrayList<>();
        List<Fraction> operands = new ArrayList<>();

        // 分割运算符和操作数
        StringBuilder numBuffer = new StringBuilder();
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '+' || c == '-' || c == '×' || c == '÷') {
                if (numBuffer.length() == 0) {
                    throw new IllegalArgumentException("表达式格式错误：连续运算符");
                }
                operands.add(parseFraction(numBuffer.toString())); // 解析操作数
                operators.add(c);
                numBuffer.setLength(0); // 重置缓冲区
            } else {
                numBuffer.append(c); // 累加数字字符（包括 '1'、'/'、'''）
            }
        }
        // 添加最后一个操作数
        if (numBuffer.length() == 0) {
            throw new IllegalArgumentException("表达式格式错误：缺少操作数");
        }
        operands.add(parseFraction(numBuffer.toString()));

        // 按运算符顺序计算结果（从左到右）
        Fraction result = operands.get(0);
        for (int i = 0; i < operators.size(); i++) {
            result = calculate(result, operands.get(i + 1), operators.get(i));
        }
        return result;
    }

    // 解析分数字符串
    private Fraction parseFraction(String s) throws Exception {
        // 处理带分数整与分分离
        if (s.contains("'")) {
            String[] parts = s.split("'", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("带分数格式错误：" + s);
            }
            int integerPart = Integer.parseInt(parts[0]);
            Fraction fractionPart = parseFraction(parts[1]); // 递归解析分数部分
            return new Fraction(integerPart * fractionPart.getDenominator() + fractionPart.getNumerator(),
                    fractionPart.getDenominator());
        }

        // 处理纯分数或整数
        if (s.contains("/")) {
            String[] parts = s.split("/", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("分数格式错误：" + s);
            }
            int numerator = Integer.parseInt(parts[0]);
            int denominator = Integer.parseInt(parts[1]);
            if (denominator <= 0) {
                throw new IllegalArgumentException("分母必须为正数：" + s);
            }
            return new Fraction(numerator, denominator);
        } else {
            // 整数/1
            int integer = Integer.parseInt(s);
            return new Fraction(integer, 1);
        }
    }

    // 计算两个分数的运算结果
    private Fraction calculate(Fraction left, Fraction right, char operator) throws Exception {
        switch (operator) {
            case '+': return left.add(right);
            case '-':
                if (left.isGreaterOrEqual(right)) return left.subtract(right);
                else throw new ArithmeticException("减法结果不能为负数");
            case '×': return left.multiply(right);
            case '÷':
                Fraction result = left.divide(right);
                if (result.isProperFraction()) return result;
                else throw new ArithmeticException("除法结果必须是真分数");
            default: throw new IllegalArgumentException("无效运算符：" + operator);
        }
    }
}
