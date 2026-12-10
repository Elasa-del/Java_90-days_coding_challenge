package edu.haramaya.cosc3053.day23;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Day23Engine {

    // Custom AutoCloseable tracking lifecycle events and closing order
    public static class ManagedDatabaseConnection implements AutoCloseable {
        private final String connectionName;
        private final List<String> auditLog;
        private boolean open;
        private final boolean failOnClose;

        public ManagedDatabaseConnection(String connectionName, List<String> auditLog, boolean failOnClose) {
            this.connectionName = connectionName;
            this.auditLog = auditLog;
            this.failOnClose = failOnClose;
            this.open = true;
            this.auditLog.add("OPEN:" + connectionName);
        }

        public String executeQuery(String sql) throws IOException {
            if (!open) {
                throw new IllegalStateException("Cannot query closed connection: " + connectionName);
            }
            if (sql == null || sql.isBlank()) {
                throw new IOException("Simulated SQL execution failure on " + connectionName);
            }
            auditLog.add("EXEC:" + connectionName + "->" + sql);
            return "RESULT[" + sql + "]";
        }

        public boolean isOpen() {
            return open;
        }

        @Override
        public void close() throws IOException {
            this.open = false;
            this.auditLog.add("CLOSE:" + connectionName);
            if (failOnClose) {
                throw new IOException("Cleanup error while closing " + connectionName);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== DAY 23: TRY-WITH-RESOURCES & AUTOCLOSEABLE RESOURCE SAFETY ===");

        try {
            Path baseDir = Paths.get("workspace", "day23_resources");
            List<String> lifecycleEvents = executeResourcePipeline(baseDir);

            System.out.println("\n--- Resource Lifecycle Audit (LIFO Close Order) ---");
            lifecycleEvents.forEach(event -> System.out.println("  > " + event));
            System.out.println("\nExecution Completed Successfully.");

        } catch (IOException | IllegalStateException e) {
            System.err.println("❌ Resource Management Error: " + e.getMessage());
        }
    }

    public static List<String> executeResourcePipeline(Path baseDir) throws IOException {
        // TODO 23.1: Initialize core components for Try-With-Resources & AutoCloseable Resource Safety
        Files.createDirectories(baseDir);
        Path auditFile = baseDir.resolve("resource_audit.log");
        List<String> auditEvents = new ArrayList<>();

        ManagedDatabaseConnection primaryRef;
        ManagedDatabaseConnection cacheRef;

        // TODO 23.2: Execute task logic inside try-with-resources and validate invariants
        try (ManagedDatabaseConnection primaryDb = new ManagedDatabaseConnection("PrimaryDB", auditEvents, false);
             ManagedDatabaseConnection sessionCache = new ManagedDatabaseConnection("SessionCache", auditEvents, false)) {

            primaryRef = primaryDb;
            cacheRef = sessionCache;

            String dbResult = primaryDb.executeQuery("SELECT * FROM students");
            String cacheResult = sessionCache.executeQuery("PUT " + dbResult);

            Files.write(
                    auditFile,
                    List.of(dbResult, cacheResult),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        }

        // Validate deterministic closing invariants (both closed, LIFO order: SessionCache before PrimaryDB)
        if (primaryRef.isOpen() || cacheRef.isOpen()) {
            throw new IllegalStateException("Invariant failed: Resources remained open after try-with-resources.");
        }

        int closeCacheIndex = auditEvents.indexOf("CLOSE:SessionCache");
        int closeDbIndex = auditEvents.indexOf("CLOSE:PrimaryDB");
        if (closeCacheIndex == -1 || closeDbIndex == -1 || closeCacheIndex > closeDbIndex) {
            throw new IllegalStateException("Invariant failed: Resources did not close in LIFO reverse order.");
        }

        // TODO 23.3: Output confirmation results
        System.out.println("[23.1] Initialized custom AutoCloseable connections.");
        System.out.println("[23.2] Verified deterministic LIFO resource closure and wrote audit log: "
                + auditFile.toAbsolutePath().normalize());

        return Collections.unmodifiableList(auditEvents);
    }

    // Demonstrates primary exception preservation + suppressed close() exceptions
    public static void executeWithSuppressedFailure(List<String> auditEvents) throws IOException {
        try (ManagedDatabaseConnection faultyConn = new ManagedDatabaseConnection("FaultyDB", auditEvents, true)) {
            faultyConn.executeQuery(""); // Throws primary IOException
        } // close() also throws IOException, which JVM attaches as a suppressed exception
    }
}
