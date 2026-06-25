package com.campus.maintenance.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

/**
 * Wrapper DTO for the external API response.
 * Supports both a wrapped object (with a "tasks" field) and direct list deserialization.
 * When the external API returns a JSON object containing a list of tasks,
 * this wrapper captures that structure.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalTasksResponse {

    @JsonProperty("tasks")
    private List<MaintenanceTaskDto> tasks;
}
