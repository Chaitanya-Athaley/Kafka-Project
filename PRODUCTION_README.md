# Kafka Spring Boot Order Service - Production Ready

## Overview
A production-grade Spring Boot 3.2 application for order management with Apache Kafka integration, complete with resilience patterns, comprehensive logging, monitoring, and testing.

## Technology Stack
- **Java 17**
- **Spring Boot 3.2.x**
- **Apache Kafka** (Confluent 7.4.0)
- **Maven**
- **Docker Compose**
- **Resilience4j** (Circuit Breaker, Retry)
- **SpringDoc OpenAPI** (Swagger UI)
- **Spring Boot Actuator** (Health checks, Metrics)

## Key Features

### 1. **Production-Ready Code**
- Global exception handler with structured error responses
- Input validation using Jakarta Validation
- API versioning (`/api/v1/orders`)
- Standardized JSON response format with `ApiResponse` wrapper
- Comprehensive logging with SLF4J and Logback

### 2. **Resilience & Fault Tolerance**
- **Circuit Breaker**: Prevents cascading failures with configurable thresholds
- **Retry Logic**: Exponential backoff with configurable attempts
- **Dead Letter Queue (DLQ)**: Failed messages sent to `order-events-dlq` for manual review
- Graceful degradation on Kafka producer failures

### 3. **Monitoring & Observability**
- Spring Boot Actuator endpoints:
  - `/actuator/health` - Application health
  - `/actuator/metrics` - Application metrics
  - `/actuator/prometheus` - Prometheus metrics export
- Structured logging with timestamps, thread info, and log levels
- Async file appender for non-blocking I/O

### 4. **API Documentation**
- **Swagger UI** available at `http://localhost:8081/api/swagger-ui.html`
- OpenAPI 3.0 specification at `/api/v3/api-docs`
- Annotated endpoints with descriptions and response codes

### 5. **Configuration Profiles**
- **Default (Dev)**: Debug logging, local Kafka, Swagger enabled
- **Production**: Optimized logging, external Kafka, Swagger disabled, environment variables support

### 6. **Testing**
- Unit tests using Mockito and AssertJ
- Integration tests with embedded Kafka
- Test profile with isolated Kafka consumer groups

## Project Structure

```
src/main/java/com/example/kafka/
├── KafkaProjectApplication.java      # Main Spring Boot app
├── config/
│   ├── KafkaTopicConfig.java         # Kafka topics (order-events, order-events-dlq)
│   └── ResilienceConfig.java         # Resilience4j configuration
├── controller/
│   ├── OrderController.java          # REST API endpoints
│   └── GlobalExceptionHandler.java   # Centralized exception handling
├── service/
│   └── OrderService.java             # Business logic layer
├── producer/
│   └── OrderProducer.java            # Kafka producer with resilience
├── consumer/
│   └── OrderConsumer.java            # Kafka consumer with DLQ handling
├── dto/
│   ├── OrderEventRequest.java        # Validated request DTO
│   ├── OrderEvent.java               # Kafka event model
│   └── ApiResponse.java              # Standardized API response
└── exception/
    ├── OrderException.java
    └── KafkaProducerException.java

src/main/resources/
├── application.yml                   # Default configuration (dev)
├── application-prod.yml              # Production configuration
└── logback-spring.xml                # Logging configuration
```

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- Windows 11 (or any OS with Docker support)

### Build the Project

```bash
cd J:\Chaitanya\code\eclipse-workspace\Kafka-Project
mvn clean install
```

### Start Kafka & Kafka UI

```bash
docker compose down && docker compose up -d
```

Verify services are running:
```bash
docker compose ps
```

Expected output:
- `kafka-project-zookeeper-1` - RUNNING
- `kafka-project-kafka-1` - RUNNING
- `kafka-project-kafka-ui-1` - RUNNING

### Run the Application

**Development Mode:**
```bash
mvn spring-boot:run
```

**Production Mode:**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

Or package and run:
```bash
mvn clean package
java -Dspring.profiles.active=prod -jar target/kafka-project-0.0.1-SNAPSHOT.jar
```

### API Endpoints

#### Create Order
```bash
curl -X POST http://localhost:8081/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-001",
    "product": "Widget",
    "quantity": 10,
    "status": "NEW",
    "customerId": "CUST-001"
  }'
```

**Response (202 Accepted):**
```json
{
  "success": true,
  "message": "Order created and queued for processing",
  "data": {
    "orderId": "ORD-001",
    "product": "Widget",
    "quantity": 10,
    "status": "PENDING",
    "customerId": "CUST-001",
    "createdAt": "2026-05-25T08:30:00",
    "version": 1
  },
  "timestamp": "2026-05-25T08:30:00.123"
}
```

### Monitoring

#### Swagger UI
- **URL:** `http://localhost:8081/api/swagger-ui.html`
- Interactive API documentation with try-it-out functionality

#### Health Check
```bash
curl http://localhost:8081/api/actuator/health
```

#### Metrics
```bash
curl http://localhost:8081/api/actuator/metrics
```

#### Kafka UI
- **URL:** `http://localhost:8080`
- **Cluster:** local
- **Topics:** order-events, order-events-dlq

## Logging

### Log Locations
- **Console:** Real-time output in terminal
- **File:** `logs/application.log` (dev) or `/var/log/application/kafka-order-service.log` (prod)

### Log Levels by Profile

**Development:**
- Root: INFO
- `com.example.kafka`: DEBUG
- `org.springframework.kafka`: INFO

**Production:**
- Root: WARN
- `com.example.kafka`: INFO
- `org.springframework.kafka`: WARN

## Configuration Reference

### Kafka Settings

| Property | Dev | Prod | Description |
|----------|-----|------|-------------|
| bootstrap-servers | localhost:29092 | kafka:9092 | Kafka broker connection |
| producer.acks | N/A | all | Ensures all replicas acknowledge |
| producer.retries | 3 | 5 | Producer retry attempts |
| consumer.concurrency | 3 | 10 | Parallel consumer threads |
| Topics | order-events (3p), order-events-dlq (1p) | Same | Main and dead-letter queues |

### Resilience Settings

| Component | Threshold | Timeout | Recovery |
|-----------|-----------|---------|----------|
| Circuit Breaker | 50% failure rate | 10s (30s prod) | Half-open after timeout |
| Retry | 3 attempts (5 prod) | 500ms backoff | Exponential with 2x multiplier |

## Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=OrderServiceTest

# Run with coverage (requires plugin)
mvn test jacoco:report
```

## Docker Deployment

### Build Docker Image
```bash
mvn clean package -DskipTests
docker build -t kafka-order-service:1.0.0 .
```

### Run in Docker (Production)
```bash
docker run -d \
  --name kafka-order-service \
  -p 8081:8081 \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
  -e SPRING_PROFILES_ACTIVE=prod \
  --network kafka-project_default \
  kafka-order-service:1.0.0
```

## Troubleshooting

### Issue: "Connection to broker could not be established"
**Solution:** Ensure Docker Compose is running and Kafka is accessible
```bash
docker compose logs --tail=50 kafka
```

### Issue: "Order ID cannot be blank"
**Solution:** Validation failed. Ensure all required fields are provided:
```json
{
  "orderId": "ORD-123",      // Required, 3-50 chars
  "product": "Widget",        // Required, 2-100 chars
  "quantity": 10,             // Required, >= 1
  "status": "NEW"             // Required
}
```

### Issue: Kafka UI shows no topics
**Solution:** 
1. Verify Kafka container is running: `docker compose ps`
2. Check Kafka logs: `docker compose logs kafka`
3. Restart services: `docker compose down && docker compose up -d`

## Best Practices Implemented

✅ **Exception Handling:** Global exception handler with proper HTTP status codes  
✅ **Validation:** Input validation at API boundary  
✅ **Logging:** Structured logging with correlation IDs  
✅ **Monitoring:** Health checks and metrics endpoints  
✅ **Resilience:** Circuit breaker, retry, and DLQ patterns  
✅ **Testing:** Unit and integration tests  
✅ **Documentation:** API docs via Swagger/OpenAPI  
✅ **Configuration:** Environment-based profiles  
✅ **Performance:** Async producers, batch processing, compression  
✅ **Security:** Input validation, error message sanitization  

## Performance Tuning

### Producer Optimization
- `linger.ms: 100` - Wait up to 100ms to batch records
- `batch.size: 32768` - Batch size in bytes (prod: 65536)
- `compression.type: snappy` (prod only) - Reduce network I/O

### Consumer Optimization
- `fetch.min.bytes: 1024` - Minimum bytes to fetch at once
- `fetch.max.wait.ms: 500` - Max wait time for fetch request
- `concurrency: 10` (prod) - Parallel threads per container

## Production Checklist

- [ ] Set environment variables for Kafka brokers
- [ ] Configure external logging (e.g., ELK stack)
- [ ] Set up monitoring and alerting
- [ ] Configure secrets management for sensitive data
- [ ] Enable HTTPS/TLS for external APIs
- [ ] Implement API rate limiting
- [ ] Configure auto-scaling policies
- [ ] Set up database for idempotency/audit logs
- [ ] Test failure scenarios (broker down, network issues)
- [ ] Load test and performance tune
- [ ] Document runbooks and playbooks

## Contributing

1. Follow the code structure
2. Add tests for new features
3. Update API documentation
4. Test with both dev and prod profiles

## License

Proprietary - All Rights Reserved

## Support

For issues or questions, contact: devops@example.com
