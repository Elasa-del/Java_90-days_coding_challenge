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
            // TODO 19.1: Initialize core components for NIO.2 Path & Files Architecture
            Path baseDir = Paths.get("workspace", "day19_nio2");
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

            // Write initial lines (creates or overwrites cleanly)
            Files.write(dataFile, initialRecords, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Append a new record without overwriting existing content
            Files.writeString(dataFile, "ID-104 | Distributed Systems | Pending\n",
                    StandardCharsets.UTF_8, StandardOpenOption.APPEND);

            // Copy file to archive directory
            Files.copy(dataFile, backupFile, StandardCopyOption.REPLACE_EXISTING);

            // Validate NIO.2 invariants
            if (!Files.exists(dataFile) || !Files.isRegularFile(dataFile)) {
                throw new IllegalStateException("Invariant failed: Primary data file is missing.");
            }
            if (!Files.exists(backupFile) || Files.size(dataFile) != Files.size(backupFile)) {
                throw new IllegalStateException("Invariant failed: Backup file size mismatch.");
            }
            System.out.println("[19.2] File I/O executed and size/existence invariants validated (" + Files.size(dataFile) + " bytes).");

            // TODO 19.3: Output confirmation results
            System.out.println("\n--- File Contents (Stream API via Files.lines) ---");
            try (Stream<String> lines = Files.lines(dataFile, StandardCharsets.UTF_8)) {
                lines.forEach(line -> System.out.println("  > " + line));
            }

            System.out.println("\n--- Directory Tree Walk (Files.walk) ---");
            try (Stream<Path> tree = Files.walk(baseDir)) {
                tree.forEach(p -> System.out.println("  - " + baseDir.relativize(p)));
            }

            System.out.println("\nExecution Completed Successfully.");

        } catch (IOException | IllegalStateException e) {
            System.err.println("❌ NIO.2 Architecture Error: " + e.getMessage());
        }
    }
}
