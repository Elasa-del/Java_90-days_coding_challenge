package edu.haramaya.cosc3053.day21;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day21EngineTest {

    @TempDir
    Path tempWorkspace;

    @Test
    @DisplayName("Creates both raw log and filtered report files via BufferedWriter")
    void testCharacterStreamFilesCreated() throws IOException {
        Path baseDir = tempWorkspace.resolve("day21_charstreams");

        Day21Engine.executeCharacterStreamPipeline(baseDir);

        Path rawLog = baseDir.resolve("server_raw.log");
        Path report = baseDir.resolve("filtered_report.txt");

        assertTrue(Files.isRegularFile(rawLog));
        assertTrue(Files.isRegularFile(report));
        assertEquals(5, Files.readAllLines(rawLog, StandardCharsets.UTF_8).size());
    }

    @Test
    @DisplayName("BufferedReader extracts and formats only ERROR lines accurately")
    void testErrorLineFilteringAndFormatting() throws IOException {
        Path baseDir = tempWorkspace.resolve("day21_charstreams");

        List<String> results = Day21Engine.executeCharacterStreamPipeline(baseDir);

        assertEquals(2, results.size());
        assertEquals("[Line 3] ERROR: DATABASE CONNECTION TIMEOUT ON NODE-2", results.get(0));
        assertEquals("[Line 5] ERROR: DISK WRITE LATENCY EXCEEDED THRESHOLD", results.get(1));
    }

    @Test
    @DisplayName("Filtered report file on disk matches returned list contents")
    void testPersistedReportMatchesReturnedLines() throws IOException {
        Path baseDir = tempWorkspace.resolve("day21_charstreams");

        List<String> returned = Day21Engine.executeCharacterStreamPipeline(baseDir);
        List<String> fileLines = Files.readAllLines(baseDir.resolve("filtered_report.txt"), StandardCharsets.UTF_8);

        assertEquals(returned, fileLines);
    }
}
