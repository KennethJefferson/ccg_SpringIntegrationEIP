package com.example.eip.transformer;

import com.example.eip.domain.PurchaseOrder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.integration.transformer.GenericTransformer;
import org.springframework.stereotype.Component;

/**
 * Transformer that converts JSON strings to PurchaseOrder objects.
 *
 * In EIP, transformers change the format or structure of a message
 * without changing its meaning. This transformer takes raw JSON
 * (from a file or HTTP request) and converts it to a domain object.
 *
 * Transformer Pattern Benefits:
 * - Decouples data format from processing logic
 * - Allows different input sources (files, HTTP, queues) to share processing
 * - Makes testing easier (can test transformer independently)
 */
@Component
public class JsonToPurchaseOrderTransformer implements GenericTransformer<String, PurchaseOrder> {

    private final ObjectMapper objectMapper;

    public JsonToPurchaseOrderTransformer() {
        this.objectMapper = new ObjectMapper();
        // Register module for Java 8+ date/time support
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Transform a JSON string into a PurchaseOrder.
     *
     * @param json the JSON string representation
     * @return the parsed PurchaseOrder
     * @throws RuntimeException if parsing fails
     */
    @Override
    public PurchaseOrder transform(String json) {
        try {
            PurchaseOrder order = objectMapper.readValue(json, PurchaseOrder.class);
            System.out.println("Transformed JSON to PurchaseOrder: " + order.orderId());
            return order;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse PurchaseOrder from JSON: " + e.getMessage(), e);
        }
    }
}
