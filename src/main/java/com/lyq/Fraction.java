package com.lyq;

import java.util.Objects;

/**
 * 分数类实现
 */
public class Fraction {
    // 静态实例：表示 0 的分数
    public static final Fraction ZERO = new Fraction(0, 1);
    private final int numerator;   // 分子
    private final int denominator; // 分母（确保为正数，且与分子互质）

    // 构造函数：初始化并简化分数（确保分母为正，分子分母互质）
    public Fraction(int numerator, int denominator) {
        if (denominator == 0) {
            throw new IllegalArgumentException("分母不能为 0");
        }
        // 计算最大公约数（GCD），用于约分
        int gcd = gcd(Math.abs(numerator), Math.abs(denominator));
        int simplifiedNumerator = numerator / gcd;
        int simplifiedDenominator = denominator / gcd;
        // 确保分母为正数（若分母为负，分子分母同乘 -1）
        if (simplifiedDenominator < 0) {
            simplifiedNumerator *= -1;
            simplifiedDenominator *= -1;
        }
        this.numerator = simplifiedNumerator;
        this.denominator = simplifiedDenominator;
    }

    //最大公约数
    private int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    //解析字符串
    public static Fraction valueOf(String s) {
        //去除所有空格
        String trimmed = s.replaceAll("\\s+", "");
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("输入字符串为空");
        }

        //处理符号
        int sign = 1;
        int startIndex = 0;
        char firstChar = trimmed.charAt(0);
        if (firstChar == '+' || firstChar == '-') {
            sign = (firstChar == '+') ? 1 : -1;
            startIndex = 1; // 跳过符号位，从数字部分开始解析
        }
        String numberPart = trimmed.substring(startIndex);

        //解析带分数
        if (numberPart.contains("'")) {
            String[] mixedParts = numberPart.split("'", 2); // 按 ' 分割为整数部分和分数部分
            if (mixedParts.length != 2 || mixedParts[0].isEmpty() || mixedParts[1].isEmpty()) {
                throw new IllegalArgumentException("带分数格式错误（示例：2'1/2）：" + s);
            }
            //解析整数
            int wholePart = parseInteger(mixedParts[0], s);
            //分数部分
            Fraction fractionPart = parseFraction(mixedParts[1], s);
            // 合并带分数为假分数
            Fraction wholeAsFraction = new Fraction(wholePart, 1);
            Fraction mixedAsFraction = wholeAsFraction.add(fractionPart);
            // 应用符号并返回
            return mixedAsFraction.multiply(new Fraction(sign, 1));
        }

        //解析普通分数
        if (numberPart.contains("/")) {
            return parseFraction(numberPart, s).multiply(new Fraction(sign, 1));
        }

        //整数
        int integer = parseInteger(numberPart, s);
        return new Fraction(integer * sign, 1);
    }

    //解析分数部分 分子/分母
    private static Fraction parseFraction(String fractionStr, String originalInput) {
        String[] fractionParts = fractionStr.split("/", 2); // 按 / 分割分子和分母
        if (fractionParts.length != 2 || fractionParts[0].isEmpty() || fractionParts[1].isEmpty()) {
            throw new IllegalArgumentException("分数格式错误（示例：3/4）：" + originalInput);
        }
        int numerator = parseInteger(fractionParts[0], originalInput);
        int denominator = parseInteger(fractionParts[1], originalInput);
        if (denominator == 0) {
            throw new IllegalArgumentException("分母不能为 0：" + originalInput);
        }
        return new Fraction(numerator, denominator);
    }

    //解析整数
    private static int parseInteger(String integerStr, String originalInput) {
        try {
            return Integer.parseInt(integerStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("无效整数格式：" + originalInput, e);
        }
    }

    // 加法
    public Fraction add(Fraction other) {
        int newNumerator = this.numerator * other.denominator + other.numerator * this.denominator;
        int newDenominator = this.denominator * other.denominator;
        return new Fraction(newNumerator, newDenominator);
    }

    // 乘法
    public Fraction multiply(Fraction other) {
        int newNumerator = this.numerator * other.numerator;
        int newDenominator = this.denominator * other.denominator;
        return new Fraction(newNumerator, newDenominator);
    }
    //减
    public Fraction subtract(Fraction other) {
        // 被减数的相反数：other 的分子取反，分母不变
        Fraction negativeOther = new Fraction(-other.numerator, other.denominator);
        // 调用 add 方法：this + (-other) = this - other
        return this.add(negativeOther);
    }
    //除
    public Fraction divide(Fraction other) {
        // 检查除数是否为零
        if (other.numerator == 0) {
            throw new ArithmeticException("除数不能为零");
        }
        // 除数的倒数：分子分母互换
        Fraction reciprocalOfOther = new Fraction(other.denominator, other.numerator);
        // 调用 multiply 方法：this × (1/other) = this ÷ other
        return this.multiply(reciprocalOfOther);
    }

    //判断当前分数是否>=另一个分数
    public boolean isGreaterOrEqual(Fraction other) {
        long thisNumerator = (long) this.numerator * other.denominator;
        long otherNumerator = (long) other.numerator * this.denominator;
        return thisNumerator >= otherNumerator;
    }

    //判断是否为真分数
    public boolean isProperFraction() {
        if (this.numerator == 0) {
            return false;
        }
        return Math.abs(this.numerator) < Math.abs(this.denominator);
    }


    public int getNumerator() { return numerator; }
    public int getDenominator() { return denominator; }


    @Override
    public String toString() {
        //处理整数情况（分母为1或分子是分母的整数倍）
        if (denominator == 1 || numerator % denominator == 0) {
            return String.valueOf(numerator / denominator);
        }

        //计算带分数的整数部分和余数（假分数处理）
        int integerPart = numerator / denominator;
        int remainder = numerator % denominator;

        //真分数（整数部分为0）直接返回 "余数/分母"
        if (integerPart == 0) {
            return remainder + "/" + denominator;
        }

        //假分数返回 "整数部分'余数/分母"（带分数格式）
        return integerPart + "'" + remainder + "/" + denominator;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Fraction)) return false;
        Fraction fraction = (Fraction) o;
        return numerator == fraction.numerator && denominator == fraction.denominator;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numerator, denominator);
    }
}