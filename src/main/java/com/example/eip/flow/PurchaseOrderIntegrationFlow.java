package com.example.eip.flow;

import com.example.eip.domain.LineItem;
import com.example.eip.domain.ProcessedLineItem;
import com.example.eip.domain.PurchaseOrder;
import com.example.eip.transformer.JsonToPurchaseOrderTransformer;
import com.example.eip.transformer.LineItemEnricher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.aggregator.DefaultAggregatingMessageGroupProcessor;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;

import java.util.List;

/**
 * Main Purchase Order Integration Flow.
 *
 * This flow demonstrates core EIP patterns:
 *
 * 1. TRANSFORMER - Convert JSON string to PurchaseOrder object
 * 2. SPLITTER - Break PurchaseOrder into individual LineItems
 * 3. ENRICHER - Add processing metadata to each LineItem
 * 4. AGGREGATOR - Collect processed LineItems back into a list
 * 5. HANDLER - Output the final result
 *
 * The flow receives messages from the inbound channel, which can be
 * fed by multiple sources (file adapter, REST controller, etc.).
 */
@Configuration
public class PurchaseOrderIntegrationFlow {

    private final MessageChannel inboundChannel;
    private final JsonToPurchaseOrderTransformer jsonTransformer;
    private final LineItemEnricher lineItemEnricher;

    public PurchaseOrderIntegrationFlow(
            @Qualifier("inboundChannel") MessageChannel inboundChannel,
            JsonToPurchaseOrderTransformer jsonTransformer,
            LineItemEnricher lineItemEnricher) {
        this.inboundChannel = inboundChannel;
        this.jsonTransformer = jsonTransformer;
        this.lineItemEnricher = lineItemEnricher;
    }

    /**
     * Main order processing integration flow.
     *
     * Pattern sequence:
     * inbound -> transform -> split -> enrich -> aggregate -> handle
     */
    @Bean
    public IntegrationFlow orderProcessingFlow() {
        return IntegrationFlow
                // Listen on the inbound channel for JSON strings
                .from(inboundChannel)

                // Log receipt of message
                .log(msg -> "=== Received order for processing ===")

                // TRANSFORMER: JSON String -> PurchaseOrder
                .transform(jsonTransformer)

                // Log the transformed order
                .<PurchaseOrder>handle((order, headers) -> {
                    System.out.println("Processing order: " + order.orderId());
                    System.out.println("  Customer: " + order.customerName());
                    System.out.println("  Line items: " + order.itemCount());
                    System.out.println("  Total value: $" + order.totalValue());
                    return order;
                })

                // SPLITTER: PurchaseOrder -> List<LineItem>
                // Each LineItem becomes a separate message
                .<PurchaseOrder, List<LineItem>>transform(PurchaseOrder::lineItems)
                .split()

                // Add original order ID to headers for tracking
                .enrichHeaders(h -> h.headerExpression("originalOrderId",
                        "headers['correlationId'] != null ? headers['correlationId'].toString().substring(0,8) : 'ORDER'"))

                // Log each line item
                .<LineItem>handle((lineItem, headers) -> {
                    System.out.println("  Processing line item: " + lineItem.sku());
                    return MessageBuilder.withPayload(lineItem)
                            .copyHeaders(headers)
                            .build();
                })

                // ENRICHER/TRANSFORMER: LineItem -> ProcessedLineItem
                .<Message<LineItem>, ProcessedLineItem>transform(msg -> {
                    LineItem item = msg.getPayload();
                    String orderId = (String) msg.getHeaders().get("originalOrderId");
                    return ProcessedLineItem.fromLineItem(item, orderId != null ? orderId : "UNKNOWN");
                })

                // AGGREGATOR: Collect all ProcessedLineItems back into a list
                // The aggregator knows messages belong together via correlationId
                .aggregate(aggregator -> aggregator
                        .outputProcessor(new DefaultAggregatingMessageGroupProcessor())
                        .correlationStrategy(msg -> msg.getHeaders().get("correlationId"))
                        .releaseStrategy(group -> group.size() == group.getSequenceSize())
                        .expireGroupsUponCompletion(true))

                // Final handler: Process the aggregated result
                .<List<ProcessedLineItem>>handle((processedItems, headers) -> {
                    System.out.println("\n=== Order Processing Complete ===");
                    System.out.println("Processed " + processedItems.size() + " line items:");
                    processedItems.forEach(item ->
                            System.out.println("  - " + item.sku() + ": " + item.quantity() +
                                    " x $" + item.unitPrice() + " = $" + item.totalPrice())
                    );

                    // Calculate order total
                    var total = processedItems.stream()
                            .map(ProcessedLineItem::totalPrice)
                            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
                    System.out.println("Order Total: $" + total);
                    System.out.println("================================\n");

                    return null; // End of flow
                })

                .get();
    }

    /**
     * Alternative simplified flow showing minimal EIP patterns.
     *
     * This demonstrates a simpler approach without aggregation.
     */
    // @Bean
    public IntegrationFlow simpleOrderFlow() {
        return IntegrationFlow
                .from("simpleInboundChannel")

                // Transform JSON to object
                .transform(jsonTransformer)

                // Split into line items
                .<PurchaseOrder, List<LineItem>>transform(PurchaseOrder::lineItems)
                .split()

                // Process each line item
                .<LineItem>handle((item, headers) -> {
                    System.out.println("Got line item: " + item.sku() +
                            " - " + item.productName() +
                            " (qty: " + item.quantity() + ")");
                    return null;
                })

                .get();
    }
}
