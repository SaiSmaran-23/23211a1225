package com.campus.maintenance.service;

import com.campus.maintenance.model.MaintenanceTask;

import java.util.List;

/**
 * Client interface for fetching maintenance tasks from an external API.
 * Implementations handle HTTP communication, error mapping, and DTO-to-domain conversion.
 */
public interface ExternalApiClient {

    /**
     * Fetches all available maintenance tasks from the external service.
     *
     * @return a list of {@link MaintenanceTask} domain objects
     * @throws com.campus.maintenance.exception.ExternalApiException if the API call fails
     */
    List<MaintenanceTask> fetchTasks();
}
