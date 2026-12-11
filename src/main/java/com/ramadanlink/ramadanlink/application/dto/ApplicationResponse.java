
package com.ramadanlink.ramadanlink.application.dto;

import com.ramadanlink.ramadanlink.application.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationResponse(
    Long id,
    Long opportunityId,
    String opportunityTitle,
    Long volunteerId,
    String volunteerName,
    String volunteerEmail,
    String message,
    ApplicationStatus status,
    LocalDateTime createdAt
) {
}
