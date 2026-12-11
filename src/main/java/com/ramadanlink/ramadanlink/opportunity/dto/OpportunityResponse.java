package com.ramadanlink.ramadanlink.opportunity.dto;

import java.time.LocalDateTime;

public record OpportunityResponse(
    Long id,
    Long organisationId,
    String organisationName,
    String title,
    String description,
    String type,
    String location,
    LocalDateTime startDateTime,
    LocalDateTime endDateTime,
    Integer volunteersNeeded,
    String status,
    LocalDateTime createdAt
) {
}