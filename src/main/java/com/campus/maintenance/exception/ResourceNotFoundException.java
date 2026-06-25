package com.campus.maintenance.exception;

import java.io.Serial;

/**
 * Exception thrown when a requested resource cannot be found.
 *
 * <p>This exception is typically thrown by service-layer methods when a
 * lookup by identifier returns no result. It maps to an HTTP 404 Not Found
 * response via the global exception handler.</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The type/name of the resource that was not found (e.g., "MaintenanceTask").
     */
    private final String resourceName;

    /**
     * The name of the field used for the lookup (e.g., "id").
     */
    private final String fieldName;

    /**
     * The value of the field used for the lookup.
     */
    private final Object fieldValue;

    /**
     * Constructs a new ResourceNotFoundException with a formatted message.
     *
     * @param resourceName the type of resource that was not found
     * @param fieldName    the field used for the lookup
     * @param fieldValue   the value of the lookup field
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Constructs a new ResourceNotFoundException with a custom message.
     *
     * @param message the detail message
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = "Resource";
        this.fieldName = "unknown";
        this.fieldValue = "unknown";
    }

    /**
     * Returns the type of resource that was not found.
     *
     * @return the resource type name
     */
    public String getResourceName() {
        return resourceName;
    }

    /**
     * Returns the field name used for the lookup.
     *
     * @return the field name
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * Returns the field value used for the lookup.
     *
     * @return the field value
     */
    public Object getFieldValue() {
        return fieldValue;
    }
}
