package com.example.eip.transformer;

import com.example.eip.domain.LineItem;
import com.example.eip.domain.ProcessedLineItem;
import org.springframework.integration.transformer.GenericTransformer;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

/**
 * Enricher that transforms LineItems into ProcessedLineItems.
 *
 * In EIP, an Enricher is a specialized transformer that adds
 * additional data to a message, often from external sources.
 *
 * This enricher adds:
 * - Processing timestamp
 * - Calculated total price
 * - Processing status
 * - Reference to original order (from message headers)
 */
@Component
public class LineItemEnricher implements GenericTransformer<Message<LineItem>, ProcessedLineItem> {

    /**
     * Transform a LineItem message into a ProcessedLineItem.
     *
     * Uses message headers to retrieve the original order ID,
     * demonstrating how headers carry context through the pipeline.
     *
     * @param message the message containing the LineItem
     * @return enriched ProcessedLineItem
     */
    @Override
    public ProcessedLineItem transform(Message<LineItem> message) {
        LineItem lineItem = message.getPayload();

        // Extract original order ID from headers (set during splitting)
        String orderId = (String) message.getHeaders().get("originalOrderId");
        if (orderId == null) {
            orderId = "UNKNOWN";
        }

        ProcessedLineItem processed = ProcessedLineItem.fromLineItem(lineItem, orderId);
        System.out.println("  Enriched line item: " + processed.sku() + " -> " + processed.status());

        return processed;
    }
}
