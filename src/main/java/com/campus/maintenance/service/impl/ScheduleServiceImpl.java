package com.campus.maintenance.service.impl;

import com.campus.maintenance.dto.response.MaintenanceTaskDto;
import com.campus.maintenance.dto.response.ScheduleResponse;
import com.campus.maintenance.model.MaintenanceTask;
import com.campus.maintenance.service.ExternalApiClient;
import com.campus.maintenance.service.ScheduleService;
import com.campus.maintenance.util.KnapsackSolver;
import com.campus.maintenance.util.KnapsackSolver.KnapsackResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ScheduleService} that orchestrates fetching tasks
 * from the external API and running the 0/1 Knapsack optimization algorithm.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ExternalApiClient externalApiClient;

    /**
     * Optimizes the maintenance schedule by fetching tasks from the external API
     * and applying the 0/1 Knapsack algorithm to maximize impact within the
     * available hours constraint.
     *
     * @param availableHours the maximum hours available for maintenance
     * @return a {@link ScheduleResponse} with the selected tasks and totals
     */
    @Override
    public ScheduleResponse optimizeSchedule(int availableHours) {
        log.info("Optimizing maintenance schedule for {} available hours", availableHours);

        // Step 1: Fetch tasks from the external API
        List<MaintenanceTask> tasks = externalApiClient.fetchTasks();

        if (tasks.isEmpty()) {
            log.warn("No maintenance tasks available — returning empty schedule");
            return ScheduleResponse.builder()
                    .selectedTasks(Collections.emptyList())
                    .totalDuration(0)
                    .totalImpact(0)
                    .build();
        }

        log.info("Fetched {} tasks, running knapsack optimization", tasks.size());

        // Step 2: Run the 0/1 Knapsack algorithm
        KnapsackResult result = KnapsackSolver.solve(tasks, availableHours);

        // Step 3: Map selected tasks to task IDs for the response
        List<String> selectedTaskIds = result.getSelectedTasks().stream()
                .map(MaintenanceTask::getTaskId)
                .collect(Collectors.toList());

        log.info("Optimization complete: {} tasks selected, totalDuration={}, totalImpact={}",
                selectedTaskIds.size(), result.getTotalDuration(), result.getTotalImpact());

        return ScheduleResponse.builder()
                .selectedTasks(selectedTaskIds)
                .totalDuration(result.getTotalDuration())
                .totalImpact(result.getTotalImpact())
                .build();
    }

    /**
     * Retrieves all maintenance tasks from the external API and maps them
     * to DTOs for the REST response.
     *
     * @return list of {@link MaintenanceTaskDto} objects
     */
    @Override
    public List<MaintenanceTaskDto> getAllTasks() {
        log.info("Retrieving all maintenance tasks from external API");

        List<MaintenanceTask> tasks = externalApiClient.fetchTasks();

        List<MaintenanceTaskDto> taskDtos = tasks.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        log.info("Retrieved {} maintenance tasks", taskDtos.size());
        return taskDtos;
    }

    /**
     * Maps a domain model to the response DTO.
     *
     * @param task the domain model
     * @return the corresponding DTO
     */
    private MaintenanceTaskDto mapToDto(MaintenanceTask task) {
        return MaintenanceTaskDto.builder()
                .taskId(task.getTaskId())
                .duration(task.getDuration())
                .impact(task.getImpact())
                .build();
    }
}
