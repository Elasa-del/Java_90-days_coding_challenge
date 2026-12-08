package edu.haramaya.cosc3053.day19;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day19EngineTest {

    @TempDir
    Path tempWorkspace;

    @Test
    @DisplayName("Creates directory structure, primary file, and backup copy accurately")
    void testDirectoryAndFileCreation() throws IOException {
        Path baseDir = tempWorkspace.resolve("day19_nio2");

        Day19Engine.executePipeline(baseDir);

        Path dataFile = baseDir.resolve("records.txt");
        Path backupFile = baseDir.resolve("archive").resolve("records_backup.txt");

        assertTrue(Files.isDirectory(baseDir));
        assertTrue(Files.isDirectory(baseDir.resolve("archive")));
        assertTrue(Files.isRegularFile(dataFile));
        assertTrue(Files.isRegularFile(backupFile));
        assertEquals(Files.size(dataFile), Files.size(backupFile));
    }

    @Test
    @DisplayName("Writes initial 3 records and appends the 4th record in order")
    void testRecordWritingAndAppending() throws IOException {
        Path baseDir = tempWorkspace.resolve("day19_nio2");

        List<String> lines = Day19Engine.executePipeline(baseDir);

        assertEquals(4, lines.size());
        assertEquals("ID-101 | Data Structures | Active", lines.get(0));
        assertEquals("ID-104 | Distributed Systems | Pending", lines.get(3));
    }
}
