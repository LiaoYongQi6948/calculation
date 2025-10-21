package com.lyq.util;

import com.lyq.Expression.MathProblem;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * io处理
 */
public class FileHandler {
    public static void writeProblemsToFile(List<MathProblem> problems, String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (MathProblem problem : problems) {
                writer.write(problem.getProblem());
                writer.newLine();
            }
            System.out.println("题目已写入 " + filename);
        } catch (IOException e) {
            System.err.println("写入文件失败: " + e.getMessage());
        }
    }

    public static void writeAnswersToFile(List<MathProblem> problems, String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (MathProblem problem : problems) {
                writer.write(problem.getAnswer().toString());
                writer.newLine();
            }
            System.out.println("答案已写入 " + filename);
        } catch (IOException e) {
            System.err.println("写入文件失败: " + e.getMessage());
        }
    }

    public static List<String> readFileLines(String filename) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line.trim());
            }
        } catch (IOException e) {
            System.err.println("读取文件失败: " + e.getMessage());
        }
        return lines;
    }

    public static void writeGradeToFile(int correctCount, List<Integer> correctIndices,
                                        int wrongCount, List<Integer> wrongIndices, String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Correct: " + correctCount + " (" + formatIndices(correctIndices) + ")");
            writer.newLine();
            writer.write("Wrong: " + wrongCount + " (" + formatIndices(wrongIndices) + ")");
            writer.newLine();
            System.out.println("成绩已写入 " + filename);
        } catch (IOException e) {
            System.err.println("写入成绩文件失败: " + e.getMessage());
        }
    }

    private static String formatIndices(List<Integer> indices) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < indices.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(indices.get(i));
        }
        return sb.toString();
    }
}