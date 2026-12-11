package com.ramadanlink.ramadanlink.opportunity.dto;

import com.ramadanlink.ramadanlink.opportunity.OpportunityType;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record OpportunityRequest(

    @NotBlank(message = "Opportunity title is required")
    @Size(max = 150)
    String title,

    @NotBlank(message = "Opportunity description is required")
    @Size(max = 2000)
    String description,

    @NotNull(message = "Opportunity type is required")
    OpportunityType type,

    @NotBlank(message = "Location is required")
    @Size(max = 200)
    String location,

    @NotNull(message = "Start date and time are required")
    LocalDateTime startDateTime,

    @NotNull(message = "End date and time are required")
    LocalDateTime endDateTime,

    @NotNull(message = "Number of volunteers is required")
    @Min(value = 1, message = "At least one volunteer is required")
    @Max(value = 10000, message = "Volunteer number is too large")
    Integer volunteersNeeded

) {
}