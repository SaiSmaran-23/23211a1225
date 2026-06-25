package com.campus.maintenance.controller;

import com.campus.maintenance.dto.response.ApiResponse;
import com.campus.maintenance.dto.response.NotificationDto;
import com.campus.maintenance.dto.response.PagedResponse;
import com.campus.maintenance.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for retrieving notifications from the external system.
 *
 * <p>Provides endpoints to query notifications with page parameters, type filter,
 * and text search.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notification Management", description = "Endpoints for querying student notifications from the external API")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Retrieves a page of notifications filtered by type and search terms.
     *
     * @param page   the zero-based page index (defaults to 0)
     * @param size   the size of the page to be returned (defaults to 10)
     * @param type   optional filter for notification type (Result, Placement, Event, Announcement)
     * @param search optional keyword search matching the notification message (case-insensitive)
     * @return a wrapped {@link PagedResponse} of {@link NotificationDto}
     */
    @GetMapping
    @Operation(
            summary = "Get Student Notifications",
            description = "Fetches student notifications from the external API with support for pagination, sorting by latest timestamp, type filtering, and text search."
    )
    public ResponseEntity<ApiResponse<PagedResponse<NotificationDto>>> getNotifications(
            @Parameter(description = "Zero-based page index (0..N)")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "The size of the page to be returned")
            @RequestParam(value = "size", defaultValue = "10") int size,
            
            @Parameter(description = "Optional filter for notification type (Result, Placement, Event, Announcement)")
            @RequestParam(value = "type", required = false) String type,
            
            @Parameter(description = "Optional search query matched against the notification message")
            @RequestParam(value = "search", required = false) String search) {

        log.info("Received request to fetch notifications. Page: {}, Size: {}, Type: {}, Search: {}",
                page, size, type, search);

        PagedResponse<NotificationDto> pagedNotifications = notificationService.getNotifications(page, size, type, search);
        
        ApiResponse<PagedResponse<NotificationDto>> response = ApiResponse.success(
                pagedNotifications,
                "Notifications retrieved successfully"
        );

        return ResponseEntity.ok(response);
    }
}
