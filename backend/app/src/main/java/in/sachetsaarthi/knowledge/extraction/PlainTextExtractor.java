package in.sachetsaarthi.knowledge.extraction;

import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Plain text (TXT) extraction.
 *
 * <p>Reads bytes as UTF-8 (with BOM handling). Page numbers are not applicable.</p>
 */
@Component
public class PlainTextExtractor implements TextExtractor {

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    @Override
    public KnowledgeExtraction extract(byte[] bytes, String filename, String contentType) {
        UUID versionId = UUID.randomUUID();
        try {
            String text = new String(bytes, StandardCharsets.UTF_8);
            // Strip BOM if present.
            if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
                text = text.substring(1);
            }
            String trimmed = text.trim();
            if (trimmed.isEmpty()) {
                return new KnowledgeExtraction(versionId, versionId, "PlainText",
                        ProcessingStatus.FAILED, "", "", 1, null, "Empty text file.");
            }
            String normalized = normalize(trimmed);
            String checksum = sha256(normalized);
            return new KnowledgeExtraction(versionId, versionId, "PlainText",
                    ProcessingStatus.EXTRACTED, trimmed, normalized, 1, checksum, null);
        } catch (Exception e) {
            return new KnowledgeExtraction(versionId, versionId, "PlainText",
                    ProcessingStatus.FAILED, null, null, null, null,
                    "Text extraction failed: " + e.getMessage());
        }
    }

    private String normalize(String text) {
        return WHITESPACE.matcher(text).replaceAll(" ").trim();
    }

    private String sha256(String text) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            return null;
        }
    }
}
