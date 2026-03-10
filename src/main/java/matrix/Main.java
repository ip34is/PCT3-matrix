package matrix;

import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        int[] sizes = {500, 1000, 1500, 2000, 2500, 3000};
        int[] threadsArr = {4, 9, 25};

        int totalSteps = sizes.length * (threadsArr.length + 1); // +1 для послідовного на кожному розмірі
        int currentStep = 0;

        System.out.println("Початок");
        System.out.println("=".repeat(95));
        System.out.printf("%-8s | %-8s | %-12s | %-12s | %-12s | %-8s | %-8s\n",
                "Розмір", "Потоки", "T_посл(с)", "T_Стріч(с)", "T_Фокс(с)", "S_Стріч", "S_Фокс");
        System.out.println("-".repeat(95));

        for (int n : sizes) {
            double[][] A = MatrixUtils.generate(n);
            double[][] B = MatrixUtils.generate(n);

            MatrixUtils.sequentialMultiply(A, B);

            double tSeq = measure(() -> MatrixUtils.sequentialMultiply(A, B));
            currentStep++;
            printProgress(currentStep, totalSteps);

            for (int threads : threadsArr) {
                double tStripe = measure(() -> {
                    try { StripedMultiplier.multiply(A, B, threads); } catch (Exception e) {}
                });

                double tFox = measure(() -> {
                    try { FoxMultiplier.multiply(A, B, threads); } catch (Exception e) {}
                });

                System.out.printf("\r%-8d | %-8d | %-12.4f | %-12.4f | %-12.4f | %-8.2f | %-8.2f\n",
                        n, threads, tSeq, tStripe, tFox, tSeq/tStripe, tSeq/tFox);

                currentStep++;
                printProgress(currentStep, totalSteps);
            }
        }
        System.out.println("\n" + "=".repeat(95));
        System.out.println("Експеримент завершено успішно.");
    }

    private static double measure(Runnable task) {
        long totalTime = 0;
        for (int i = 0; i < 20; i++) {
            long start = System.nanoTime();
            task.run();
            totalTime += (System.nanoTime() - start);
        }
        return (totalTime / 20.0) / 1_000_000_000.0;
    }

    private static void printProgress(int current, int total) {
        int barLength = 30;
        double percentage = (double) current / total;
        int filledLength = (int) (barLength * percentage);

        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < barLength; i++) {
            if (i < filledLength) bar.append("=");
            else bar.append(" ");
        }
        bar.append("] ").append(String.format("%.1f%%", percentage * 100));

        System.err.print("\rПрогрес: " + bar.toString());
    }
}