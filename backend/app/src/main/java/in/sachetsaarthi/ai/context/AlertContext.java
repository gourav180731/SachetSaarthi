package in.sachetsaarthi.ai.context;

import java.time.Instant;
import java.util.UUID;

public record AlertContext(
        UUID alertId,
        String officialSource,
        String capIdentifier,
        String event,
        String headline,
        String description,
        String instruction,
        String severity,
        String urgency,
        String certainty,
        Instant effectiveTime,
        Instant expiryTime,
        String status,
        boolean expired,
        boolean cancelled,
        String geographicAreaSummary
) {}