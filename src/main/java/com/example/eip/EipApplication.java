package com.example.eip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Integration EIP Application
 *
 * Demonstrates Enterprise Integration Patterns including:
 * - File Inbound Adapters (polling file system for new files)
 * - Message Channels (pipes connecting components)
 * - Transformers (File to String, JSON to Object)
 * - Splitters (breaking purchase orders into line items)
 * - Aggregators (combining line items back together)
 * - Integration Flows (orchestrating the processing pipeline)
 *
 * Based on the Enterprise Integration Patterns book by Gregor Hohpe and Bobby Woolf.
 */
@SpringBootApplication
public class EipApplication {

    public static void main(String[] args) {
        SpringApplication.run(EipApplication.class, args);
    }
}
