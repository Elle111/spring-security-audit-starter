# Spring Security Audit Starter

A reusable Spring Boot starter library that automatically audits security-related events in Spring applications.

## Features

- **Auto-configuration**: Automatically enables audit logging when the dependency is added to your project
- **Authentication events**: Captures both successful and failed authentication attempts
- **Logout events**: Tracks user logout actions
- **Access denied events**: Monitors authorization failures
- **Rich context**: Captures HTTP request context including:
  - Username
  - User ID (if available)
  - IP address (supports X-Forwarded-For)
  - User agent
  - Request URI
  - HTTP method
  - Timestamp
  - Event type
  - Outcome
  - Reason (for failures)
- **Pluggable publishers**: Designed with a publisher interface for extensibility
- **Default JSON logging**: Logs events as structured JSON using SLF4J
- **Extensible**: Easy to add custom publishers (Kafka, database, etc.)

## Requirements

- Java 21
- Spring Boot 3.3+
- Maven

## Installation

Add the dependency to your Spring Boot project's `pom.xml`:

```xml
<dependency>
    <groupId>io.security</groupId>
    <artifactId>spring-security-audit-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Configuration

The starter can be configured via `application.properties` or `application.yml`:

### application.properties

```properties
# Enable/disable audit logging (default: true)
security.audit.enabled=true

# Log request URI (default: true)
security.audit.log-request-uri=true

# Log user agent (default: true)
security.audit.log-user-agent=true

# Log IP address (default: true)
security.audit.log-ip-address=true

# Write JSON response for logout and access denied handlers (default: true)
security.audit.write-json-response=true

# Publisher type (default: logging)
security.audit.publisher=logging

# Application name for audit logs (default: unknown-service)
security.audit.application-name=my-service
```

### application.yml

```yaml
security:
  audit:
    enabled: true
    log-request-uri: true
    log-user-agent: true
    log-ip-address: true
    write-json-response: true
    publisher: logging
    application-name: my-service
```

`security.audit.write-json-response` controls whether the starter writes JSON responses for logout and access denied handlers. Set it to `false` if your application already has custom error pages, redirects, or API error handling.

## Security Configuration

To fully enable the audit handlers, configure your Spring Security to use them:

```java
import io.security.audit.listener.AccessDeniedAuditHandler;
import io.security.audit.listener.LogoutAuditHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            LogoutAuditHandler logoutAuditHandler,
            AccessDeniedAuditHandler accessDeniedAuditHandler
    ) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessHandler(logoutAuditHandler)
            )
            .exceptionHandling(exception -> exception
                .accessDeniedHandler(accessDeniedAuditHandler)
            );

        return http.build();
    }
}
```

## Audit Event Types

The starter captures the following event types:

- **AUTHENTICATION_SUCCESS**: Successful user authentication
- **AUTHENTICATION_FAILURE**: Failed authentication attempt
- **LOGOUT**: User logout action
- **ACCESS_DENIED**: Authorization failure

## Audit Outcomes

Each event has an outcome:

- **SUCCESS**: Operation completed successfully
- **FAILURE**: Operation failed (e.g., authentication failure)
- **DENIED**: Access was denied (authorization failure)

## Example Audit Output

### Authentication Success

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "applicationName": "my-service",
  "eventType": "AUTHENTICATION_SUCCESS",
  "outcome": "SUCCESS",
  "username": "john.doe",
  "userId": "12345",
  "ipAddress": "192.168.1.100",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
  "requestUri": "/login",
  "httpMethod": "POST",
  "reason": null,
  "timestamp": "2026-04-29T12:00:00Z",
  "metadata": null
}
```

### Authentication Failure

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440001",
  "applicationName": "my-service",
  "eventType": "AUTHENTICATION_FAILURE",
  "outcome": "FAILURE",
  "username": "john.doe",
  "userId": null,
  "ipAddress": "192.168.1.100",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
  "requestUri": "/login",
  "httpMethod": "POST",
  "reason": "Bad credentials",
  "timestamp": "2026-04-29T12:01:00Z",
  "metadata": null
}
```

### Logout

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440002",
  "applicationName": "my-service",
  "eventType": "LOGOUT",
  "outcome": "SUCCESS",
  "username": "john.doe",
  "userId": "12345",
  "ipAddress": "192.168.1.100",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
  "requestUri": "/logout",
  "httpMethod": "POST",
  "reason": null,
  "timestamp": "2026-04-29T12:30:00Z",
  "metadata": null
}
```

### Access Denied

```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440003",
  "applicationName": "my-service",
  "eventType": "ACCESS_DENIED",
  "outcome": "DENIED",
  "username": "john.doe",
  "userId": "12345",
  "ipAddress": "192.168.1.100",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
  "requestUri": "/admin/users",
  "httpMethod": "GET",
  "reason": "Access is denied",
  "timestamp": "2026-04-29T12:15:00Z",
  "metadata": null
}
```

## Custom Publishers

You can implement a custom publisher by implementing the `SecurityAuditPublisher` interface:

```java
import io.security.audit.event.SecurityAuditEvent;
import io.security.audit.publisher.SecurityAuditPublisher;
import org.springframework.stereotype.Component;

@Component
public class KafkaSecurityAuditPublisher implements SecurityAuditPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaSecurityAuditPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(SecurityAuditEvent event) {
        // Publish to Kafka
        kafkaTemplate.send("security-audit", event.eventId(), toJson(event));
    }

    private String toJson(SecurityAuditEvent event) {
        // Convert event to JSON
        // ...
    }
}
```

When you provide your own `SecurityAuditPublisher` bean, the default logging publisher will not be created due to the `@ConditionalOnMissingBean` annotation.

## Logging Framework Compatibility

This starter uses SLF4J as a logging facade and does not require a specific logging implementation.

The consuming application can use:
- Logback
- Log4j2
- Any SLF4J-compatible logging backend

Audit logs are written using a dedicated logger:

SecurityAuditLogger

Applications can configure this logger in their logging configuration.

## Logging Configuration

The default publisher uses a dedicated logger named `SecurityAuditLogger`. Configure it in your logging configuration:

### Logback (logback-spring.xml)

```xml
<configuration>
    <appender name="AUDIT_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/security-audit.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/security-audit.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%msg%n</pattern>
        </encoder>
    </appender>

    <logger name="SecurityAuditLogger" level="INFO" additivity="false">
        <appender-ref ref="AUDIT_FILE" />
    </logger>
</configuration>
```

### Log4j2 (log4j2.xml)

```xml
<Configuration>
    <Appenders>
        <RollingFile name="AuditFile" fileName="logs/security-audit.log"
                     filePattern="logs/security-audit.%d{yyyy-MM-dd}.log">
            <PatternLayout pattern="%msg%n"/>
            <Policies>
                <TimeBasedTriggeringPolicy interval="1" modulate="true"/>
            </Policies>
            <DefaultRolloverStrategy max="30"/>
        </RollingFile>
    </Appenders>

    <Loggers>
        <Logger name="SecurityAuditLogger" level="info" additivity="false">
            <AppenderRef ref="AuditFile"/>
        </Logger>
    </Loggers>
</Configuration>
```

## Project Structure

```
spring-security-audit-starter/
 ├── pom.xml
 ├── README.md
 └── src/main/java/io/security/audit/
     ├── autoconfigure/
     │   ├── SecurityAuditAutoConfiguration.java
     │   └── SecurityAuditProperties.java
     ├── event/
     │   ├── SecurityAuditEvent.java
     │   ├── SecurityAuditEventType.java
     │   └── SecurityAuditOutcome.java
     ├── publisher/
     │   ├── SecurityAuditPublisher.java
     │   └── LoggingSecurityAuditPublisher.java
     ├── listener/
     │   ├── AuthenticationSuccessAuditListener.java
     │   ├── AuthenticationFailureAuditListener.java
     │   ├── LogoutAuditHandler.java
     │   └── AccessDeniedAuditHandler.java
     └── context/
         └── AuditContextExtractor.java
```

## Privacy and Security Notes

This starter is designed for security observability, but audit logs must be handled carefully.

Recommendations:
- Do not log passwords, tokens, session IDs, authorization headers, or cookies.
- Avoid logging sensitive PII unless required for compliance.
- Protect audit logs with restricted access.
- Configure log retention based on company policy.
- Forward audit logs to a secure SIEM such as Splunk, ELK, Datadog, or Grafana Loki when used in production.

## Roadmap

- Kafka audit publisher
- Database audit publisher
- Custom user ID resolver
- Correlation ID / trace ID support
- Sensitive field masking
- Suspicious login detection
- Geo/IP enrichment
- Demo Spring Boot application
- Grafana dashboard example

## License

See LICENSE file for details.
