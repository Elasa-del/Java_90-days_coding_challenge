package edu.haramaya.cosc3053.day23;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day23EngineTest {

    @TempDir
    Path tempWorkspace;

    @Test
    @DisplayName("Closes multiple AutoCloseable resources automatically in reverse (LIFO) order")
    void testLifoResourceClosingOrder() throws IOException {
        Path baseDir = tempWorkspace.resolve("day23_resources");

        List<String> events = Day23Engine.executeResourcePipeline(baseDir);

        assertEquals(List.of(
                "OPEN:PrimaryDB",
                "OPEN:SessionCache",
                "EXEC:PrimaryDB->SELECT * FROM students",
                "EXEC:SessionCache->PUT RESULT[SELECT * FROM students]",
                "CLOSE:SessionCache",
                "CLOSE:PrimaryDB"
        ), events);
    }

    @Test
    @DisplayName("Persists query execution results to resource_audit.log")
    void testAuditFileCreated() throws IOException {
        Path baseDir = tempWorkspace.resolve("day23_resources");

        Day23Engine.executeResourcePipeline(baseDir);

        Path auditFile = baseDir.resolve("resource_audit.log");
        assertTrue(Files.isRegularFile(auditFile));
        assertEquals(2, Files.readAllLines(auditFile).size());
    }

    @Test
    @DisplayName("Preserves primary exception and attaches close() error as suppressed exception")
    void testSuppressedExceptionHandling() {
        List<String> events = new ArrayList<>();

        IOException thrown = assertThrows(IOException.class, () ->
                Day23Engine.executeWithSuppressedFailure(events)
        );

        assertTrue(thrown.getMessage().contains("Simulated SQL execution failure"));
        assertEquals(1, thrown.getSuppressed().length);
        assertTrue(thrown.getSuppressed()[0].getMessage().contains("Cleanup error while closing FaultyDB"));
        assertTrue(events.contains("CLOSE:FaultyDB"));
    }
}
