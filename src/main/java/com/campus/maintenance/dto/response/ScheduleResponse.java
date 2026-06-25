package com.campus.maintenance.dto.response;

import lombok.*;

import java.util.List;

/**
 * Response DTO containing the optimized maintenance schedule.
 * Includes selected task names, total duration consumed, and total impact achieved.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleResponse {

    private List<String> selectedTasks;
    private int totalDuration;
    private int totalImpact;
}
