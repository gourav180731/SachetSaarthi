package in.sachetsaarthi.knowledge.storage;

import in.sachetsaarthi.common.error.IntegrationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Local filesystem implementation of {@link DocumentStorage}.
 *
 * <p>Files are stored under a configured root directory using a generated UUID-based name.
 * The original filename is never used as the storage path (path-traversal prevention).
 * The root directory must be configured and is never exposed to clients.</p>
 */
@Component
public class LocalDocumentStorage implements DocumentStorage {

    private final Path root;

    public LocalDocumentStorage(@Value("${sachetsaarthi.knowledge.storage-root:./knowledge-storage}") String rootPath) {
        this.root = Paths.get(rootPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.root);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create knowledge storage root: " + this.root, e);
        }
    }

    @Override
    public String store(byte[] bytes, String hint) {
        if (bytes == null || bytes.length == 0) {
            throw new IntegrationException("Cannot store empty document");
        }
        String storageId = UUID.randomUUID().toString();
        Path target = root.resolve(storageId);
        try {
            Files.write(target, bytes);
        } catch (IOException e) {
            throw new IntegrationException("Failed to store document: " + e.getMessage(), e);
        }
        return storageId;
    }

    @Override
    public byte[] retrieve(String storageIdentifier) {
        if (storageIdentifier == null || storageIdentifier.isBlank()) {
            throw new IntegrationException("Storage identifier is required");
        }
        // Prevent path traversal: only allow a bare UUID-like filename.
        if (storageIdentifier.contains("/") || storageIdentifier.contains("\\") || storageIdentifier.contains("..")) {
            throw new IntegrationException("Invalid storage identifier");
        }
        Path target = root.resolve(storageIdentifier).normalize();
        if (!target.startsWith(root)) {
            throw new IntegrationException("Invalid storage path");
        }
        if (!Files.exists(target)) {
            throw new IntegrationException("Stored document not found: " + storageIdentifier);
        }
        try {
            return Files.readAllBytes(target);
        } catch (IOException e) {
            throw new IntegrationException("Failed to read stored document: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String storageIdentifier) {
        if (storageIdentifier == null || storageIdentifier.isBlank()) {
            return;
        }
        if (storageIdentifier.contains("/") || storageIdentifier.contains("\\") || storageIdentifier.contains("..")) {
            throw new IntegrationException("Invalid storage identifier");
        }
        Path target = root.resolve(storageIdentifier).normalize();
        if (!target.startsWith(root)) {
            throw new IntegrationException("Invalid storage path");
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new IntegrationException("Failed to delete stored document: " + e.getMessage(), e);
        }
    }

    /**
     * Computes SHA-256 of the given bytes.
     */
    public static String sha256(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
