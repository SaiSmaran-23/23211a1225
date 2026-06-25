package com.campus.maintenance.service.impl;

import com.campus.maintenance.dto.response.ExternalTasksResponse;
import com.campus.maintenance.dto.response.MaintenanceTaskDto;
import com.campus.maintenance.exception.ExternalApiException;
import com.campus.maintenance.model.MaintenanceTask;
import com.campus.maintenance.service.ExternalApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ExternalApiClient} that uses Spring's {@link RestTemplate}
 * to fetch maintenance tasks from an external REST API.
 *
 * <p>The external API URL is configured via {@code external.api.url} in application.yml.
 * This implementation handles both wrapped responses (JSON object with a "tasks" field)
 * and direct list responses (JSON array of tasks).</p>
 */
@Slf4j
@Service
public class ExternalApiClientImpl implements ExternalApiClient {

    private final RestTemplate restTemplate;
    private final String apiUrl;

    public ExternalApiClientImpl(
            RestTemplate restTemplate,
            @Value("${external.api.tasks-url}") String apiUrl) {
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
    }

    /**
     * Fetches maintenance tasks from the external API and maps them to domain objects.
     *
     * <p>Attempts to deserialize the response as a direct JSON array of tasks first.
     * If that yields null or empty, falls back to a wrapped object deserialization.</p>
     *
     * @return list of {@link MaintenanceTask} domain objects
     * @throws ExternalApiException if the API call fails for any reason
     */
    @Override
    public List<MaintenanceTask> fetchTasks() {
        log.info("Fetching maintenance tasks from external API: {}", apiUrl);
        long startTime = System.currentTimeMillis();

        try {
            // Attempt 1: Try deserializing as a direct JSON array
            List<MaintenanceTaskDto> taskDtos = fetchAsDirectList();

            // Attempt 2: If the direct list is empty/null, try the wrapped format
            if (taskDtos == null || taskDtos.isEmpty()) {
                log.debug("Direct list deserialization returned empty, trying wrapped format");
                taskDtos = fetchAsWrappedObject();
            }

            if (taskDtos == null || taskDtos.isEmpty()) {
                log.warn("External API returned no tasks");
                return Collections.emptyList();
            }

            long elapsed = System.currentTimeMillis() - startTime;
            log.info("Successfully fetched {} tasks from external API in {}ms",
                    taskDtos.size(), elapsed);

            // Map DTOs to domain models
            List<MaintenanceTask> tasks = taskDtos.stream()
                    .map(this::mapToDomain)
                    .collect(Collectors.toList());

            log.debug("Mapped {} DTOs to domain models", tasks.size());
            return tasks;

        } catch (ResourceAccessException ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("Timeout or connection error calling external API after {}ms: {}",
                    elapsed, ex.getMessage());
            throw new ExternalApiException(
                    "External API request timed out or connection refused: " + ex.getMessage(), ex);

        } catch (RestClientException ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("REST client error calling external API after {}ms: {}",
                    elapsed, ex.getMessage());
            throw new ExternalApiException(
                    "Failed to fetch tasks from external API: " + ex.getMessage(), ex);

        } catch (Exception ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("Unexpected error calling external API after {}ms: {}",
                    elapsed, ex.getMessage(), ex);
            throw new ExternalApiException(
                    "Unexpected error while fetching tasks: " + ex.getMessage(), ex);
        }
    }

    /**
     * Attempts to fetch tasks as a direct JSON array: {@code [{"TaskID":...}, ...]}.
     */
    private List<MaintenanceTaskDto> fetchAsDirectList() {
        try {
            ResponseEntity<List<MaintenanceTaskDto>> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<MaintenanceTaskDto>>() {}
            );
            return response.getBody();
        } catch (RestClientException ex) {
            log.debug("Could not deserialize as direct list, will try wrapped format: {}",
                    ex.getMessage());
            return null;
        }
    }

    /**
     * Attempts to fetch tasks as a wrapped JSON object: {@code {"tasks": [...]}}.
     */
    private List<MaintenanceTaskDto> fetchAsWrappedObject() {
        ResponseEntity<ExternalTasksResponse> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ExternalTasksResponse>() {}
        );
        ExternalTasksResponse body = response.getBody();
        return body != null ? body.getTasks() : null;
    }

    /**
     * Maps an external DTO to the internal domain model.
     *
     * @param dto the external task DTO
     * @return the corresponding domain model
     */
    private MaintenanceTask mapToDomain(MaintenanceTaskDto dto) {
        return MaintenanceTask.builder()
                .taskId(dto.getTaskId())
                .duration(dto.getDuration())
                .impact(dto.getImpact())
                .build();
    }
}
