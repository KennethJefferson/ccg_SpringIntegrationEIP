# CLAUDE.md - AI Assistant Instructions

## Project Overview

This is a Spring Integration project demonstrating Enterprise Integration Patterns (EIP) for purchase order processing. It was created based on course transcripts teaching Spring Integration fundamentals.

## Tech Stack

- **Java**: 24 (with preview features enabled)
- **Spring Boot**: 3.4.1
- **Spring Integration**: File adapters, channels, transformers, splitter/aggregator
- **Build Tool**: Maven

## Key Concepts

### Enterprise Integration Patterns (EIP)
This project implements patterns from the book by Gregor Hohpe and Bobby Woolf:
- **Inbound Adapter**: Reads from external systems (file system in this case)
- **Message Channel**: Pipes connecting components
- **Transformer**: Converts message formats
- **Splitter**: Breaks one message into many
- **Aggregator**: Combines many messages into one
- **Error Channel**: Centralized error handling

### Architecture
```
File System → File Adapter → Channel → Transform → Split → Enrich → Aggregate → Handle
     OR
HTTP Upload → Controller → Channel → (same flow)
```

## Directory Structure

```
src/main/java/com/example/eip/
├── EipApplication.java          # Main entry point
├── config/                      # Channel definitions
├── controller/                  # REST endpoints
├── domain/                      # Data records
├── flow/                        # Integration flows
└── transformer/                 # Message transformers
```

## Important Files

- `FileInboundFlow.java` - Watches `purchase-orders/` directory for JSON files
- `PurchaseOrderIntegrationFlow.java` - Main processing pipeline
- `IntegrationChannelConfig.java` - Defines message channels
- `application.properties` - Configuration including poll directory

## Running the Project

```bash
# Standard run
mvn spring-boot:run

# With debug logging
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.org.springframework.integration=DEBUG"

# Build JAR
mvn clean package
java --enable-preview -jar target/spring-integration-eip-1.0.0.jar
```

## Testing

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=EipApplicationTests
```

## Common Modifications

### Change Polling Interval
In `FileInboundFlow.java`:
```java
Pollers.fixedDelay(Duration.ofSeconds(10))  // Change from 5 to 10 seconds
```

### Add New Input Source
Create a new flow that sends to `inboundChannel`:
```java
@Bean
public IntegrationFlow newSourceFlow() {
    return IntegrationFlow
        .from(/* new adapter */)
        .channel(inboundChannel)
        .get();
}
```

### Add Processing Step
Insert in `PurchaseOrderIntegrationFlow`:
```java
.transform(jsonTransformer)
.filter(...)  // Add new step
.split()
```

## Patterns Not Yet Implemented

These could be added as extensions:
- Router (content-based routing)
- Service Activator (calling external services)
- Gateway (request-reply pattern)
- Recipient List (multiple destinations)
- Claim Check (large message handling)

## Debugging Tips

1. Enable DEBUG logging for Spring Integration
2. Add `.log()` steps in integration flows
3. Check error channel for failed messages
4. Verify JSON format matches domain records

## Dependencies

Key dependencies in `pom.xml`:
- `spring-boot-starter-integration`
- `spring-integration-file`
- `spring-integration-http`
- `jackson-databind` (via spring-boot-starter-web)

## Notes from Course

> "No golf games required. This will work on your machine, in your infrastructure tonight if you wanted to."

The instructor emphasized that Spring Integration is:
- Lightweight and embeddable (unlike traditional ESBs)
- Uses clean Spring idioms that map 1:1 to EIP concepts
- Requires no external broker for simple flows
- Can integrate with any messaging technology (Kafka, RabbitMQ, Pulsar)
