package com.campus.maintenance.util;

import com.campus.maintenance.model.MaintenanceTask;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KnapsackSolverTest {

    @Test
    void solve_NullTasks_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> 
            KnapsackSolver.solve(null, 20)
        );
    }

    @Test
    void solve_NegativeCapacity_ThrowsException() {
        List<MaintenanceTask> tasks = List.of(
                MaintenanceTask.builder().taskId("1").duration(5).impact(10).build()
        );
        assertThrows(IllegalArgumentException.class, () -> 
            KnapsackSolver.solve(tasks, -5)
        );
    }

    @Test
    void solve_EmptyTasks_ReturnsEmptyResult() {
        KnapsackSolver.KnapsackResult result = KnapsackSolver.solve(Collections.emptyList(), 20);
        
        assertNotNull(result);
        assertTrue(result.getSelectedTasks().isEmpty());
        assertEquals(0, result.getTotalDuration());
        assertEquals(0, result.getTotalImpact());
    }

    @Test
    void solve_ZeroCapacity_ReturnsEmptyResult() {
        List<MaintenanceTask> tasks = List.of(
                MaintenanceTask.builder().taskId("1").duration(5).impact(10).build(),
                MaintenanceTask.builder().taskId("2").duration(3).impact(6).build()
        );
        KnapsackSolver.KnapsackResult result = KnapsackSolver.solve(tasks, 0);

        assertNotNull(result);
        assertTrue(result.getSelectedTasks().isEmpty());
        assertEquals(0, result.getTotalDuration());
        assertEquals(0, result.getTotalImpact());
    }

    @Test
    void solve_GeneralCase_ReturnsOptimalSelection() {
        // Standard Knapsack problem case:
        // Item 1: Weight 2, Value 12
        // Item 2: Weight 1, Value 10
        // Item 3: Weight 3, Value 20
        // Item 4: Weight 2, Value 15
        // Capacity = 5
        // Optimal selection: Items 2, 3, 4 (Total Weight: 1+3+2 = 6? No, weight 6 is > 5)
        // Let's check subsets of weight <= 5:
        // - Item 1, 2, 4 (weight: 2+1+2 = 5, value: 12+10+15 = 37) -> Optimal
        // - Item 2, 3 (weight: 1+3 = 4, value: 10+20 = 30)
        // - Item 3, 4 (weight: 3+2 = 5, value: 20+15 = 35)
        
        List<MaintenanceTask> tasks = List.of(
                MaintenanceTask.builder().taskId("T1").duration(2).impact(12).build(),
                MaintenanceTask.builder().taskId("T2").duration(1).impact(10).build(),
                MaintenanceTask.builder().taskId("T3").duration(3).impact(20).build(),
                MaintenanceTask.builder().taskId("T4").duration(2).impact(15).build()
        );

        KnapsackSolver.KnapsackResult result = KnapsackSolver.solve(tasks, 5);

        assertNotNull(result);
        assertEquals(37, result.getTotalImpact());
        assertEquals(5, result.getTotalDuration());
        
        List<MaintenanceTask> selected = result.getSelectedTasks();
        assertEquals(3, selected.size());
        
        // Selected tasks should be T1, T2, T4
        List<String> selectedIds = selected.stream().map(MaintenanceTask::getTaskId).toList();
        assertTrue(selectedIds.contains("T1"));
        assertTrue(selectedIds.contains("T2"));
        assertTrue(selectedIds.contains("T4"));
        assertFalse(selectedIds.contains("T3"));
    }

    @Test
    void solve_NoItemsFit_ReturnsEmptyResult() {
        List<MaintenanceTask> tasks = List.of(
                MaintenanceTask.builder().taskId("T1").duration(10).impact(100).build(),
                MaintenanceTask.builder().taskId("T2").duration(15).impact(150).build()
        );

        KnapsackSolver.KnapsackResult result = KnapsackSolver.solve(tasks, 5);

        assertNotNull(result);
        assertTrue(result.getSelectedTasks().isEmpty());
        assertEquals(0, result.getTotalDuration());
        assertEquals(0, result.getTotalImpact());
    }

    @Test
    void solve_AllItemsFit_SelectsAll() {
        List<MaintenanceTask> tasks = List.of(
                MaintenanceTask.builder().taskId("T1").duration(2).impact(10).build(),
                MaintenanceTask.builder().taskId("T2").duration(3).impact(15).build()
        );

        KnapsackSolver.KnapsackResult result = KnapsackSolver.solve(tasks, 10);

        assertNotNull(result);
        assertEquals(2, result.getSelectedTasks().size());
        assertEquals(5, result.getTotalDuration());
        assertEquals(25, result.getTotalImpact());
    }
}
