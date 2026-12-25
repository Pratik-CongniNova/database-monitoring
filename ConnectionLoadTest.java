import java.io.Console;
import java.util.concurrent.*;

public class ConnectionLoadTest {
    public static void main(String[] args) throws Exception {
        Console console = System.console();

        if (console == null) {
            throw new IllegalStateException("Run from an interactive terminal.");
        }

        char[] passwordChars = console.readPassword("Enter appuser database password: ");
        final String password = new String(passwordChars);
        java.util.Arrays.fill(passwordChars, '\0');

        int clients = 10;
        ExecutorService executor = Executors.newFixedThreadPool(clients);
        CountDownLatch ready = new CountDownLatch(clients);
        CountDownLatch start = new CountDownLatch(1);

        for (int i = 1; i <= clients; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    ready.countDown();
                    start.await();

                    ProcessBuilder pb = new ProcessBuilder(
                        "psql", "-h", "127.0.0.1", "-p", "5432",
                        "-U", "appuser", "-d", "appdb",
                        "-c", "SELECT pg_sleep(60);"
                    );
                    pb.environment().put("PGPASSWORD", password);
                    pb.redirectErrorStream(true);

                    Process process = pb.start();
                    int exit = process.waitFor();
                    System.out.println("Client " + id +
                        (exit == 0 ? ": SUCCESS" : ": FAILED"));
                } catch (Exception e) {
                    System.out.println("Client " + id + ": FAILED - " + e.getMessage());
                }
            });
        }

        ready.await();
        System.out.println("All clients ready. Starting test...");
        start.countDown();
        executor.shutdown();
        executor.awaitTermination(70, TimeUnit.SECONDS);

        System.out.println("Connection test finished.");
    }
}

