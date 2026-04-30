package io.security.audit.event;

import java.time.Instant;
import java.util.Map;

public record SecurityAuditEvent(
    String eventId,
    String applicationName,
    SecurityAuditEventType eventType,
    SecurityAuditOutcome outcome,
    String username,
    String userId,
    String ipAddress,
    String userAgent,
    String requestUri,
    String httpMethod,
    String reason,
    Instant timestamp,
    Map<String, Object> metadata
) {
}
