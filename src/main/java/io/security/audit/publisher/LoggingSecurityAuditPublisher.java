package io.security.audit.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.security.audit.event.SecurityAuditEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingSecurityAuditPublisher implements SecurityAuditPublisher {
    private static final Logger SECURITY_AUDIT_LOGGER = LoggerFactory.getLogger("SecurityAuditLogger");
    private final ObjectMapper objectMapper;

    public LoggingSecurityAuditPublisher(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(SecurityAuditEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            SECURITY_AUDIT_LOGGER.info(json);
        } catch (Exception e) {
            SECURITY_AUDIT_LOGGER.error("Failed to serialize audit event: {}", e.getMessage(), e);
        }
    }
}
