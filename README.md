# Spring Integration EIP - Enterprise Integration Patterns

A Spring Boot application demonstrating Enterprise Integration Patterns (EIP) for purchase order processing using Spring Integration.

## Overview

This project implements core Enterprise Integration Patterns from the seminal book by Gregor Hohpe and Bobby Woolf. It showcases how Spring Integration provides a lightweight, embeddable integration framework with clean, idiomatic Spring APIs that map directly to EIP concepts.

## Enterprise Integration Patterns Demonstrated

| Pattern | Implementation | Description |
|---------|---------------|-------------|
| **File Inbound Adapter** | `FileInboundFlow` | Polls a directory for new JSON files |
| **Message Channel** | `IntegrationChannelConfig` | Pipes connecting components together |
| **Transformer** | `JsonToPurchaseOrderTransformer` | Converts JSON strings to domain objects |
| **Splitter** | `PurchaseOrderIntegrationFlow` | Breaks purchase orders into line items |
| **Aggregator** | `PurchaseOrderIntegrationFlow` | Combines processed line items back together |
| **Content Enricher** | `LineItemEnricher` | Adds processing metadata to messages |
| **Error Channel** | `ErrorHandlingFlow` | Centralized error handling |
| **Wire Tap** | `AuditFlow` | Captures messages for auditing |

## Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         MESSAGE SOURCES                                  │
├─────────────────────────────────────────────────────────────────────────┤
│  ┌──────────────────┐        ┌──────────────────┐                       │
│  │ File Inbound     │        │ REST Controller  │                       │
│  │ Adapter          │        │ /api/orders      │                       │
│  │ (polls *.json)   │        │ (HTTP upload)    │                       │
│  └────────┬─────────┘        └────────┬─────────┘                       │
│           │                           │                                  │
│           └───────────┬───────────────┘                                  │
│                       ▼                                                  │
│              ┌────────────────┐                                          │
│              │ Inbound Channel│ ◄─── JSON String                        │
│              └────────┬───────┘                                          │
│                       │                                                  │
├───────────────────────┼─────────────────────────────────────────────────┤
│                       ▼                    PROCESSING FLOW               │
│              ┌────────────────┐                                          │
│              │  TRANSFORMER   │ JSON String → PurchaseOrder              │
│              └────────┬───────┘                                          │
│                       │                                                  │
│                       ▼                                                  │
│              ┌────────────────┐                                          │
│              │   SPLITTER     │ PurchaseOrder → List<LineItem>          │
│              └────────┬───────┘                                          │
│                       │                                                  │
│           ┌───────────┼───────────┐                                      │
│           ▼           ▼           ▼                                      │
│      ┌─────────┐ ┌─────────┐ ┌─────────┐                                │
│      │LineItem │ │LineItem │ │LineItem │                                │
│      └────┬────┘ └────┬────┘ └────┬────┘                                │
│           │           │           │                                      │
│           ▼           ▼           ▼                                      │
│      ┌─────────┐ ┌─────────┐ ┌─────────┐                                │
│      │ENRICHER │ │ENRICHER │ │ENRICHER │                                │
│      └────┬────┘ └────┬────┘ └────┬────┘                                │
│           │           │           │                                      │
│           └───────────┼───────────┘                                      │
│                       ▼                                                  │
│              ┌────────────────┐                                          │
│              │  AGGREGATOR    │ List<ProcessedLineItem>                 │
│              └────────┬───────┘                                          │
│                       │                                                  │
│                       ▼                                                  │
│              ┌────────────────┐                                          │
│              │   HANDLER      │ Final processing & output               │
│              └────────────────┘                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

## Project Structure

```
Project_SpringIntegrationEIP/
├── pom.xml
├── purchase-orders/              # Directory watched by file adapter
│   ├── order-1001.json
│   ├── order-1002.json
│   └── order-1003.json
└── src/
    ├── main/
    │   ├── java/com/example/eip/
    │   │   ├── EipApplication.java
    │   │   ├── config/
    │   │   │   └── IntegrationChannelConfig.java
    │   │   ├── controller/
    │   │   │   └── PurchaseOrderController.java
    │   │   ├── domain/
    │   │   │   ├── LineItem.java
    │   │   │   ├── ProcessedLineItem.java
    │   │   │   └── PurchaseOrder.java
    │   │   ├── flow/
    │   │   │   ├── AuditFlow.java
    │   │   │   ├── ErrorHandlingFlow.java
    │   │   │   ├── FileInboundFlow.java
    │   │   │   └── PurchaseOrderIntegrationFlow.java
    │   │   └── transformer/
    │   │       ├── JsonToPurchaseOrderTransformer.java
    │   │       └── LineItemEnricher.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/example/eip/
            └── EipApplicationTests.java
```

## Prerequisites

- Java 24 (with preview features)
- Maven 3.8+

## Quick Start

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Watch the console** - The application will automatically process JSON files in the `purchase-orders/` directory.

## Usage

### File-Based Processing

Drop JSON purchase order files into the `purchase-orders/` directory. The file adapter polls every 5 seconds and processes any `*.json` files.

Example file (`order-1004.json`):
```json
{
  "orderId": "PO-1004",
  "customerId": "CUST-004",
  "customerName": "New Customer",
  "orderDate": "2024-01-20T12:00:00",
  "status": "NEW",
  "lineItems": [
    {
      "sku": "ITEM-001",
      "productName": "Sample Product",
      "quantity": 3,
      "unitPrice": 25.00
    }
  ]
}
```

### HTTP Upload

Submit orders via REST API:

```bash
# Upload a JSON file
curl -X POST http://localhost:8080/api/orders/upload \
  -F "file=@purchase-orders/order-1001.json"

# Submit JSON directly
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "PO-HTTP-001",
    "customerId": "CUST-001",
    "customerName": "HTTP Customer",
    "orderDate": "2024-01-20T10:00:00",
    "status": "NEW",
    "lineItems": [
      {"sku": "SKU-001", "productName": "Product", "quantity": 1, "unitPrice": 99.99}
    ]
  }'

# Health check
curl http://localhost:8080/api/orders/health
```

## Sample Output

```
=== Received order for processing ===
Transformed JSON to PurchaseOrder: PO-1001
Processing order: PO-1001
  Customer: Acme Corporation
  Line items: 3
  Total value: $749.83
  Processing line item: WIDGET-001
  Enriched line item: WIDGET-001 -> PROCESSED
  Processing line item: GADGET-002
  Enriched line item: GADGET-002 -> PROCESSED
  Processing line item: GIZMO-003
  Enriched line item: GIZMO-003 -> PROCESSED

=== Order Processing Complete ===
Processed 3 line items:
  - WIDGET-001: 10 x $29.99 = $299.90
  - GADGET-002: 5 x $49.99 = $249.95
  - GIZMO-003: 2 x $99.99 = $199.98
Order Total: $749.83
================================
```

## Key Concepts

### Message Channels
Channels are the "pipes" in a pipes-and-filters architecture. They decouple message producers from consumers:

```java
@Bean
public MessageChannel inboundChannel() {
    return new DirectChannel();
}
```

### Integration Flows
Flows define the processing pipeline using a fluent DSL:

```java
IntegrationFlow.from(inboundChannel)
    .transform(jsonTransformer)
    .split()
    .aggregate()
    .handle(...)
    .get();
```

### Splitter & Aggregator
- **Splitter**: Breaks a single message into multiple messages
- **Aggregator**: Combines multiple messages back into one

### Transformers
Convert message payloads from one format to another:
- File → String
- JSON String → Domain Object

## Configuration

Key properties in `application.properties`:

```properties
# Directory to watch for purchase orders
eip.purchase-orders.directory=./purchase-orders

# Enable debug logging for Spring Integration
logging.level.org.springframework.integration=DEBUG
```

## Testing

Run the test suite:

```bash
mvn test
```

The tests verify:
- Context loads correctly
- JSON transformation works
- Domain calculations are correct
- Message channel operations succeed

## Why Spring Integration?

From the transcript:
> "No golf games required. This will work on your machine, in your infrastructure tonight if you wanted to. You don't have to schedule a meeting."

Unlike traditional ESBs (MuleSoft, BizTalk, Axway), Spring Integration:
- Is lightweight and embeddable
- Requires no external broker for simple flows
- Uses clean, idiomatic Spring APIs
- Maps 1:1 to EIP pattern vocabulary
- Works with any messaging technology (Kafka, RabbitMQ, Pulsar, etc.)

## Further Reading

- [Enterprise Integration Patterns](https://www.enterpriseintegrationpatterns.com/) - The book
- [Spring Integration Reference](https://docs.spring.io/spring-integration/reference/)
- [Spring Integration DSL](https://docs.spring.io/spring-integration/docs/current/reference/html/dsl.html)

## License

Educational project - use freely for learning purposes.
