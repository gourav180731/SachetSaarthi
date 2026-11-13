package in.sachetsaarthi.knowledge.extraction;

import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * PDF text extraction using Apache PDFBox.
 *
 * <p>Extracts text per page, preserving page references. Detects empty/image-only PDFs
 * (those with no extractable text). Does not perform OCR — image-only PDFs are marked
 * as requiring OCR or manual processing.</p>
 */
@Component
public class PdfTextExtractor implements TextExtractor {

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    @Override
    public KnowledgeExtraction extract(byte[] bytes, String filename, String contentType) {
        UUID versionId = UUID.randomUUID(); // placeholder; replaced by caller with actual version id
        try (PDDocument document = Loader.loadPDF(bytes)) {
            int pageCount = document.getNumberOfPages();
            PDFTextStripper stripper = new PDFTextStripper();
            StringBuilder sb = new StringBuilder();
            for (int p = 1; p <= pageCount; p++) {
                stripper.setStartPage(p);
                stripper.setEndPage(p);
                String pageText = stripper.getText(document);
                if (pageText != null && !pageText.isBlank()) {
                    sb.append("--- Page ").append(p).append(" ---\n");
                    sb.append(pageText.trim()).append("\n");
                }
            }
            String extracted = sb.toString().trim();
            if (extracted.isEmpty()) {
                return new KnowledgeExtraction(versionId, versionId, "Apache PDFBox",
                        ProcessingStatus.FAILED, "", "", pageCount, null,
                        "No extractable text found. The PDF may be image-only (OCR required) or empty.");
            }
            String normalized = normalize(extracted);
            String checksum = sha256(normalized);
            return new KnowledgeExtraction(versionId, versionId, "Apache PDFBox",
                    ProcessingStatus.EXTRACTED, extracted, normalized, pageCount, checksum, null);
        } catch (IOException e) {
            return new KnowledgeExtraction(versionId, versionId, "Apache PDFBox",
                    ProcessingStatus.FAILED, null, null, null, null,
                    "PDF extraction failed: " + e.getMessage());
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
