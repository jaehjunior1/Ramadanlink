
package com.ramadanlink.ramadanlink.organisation;

import com.ramadanlink.ramadanlink.organisation.dto.OrganisationRequest;
import com.ramadanlink.ramadanlink.organisation.dto.OrganisationResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organisations")
public class OrganisationController {

    private final OrganisationService organisationService;

    public OrganisationController(
            OrganisationService organisationService
    ) {
        this.organisationService = organisationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_ORGANISATION')")
    public OrganisationResponse createProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody OrganisationRequest request
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return organisationService.createProfile(userId, request);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('ROLE_ORGANISATION')")
    public OrganisationResponse getMyProfile(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return organisationService.getMyProfile(userId);
    }
}
