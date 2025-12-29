package com.example.eip;

import com.example.eip.domain.LineItem;
import com.example.eip.domain.ProcessedLineItem;
import com.example.eip.domain.PurchaseOrder;
import com.example.eip.transformer.JsonToPurchaseOrderTransformer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Spring Integration EIP application.
 */
@SpringBootTest
class EipApplicationTests {

    @Autowired
    @Qualifier("inboundChannel")
    private MessageChannel inboundChannel;

    @Autowired
    private JsonToPurchaseOrderTransformer jsonTransformer;

    @Test
    void contextLoads() {
        assertNotNull(inboundChannel, "Inbound channel should be configured");
        assertNotNull(jsonTransformer, "JSON transformer should be configured");
    }

    @Test
    void testJsonToPurchaseOrderTransformer() {
        String json = """
            {
              "orderId": "TEST-001",
              "customerId": "CUST-TEST",
              "customerName": "Test Customer",
              "orderDate": "2024-01-15T10:30:00",
              "status": "NEW",
              "lineItems": [
                {
                  "sku": "SKU-001",
                  "productName": "Test Product",
                  "quantity": 5,
                  "unitPrice": 19.99
                }
              ]
            }
            """;

        PurchaseOrder order = jsonTransformer.transform(json);

        assertNotNull(order);
        assertEquals("TEST-001", order.orderId());
        assertEquals("Test Customer", order.customerName());
        assertEquals(1, order.itemCount());
        assertEquals(new BigDecimal("99.95"), order.totalValue());
    }

    @Test
    void testLineItemCalculations() {
        LineItem item = new LineItem(
                "SKU-001",
                "Test Product",
                10,
                new BigDecimal("25.00")
        );

        assertEquals(new BigDecimal("250.00"), item.totalPrice());
    }

    @Test
    void testProcessedLineItemCreation() {
        LineItem item = new LineItem(
                "SKU-001",
                "Test Product",
                3,
                new BigDecimal("50.00")
        );

        ProcessedLineItem processed = ProcessedLineItem.fromLineItem(item, "ORDER-123");

        assertEquals("SKU-001", processed.sku());
        assertEquals("ORDER-123", processed.originalOrderId());
        assertEquals(new BigDecimal("150.00"), processed.totalPrice());
        assertEquals("PROCESSED", processed.status());
        assertNotNull(processed.processedAt());
    }

    @Test
    void testPurchaseOrderTotalCalculation() {
        List<LineItem> items = List.of(
                new LineItem("SKU-1", "Product 1", 2, new BigDecimal("10.00")),
                new LineItem("SKU-2", "Product 2", 3, new BigDecimal("20.00")),
                new LineItem("SKU-3", "Product 3", 1, new BigDecimal("50.00"))
        );

        PurchaseOrder order = new PurchaseOrder(
                "PO-TEST",
                "CUST-001",
                "Test Customer",
                LocalDateTime.now(),
                items,
                "NEW"
        );

        // Total = (2*10) + (3*20) + (1*50) = 20 + 60 + 50 = 130
        assertEquals(new BigDecimal("130.00"), order.totalValue());
        assertEquals(3, order.itemCount());
    }

    @Test
    void testMessageChannelSend() {
        String testJson = """
            {
              "orderId": "CHANNEL-TEST",
              "customerId": "CUST-001",
              "customerName": "Channel Test",
              "orderDate": "2024-01-15T10:30:00",
              "status": "NEW",
              "lineItems": [
                {
                  "sku": "TEST-SKU",
                  "productName": "Test Item",
                  "quantity": 1,
                  "unitPrice": 10.00
                }
              ]
            }
            """;

        var message = MessageBuilder
                .withPayload(testJson)
                .setHeader("source", "test")
                .build();

        // Send should succeed
        boolean sent = inboundChannel.send(message, 1000);
        assertTrue(sent, "Message should be sent to channel");
    }
}
