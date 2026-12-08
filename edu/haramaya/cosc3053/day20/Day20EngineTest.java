package edu.haramaya.cosc3053.day20;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class Day20EngineTest {

    @TempDir
    Path tempWorkspace;

    @Test
    @DisplayName("Creates binary source and copy files with identical byte sizes")
    void testByteStreamFilesCreatedWithMatchingSize() throws IOException {
        Path baseDir = tempWorkspace.resolve("day20_bytestreams");

        Day20Engine.executeByteStreamPipeline(baseDir);

        Path sourceFile = baseDir.resolve("binary_source.bin");
        Path copyFile = baseDir.resolve("binary_copy.bin");

        assertTrue(Files.isRegularFile(sourceFile));
        assertTrue(Files.isRegularFile(copyFile));
        assertEquals(Files.size(sourceFile), Files.size(copyFile));
    }

    @Test
    @DisplayName("Chunked FileInputStream & FileOutputStream preserves exact payload content")
    void testByteStreamPayloadIntegrity() throws IOException {
        Path baseDir = tempWorkspace.resolve("day20_bytestreams");

        String result = Day20Engine.executeByteStreamPipeline(baseDir);

        assertEquals("COSC3053 Day 20: Raw Byte Stream Transfer [Header: 0xCAFEBABE]", result);
    }

    @Test
    @DisplayName("Source and copied binary files have identical byte-for-byte contents")
    void testByteArrayEquality() throws IOException {
        Path baseDir = tempWorkspace.resolve("day20_bytestreams");

        Day20Engine.executeByteStreamPipeline(baseDir);

        byte[] sourceBytes = Files.readAllBytes(baseDir.resolve("binary_source.bin"));
        byte[] copyBytes = Files.readAllBytes(baseDir.resolve("binary_copy.bin"));

        assertArrayEquals(sourceBytes, copyBytes);
    }
}

