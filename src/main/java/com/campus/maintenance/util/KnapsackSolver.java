package com.campus.maintenance.util;

import com.campus.maintenance.model.MaintenanceTask;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Solves the 0/1 Knapsack Problem using Dynamic Programming.
 *
 * <h3>Problem Formulation</h3>
 * <p>Given a set of maintenance tasks, each with a duration (weight) and an impact (value),
 * determine which tasks to include in a schedule so that the total duration does not exceed
 * the available hours (capacity) and the total impact is maximized.</p>
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Build a 2D DP table {@code dp[i][w]} where {@code i} is the number of items considered
 *       (0..n) and {@code w} is the current capacity (0..capacity).</li>
 *   <li>{@code dp[i][w]} stores the maximum impact achievable using the first {@code i} items
 *       with capacity {@code w}.</li>
 *   <li>Recurrence relation:
 *       <ul>
 *         <li>If {@code duration[i-1] > w}: {@code dp[i][w] = dp[i-1][w]} (item doesn't fit)</li>
 *         <li>Else: {@code dp[i][w] = max(dp[i-1][w], dp[i-1][w - duration[i-1]] + impact[i-1])}</li>
 *       </ul>
 *   </li>
 *   <li>Backtrack from {@code dp[n][capacity]} to identify the selected items.</li>
 * </ol>
 *
 * <h3>Complexity</h3>
 * <ul>
 *   <li>Time Complexity: O(n × capacity)</li>
 *   <li>Space Complexity: O(n × capacity)</li>
 * </ul>
 *
 * @author Vehicle Maintenance Scheduling System
 */
@Slf4j
public final class KnapsackSolver {

    private KnapsackSolver() {
        // Utility class - prevent instantiation
    }

    /**
     * Solves the 0/1 Knapsack problem for the given list of maintenance tasks
     * and available capacity (hours).
     *
     * @param tasks    the list of maintenance tasks to consider
     * @param capacity the maximum available hours (knapsack capacity)
     * @return a {@link KnapsackResult} containing selected tasks, total duration, and total impact
     * @throws IllegalArgumentException if tasks is null or capacity is negative
     */
    public static KnapsackResult solve(List<MaintenanceTask> tasks, int capacity) {
        if (tasks == null) {
            throw new IllegalArgumentException("Tasks list must not be null");
        }
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity must not be negative");
        }

        int n = tasks.size();
        log.info("Starting 0/1 Knapsack solver with {} tasks and capacity {} hours", n, capacity);

        // Edge case: no tasks or zero capacity
        if (n == 0 || capacity == 0) {
            log.info("No tasks available or zero capacity — returning empty result");
            return KnapsackResult.builder()
                    .selectedTasks(Collections.emptyList())
                    .totalDuration(0)
                    .totalImpact(0)
                    .build();
        }

        // Log input tasks
        for (int i = 0; i < n; i++) {
            MaintenanceTask task = tasks.get(i);
            log.debug("Task[{}]: id={}, duration={}, impact={}",
                    i, task.getTaskId(), task.getDuration(), task.getImpact());
        }

        // ---------------------------------------------------------------
        // Step 1: Build the 2D DP table
        //   dp[i][w] = maximum impact using first i items with capacity w
        // ---------------------------------------------------------------
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            MaintenanceTask currentTask = tasks.get(i - 1);
            int duration = currentTask.getDuration();
            int impact = currentTask.getImpact();

            for (int w = 0; w <= capacity; w++) {
                // Default: don't include current item
                dp[i][w] = dp[i - 1][w];

                // Include current item if it fits and yields a better impact
                if (duration <= w) {
                    int includeValue = dp[i - 1][w - duration] + impact;
                    if (includeValue > dp[i][w]) {
                        dp[i][w] = includeValue;
                    }
                }
            }

            log.debug("DP row {} (task={}): max impact at full capacity = {}",
                    i, currentTask.getTaskId(), dp[i][capacity]);
        }

        int maxImpact = dp[n][capacity];
        log.info("Maximum achievable impact: {}", maxImpact);

        // ---------------------------------------------------------------
        // Step 2: Backtrack to find which items were selected
        // ---------------------------------------------------------------
        List<MaintenanceTask> selectedTasks = new ArrayList<>();
        int remainingCapacity = capacity;

        for (int i = n; i > 0; i--) {
            // If dp[i][w] != dp[i-1][w], then item i was included
            if (dp[i][remainingCapacity] != dp[i - 1][remainingCapacity]) {
                MaintenanceTask selectedTask = tasks.get(i - 1);
                selectedTasks.add(selectedTask);
                remainingCapacity -= selectedTask.getDuration();

                log.debug("Backtrack: selected task '{}' (duration={}, impact={}), remaining capacity={}",
                        selectedTask.getTaskId(), selectedTask.getDuration(),
                        selectedTask.getImpact(), remainingCapacity);
            }
        }

        // Reverse to maintain original order
        Collections.reverse(selectedTasks);

        // Calculate totals from selected tasks
        int totalDuration = selectedTasks.stream().mapToInt(MaintenanceTask::getDuration).sum();
        int totalImpact = selectedTasks.stream().mapToInt(MaintenanceTask::getImpact).sum();

        log.info("Knapsack solution: {} tasks selected, total duration={}, total impact={}",
                selectedTasks.size(), totalDuration, totalImpact);

        return KnapsackResult.builder()
                .selectedTasks(selectedTasks)
                .totalDuration(totalDuration)
                .totalImpact(totalImpact)
                .build();
    }

    /**
     * Encapsulates the result of the knapsack optimization.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnapsackResult {

        /** The list of tasks selected for the optimal schedule. */
        private List<MaintenanceTask> selectedTasks;

        /** The total duration (hours) consumed by selected tasks. */
        private int totalDuration;

        /** The total impact score of the selected tasks. */
        private int totalImpact;
    }
}
