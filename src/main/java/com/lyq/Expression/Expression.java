package com.lyq.Expression;

import com.lyq.Fraction;

/**
 * 表达式类
 */

public class Expression {
    private String expressionStr;
    private Fraction result;

    public Expression(String expressionStr, Fraction result) {
        this.expressionStr = expressionStr;
        this.result = result;
    }

    public String getExpressionStr() { return expressionStr; }
    public Fraction getResult() { return result; }

    @Override
    public String toString() {
        return expressionStr + " = " + result;
    }
}
