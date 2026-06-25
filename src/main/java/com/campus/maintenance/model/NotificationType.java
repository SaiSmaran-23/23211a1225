package com.campus.maintenance.model;

import java.util.Arrays;

/**
 * Enumeration of supported notification types from the external API.
 *
 * <p>Provides a case-insensitive factory method {@link #fromString(String)}
 * for converting string values received from the external API into
 * type-safe enum constants.</p>
 */
public enum NotificationType {

    RESULT,
    PLACEMENT,
    EVENT,
    ANNOUNCEMENT;

    /**
     * Converts a string to the corresponding {@link NotificationType} constant
     * using case-insensitive matching.
     *
     * @param type the notification type string (e.g. "Result", "result", "RESULT")
     * @return the matching {@link NotificationType} enum constant
     * @throws IllegalArgumentException if the type string does not match any known type
     */
    public static NotificationType fromString(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Notification type must not be null or blank");
        }

        return Arrays.stream(values())
                .filter(nt -> nt.name().equalsIgnoreCase(type.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown notification type: '" + type + "'. Valid types are: " +
                                Arrays.toString(values())
                ));
    }
}
