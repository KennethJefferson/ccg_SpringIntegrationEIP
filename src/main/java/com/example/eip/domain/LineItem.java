package com.example.eip.domain;

import java.math.BigDecimal;

/**
 * Represents a single line item within a purchase order.
 *
 * In EIP context, purchase orders are split into individual line items
 * for processing, then aggregated back together.
 */
public record LineItem(
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice
) {

    /**
     * Calculate the total price for this line item.
     *
     * @return quantity * unitPrice
     */
    public BigDecimal totalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return "LineItem[sku=%s, product=%s, qty=%d, price=%s]"
                .formatted(sku, productName, quantity, unitPrice);
    }
}
