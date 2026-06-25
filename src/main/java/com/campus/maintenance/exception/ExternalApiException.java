package com.campus.maintenance.exception;

import java.io.Serial;

/**
 * Exception thrown when an external API call fails.
 *
 * <p>This exception is used to wrap errors from downstream services
 * such as the maintenance tasks API or notifications API. It results
 * in an HTTP 502 Bad Gateway response being returned to the client.</p>
 */
public class ExternalApiException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The name or identifier of the external service that failed.
     */
    private final String serviceName;

    /**
     * The HTTP status code returned by the external service, if available.
     */
    private final Integer statusCode;

    /**
     * Constructs a new ExternalApiException with the specified detail message.
     *
     * @param message the detail message
     */
    public ExternalApiException(String message) {
        super(message);
        this.serviceName = "Unknown";
        this.statusCode = null;
    }

    /**
     * Constructs a new ExternalApiException with the specified detail message
     * and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
        this.serviceName = "Unknown";
        this.statusCode = null;
    }

    /**
     * Constructs a new ExternalApiException with service context.
     *
     * @param serviceName the name of the external service that failed
     * @param message     the detail message
     * @param statusCode  the HTTP status code returned by the external service
     */
    public ExternalApiException(String serviceName, String message, Integer statusCode) {
        super(String.format("External API error from '%s' (status=%d): %s", serviceName, statusCode, message));
        this.serviceName = serviceName;
        this.statusCode = statusCode;
    }

    /**
     * Constructs a new ExternalApiException with service context and cause.
     *
     * @param serviceName the name of the external service that failed
     * @param message     the detail message
     * @param cause       the cause of this exception
     */
    public ExternalApiException(String serviceName, String message, Throwable cause) {
        super(String.format("External API error from '%s': %s", serviceName, message), cause);
        this.serviceName = serviceName;
        this.statusCode = null;
    }

    /**
     * Returns the name of the external service that caused this exception.
     *
     * @return the service name
     */
    public String getServiceName() {
        return serviceName;
    }

    /**
     * Returns the HTTP status code from the external service, or {@code null}
     * if not available.
     *
     * @return the status code, or null
     */
    public Integer getStatusCode() {
        return statusCode;
    }
}
