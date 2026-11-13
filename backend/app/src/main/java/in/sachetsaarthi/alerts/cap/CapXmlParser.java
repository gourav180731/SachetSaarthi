package in.sachetsaarthi.alerts.cap;

import in.sachetsaarthi.common.error.IntegrationException;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses hardening-validated CAP 1.2 XML into a {@link CapAlert}.
 *
 * <p>The raw XML must first be parsed by {@link SecureXmlParser}. This component only
 * reads fields from an already-secure DOM document.</p>
 */
@Component
public class CapXmlParser {

    /**
     * Extracts a {@link CapAlert} from a CAP 1.2 DOM document.
     *
     * @param document secure DOM document rooted at {@code <alert>}
     * @return parsed CAP alert
     * @throws IntegrationException if required structure is missing
     */
    public CapAlert parse(Document document) {
        Element root = document.getDocumentElement();
        if (root == null || !"alert".equalsIgnoreCase(localName(root))) {
            throw new IntegrationException("CAP XML root element must be <alert>");
        }

        // CAP supports multiple <info> blocks (per language). We ingest the first block
        // and preserve the full original payload for the others.
        Element info = firstChild(root, "info");
        if (info == null) {
            throw new IntegrationException("CAP XML must contain at least one <info> element");
        }

        String identifier = text(root, "identifier");
        String sender = text(root, "sender");
        String sent = text(root, "sent");
        if (identifier == null || sender == null || sent == null) {
            throw new IntegrationException("CAP XML missing required field: identifier/sender/sent");
        }

        List<String> references = splitReferences(text(root, "references"));

        return new CapAlert(
                identifier,
                sender,
                sent,
                text(root, "status"),
                text(root, "msgType"),
                text(root, "scope"),
                text(info, "category"),
                text(info, "event"),
                text(info, "urgency"),
                text(info, "severity"),
                text(info, "certainty"),
                text(info, "effective"),
                text(info, "onset"),
                text(info, "expires"),
                text(info, "headline"),
                text(info, "description"),
                text(info, "instruction"),
                text(info, "language"),
                parseAreas(info),
                references
        );
    }

    private List<CapAlert.CapArea> parseAreas(Element info) {
        List<CapAlert.CapArea> areas = new ArrayList<>();
        NodeList areaNodes = info.getElementsByTagName("area");
        for (int i = 0; i < areaNodes.getLength(); i++) {
            Node node = areaNodes.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element area = (Element) node;
            areas.add(new CapAlert.CapArea(
                    text(area, "areaDesc"),
                    allText(area, "polygon"),
                    allText(area, "circle")
            ));
        }
        return areas;
    }

    /** CAP references are space-separated "sender,identifier,sent" groups. */
    private List<String> splitReferences(String references) {
        List<String> result = new ArrayList<>();
        if (references == null || references.isBlank()) {
            return result;
        }
        for (String token : references.trim().split("\\s+")) {
            if (!token.isBlank()) {
                result.add(token);
            }
        }
        return result;
    }

    private Element firstChild(Element parent, String name) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE && name.equalsIgnoreCase(localName((Element) child))) {
                return (Element) child;
            }
        }
        return null;
    }

    private String text(Element parent, String name) {
        if (parent == null) {
            return null;
        }
        NodeList nodes = parent.getElementsByTagName(name);
        if (nodes.getLength() == 0) {
            return null;
        }
        String value = nodes.item(0).getTextContent();
        return value == null ? null : value.trim();
    }

    private List<String> allText(Element parent, String name) {
        List<String> values = new ArrayList<>();
        NodeList nodes = parent.getElementsByTagName(name);
        for (int i = 0; i < nodes.getLength(); i++) {
            String v = nodes.item(i).getTextContent();
            if (v != null && !v.isBlank()) {
                values.add(v.trim());
            }
        }
        return values;
    }

    private String localName(Element element) {
        String ln = element.getLocalName();
        return ln != null ? ln : element.getTagName();
    }
}
