package io.security.audit.context;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

public class AuditContextExtractor {

    public Optional<String> getIpAddress() {
        return getRequest().map(request -> {
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        });
    }

    public Optional<String> getUserAgent() {
        return getRequest().map(request -> request.getHeader("User-Agent"));
    }

    public Optional<String> getRequestUri() {
        return getRequest().map(HttpServletRequest::getRequestURI);
    }

    public Optional<String> getHttpMethod() {
        return getRequest().map(HttpServletRequest::getMethod);
    }

    public Optional<String> getUsername(Authentication authentication) {
        if (authentication == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(authentication.getName());
    }

    public Optional<String> getUserId(Authentication authentication) {
        return Optional.empty();
    }

    private Optional<HttpServletRequest> getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return Optional.ofNullable(attributes.getRequest());
        }
        return Optional.empty();
    }
}
