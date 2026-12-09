package edu.haramaya.cosc3053.day22;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

public class Day22Engine {

    // Domain model implementing Serializable with transient sensitive/runtime fields
    public static class UserSession implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private final String sessionId;
        private final String username;
        private final String role;

        // Transient fields are skipped during serialization (restored as null / 0)
        private final transient String sessionSecretToken;
        private final transient int localCacheHits;

        public UserSession(String sessionId, String username, String role,
                           String sessionSecretToken, int localCacheHits) {
            this.sessionId = sessionId;
            this.username = username;
            this.role = role;
            this.sessionSecretToken = sessionSecretToken;
            this.localCacheHits = localCacheHits;
        }

        public String getSessionId() { return sessionId; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public String getSessionSecretToken() { return sessionSecretToken; }
        public int getLocalCacheHits() { return localCacheHits; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof UserSession that)) return false;
            return Objects.equals(sessionId, that.sessionId) &&
                    Objects.equals(username, that.username) &&
                    Objects.equals(role, that.role);
        }

        @Override
        public int hashCode() {
            return Objects.hash(sessionId, username, role);
        }

        @Override
        public String toString() {
            return String.format(
                    "UserSession[id=%s, user=%s, role=%s, token=%s, cacheHits=%d]",
                    sessionId, username, role, sessionSecretToken, localCacheHits
            );
        }
    }

    public static void main(String[] args) {
        System.out.println("=== DAY 22: OBJECT SERIALIZATION & TRANSIENCE ===");

        try {
            Path baseDir = Paths.get("workspace", "day22_serialization");
            UserSession restored = executeSerializationPipeline(baseDir);

            System.out.println("\n--- Deserialized Object State ---");
            System.out.println("  > " + restored);
            System.out.println("\nExecution Completed Successfully.");

        } catch (IOException | ClassNotFoundException | IllegalStateException e) {
            System.err.println("❌ Serialization Error: " + e.getMessage());
        }
    }

    public static UserSession executeSerializationPipeline(Path baseDir)
            throws IOException, ClassNotFoundException {

        // TODO 22.1: Initialize core components for Object Serialization & Transience
        Files.createDirectories(baseDir);
        Path serializedFile = baseDir.resolve("user_session.ser");

        UserSession originalSession = new UserSession(
                "SES-9042",
                "abebe_cs",
                "ADMIN",
                "SECRET_TOKEN_XYZ_999",
                42
        );

        // TODO 22.2: Execute task logic (Serialize -> Deserialize) and validate invariants
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(serializedFile.toFile()))) {
            oos.writeObject(originalSession);
            oos.flush();
        }

        UserSession deserializedSession;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(serializedFile.toFile()))) {
            deserializedSession = (UserSession) ois.readObject();
        }

        // Validate serialization and transience invariants
        if (!Files.exists(serializedFile) || Files.size(serializedFile) == 0) {
            throw new IllegalStateException("Invariant failed: Serialized .ser file is missing or empty.");
        }
        if (!originalSession.equals(deserializedSession)) {
            throw new IllegalStateException("Invariant failed: Non-transient fields were not preserved.");
        }
        if (deserializedSession.getSessionSecretToken() != null || deserializedSession.getLocalCacheHits() != 0) {
            throw new IllegalStateException("Invariant failed: Transient fields were not reset to default values.");
        }

        // TODO 22.3: Output confirmation results
        System.out.println("[22.1] Serialized object to: " + serializedFile.toAbsolutePath().normalize());
        System.out.println("[22.2] Verified persistent fields match and transient fields reset (token=null, cacheHits=0).");

        return deserializedSession;
    }
}
