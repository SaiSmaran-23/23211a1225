package com.campus.maintenance.model;

import lombok.*;

/**
 * Domain model representing a vehicle maintenance task.
 * This is the internal representation, decoupled from the external API DTO.
 *
 * <p>Each task has:
 * <ul>
 *   <li><strong>taskId</strong> – unique identifier for the task</li>
 *   <li><strong>duration</strong> – time required to complete the task (in hours)</li>
 *   <li><strong>impact</strong> – impact/priority score of completing the task</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceTask {

    private String taskId;
    private int duration;
    private int impact;
}
