package edu.haramaya.cosc3053.day21;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Day21Engine {

    public static void main(String[] args) {
        System.out.println("=== DAY 21: CHARACTER STREAMS — BUFFEREDREADER & BUFFEREDWRITER ===");

        try {
            Path baseDir = Paths.get("workspace", "day21_charstreams");
            List<String> processedLines = executeCharacterStreamPipeline(baseDir);

            System.out.println("\n--- Processed Character Stream Output ---");
            processedLines.forEach(line -> System.out.println("  > " + line));
            System.out.println("\nExecution Completed Successfully.");

        } catch (IOException | IllegalStateException e) {
            System.err.println("❌ Character Stream Error: " + e.getMessage());
        }
    }

    public static List<String> executeCharacterStreamPipeline(Path baseDir) throws IOException {
        // TODO 21.1: Initialize core components for Character Streams — BufferedReader & BufferedWriter
        Files.createDirectories(baseDir);
        Path rawLogFile = baseDir.resolve("server_raw.log");
        Path cleanReportFile = baseDir.resolve("filtered_report.txt");

        List<String> inputLines = List.of(
                "INFO: System boot sequence started",
                "WARN: Memory usage reached 75%",
                "ERROR: Database connection timeout on node-2",
                "INFO: Health check passed",
                "ERROR: Disk write latency exceeded threshold"
        );

        // Write UTF-8 text lines using BufferedWriter wrapping an OutputStreamWriter
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(rawLogFile.toFile()), StandardCharsets.UTF_8))) {
            for (String line : inputLines) {
                writer.write(line);
                writer.newLine(); // Platform-independent line separator
            }
            writer.flush();
        }

        // TODO 21.2: Execute task logic (line-by-line filtering & transformation) and validate invariants
        List<String> errorLines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(rawLogFile.toFile()), StandardCharsets.UTF_8));
             BufferedWriter reportWriter = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(cleanReportFile.toFile()), StandardCharsets.UTF_8))) {

            String currentLine;
            int lineNumber = 0;

            while ((currentLine = reader.readLine()) != null) {
                lineNumber++;
                if (currentLine.startsWith("ERROR:")) {
                    String formatted = String.format("[Line %d] %s", lineNumber, currentLine.toUpperCase());
                    errorLines.add(formatted);
                    reportWriter.write(formatted);
                    reportWriter.newLine();
                }
            }
            reportWriter.flush();
        }

        // Validate invariants
        if (!Files.exists(rawLogFile) || !Files.exists(cleanReportFile)) {
            throw new IllegalStateException("Invariant failed: Expected text files were not created.");
        }
        if (errorLines.size() != 2) {
            throw new IllegalStateException("Invariant failed: Expected 2 ERROR entries, found " + errorLines.size());
        }

        // TODO 21.3: Output confirmation results
        System.out.println("[21.1] Raw log written via BufferedWriter: " + rawLogFile.toAbsolutePath().normalize());
        System.out.println("[21.2] Filtered report validated (" + errorLines.size() + " critical entries extracted).");

        return errorLines;
    }
}
