Campus Maintenance Scheduler

This application provides a REST API built with Spring Boot 3.3.0 and Java 21 for managing campus maintenance tasks. It integrates with external services for task scheduling and notifications, with comprehensive monitoring through Prometheus metrics and Grafana dashboards.

Technology Stack:
- Java 21 (LTS)
- Spring Boot 3.3.0
- Apache Maven for build management
- Spring WebClient and RestTemplate for HTTP communication
- Jakarta Bean Validation for input validation
- SpringDoc OpenAPI 2.5.0 for API documentation
- Spring Boot Actuator and Micrometer for monitoring
- Prometheus for metrics collection
- Grafana for metrics visualization
- Docker multi-stage builds and Docker Compose
- Lombok and SLF4J for utilities and logging

Project Directory Layout:

maintenance-scheduler/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── README.md
├── src/
│   └── main/
│       ├── java/com/campus/maintenance/
│       │   ├── MaintenanceSchedulerApplication.java
│       │   ├── config/
│       │   │   ├── WebClientConfig.java
│       │   │   ├── RestTemplateConfig.java
│       │   │   ├── OpenApiConfig.java
│       │   │   └── LoggingFilter.java
│       │   ├── dto/response/
│       │   │   ├── ApiResponse.java
│       │   │   └── PagedResponse.java
│       │   └── exception/
│       │       ├── GlobalExceptionHandler.java
│       │       ├── ExternalApiException.java
│       │       ├── ResourceNotFoundException.java
│       │       └── InvalidRequestException.java
│       └── resources/
│           └── application.yml
└── monitoring/
    ├── prometheus/prometheus.yml
    └── grafana/provisioning/

Requirements:
- Java 21 (Eclipse Temurin recommended)
- Apache Maven 3.9 or higher
- Docker and Docker Compose for container deployment

Building and Running with Maven:

Clone the repository and navigate to the project directory:
git clone <repository-url>
cd maintenance-scheduler

Build the project:
mvn clean package

Run the application:
mvn spring-boot:run

Run with a specific profile:
mvn spring-boot:run -Dspring-boot.run.profiles=dev

The application starts on http://localhost:8080

Building and Running with Docker:

Build and start all services:
docker-compose up --build -d

View application logs:
docker-compose logs -f app

Stop all services:
docker-compose down

Stop and remove volumes:
docker-compose down -v

Available Service Endpoints:

Application API: http://localhost:8080
Swagger UI: http://localhost:8080/swagger-ui.html
OpenAPI JSON Specification: http://localhost:8080/v3/api-docs
Actuator Health: http://localhost:8080/actuator/health
Actuator Metrics: http://localhost:8080/actuator/metrics
Prometheus Metrics: http://localhost:8080/actuator/prometheus
Prometheus Dashboard: http://localhost:9090
Grafana Dashboard: http://localhost:3000 (credentials: admin/admin)

API Endpoints:

Health and Monitoring:
GET /actuator/health - Application health status
GET /actuator/info - Application metadata
GET /actuator/metrics - Available metrics
GET /actuator/prometheus - Prometheus-formatted metrics

API Documentation:
GET /swagger-ui.html - Interactive Swagger UI
GET /v3/api-docs - OpenAPI 3.0 specification in JSON format

API Response Formats:

Successful responses include a success flag, message, data payload, and timestamp:

{
  "success": true,
  "message": "Operation completed successfully",
  "data": {
    "id": "task-001",
    "title": "HVAC Filter Replacement",
    "building": "Engineering Hall",
    "status": "SCHEDULED"
  },
  "timestamp": "2026-06-25T10:30:00.000"
}

Paginated responses include content, page information, and metadata:

{
  "content": [
    {
      "id": "task-001",
      "title": "HVAC Filter Replacement"
    }
  ],
  "pageNumber": 0,
  "pageSize": 20,
  "totalElements": 45,
  "totalPages": 3,
  "last": false,
  "first": true,
  "numberOfElements": 20,
  "empty": false
}

Error responses include success flag, error message, and timestamp:

{
  "success": false,
  "message": "MaintenanceTask not found with id: 'task-999'",
  "timestamp": "2026-06-25T10:30:00.000"
}

Validation errors include field-level error details:

{
  "success": false,
  "message": "Validation failed. Please check the request body.",
  "data": {
    "title": "Title must not be blank",
    "scheduledDate": "Scheduled date must be in the future"
  },
  "timestamp": "2026-06-25T10:30:00.000"
}

Sample API Requests:

Check application health:
curl -X GET http://localhost:8080/actuator/health

Response:
{
  "status": "UP",
  "components": {
    "diskSpace": {
      "status": "UP"
    },
    "ping": {
      "status": "UP"
    }
  }
}

Retrieve application information:
curl -X GET http://localhost:8080/actuator/info

Response:
{
  "app": {
    "name": "maintenance-scheduler",
    "description": "Campus Maintenance Scheduler API",
    "version": "1.0.0"
  }
}

Access Prometheus metrics:
curl -X GET http://localhost:8080/actuator/prometheus

Response excerpt:
# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",id="G1 Eden Space"} 1.2345678E7
http_server_requests_seconds_count{method="GET",status="200",uri="/actuator/health"} 42
http_server_requests_seconds_sum{method="GET",status="200",uri="/actuator/health"} 0.524

Request with correlation ID for tracing:
curl -X GET http://localhost:8080/actuator/health -H "X-Correlation-ID: my-trace-12345"

The X-Correlation-ID header appears in response headers and server-side log entries for request tracing.

Testing:

Run unit tests:
mvn test

Run all tests including integration:
mvn verify

Generate test coverage report:
mvn test jacoco:report
Report location: target/site/jacoco/index.html

Configuration:

Environment Variables:
SERVER_PORT - Application server port (default: 8080)
SPRING_PROFILES_ACTIVE - Active Spring profile (default: default)
EXTERNAL_API_TASKS_URL - External tasks API URL
EXTERNAL_API_NOTIFICATIONS_URL - External notifications API URL
EXTERNAL_API_CONNECT_TIMEOUT_MS - HTTP client connection timeout in milliseconds (default: 5000)
EXTERNAL_API_READ_TIMEOUT_MS - HTTP client read timeout in milliseconds (default: 10000)

Spring Profiles:
default - Standard configuration with DEBUG logging for application code
dev - Development mode with DevTools and verbose logging
prod - Production mode with INFO logging and DevTools disabled

Architecture Implementation Notes:

The application configures both reactive WebClient and blocking RestTemplate for HTTP communication. WebClient supports non-blocking I/O for high-throughput scenarios, while RestTemplate handles simpler synchronous calls. Both clients share timeout configuration through external.api properties.

A single @RestControllerAdvice class intercepts all exceptions and maps them to standardized ApiResponse envelopes. This approach ensures consistent error formatting across endpoints, simplifies client-side error parsing, and centralizes error logging.

The LoggingFilter extracts or generates an X-Correlation-ID for each inbound request and places it in the SLF4J MDC. This enables request tracing across log entries without requiring a distributed tracing framework. The ID returns to clients in the response header.

ApiResponse<T> and PagedResponse<T> provide type-safe response envelopes. Clients receive consistent response structures with a success boolean, message, and optional data field. This approach simplifies SDK generation and client integration.

The Dockerfile implements a two-stage build using JDK for compilation and JRE for runtime to minimize image size. The application runs as a non-root user for security, with JVM flags configured for container awareness including -XX:+UseContainerSupport and -XX:MaxRAMPercentage=75.0.

Spring Boot Actuator exposes health, info, and metrics endpoints. Micrometer exports metrics in Prometheus format. Docker Compose includes Prometheus and Grafana for monitoring. HTTP request duration histograms enable latency analysis.

License:

This project uses the Apache License 2.0.

Contact:

Campus Engineering Team
Email: engineering@campus.com
Documentation: https://docs.campus.com/maintenance-scheduler
