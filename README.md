# Kafka Spring Boot Example

Spring Boot 3.2 example application with Apache Kafka integration and Kafka UI.

## Overview

This project demonstrates a Spring Boot REST API that publishes order events to Kafka. It includes:

- Spring Boot web application with a POST order endpoint
- Kafka producer and topic integration
- Resilience4j retry and circuit breaker support
- OpenAPI/Swagger documentation using Springdoc
- Docker support via `Dockerfile` and `docker-compose.yml`

## Prerequisites

For local development:

- Java 17
- Maven 3.9+ or compatible Maven installation
- Docker Desktop or Docker Engine with Docker Compose support (recommended)

If you want to run the app without Docker, you still need a Kafka broker available on `localhost:29092`.

## Why this project includes `Dockerfile` and `docker-compose.yml`

- `Dockerfile` creates a self-contained container image for the order service using a multi-stage build.
  - first stage builds the JAR with Maven
  - second stage runs the application on a lightweight Java runtime
  - includes a health check against `http://localhost:8081/api/actuator/health`
- `docker-compose.yml` starts the complete local stack:
  - `zookeeper`
  - `kafka`
  - `kafka-ui`
  - `order-service`

Using Docker simplifies local setup and makes it easier to run Kafka, Zookeeper, and the service together in one command.

## Important URLs

- Application base: `http://localhost:8081`
- Order endpoint: `http://localhost:8081/api/v1/orders`
- Swagger UI: `http://localhost:8081/api/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/api/v3/api-docs`
- Kafka UI: `http://localhost:8080`

> Note: the application uses `server.servlet.context-path: /api`, so all API routes are prefixed with `/api`.

## Run with Docker Compose

From the project root:

```bash
docker compose up -d
```

Or, if your environment uses the legacy binary:

```bash
docker-compose up -d
docker-compose up -d --build
```

Then verify the service:

1. Open Kafka UI at `http://localhost:8080`
2. Send an order request:

```bash
curl -X POST http://localhost:8081/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"orderId":"o-123","product":"Widget","quantity":2,"status":"NEW"}'
```

3. Inspect the `order-events` topic in Kafka UI.

### Docker Compose notes

- The order service container runs with `SPRING_PROFILES_ACTIVE=prod` by default.
- In the `prod` profile, Swagger UI is disabled.
- If you need Swagger in Docker, run the service without `prod` or override `SPRING_PROFILES_ACTIVE`.

## Run locally with Maven

If Kafka is already running locally, start the app from the project root:

```bash
mvn clean spring-boot:run
```

The app will listen on port `8081` and use the context path `/api`.

## Startup process summary

1. Start Docker Desktop or Docker Engine.
2. Run `docker compose up -d` in the project root.
3. Wait for `zookeeper`, `kafka`, `kafka-ui`, and `order-service` to start.
4. Use `http://localhost:8081/api/v1/orders` to submit orders.
5. Use `http://localhost:8080` to inspect Kafka topics.

## Kafka message flow

When a client submits an order:

1. The REST controller receives the POST request at `/api/v1/orders`.
2. `OrderService` validates the request and creates an `OrderEvent` object.
3. `OrderProducer` publishes the event to the Kafka topic configured as `order-events`.
4. If the producer fails, the app can send the failed message to the dead-letter topic `order-events-dlq`.
5. Kafka consumers can then read from `order-events` and process orders asynchronously.

This makes the service a producer application that decouples request handling from downstream processing.

## Troubleshooting

- If `http://localhost:8081/swagger-ui.html` returns 404, use `http://localhost:8081/api/swagger-ui.html`.
- If the order endpoint fails, make sure Kafka is available on `localhost:29092`.
- Swagger UI is disabled in the `prod` profile.
