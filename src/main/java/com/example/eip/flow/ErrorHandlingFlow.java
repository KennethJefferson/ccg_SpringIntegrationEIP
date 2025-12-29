package com.example.eip.flow;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.messaging.MessagingException;

/**
 * Error Handling Integration Flow.
 *
 * In EIP, error handling is critical for robust integrations.
 * Spring Integration automatically creates an 'errorChannel' that
 * receives all errors from integration flows.
 *
 * This flow demonstrates:
 * - Centralized error handling
 * - Error logging and analysis
 * - Recovery strategies (retry, dead letter, etc.)
 */
@Configuration
public class ErrorHandlingFlow {

    /**
     * Listen on the default error channel for any integration errors.
     *
     * The error channel receives MessagingException objects that
     * wrap the original exception and failed message.
     */
    @Bean
    public IntegrationFlow errorHandlingFlow() {
        return IntegrationFlow
                .from("errorChannel")
                .<MessagingException>handle((error, headers) -> {
                    System.err.println("\n=== INTEGRATION ERROR ===");
                    System.err.println("Error type: " + error.getClass().getSimpleName());
                    System.err.println("Message: " + error.getMessage());

                    // Get the failed message if available
                    if (error.getFailedMessage() != null) {
                        System.err.println("Failed message payload type: " +
                                error.getFailedMessage().getPayload().getClass().getSimpleName());
                        System.err.println("Failed message headers: " +
                                error.getFailedMessage().getHeaders());
                    }

                    // Get root cause
                    Throwable cause = error.getCause();
                    if (cause != null) {
                        System.err.println("Root cause: " + cause.getClass().getSimpleName() +
                                " - " + cause.getMessage());
                    }

                    System.err.println("=========================\n");

                    // In production, you might:
                    // 1. Send to a dead letter queue
                    // 2. Trigger alerts
                    // 3. Retry with exponential backoff
                    // 4. Log to monitoring system

                    return null; // End error handling
                })
                .get();
    }

    /**
     * Custom error channel flow for specific error types.
     *
     * You can create multiple error flows for different error categories.
     */
    @Bean
    public IntegrationFlow customErrorFlow() {
        return IntegrationFlow
                .from("customErrorChannel")
                .<MessagingException>handle((error, headers) -> {
                    System.err.println("[CUSTOM ERROR] " + error.getMessage());

                    // Could route to different handlers based on error type
                    if (error.getCause() instanceof com.fasterxml.jackson.core.JsonProcessingException) {
                        System.err.println("  -> JSON parsing error - check file format");
                    } else if (error.getCause() instanceof java.io.IOException) {
                        System.err.println("  -> IO error - check file permissions");
                    }

                    return null;
                })
                .get();
    }
}
