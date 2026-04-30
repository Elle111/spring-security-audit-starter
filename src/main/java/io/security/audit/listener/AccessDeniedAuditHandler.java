package io.security.audit.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.security.audit.autoconfigure.SecurityAuditProperties;
import io.security.audit.context.AuditContextExtractor;
import io.security.audit.event.SecurityAuditEvent;
import io.security.audit.event.SecurityAuditEventType;
import io.security.audit.event.SecurityAuditOutcome;
import io.security.audit.publisher.SecurityAuditPublisher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AccessDeniedAuditHandler implements AccessDeniedHandler {

    private final SecurityAuditProperties properties;
    private final AuditContextExtractor contextExtractor;
    private final SecurityAuditPublisher publisher;
    private final ObjectMapper objectMapper;

    public AccessDeniedAuditHandler(
            SecurityAuditProperties properties,
            AuditContextExtractor contextExtractor,
            SecurityAuditPublisher publisher,
            ObjectMapper objectMapper) {
        this.properties = properties;
        this.contextExtractor = contextExtractor;
        this.publisher = publisher;
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
        if (!properties.isEnabled()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            if (properties.isWriteJsonResponse()) {
                writeAccessDeniedResponse(response);
            }
            return;
        }

        Authentication authentication = (Authentication) request.getUserPrincipal();
        String reason = accessDeniedException != null ? accessDeniedException.getMessage() : null;

        SecurityAuditEvent auditEvent = new SecurityAuditEvent(
            UUID.randomUUID().toString(),
            properties.getApplicationName(),
            SecurityAuditEventType.ACCESS_DENIED,
            SecurityAuditOutcome.DENIED,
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

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        if (properties.isWriteJsonResponse()) {
            writeAccessDeniedResponse(response);
        }
    }

    private void writeAccessDeniedResponse(HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        Map<String, String> body = new HashMap<>();
        body.put("error", "Access denied");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
