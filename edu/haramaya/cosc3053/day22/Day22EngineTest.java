package edu.haramaya.cosc3053.day22;

import edu.haramaya.cosc3053.day22.Day22Engine.UserSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class Day22EngineTest {

    @TempDir
    Path tempWorkspace;

    @Test
    @DisplayName("Creates non-empty .ser binary object file on disk")
    void testSerializedFileCreation() throws IOException, ClassNotFoundException {
        Path baseDir = tempWorkspace.resolve("day22_serialization");

        Day22Engine.executeSerializationPipeline(baseDir);

        Path serFile = baseDir.resolve("user_session.ser");
        assertTrue(Files.isRegularFile(serFile));
        assertTrue(Files.size(serFile) > 0);
    }

    @Test
    @DisplayName("Preserves non-transient fields across ObjectOutputStream and ObjectInputStream")
    void testPersistentFieldsRestored() throws IOException, ClassNotFoundException {
        Path baseDir = tempWorkspace.resolve("day22_serialization");

        UserSession restored = Day22Engine.executeSerializationPipeline(baseDir);

        assertEquals("SES-9042", restored.getSessionId());
        assertEquals("abebe_cs", restored.getUsername());
        assertEquals("ADMIN", restored.getRole());
    }

    @Test
    @DisplayName("Excludes transient fields during serialization and resets them to default values")
    void testTransientFieldsReset() throws IOException, ClassNotFoundException {
        Path baseDir = tempWorkspace.resolve("day22_serialization");

        UserSession restored = Day22Engine.executeSerializationPipeline(baseDir);

        assertNull(restored.getSessionSecretToken());
        assertEquals(0, restored.getLocalCacheHits());
    }
}
