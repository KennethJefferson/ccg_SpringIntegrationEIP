package com.example.eip.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a purchase order containing multiple line items.
 *
 * This is the primary domain object that flows through the
 * Enterprise Integration Pattern pipeline:
 *
 * 1. File Inbound Adapter reads JSON file
 * 2. File-to-String Transformer converts to string
 * 3. JSON-to-Object Transformer creates PurchaseOrder
 * 4. Splitter breaks into individual LineItems
 * 5. Each LineItem is processed
 * 6. Aggregator combines LineItems back into a list
 */
public record PurchaseOrder(
        String orderId,
        String customerId,
        String customerName,
        LocalDateTime orderDate,
        List<LineItem> lineItems,
        String status
) {

    /**
     * Calculate the total value of this purchase order.
     *
     * @return sum of all line item totals
     */
    public BigDecimal totalValue() {
        return lineItems.stream()
                .map(LineItem::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get the number of line items in this order.
     *
     * @return count of line items
     */
    public int itemCount() {
        return lineItems != null ? lineItems.size() : 0;
    }

    @Override
    public String toString() {
        return "PurchaseOrder[id=%s, customer=%s, items=%d, total=%s]"
                .formatted(orderId, customerName, itemCount(), totalValue());
    }
}
