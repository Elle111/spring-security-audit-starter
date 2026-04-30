package io.security.audit.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.audit")
public class SecurityAuditProperties {

    private boolean enabled = true;
    private boolean logRequestUri = true;
    private boolean logUserAgent = true;
    private boolean logIpAddress = true;
    private boolean writeJsonResponse = true;
    private String publisher = "logging";
    private String applicationName = "unknown-service";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isLogRequestUri() {
        return logRequestUri;
    }

    public void setLogRequestUri(boolean logRequestUri) {
        this.logRequestUri = logRequestUri;
    }

    public boolean isLogUserAgent() {
        return logUserAgent;
    }

    public void setLogUserAgent(boolean logUserAgent) {
        this.logUserAgent = logUserAgent;
    }

    public boolean isLogIpAddress() {
        return logIpAddress;
    }

    public void setLogIpAddress(boolean logIpAddress) {
        this.logIpAddress = logIpAddress;
    }

    public boolean isWriteJsonResponse() {
        return writeJsonResponse;
    }

    public void setWriteJsonResponse(boolean writeJsonResponse) {
        this.writeJsonResponse = writeJsonResponse;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getApplicationName() {
        return applicationName;
    }

    public void setApplicationName(String applicationName) {
        this.applicationName = applicationName;
    }
}
