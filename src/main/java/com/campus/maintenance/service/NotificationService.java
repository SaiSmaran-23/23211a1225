package com.campus.maintenance.service;

import com.campus.maintenance.dto.response.NotificationDto;
import com.campus.maintenance.dto.response.PagedResponse;

/**
 * Service interface for managing and retrieving student notifications.
 *
 * <p>Provides methods for retrieving all notifications with support for
 * sorting, filtering by type, text searching, and pagination.</p>
 */
public interface NotificationService {

    /**
     * Retrieves notifications with optional filtering, searching, and pagination.
     *
     * @param page   the zero-based page number (must be >= 0)
     * @param size   the page size (must be >= 1)
     * @param type   the notification type filter (optional, case-insensitive)
     * @param search the search term to filter by message content (optional, case-insensitive)
     * @return a {@link PagedResponse} containing the matching {@link NotificationDto} elements
     */
    PagedResponse<NotificationDto> getNotifications(int page, int size, String type, String search);
}
