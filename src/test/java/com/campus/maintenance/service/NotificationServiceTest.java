package com.campus.maintenance.service;

import com.campus.maintenance.dto.response.ExternalNotificationResponse;
import com.campus.maintenance.dto.response.NotificationDto;
import com.campus.maintenance.dto.response.PagedResponse;
import com.campus.maintenance.exception.ExternalApiException;
import com.campus.maintenance.exception.InvalidRequestException;
import com.campus.maintenance.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private NotificationService notificationService;
    private final String testUrl = "https://api.example.com/v1/notifications";

    private List<NotificationDto> sampleNotifications;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(restTemplate, testUrl);

        sampleNotifications = new ArrayList<>();
        sampleNotifications.add(NotificationDto.builder()
                .id("1")
                .type("Result")
                .message("project-review result out")
                .timestamp(LocalDateTime.of(2026, 4, 22, 17, 50, 30))
                .build());
        sampleNotifications.add(NotificationDto.builder()
                .id("2")
                .type("Placement")
                .message("Advanced Micro Devices Inc. hiring placement drive")
                .timestamp(LocalDateTime.of(2026, 4, 22, 17, 49, 42))
                .build());
        sampleNotifications.add(NotificationDto.builder()
                .id("3")
                .type("Event")
                .message("tech-fest schedule announced")
                .timestamp(LocalDateTime.of(2026, 4, 22, 17, 50, 6))
                .build());
    }

    @Test
    void getNotifications_SuccessNoFilter_ReturnsSortedAndPaginated() {
        ExternalNotificationResponse mockResponse = ExternalNotificationResponse.builder()
                .notifications(sampleNotifications)
                .build();

        when(restTemplate.exchange(
                eq(testUrl),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        PagedResponse<NotificationDto> response = notificationService.getNotifications(0, 2, null, null);

        assertNotNull(response);
        assertEquals(3, response.getTotalElements());
        assertEquals(2, response.getPageSize());
        assertEquals(0, response.getPageNumber());
        assertEquals(2, response.getContent().size());

        // Should be sorted by timestamp desc:
        // Index 0: ID "1" (17:50:30)
        // Index 1: ID "3" (17:50:06)
        // Index 2 (not in page): ID "2" (17:49:42)
        assertEquals("1", response.getContent().get(0).getId());
        assertEquals("3", response.getContent().get(1).getId());
    }

    @Test
    void getNotifications_FilterByType_ReturnsFilteredResults() {
        ExternalNotificationResponse mockResponse = ExternalNotificationResponse.builder()
                .notifications(sampleNotifications)
                .build();

        when(restTemplate.exchange(
                eq(testUrl),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        PagedResponse<NotificationDto> response = notificationService.getNotifications(0, 10, "Result", null);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("1", response.getContent().get(0).getId());
        assertEquals("Result", response.getContent().get(0).getType());
    }

    @Test
    void getNotifications_SearchMessage_ReturnsMatchingResults() {
        ExternalNotificationResponse mockResponse = ExternalNotificationResponse.builder()
                .notifications(sampleNotifications)
                .build();

        when(restTemplate.exchange(
                eq(testUrl),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        PagedResponse<NotificationDto> response = notificationService.getNotifications(0, 10, null, "hiring");

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("2", response.getContent().get(0).getId());
        assertTrue(response.getContent().get(0).getMessage().contains("hiring"));
    }

    @Test
    void getNotifications_InvalidTypeFilter_ThrowsInvalidRequestException() {
        assertThrows(InvalidRequestException.class, () -> 
            notificationService.getNotifications(0, 10, "InvalidType", null)
        );
    }

    @Test
    void getNotifications_ExternalApiTimeout_ThrowsExternalApiException() {
        when(restTemplate.exchange(
                eq(testUrl),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(new ResourceAccessException("Timeout"));

        assertThrows(ExternalApiException.class, () -> 
            notificationService.getNotifications(0, 10, null, null)
        );
    }
}
