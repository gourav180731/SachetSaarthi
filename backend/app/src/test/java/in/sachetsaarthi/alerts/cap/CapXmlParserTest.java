package in.sachetsaarthi.alerts.cap;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests for {@link CapXmlParser} using representative CAP 1.2 XML.
 */
class CapXmlParserTest {

    private final CapXmlParser parser = new CapXmlParser();

    private static final String VALID_CAP = """
            <?xml version="1.0" encoding="UTF-8"?>
            <alert xmlns="urn:oasis:names:tc:emergency:cap:1.2">
              <identifier>FLOOD-2026-001</identifier>
              <sender>test-sender@example.gov.in</sender>
              <sent>2026-07-01T10:00:00Z</sent>
              <status>Actual</status>
              <msgType>Alert</msgType>
              <scope>Public</scope>
              <references>sender1,ref-1,2026-07-01T09:00:00Z</references>
              <info>
                <category>Met</category>
                <event>Flood</event>
                <urgency>Immediate</urgency>
                <severity>Severe</severity>
                <certainty>Likely</certainty>
                <effective>2026-07-01T10:00:00Z</effective>
                <onset>2026-07-01T11:00:00Z</onset>
                <expires>2026-07-02T10:00:00Z</expires>
                <headline>Flood warning for district X</headline>
                <description>Heavy rainfall expected to cause flooding.</description>
                <instruction>Move to higher ground. Avoid riverbanks.</instruction>
                <language>en-IN</language>
                <area>
                  <areaDesc>District X riverbank</areaDesc>
                  <polygon>25.0,85.0 25.5,85.0 25.5,85.5 25.0,85.5 25.0,85.0</polygon>
                  <circle>25.25,85.25 10</circle>
                </area>
              </info>
            </alert>
            """;

    private CapAlert parse(String xml) {
        Document doc = SecureXmlParser.parse(xml, 1_000_000L);
        return parser.parse(doc);
    }

    @Test
    void parsesCoreFields() {
        CapAlert cap = parse(VALID_CAP);
        assertThat(cap.identifier()).isEqualTo("FLOOD-2026-001");
        assertThat(cap.sender()).isEqualTo("test-sender@example.gov.in");
        assertThat(cap.event()).isEqualTo("Flood");
        assertThat(cap.urgency()).isEqualTo("Immediate");
        assertThat(cap.severity()).isEqualTo("Severe");
        assertThat(cap.certainty()).isEqualTo("Likely");
        assertThat(cap.headline()).contains("Flood warning");
        assertThat(cap.instruction()).contains("higher ground");
        assertThat(cap.expires()).isEqualTo("2026-07-02T10:00:00Z");
        assertThat(cap.references()).hasSize(1);
    }

    @Test
    void parsesAreas() {
        CapAlert cap = parse(VALID_CAP);
        assertThat(cap.areas()).hasSize(1);
        CapAlert.CapArea area = cap.areas().get(0);
        assertThat(area.areaDesc()).contains("District X");
        assertThat(area.polygons()).hasSize(1);
        assertThat(area.circles()).hasSize(1);
    }

    @Test
    void rejectsMissingRootAlertElement() {
        String xml = "<notanalert><identifier>x</identifier></notanalert>";
        assertThatThrownBy(() -> parse(xml)).hasMessageContaining("root element");
    }

    @Test
    void rejectsMissingInfoElement() {
        String xml = "<alert><identifier>x</identifier><sender>s</sender><sent>2026-07-01T10:00:00Z</sent></alert>";
        assertThatThrownBy(() -> parse(xml)).hasMessageContaining("info");
    }

    @Test
    void rejectsMissingRequiredIdentifier() {
        String xml = "<alert><sender>s</sender><sent>2026-07-01T10:00:00Z</sent>"
                + "<info><event>Flood</event></info></alert>";
        assertThatThrownBy(() -> parse(xml)).hasMessageContaining("identifier");
    }
}
