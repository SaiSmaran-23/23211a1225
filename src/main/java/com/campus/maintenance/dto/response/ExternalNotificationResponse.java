package com.campus.maintenance.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

/**
 * Wrapper DTO for the external notifications API response.
 *
 * <p>The external API returns a JSON object with a "notifications" key
 * containing a list of notification objects. This wrapper captures
 * that structure for deserialization.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalNotificationResponse {

    @JsonProperty("notifications")
    private List<NotificationDto> notifications;
}
