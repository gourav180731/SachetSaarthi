package in.sachetsaarthi.knowledge.extraction;

import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * DOCX text extraction using Apache POI.
 *
 * <p>Extracts paragraph text (headings and body) without executing macros or embedded
 * active content. Page numbers are not reliably available in DOCX, so pageNumber is null.</p>
 */
@Component
public class DocxTextExtractor implements TextExtractor {

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    @Override
    public KnowledgeExtraction extract(byte[] bytes, String filename, String contentType) {
        UUID versionId = UUID.randomUUID();
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            StringBuilder sb = new StringBuilder();
            int paragraphCount = 0;
            for (XWPFParagraph para : document.getParagraphs()) {
                String text = para.getText();
                if (text != null && !text.isBlank()) {
                    String style = para.getStyle();
                    if (style != null && style.toLowerCase().contains("heading")) {
                        sb.append("--- Heading: ").append(text.trim()).append(" ---\n");
                    } else {
                        sb.append(text.trim()).append("\n");
                    }
                    paragraphCount++;
                }
            }
            String extracted = sb.toString().trim();
            if (extracted.isEmpty()) {
                return new KnowledgeExtraction(versionId, versionId, "Apache POI",
                        ProcessingStatus.FAILED, "", "", 1, null,
                        "No extractable text found in DOCX.");
            }
            String normalized = normalize(extracted);
            String checksum = sha256(normalized);
            return new KnowledgeExtraction(versionId, versionId, "Apache POI",
                    ProcessingStatus.EXTRACTED, extracted, normalized, 1, checksum, null);
        } catch (IOException e) {
            return new KnowledgeExtraction(versionId, versionId, "Apache POI",
                    ProcessingStatus.FAILED, null, null, null, null,
                    "DOCX extraction failed: " + e.getMessage());
        }
    }

    private String normalize(String text) {
        return WHITESPACE.matcher(text).replaceAll(" ").trim();
    }

    private String sha256(String text) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            return null;
        }
    }
}
