# Usage Guide - Spring Integration EIP

## Getting Started

### 1. Start the Application

```bash
# From project directory
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java --enable-preview -jar target/spring-integration-eip-1.0.0.jar
```

### 2. Watch the Console

On startup, you'll see Spring Integration initialize the flows:
```
Processing file: order-1001.json
=== Received order for processing ===
...
```

## Processing Methods

### Method 1: Drop Files into Directory

The simplest way to process orders:

1. Create a JSON file following the purchase order schema
2. Copy/move it to the `purchase-orders/` directory
3. Watch the console for processing output

```bash
# Copy a new order
cp my-new-order.json purchase-orders/

# Or create one directly
cat > purchase-orders/order-1004.json << 'EOF'
{
  "orderId": "PO-1004",
  "customerId": "CUST-004",
  "customerName": "New Customer Corp",
  "orderDate": "2024-01-20T12:00:00",
  "status": "NEW",
  "lineItems": [
    {
      "sku": "NEW-SKU-001",
      "productName": "New Product",
      "quantity": 10,
      "unitPrice": 15.99
    }
  ]
}
EOF
```

### Method 2: HTTP File Upload

Upload JSON files via the REST API:

```bash
# Using curl
curl -X POST http://localhost:8080/api/orders/upload \
  -F "file=@path/to/order.json"

# Using HTTPie
http -f POST localhost:8080/api/orders/upload file@order.json

# Response:
# {
#   "status": "accepted",
#   "message": "Order submitted for processing",
#   "filename": "order.json"
# }
```

### Method 3: HTTP JSON Body

Send JSON directly without a file:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "PO-HTTP-001",
    "customerId": "CUST-HTTP",
    "customerName": "HTTP Customer",
    "orderDate": "2024-01-20T10:00:00",
    "status": "NEW",
    "lineItems": [
      {
        "sku": "HTTP-SKU-001",
        "productName": "API Product",
        "quantity": 5,
        "unitPrice": 49.99
      }
    ]
  }'
```

## Purchase Order Schema

```json
{
  "orderId": "string (required)",
  "customerId": "string (required)",
  "customerName": "string (required)",
  "orderDate": "ISO datetime string (required)",
  "status": "string (optional, default: NEW)",
  "lineItems": [
    {
      "sku": "string (required)",
      "productName": "string (required)",
      "quantity": "integer (required)",
      "unitPrice": "decimal (required)"
    }
  ]
}
```

## Monitoring

### Health Check

```bash
curl http://localhost:8080/api/orders/health

# Response:
# {
#   "status": "UP",
#   "service": "Purchase Order Integration",
#   "channels": {
#     "inbound": "active"
#   }
# }
```

### Log Levels

Enable detailed logging in `application.properties`:

```properties
# See all Spring Integration activity
logging.level.org.springframework.integration=DEBUG

# See file adapter polling
logging.level.org.springframework.integration.file=DEBUG

# See application processing
logging.level.com.example.eip=DEBUG
```

## Understanding the Output

### Normal Processing

```
Processing file: order-1001.json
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

### Error Output

```
=== INTEGRATION ERROR ===
Error type: MessageTransformationException
Message: Failed to parse PurchaseOrder from JSON
Failed message payload type: String
Root cause: JsonParseException - Unexpected character
=========================
```

## Common Tasks

### Add More Sample Orders

Create files in `purchase-orders/` with unique names:

```bash
for i in {1004..1010}; do
  cat > purchase-orders/order-$i.json << EOF
{
  "orderId": "PO-$i",
  "customerId": "CUST-AUTO",
  "customerName": "Auto Generated $i",
  "orderDate": "2024-01-20T12:00:00",
  "status": "NEW",
  "lineItems": [
    {"sku": "AUTO-$i", "productName": "Auto Item", "quantity": $((RANDOM % 10 + 1)), "unitPrice": $((RANDOM % 100 + 10)).99}
  ]
}
EOF
done
```

### Change Polling Interval

Edit `FileInboundFlow.java`:

```java
// Poll every 10 seconds instead of 5
e -> e.poller(Pollers.fixedDelay(Duration.ofSeconds(10)))

// Poll every minute
e -> e.poller(Pollers.fixedDelay(Duration.ofMinutes(1)))
```

### Change Watch Directory

Edit `application.properties`:

```properties
eip.purchase-orders.directory=/path/to/your/orders
```

## Extending the Application

### Add New Input Source

Create a new flow that sends to the inbound channel:

```java
@Bean
public IntegrationFlow kafkaInboundFlow() {
    return IntegrationFlow
        .from(Kafka.messageDrivenChannelAdapter(...))
        .channel(inboundChannel)
        .get();
}
```

### Add Processing Step

Insert steps in `PurchaseOrderIntegrationFlow`:

```java
// Add validation after transformation
.transform(jsonTransformer)
.<PurchaseOrder>filter(order -> order.lineItems().size() > 0,
    f -> f.discardChannel("invalidOrdersChannel"))
```

### Add Output Destination

After aggregation, route to output:

```java
.aggregate(...)
.channel("processedOrdersChannel")
```

Then create a flow that writes to database, Kafka, etc.

## Troubleshooting

### Files Not Being Processed

1. Check file extension is `.json`
2. Verify directory path in `application.properties`
3. Check file permissions
4. Look for errors in console

### JSON Parse Errors

1. Validate JSON syntax (use `jq` or online validator)
2. Check date format: `"2024-01-20T10:30:00"`
3. Ensure all required fields present

### Channel Send Failures

1. Check channel is properly configured
2. Verify no circular dependencies
3. Look for blocked consumers

### Application Won't Start

1. Check Java version: `java -version` (needs 24+)
2. Verify Maven dependencies downloaded
3. Check port 8080 is available
