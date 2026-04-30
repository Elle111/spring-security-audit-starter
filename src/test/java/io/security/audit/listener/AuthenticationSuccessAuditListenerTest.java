package io.security.audit.listener;

import io.security.audit.autoconfigure.SecurityAuditProperties;
import io.security.audit.context.AuditContextExtractor;
import io.security.audit.event.SecurityAuditEvent;
import io.security.audit.event.SecurityAuditEventType;
import io.security.audit.event.SecurityAuditOutcome;
import io.security.audit.publisher.SecurityAuditPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AuthenticationSuccessAuditListenerTest {

    @Test
    void publishIsCalledOnceWhenAuthenticationSuccessEventIsTriggered() {
        SecurityAuditProperties properties = new SecurityAuditProperties();
        AuditContextExtractor contextExtractor = new AuditContextExtractor();
        SecurityAuditPublisher publisher = mock(SecurityAuditPublisher.class);

        AuthenticationSuccessAuditListener listener = new AuthenticationSuccessAuditListener(
                properties, contextExtractor, publisher);

        Authentication authentication = mock(Authentication.class);
        AuthenticationSuccessEvent event = new AuthenticationSuccessEvent(authentication);

        listener.onApplicationEvent(event);

        ArgumentCaptor<SecurityAuditEvent> eventCaptor = ArgumentCaptor.forClass(SecurityAuditEvent.class);
        verify(publisher).publish(eventCaptor.capture());

        SecurityAuditEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent).isNotNull();
        assertThat(capturedEvent.eventType()).isEqualTo(SecurityAuditEventType.AUTHENTICATION_SUCCESS);
        assertThat(capturedEvent.outcome()).isEqualTo(SecurityAuditOutcome.SUCCESS);
        assertThat(capturedEvent.applicationName()).isEqualTo("unknown-service");
    }
}
