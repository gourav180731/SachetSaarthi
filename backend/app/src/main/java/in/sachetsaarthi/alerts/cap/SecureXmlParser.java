package in.sachetsaarthi.alerts.cap;

import in.sachetsaarthi.common.error.IntegrationException;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Hardened XML parser for CAP ingestion.
 *
 * <p><strong>SECURITY:</strong> Disallows DTDs, external general/parameter entities, and
 * external schema access to prevent XXE and XML-bomb attacks (see docs/security/SECURITY.md
 * and docs/alerts/CAP_INTEGRATION.md). This class is the only approved way to parse CAP XML.</p>
 */
public final class SecureXmlParser {

    private SecureXmlParser() {
    }

    /**
     * Parses XML into a DOM Document using a hardened configuration.
     *
     * @param xmlBytes   raw XML bytes
     * @param maxBytes   maximum permitted payload size (resource-exhaustion guard)
     * @return parsed DOM document
     * @throws IntegrationException if the payload is too large or XML is malformed/unsafe
     */
    public static Document parse(byte[] xmlBytes, long maxBytes) {
        if (xmlBytes == null || xmlBytes.length == 0) {
            throw new IntegrationException("CAP XML payload is empty");
        }
        if (xmlBytes.length > maxBytes) {
            throw new IntegrationException("CAP XML payload exceeds maximum allowed size of "
                    + maxBytes + " bytes");
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        // --- XXE / XML-security hardening ---
        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        } catch (ParserConfigurationException e) {
            throw new IntegrationException("Failed to configure secure XML parser", e);
        }
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        try {
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        } catch (IllegalArgumentException e) {
            // Attribute not supported by this implementation; the feature flags above already
            // disable external access. Continue rather than fail the request.
        }

        try {
            DocumentBuilder builder = factory.newDocumentBuilder();
            // Prevent network access via custom entity resolver.
            builder.setEntityResolver((publicId, systemId) -> {
                throw new SAXException("External entities are not permitted in CAP XML");
            });
            builder.setErrorHandler(null);
            return builder.parse(new ByteArrayInputStream(xmlBytes));
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new IntegrationException("Invalid or unsafe CAP XML: " + e.getMessage(), e);
        }
    }

    /**
     * Convenience overload that treats the input as UTF-8 text.
     */
    public static Document parse(String xml, long maxBytes) {
        if (xml == null) {
            throw new IntegrationException("CAP XML payload is null");
        }
        return parse(xml.getBytes(StandardCharsets.UTF_8), maxBytes);
    }
}
