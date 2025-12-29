package com.example.eip.controller;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * REST Controller for submitting Purchase Orders.
 *
 * This demonstrates how multiple sources can feed the same
 * integration flow through a shared channel.
 *
 * Sources feeding the inbound channel:
 * 1. File Inbound Adapter (FileInboundFlow) - watches file system
 * 2. This REST Controller - receives HTTP uploads
 * 3. Could also be: Kafka listener, RabbitMQ consumer, etc.
 *
 * The processing flow is completely unaware of where messages originate.
 * This is the power of the pipes-and-filters architecture.
 */
@RestController
@RequestMapping("/api/orders")
public class PurchaseOrderController {

    private final MessageChannel inboundChannel;

    public PurchaseOrderController(
            @Qualifier("inboundChannel") MessageChannel inboundChannel) {
        this.inboundChannel = inboundChannel;
    }

    /**
     * Submit a purchase order via file upload.
     *
     * The file content (JSON) is sent to the inbound channel,
     * where it joins the same processing flow as file-system-sourced orders.
     *
     * @param file JSON file containing the purchase order
     * @return confirmation response
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadOrder(
            @RequestParam("file") MultipartFile file) {

        try {
            // Read file content as string
            String jsonContent = new String(file.getBytes(), StandardCharsets.UTF_8);

            // Create message with file metadata in headers
            var message = MessageBuilder
                    .withPayload(jsonContent)
                    .setHeader("source", "http-upload")
                    .setHeader("original_filename", file.getOriginalFilename())
                    .setHeader("content_type", file.getContentType())
                    .build();

            // Send to inbound channel for processing
            boolean sent = inboundChannel.send(message);

            if (sent) {
                return ResponseEntity.ok(Map.of(
                        "status", "accepted",
                        "message", "Order submitted for processing",
                        "filename", file.getOriginalFilename()
                ));
            } else {
                return ResponseEntity.internalServerError().body(Map.of(
                        "status", "error",
                        "message", "Failed to submit order to processing channel"
                ));
            }

        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Failed to read file: " + e.getMessage()
            ));
        }
    }

    /**
     * Submit a purchase order via JSON body.
     *
     * Alternative to file upload - accepts JSON directly in request body.
     *
     * @param orderJson raw JSON string of the purchase order
     * @return confirmation response
     */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<Map<String, String>> submitOrder(
            @RequestBody String orderJson) {

        var message = MessageBuilder
                .withPayload(orderJson)
                .setHeader("source", "http-json")
                .build();

        boolean sent = inboundChannel.send(message);

        if (sent) {
            return ResponseEntity.ok(Map.of(
                    "status", "accepted",
                    "message", "Order submitted for processing"
            ));
        } else {
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to submit order"
            ));
        }
    }

    /**
     * Health check endpoint.
     *
     * @return status information
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Purchase Order Integration",
                "channels", Map.of(
                        "inbound", "active"
                )
        ));
    }
}
