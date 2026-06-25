package com.campus.maintenance.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing a single notification from the external API.
 *
 * <p>Maps the external JSON fields (ID, Type, Message, Timestamp) to Java fields
 * using Jackson property annotations. The timestamp is parsed using the pattern
 * "yyyy-MM-dd HH:mm:ss" to match the external API's date format.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    @JsonProperty("ID")
    private String id;

    @JsonProperty("Type")
    private String type;

    @JsonProperty("Message")
    private String message;

    @JsonProperty("Timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
}
