package io.security.audit.autoconfigure;

import io.security.audit.context.AuditContextExtractor;
import io.security.audit.listener.AccessDeniedAuditHandler;
import io.security.audit.listener.AuthenticationFailureAuditListener;
import io.security.audit.listener.AuthenticationSuccessAuditListener;
import io.security.audit.listener.LogoutAuditHandler;
import io.security.audit.publisher.SecurityAuditPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityAuditAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration.class,
                    SecurityAuditAutoConfiguration.class));

    @Test
    void auditBeansLoadWhenEnabledIsTrue() {
        contextRunner
                .withPropertyValues("security.audit.enabled=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(SecurityAuditProperties.class);
                    assertThat(context).hasSingleBean(AuditContextExtractor.class);
                    assertThat(context).hasSingleBean(SecurityAuditPublisher.class);
                    assertThat(context).hasSingleBean(AuthenticationSuccessAuditListener.class);
                    assertThat(context).hasSingleBean(AuthenticationFailureAuditListener.class);
                    assertThat(context).hasSingleBean(LogoutAuditHandler.class);
                    assertThat(context).hasSingleBean(AccessDeniedAuditHandler.class);
                });
    }

    @Test
    void auditBeansLoadWhenPropertyIsMissing() {
        contextRunner
                .run(context -> {
                    assertThat(context).hasSingleBean(SecurityAuditProperties.class);
                    assertThat(context).hasSingleBean(AuditContextExtractor.class);
                    assertThat(context).hasSingleBean(SecurityAuditPublisher.class);
                    assertThat(context).hasSingleBean(AuthenticationSuccessAuditListener.class);
                    assertThat(context).hasSingleBean(AuthenticationFailureAuditListener.class);
                    assertThat(context).hasSingleBean(LogoutAuditHandler.class);
                    assertThat(context).hasSingleBean(AccessDeniedAuditHandler.class);
                });
    }

    @Test
    void auditBeansDoNotLoadWhenEnabledIsFalse() {
        contextRunner
                .withPropertyValues("security.audit.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(SecurityAuditProperties.class);
                    assertThat(context).doesNotHaveBean(AuditContextExtractor.class);
                    assertThat(context).doesNotHaveBean(SecurityAuditPublisher.class);
                    assertThat(context).doesNotHaveBean(AuthenticationSuccessAuditListener.class);
                    assertThat(context).doesNotHaveBean(AuthenticationFailureAuditListener.class);
                    assertThat(context).doesNotHaveBean(LogoutAuditHandler.class);
                    assertThat(context).doesNotHaveBean(AccessDeniedAuditHandler.class);
                });
    }
}
