package com.campus.maintenance.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * HTTP request/response logging filter that executes once per request.
 *
 * <p>This filter captures and logs the following information for every
 * inbound HTTP request:</p>
 * <ul>
 *   <li>HTTP method and request URI (with query string)</li>
 *   <li>Request headers</li>
 *   <li>Response HTTP status code</li>
 *   <li>Total request processing duration in milliseconds</li>
 *   <li>Correlation ID (from {@code X-Correlation-ID} header, or auto-generated UUID)</li>
 * </ul>
 *
 * <p>The correlation ID is placed into the SLF4J MDC under the key
 * {@code correlationId} so it appears in all log lines produced during
 * request processing, and is also set on the outbound response header.</p>
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoggingFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String MDC_CORRELATION_ID_KEY = "correlationId";

    /**
     * Filters each request by logging method, URI, headers, and duration,
     * while managing the correlation ID lifecycle.
     *
     * @param request     the inbound HTTP request
     * @param response    the outbound HTTP response
     * @param filterChain the filter chain to delegate to
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        String correlationId = resolveCorrelationId(request);

        // Place correlation ID in MDC so it's available in all log statements
        MDC.put(MDC_CORRELATION_ID_KEY, correlationId);

        // Set correlation ID on the response header for client-side tracing
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            logRequest(request, correlationId);

            filterChain.doFilter(request, response);

            long duration = System.currentTimeMillis() - startTime;
            logResponse(request, response, correlationId, duration);
        } finally {
            // Always clean up MDC to prevent leaking into thread-pool threads
            MDC.remove(MDC_CORRELATION_ID_KEY);
        }
    }

    /**
     * Resolves the correlation ID from the incoming request. If the
     * {@code X-Correlation-ID} header is present and non-blank, its value
     * is used. Otherwise, a new UUID is generated.
     *
     * @param request the inbound HTTP request
     * @return the resolved correlation ID
     */
    private String resolveCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
            log.trace("No {} header found, generated new correlation ID: {}",
                    CORRELATION_ID_HEADER, correlationId);
        }
        return correlationId;
    }

    /**
     * Logs details of the incoming HTTP request including method, URI,
     * query string, client IP, and headers.
     *
     * @param request       the inbound HTTP request
     * @param correlationId the correlation ID for this request
     */
    private void logRequest(HttpServletRequest request, String correlationId) {
        String queryString = request.getQueryString();
        String fullUri = queryString != null
                ? request.getRequestURI() + "?" + queryString
                : request.getRequestURI();

        log.info(">>> Incoming Request: {} {} | Client: {} | Correlation-ID: {}",
                request.getMethod(),
                fullUri,
                request.getRemoteAddr(),
                correlationId);

        if (log.isDebugEnabled()) {
            String headers = Collections.list(request.getHeaderNames()).stream()
                    .filter(name -> !name.equalsIgnoreCase("authorization")) // Exclude sensitive headers
                    .map(name -> name + "=" + Collections.list(request.getHeaders(name))
                            .stream()
                            .collect(Collectors.joining(", ")))
                    .collect(Collectors.joining(" | "));

            log.debug(">>> Request Headers: {}", headers);
        }
    }

    /**
     * Logs details of the outbound HTTP response including status code
     * and processing duration.
     *
     * @param request       the original HTTP request
     * @param response      the outbound HTTP response
     * @param correlationId the correlation ID for this request
     * @param durationMs    the total request processing time in milliseconds
     */
    private void logResponse(
            HttpServletRequest request,
            HttpServletResponse response,
            String correlationId,
            long durationMs) {

        log.info("<<< Outgoing Response: {} {} | Status: {} | Duration: {}ms | Correlation-ID: {}",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                durationMs,
                correlationId);
    }

    /**
     * Determines whether this filter should be skipped for the given request.
     * Actuator and Swagger/OpenAPI endpoints are excluded from logging to
     * reduce noise.
     *
     * @param request the inbound HTTP request
     * @return {@code true} if the request should not be filtered
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-resources")
                || path.contains("/favicon.ico");
    }
}
