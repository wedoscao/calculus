package com.calculus;

import java.util.Random;

public class CalculusGenerator {
    private static final Random RANDOM = new Random();

    public enum ProblemType {
        POWER_RULE,
        CONSTANT_MULT,
        SUM_RULE,
        INTEGRATION
    }

    public static MathProblem generate() {
        ProblemType type = ProblemType.values()[RANDOM.nextInt(ProblemType.values().length)];
        int a = RANDOM.nextInt(9) + 2; // 2 to 10
        int b = RANDOM.nextInt(15) + 1; // 1 to 15
        int n = RANDOM.nextInt(3) + 2; // 2 to 4

        return switch (type) {
            case POWER_RULE ->
                    new MathProblem("d/dx (x^" + n + ") at x=" + a, (int) (n * Math.pow(a, n - 1)));
            case CONSTANT_MULT -> new MathProblem("d/dx (" + a + "x^2)", (2 * a));
            case SUM_RULE -> new MathProblem("d/dx (" + a + "x + " + b + ")", a);
            case INTEGRATION -> {
                int multiplier = n + 1;
                int k = multiplier * (RANDOM.nextInt(3) + 1);

                int upper = RANDOM.nextInt(3) + 2; // 2, 3, or 4
                int lower = 0;

                int coefficient = k / (n + 1);
                int answer = (int) (coefficient * Math.pow(upper, n + 1));

                String question = "Integral of " + k + "x^" + n + " from " + lower + " to " + upper;
                yield new MathProblem(question, answer);
            }
        };
    }

    public record MathProblem(String question, int answer) {}
}
