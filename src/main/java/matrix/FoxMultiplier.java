package matrix;

import java.util.concurrent.*;

public class FoxMultiplier {
    public static double[][] multiply(double[][] A, double[][] B, int threads) throws InterruptedException {
        int n = A.length;
        int q = (int) Math.sqrt(threads);
        int blockSize = n / q;
        double[][] C = new double[n][n];
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < q; i++) {
            for (int j = 0; j < q; j++) {
                final int iBlock = i;
                final int jBlock = j;
                executor.execute(() -> {
                    for (int stage = 0; stage < q; stage++) {
                        int kBar = (iBlock + stage) % q;
                        for (int row = iBlock * blockSize; row < (iBlock + 1) * blockSize; row++) {
                            for (int col = jBlock * blockSize; col < (jBlock + 1) * blockSize; col++) {
                                double temp = 0;
                                for (int k = kBar * blockSize; k < (kBar + 1) * blockSize; k++) {
                                    temp += A[row][k] * B[k][col];
                                }
                                C[row][col] += temp;
                            }
                        }
                    }
                });
            }
        }
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);
        return C;
    }
}