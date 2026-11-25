# RailPulse Transit Control Platform

Base project (`railpulse-transit-control`) of a metro transit control platform.
Clean foundation over which **Apache Kafka is implemented incrementally**:

- Java 21 (records for DTOs/events, virtual threads enabled)
- Spring Boot 4.x (Spring MVC, JPA, Validation, Actuator)
- In-memory H2 database (`jdbc:h2:mem:railpulsedb`)
- Apache Kafka dependencies pre-installed (`spring-kafka`, `kafka-streams`, `spring-kafka-test`, `kafka-streams-test-utils`, testcontainers) with **no Kafka logic yet** — all publication points are marked with `// TODO [Kafka Inc X.Y]` comments.
- Local infrastructure via `docker-compose.yml`: Kafka 4.x KRaft + Kafka UI.

## Requirements

- JDK 21+
- Docker (optional, for the Kafka cluster and Kafka UI)

## Run the application

```bash
./mvnw spring-boot:run
```

| URL | Description |
| --- | --- |
| http://localhost:8081/swagger-ui.html | Swagger UI (interactive API docs) |
| http://localhost:8081/h2-console | H2 console (JDBC URL `jdbc:h2:mem:railpulsedb`, user `sa`, empty password) |
| http://localhost:8081/actuator/health | Health endpoint |

## Run the local Kafka infrastructure

```bash
docker compose up -d
# Kafka broker:  localhost:9092
# Kafka UI:      http://localhost:8080  (cluster "railpulse-local-cluster")
```

## Build and test

```bash
./mvnw test-compile   # compile main + test sources
./mvnw test           # run the tests (context loads + seeded data checks)
```

## Kafka increments (planned)

| Increment | Scope | Markers |
| --- | --- | --- |
| 1.1 – 1.3 | Cluster, topics, producer config, first publish to `rail.train.telemetry` | `TelemetryIngestionService` |
| 2.1 – 2.4 | Producer batching, raw payloads / DLT, safety alerts, schedule updates | `TelemetryIngestionService`, `SafetyControlService` |
| 3.1 – 3.3 | Consumers, interlocking with manual ack, `@RetryableTopic` + DLT | `InterlockingCommandService`, `StationDisplayGateway` |
| 4.x | Crew shifts, transactions and outbox pattern | `CrewManagementService` |
| 5.x | Kafka Streams windows (corridor congestion) | `TelemetryIngestionService#simulateBurst` |
