package io.security.audit.publisher;

import io.security.audit.event.SecurityAuditEvent;

public interface SecurityAuditPublisher {
    void publish(SecurityAuditEvent event);
}
