package com.campus.maintenance.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Request DTO for the maintenance schedule optimization endpoint.
 * Contains the available hours (capacity) for the knapsack algorithm.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRequest {

    @NotNull(message = "Available hours must not be null")
    @Min(value = 1, message = "Available hours must be at least 1")
    @Max(value = 10000, message = "Available hours must not exceed 10000")
    private Integer availableHours;
}
