package com.lyq;

/**
 * 命令解析
 */
public class ParameterParser {
    private int numProblems = 10; // 默认10个题目
    private int range = -1; // 必须指定的范围参数
    private String exerciseFile = null;
    private String answerFile = null;

    public boolean parseParameters(String[] args) {
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-n":
                    if (i + 1 < args.length) {
                        try {
                            numProblems = Integer.parseInt(args[i + 1]);
                            i++;
                        } catch (NumberFormatException e) {
                            System.err.println("无效的题目数量: " + args[i + 1]);
                            return false;
                        }
                    } else {
                        System.err.println("缺少题目数量参数");
                        return false;
                    }
                    break;
                case "-r":
                    if (i + 1 < args.length) {
                        try {
                            range = Integer.parseInt(args[i + 1]);
                            if (range < 1) {
                                System.err.println("范围必须是正整数");
                                return false;
                            }
                            i++;
                        } catch (NumberFormatException e) {
                            System.err.println("无效的范围参数: " + args[i + 1]);
                            return false;
                        }
                    } else {
                        System.err.println("缺少范围参数");
                        return false;
                    }
                    break;
                case "-e":
                    if (i + 1 < args.length) {
                        exerciseFile = args[i + 1];
                        i++;
                    } else {
                        System.err.println("缺少题目文件参数");
                        return false;
                    }
                    break;
                case "-a":
                    if (i + 1 < args.length) {
                        answerFile = args[i + 1];
                        i++;
                    } else {
                        System.err.println("缺少答案文件参数");
                        return false;
                    }
                    break;
                default:
                    System.err.println("未知参数: " + args[i]);
                    printHelp();
                    return false;
            }
        }

        // 检查必要参数
        if (exerciseFile != null && answerFile != null) {
            // 校验模式，不需要范围参数
            return true;
        } else if (range == -1) {
            System.err.println("必须指定范围参数 -r");
            printHelp();
            return false;
        }

        return true;
    }

    public void printHelp() {
        System.out.println("使用方法:");
        System.out.println("生成题目: Myapp -n <题目数量> -r <范围>");
        System.out.println("校验答案: Myapp -e <题目文件> -a <答案文件>");
        System.out.println("参数说明:");
        System.out.println("  -n: 题目数量 (默认: 10)");
        System.out.println("  -r: 数值范围 (必须参数)");
        System.out.println("  -e: 题目文件 (用于校验)");
        System.out.println("  -a: 答案文件 (用于校验)");
    }

    // Getters
    public int getNumProblems() { return numProblems; }
    public int getRange() { return range; }
    public String getExerciseFile() { return exerciseFile; }
    public String getAnswerFile() { return answerFile; }
    public boolean isValidationMode() { return exerciseFile != null && answerFile != null; }
}
