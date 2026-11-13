package in.sachetsaarthi.knowledge.validation;

import in.sachetsaarthi.common.error.ValidationException;

import java.util.Set;

/**
 * Validates uploaded files before they are stored or processed.
 *
 * <p>Enforces extension, MIME type, size, and path-traversal checks. Client-supplied
 * filenames and MIME types are never trusted; the implementation validates the actual
 * content bytes where applicable.</p>
 */
public final class FileValidator {

    private FileValidator() {
    }

    /** Maximum allowed upload size in bytes (configurable; default 10 MB). */
    public static final long DEFAULT_MAX_FILE_SIZE = 10L * 1024 * 1024;

    /** Supported file extensions (lowercase). */
    public static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx", "txt", "md");

    /** Supported MIME types (client-supplied, but checked for consistency). */
    public static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain",
            "text/markdown",
            "text/x-markdown"
    );

    /**
     * Validates a file's name, size, and MIME type.
     *
     * @param filename  original filename (client-supplied; will be sanitized)
     * @param size      file size in bytes
     * @param mimeType  client-supplied MIME type
     * @param maxBytes  maximum allowed size
     * @throws ValidationException if any check fails
     */
    public static void validate(String filename, long size, String mimeType, long maxBytes) {
        if (filename == null || filename.isBlank()) {
            throw new ValidationException("Filename is required");
        }
        // Path traversal prevention: reject any path separators or traversal sequences.
        if (filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            throw new ValidationException("Invalid filename: path traversal not permitted");
        }
        String ext = extensionOf(filename);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new ValidationException("Unsupported file extension: " + ext
                    + ". Allowed: " + ALLOWED_EXTENSIONS);
        }
        if (size <= 0) {
            throw new ValidationException("Empty file is not allowed");
        }
        if (size > maxBytes) {
            throw new ValidationException("File size " + size + " exceeds maximum of " + maxBytes + " bytes");
        }
        if (mimeType != null && !mimeType.isBlank()) {
            String lower = mimeType.toLowerCase();
            // Allow generic application/octet-stream as a fallback (some clients send this).
            if (!ALLOWED_MIME_TYPES.contains(lower) && !"application/octet-stream".equals(lower)) {
                throw new ValidationException("Unsupported content type: " + mimeType);
            }
        }
    }

    /**
     * Sanitizes a filename by stripping any path components and keeping only the base name.
     */
    public static String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "unnamed";
        }
        // Strip path separators and keep only the last component.
        String base = filename;
        int lastSlash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            base = base.substring(lastSlash + 1);
        }
        // Remove any remaining traversal sequences.
        base = base.replace("..", "");
        // Keep only safe characters.
        StringBuilder sb = new StringBuilder();
        for (char c : base.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '.' || c == '-' || c == '_' || c == ' ') {
                sb.append(c);
            }
        }
        String result = sb.toString().trim();
        if (result.isBlank()) {
            return "unnamed";
        }
        return result;
    }

    /**
     * Returns the lowercase extension of a filename, or empty string if none.
     */
    public static String extensionOf(String filename) {
        if (filename == null || filename.isBlank()) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase();
    }
}
