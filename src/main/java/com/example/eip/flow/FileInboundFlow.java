package com.example.eip.flow;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.Pollers;
import org.springframework.integration.file.dsl.Files;
import org.springframework.integration.file.filters.SimplePatternFileListFilter;
import org.springframework.integration.transformer.StreamTransformer;
import org.springframework.messaging.MessageChannel;

import java.io.File;
import java.time.Duration;

/**
 * Integration Flow for File Inbound Adapter.
 *
 * This flow demonstrates the File Inbound Adapter pattern:
 * 1. Polls a directory for new JSON files
 * 2. Reads each file and converts to String
 * 3. Sends the JSON string to the inbound channel
 *
 * Key EIP Concepts:
 * - Inbound Adapter: Connects external system (file system) to messaging
 * - Polling Consumer: Periodically checks for new files
 * - Transformer: Converts file content to string
 * - Channel: Sends message to downstream processing
 *
 * The file system doesn't "push" events - we must poll.
 * This is unlike message queues (Kafka, RabbitMQ) which push.
 */
@Configuration
public class FileInboundFlow {

    private final File purchaseOrderDirectory;
    private final MessageChannel inboundChannel;

    public FileInboundFlow(
            @Value("${eip.purchase-orders.directory:./purchase-orders}") File purchaseOrderDirectory,
            @Qualifier("inboundChannel") MessageChannel inboundChannel) {
        this.purchaseOrderDirectory = purchaseOrderDirectory;
        this.inboundChannel = inboundChannel;
    }

    /**
     * Integration flow that watches for new purchase order files.
     *
     * Flow steps:
     * 1. Poll directory every 5 seconds for *.json files
     * 2. Transform File to String content
     * 3. Add original filename to message headers
     * 4. Send to inbound channel for processing
     */
    @Bean
    public IntegrationFlow fileInboundAdapterFlow() {
        return IntegrationFlow
                // File Inbound Adapter - polls directory for new files
                .from(Files.inboundAdapter(purchaseOrderDirectory)
                                .filter(new SimplePatternFileListFilter("*.json"))
                                .autoCreateDirectory(true),
                        // Poller configuration - check every 5 seconds
                        e -> e.poller(Pollers.fixedDelay(Duration.ofSeconds(5))))

                // Log the file being processed
                .log(message -> "Processing file: " + message.getHeaders().get("file_name"))

                // Transform File to InputStream to String
                .transform(Files.toStringTransformer())

                // Route to the inbound channel for downstream processing
                .channel(inboundChannel)
                .get();
    }

    /**
     * Alternative flow with more verbose configuration.
     *
     * This shows explicit poller configuration and how to
     * customize file handling behavior.
     */
    // @Bean
    public IntegrationFlow verboseFileInboundFlow() {
        return IntegrationFlow
                .from(Files.inboundAdapter(purchaseOrderDirectory)
                                .filter(new SimplePatternFileListFilter("*.json"))
                                .autoCreateDirectory(true)
                                .preventDuplicates(true),  // Don't process same file twice
                        config -> config.poller(Pollers
                                .fixedDelay(Duration.ofSeconds(10))
                                .maxMessagesPerPoll(5)  // Process max 5 files per poll
                                .errorChannel("customErrorChannel")))

                // Transform file to string
                .transform(new StreamTransformer())

                // Log for debugging
                .<String>handle((payload, headers) -> {
                    System.out.println("=== File Content Preview ===");
                    System.out.println(payload.substring(0, Math.min(200, payload.length())) + "...");
                    return payload;
                })

                // Send to processing channel
                .channel(inboundChannel)
                .get();
    }
}
