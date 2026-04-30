package io.security.audit.listener;

import io.security.audit.autoconfigure.SecurityAuditProperties;
import io.security.audit.context.AuditContextExtractor;
import io.security.audit.event.SecurityAuditEvent;
import io.security.audit.event.SecurityAuditEventType;
import io.security.audit.event.SecurityAuditOutcome;
import io.security.audit.publisher.SecurityAuditPublisher;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.util.UUID;

public class AuthenticationSuccessAuditListener implements ApplicationListener<AuthenticationSuccessEvent> {

    private final SecurityAuditProperties properties;
    private final AuditContextExtractor contextExtractor;
    private final SecurityAuditPublisher publisher;

    public AuthenticationSuccessAuditListener(
            SecurityAuditProperties properties,
            AuditContextExtractor contextExtractor,
            SecurityAuditPublisher publisher) {
        this.properties = properties;
        this.contextExtractor = contextExtractor;
        this.publisher = publisher;
    }

    @Override
    public void onApplicationEvent(AuthenticationSuccessEvent event) {
        if (!properties.isEnabled()) {
            return;
        }

        Authentication authentication = event.getAuthentication();

        SecurityAuditEvent auditEvent = new SecurityAuditEvent(
            UUID.randomUUID().toString(),
            properties.getApplicationName(),
            SecurityAuditEventType.AUTHENTICATION_SUCCESS,
            SecurityAuditOutcome.SUCCESS,
            contextExtractor.getUsername(authentication).orElse(null),
            contextExtractor.getUserId(authentication).orElse(null),
            properties.isLogIpAddress() ? contextExtractor.getIpAddress().orElse(null) : null,
            properties.isLogUserAgent() ? contextExtractor.getUserAgent().orElse(null) : null,
            properties.isLogRequestUri() ? contextExtractor.getRequestUri().orElse(null) : null,
            contextExtractor.getHttpMethod().orElse(null),
            null,
            Instant.now(),
            null
        );

        publisher.publish(auditEvent);
    }
}
