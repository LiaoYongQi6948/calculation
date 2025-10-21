package com.lyq;

import com.lyq.Expression.MathProblem;
import com.lyq.util.AnswerValidator;
import com.lyq.util.ExpressionGenerator;
import com.lyq.util.FileHandler;

import java.util.ArrayList;
import java.util.List;

public class MathExerciseGenerator {
    public static void main(String[] args) {
        ParameterParser parser = new ParameterParser();
        if (!parser.parseParameters(args)) {
            return;
        }

        if (parser.isValidationMode()) {//检查是否有原本的题目，若有则验证答案，若无则生成题目
            // 校验答案模式
            AnswerValidator.validateAnswers(parser.getExerciseFile(), parser.getAnswerFile());
        } else {
            // 生成题目模式
            ExpressionGenerator generator = new ExpressionGenerator(parser.getRange());
            List<MathProblem> problems = new ArrayList<>();

            for (int i = 0; i < parser.getNumProblems(); i++) {
                problems.add(generator.generateUniqueProblem());
            }

            FileHandler.writeProblemsToFile(problems, "Exercises.txt");
            FileHandler.writeAnswersToFile(problems, "Answers.txt");
        }
    }
}