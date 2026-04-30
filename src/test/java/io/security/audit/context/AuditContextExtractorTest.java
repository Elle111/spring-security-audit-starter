package io.security.audit.context;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AuditContextExtractorTest {

    private final AuditContextExtractor extractor = new AuditContextExtractor();

    @Test
    void getUsernameReturnsNameEvenWhenNotAuthenticated() {
        Authentication authentication = new UsernamePasswordAuthenticationToken("testuser", null);
        assertThat(authentication.isAuthenticated()).isFalse();

        Optional<String> username = extractor.getUsername(authentication);

        assertThat(username).isPresent();
        assertThat(username.get()).isEqualTo("testuser");
    }

    @Test
    void getUsernameReturnsEmptyWhenAuthenticationIsNull() {
        Optional<String> username = extractor.getUsername(null);

        assertThat(username).isEmpty();
    }

    @Test
    void getUserIdReturnsEmpty() {
        Authentication authentication = new UsernamePasswordAuthenticationToken("testuser", null);

        Optional<String> userId = extractor.getUserId(authentication);

        assertThat(userId).isEmpty();
    }

    @Test
    void noRequestContextDoesNotThrowException() {
        assertThat(extractor.getIpAddress()).isEmpty();
        assertThat(extractor.getUserAgent()).isEmpty();
        assertThat(extractor.getRequestUri()).isEmpty();
        assertThat(extractor.getHttpMethod()).isEmpty();
    }
}
