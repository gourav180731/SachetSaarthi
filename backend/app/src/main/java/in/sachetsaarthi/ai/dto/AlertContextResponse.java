package in.sachetsaarthi.ai.dto;

import java.time.Instant;
import java.util.UUID;

public record AlertContextResponse(
        UUID alertId,
        String status,
        String event,
        String headline,
        Instant effectiveTime,
        Instant expiryTime,
        boolean expired,
        boolean cancelled
) {}