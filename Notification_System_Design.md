Notification System Design Documentation

System architecture overview showing the flow from client through Nginx reverse proxy to the Spring Boot application, which connects to PostgreSQL database, Redis cache, and Prometheus monitoring with Grafana visualization.

Notification data structure includes unique identifier, student reference, category type, message content, read status flag, and creation/update timestamps. The system supports four notification categories: academic results for grade publications, placement announcements for job opportunities, event notifications for campus activities, and general administrative announcements.

API base URL: https://api.university.edu/api/v1

Standard request headers include Authorization with Bearer JWT token for authentication, Content-Type set to application/json, optional X-Correlation-ID for distributed tracing, and Accept header for response format specification.

Error responses follow a structured format containing timestamp, HTTP status code, error type, descriptive message, request path, correlation identifier, and detailed field-level validation errors when applicable.

GET endpoint for retrieving notifications supports pagination with page and size parameters, sorting by creation date, filtering by notification type, searching within message content, filtering by read status, and date range filtering. The endpoint requires JWT authentication and enforces rate limiting of 100 requests per minute per user.

Query parameters include page number defaulting to 0, page size between 1 and 100 defaulting to 20, sort field defaulting to creation date descending, optional type filter for Result/Placement/Event/Announcement categories, optional search parameter for case-insensitive message filtering with minimum 2 characters, optional boolean read status filter, and optional from/to date range parameters in ISO 8601 format.

Example request: GET /api/notifications?page=0&size=10&type=Result&search=semester&sort=createdAt,desc with Authorization Bearer token and X-Correlation-ID header.

Success response returns 200 OK with content array containing notification objects including identifier, student reference, type, message, read status, and timestamps, page metadata with number, size, total elements, and total pages, and unread count field.

Error responses include 400 for invalid query parameters with descriptive message, 401 for missing or expired JWT token, 422 for search term shorter than 2 characters, and 500 for internal server errors.

Validation rules require page to be non-negative, size between 1 and 100, type to match one of the four supported categories, search to be at least 2 characters when provided, from date to be valid ISO 8601 and before to date, and sort field to be one of createdAt, type, or isRead.

GET endpoint for retrieving unread notifications filters to only show items with read status false, supports pagination and optional type filtering, requires JWT authentication, and enforces rate limiting of 100 requests per minute per user.

Query parameters for unread endpoint include page number defaulting to 0, page size between 1 and 100 defaulting to 20, and optional type filter for specific notification categories.

Example request: GET /api/notifications/unread?page=0&size=5&type=Placement with Authorization Bearer token.

Success response returns 200 OK with content array of unread notification objects, page metadata, and unread count field.

Error responses include 401 for authentication failure, 400 for invalid type filter, and 500 for database connection failures.

POST endpoint for creating notifications requires admin role authentication, accepts student identifier, notification type, and message in request body, enforces rate limiting of 50 requests per minute per admin, and returns 201 Created with Location header pointing to the new resource.

Request body validation requires student identifier to be valid UUID referencing existing student, type to match one of supported categories, and message to be between 5 and 1000 characters with no blank content and XSS protection.

Success response includes complete notification object with generated identifier, provided student reference, type, message, read status defaulting to false, and creation timestamps.

Error responses include 400 for missing required fields or invalid notification type, 401 for authentication failure, 403 for insufficient permissions when non-admin attempts creation, 404 when student identifier does not exist, 422 for message length violations, 429 for rate limit exceeded with retry-after header, and 500 for internal server errors.

Spring Boot controller implementation uses @RestController with @RequestMapping annotation, @PreAuthorize for role-based access control, @Validated for request validation, and @Slf4j for logging. The createNotification method accepts CreateNotificationRequest with validation annotations, extracts correlation ID from request header, calls notification service, constructs location URI, and returns ResponseEntity with created status.

DTO validation uses Java record with @NotNull for required fields, NotificationType enum for type validation, @NotBlank for message non-empty check, and @Size for message length constraints between 5 and 1000 characters.

PATCH endpoint for marking single notification as read requires JWT authentication, is idempotent for repeated calls, enforces rate limiting of 200 requests per minute per user, and accepts notification identifier as path parameter.

Example request: PATCH /api/notifications/{id}/read with Authorization Bearer token.

Success response returns 200 OK with updated notification object showing read status true and updated timestamp.

Error responses include 400 for invalid UUID format, 401 for authentication failure, 403 when notification belongs to different student, 404 when notification not found, and 500 for internal server errors.

PATCH endpoint for marking all notifications as read requires JWT authentication, supports optional type filtering to mark only specific categories, enforces rate limiting of 10 requests per minute per user, and accepts optional type query parameter.

Example request: PATCH /api/notifications/read-all?type=Event with Authorization Bearer token.

Success response returns 200 OK with message confirming operation and count of updated notifications.

Error responses include 400 for invalid type filter, 401 for authentication failure, 429 for rate limit exceeded, and 500 for internal server errors.

Service implementation uses @Service annotation with @Transactional for database consistency and @Slf4j for logging. The markAllAsRead method accepts student identifier and optional type, calls appropriate repository method based on type presence, increments metrics counter, logs operation, and returns response with updated count.

DELETE endpoint for removing notifications performs soft deletion to retain records for auditing, requires JWT authentication, is idempotent, enforces rate limiting of 50 requests per minute per user, and accepts notification identifier as path parameter.

Example request: DELETE /api/notifications/{id} with Authorization Bearer token.

Success response returns 204 No Content with empty body.

Error responses include 400 for invalid UUID format, 401 for authentication failure, 403 when notification belongs to different student, 404 when notification not found, and 500 for internal server errors.

GET endpoint for retrieving single notification by identifier requires JWT authentication, supports caching with Cache-Control header, enforces rate limiting of 100 requests per minute per user, and accepts notification identifier as path parameter.

Example request: GET /api/notifications/{id} with Authorization Bearer token.

Success response returns 200 OK with complete notification object.

Error responses include 400 for invalid UUID format, 401 for authentication failure, 403 when notification belongs to different student, 404 when notification not found, and 500 for internal server errors.

API summary includes seven endpoints: GET /api/notifications for listing all with 100 requests per minute rate limit, GET /api/notifications/unread for listing unread with 100 requests per minute, POST /api/notifications for creating with admin authentication and 50 requests per minute, PATCH /api/notifications/{id}/read for marking single as read with 200 requests per minute, PATCH /api/notifications/read-all for marking all as read with 10 requests per minute, DELETE /api/notifications/{id} for deleting with 50 requests per minute, and GET /api/notifications/{id} for retrieving single with 100 requests per minute.

Database selection compares MySQL, PostgreSQL, and MongoDB across multiple dimensions. MySQL offers relational data model with InnoDB ACID compliance, basic JSON type support, native ENUM type, UUID storage as CHAR(36) or BINARY(16), basic full-text search, range/list/hash/key partitioning, async/semi-sync/group replication, good read and write performance, large community, cloud managed options through AWS RDS and Cloud SQL, and GPL license. PostgreSQL provides relational data model with full ACID compliance, advanced JSONB with indexing, custom ENUM types via CREATE TYPE, native UUID type with gen_random_uuid function, advanced full-text search with tsvector and GIN index, range/list/hash partitioning with declarative syntax, streaming and logical replication, excellent read and write performance, large and fastest-growing community, cloud managed through AWS RDS, Cloud SQL, Azure, and Supabase, and permissive PostgreSQL license. MongoDB offers document data model with JSON/BSON native support, multi-document ACID transactions since version 4.0, no native ENUM requiring validation, native ObjectId as 12-byte identifier, Atlas Search based on Lucene for full-text search, horizontal sharding for partitioning, built-in replica sets, excellent read and write performance with denormalized data, large community as NoSQL leader, managed through Atlas, and SSPL license.

PostgreSQL 16 is recommended for this system due to native UUID support eliminating string-based storage overhead, custom ENUM types providing flexibility for reuse and alteration, advanced indexing capabilities including partial indexes, expression indexes, and covering indexes with INCLUDE clause critical for query optimization, declarative partitioning for time-based range partitioning with automatic partition pruning, JSONB for extensibility with schema flexibility while maintaining ACID compliance, permissive license suitable for commercial deployments, and superior query planner for complex queries with multiple indexes.

Database schema defines custom ENUM type for notification categories with values Result, Placement, Event, and Announcement. Students table includes UUID primary key with default gen_random_uuid, name field with 150 character limit, email field with 255 character limit and unique constraint, department field with 100 character limit, created_at and updated_at timestamps with current timestamp default, email format validation constraint using regex, name length constraint requiring minimum 2 characters after trimming, department length constraint requiring minimum 2 characters after trimming, indexes on email, department, and created_at descending, and trigger function to auto-update updated_at timestamp on any UPDATE operation.

Notifications table includes UUID primary key with default gen_random_uuid, student_id UUID foreign key referencing students table with cascade delete and update, type field using notification_type ENUM, message field with 1000 character limit, is_read boolean field defaulting to false, created_at and updated_at timestamps with current timestamp default, foreign key constraint to students table, message length constraint requiring minimum 5 characters after trimming, partial index on student_id and created_at descending where is_read is false for unread queries, composite index on student_id, type, and created_at descending for type-filtered queries, covering index on student_id, is_read, and created_at descending including type and message columns for the critical query pattern, full-text search index using GIN on message field with English language configuration, and trigger for auto-updating updated_at timestamp.

Entity relationship shows one-to-many relationship between students and notifications, with students table containing id as primary key, name, email, department, and timestamps, and notifications table containing id as primary key, student_id as foreign key, type, message, is_read flag, and timestamps.

Sample data inserts include five students with unique identifiers, names, emails, and departments across Computer Science, Electronics, Mechanical, and Information Technology. Sample notifications insert nine records across different students covering Result, Placement, Event, and Announcement types with various messages about grades, job opportunities, events, and campus announcements. Update statement marks specific notifications as read for a student.

Scaling strategy employs time-based partitioning for tables exceeding millions of rows using range partitioning on created_at timestamp. Quarterly partitions are created for each quarter of 2026, and pg_partman extension automates partition creation with native quarterly partitioning. PostgreSQL automatically prunes partitions that do not match query date ranges, improving performance by skipping irrelevant partitions.

Caching strategy uses Redis with read-through pattern where client requests first check cache, on cache miss query database and populate cache, and on cache hit return cached data directly. Cache key patterns include notifications:student:{studentId}:unread for unread notification lists, notifications:student:{studentId}:page:{n} for paginated results, notifications:detail:{notificationId} for single notification, and notifications:student:{studentId}:unread_count for unread count integer. TTL policies set 60 seconds for unread notifications, 120 seconds for paginated lists, 300 seconds for single notification, and 30 seconds for unread count, with cache invalidation triggered on create, mark-read, delete, and mark-all-read operations.

Read replicas configuration uses primary database for writes and multiple replicas for reads, with streaming replication from primary to replicas. Spring Boot configuration defines primary datasource for write operations and replica datasource for read operations with separate connection credentials.

Query optimization addresses performance bottleneck with 50,000 students and 5,000,000 notifications. The problematic query selects all columns filtering by student identifier and read status false, ordering by creation date descending. Performance issues include full table scan on 5 million rows, lack of composite index for multi-column WHERE and ORDER BY, SELECT star fetching all columns including large message text, no LIMIT clause returning potentially thousands of rows, sorting cost requiring in-memory or disk sort without matching index, and unbounded result set serializing entire result over network.

EXPLAIN ANALYZE before optimization shows sequential scan on notifications table with 2.85 seconds execution time, external merge sort to disk due to result set exceeding work_mem, 4,975,500 rows removed by filter representing 99.5% of scanned rows discarded, and 86,666 buffer reads indicating significant I/O.

Step-by-step optimization begins with adding composite index matching query pattern with student_id, is_read, and created_at DESC column order. This order enables single index range scan returning rows in correct order. Column order places equality filters first for selectivity, then sort column to avoid in-memory sort.

Covering index optimization adds INCLUDE clause to make index covering, allowing Index Only Scan without heap access. This eliminates random I/O, increases cache hit ratio as smaller index fits in shared buffers, and reduces visibility map checks on mostly-read tables.

Query rewrite selects specific columns instead of star and adds LIMIT clause to restrict result size.

Partial index optimization creates index only on unread notifications using WHERE clause, resulting in much smaller index when only 10% of notifications are unread. Advantages include faster index scans with less data to traverse, better cache hit ratio as more index fits in memory, and faster INSERT/UPDATE operations on the index.

EXPLAIN ANALYZE after optimization shows Index Scan using partial index, 5 buffer reads compared to 86,666 before, 0.112 milliseconds execution time representing 25,000x improvement from 2,854 milliseconds, and pre-sorted results eliminating sort operation.

Performance improvement summary shows scan type changing from sequential to index-based, rows scanned reducing from 5,000,000 to 20 with LIMIT, rows discarded eliminated from 4,975,500 to 0, sort method changing from external merge disk to pre-sorted by index, buffer reads reducing from 86,666 pages to 5 pages, execution time improving from 2,854 milliseconds to 0.112 milliseconds, time complexity improving from O(N) scan plus O(N log N) sort to O(log N) index lookup, and memory usage reducing from 7.8 MB disk spill to negligible.

Cursor-based pagination replaces offset pagination to avoid performance degradation. Offset pagination requires database to scan and discard OFFSET rows before returning results, causing linear performance degradation as page number increases, and inconsistent results if rows are inserted or deleted between page requests. Cursor-based pagination uses last item's created_at and identifier as cursor for next page, providing constant O(log N) performance regardless of page number, consistent results with concurrent inserts or deletes, and direct use of composite index without row skipping.

Java implementation for cursor-based pagination uses Spring Data JPA repository with custom queries. First page query filters by student identifier and read status false, ordered by creation date descending and identifier descending. Subsequent pages query uses cursor comparison on creation date and identifier to fetch items after cursor position. API response includes Base64-encoded JSON cursor containing creation timestamp and identifier of last returned item for next page navigation.

Partitioning strategy uses range partitioning by created_at timestamp with quarterly partitions. PostgreSQL automatically prunes partitions that do not match query date range, improving performance by skipping irrelevant partitions entirely. EXPLAIN output shows Append operation with Index Scan only on relevant partitions, while pruned partitions are excluded from execution plan.

Caching strategy implementation uses Redis with read-through pattern. Service method checks cache first using formatted cache key including student identifier, page, and size parameters. On cache hit, returns cached result immediately. On cache miss, queries database, writes result to cache with TTL, and returns result. Cache invalidation method deletes all keys matching pattern for specific student on write operations.

Logging framework uses SLF4J with Logback backend. Spring Boot includes these dependencies by default. Structured JSON logging uses logstash-logback-encoder dependency for production environments. Log level guidelines specify TRACE for very fine-grained diagnostic info disabled in production, DEBUG for detailed diagnostic info during debugging, INFO for significant business events during normal operation, WARN for potentially harmful situations that are recoverable, and ERROR for error events requiring investigation where operation failed.

Logback configuration defines properties for log directory and application name. Console appender for development uses pattern with timestamp, thread, correlation ID, log level, logger, and message. JSON file appender for production uses LogstashEncoder with correlation ID, user ID, request path in MDC, custom fields for service and environment, rolling policy with size and time-based rotation, maximum file size of 100MB, 30 days history, and 5GB total size cap. Error-only file appender filters to ERROR level only with separate rolling policy of 50MB maximum file size, 90 days history, and 2GB total size cap. Async wrapper improves performance with 1024 queue size, zero discarding threshold, and disabled caller data. Profile-specific configuration sets DEBUG level with console appender for dev profile, INFO level with console and async JSON appenders for staging, and INFO level with async JSON and error file appenders for prod while reducing framework noise by setting Spring, Hibernate, and Hikari loggers to WARN level.

Correlation ID filter implements distributed tracing using OncePerRequestFilter with highest precedence. Filter extracts or generates correlation ID from X-Correlation-ID header, sets correlation ID, request path, and user ID in MDC for logging, adds correlation ID to response header for client tracing, and clears MDC in finally block to prevent memory leaks in thread pools. User ID extraction decodes JWT token from Authorization header and extracts subject.

Request response logging filter logs incoming request with method, URI, query string, and remote address, wraps response to capture status code, measures duration from start time, logs outgoing response with status, duration, and URI, alerts on slow responses exceeding 2000 milliseconds threshold, and skips health check and actuator endpoints to reduce noise.

Sensitive data masking component masks email addresses by showing first character followed by asterisks and domain, masks phone numbers by showing first three and last three digits with asterisks in middle, and provides method to mask sensitive fields in log message strings using regex patterns for email and phone.

Structured log output in production uses JSON format with timestamp, version, message, logger name, thread name, level, correlation ID, user ID, request path, service name, and environment fields. This format enables parsing by ELK Stack for centralized log management and analysis.

ELK Stack integration uses Filebeat to ship JSON logs from application, Logstash to transform logs, Elasticsearch for storage and search, and Kibana for dashboard visualization. Filebeat configuration specifies log file paths, enables JSON parsing with keys under root, and configures Logstash output host.

Monitoring strategy uses Spring Boot Actuator with dependencies for actuator, Prometheus registry, Micrometer tracing bridge, and Zipkin reporter. Actuator configuration exposes health, info, metrics, prometheus, loggers, environment, and caches endpoints with base path /actuator. Health endpoint shows details when authorized and always shows components, enables liveness and readiness probes for Kubernetes. Prometheus endpoint enables metrics export. Metrics configuration enables histograms for HTTP server requests with percentiles and SLA thresholds, adds application and environment tags, and sets tracing sampling probability to 1.0 for development and 0.1 for production. Zipkin tracing endpoint configured for distributed tracing. Info endpoint provides application name, version, description, and Java version.

Exposed endpoints summary includes /actuator/health for overall health status publicly accessible, /actuator/health/liveness for Kubernetes liveness probe publicly accessible, /actuator/health/readiness for Kubernetes readiness probe publicly accessible, /actuator/prometheus for Prometheus metrics scrape endpoint internally accessible, /actuator/metrics for listing all available metrics accessible to admin, /actuator/info for application information publicly accessible, and /actuator/loggers for viewing and changing log levels at runtime accessible to admin.

Custom metrics using Micrometer include counters for notifications created, read, and deleted with service tag, gauge for current unread count sampled periodically, timer for tracking creation latency distribution with percentiles, and distribution summary for notification message length in characters. Metrics component registers these metrics with MeterRegistry and provides methods to record events and start/stop timer.

Custom health indicators implement HealthIndicator interface for database and Redis. Database health indicator executes simple query to measure response time, returns degraded health if response time exceeds 1000 milliseconds, returns down health on exception, and returns up health with database type and response time details on success. Redis health indicator executes ping command, returns up health with ping result on success, and returns down health with exception details on failure. Health response example shows overall status UP with component details for database, Redis, and disk space including response times and available space.

Prometheus configuration defines global scrape and evaluation intervals of 15 seconds. Scrape configs include notification-service job targeting application container with 10 second scrape interval, metrics path, and application and environment labels. Additional jobs monitor postgres-exporter, redis-exporter, and nginx-exporter. Rule files specify alert rules. Alerting configuration targets Alertmanager for alert delivery.

Alert rules define high error rate alert when 5xx error rate exceeds 5% for 5 minutes with critical severity, slow response time alert when P95 latency exceeds 500ms for 10 minutes with warning severity, service down alert when service unreachable for 1 minute with critical severity, high unread count alert when unread count exceeds 10000 for 30 minutes with warning severity, and connection pool exhaustion alert when active connections exceed 80% of maximum for 5 minutes with warning severity. Each alert includes summary and description annotations with variable substitution.

Grafana dashboard design includes stat panels for request rate, error rate, P95 latency, and uptime percentage. Time series panel shows request rate by endpoint. Response time distribution uses histogram or heatmap visualization. Notifications created and read counters use time series comparison. Error breakdown by status code uses bar chart. Bottom row shows database connection pool utilization, Redis cache hit rate, and JVM memory usage. Key Prometheus queries include request rate per second, error rate percentage, P95 latency using histogram quantile, notifications created per minute, cache hit rate, JVM heap usage percentage, and active database connections.

Distributed tracing uses Zipkin with tracing configuration in application.yml. Sampling probability set to 0.1 for production to sample 10% of requests. Trace propagation across services uses W3C Trace Context headers with traceparent header containing trace and span identifiers. Example trace shows client request to Nginx to Spring Boot application to PostgreSQL with span durations for HTTP request and database query.

Service level indicators and objectives define availability target of 99.9% meaning 8.76 hours allowed downtime per year or 43.8 minutes per month, latency targets of 50ms for P50, 200ms for P95, and 500ms for P99, error rate target of 0.1% for 5xx responses, throughput target of 500 requests per second, notification delivery latency target of 5 seconds for P99, and cache hit rate target of 80%.

Production deployment uses multi-stage Dockerfile. Build stage uses eclipse-temurin-17-jdk-alpine image, copies dependency descriptor first for Docker layer caching, downloads dependencies, copies source code and builds with Maven skipping tests, extracts layered JAR for optimized Docker layers. Runtime stage uses eclipse-temurin-17-jre-alpine image, creates non-root user and group, copies extracted layers ordered by change frequency, creates log directory with proper permissions, sets user to non-root, configures JVM tuning for containers with container support, memory percentage settings, G1 garbage collector, heap dump on out of memory error, and secure random source, exposes port 8080, defines health check using wget to liveness endpoint, and entry point using sh command to run JAR launcher with Java options. Multi-stage approach reduces final image size by 60% using JRE instead of JDK and enables fast rebuilds through layer caching where dependency layers rarely change.

Docker Compose configuration defines services for application, PostgreSQL, Redis, Prometheus, Grafana, Zipkin, and Nginx. Application service builds from Dockerfile, maps port 8080, sets production profile, configures database and Redis connection URLs and passwords, sets Zipkin tracing endpoint and JWT secret, depends on healthy PostgreSQL and Redis services, uses app-network, restarts unless stopped, sets resource limits and reservations, and defines health check. PostgreSQL service uses postgres-16-alpine image, configures database name, user, and password, maps port 5432, mounts data volume and initialization scripts, uses app-network, restarts unless stopped, and defines health check using pg_isready. Redis service uses redis-7-alpine image, configures password, max memory, and LRU eviction policy, maps port 6379, mounts data volume, uses app-network, restarts unless stopped, and defines health check using redis-cli ping. Prometheus service uses prometheus image, maps port 9090, mounts configuration and data volumes, configures retention time and lifecycle management, uses app-network, and restarts unless stopped. Grafana service uses grafana image, maps port 3000, sets admin credentials, disables user sign-up, mounts data and provisioning volumes, depends on Prometheus, uses app-network, and restarts unless stopped. Zipkin service uses openzipkin image, maps port 9411, uses app-network, and restarts unless stopped. Nginx service uses nginx image, maps ports 80 and 443, mounts configuration and SSL volumes, depends on application, uses app-network, and restarts unless stopped. Network configuration defines bridge network for service communication. Volume definitions persist data for PostgreSQL, Redis, Prometheus, and Grafana.

Nginx reverse proxy configuration sets worker processes to auto, configures error log and PID file, defines events with worker connections and epoll usage. HTTP section includes basic settings with MIME types, default type, log format with request time and upstream timing, access log, sendfile, TCP optimizations, keepalive timeout, and types hash size. Gzip compression enabled with varying, proxy support, compression level 6, and compression for text, JSON, JavaScript, and CSS content types.

API summary table lists seven endpoints with their methods, paths, authentication requirements, descriptions, and rate limits. GET /api/notifications lists all notifications with pagination using JWT authentication and 100 requests per minute rate limit. GET /api/notifications/unread lists unread notifications with pagination using JWT authentication and 100 requests per minute rate limit. POST /api/notifications creates notifications requiring admin authentication with 50 requests per minute rate limit. PATCH /api/notifications/{id}/read marks single notification as read using JWT authentication with 200 requests per minute rate limit. PATCH /api/notifications/read-all marks all notifications as read using JWT authentication with 10 requests per minute rate limit. DELETE /api/notifications/{id} deletes notifications using JWT authentication with 50 requests per minute rate limit. GET /api/notifications/{id} retrieves single notification by identifier using JWT authentication with 100 requests per minute rate limit.

Database comparison evaluates MySQL, PostgreSQL, and MongoDB across multiple dimensions. MySQL provides relational data model with InnoDB ACID compliance, basic JSON type support, native ENUM type, UUID storage as CHAR(36) or BINARY(16), basic full-text search, range/list/hash/key partitioning, async/semi-sync/group replication, good read and write performance, large community, cloud managed options through AWS RDS and Cloud SQL, and GPL license. PostgreSQL offers relational data model with full ACID compliance, advanced JSONB with indexing, custom ENUM types via CREATE TYPE, native UUID type with gen_random_uuid function, advanced full-text search with tsvector and GIN index, range/list/hash partitioning with declarative syntax, streaming and logical replication, excellent read and write performance, large and fastest-growing community, cloud managed through AWS RDS, Cloud SQL, Azure, and Supabase, and permissive PostgreSQL license. MongoDB provides document data model with JSON/BSON native support, multi-document ACID transactions since version 4.0, no native ENUM requiring validation, native ObjectId as 12-byte identifier, Atlas Search based on Lucene for full-text search, horizontal sharding for partitioning, built-in replica sets, excellent read and write performance with denormalized data, large community as NoSQL leader, managed through Atlas, and SSPL license.

PostgreSQL 16 recommended for this system due to native UUID support eliminating string-based storage overhead, custom ENUM types providing flexibility for reuse and alteration, advanced indexing capabilities including partial indexes, expression indexes, and covering indexes with INCLUDE clause critical for query optimization, declarative partitioning for time-based range partitioning with automatic partition pruning, JSONB for extensibility with schema flexibility while maintaining ACID compliance, permissive license suitable for commercial deployments, and superior query planner for complex queries with multiple indexes.

Database schema defines custom ENUM type for notification categories with values Result, Placement, Event, and Announcement. Students table includes UUID primary key with default gen_random_uuid, name field with 150 character limit, email field with 255 character limit and unique constraint, department field with 100 character limit, created_at and updated_at timestamps with current timestamp default, email format validation constraint using regex, name length constraint requiring minimum 2 characters after trimming, department length constraint requiring minimum 2 characters after trimming, indexes on email, department, and created_at descending, and trigger function to auto-update updated_at timestamp on any UPDATE operation.

Notifications table includes UUID primary key with default gen_random_uuid, student_id UUID foreign key referencing students table with cascade delete and update, type field using notification_type ENUM, message field with 1000 character limit, is_read boolean field defaulting to false, created_at and updated_at timestamps with current timestamp default, foreign key constraint to students table, message length constraint requiring minimum 5 characters after trimming, partial index on student_id and created_at descending where is_read is false for unread queries, composite index on student_id, type, and created_at descending for type-filtered queries, covering index on student_id, is_read, and created_at descending including type and message columns for the critical query pattern, full-text search index using GIN on message field with English language configuration, and trigger for auto-updating updated_at timestamp.

Entity relationship shows one-to-many relationship between students and notifications, with students table containing id as primary key, name, email, department, and timestamps, and notifications table containing id as primary key, student_id as foreign key, type, message, is_read flag, and timestamps.

Sample data inserts include five students with unique identifiers, names, emails, and departments across Computer Science, Electronics, Mechanical, and Information Technology. Sample notifications insert nine records across different students covering Result, Placement, Event, and Announcement types with various messages about grades, job opportunities, events, and campus announcements. Update statement marks specific notifications as read for a student.

Scaling strategy employs time-based partitioning for tables exceeding millions of rows using range partitioning on created_at timestamp. Quarterly partitions are created for each quarter of 2026, and pg_partman extension automates partition creation with native quarterly partitioning. PostgreSQL automatically prunes partitions that do not match query date ranges, improving performance by skipping irrelevant partitions.

```sql
CREATE TABLE students (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(150)    NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    department      VARCHAR(100)    NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
    CONSTRAINT uq_students_email      UNIQUE (email),
    CONSTRAINT chk_students_email     CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$'),
    CONSTRAINT chk_students_name      CHECK (LENGTH(TRIM(name)) >= 2),
    CONSTRAINT chk_students_dept      CHECK (LENGTH(TRIM(department)) >= 2)
);

-- Indexes for students table
CREATE INDEX idx_students_email       ON students (email);
CREATE INDEX idx_students_department  ON students (department);
CREATE INDEX idx_students_created_at  ON students (created_at DESC);

-- Trigger: auto-update `updated_at` on any UPDATE
CREATE OR REPLACE FUNCTION update_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_students_updated_at
    BEFORE UPDATE ON students
    FOR EACH ROW EXECUTE FUNCTION update_timestamp();
```

### Notifications Table

```sql
CREATE TABLE notifications (
    id              UUID                PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id      UUID                NOT NULL,
    type            notification_type   NOT NULL,
    message         VARCHAR(1000)       NOT NULL,
    is_read         BOOLEAN             NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key Constraint
    CONSTRAINT fk_notifications_student
        FOREIGN KEY (student_id)
        REFERENCES students (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    -- Check Constraints
    CONSTRAINT chk_notifications_message CHECK (LENGTH(TRIM(message)) >= 5)
);

-- =====================================================
-- INDEXES — strategically designed for query patterns
-- =====================================================

-- Primary query: Fetch unread notifications for a student, ordered by time
-- Supports: GET /api/notifications/unread
CREATE INDEX idx_notifications_student_unread
    ON notifications (student_id, created_at DESC)
    WHERE is_read = FALSE;

-- Filtered query: Fetch notifications for a student filtered by type
-- Supports: GET /api/notifications?type=Result
CREATE INDEX idx_notifications_student_type
    ON notifications (student_id, type, created_at DESC);

-- Composite covering index for the most critical query
-- Supports: SELECT id, type, message, is_read, created_at FROM notifications WHERE student_id = ? AND is_read = ? ORDER BY created_at DESC
CREATE INDEX idx_notifications_student_read_created
    ON notifications (student_id, is_read, created_at DESC)
    INCLUDE (type, message);

-- Full-text search on message
CREATE INDEX idx_notifications_message_search
    ON notifications USING GIN (to_tsvector('english', message));

-- Auto-update trigger for updated_at
CREATE TRIGGER trg_notifications_updated_at
    BEFORE UPDATE ON notifications
    FOR EACH ROW EXECUTE FUNCTION update_timestamp();
```

### Entity-Relationship Diagram

```
┌─────────────────────────────────┐       ┌──────────────────────────────────────────┐
│           students              │       │             notifications                │
├─────────────────────────────────┤       ├──────────────────────────────────────────┤
│ id          UUID (PK)           │──────▶│ id          UUID (PK)                   │
│ name        VARCHAR(150)        │  1:N  │ student_id  UUID (FK → students.id)     │
│ email       VARCHAR(255) UNIQUE │       │ type        notification_type (ENUM)     │
│ department  VARCHAR(100)        │       │ message     VARCHAR(1000)                │
│ created_at  TIMESTAMP           │       │ is_read     BOOLEAN (default: false)     │
│ updated_at  TIMESTAMP           │       │ created_at  TIMESTAMP                    │
└─────────────────────────────────┘       │ updated_at  TIMESTAMP                    │
                                          └──────────────────────────────────────────┘
```

---

## 2.3 Sample Data

```sql
-- Insert sample students
INSERT INTO students (id, name, email, department) VALUES
    ('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'Ravi Kumar',    'ravi.kumar@university.edu',    'Computer Science'),
    ('550e8400-e29b-41d4-a716-446655440000', 'Priya Sharma',  'priya.sharma@university.edu',  'Electronics'),
    ('6ba7b810-9dad-11d1-80b4-00c04fd430c8', 'Amit Patel',    'amit.patel@university.edu',    'Mechanical'),
    ('7c9e6679-7425-40de-944b-e07fc1f90ae7', 'Sneha Reddy',   'sneha.reddy@university.edu',   'Computer Science'),
    ('8a9b1c2d-3e4f-5678-9abc-def012345678', 'Karthik Nair',  'karthik.nair@university.edu',  'Information Technology');

-- Insert sample notifications
INSERT INTO notifications (student_id, type, message) VALUES
    ('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'Result',       'Your semester 6 results have been published. Check the portal.'),
    ('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'Placement',    'TCS is visiting campus on 2026-05-10. Register before May 5.'),
    ('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'Event',        'Annual tech fest "Innovision 2026" registrations are now open.'),
    ('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'Announcement', 'Campus will remain closed on 2026-04-25 due to maintenance.'),
    ('550e8400-e29b-41d4-a716-446655440000', 'Result',       'Supplementary exam results for semester 5 are now available.'),
    ('550e8400-e29b-41d4-a716-446655440000', 'Placement',    'Google is conducting on-campus interviews on 2026-05-15.'),
    ('6ba7b810-9dad-11d1-80b4-00c04fd430c8', 'Event',        'Workshop on IoT and Embedded Systems on 2026-05-20.'),
    ('7c9e6679-7425-40de-944b-e07fc1f90ae7', 'Announcement', 'Library hours extended to 10 PM during exam season.'),
    ('8a9b1c2d-3e4f-5678-9abc-def012345678', 'Placement',    'Microsoft internship applications open until 2026-06-01.');

-- Mark some as read
UPDATE notifications SET is_read = TRUE
WHERE student_id = 'f47ac10b-58cc-4372-a567-0e02b2c3d479'
  AND type = 'Result';
```

---

## 2.4 Scaling Strategy

### Partitioning (Time-Based)

For tables exceeding millions of rows, use range partitioning on `created_at`:

```sql
-- Convert notifications to a partitioned table
CREATE TABLE notifications (
    id          UUID                NOT NULL DEFAULT gen_random_uuid(),
    student_id  UUID                NOT NULL,
    type        notification_type   NOT NULL,
    message     VARCHAR(1000)       NOT NULL,
    is_read     BOOLEAN             NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id, created_at)    -- partition key must be part of PK
) PARTITION BY RANGE (created_at);

-- Create monthly partitions
CREATE TABLE notifications_2026_q1 PARTITION OF notifications
    FOR VALUES FROM ('2026-01-01') TO ('2026-04-01');

CREATE TABLE notifications_2026_q2 PARTITION OF notifications
    FOR VALUES FROM ('2026-04-01') TO ('2026-07-01');

CREATE TABLE notifications_2026_q3 PARTITION OF notifications
    FOR VALUES FROM ('2026-07-01') TO ('2026-10-01');

CREATE TABLE notifications_2026_q4 PARTITION OF notifications
    FOR VALUES FROM ('2026-10-01') TO ('2027-01-01');

-- Automate partition creation with pg_partman extension
CREATE EXTENSION pg_partman;
SELECT partman.create_parent('public.notifications', 'created_at', 'native', 'quarterly');
```

### Caching Strategy (Redis)

```
┌────────┐    cache miss     ┌────────────┐    query    ┌────────────┐
│ Client │──────────────────▶│  Spring    │────────────▶│ PostgreSQL │
│        │                   │  Boot App  │             │            │
│        │◀──────────────────│            │◀────────────│            │
│        │    response       │            │   result    │            │
└────────┘                   └─────┬──────┘             └────────────┘
                                   │
                          cache hit│ ▲ cache write
                                   ▼ │
                             ┌─────────────┐
                             │    Redis     │
                             │  (Cache)     │
                             └─────────────┘
```

**Cache Key Strategy:**

```
notifications:student:{studentId}:unread        → list of unread notifications
notifications:student:{studentId}:page:{n}      → paginated results
notifications:detail:{notificationId}           → single notification
notifications:student:{studentId}:unread_count  → unread count integer
```

**TTL Policy:**

| Cache Key Pattern        | TTL      | Invalidation Trigger                |
|--------------------------|----------|-------------------------------------|
| Unread notifications     | 60s      | On create, mark-read, delete        |
| Paginated list           | 120s     | On create, mark-read, delete        |
| Single notification      | 300s     | On update, delete                   |
| Unread count             | 30s      | On create, mark-read, mark-all-read |

### Read Replicas

```
                    ┌─────────────────┐
       Writes ─────▶│   Primary DB    │
                    │  (PostgreSQL)   │
                    └────────┬────────┘
                             │  Streaming Replication
                    ┌────────┴────────┐
                    ▼                 ▼
           ┌──────────────┐  ┌──────────────┐
           │  Replica #1  │  │  Replica #2  │
           │  (Reads)     │  │  (Reads)     │
           └──────────────┘  └──────────────┘
```

Spring Boot configuration for read replicas:

```yaml
# application-prod.yml
spring:
  datasource:
    primary:
      url: jdbc:postgresql://primary-db:5432/notifications
      username: app_writer
    replica:
      url: jdbc:postgresql://replica-db:5432/notifications
      username: app_reader
```

---

# Stage 3 — Query Optimization

## 3.1 The Problem Query

Given a dataset with **50,000 students** and **5,000,000 notifications**, the following query becomes a critical performance bottleneck:

```sql
SELECT * FROM notifications
WHERE studentID = ? AND isRead = false
ORDER BY createdAt DESC;
```

### Why This Query Is Slow

| Problem                        | Impact                                    | Severity |
|--------------------------------|-------------------------------------------|----------|
| **Full Table Scan**            | Scans all 5M rows; no index to guide lookup | 🔴 Critical |
| **No Composite Index**         | Even individual indexes can't satisfy the multi-column WHERE + ORDER BY efficiently | 🔴 Critical |
| **`SELECT *`**                 | Fetches all columns including large `message` text; forces heap access even if an index is used | 🟡 High |
| **No LIMIT**                   | Returns potentially thousands of rows for an active student | 🟡 High |
| **Sorting Cost**               | `ORDER BY createdAt DESC` requires an in-memory or disk sort without a matching index | 🟠 Medium |
| **Unbounded Result Set**       | No pagination means the entire result set is serialized and sent over the network | 🟠 Medium |

### EXPLAIN ANALYZE — Before Optimization

```sql
EXPLAIN (ANALYZE, BUFFERS, FORMAT TEXT)
SELECT * FROM notifications
WHERE student_id = 'f47ac10b-58cc-4372-a567-0e02b2c3d479' AND is_read = false
ORDER BY created_at DESC;
```

```
Sort  (cost=125432.10..125498.76 rows=26664 width=312) (actual time=2847.123..2851.456 rows=24500 loops=1)
  Sort Key: created_at DESC
  Sort Method: external merge  Disk: 7896kB
  ->  Seq Scan on notifications  (cost=0.00..123456.00 rows=26664 width=312) (actual time=0.032..2789.654 rows=24500 loops=1)
        Filter: ((student_id = 'f47ac10b-...'::uuid) AND (is_read = false))
        Rows Removed by Filter: 4975500
        Buffers: shared hit=1234 read=85432
Planning Time: 0.156 ms
Execution Time: 2854.789 ms
```

**Key observations:**
- **Seq Scan** — Full sequential scan on 5M rows (no index used)
- **Rows Removed by Filter: 4,975,500** — 99.5% of rows were scanned and discarded
- **Sort Method: external merge Disk** — Result set too large for `work_mem`, spilled to disk
- **Execution Time: ~2.85 seconds** — Unacceptable for an API with SLO of 200ms p95

---

## 3.2 Step-by-Step Optimization

### Step 1: Add Composite Index

The most impactful optimization. The index column order matches the query's WHERE clause equality filters first, then the ORDER BY column:

```sql
-- Composite index matching the query pattern: WHERE student_id = ? AND is_read = ? ORDER BY created_at DESC
CREATE INDEX idx_notifications_student_read_created
    ON notifications (student_id, is_read, created_at DESC);
```

**Why this column order?**
1. `student_id` — Equality filter (most selective, narrows to ~100 rows per student)
2. `is_read` — Equality filter (narrows further to unread only)
3. `created_at DESC` — Sort order (avoids in-memory sort; index is pre-sorted)

This order allows PostgreSQL to perform a **single index range scan** that returns rows in the correct order.

### Step 2: Covering Index (Avoid Heap Lookups)

Add an `INCLUDE` clause to make the index "covering" — the query can be answered entirely from the index without accessing the table heap:

```sql
-- Covering index: all selected columns are in the index
CREATE INDEX idx_notifications_covering
    ON notifications (student_id, is_read, created_at DESC)
    INCLUDE (id, type, message);
```

With this index, an **Index Only Scan** is possible, which is significantly faster because:
- No random I/O to fetch rows from the heap
- The index is smaller than the full table, so more of it fits in shared buffers
- Visibility map checks are cheap on mostly-read tables

### Step 3: Rewrite Query — Select Specific Columns + Add LIMIT

```sql
-- Optimized query
SELECT id, student_id, type, message, is_read, created_at, updated_at
FROM notifications
WHERE student_id = 'f47ac10b-58cc-4372-a567-0e02b2c3d479'
  AND is_read = FALSE
ORDER BY created_at DESC
LIMIT 20;
```

### Step 4: Partial Index (For Unread-Only Queries)

Since "get unread notifications" is the most frequent query, create an index that only includes unread rows:

```sql
-- Partial index: only indexes unread notifications (much smaller!)
CREATE INDEX idx_notifications_unread_only
    ON notifications (student_id, created_at DESC)
    WHERE is_read = FALSE;
```

**Advantage:** If only 10% of notifications are unread, this index is ~10x smaller than a full index, which means:
- Faster index scans (less data to traverse)
- Better cache hit ratio (more of the index fits in memory)
- Faster INSERT/UPDATE on the index

### EXPLAIN ANALYZE — After Optimization

```sql
EXPLAIN (ANALYZE, BUFFERS, FORMAT TEXT)
SELECT id, student_id, type, message, is_read, created_at, updated_at
FROM notifications
WHERE student_id = 'f47ac10b-58cc-4372-a567-0e02b2c3d479'
  AND is_read = FALSE
ORDER BY created_at DESC
LIMIT 20;
```

```
Limit  (cost=0.56..12.34 rows=20 width=248) (actual time=0.032..0.089 rows=20 loops=1)
  ->  Index Scan using idx_notifications_unread_only on notifications
        (cost=0.56..156.78 rows=250 width=248) (actual time=0.030..0.085 rows=20 loops=1)
        Index Cond: (student_id = 'f47ac10b-...'::uuid)
        Buffers: shared hit=5
Planning Time: 0.098 ms
Execution Time: 0.112 ms
```

**Key improvements:**
- **Index Scan** replaces Seq Scan
- **Buffers: shared hit=5** — Only 5 pages read (vs 86,666 before)
- **Execution Time: 0.112ms** — 25,000x faster than before (2854ms → 0.112ms)

---

## 3.3 Performance Improvement Summary

| Metric                  | Before                | After                   | Improvement         |
|-------------------------|-----------------------|-------------------------|---------------------|
| **Scan Type**           | Sequential Scan       | Index Scan              | ✅ Index-based      |
| **Rows Scanned**        | 5,000,000             | 20 (LIMIT)              | 250,000x fewer     |
| **Rows Discarded**      | 4,975,500             | 0                       | 100% eliminated    |
| **Sort Method**         | External merge (disk) | Pre-sorted by index     | ✅ No sort needed   |
| **Buffer Reads**        | 86,666 pages          | 5 pages                 | 17,333x fewer      |
| **Execution Time**      | ~2,854 ms             | ~0.112 ms               | ~25,000x faster    |
| **Time Complexity**     | O(N) scan + O(N log N) sort | O(log N) index lookup | Logarithmic     |
| **Memory Usage**        | ~7.8 MB (disk spill)  | Negligible              | ✅ In-memory        |

---

## 3.4 Cursor-Based Pagination vs Offset Pagination

### Offset Pagination (Traditional)

```sql
-- Page 1
SELECT id, type, message, is_read, created_at
FROM notifications
WHERE student_id = ? AND is_read = FALSE
ORDER BY created_at DESC
LIMIT 20 OFFSET 0;

-- Page 100 (SLOW: database must skip 1980 rows)
SELECT id, type, message, is_read, created_at
FROM notifications
WHERE student_id = ? AND is_read = FALSE
ORDER BY created_at DESC
LIMIT 20 OFFSET 1980;
```

**Problems with OFFSET:**
- Database must scan and discard `OFFSET` rows before returning results
- Performance degrades linearly: Page 100 is ~100x slower than Page 1
- Inconsistent results if rows are inserted/deleted between page requests

### Cursor-Based Pagination (Keyset Pagination) ✅ Recommended

```sql
-- First page
SELECT id, type, message, is_read, created_at
FROM notifications
WHERE student_id = ?
  AND is_read = FALSE
ORDER BY created_at DESC
LIMIT 20;

-- Next page (use last item's created_at as cursor)
SELECT id, type, message, is_read, created_at
FROM notifications
WHERE student_id = ?
  AND is_read = FALSE
  AND (created_at, id) < ('2026-04-20T09:00:00', 'c3d4e5f6-a7b8-9012-cdef-123456789012')
ORDER BY created_at DESC
LIMIT 20;
```

**Advantages:**
- Constant O(log N) performance regardless of page number
- Consistent results even with concurrent inserts/deletes
- Uses the composite index directly — no row skipping

### Java Implementation

```java
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    // Cursor-based pagination
    @Query("""
        SELECT n FROM Notification n
        WHERE n.studentId = :studentId
          AND n.isRead = false
          AND (n.createdAt < :cursorTime OR (n.createdAt = :cursorTime AND n.id < :cursorId))
        ORDER BY n.createdAt DESC, n.id DESC
        """)
    List<Notification> findUnreadAfterCursor(
        @Param("studentId") UUID studentId,
        @Param("cursorTime") LocalDateTime cursorTime,
        @Param("cursorId") UUID cursorId,
        Pageable pageable
    );

    // First page (no cursor)
    @Query("""
        SELECT n FROM Notification n
        WHERE n.studentId = :studentId AND n.isRead = false
        ORDER BY n.createdAt DESC, n.id DESC
        """)
    List<Notification> findUnreadFirstPage(
        @Param("studentId") UUID studentId,
        Pageable pageable
    );
}
```

### API Response with Cursor

```json
{
  "content": [ ... ],
  "cursor": {
    "next": "eyJjcmVhdGVkQXQiOiIyMDI2LTA0LTIwVDA5OjAwOjAwIiwiaWQiOiJjM2Q0ZTVmNi1hN2I4LTkwMTItY2RlZi0xMjM0NTY3ODkwMTIifQ==",
    "hasMore": true
  }
}
```

The cursor is a Base64-encoded JSON containing the `createdAt` timestamp and `id` of the last returned item.

---

## 3.5 Partitioning Strategy

```sql
-- Range partition by created_at (quarterly)
-- PostgreSQL automatically prunes partitions that don't match the query's date range

-- For a query filtering created_at > '2026-04-01':
-- Only partitions notifications_2026_q2, q3, q4 are scanned
-- notifications_2026_q1 is completely skipped (partition pruning)

-- Verify partition pruning:
EXPLAIN SELECT * FROM notifications
WHERE student_id = ? AND created_at > '2026-04-01'
ORDER BY created_at DESC LIMIT 20;

-- Output shows:
--   ->  Append
--         ->  Index Scan on notifications_2026_q2 ...
--         ->  Index Scan on notifications_2026_q3 ...
--     (notifications_2026_q1 is pruned)
```

---

## 3.6 Caching Strategy (Redis)

```java
@Service
@Slf4j
public class NotificationCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final Duration UNREAD_TTL = Duration.ofSeconds(60);
    private static final Duration LIST_TTL = Duration.ofSeconds(120);

    // Read-through cache for unread notifications
    public List<NotificationResponse> getUnreadNotifications(UUID studentId, int page, int size) {
        String cacheKey = String.format("notifications:student:%s:unread:page:%d:size:%d",
                                         studentId, page, size);

        // Try cache first
        List<NotificationResponse> cached = (List<NotificationResponse>)
            redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("Cache HIT for key: {}", cacheKey);
            return cached;
        }

        // Cache miss → query database
        log.debug("Cache MISS for key: {}", cacheKey);
        List<NotificationResponse> result = notificationRepository
            .findUnreadByStudentId(studentId, PageRequest.of(page, size));

        // Write to cache
        redisTemplate.opsForValue().set(cacheKey, result, UNREAD_TTL);
        return result;
    }

    // Cache invalidation on write operations
    public void invalidateStudentCache(UUID studentId) {
        Set<String> keys = redisTemplate.keys("notifications:student:" + studentId + ":*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.info("Invalidated {} cache keys for student {}", keys.size(), studentId);
        }
    }
}
```

---

# Stage 4 — Logging Strategy

## 4.1 Logging Framework: SLF4J + Logback

### Dependency

```xml
<!-- Spring Boot includes SLF4J + Logback by default -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Structured JSON logging -->
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
    <version>7.4</version>
</dependency>
```

### Log Level Guidelines

| Level   | Usage                                                           | Example                                                        |
|---------|-----------------------------------------------------------------|----------------------------------------------------------------|
| `TRACE` | Very fine-grained diagnostic info; disabled in prod             | `Entering method getNotifications with params: {page=0}`       |
| `DEBUG` | Detailed diagnostic info for debugging                          | `Cache HIT for key: notifications:student:abc:unread`          |
| `INFO`  | Significant business events (normal operation)                  | `Notification created: id=abc, type=Result, student=xyz`       |
| `WARN`  | Potentially harmful situations, recoverable issues              | `Retry 2/3 for database connection`                            |
| `ERROR` | Error events that require investigation; operation failed       | `Failed to create notification: database timeout`              |

---

## 4.2 Logback Configuration

### `logback-spring.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration scan="true" scanPeriod="30 seconds">

    <!-- ============================== -->
    <!-- Properties                      -->
    <!-- ============================== -->
    <property name="LOG_DIR" value="${LOG_PATH:-./logs}" />
    <property name="APP_NAME" value="notification-service" />

    <!-- ============================== -->
    <!-- Console Appender (Development) -->
    <!-- ============================== -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{correlationId:-NO_CORR_ID}] %-5level %logger{36} - %msg%n
            </pattern>
        </encoder>
    </appender>

    <!-- ============================== -->
    <!-- JSON Appender (Production)      -->
    <!-- ============================== -->
    <appender name="JSON_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_DIR}/${APP_NAME}.json</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_DIR}/archived/${APP_NAME}.%d{yyyy-MM-dd}.%i.json.gz</fileNamePattern>
            <maxFileSize>100MB</maxFileSize>
            <maxHistory>30</maxHistory>
            <totalSizeCap>5GB</totalSizeCap>
        </rollingPolicy>
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <includeMdcKeyName>correlationId</includeMdcKeyName>
            <includeMdcKeyName>userId</includeMdcKeyName>
            <includeMdcKeyName>requestPath</includeMdcKeyName>
            <customFields>{"service":"notification-service","environment":"${SPRING_PROFILES_ACTIVE:-dev}"}</customFields>
        </encoder>
    </appender>

    <!-- ============================== -->
    <!-- Error-Only File Appender        -->
    <!-- ============================== -->
    <appender name="ERROR_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_DIR}/${APP_NAME}-error.log</file>
        <filter class="ch.qos.logback.classic.filter.ThresholdFilter">
            <level>ERROR</level>
        </filter>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_DIR}/archived/${APP_NAME}-error.%d{yyyy-MM-dd}.%i.log.gz</fileNamePattern>
            <maxFileSize>50MB</maxFileSize>
            <maxHistory>90</maxHistory>
            <totalSizeCap>2GB</totalSizeCap>
        </rollingPolicy>
        <encoder>
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{correlationId}] %-5level %logger{36} - %msg%n%ex
            </pattern>
        </encoder>
    </appender>

    <!-- ============================== -->
    <!-- Async Wrapper for Performance  -->
    <!-- ============================== -->
    <appender name="ASYNC_JSON" class="ch.qos.logback.classic.AsyncAppender">
        <queueSize>1024</queueSize>
        <discardingThreshold>0</discardingThreshold>
        <includeCallerData>false</includeCallerData>
        <appender-ref ref="JSON_FILE" />
    </appender>

    <!-- ============================== -->
    <!-- Profile-specific config         -->
    <!-- ============================== -->
    <springProfile name="dev">
        <root level="DEBUG">
            <appender-ref ref="CONSOLE" />
        </root>
    </springProfile>

    <springProfile name="staging">
        <root level="INFO">
            <appender-ref ref="CONSOLE" />
            <appender-ref ref="ASYNC_JSON" />
        </root>
    </springProfile>

    <springProfile name="prod">
        <root level="INFO">
            <appender-ref ref="ASYNC_JSON" />
            <appender-ref ref="ERROR_FILE" />
        </root>
        <!-- Reduce noise from frameworks in prod -->
        <logger name="org.springframework" level="WARN" />
        <logger name="org.hibernate" level="WARN" />
        <logger name="com.zaxxer.hikari" level="WARN" />
    </springProfile>

</configuration>
```

---

## 4.3 Correlation ID (MDC-Based Distributed Tracing)

A Correlation ID is a unique identifier attached to every request flowing through the system. It enables tracing a single user request across multiple services and log entries.

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String CORRELATION_HEADER = "X-Correlation-ID";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        String correlationId = request.getHeader(CORRELATION_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        // Set in MDC for logging
        MDC.put("correlationId", correlationId);
        MDC.put("requestPath", request.getMethod() + " " + request.getRequestURI());
        MDC.put("userId", extractUserId(request));

        // Add to response header for client tracing
        response.setHeader(CORRELATION_HEADER, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();  // Prevent memory leaks in thread pools
        }
    }

    private String extractUserId(HttpServletRequest request) {
        // Extract from JWT token
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                // Decode JWT and extract subject (simplified)
                return JwtUtils.extractSubject(authHeader.substring(7));
            } catch (Exception e) {
                return "anonymous";
            }
        }
        return "anonymous";
    }
}
```

---

## 4.4 Request/Response Logging

```java
@Component
@Slf4j
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        // Log incoming request
        log.info("Incoming Request: method={}, uri={}, queryString={}, remoteAddr={}",
                 request.getMethod(),
                 request.getRequestURI(),
                 request.getQueryString(),
                 request.getRemoteAddr());

        // Wrap response to capture status code
        ContentCachingResponseWrapper responseWrapper =
            new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(request, responseWrapper);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            // Log outgoing response
            log.info("Outgoing Response: status={}, duration={}ms, uri={}",
                     responseWrapper.getStatus(),
                     duration,
                     request.getRequestURI());

            // Alert on slow responses
            if (duration > 2000) {
                log.warn("SLOW_REQUEST: uri={}, duration={}ms — exceeds 2000ms threshold",
                         request.getRequestURI(), duration);
            }

            responseWrapper.copyBodyToResponse();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Skip health check and actuator endpoints
        String path = request.getRequestURI();
        return path.startsWith("/actuator") || path.startsWith("/health");
    }
}
```

---

## 4.5 Sensitive Data Masking

```java
@Component
public class SensitiveDataMasker {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("([a-zA-Z0-9._%+-]+)@([a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})");
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("\\b(\\d{3})\\d{4}(\\d{3})\\b");

    /**
     * Masks email: ravi.kumar@university.edu → r***@university.edu
     */
    public String maskEmail(String email) {
        if (email == null || !email.contains("@")) return email;
        String[] parts = email.split("@");
        String localPart = parts[0];
        String masked = localPart.charAt(0) + "***";
        return masked + "@" + parts[1];
    }

    /**
     * Masks phone: 9876543210 → 987****210
     */
    public String maskPhone(String phone) {
        if (phone == null || phone.length() < 10) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * Mask sensitive fields in a log message string
     */
    public String maskLogMessage(String message) {
        message = EMAIL_PATTERN.matcher(message)
            .replaceAll(m -> m.group(1).charAt(0) + "***@" + m.group(2));
        message = PHONE_PATTERN.matcher(message)
            .replaceAll("$1****$2");
        return message;
    }
}
```

---

## 4.6 Structured Log Output (JSON — Production)

Every log line in production is structured JSON, making it parseable by ELK Stack:

```json
{
  "@timestamp": "2026-04-22T17:49:54.123Z",
  "@version": "1",
  "message": "Notification created: id=a1b2c3d4, type=Result",
  "logger_name": "com.university.notification.service.NotificationServiceImpl",
  "thread_name": "http-nio-8080-exec-5",
  "level": "INFO",
  "correlationId": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
  "requestPath": "POST /api/notifications",
  "service": "notification-service",
  "environment": "prod"
}
```

---

## 4.7 ELK Stack Integration

```
┌────────────────┐    JSON logs     ┌───────────────┐     ┌────────────────┐     ┌──────────┐
│  Spring Boot   │────────────────▶│   Filebeat     │────▶│ Logstash       │────▶│ Elastic  │
│  Application   │                 │  (Log Shipper) │     │ (Transform)    │     │ search   │
└────────────────┘                 └───────────────┘     └────────────────┘     └────┬─────┘
                                                                                     │
                                                                                     ▼
                                                                               ┌──────────┐
                                                                               │  Kibana  │
                                                                               │ (Dashbrd)│
                                                                               └──────────┘
```

**Filebeat configuration:**

```yaml
# filebeat.yml
filebeat.inputs:
  - type: log
    enabled: true
    paths:
      - /var/log/notification-service/*.json
    json.keys_under_root: true
    json.add_error_key: true
    json.message_key: message

output.logstash:
  hosts: ["logstash:5044"]
```

---

# Stage 5 — Monitoring Strategy

## 5.1 Spring Boot Actuator Setup

### Dependencies

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

### Actuator Configuration

```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,loggers,env,caches
      base-path: /actuator
  endpoint:
    health:
      show-details: when-authorized
      show-components: always
      probes:
        enabled: true      # Enables /actuator/health/liveness and /actuator/health/readiness
    prometheus:
      enabled: true
  metrics:
    distribution:
      percentiles-histogram:
        http.server.requests: true
      percentiles:
        http.server.requests: 0.5, 0.90, 0.95, 0.99
      sla:
        http.server.requests: 100ms, 200ms, 500ms, 1s
    tags:
      application: notification-service
      environment: ${SPRING_PROFILES_ACTIVE:dev}
  tracing:
    sampling:
      probability: 1.0  # 100% in dev/staging; reduce to 0.1 (10%) in prod
  zipkin:
    tracing:
      endpoint: http://zipkin:9411/api/v2/spans

# Info endpoint
info:
  app:
    name: Notification Service
    version: '@project.version@'
    description: Campus notification management system
    java-version: ${java.version}
```

### Exposed Endpoints Summary

| Endpoint                          | Purpose                                     | Access    |
|-----------------------------------|---------------------------------------------|-----------|
| `/actuator/health`                | Overall health status                       | Public    |
| `/actuator/health/liveness`       | Kubernetes liveness probe                   | Public    |
| `/actuator/health/readiness`      | Kubernetes readiness probe                  | Public    |
| `/actuator/prometheus`            | Prometheus metrics scrape endpoint          | Internal  |
| `/actuator/metrics`               | List of all available metrics               | Admin     |
| `/actuator/info`                  | Application info                            | Public    |
| `/actuator/loggers`               | View/change log levels at runtime           | Admin     |

---

## 5.2 Custom Metrics (Micrometer)

```java
@Component
@Slf4j
public class NotificationMetrics {

    private final Counter notificationsCreated;
    private final Counter notificationsRead;
    private final Counter notificationsDeleted;
    private final AtomicInteger unreadGauge;
    private final Timer notificationCreationTimer;

    public NotificationMetrics(MeterRegistry registry) {
        // Counters — monotonically increasing
        this.notificationsCreated = Counter.builder("notification.created.total")
            .description("Total notifications created")
            .tag("service", "notification-service")
            .register(registry);

        this.notificationsRead = Counter.builder("notification.read.total")
            .description("Total notifications marked as read")
            .tag("service", "notification-service")
            .register(registry);

        this.notificationsDeleted = Counter.builder("notification.deleted.total")
            .description("Total notifications deleted")
            .tag("service", "notification-service")
            .register(registry);

        // Gauge — current unread count (sampled periodically)
        this.unreadGauge = registry.gauge("notification.unread.count",
            new AtomicInteger(0));

        // Timer — tracks creation latency distribution
        this.notificationCreationTimer = Timer.builder("notification.creation.duration")
            .description("Time to create a notification")
            .publishPercentiles(0.5, 0.95, 0.99)
            .register(registry);

        // Distribution summary — notification message length
        DistributionSummary.builder("notification.message.length")
            .description("Length of notification messages")
            .baseUnit("characters")
            .publishPercentiles(0.5, 0.95)
            .register(registry);
    }

    public void recordCreated(String type) {
        notificationsCreated.increment();
    }

    public void recordRead(boolean isBulk) {
        notificationsRead.increment();
    }

    public void recordDeleted() {
        notificationsDeleted.increment();
    }

    public Timer.Sample startTimer() {
        return Timer.start();
    }

    public void stopTimer(Timer.Sample sample) {
        sample.stop(notificationCreationTimer);
    }
}
```

---

## 5.3 Custom Health Indicators

```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Health health() {
        try {
            long start = System.currentTimeMillis();
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            long duration = System.currentTimeMillis() - start;

            if (duration > 1000) {
                return Health.down()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("responseTime", duration + "ms")
                    .withDetail("error", "Response time exceeds 1000ms threshold")
                    .build();
            }

            return Health.up()
                .withDetail("database", "PostgreSQL")
                .withDetail("responseTime", duration + "ms")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("database", "PostgreSQL")
                .withException(e)
                .build();
        }
    }
}

@Component
public class RedisHealthIndicator implements HealthIndicator {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public Health health() {
        try {
            String result = redisTemplate.getConnectionFactory()
                .getConnection().ping();

            return Health.up()
                .withDetail("redis", "Available")
                .withDetail("ping", result)
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("redis", "Unavailable")
                .withException(e)
                .build();
        }
    }
}
```

### Health Response Example

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "responseTime": "3ms"
      }
    },
    "redis": {
      "status": "UP",
      "details": {
        "redis": "Available",
        "ping": "PONG"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 107374182400,
        "free": 85899345920,
        "threshold": 10485760
      }
    }
  }
}
```

---

## 5.4 Prometheus Configuration

### `prometheus.yml`

```yaml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

scrape_configs:
  - job_name: 'notification-service'
    metrics_path: '/actuator/prometheus'
    scrape_interval: 10s
    static_configs:
      - targets: ['notification-app:8080']
        labels:
          application: 'notification-service'
          environment: 'production'

  - job_name: 'postgres-exporter'
    static_configs:
      - targets: ['postgres-exporter:9187']

  - job_name: 'redis-exporter'
    static_configs:
      - targets: ['redis-exporter:9121']

  - job_name: 'nginx-exporter'
    static_configs:
      - targets: ['nginx-exporter:9113']

rule_files:
  - 'alert_rules.yml'

alerting:
  alertmanagers:
    - static_configs:
        - targets: ['alertmanager:9093']
```

### Alert Rules — `alert_rules.yml`

```yaml
groups:
  - name: notification-service-alerts
    rules:
      # High Error Rate
      - alert: HighErrorRate
        expr: |
          (
            sum(rate(http_server_requests_seconds_count{application="notification-service", status=~"5.."}[5m]))
            /
            sum(rate(http_server_requests_seconds_count{application="notification-service"}[5m]))
          ) > 0.05
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "High error rate on Notification Service"
          description: "Error rate is {{ $value | humanizePercentage }} (threshold: 5%) for the last 5 minutes."

      # Slow Response Times
      - alert: SlowResponseTime
        expr: |
          histogram_quantile(0.95, 
            sum(rate(http_server_requests_seconds_bucket{application="notification-service"}[5m])) by (le)
          ) > 0.5
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "P95 latency exceeds 500ms"
          description: "95th percentile response time is {{ $value }}s."

      # Health Check Failure
      - alert: ServiceDown
        expr: up{job="notification-service"} == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Notification Service is down"
          description: "The notification service has been unreachable for more than 1 minute."

      # High Unread Count (potential delivery issue)
      - alert: HighUnreadCount
        expr: notification_unread_count > 10000
        for: 30m
        labels:
          severity: warning
        annotations:
          summary: "Unusually high unread notification count"
          description: "Unread count is {{ $value }}, which may indicate a delivery or display issue."

      # Database Connection Pool Exhaustion
      - alert: ConnectionPoolExhaustion
        expr: |
          hikaricp_connections_active{pool="HikariPool-1"} 
          / 
          hikaricp_connections_max{pool="HikariPool-1"} > 0.8
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "Database connection pool > 80% utilized"
```

---

## 5.5 Grafana Dashboard Design

### Dashboard: Notification Service Overview

**Panel Layout:**

```
┌──────────────────────────────────────────────────────────────────────┐
│                    Notification Service Dashboard                     │
├─────────────────┬────────────────┬────────────────┬──────────────────┤
│  Request Rate   │  Error Rate    │  P95 Latency   │  Uptime          │
│  (req/sec)      │  (%)           │  (ms)          │  (%)             │
│  [Stat Panel]   │  [Stat Panel]  │  [Stat Panel]  │  [Stat Panel]    │
├─────────────────┴────────────────┴────────────────┴──────────────────┤
│                    Request Rate by Endpoint (Time Series)             │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │  📈 GET /api/notifications ── POST /api/notifications           │ │
│  │       PATCH .../read ── DELETE ...                               │ │
│  └─────────────────────────────────────────────────────────────────┘ │
├─────────────────────────────────┬────────────────────────────────────┤
│  Response Time Distribution     │  Notifications Created / Read      │
│  (Histogram / Heatmap)          │  (Counter, Time Series)            │
│  ┌─────────────────────────┐    │  ┌──────────────────────────────┐  │
│  │  [Latency Heatmap]      │    │  │  [Created vs Read counters] │  │
│  └─────────────────────────┘    │  └──────────────────────────────┘  │
├─────────────────────────────────┴────────────────────────────────────┤
│                  Error Breakdown by Status Code                       │
│  ┌─────────────────────────────────────────────────────────────────┐ │
│  │  400 ██████  │  401 ███  │  403 ██  │  404 ████  │  500 █       │ │
│  └─────────────────────────────────────────────────────────────────┘ │
├──────────────────────────────────────────────────────────────────────┤
│  DB Connection Pool       │  Redis Cache Hit Rate    │  JVM Memory   │
│  (Active / Max)           │  (Hits / Total)          │  (Heap Usage) │
└──────────────────────────────────────────────────────────────────────┘
```

### Key Grafana Queries (PromQL)

```promql
# Request rate per second
rate(http_server_requests_seconds_count{application="notification-service"}[5m])

# Error rate percentage
sum(rate(http_server_requests_seconds_count{application="notification-service",status=~"5.."}[5m]))
/
sum(rate(http_server_requests_seconds_count{application="notification-service"}[5m])) * 100

# P95 latency
histogram_quantile(0.95,
  sum(rate(http_server_requests_seconds_bucket{application="notification-service"}[5m])) by (le)
)

# Notifications created per minute
rate(notification_created_total{service="notification-service"}[5m]) * 60

# Cache hit rate
sum(rate(cache_gets_total{result="hit"}[5m]))
/
sum(rate(cache_gets_total[5m])) * 100

# JVM heap usage
jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} * 100

# Active DB connections
hikaricp_connections_active{pool="HikariPool-1"}
```

---

## 5.6 Distributed Tracing (Zipkin)

```yaml
# application.yml — Tracing config
management:
  tracing:
    sampling:
      probability: 0.1  # Sample 10% of requests in production
  zipkin:
    tracing:
      endpoint: http://zipkin:9411/api/v2/spans
```

Trace propagation across services using W3C Trace Context headers:

```
Client → Nginx → Spring Boot App → PostgreSQL
  │                    │
  │  traceparent:      │  Span: db.query
  │  00-abc...-def..   │  Duration: 2ms
  │                    │
  └────────────────────┘
       Span: http.request
       Duration: 45ms
```

---

## 5.7 SLIs and SLOs

| SLI (Service Level Indicator)             | Measurement                                    | SLO (Objective) |
|-------------------------------------------|------------------------------------------------|-----------------|
| **Availability**                          | % of successful health checks                  | ≥ 99.9%         |
| **Latency (P50)**                         | Median response time                           | ≤ 50ms          |
| **Latency (P95)**                         | 95th percentile response time                  | ≤ 200ms         |
| **Latency (P99)**                         | 99th percentile response time                  | ≤ 500ms         |
| **Error Rate**                            | % of 5xx responses                             | ≤ 0.1%          |
| **Throughput**                            | Requests per second                            | ≥ 500 req/s     |
| **Notification Delivery Latency**         | Time from creation to delivery                 | ≤ 5s (P99)      |
| **Cache Hit Rate**                        | % of reads served from Redis                   | ≥ 80%           |

**Error Budget:**
- 99.9% availability = **8.76 hours** of allowed downtime per year
- 99.9% availability = **43.8 minutes** of allowed downtime per month

---

# Stage 6 — Production Deployment

## 6.1 Dockerfile (Multi-Stage Build)

```dockerfile
# ============================================
# Stage 1: Build — Compile and package the app
# ============================================
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# Copy dependency descriptor first (Docker layer caching)
COPY pom.xml mvnw ./
COPY .mvn/ .mvn/

# Download dependencies (cached unless pom.xml changes)
RUN ./mvnw dependency:go-offline -B

# Copy source code and build
COPY src/ src/
RUN ./mvnw package -DskipTests -B

# Extract layered JAR for optimized Docker layers
RUN java -Djarmode=layertools -jar target/*.jar extract --destination /extracted

# ============================================
# Stage 2: Runtime — Minimal production image
# ============================================
FROM eclipse-temurin:17-jre-alpine AS runtime

# Security: run as non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy extracted layers (ordered by change frequency)
COPY --from=builder /extracted/dependencies/ ./
COPY --from=builder /extracted/spring-boot-loader/ ./
COPY --from=builder /extracted/snapshot-dependencies/ ./
COPY --from=builder /extracted/application/ ./

# Create log directory
RUN mkdir -p /app/logs && chown -R appuser:appgroup /app

USER appuser

# JVM tuning for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:InitialRAMPercentage=50.0 \
               -XX:+UseG1GC \
               -XX:+HeapDumpOnOutOfMemoryError \
               -XX:HeapDumpPath=/app/logs/heapdump.hprof \
               -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=40s \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health/liveness || exit 1

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} org.springframework.boot.loader.launch.JarLauncher"]
```

**Why Multi-Stage?**
- **Build stage** uses `jdk-alpine` (~340MB) for compilation
- **Runtime stage** uses `jre-alpine` (~130MB) — ~60% smaller final image
- **Layer extraction** ensures that dependency layers (which rarely change) are cached, making rebuilds fast
- Only application code layer changes on each build (~5MB vs full JAR ~50MB)

---

## 6.2 Docker Compose

### `docker-compose.yml`

```yaml
version: '3.9'

services:
  # ========================
  # Application
  # ========================
  notification-app:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: notification-app
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/notifications_db
      - SPRING_DATASOURCE_USERNAME=app_user
      - SPRING_DATASOURCE_PASSWORD=${DB_PASSWORD}
      - SPRING_DATA_REDIS_HOST=redis
      - SPRING_DATA_REDIS_PORT=6379
      - SPRING_DATA_REDIS_PASSWORD=${REDIS_PASSWORD}
      - MANAGEMENT_ZIPKIN_TRACING_ENDPOINT=http://zipkin:9411/api/v2/spans
      - JWT_SECRET=${JWT_SECRET}
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - app-network
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 512M
          cpus: '1.0'
        reservations:
          memory: 256M
          cpus: '0.5'
    healthcheck:
      test: ["CMD", "wget", "--spider", "-q", "http://localhost:8080/actuator/health/liveness"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 40s

  # ========================
  # PostgreSQL Database
  # ========================
  postgres:
    image: postgres:16-alpine
    container_name: notification-postgres
    environment:
      POSTGRES_DB: notifications_db
      POSTGRES_USER: app_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
      - ./init-scripts:/docker-entrypoint-initdb.d  # SQL init scripts
    networks:
      - app-network
    restart: unless-stopped
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U app_user -d notifications_db"]
      interval: 10s
      timeout: 5s
      retries: 5

  # ========================
  # Redis Cache
  # ========================
  redis:
    image: redis:7-alpine
    container_name: notification-redis
    command: redis-server --requirepass ${REDIS_PASSWORD} --maxmemory 128mb --maxmemory-policy allkeys-lru
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    networks:
      - app-network
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "redis-cli", "-a", "${REDIS_PASSWORD}", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  # ========================
  # Prometheus
  # ========================
  prometheus:
    image: prom/prometheus:v2.50.0
    container_name: notification-prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./monitoring/prometheus.yml:/etc/prometheus/prometheus.yml
      - ./monitoring/alert_rules.yml:/etc/prometheus/alert_rules.yml
      - prometheus-data:/prometheus
    command:
      - '--config.file=/etc/prometheus/prometheus.yml'
      - '--storage.tsdb.retention.time=30d'
      - '--web.enable-lifecycle'
    networks:
      - app-network
    restart: unless-stopped

  # ========================
  # Grafana
  # ========================
  grafana:
    image: grafana/grafana:10.3.0
    container_name: notification-grafana
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_USER=admin
      - GF_SECURITY_ADMIN_PASSWORD=${GRAFANA_PASSWORD}
      - GF_USERS_ALLOW_SIGN_UP=false
    volumes:
      - grafana-data:/var/lib/grafana
      - ./monitoring/grafana/provisioning:/etc/grafana/provisioning
    depends_on:
      - prometheus
    networks:
      - app-network
    restart: unless-stopped

  # ========================
  # Zipkin (Distributed Tracing)
  # ========================
  zipkin:
    image: openzipkin/zipkin:3
    container_name: notification-zipkin
    ports:
      - "9411:9411"
    networks:
      - app-network
    restart: unless-stopped

  # ========================
  # Nginx Reverse Proxy
  # ========================
  nginx:
    image: nginx:1.25-alpine
    container_name: notification-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/ssl:/etc/nginx/ssl
    depends_on:
      - notification-app
    networks:
      - app-network
    restart: unless-stopped

networks:
  app-network:
    driver: bridge

volumes:
  postgres-data:
  redis-data:
  prometheus-data:
  grafana-data:
```

---

## 6.3 Nginx Reverse Proxy Configuration

### `nginx/nginx.conf`

```nginx
worker_processes auto;
error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

events {
    worker_connections 1024;
    use epoll;
}

http {
    # ========================
    # Basic Settings
    # ========================
    include       /etc/nginx/mime.types;
    default_type  application/json;

    log_format main '$remote_addr - $remote_user [$time_local] '
                    '"$request" $status $body_bytes_sent '
                    '"$http_referer" "$http_user_agent" '
                    'rt=$request_time uct=$upstream_connect_time urt=$upstream_response_time';

    access_log /var/log/nginx/access.log main;

    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;

    # ========================
    # Gzip Compression
    # ========================
    gzip on;
    gzip_vary on;
    gzip_proxied any;
    gzip_comp_level 6;
    gzip_types text/plain application/json application/javascript text/css;

    # ========================
    # Rate Limiting
    # ========================
    limit_req_zone $binary_remote_addr zone=api_limit:10m rate=100r/s;
    limit_req_zone $binary_remote_addr zone=login_limit:10m rate=5r/s;

    # ========================
    # Upstream (Application Servers)
    # ========================
    upstream notification_backend {
        least_conn;  # Load balancing strategy
        server notification-app:8080;
        # Add more instances for horizontal scaling:
        # server notification-app-2:8080;
        # server notification-app-3:8080;
        keepalive 32;
    }

    # ========================
    # HTTP → HTTPS Redirect
    # ========================
    server {
        listen 80;
        server_name api.university.edu;
        return 301 https://$host$request_uri;
    }

    # ========================
    # HTTPS Server
    # ========================
    server {
        listen 443 ssl http2;
        server_name api.university.edu;

        # SSL Configuration
        ssl_certificate     /etc/nginx/ssl/fullchain.pem;
        ssl_certificate_key /etc/nginx/ssl/privkey.pem;
        ssl_protocols       TLSv1.2 TLSv1.3;
        ssl_ciphers         HIGH:!aNULL:!MD5;
        ssl_prefer_server_ciphers on;
        ssl_session_cache   shared:SSL:10m;

        # Security Headers
        add_header X-Frame-Options DENY always;
        add_header X-Content-Type-Options nosniff always;
        add_header X-XSS-Protection "1; mode=block" always;
        add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
        add_header Content-Security-Policy "default-src 'self'" always;

        # ========================
        # API Routes
        # ========================
        location /api/ {
            limit_req zone=api_limit burst=20 nodelay;

            proxy_pass http://notification_backend;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;

            # Generate correlation ID if not present
            set $correlation_id $http_x_correlation_id;
            if ($correlation_id = '') {
                set $correlation_id $request_id;
            }
            proxy_set_header X-Correlation-ID $correlation_id;

            # Timeouts
            proxy_connect_timeout 5s;
            proxy_send_timeout 30s;
            proxy_read_timeout 30s;

            # Buffer settings
            proxy_buffering on;
            proxy_buffer_size 4k;
            proxy_buffers 8 4k;
        }

        # Health check (no rate limiting)
        location /actuator/health {
            proxy_pass http://notification_backend;
            proxy_set_header Host $host;
            access_log off;
        }

        # Block access to other actuator endpoints from outside
        location /actuator/ {
            deny all;
            return 403;
        }
    }
}
```

---

## 6.4 CI/CD Pipeline (GitHub Actions)

### `.github/workflows/ci-cd.yml`

```yaml
name: CI/CD Pipeline — Notification Service

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}/notification-service
  JAVA_VERSION: '17'

jobs:
  # ============================
  # Job 1: Build & Test
  # ============================
  build-and-test:
    name: Build & Test
    runs-on: ubuntu-latest

    services:
      postgres:
        image: postgres:16-alpine
        env:
          POSTGRES_DB: notifications_test
          POSTGRES_USER: test_user
          POSTGRES_PASSWORD: test_pass
        ports:
          - 5432:5432
        options: >-
          --health-cmd "pg_isready -U test_user -d notifications_test"
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

      redis:
        image: redis:7-alpine
        ports:
          - 6379:6379
        options: >-
          --health-cmd "redis-cli ping"
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up JDK ${{ env.JAVA_VERSION }}
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: 'maven'

      - name: Run unit tests
        run: ./mvnw test -B
        env:
          SPRING_DATASOURCE_URL: jdbc:postgresql://localhost:5432/notifications_test
          SPRING_DATASOURCE_USERNAME: test_user
          SPRING_DATASOURCE_PASSWORD: test_pass
          SPRING_DATA_REDIS_HOST: localhost

      - name: Run integration tests
        run: ./mvnw verify -P integration-tests -B
        env:
          SPRING_DATASOURCE_URL: jdbc:postgresql://localhost:5432/notifications_test
          SPRING_DATASOURCE_USERNAME: test_user
          SPRING_DATASOURCE_PASSWORD: test_pass

      - name: Generate test report
        if: always()
        uses: dorny/test-reporter@v1
        with:
          name: Test Results
          path: target/surefire-reports/*.xml
          reporter: java-junit

      - name: Upload JAR artifact
        uses: actions/upload-artifact@v4
        with:
          name: app-jar
          path: target/*.jar
          retention-days: 7

  # ============================
  # Job 2: Code Quality
  # ============================
  code-quality:
    name: Code Quality Analysis
    runs-on: ubuntu-latest
    needs: build-and-test

    steps:
      - name: Checkout code
        uses: actions/checkout@v4
        with:
          fetch-depth: 0  # Full history for SonarQube

      - name: Set up JDK
        uses: actions/setup-java@v4
        with:
          java-version: ${{ env.JAVA_VERSION }}
          distribution: 'temurin'
          cache: 'maven'

      - name: SonarQube scan
        run: ./mvnw sonar:sonar -Dsonar.host.url=${{ secrets.SONAR_HOST }} -Dsonar.token=${{ secrets.SONAR_TOKEN }} -B

  # ============================
  # Job 3: Build & Push Docker Image
  # ============================
  docker-build-push:
    name: Build & Push Docker Image
    runs-on: ubuntu-latest
    needs: [build-and-test, code-quality]
    if: github.ref == 'refs/heads/main'

    permissions:
      contents: read
      packages: write

    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Log in to GitHub Container Registry
        uses: docker/login-action@v3
        with:
          registry: ${{ env.REGISTRY }}
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}

      - name: Extract metadata
        id: meta
        uses: docker/metadata-action@v5
        with:
          images: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}
          tags: |
            type=sha,prefix=
            type=raw,value=latest

      - name: Build and push Docker image
        uses: docker/build-push-action@v5
        with:
          context: .
          push: true
          tags: ${{ steps.meta.outputs.tags }}
          labels: ${{ steps.meta.outputs.labels }}
          cache-from: type=gha
          cache-to: type=gha,mode=max

  # ============================
  # Job 4: Deploy to Staging
  # ============================
  deploy-staging:
    name: Deploy to Staging
    runs-on: ubuntu-latest
    needs: docker-build-push
    environment: staging

    steps:
      - name: Deploy to staging server
        uses: appleboy/ssh-action@v1
        with:
          host: ${{ secrets.STAGING_HOST }}
          username: ${{ secrets.STAGING_USER }}
          key: ${{ secrets.STAGING_SSH_KEY }}
          script: |
            cd /opt/notification-service
            docker compose pull
            docker compose up -d --remove-orphans
            docker compose exec notification-app wget -q --spider http://localhost:8080/actuator/health/readiness
            echo "✅ Staging deployment successful"

  # ============================
  # Job 5: Deploy to Production
  # ============================
  deploy-production:
    name: Deploy to Production
    runs-on: ubuntu-latest
    needs: deploy-staging
    environment: production  # Requires manual approval

    steps:
      - name: Blue-Green deployment
        uses: appleboy/ssh-action@v1
        with:
          host: ${{ secrets.PROD_HOST }}
          username: ${{ secrets.PROD_USER }}
          key: ${{ secrets.PROD_SSH_KEY }}
          script: |
            cd /opt/notification-service

            # Pull new image
            docker compose pull

            # Start new (green) container alongside old (blue)
            docker compose up -d --no-deps --scale notification-app=2 notification-app

            # Wait for green container health check
            sleep 30

            # Health check on new container
            NEW_CONTAINER=$(docker compose ps -q notification-app | tail -1)
            docker exec $NEW_CONTAINER wget -q --spider http://localhost:8080/actuator/health/readiness

            # If healthy, remove old container
            OLD_CONTAINER=$(docker compose ps -q notification-app | head -1)
            docker stop $OLD_CONTAINER
            docker rm $OLD_CONTAINER

            # Scale back to 1
            docker compose up -d --no-deps --scale notification-app=1 notification-app

            echo "✅ Production blue-green deployment complete"
```

---

## 6.5 Environment & Profile Management

### Spring Profiles

```yaml
# application.yml (shared / default)
spring:
  application:
    name: notification-service
  jpa:
    open-in-view: false
    properties:
      hibernate:
        jdbc.batch_size: 25
        order_inserts: true
        order_updates: true

server:
  port: 8080
  shutdown: graceful
  tomcat:
    max-threads: 200
    accept-count: 100
    connection-timeout: 5s

---
# application-dev.yml
spring:
  config:
    activate:
      on-profile: dev
  datasource:
    url: jdbc:postgresql://localhost:5432/notifications_dev
    username: dev_user
    password: dev_pass
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update
  data:
    redis:
      host: localhost
      port: 6379

logging:
  level:
    root: DEBUG
    com.university.notification: TRACE
    org.hibernate.SQL: DEBUG

---
# application-staging.yml
spring:
  config:
    activate:
      on-profile: staging
  datasource:
    url: jdbc:postgresql://staging-db:5432/notifications_staging
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
  jpa:
    hibernate:
      ddl-auto: validate

logging:
  level:
    root: INFO

---
# application-prod.yml
spring:
  config:
    activate:
      on-profile: prod
  datasource:
    url: jdbc:postgresql://${DB_HOST}:5432/${DB_NAME}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 30
      minimum-idle: 10
      max-lifetime: 1800000       # 30 minutes
      connection-timeout: 5000    # 5 seconds
      leak-detection-threshold: 30000  # 30 seconds
  jpa:
    hibernate:
      ddl-auto: none    # Never auto-modify schema in production
    show-sql: false
  data:
    redis:
      host: ${REDIS_HOST}
      port: 6379
      password: ${REDIS_PASSWORD}
      timeout: 2000

logging:
  level:
    root: WARN
    com.university.notification: INFO
```

---

## 6.6 Secrets Management

### Environment Variables (`.env` file — never committed to Git)

```env
# .env (local development) — added to .gitignore
DB_PASSWORD=supersecretpassword
REDIS_PASSWORD=redispassword123
JWT_SECRET=myJwtSecretKeyThatIsAtLeast256BitsLong
GRAFANA_PASSWORD=admin123
```

### Kubernetes Secrets (Production)

```yaml
# k8s/secrets.yml
apiVersion: v1
kind: Secret
metadata:
  name: notification-service-secrets
  namespace: production
type: Opaque
data:
  DB_PASSWORD: c3VwZXJzZWNyZXRwYXNzd29yZA==      # base64 encoded
  REDIS_PASSWORD: cmVkaXNwYXNzd29yZDEyMw==
  JWT_SECRET: bXlKd3RTZWNyZXRLZXk=

---
# k8s/deployment.yml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: notification-service
  namespace: production
spec:
  replicas: 3
  selector:
    matchLabels:
      app: notification-service
  template:
    metadata:
      labels:
        app: notification-service
    spec:
      containers:
        - name: notification-service
          image: ghcr.io/university/notification-service:latest
          ports:
            - containerPort: 8080
          envFrom:
            - secretRef:
                name: notification-service-secrets
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "prod"
          resources:
            requests:
              memory: "256Mi"
              cpu: "250m"
            limits:
              memory: "512Mi"
              cpu: "1000m"
          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 15
            timeoutSeconds: 5
            failureThreshold: 3
          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8080
            initialDelaySeconds: 20
            periodSeconds: 10
            timeoutSeconds: 5
            failureThreshold: 3
          startupProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 10
            periodSeconds: 5
            failureThreshold: 12  # 12 * 5s = 60s max startup time
```

---

## 6.7 Horizontal Scaling Strategy

### Stateless Design Principles

The notification service is designed to be **stateless** — all state lives in PostgreSQL and Redis, not in the application process. This enables horizontal scaling:

1. **No in-memory sessions** — JWT tokens are self-contained; no server-side session store
2. **No local file storage** — Logs are written to stdout/stderr (captured by Docker) or shipped via Filebeat
3. **No singleton patterns** — All services are request-scoped or use external state (Redis)
4. **Database connection pooling** — HikariCP manages connections per instance; each replica gets its own pool

### Architecture with Horizontal Scaling

```
                        ┌─────────────────┐
                        │   Load Balancer  │
                        │   (Nginx / ALB)  │
                        └────────┬────────┘
                                 │
                    ┌────────────┼────────────┐
                    ▼            ▼            ▼
             ┌──────────┐ ┌──────────┐ ┌──────────┐
             │  App #1  │ │  App #2  │ │  App #3  │
             │ (8080)   │ │ (8080)   │ │ (8080)   │
             └────┬─────┘ └────┬─────┘ └────┬─────┘
                  │            │            │
         ┌────────┴────────────┴────────────┴────────┐
         ▼                     ▼                      ▼
  ┌──────────────┐      ┌──────────┐          ┌────────────┐
  │  PostgreSQL  │      │  Redis   │          │ Prometheus │
  │ (Primary +   │      │ (Cluster │          │ + Grafana  │
  │  2 Replicas) │      │  Mode)   │          │            │
  └──────────────┘      └──────────┘          └────────────┘
```

### Blue-Green Deployment Strategy

```
Time T0 (Before Deployment):
┌─────────────┐
│  BLUE (v1)  │  ◀── Live traffic
│  Active     │
└─────────────┘

Time T1 (Deploy Green):
┌─────────────┐    ┌──────────────┐
│  BLUE (v1)  │    │  GREEN (v2)  │
│  Active     │    │  Starting... │
└─────────────┘    └──────────────┘

Time T2 (Health Check Passes):
┌─────────────┐    ┌──────────────┐
│  BLUE (v1)  │    │  GREEN (v2)  │  ◀── Health check ✅
│  Active     │    │  Ready       │
└─────────────┘    └──────────────┘

Time T3 (Switch Traffic):
┌─────────────┐    ┌──────────────┐
│  BLUE (v1)  │    │  GREEN (v2)  │  ◀── Live traffic
│  Draining   │    │  Active      │
└─────────────┘    └──────────────┘

Time T4 (Cleanup):
                   ┌──────────────┐
                   │  GREEN (v2)  │  ◀── Live traffic
                   │  Active      │
                   └──────────────┘
```

**Rollback:** If GREEN fails health checks, traffic stays on BLUE. No downtime.

---

## Summary

This document provides a complete, production-grade system design for a campus Notification System. The design covers:

| Stage | Topic                  | Key Technologies                                   |
|-------|------------------------|-----------------------------------------------------|
| 1     | REST API Design        | 7 RESTful endpoints with full request/response specs |
| 2     | Database Design        | PostgreSQL 16, ENUM types, indexes, partitioning     |
| 3     | Query Optimization     | Composite indexes, covering indexes, cursor pagination, 25,000x improvement |
| 4     | Logging Strategy       | SLF4J + Logback, structured JSON, MDC correlation IDs, ELK Stack |
| 5     | Monitoring Strategy    | Actuator, Micrometer, Prometheus, Grafana, Zipkin, SLIs/SLOs |
| 6     | Production Deployment  | Multi-stage Docker, docker-compose, Nginx, GitHub Actions CI/CD, blue-green deploy |

---

> *"A system is only as reliable as the weakest link in its observability, deployment, and data management chain."*
