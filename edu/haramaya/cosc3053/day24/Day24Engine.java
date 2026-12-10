package edu.haramaya.cosc3053.day24;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;

public class Day24Engine {

    // Immutable domain record representing a parsed CSV student row
    public record StudentGrade(String studentId, String name, String course, double score) {
        public String letterGrade() {
            if (score >= 85.0) return "A";
            if (score >= 75.0) return "B";
            if (score >= 65.0) return "C";
            if (score >= 50.0) return "D";
            return "F";
        }

        public String toCsvRow() {
            return String.format("%s,%s,%s,%.1f,%s", studentId, name, course, score, letterGrade());
        }
    }

    public static void main(String[] args) {
        System.out.println("=== DAY 24: FILE I/O SYNTHESIS — STREAMING CSV PROCESSOR ENGINE ===");

        try {
            Path baseDir = Paths.get("workspace", "day24_csv_synthesis");
            List<StudentGrade> processedRecords = executeCsvPipeline(baseDir);

            System.out.println("\n--- Processed Passing Records (Streamed CSV Output) ---");
            processedRecords.forEach(r -> System.out.println("  > " + r.toCsvRow()));
            System.out.println("\nExecution Completed Successfully.");

        } catch (IOException | IllegalStateException e) {
            System.err.println("❌ CSV Engine Error: " + e.getMessage());
        }
    }

    public static List<StudentGrade> executeCsvPipeline(Path baseDir) throws IOException {
        // TODO 24.1: Initialize core components for File I/O Synthesis — Streaming CSV Processor Engine
        Files.createDirectories(baseDir);
        Path inputCsv = baseDir.resolve("raw_grades.csv");
        Path outputCsv = baseDir.resolve("passing_honors_report.csv");

        List<String> rawCsvData = List.of(
                "student_id,name,course,score",
                "HU-1001,Abebe Kebede,COSC3053,88.5",
                "HU-1002,Tigist Alemu,COSC3053,92.0",
                "HU-1003,Dawit Tadesse,COSC3053,45.0",
                "INVALID_CORRUPT_ROW_SKIP_ME",
                "HU-1004,Hanna Bekele,COSC3053,79.0",
                "HU-1005,Yohannes Girma,COSC3053,61.5"
        );

        Files.write(
                inputCsv,
                rawCsvData,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );

        // TODO 24.2: Execute task logic (Stream CSV rows -> Parse -> Filter -> Write Output) and validate invariants
        List<StudentGrade> passingStudents;

        try (BufferedReader reader = Files.newBufferedReader(inputCsv, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(outputCsv, StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            // Write clean CSV header
            writer.write("student_id,name,course,score,letter_grade");
            writer.newLine();

            passingStudents = reader.lines()
                    .skip(1) // Skip CSV header row
                    .map(Day24Engine::parseCsvLine)
                    .filter(Objects::nonNull) // Ignore malformed rows safely
                    .filter(student -> student.score() >= 50.0) // Keep passing students only
                    .sorted((s1, s2) -> Double.compare(s2.score(), s1.score())) // Highest score first
                    .toList();

            for (StudentGrade student : passingStudents) {
                writer.write(student.toCsvRow());
                writer.newLine();
            }
            writer.flush();
        }

        // Validate synthesis invariants
        if (!Files.exists(outputCsv) || !Files.isRegularFile(outputCsv)) {
            throw new IllegalStateException("Invariant failed: Output CSV report was not generated.");
        }
        if (passingStudents.size() != 4) {
            throw new IllegalStateException("Invariant failed: Expected 4 passing records, got " + passingStudents.size());
        }

        // TODO 24.3: Output confirmation results
        System.out.println("[24.1] Raw CSV initialized at: " + inputCsv.toAbsolutePath().normalize());
        System.out.println("[24.2] Streamed, parsed, filtered, and persisted " + passingStudents.size()
                + " valid passing records to: " + outputCsv.getFileName());

        return passingStudents;
    }

    private static StudentGrade parseCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length != 4) {
            return null;
        }
        try {
            String id = parts[0].trim();
            String name = parts[1].trim();
            String course = parts[2].trim();
            double score = Double.parseDouble(parts[3].trim());
            return new StudentGrade(id, name, course, score);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
