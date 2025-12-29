# Changelog

All notable changes to the Spring Integration EIP project are documented here.

## [1.0.0] - 2024-01-20

### Added

#### Core Domain
- `PurchaseOrder` record - Main domain object with order details and line items
- `LineItem` record - Individual items within a purchase order
- `ProcessedLineItem` record - Enriched line item with processing metadata

#### Integration Flows
- `FileInboundFlow` - Polls directory for JSON files, transforms to string, sends to channel
- `PurchaseOrderIntegrationFlow` - Main processing pipeline with split/aggregate pattern
- `ErrorHandlingFlow` - Centralized error handling on errorChannel
- `AuditFlow` - Wire tap pattern for message auditing

#### Message Channels
- `inboundChannel` - Direct channel for receiving JSON strings
- `processedOrdersChannel` - Channel for completed orders
- `lineItemsChannel` - Channel for split line items
- `customErrorChannel` - Custom error handling channel
- `auditChannel` - Publish-subscribe channel for auditing

#### Transformers
- `JsonToPurchaseOrderTransformer` - Converts JSON strings to PurchaseOrder objects
- `LineItemEnricher` - Adds processing metadata to line items

#### REST API
- `POST /api/orders/upload` - File upload endpoint
- `POST /api/orders` - JSON body submission
- `GET /api/orders/health` - Health check endpoint

#### Configuration
- `application.properties` - Configurable polling directory and logging
- `IntegrationChannelConfig` - Channel bean definitions

#### Sample Data
- `order-1001.json` - Acme Corporation order (3 items)
- `order-1002.json` - TechStart Inc. order (4 items, high value)
- `order-1003.json` - Global Supplies order (2 items)

#### Testing
- `EipApplicationTests` - Unit tests for transformers and domain objects

#### Documentation
- `README.md` - Project overview and architecture
- `USAGE.md` - Detailed usage guide
- `CLAUDE.md` - AI assistant instructions

### EIP Patterns Implemented

| Pattern | Status | Component |
|---------|--------|-----------|
| File Inbound Adapter | ✅ | `FileInboundFlow` |
| Message Channel | ✅ | `IntegrationChannelConfig` |
| Transformer | ✅ | `JsonToPurchaseOrderTransformer` |
| Splitter | ✅ | `PurchaseOrderIntegrationFlow` |
| Aggregator | ✅ | `PurchaseOrderIntegrationFlow` |
| Content Enricher | ✅ | `LineItemEnricher` |
| Error Channel | ✅ | `ErrorHandlingFlow` |
| Wire Tap | ✅ | `AuditFlow` |

### Technical Details
- Java 24 with preview features
- Spring Boot 3.4.1
- Spring Integration 6.x
- Jackson for JSON processing
- Awaitility for async testing
