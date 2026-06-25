package com.campus.maintenance.exception;

import java.io.Serial;

/**
 * Exception thrown when a client request is invalid or cannot be processed
 * due to business rule violations.
 *
 * <p>This exception is used for cases where the request is syntactically
 * correct but violates application-level constraints (e.g., scheduling a
 * task in the past, duplicate entries). It maps to an HTTP 400 Bad Request
 * response via the global exception handler.</p>
 */
public class InvalidRequestException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The name of the field that caused the validation failure, if applicable.
     */
    private final String fieldName;

    /**
     * The rejected value, if applicable.
     */
    private final Object rejectedValue;

    /**
     * Constructs a new InvalidRequestException with a detail message.
     *
     * @param message the detail message
     */
    public InvalidRequestException(String message) {
        super(message);
        this.fieldName = null;
        this.rejectedValue = null;
    }

    /**
     * Constructs a new InvalidRequestException with a detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public InvalidRequestException(String message, Throwable cause) {
        super(message, cause);
        this.fieldName = null;
        this.rejectedValue = null;
    }

    /**
     * Constructs a new InvalidRequestException with field-level context.
     *
     * @param fieldName     the name of the field that caused the error
     * @param rejectedValue the rejected value
     * @param message       the detail message
     */
    public InvalidRequestException(String fieldName, Object rejectedValue, String message) {
        super(String.format("Invalid value '%s' for field '%s': %s", rejectedValue, fieldName, message));
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    /**
     * Returns the name of the field that caused the validation failure.
     *
     * @return the field name, or null if not field-specific
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * Returns the rejected value.
     *
     * @return the rejected value, or null if not applicable
     */
    public Object getRejectedValue() {
        return rejectedValue;
    }
}
