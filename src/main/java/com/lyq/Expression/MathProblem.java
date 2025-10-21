package com.lyq.Expression;

import com.lyq.Fraction;

/**
 * 题目类
  */

public class MathProblem {
    private String problem;
    private Fraction answer;

    public MathProblem(String problem, Fraction answer) {
        this.problem = problem;
        this.answer = answer;
    }

    public String getProblem() { return problem; }
    public Fraction getAnswer() { return answer; }

    @Override
    public String toString() {
        return problem + " = " + answer;
    }
}
