
package com.ramadanlink.ramadanlink.application;

import com.ramadanlink.ramadanlink.application.dto.ApplicationRequest;
import com.ramadanlink.ramadanlink.application.dto.ApplicationResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    private Long getUserId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    @PostMapping("/api/opportunities/{opportunityId}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ApplicationResponse apply(
            @PathVariable Long opportunityId,
            @RequestBody(required = false) @Valid ApplicationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return applicationService.apply(
            opportunityId, getUserId(jwt), request
        );
    }

    @GetMapping("/api/applications/my")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public List<ApplicationResponse> getMyApplications(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return applicationService.getMyApplications(getUserId(jwt));
    }

    @GetMapping("/api/opportunities/{opportunityId}/applications")
    @PreAuthorize("hasRole('ORGANISATION')")
    public List<ApplicationResponse> getOpportunityApplications(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return applicationService.getOpportunityApplications(
            opportunityId, getUserId(jwt)
        );
    }

    @PatchMapping("/api/applications/{applicationId}/accept")
    @PreAuthorize("hasRole('ORGANISATION')")
    public ApplicationResponse accept(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return applicationService.accept(
            applicationId, getUserId(jwt)
        );
    }

    @PatchMapping("/api/applications/{applicationId}/reject")
    @PreAuthorize("hasRole('ORGANISATION')")
    public ApplicationResponse reject(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return applicationService.reject(
            applicationId, getUserId(jwt)
        );
    }
}
