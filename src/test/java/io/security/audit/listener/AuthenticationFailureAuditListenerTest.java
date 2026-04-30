package io.security.audit.listener;

import io.security.audit.autoconfigure.SecurityAuditProperties;
import io.security.audit.context.AuditContextExtractor;
import io.security.audit.event.SecurityAuditEvent;
import io.security.audit.event.SecurityAuditEventType;
import io.security.audit.event.SecurityAuditOutcome;
import io.security.audit.publisher.SecurityAuditPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AuthenticationFailureAuditListenerTest {

    @Test
    void publishIsCalledOnceWhenAuthenticationFailureEventIsTriggered() {
        SecurityAuditProperties properties = new SecurityAuditProperties();
        AuditContextExtractor contextExtractor = new AuditContextExtractor();
        SecurityAuditPublisher publisher = mock(SecurityAuditPublisher.class);

        AuthenticationFailureAuditListener listener = new AuthenticationFailureAuditListener(
                properties, contextExtractor, publisher);

        Authentication authentication = mock(Authentication.class);
        BadCredentialsException exception = new BadCredentialsException("Bad credentials");
        AbstractAuthenticationFailureEvent event = new AbstractAuthenticationFailureEvent(authentication, exception) {};

        listener.onApplicationEvent(event);

        ArgumentCaptor<SecurityAuditEvent> eventCaptor = ArgumentCaptor.forClass(SecurityAuditEvent.class);
        verify(publisher).publish(eventCaptor.capture());

        SecurityAuditEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent).isNotNull();
        assertThat(capturedEvent.eventType()).isEqualTo(SecurityAuditEventType.AUTHENTICATION_FAILURE);
        assertThat(capturedEvent.outcome()).isEqualTo(SecurityAuditOutcome.FAILURE);
        assertThat(capturedEvent.reason()).isEqualTo("Bad credentials");
        assertThat(capturedEvent.applicationName()).isEqualTo("unknown-service");
    }

    @Test
    void reasonContainsExceptionMessage() {
        SecurityAuditProperties properties = new SecurityAuditProperties();
        AuditContextExtractor contextExtractor = new AuditContextExtractor();
        SecurityAuditPublisher publisher = mock(SecurityAuditPublisher.class);

        AuthenticationFailureAuditListener listener = new AuthenticationFailureAuditListener(
                properties, contextExtractor, publisher);

        Authentication authentication = mock(Authentication.class);
        BadCredentialsException exception = new BadCredentialsException("Bad credentials");
        AbstractAuthenticationFailureEvent event = new AbstractAuthenticationFailureEvent(authentication, exception) {};

        listener.onApplicationEvent(event);

        ArgumentCaptor<SecurityAuditEvent> eventCaptor = ArgumentCaptor.forClass(SecurityAuditEvent.class);
        verify(publisher).publish(eventCaptor.capture());

        SecurityAuditEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.reason()).isEqualTo("Bad credentials");
    }
}
