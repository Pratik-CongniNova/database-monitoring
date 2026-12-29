public class CpuLoadTest {
    public static void main(String[] args) throws Exception {
        int workers = 2;
        int seconds = 900;

        System.out.println("Starting " + workers + " CPU workers for " + seconds + " seconds.");

        Thread[] threads = new Thread[workers];

        for (int i = 0; i < workers; i++) {
            threads[i] = new Thread(() -> {
                long value = 1;
                long end = System.nanoTime() + seconds * 1_000_000_000L;

                while (System.nanoTime() < end) {
                    value = value * 31 + System.nanoTime();
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("CPU load test completed.");
    }
}
