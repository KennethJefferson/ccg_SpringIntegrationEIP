package com.example.eip.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.PublishSubscribeChannel;
import org.springframework.messaging.MessageChannel;

/**
 * Configuration for Message Channels.
 *
 * In Enterprise Integration Patterns, channels are the "pipes" that
 * connect components together. They provide decoupling between
 * message producers and consumers.
 *
 * Channel Types:
 * - DirectChannel: Point-to-point, synchronous dispatch
 * - PublishSubscribeChannel: Multiple subscribers receive each message
 * - QueueChannel: Asynchronous with buffering (not shown here)
 * - PriorityChannel: Messages ordered by priority (not shown here)
 */
@Configuration
public class IntegrationChannelConfig {

    /**
     * Inbound channel for receiving purchase order JSON strings.
     *
     * Multiple sources can send to this channel:
     * - File Inbound Adapter (reads from file system)
     * - REST Controller (receives HTTP uploads)
     *
     * The purchase order integration flow listens on this channel.
     */
    @Bean
    public MessageChannel inboundChannel() {
        DirectChannel channel = new DirectChannel();
        channel.setComponentName("inboundChannel");
        return channel;
    }

    /**
     * Channel for processed purchase orders.
     *
     * After the main integration flow processes orders,
     * results are sent to this channel for downstream handling.
     */
    @Bean
    public MessageChannel processedOrdersChannel() {
        DirectChannel channel = new DirectChannel();
        channel.setComponentName("processedOrdersChannel");
        return channel;
    }

    /**
     * Channel for split line items.
     *
     * When a purchase order is split into line items,
     * each line item is sent to this channel for individual processing.
     */
    @Bean
    public MessageChannel lineItemsChannel() {
        DirectChannel channel = new DirectChannel();
        channel.setComponentName("lineItemsChannel");
        return channel;
    }

    /**
     * Error channel for handling integration errors.
     *
     * Spring Integration automatically creates an 'errorChannel' bean,
     * but we can customize it here. All errors in integration flows
     * can be routed to this channel for centralized error handling.
     */
    @Bean
    public MessageChannel customErrorChannel() {
        PublishSubscribeChannel channel = new PublishSubscribeChannel();
        channel.setComponentName("customErrorChannel");
        return channel;
    }

    /**
     * Audit channel for logging all processed messages.
     *
     * Uses PublishSubscribeChannel so multiple handlers can
     * receive the same message (e.g., logging + metrics + archival).
     */
    @Bean
    public MessageChannel auditChannel() {
        PublishSubscribeChannel channel = new PublishSubscribeChannel();
        channel.setComponentName("auditChannel");
        return channel;
    }
}
