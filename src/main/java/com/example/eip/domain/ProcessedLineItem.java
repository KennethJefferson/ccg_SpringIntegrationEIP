package com.example.eip.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a line item after processing through the integration flow.
 *
 * This demonstrates transformation - the original LineItem is transformed
 * into a ProcessedLineItem with additional processing metadata.
 */
public record ProcessedLineItem(
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice,
        String originalOrderId,
        LocalDateTime processedAt,
        String status
) {

    /**
     * Create a ProcessedLineItem from a LineItem with processing metadata.
     *
     * @param lineItem the original line item
     * @param orderId the parent order ID
     * @return a new ProcessedLineItem with calculated fields
     */
    public static ProcessedLineItem fromLineItem(LineItem lineItem, String orderId) {
        return new ProcessedLineItem(
                lineItem.sku(),
                lineItem.productName(),
                lineItem.quantity(),
                lineItem.unitPrice(),
                lineItem.totalPrice(),
                orderId,
                LocalDateTime.now(),
                "PROCESSED"
        );
    }

    @Override
    public String toString() {
        return "ProcessedLineItem[sku=%s, qty=%d, total=%s, status=%s]"
                .formatted(sku, quantity, totalPrice, status);
    }
}
