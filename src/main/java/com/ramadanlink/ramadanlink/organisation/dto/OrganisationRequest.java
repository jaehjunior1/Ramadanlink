
package com.ramadanlink.ramadanlink.organisation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrganisationRequest(

    @NotBlank(message = "Organisation name is required")
    @Size(max = 150)
    String name,

    @NotBlank(message = "Description is required")
    @Size(max = 1000)
    String description,

    @NotBlank(message = "Contact email is required")
    @Email(message = "Enter a valid contact email")
    String contactEmail,

    @Size(max = 30)
    String phone,

    @NotBlank(message = "Location is required")
    @Size(max = 200)
    String location

) {
}
