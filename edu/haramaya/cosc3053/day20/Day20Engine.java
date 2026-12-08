package edu.haramaya.cosc3053.day20;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

public class Day20Engine {

    public static void main(String[] args) {
        System.out.println("=== DAY 20: BYTE STREAMS — FILEINPUTSTREAM & FILEOUTPUTSTREAM ===");

        try {
            Path baseDir = Paths.get("workspace", "day20_bytestreams");
            String recoveredText = executeByteStreamPipeline(baseDir);

            System.out.println("\n--- Recovered Stream Payload ---");
            System.out.println("  > " + recoveredText);
            System.out.println("\nExecution Completed Successfully.");

        } catch (IOException | IllegalStateException e) {
            System.err.println("❌ Byte Stream Error: " + e.getMessage());
        }
    }

    public static String executeByteStreamPipeline(Path baseDir) throws IOException {
        // TODO 20.1: Initialize core components for Byte Streams — FileInputStream & FileOutputStream
        Files.createDirectories(baseDir);
        Path sourceFile = baseDir.resolve("binary_source.bin");
        Path copyFile = baseDir.resolve("binary_copy.bin");

        String rawPayload = "COSC3053 Day 20: Raw Byte Stream Transfer [Header: 0xCAFEBABE]";
        byte[] sourceBytes = rawPayload.getBytes(StandardCharsets.UTF_8);

        // Write raw bytes to disk using FileOutputStream (try-with-resources ensures close)
        try (FileOutputStream fos = new FileOutputStream(sourceFile.toFile())) {
            fos.write(sourceBytes);
            fos.flush();
        }

        // TODO 20.2: Execute task logic (buffered byte-chunk copy) and validate invariants
        byte[] buffer = new byte[16]; // 16-byte buffer to demonstrate chunked reading
        int bytesRead;

        try (FileInputStream fis = new FileInputStream(sourceFile.toFile());
             FileOutputStream fosCopy = new FileOutputStream(copyFile.toFile())) {

            while ((bytesRead = fis.read(buffer)) != -1) {
                // Write ONLY the valid bytes read (0 to bytesRead), never trailing stale buffer bytes
                fosCopy.write(buffer, 0, bytesRead);
            }
            fosCopy.flush();
        }

        // Read copied file back into memory to verify byte-for-byte integrity
        byte[] copiedBytes;
        try (FileInputStream verifyIn = new FileInputStream(copyFile.toFile());
             ByteArrayOutputStream memoryOut = new ByteArrayOutputStream()) {

            while ((bytesRead = verifyIn.read(buffer)) != -1) {
                memoryOut.write(buffer, 0, bytesRead);
            }
            copiedBytes = memoryOut.toByteArray();
        }

        // Validate invariants: exact length and exact byte array equality
        if (!Files.exists(copyFile) || sourceBytes.length != copiedBytes.length) {
            throw new IllegalStateException("Invariant failed: Byte length mismatch between source and copy.");
        }
        if (!Arrays.equals(sourceBytes, copiedBytes)) {
            throw new IllegalStateException("Invariant failed: Copied bytes are corrupted.");
        }

        // TODO 20.3: Output confirmation results
        System.out.println("[20.1] Source binary written: " + sourceFile.toAbsolutePath().normalize());
        System.out.println("[20.2] Chunked byte copy verified (" + copiedBytes.length + " bytes exact match).");

        return new String(copiedBytes, StandardCharsets.UTF_8);
    }
}

