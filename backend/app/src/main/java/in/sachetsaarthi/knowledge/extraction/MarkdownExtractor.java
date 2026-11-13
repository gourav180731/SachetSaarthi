package in.sachetsaarthi.knowledge.extraction;

import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Markdown text extraction. Reads as UTF-8 and preserves markdown structure as-is.
 */
@Component
public class MarkdownExtractor implements TextExtractor {

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    @Override
    public KnowledgeExtraction extract(byte[] bytes, String filename, String contentType) {
        UUID versionId = UUID.randomUUID();
        try {
            String text = new String(bytes, StandardCharsets.UTF_8);
            if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
                text = text.substring(1);
            }
            String trimmed = text.trim();
            if (trimmed.isEmpty()) {
                return new KnowledgeExtraction(versionId, versionId, "Markdown",
                        ProcessingStatus.FAILED, "", "", 1, null, "Empty markdown file.");
            }
            String normalized = normalize(trimmed);
            String checksum = sha256(normalized);
            return new KnowledgeExtraction(versionId, versionId, "Markdown",
                    ProcessingStatus.EXTRACTED, trimmed, normalized, 1, checksum, null);
        } catch (Exception e) {
            return new KnowledgeExtraction(versionId, versionId, "Markdown",
                    ProcessingStatus.FAILED, null, null, null, null,
                    "Markdown extraction failed: " + e.getMessage());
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
