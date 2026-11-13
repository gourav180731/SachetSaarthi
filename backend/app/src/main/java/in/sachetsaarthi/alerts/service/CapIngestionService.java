package in.sachetsaarthi.alerts.service;

import in.sachetsaarthi.alerts.cap.CapAlert;
import in.sachetsaarthi.alerts.cap.CapXmlParser;
import in.sachetsaarthi.alerts.cap.SecureXmlParser;
import in.sachetsaarthi.alerts.domain.Alert;
import in.sachetsaarthi.alerts.domain.AlertArea;
import in.sachetsaarthi.alerts.domain.AlertSourceType;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.MessageType;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import in.sachetsaarthi.alerts.geo.GeoJsonUtil;
import in.sachetsaarthi.alerts.repository.AlertRepository;
import in.sachetsaarthi.common.error.IntegrationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Ingests CAP 1.2 XML: secure parse → validation → normalization → persistence, with
 * message-type handling for Alert / Update / Cancel and CAP references.
 *
 * <p>The raw XML is preserved verbatim in the alert's original payload, keeping the
 * distinction between original CAP data and internal normalized data (never silently
 * discard CAP information). See docs/alerts/CAP_INTEGRATION.md.</p>
 */
@Service
public class CapIngestionService {

    private static final String CAP_SOURCE_CODE = "cap-xml-adapter";

    private final CapXmlParser capXmlParser;
    private final AlertService alertService;
    private final AlertRepository alertRepository;
    private final long maxCapXmlBytes;

    public CapIngestionService(CapXmlParser capXmlParser,
                               AlertService alertService,
                               AlertRepository alertRepository,
                               @Value("${sachetsaarthi.alerts.max-cap-xml-bytes:2097152}") long maxCapXmlBytes) {
        this.capXmlParser = capXmlParser;
        this.alertService = alertService;
        this.alertRepository = alertRepository;
        this.maxCapXmlBytes = maxCapXmlBytes;
    }

    /**
     * Parses and ingests CAP XML into a normalized alert, dispatching on CAP msgType.
     *
     * @param xmlBytes raw CAP XML
     * @param actor    identity performing the ingestion (for audit)
     * @return the normalized alert (duplicate flag indicates replay of a plain Alert)
     * @throws IntegrationException if the XML is invalid, unsafe, or fails CAP validation
     */
    @Transactional
    public NormalizationResult ingest(byte[] xmlBytes, String actor) {
        Document document = SecureXmlParser.parse(xmlBytes, maxCapXmlBytes);
        CapAlert cap = capXmlParser.parse(document);
        validateRequired(cap);

        MessageType msgType = mapEnum(cap.msgType(), MessageType.class, MessageType.ALERT);
        String rawXml = new String(xmlBytes, StandardCharsets.UTF_8);

        return switch (msgType) {
            case CANCEL -> handleCancel(cap, rawXml, actor);
            case UPDATE -> handleUpdate(cap, rawXml, actor);
            case ALERT -> handleAlert(cap, rawXml, actor);
            default -> throw new IntegrationException(
                    "Unsupported CAP msgType for ingestion: " + cap.msgType());
        };
    }

    /** A plain Alert: create a new normalized alert, rejecting exact duplicates. */
    private NormalizationResult handleAlert(CapAlert cap, String rawXml, String actor) {
        if (alertRepository.existsByIdentifierAndSender(cap.identifier(), cap.sender())) {
            throw new IntegrationException("Duplicate CAP alert rejected: identifier '"
                    + cap.identifier() + "' from sender '" + cap.sender() + "' already exists");
        }
        Alert alert = toNormalized(cap, MessageType.ALERT);
        alert.setOriginalPayload(rawXml);
        NormalizationResult result = alertService.saveNormalized(alert, actor);
        if (result.duplicate()) {
            throw new IntegrationException("Duplicate CAP alert rejected: identifier '"
                    + cap.identifier() + "' from sender '" + cap.sender() + "'");
        }
        return result;
    }

    /**
     * A CAP Update: apply changes to the referenced original alert when a reference resolves;
     * otherwise create a new alert (to avoid losing information) marked as an UPDATE.
     */
    private NormalizationResult handleUpdate(CapAlert cap, String rawXml, String actor) {
        Optional<Alert> referenced = resolveReference(cap.references());
        if (referenced.isPresent()) {
            Alert original = referenced.get();
            Alert updated = applyUpdateToExisting(original, cap, rawXml);
            Alert saved = alertRepository.saveAndFlush(updated);
            alertService.writeAreaGeometry(saved);
            return new NormalizationResult(saved, false);
        }
        // No resolvable reference: create a new alert with UPDATE message type.
        Alert alert = toNormalized(cap, MessageType.UPDATE);
        alert.setOriginalPayload(rawXml);
        Alert saved = alertRepository.saveAndFlush(alert);
        alertService.writeAreaGeometry(saved);
        return new NormalizationResult(saved, false);
    }

    /**
     * A CAP Cancel: cancel the referenced original alert when a reference resolves;
     * otherwise record a new alert marked CANCEL and CANCELLED status for traceability.
     */
    private NormalizationResult handleCancel(CapAlert cap, String rawXml, String actor) {
        Optional<Alert> referenced = resolveReference(cap.references());
        if (referenced.isPresent()) {
            Alert original = referenced.get();
            original.setOriginalPayload(rawXml);
            original.touch();
            alertService.cancelAlert(original.getId(),
                    "Cancelled by CAP cancel message (identifier " + cap.identifier() + ")", actor);
            Alert cancelled = alertRepository.findById(original.getId()).orElseThrow();
            return new NormalizationResult(cancelled, false);
        }
        Alert alert = toNormalized(cap, MessageType.CANCEL);
        alert.setStatus(AlertStatus.CANCELLED);
        alert.setOriginalPayload(rawXml);
        Alert saved = alertRepository.saveAndFlush(alert);
        return new NormalizationResult(saved, false);
    }

    /**
     * Resolves the first CAP reference of the form "sender,identifier,sent" to an existing alert.
     * The alert must match the referenced sender and identifier.
     */
    private Optional<Alert> resolveReference(List<String> references) {
        if (references == null || references.isEmpty()) {
            return Optional.empty();
        }
        for (String reference : references) {
            String[] parts = reference.split(",");
            if (parts.length < 2) {
                continue;
            }
            String refSender = parts[0].trim();
            String refIdentifier = parts[1].trim();
            Optional<Alert> match = alertRepository.findByIdentifierAndSender(refIdentifier, refSender);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    private Alert applyUpdateToExisting(Alert original, CapAlert cap, String rawXml) {
        original.setHeadline(cap.headline());
        original.setDescription(cap.description() != null ? cap.description() : original.getDescription());
        if (cap.instruction() != null) {
            original.setInstruction(cap.instruction());
        }
        original.setSeverity(mapEnum(cap.severity(), Severity.class, original.getSeverity()));
        original.setUrgency(mapEnum(cap.urgency(), Urgency.class, original.getUrgency()));
        original.setCertainty(mapEnum(cap.certainty(), Certainty.class, original.getCertainty()));
        original.setEffectiveTime(parseInstant(cap.effective(), "effective"));
        if (cap.onset() != null && !cap.onset().isBlank()) {
            original.setOnsetTime(parseInstant(cap.onset(), "onset"));
        }
        original.setExpiryTime(parseInstant(cap.expires(), "expires"));
        original.setMessageType(MessageType.UPDATE);
        original.setOriginalPayload(rawXml);
        original.touch();
        return original;
    }

    private void validateRequired(CapAlert cap) {
        require(cap.identifier(), "identifier");
        require(cap.sender(), "sender");
        require(cap.event(), "event");
        require(cap.headline(), "headline");
        if (cap.expires() == null || cap.expires().isBlank()) {
            throw new IntegrationException("CAP XML missing required field: expires");
        }
        parseInstant(cap.sent(), "sent");
        parseInstant(cap.effective(), "effective");
        parseInstant(cap.expires(), "expires");
        if (cap.onset() != null && !cap.onset().isBlank()) {
            parseInstant(cap.onset(), "onset");
        }
        if (cap.msgType() != null && !cap.msgType().isBlank()) {
            MessageType mt = mapEnum(cap.msgType(), MessageType.class, null);
            if (mt == null) {
                throw new IntegrationException("CAP msgType is not recognised: " + cap.msgType());
            }
        }
    }

    private void require(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IntegrationException("CAP XML missing required field: " + name);
        }
    }

    private Alert toNormalized(CapAlert cap, MessageType messageType) {
        Urgency urgency = mapEnum(cap.urgency(), Urgency.class, Urgency.UNKNOWN);
        Severity severity = mapEnum(cap.severity(), Severity.class, Severity.UNKNOWN);
        Certainty certainty = mapEnum(cap.certainty(), Certainty.class, Certainty.UNKNOWN);

        Instant effective = parseInstant(cap.effective(), "effective");
        Instant onset = (cap.onset() != null && !cap.onset().isBlank()) ? parseInstant(cap.onset(), "onset") : null;
        Instant expires = parseInstant(cap.expires(), "expires");

        if (expires.isBefore(effective)) {
            throw new IntegrationException("CAP expires must not be before effective");
        }

        Alert alert = new Alert(
                UUID.randomUUID(),
                cap.identifier(),
                cap.sender(),
                parseInstant(cap.sent(), "sent"),
                AlertStatus.DRAFT,
                messageType,
                cap.event(),
                urgency,
                severity,
                certainty,
                effective,
                expires,
                cap.headline(),
                cap.description() != null ? cap.description() : cap.headline(),
                cap.language() != null ? cap.language() : "unknown",
                AlertSourceType.CAP_XML
        );
        alert.setScope(cap.scope());
        alert.setCategory(cap.category());
        alert.setOnsetTime(onset);
        alert.setInstruction(cap.instruction());
        alert.setSourceCode(CAP_SOURCE_CODE);

        if (cap.areas() != null) {
            for (CapAlert.CapArea capArea : cap.areas()) {
                AlertArea area = new AlertArea(UUID.randomUUID());
                area.setAreaDescription(capArea.areaDesc());
                if (capArea.polygons() != null && !capArea.polygons().isEmpty()) {
                    area.setPolygonGeoJson(GeoJsonUtil.capPolygonToGeoJson(capArea.polygons().get(0)));
                }
                if (capArea.circles() != null && !capArea.circles().isEmpty()) {
                    area.setCircleGeoJson(GeoJsonUtil.capCircleToGeoJson(capArea.circles().get(0)));
                }
                alert.addArea(area);
            }
        }
        return alert;
    }

    private Instant parseInstant(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IntegrationException("CAP field '" + field + "' is required but missing");
        }
        try {
            return Instant.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new IntegrationException("CAP field '" + field + "' is not a valid ISO-8601 timestamp: " + value);
        }
    }

    private <E extends Enum<E>> E mapEnum(String value, Class<E> type, E fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            if (fallback == null) {
                throw new IntegrationException("Unrecognised value '" + value + "' for " + type.getSimpleName());
            }
            return fallback;
        }
    }
}

