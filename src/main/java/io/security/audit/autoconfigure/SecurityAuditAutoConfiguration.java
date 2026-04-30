package io.security.audit.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.security.audit.context.AuditContextExtractor;
import io.security.audit.listener.AccessDeniedAuditHandler;
import io.security.audit.listener.AuthenticationFailureAuditListener;
import io.security.audit.listener.AuthenticationSuccessAuditListener;
import io.security.audit.listener.LogoutAuditHandler;
import io.security.audit.publisher.LoggingSecurityAuditPublisher;
import io.security.audit.publisher.SecurityAuditPublisher;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(SecurityAuditProperties.class)
@ConditionalOnProperty(prefix = "security.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SecurityAuditAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AuditContextExtractor auditContextExtractor() {
        return new AuditContextExtractor();
    }

    @Bean
    @ConditionalOnMissingBean
    public SecurityAuditPublisher securityAuditPublisher(ObjectMapper objectMapper) {
        return new LoggingSecurityAuditPublisher(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthenticationSuccessAuditListener authenticationSuccessAuditListener(
            SecurityAuditProperties properties,
            AuditContextExtractor contextExtractor,
            SecurityAuditPublisher publisher) {
        return new AuthenticationSuccessAuditListener(properties, contextExtractor, publisher);
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthenticationFailureAuditListener authenticationFailureAuditListener(
            SecurityAuditProperties properties,
            AuditContextExtractor contextExtractor,
            SecurityAuditPublisher publisher) {
        return new AuthenticationFailureAuditListener(properties, contextExtractor, publisher);
    }

    @Bean
    @ConditionalOnMissingBean
    public LogoutAuditHandler logoutAuditHandler(
            SecurityAuditProperties properties,
            AuditContextExtractor contextExtractor,
            SecurityAuditPublisher publisher,
            ObjectMapper objectMapper) {
        return new LogoutAuditHandler(properties, contextExtractor, publisher, objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public AccessDeniedAuditHandler accessDeniedAuditHandler(
            SecurityAuditProperties properties,
            AuditContextExtractor contextExtractor,
            SecurityAuditPublisher publisher,
            ObjectMapper objectMapper) {
        return new AccessDeniedAuditHandler(properties, contextExtractor, publisher, objectMapper);
    }
}
