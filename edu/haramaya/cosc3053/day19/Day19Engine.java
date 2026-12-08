package edu.haramaya.cosc3053.day19;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;

public class Day19Engine {

    public static void main(String[] args) {
        System.out.println("=== DAY 19: NIO.2 PATH & FILES ARCHITECTURE ===");

        try {
            Path baseDir = Paths.get("workspace", "day19_nio2");
            List<String> savedRecords = executePipeline(baseDir);

            System.out.println("\n--- File Contents (Stream API via Files.lines) ---");
            savedRecords.forEach(line -> System.out.println("  > " + line));

            System.out.println("\n--- Directory Tree Walk (Files.walk) ---");
            try (Stream<Path> tree = Files.walk(baseDir)) {
                tree.forEach(p -> System.out.println("  - " + baseDir.relativize(p)));
            }

            System.out.println("\nExecution Completed Successfully.");

        } catch (IOException | IllegalStateException e) {
            System.err.println("❌ NIO.2 Architecture Error: " + e.getMessage());
        }
    }

    // Extracted method so both main() and JUnit 5 tests can run the exact same NIO.2 logic
    public static List<String> executePipeline(Path baseDir) throws IOException {
        // TODO 19.1: Initialize core components for NIO.2 Path & Files Architecture
        Path archiveDir = baseDir.resolve("archive");
        Path dataFile = baseDir.resolve("records.txt");
        Path backupFile = archiveDir.resolve("records_backup.txt");

        Files.createDirectories(baseDir);
        Files.createDirectories(archiveDir);
        System.out.println("[19.1] Initialized directory structure at: " + baseDir.toAbsolutePath().normalize());

        // TODO 19.2: Execute task logic and validate invariants
        List<String> initialRecords = List.of(
                "ID-101 | Data Structures | Active",
                "ID-102 | Operating Systems | Active",
                "ID-103 | NIO.2 File Systems | Completed"
        );

        Files.write(dataFile, initialRecords, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        Files.writeString(dataFile, "ID-104 | Distributed Systems | Pending\n",
                StandardCharsets.UTF_8, StandardOpenOption.APPEND);

        Files.copy(dataFile, backupFile, StandardCopyOption.REPLACE_EXISTING);

        if (!Files.exists(dataFile) || !Files.isRegularFile(dataFile)) {
            throw new IllegalStateException("Invariant failed: Primary data file is missing.");
        }
        if (!Files.exists(backupFile) || Files.size(dataFile) != Files.size(backupFile)) {
            throw new IllegalStateException("Invariant failed: Backup file size mismatch.");
        }

        // TODO 19.3: Return read lines for verification and output
        try (Stream<String> lines = Files.lines(dataFile, StandardCharsets.UTF_8)) {
            return lines.toList();
        }
    }
}
