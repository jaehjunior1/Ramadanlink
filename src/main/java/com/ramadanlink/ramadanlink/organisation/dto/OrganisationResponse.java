
package com.ramadanlink.ramadanlink.organisation.dto;

import java.time.LocalDateTime;

public record OrganisationResponse(
    Long id,
    Long userId,
    String ownerName,
    String name,
    String description,
    String contactEmail,
    String phone,
    String location,
    String status,
    LocalDateTime createdAt
) {
}
