
package com.ramadanlink.ramadanlink.application.dto;

import jakarta.validation.constraints.Size;

public record ApplicationRequest(

    @Size(max = 1000, message = "Message cannot exceed 1000 characters")
    String message

) {
}
