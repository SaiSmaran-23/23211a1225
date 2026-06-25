package com.campus.maintenance.service;

import com.campus.maintenance.dto.response.MaintenanceTaskDto;
import com.campus.maintenance.dto.response.ScheduleResponse;
import com.campus.maintenance.model.MaintenanceTask;
import com.campus.maintenance.service.impl.ScheduleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private ExternalApiClient externalApiClient;

    private ScheduleService scheduleService;

    @BeforeEach
    void setUp() {
        scheduleService = new ScheduleServiceImpl(externalApiClient);
    }

    @Test
    void optimizeSchedule_EmptyTasks_ReturnsEmptyResponse() {
        when(externalApiClient.fetchTasks()).thenReturn(Collections.emptyList());

        ScheduleResponse response = scheduleService.optimizeSchedule(20);

        assertNotNull(response);
        assertTrue(response.getSelectedTasks().isEmpty());
        assertEquals(0, response.getTotalDuration());
        assertEquals(0, response.getTotalImpact());
        
        verify(externalApiClient, times(1)).fetchTasks();
    }

    @Test
    void optimizeSchedule_ValidTasks_ReturnsOptimalResponse() {
        List<MaintenanceTask> mockTasks = List.of(
                MaintenanceTask.builder().taskId("T1").duration(10).impact(50).build(),
                MaintenanceTask.builder().taskId("T2").duration(5).impact(30).build(),
                MaintenanceTask.builder().taskId("T3").duration(12).impact(60).build()
        );
        when(externalApiClient.fetchTasks()).thenReturn(mockTasks);

        // Budget = 15. Optimal selection is T1 and T2 (Total weight: 15, value: 80)
        ScheduleResponse response = scheduleService.optimizeSchedule(15);

        assertNotNull(response);
        assertEquals(2, response.getSelectedTasks().size());
        assertTrue(response.getSelectedTasks().contains("T1"));
        assertTrue(response.getSelectedTasks().contains("T2"));
        assertEquals(15, response.getTotalDuration());
        assertEquals(80, response.getTotalImpact());

        verify(externalApiClient, times(1)).fetchTasks();
    }

    @Test
    void getAllTasks_ValidTasks_ReturnsDtoList() {
        List<MaintenanceTask> mockTasks = List.of(
                MaintenanceTask.builder().taskId("T1").duration(10).impact(50).build()
        );
        when(externalApiClient.fetchTasks()).thenReturn(mockTasks);

        List<MaintenanceTaskDto> dtos = scheduleService.getAllTasks();

        assertNotNull(dtos);
        assertEquals(1, dtos.size());
        assertEquals("T1", dtos.get(0).getTaskId());
        assertEquals(10, dtos.get(0).getDuration());
        assertEquals(50, dtos.get(0).getImpact());

        verify(externalApiClient, times(1)).fetchTasks();
    }
}
