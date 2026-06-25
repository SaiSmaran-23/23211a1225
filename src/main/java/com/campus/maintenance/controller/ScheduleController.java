package com.campus.maintenance.controller;

import com.campus.maintenance.dto.request.ScheduleRequest;
import com.campus.maintenance.dto.response.ApiResponse;
import com.campus.maintenance.dto.response.MaintenanceTaskDto;
import com.campus.maintenance.dto.response.ScheduleResponse;
import com.campus.maintenance.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for vehicle maintenance scheduling operations.
 *
 * <p>Provides endpoints to optimize a maintenance schedule using the 0/1 Knapsack
 * algorithm and to retrieve all available maintenance tasks from the external API.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Vehicle Maintenance Scheduling",
     description = "APIs for optimizing vehicle maintenance schedules and retrieving tasks")
public class ScheduleController {

    private final ScheduleService scheduleService;

    /**
     * Optimizes the maintenance schedule based on available hours.
     *
     * <p>Uses the 0/1 Knapsack dynamic programming algorithm to select the
     * combination of tasks that maximizes total impact without exceeding
     * the available hours.</p>
     *
     * @param request the schedule request containing available hours
     * @return optimized schedule with selected tasks, total duration, and total impact
     */
    @PostMapping("/schedule")
    @Operation(
            summary = "Optimize maintenance schedule",
            description = "Applies the 0/1 Knapsack algorithm to select maintenance tasks " +
                          "that maximize impact within the given available hours."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Schedule optimized successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Internal server error or external API failure"
            )
    })
    public ResponseEntity<ApiResponse<ScheduleResponse>> optimizeSchedule(
            @Valid @RequestBody ScheduleRequest request) {

        log.info("Received schedule optimization request with availableHours={}",
                request.getAvailableHours());

        ScheduleResponse response = scheduleService.optimizeSchedule(request.getAvailableHours());

        log.info("Schedule optimization completed: {} tasks selected, totalImpact={}",
                response.getSelectedTasks().size(), response.getTotalImpact());

        return ResponseEntity.ok(
                ApiResponse.success(response, "Schedule optimized successfully")
        );
    }

    /**
     * Retrieves all available maintenance tasks from the external API.
     *
     * @return list of all maintenance tasks
     */
    @GetMapping("/tasks")
    @Operation(
            summary = "Get all maintenance tasks",
            description = "Fetches all available vehicle maintenance tasks from the external API."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Tasks retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Internal server error or external API failure"
            )
    })
    public ResponseEntity<ApiResponse<List<MaintenanceTaskDto>>> getAllTasks() {

        log.info("Received request to fetch all maintenance tasks");

        List<MaintenanceTaskDto> tasks = scheduleService.getAllTasks();

        log.info("Returning {} maintenance tasks", tasks.size());

        return ResponseEntity.ok(
                ApiResponse.success(tasks, "Tasks retrieved successfully")
        );
    }
}
