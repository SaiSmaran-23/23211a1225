package com.campus.maintenance.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * DTO representing a single maintenance task as returned by the external API.
 * Uses Jackson annotations to map external JSON field names to Java fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceTaskDto {

    @JsonProperty("TaskID")
    private String taskId;

    @JsonProperty("Duration")
    private int duration;

    @JsonProperty("Impact")
    private int impact;
}
