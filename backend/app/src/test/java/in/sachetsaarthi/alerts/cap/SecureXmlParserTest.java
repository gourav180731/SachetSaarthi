package in.sachetsaarthi.alerts.cap;

import in.sachetsaarthi.common.error.IntegrationException;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Security and correctness tests for {@link SecureXmlParser}.
 * Verifies XXE and XML-bomb prevention (docs/security/SECURITY.md).
 */
class SecureXmlParserTest {

    private static final long MAX = 1_000_000L;

    @Test
    void parsesValidXml() {
        String xml = "<alert><identifier>abc</identifier></alert>";
        Document doc = SecureXmlParser.parse(xml, MAX);
        assertThat(doc.getDocumentElement().getTagName()).isEqualTo("alert");
    }

    @Test
    void rejectsDoctypeDeclaration_XXE() {
        String xxe = "<?xml version=\"1.0\"?>"
                + "<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]>"
                + "<alert><identifier>&xxe;</identifier></alert>";
        assertThatThrownBy(() -> SecureXmlParser.parse(xxe, MAX))
                .isInstanceOf(IntegrationException.class);
    }

    @Test
    void rejectsExternalEntityViaResolver() {
        String xxe = "<?xml version=\"1.0\"?>"
                + "<!DOCTYPE foo SYSTEM \"file:///etc/hostname\">"
                + "<alert><identifier>abc</identifier></alert>";
        assertThatThrownBy(() -> SecureXmlParser.parse(xxe, MAX))
                .isInstanceOf(IntegrationException.class);
    }

    @Test
    void rejectsOversizedPayload() {
        byte[] big = new byte[2048];
        java.util.Arrays.fill(big, (byte) 'a');
        assertThatThrownBy(() -> SecureXmlParser.parse(big, 1024L))
                .isInstanceOf(IntegrationException.class)
                .hasMessageContaining("exceeds maximum");
    }

    @Test
    void rejectsEmptyPayload() {
        assertThatThrownBy(() -> SecureXmlParser.parse(new byte[0], MAX))
                .isInstanceOf(IntegrationException.class);
    }

    @Test
    void rejectsMalformedXml() {
        assertThatThrownBy(() -> SecureXmlParser.parse("<alert><identifier></alert>", MAX))
                .isInstanceOf(IntegrationException.class);
    }

    @Test
    void parsesUtf8ContentIncludingDevanagari() {
        String xml = "<alert><identifier>बाढ़-अलर्ट</identifier></alert>";
        Document doc = SecureXmlParser.parse(xml.getBytes(StandardCharsets.UTF_8), MAX);
        assertThat(doc.getDocumentElement().getTextContent()).contains("बाढ़");
    }
}
