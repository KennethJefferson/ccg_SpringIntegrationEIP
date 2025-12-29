package com.example.eip.flow;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.messaging.MessageChannel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Audit Integration Flow.
 *
 * Demonstrates the Wire Tap pattern - a way to capture messages
 * flowing through a channel without affecting the main flow.
 *
 * The audit channel is a PublishSubscribeChannel, allowing
 * multiple handlers to receive each message (logging, metrics, archival).
 */
@Configuration
public class AuditFlow {

    private final MessageChannel auditChannel;

    public AuditFlow(@Qualifier("auditChannel") MessageChannel auditChannel) {
        this.auditChannel = auditChannel;
    }

    /**
     * Audit flow that logs all messages sent to the audit channel.
     *
     * In production, this might:
     * - Write to an audit database
     * - Send to a compliance system
     * - Export to analytics platform
     */
    @Bean
    public IntegrationFlow auditLoggingFlow() {
        return IntegrationFlow
                .from(auditChannel)
                .handle((payload, headers) -> {
                    String timestamp = LocalDateTime.now()
                            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

                    System.out.println("\n[AUDIT] " + timestamp);
                    System.out.println("  Payload type: " + payload.getClass().getSimpleName());
                    System.out.println("  Message ID: " + headers.get("id"));
                    System.out.println("  Timestamp: " + headers.get("timestamp"));

                    // Log relevant headers
                    if (headers.containsKey("file_name")) {
                        System.out.println("  Source file: " + headers.get("file_name"));
                    }
                    if (headers.containsKey("originalOrderId")) {
                        System.out.println("  Order ID: " + headers.get("originalOrderId"));
                    }

                    return null;
                })
                .get();
    }
}
