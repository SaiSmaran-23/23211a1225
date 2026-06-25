package com.campus.maintenance.service.impl;

import com.campus.maintenance.dto.response.ExternalNotificationResponse;
import com.campus.maintenance.dto.response.NotificationDto;
import com.campus.maintenance.dto.response.PagedResponse;
import com.campus.maintenance.exception.ExternalApiException;
import com.campus.maintenance.exception.InvalidRequestException;
import com.campus.maintenance.model.NotificationType;
import com.campus.maintenance.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link NotificationService} that fetches notifications from
 * an external API, filters/searches, sorts them by latest timestamp (descending),
 * and performs in-memory pagination.
 */
@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    private final RestTemplate restTemplate;
    private final String notificationsUrl;

    public NotificationServiceImpl(
            RestTemplate restTemplate,
            @Value("${external.api.notifications-url}") String notificationsUrl) {
        this.restTemplate = restTemplate;
        this.notificationsUrl = notificationsUrl;
    }

    @Override
    public PagedResponse<NotificationDto> getNotifications(int page, int size, String type, String search) {
        log.info("Fetching and processing notifications from external API. Page={}, Size={}, Type={}, Search={}",
                page, size, type, search);

        if (page < 0) {
            throw new InvalidRequestException("Page index must not be less than zero");
        }
        if (size < 1) {
            throw new InvalidRequestException("Page size must not be less than one");
        }

        List<NotificationDto> allNotifications = fetchNotificationsFromExternalApi();

        if (allNotifications == null || allNotifications.isEmpty()) {
            log.info("No notifications returned from external API");
            return PagedResponse.empty(page, size);
        }

        // 1. Filter by notification type (if provided)
        if (type != null && !type.isBlank()) {
            try {
                NotificationType targetType = NotificationType.fromString(type);
                allNotifications = allNotifications.stream()
                        .filter(n -> targetType.name().equalsIgnoreCase(n.getType()))
                        .collect(Collectors.toList());
                log.debug("Filtered by type [{}]: {} results remaining", type, allNotifications.size());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid notification type parameter: {}", type);
                throw new InvalidRequestException(e.getMessage());
            }
        }

        // 2. Search by message (case-insensitive contains, if provided)
        if (search != null && !search.isBlank()) {
            String searchKeyword = search.trim().toLowerCase();
            allNotifications = allNotifications.stream()
                    .filter(n -> n.getMessage() != null && n.getMessage().toLowerCase().contains(searchKeyword))
                    .collect(Collectors.toList());
            log.debug("Searched for [{}] in message: {} results remaining", search, allNotifications.size());
        }

        // 3. Sort by latest timestamp (descending)
        allNotifications.sort(Comparator.comparing(NotificationDto::getTimestamp,
                Comparator.nullsLast(Comparator.reverseOrder())));
        log.debug("Sorted notifications in descending order of timestamp");

        // 4. Implement manual pagination
        int totalElements = allNotifications.size();
        int fromIndex = page * size;
        List<NotificationDto> pagedContent;

        if (fromIndex >= totalElements) {
            pagedContent = Collections.emptyList();
            log.debug("Requested page index {} exceeds total items count {}. Returning empty page.", page, totalElements);
        } else {
            int toIndex = Math.min(fromIndex + size, totalElements);
            pagedContent = new ArrayList<>(allNotifications.subList(fromIndex, toIndex));
            log.debug("Sublisting notifications from index {} to {}", fromIndex, toIndex);
        }

        return PagedResponse.of(pagedContent, page, size, totalElements);
    }

    /**
     * Helper method to call the external endpoint and fetch notifications.
     */
    private List<NotificationDto> fetchNotificationsFromExternalApi() {
        long startTime = System.currentTimeMillis();
        try {
            log.debug("Sending request to external notifications URL: {}", notificationsUrl);
            ResponseEntity<ExternalNotificationResponse> response = restTemplate.exchange(
                    notificationsUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ExternalNotificationResponse>() {}
            );

            ExternalNotificationResponse body = response.getBody();
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("Fetched notifications successfully from external API in {}ms", elapsed);

            return body != null ? body.getNotifications() : Collections.emptyList();

        } catch (ResourceAccessException ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("Timeout or connection error calling external notifications API after {}ms: {}",
                    elapsed, ex.getMessage());
            throw new ExternalApiException("External notifications API timed out or connection refused: " + ex.getMessage(), ex);

        } catch (RestClientException ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("REST client error calling external notifications API after {}ms: {}",
                    elapsed, ex.getMessage());
            throw new ExternalApiException("Failed to fetch notifications from external API: " + ex.getMessage(), ex);

        } catch (Exception ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("Unexpected error calling external notifications API after {}ms: {}",
                    elapsed, ex.getMessage(), ex);
            throw new ExternalApiException("Unexpected error while fetching notifications: " + ex.getMessage(), ex);
        }
    }
}
