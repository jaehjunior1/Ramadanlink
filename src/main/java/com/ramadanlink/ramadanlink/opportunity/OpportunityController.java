package com.ramadanlink.ramadanlink.opportunity;

import com.ramadanlink.ramadanlink.opportunity.dto.OpportunityRequest;
import com.ramadanlink.ramadanlink.opportunity.dto.OpportunityResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    private final OpportunityService opportunityService;

    public OpportunityController(OpportunityService opportunityService) {
        this.opportunityService = opportunityService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_ORGANISATION')")
    public OpportunityResponse createOpportunity(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody OpportunityRequest request
    ) {
        Long userId = Long.parseLong(jwt.getSubject());

        return opportunityService.createOpportunity(userId, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_VOLUNTEER', 'ROLE_ORGANISATION')")
    public List<OpportunityResponse> getOpenOpportunities() {
        return opportunityService.getOpenOpportunities();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_VOLUNTEER', 'ROLE_ORGANISATION')")
    public OpportunityResponse getOpportunity(@PathVariable Long id) {
        return opportunityService.getOpportunity(id);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_ORGANISATION')")
    public List<OpportunityResponse> getMyOpportunities(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.parseLong(jwt.getSubject());

        return opportunityService.getMyOpportunities(userId);
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasAuthority('ROLE_ORGANISATION')")
    public OpportunityResponse closeOpportunity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {
        Long userId = Long.parseLong(jwt.getSubject());

        return opportunityService.closeOpportunity(userId, id);
    }
}