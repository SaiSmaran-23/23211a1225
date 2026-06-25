
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /build


COPY .mvn .mvn
COPY mvnw .
COPY mvnw.cmd .


RUN chmod +x mvnw

RUN ./mvnw dependency:go-offline -B


COPY src ./src
RUN ./mvnw clean package -DskipTests -B


FROM eclipse-temurin:21-jre AS runtime

LABEL maintainer="Campus Engineering Team <engineering@campus.com>"
LABEL description="Campus Maintenance Scheduler API"
LABEL version="1.0.0"


RUN groupadd --system appgroup && \
    useradd --system --gid appgroup --create-home appuser

WORKDIR /app


COPY --from=builder /build/target/maintenance-scheduler-*.jar app.jar

# Create directories for logs and temp files with correct ownership
RUN mkdir -p /app/logs /app/tmp && \
    chown -R appuser:appgroup /app


USER appuser


EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -XX:InitialRAMPercentage=50.0 \
    -XX:+UseG1GC \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/app/logs/heapdump.hprof \
    -Djava.io.tmpdir=/app/tmp \
    -Djava.security.egd=file:/dev/./urandom"

HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
