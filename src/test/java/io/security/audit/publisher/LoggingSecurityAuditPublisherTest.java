package io.security.audit.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.security.audit.event.SecurityAuditEvent;
import io.security.audit.event.SecurityAuditEventType;
import io.security.audit.event.SecurityAuditOutcome;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatCode;

class LoggingSecurityAuditPublisherTest {

    @Test
    void publishDoesNotThrowExceptionForValidSecurityAuditEvent() {
        ObjectMapper objectMapper = new ObjectMapper();
        LoggingSecurityAuditPublisher publisher = new LoggingSecurityAuditPublisher(objectMapper);

        SecurityAuditEvent event = new SecurityAuditEvent(
            "test-event-id",
            "test-app",
            SecurityAuditEventType.AUTHENTICATION_SUCCESS,
            SecurityAuditOutcome.SUCCESS,
            "testuser",
            null,
            "127.0.0.1",
            "Mozilla/5.0",
            "/login",
            "POST",
            null,
            Instant.now(),
            null
        );

        assertThatCode(() -> publisher.publish(event)).doesNotThrowAnyException();
    }
}
