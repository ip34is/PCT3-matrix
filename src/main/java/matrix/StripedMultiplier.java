package matrix;

import java.util.concurrent.*;

public class StripedMultiplier {
    public static double[][] multiply(double[][] A, double[][] B, int threadCount) throws InterruptedException {
        int n = A.length;
        double[][] C = new double[n][n];
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        int rowsPerThread = n / threadCount;
        int remainingRows = n % threadCount;

        int startRow = 0;
        for (int i = 0; i < threadCount; i++) {
            int extra = (i < remainingRows) ? 1 : 0;
            int endRow = startRow + rowsPerThread + extra;

            final int currentStart = startRow;
            final int currentEnd = endRow;

            executor.execute(() -> {
                for (int row = currentStart; row < currentEnd; row++) {
                    for (int j = 0; j < n; j++) {
                        double sum = 0;
                        for (int k = 0; k < n; k++) {
                            sum += A[row][k] * B[k][j];
                        }
                        C[row][j] = sum;
                    }
                }
            });
            startRow = endRow;
        }
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);
        return C;
    }
}