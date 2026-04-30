package io.security.audit.listener;

import io.security.audit.autoconfigure.SecurityAuditProperties;
import io.security.audit.context.AuditContextExtractor;
import io.security.audit.event.SecurityAuditEvent;
import io.security.audit.event.SecurityAuditEventType;
import io.security.audit.event.SecurityAuditOutcome;
import io.security.audit.publisher.SecurityAuditPublisher;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.util.UUID;

public class AuthenticationFailureAuditListener implements ApplicationListener<AbstractAuthenticationFailureEvent> {

    private final SecurityAuditProperties properties;
    private final AuditContextExtractor contextExtractor;
    private final SecurityAuditPublisher publisher;

    public AuthenticationFailureAuditListener(
            SecurityAuditProperties properties,
            AuditContextExtractor contextExtractor,
            SecurityAuditPublisher publisher) {
        this.properties = properties;
        this.contextExtractor = contextExtractor;
        this.publisher = publisher;
    }

    @Override
    public void onApplicationEvent(AbstractAuthenticationFailureEvent event) {
        if (!properties.isEnabled()) {
            return;
        }

        Authentication authentication = event.getAuthentication();
        String reason = event.getException() != null ? event.getException().getMessage() : null;

        SecurityAuditEvent auditEvent = new SecurityAuditEvent(
            UUID.randomUUID().toString(),
            properties.getApplicationName(),
            SecurityAuditEventType.AUTHENTICATION_FAILURE,
            SecurityAuditOutcome.FAILURE,
            contextExtractor.getUsername(authentication).orElse(null),
            contextExtractor.getUserId(authentication).orElse(null),
            properties.isLogIpAddress() ? contextExtractor.getIpAddress().orElse(null) : null,
            properties.isLogUserAgent() ? contextExtractor.getUserAgent().orElse(null) : null,
            properties.isLogRequestUri() ? contextExtractor.getRequestUri().orElse(null) : null,
            contextExtractor.getHttpMethod().orElse(null),
            reason,
            Instant.now(),
            null
        );

        publisher.publish(auditEvent);
    }
}
