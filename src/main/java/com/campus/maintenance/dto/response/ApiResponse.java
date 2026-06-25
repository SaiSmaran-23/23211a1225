package com.campus.maintenance.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Generic wrapper for all API responses returned by the Maintenance Scheduler.
 *
 * <p>Provides a consistent response envelope with a success flag, human-readable
 * message, optional payload data, and a server-side timestamp.</p>
 *
 * <p>Usage examples:</p>
 * <pre>{@code
 * // Successful response with data
 * ApiResponse.success(taskDto, "Task retrieved successfully");
 *
 * // Error response
 * ApiResponse.error("Task not found");
 * }</pre>
 *
 * @param <T> the type of the response payload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * Indicates whether the request was processed successfully.
     */
    private boolean success;

    /**
     * A human-readable message describing the result of the operation.
     */
    private String message;

    /**
     * The response payload. May be {@code null} for error responses
     * or operations that do not return data.
     */
    private T data;

    /**
     * The server-side timestamp when this response was generated.
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Creates a successful API response containing the given data and message.
     *
     * @param data    the response payload
     * @param message a human-readable success message
     * @param <T>     the type of the response payload
     * @return a new ApiResponse indicating success
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a successful API response containing the given data
     * with a default success message.
     *
     * @param data the response payload
     * @param <T>  the type of the response payload
     * @return a new ApiResponse indicating success
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Operation completed successfully");
    }

    /**
     * Creates an error API response with the given error message
     * and no payload data.
     *
     * @param message a human-readable error message
     * @param <T>     the type of the (absent) response payload
     * @return a new ApiResponse indicating failure
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
