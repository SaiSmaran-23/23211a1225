package com.campus.maintenance.service;

import com.campus.maintenance.dto.response.MaintenanceTaskDto;
import com.campus.maintenance.dto.response.ScheduleResponse;

import java.util.List;

/**
 * Service interface for vehicle maintenance scheduling operations.
 */
public interface ScheduleService {

    /**
     * Optimizes the maintenance schedule using the 0/1 Knapsack algorithm.
     * Fetches tasks from the external API and selects the optimal subset
     * that maximizes impact within the given available hours.
     *
     * @param availableHours the maximum hours available for maintenance
     * @return a {@link ScheduleResponse} with the optimized schedule
     */
    ScheduleResponse optimizeSchedule(int availableHours);

    /**
     * Retrieves all available maintenance tasks from the external API.
     *
     * @return a list of {@link MaintenanceTaskDto} objects
     */
    List<MaintenanceTaskDto> getAllTasks();
}
