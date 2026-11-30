import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;

public class JavaPoolingToggle {
    private static final String URL = EnvConfig.getRequired("DB_URL");
    private static final String USERNAME = EnvConfig.getRequired("DB_USER");
    private static final String PASSWORD = EnvConfig.getRequired("DB_PASSWORD");
    private static final String DRIVER = "oracle.jdbc.OracleDriver";
    
    // TOGGLE: Set to true for pooling, false for no pooling
    private static final boolean USE_CONNECTION_POOLING = true;

    public static void main(String[] args) {
        System.out.println("Connection Pooling: " + (USE_CONNECTION_POOLING ? "ON" : "OFF"));
        System.out.println("========================================\n");
        
        runConcurrentQueries();
    }

    private static void runConcurrentQueries() {
        int numThreads = 10;
        int queriesPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);

        long start = System.currentTimeMillis();

        // Setup pooling or non-pooling mode
        HikariDataSource ds = USE_CONNECTION_POOLING ? createPooledDataSource() : null;

        // Submit concurrent tasks
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            executor.submit(() -> {
                try {
                    for (int q = 0; q < queriesPerThread; q++) {
                        if (USE_CONNECTION_POOLING) {
                            // With pooling
                            try (Connection conn = ds.getConnection();
                                 PreparedStatement ps = conn.prepareStatement("SELECT SYSDATE FROM dual");
                                 ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    System.out.println("T" + threadId + "-Q" + q + ": " + rs.getString(1));
                                }
                            }
                        } else {
                            // Without pooling (create new connection each time)
                            try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                                 PreparedStatement ps = conn.prepareStatement("SELECT SYSDATE FROM dual");
                                 ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    System.out.println("T" + threadId + "-Q" + q + ": " + rs.getString(1));
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Thread " + threadId + " ERROR: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            System.err.println("Main thread interrupted: " + e.getMessage());
        }

        long end = System.currentTimeMillis();

        executor.shutdown();
        if (ds != null) {
            ds.close();
        }

        System.out.println("\n========================================");
        System.out.println("Total queries: " + (numThreads * queriesPerThread));
        System.out.println("Total time: " + (end - start) + " ms");
        System.out.println("========================================");
    }

    private static HikariDataSource createPooledDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(URL);
        config.setUsername(USERNAME);
        config.setPassword(PASSWORD);
        config.setDriverClassName(DRIVER);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        return new HikariDataSource(config);
    }
}
